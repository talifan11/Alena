package com.talifan11.sovenok.state

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.talifan11.sovenok.BuildConfig
import com.talifan11.sovenok.data.AgentClient
import com.talifan11.sovenok.data.TaskContext
import com.talifan11.sovenok.update.UpdateInfo
import com.talifan11.sovenok.update.Updater
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class AppState(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("sovenok", Context.MODE_PRIVATE)

    var stack by mutableStateOf(
        listOf<Screen>(
            if (prefs.getBoolean("onboarded", false)) Screen.Home else Screen.Onboarding
        )
    )
        private set

    val screen: Screen get() = stack.last()

    var name by mutableStateOf(prefs.getString("name", "Алиса") ?: "Алиса")
        private set

    var grade by mutableIntStateOf(prefs.getInt("grade", 2))
        private set

    var stars by mutableIntStateOf(prefs.getInt("stars", 248))
        private set

    var sound by mutableStateOf(prefs.getBoolean("sound", true))
        private set

    var music by mutableStateOf(prefs.getBoolean("music", false))
        private set

    var bigFont by mutableStateOf(prefs.getBoolean("bigFont", false))
        private set

    var tutorialSeen by mutableStateOf(prefs.getBoolean("tutorialSeen", false))
        private set

    var reminders by mutableStateOf(prefs.getBoolean("reminders", true))
        private set

    var updateInfo by mutableStateOf<UpdateInfo?>(null)
    var checking by mutableStateOf(false)
        private set
    var toast by mutableStateOf<String?>(null)

    val purchased = mutableStateListOf<Int>().apply {
        prefs.getStringSet("purchased", emptySet())?.forEach { value ->
            value.toIntOrNull()?.let { add(it) }
        }
    }

    val messages = mutableStateListOf<ChatMessage>().apply {
        val saved = prefs.getString("chatMessages", null)
        if (saved != null) {
            runCatching {
                val array = JSONArray(saved)
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(ChatMessage(item.getString("text"), item.getBoolean("fromUser")))
                }
            }.onFailure { clear() }
        }
        if (isEmpty()) {
            add(ChatMessage("Привет! Я Сова. Спрашивай про домашку — разберём по шагам.", false))
            add(ChatMessage("Например: «Как решить 7 + 5?»", false))
        }
    }

    var activeTask by mutableStateOf<TaskContext?>(null)
        private set
    var helperOpen by mutableStateOf(false)
        private set
    var helperLoading by mutableStateOf(false)
        private set
    var helperOffline by mutableStateOf(false)
        private set
    val helperMessages = mutableStateListOf<ChatMessage>()

    var chatLoading by mutableStateOf(false)
        private set
    var chatOffline by mutableStateOf(false)
        private set

    private var helperSessionId: String? = null
    private var helperTaskId: String? = null
    private var chatSessionId: String? = prefs.getString("chatSessionId", null)
        set(value) {
            field = value
            prefs.edit().putString("chatSessionId", value).apply()
        }
    private val installId: String = prefs.getString("installId", null)
        ?: UUID.randomUUID().toString().also {
            prefs.edit().putString("installId", it).apply()
        }
    private var agentToken: String? = prefs.getString("agentToken", null)
    private var agentClient = AgentClient(token = agentToken.orEmpty())

    fun push(target: Screen) {
        stack = stack + target
    }

    fun replace(target: Screen) {
        stack = stack.dropLast(1) + target
    }

    fun back() {
        if (stack.size > 1) stack = stack.dropLast(1)
    }

    fun root(target: Screen) {
        stack = listOf(target)
    }

    fun finishOnboarding(newName: String, newGrade: Int) {
        name = newName.trim().ifBlank { "Алиса" }
        grade = newGrade
        prefs.edit()
            .putBoolean("onboarded", true)
            .putString("name", name)
            .putInt("grade", grade)
            .apply()
        stack = listOf(Screen.Home)
    }

    fun addStars(count: Int) {
        stars = (stars + count).coerceAtLeast(0)
        prefs.edit().putInt("stars", stars).apply()
    }

    fun buy(id: Int, price: Int): Boolean {
        if (purchased.contains(id)) {
            toast = "Уже куплено"
            return false
        }
        if (stars < price) {
            toast = "Не хватает звёзд — заработай ещё"
            return false
        }
        stars -= price
        purchased.add(id)
        prefs.edit()
            .putInt("stars", stars)
            .putStringSet("purchased", purchased.map { it.toString() }.toSet())
            .apply()
        toast = "Образ открыт"
        return true
    }

    fun updateSound(value: Boolean) {
        sound = value
        prefs.edit().putBoolean("sound", value).apply()
    }

    fun updateMusic(value: Boolean) {
        music = value
        prefs.edit().putBoolean("music", value).apply()
    }

    fun updateBigFont(value: Boolean) {
        bigFont = value
        prefs.edit().putBoolean("bigFont", value).apply()
    }

    fun updateReminders(value: Boolean) {
        reminders = value
        prefs.edit().putBoolean("reminders", value).apply()
    }

    fun setTaskContext(task: TaskContext) {
        val changed = activeTask?.id != task.id
        activeTask = task
        if (changed) {
            helperSessionId = null
            helperTaskId = null
            helperMessages.clear()
            helperOpen = false
        }
    }

    fun clearActiveTask(id: String) {
        if (activeTask?.id != id) return
        activeTask = null
        helperOpen = false
        helperSessionId = null
        helperTaskId = null
        helperMessages.clear()
    }

    fun openHelper() {
        val task = activeTask ?: return
        if (helperTaskId != task.id) {
            helperTaskId = task.id
            helperSessionId = null
            helperMessages.clear()
            helperMessages.add(
                ChatMessage(
                    "Вижу, ты работаешь над «${task.title}». Давай разберёмся. Что уже понятно?",
                    false
                )
            )
        }
        helperOffline = false
        helperOpen = true
    }

    fun closeHelper() {
        helperOpen = false
    }

    suspend fun askHelper(text: String) {
        val task = activeTask ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return
        if (helperTaskId != task.id) openHelper()
        helperMessages.add(ChatMessage(clean, true))
        helperLoading = true
        try {
            ensureAgentAccount()
            val sessionId = helperSessionId ?: run {
                val session = agentClient.openHelper(task)
                helperSessionId = session.id
                session.id
            }
            val reply = agentClient.send(sessionId, clean)
            helperMessages.add(ChatMessage(reply, false))
            helperOffline = false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Log.w(
                "Sovyonok",
                "helper fallback: ${error.javaClass.simpleName}: ${error.message}"
            )
            helperMessages.add(ChatMessage(localHelperReply(task, clean), false))
            helperOffline = true
        } finally {
            helperLoading = false
        }
    }

    private fun localHelperReply(task: TaskContext, text: String): String {
        val lower = text.lowercase()
        return when {
            "привет" in lower ->
                "Привет! Ты сейчас на задании «${task.title}». Что уже понятно?"
            "ответ" in lower || "реши" in lower ->
                "Готовый ответ не дам. ${task.hint ?: "Давай разберём по шагам: что известно?"}"
            "не понимаю" in lower || "как" in lower ->
                task.hint ?: "Ты сейчас работаешь над «${task.title}». Что уже известно? Что нужно найти?"
            else ->
                task.hint ?: "Ты сейчас работаешь над «${task.title}». Что уже известно? Что нужно найти?"
        }
    }

    suspend fun sendChatMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || chatLoading) return
        messages.add(ChatMessage(clean, true))
        saveChat()
        chatLoading = true
        try {
            ensureAgentAccount()
            val sessionId = chatSessionId ?: run {
                val created = agentClient.openChat(grade)
                chatSessionId = created
                created
            }
            val reply = agentClient.send(sessionId, clean)
            messages.add(ChatMessage(reply, false))
            saveChat()
            chatOffline = false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Log.w(
                "Sovyonok",
                "chat fallback: ${error.javaClass.simpleName}: ${error.message}"
            )
            messages.add(ChatMessage(localChatReply(clean), false))
            saveChat()
            chatOffline = true
        } finally {
            chatLoading = false
        }
    }

    private suspend fun ensureAgentAccount() {
        val existing = agentToken
        if (!existing.isNullOrBlank()) {
            agentClient.token = existing
            return
        }
        val registered = agentClient.register(
            installId = installId,
            name = name,
            grade = grade,
            inviteCode = BuildConfig.AGENT_INVITE_CODE
        )
        agentToken = registered.token
        agentClient.token = registered.token
        prefs.edit().putString("agentToken", registered.token).apply()
    }

    private fun addChatGreeting() {
        messages.add(
            ChatMessage(
                "Привет! Я Сова. Спрашивай про домашку — разберём по шагам.",
                false
            )
        )
        messages.add(ChatMessage("Например: «Как решить 7 + 5?»", false))
    }

    private fun saveChat() {
        val array = JSONArray()
        messages.takeLast(100).forEach { message ->
            array.put(
                JSONObject()
                    .put("text", message.text)
                    .put("fromUser", message.fromUser)
            )
        }
        prefs.edit().putString("chatMessages", array.toString()).apply()
    }

    private fun localChatReply(text: String): String {
        val lower = text.lowercase()
        return when {
            "привет" in lower || "здравствуй" in lower ->
                "Привет! Как проходит день? Что нового?"
            "как дела" in lower ->
                "У меня всё хорошо — столько интересного вокруг. А у тебя как?"
            "почему" in lower ->
                "Хороший вопрос. Давай подумаем вместе: что ты уже знаешь об этом?"
            "что не так" in lower ->
                "Всё в порядке. Расскажи, что случилось, — попробуем разобраться."
            "спасибо" in lower ->
                "Пожалуйста! Если что — спрашивай."
            else -> {
                val replies = listOf(
                    "Интересно. Расскажи чуть подробнее?",
                    "Давай разберёмся. С чего начнём?",
                    "Я слушаю. Что тебе хочется узнать?",
                    "Хорошая мысль. А что ты сам об этом думаешь?"
                )
                replies[Math.floorMod(text.hashCode(), replies.size)]
            }
        }
    }

    fun markTutorialSeen() {
        if (tutorialSeen) return
        tutorialSeen = true
        prefs.edit().putBoolean("tutorialSeen", true).apply()
    }

    fun logout() {
        tutorialSeen = false
        chatSessionId = null
        messages.clear()
        addChatGreeting()
        saveChat()
        prefs.edit()
            .putBoolean("onboarded", false)
            .putBoolean("tutorialSeen", false)
            .apply()
        stack = listOf(Screen.Onboarding)
    }

    suspend fun checkUpdates(manual: Boolean = false) {
        if (checking) return
        checking = true
        val latest = try {
            Updater.fetchLatest()
        } catch (_: Throwable) {
            null
        }
        checking = false
        if (latest != null && Updater.isNewer(latest.version, BuildConfig.VERSION_NAME)) {
            updateInfo = latest
        } else if (manual) {
            toast = if (latest == null) {
                "Не удалось проверить обновления"
            } else {
                "У вас последняя версия"
            }
        }
    }
}
