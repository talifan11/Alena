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
import com.talifan11.sovenok.data.AgentLimitException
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
        } catch (limit: AgentLimitException) {
            Log.w("Sovyonok", "helper limit reached")
            helperMessages.add(
                ChatMessage(
                    "На сегодня лимит сообщений закончился. Давай продолжим завтра.",
                    false
                )
            )
            helperOffline = false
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
            localMathTask = null
            localMathWrong = 0
            chatOffline = false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (limit: AgentLimitException) {
            Log.w("Sovyonok", "chat limit reached")
            messages.add(
                ChatMessage(
                    "На сегодня лимит сообщений закончился. Давай продолжим завтра.",
                    false
                )
            )
            saveChat()
            chatOffline = false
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

    private data class LocalMathTask(
        val a: Int,
        val op: String,
        val b: Int,
        val result: Int,
        val given: Int? = null
    )

    private var localMathTask: LocalMathTask? = null
    private var localMathStepIndex = 0
    private var localMathWrong = 0

    private fun parseMath(text: String): LocalMathTask? {
        val normalized = text.trim().lowercase()
            .replace("ё", "е")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace(Regex("\\s+"), " ")
        val match = Regex(
            """^(?:(?:сколько\s+(?:будет|получится)|посчитай|вычисли|реши)\s*)?""" +
                """(-?\d+)\s*([+\-*/])\s*(-?\d+)""" +
                """(?:\s*=\s*(-?\d+))?\s*\??$"""
        ).find(normalized) ?: return null
        val a = match.groupValues[1].toIntOrNull() ?: return null
        val op = match.groupValues[2]
        val b = match.groupValues[3].toIntOrNull() ?: return null
        val result = when (op) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            else -> {
                if (b == 0 || a % b != 0) return null
                a / b
            }
        }
        val given = match.groupValues[4].toIntOrNull()
        return LocalMathTask(a, op, b, result, given)
    }

    private fun parseNumber(text: String): Int? =
        Regex("""^-?\d+$""").find(text.trim())?.value?.toIntOrNull()

    private data class LocalMathStep(
        val left: Int,
        val op: String,
        val right: Int,
        val expected: Int
    ) {
        val prompt: String get() = "Сколько будет $left $op $right?"
    }

    private fun localMathPlan(task: LocalMathTask): List<LocalMathStep> {
        if (task.op in listOf("+", "-") && task.b > 1) {
            val first = task.b / 2
            val second = task.b - first
            val middle = if (task.op == "+") task.a + first else task.a - first
            return listOf(
                LocalMathStep(task.a, task.op, first, middle),
                LocalMathStep(middle, task.op, second, task.result)
            )
        }
        return listOf(LocalMathStep(task.a, task.op, task.b, task.result))
    }

    private fun localMathStart(task: LocalMathTask): String {
        val plan = localMathPlan(task)
        return if (plan.size == 1) {
            "Давай вместе. ${plan[0].prompt}"
        } else {
            "Давай по шагам. ${plan[0].prompt}"
        }
    }

    private fun localStepHint(step: LocalMathStep): String = when (step.op) {
        "+" -> "Начни с ${step.left} и прибавь ${step.right} по одному."
        "-" -> "Начни с ${step.left} и отсчитай ${step.right} назад."
        "*" -> "Сложи ${step.left} столько раз: ${step.right}."
        else -> "Подумай, сколько раз ${step.right} помещается в ${step.left}."
    }

    private fun localMathStepHint(step: LocalMathStep, wrong: Int): String =
        if (wrong == 0) {
            "${step.prompt} ${localStepHint(step)}"
        } else {
            "${localStepHint(step)} Пересчитай и напиши."
        }

    private fun localChatReply(text: String): String {
        val lower = text.lowercase()
        val math = parseMath(text)
        if (math != null) {
            if (math.given != null && math.given == math.result) {
                localMathTask = null
                localMathStepIndex = 0
                localMathWrong = 0
                return "Верно! ${math.a} ${math.op} ${math.b} = ${math.result}."
            }
            localMathTask = math
            localMathStepIndex = 0
            localMathWrong = 0
            val prefix = if (math.given != null) "Пока не то. " else ""
            return prefix + localMathStart(math)
        }
        val number = parseNumber(text)
        val task = localMathTask
        if (number != null && task != null) {
            val plan = localMathPlan(task)
            val index = localMathStepIndex.coerceIn(0, plan.lastIndex)
            val step = plan[index]
            if (number == step.expected) {
                if (index + 1 < plan.size) {
                    localMathStepIndex = index + 1
                    localMathWrong = 0
                    return "Верно, $number! Теперь дальше. ${plan[index + 1].prompt}"
                }
                localMathTask = null
                localMathStepIndex = 0
                localMathWrong = 0
                return "Верно! ${task.a} ${task.op} ${task.b} = ${task.result}."
            }
            if (localMathWrong >= 2) {
                if (index + 1 < plan.size) {
                    localMathStepIndex = index + 1
                    localMathWrong = 0
                    return "Давай я покажу: ${step.left} ${step.op} ${step.right} = " +
                        "${step.expected}. Теперь твоя очередь. ${plan[index + 1].prompt}"
                }
                localMathTask = null
                localMathStepIndex = 0
                localMathWrong = 0
                if (plan.size == 1) {
                    return "Смотри: ${step.left} ${step.op} ${step.right} = ${step.expected}."
                }
                return "Смотри: ${step.left} ${step.op} ${step.right} = ${step.expected}. " +
                    "Значит, ${task.a} ${task.op} ${task.b} = ${task.result}."
            }
            localMathWrong += 1
            return "Пока не то. ${localMathStepHint(step, localMathWrong - 1)}"
        }
        if (task != null && listOf("не знаю", "не понимаю", "помоги", "не получается")
                .any { it in lower }
        ) {
            val plan = localMathPlan(task)
            val step = plan[localMathStepIndex.coerceIn(0, plan.lastIndex)]
            localMathWrong += 1
            return "Пока не то. ${localMathStepHint(step, localMathWrong - 1)}"
        }
        return when {
            "привет" in lower || "здравствуй" in lower ->
                "Привет! Сейчас я без связи, но простой пример разберу и так."
            "как дела" in lower ->
                "У меня всё хорошо. Сейчас нет связи, зато можно посчитать пример."
            "спасибо" in lower ->
                "Пожалуйста! Если что — спрашивай."
            else ->
                "Сейчас я без связи с сервером и могу помочь только с примером. " +
                    "Напиши, например, 3 + 4, — разберём по шагам."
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
