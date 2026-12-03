package com.talifan11.sovenok.state

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.talifan11.sovenok.BuildConfig
import com.talifan11.sovenok.update.UpdateInfo
import com.talifan11.sovenok.update.Updater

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
        add(ChatMessage("Привет! Я Сова. Спрашивай про домашку — разберём по шагам.", false))
        add(ChatMessage("Например: «Как решить 7 + 5?»", false))
    }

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

    fun markTutorialSeen() {
        if (tutorialSeen) return
        tutorialSeen = true
        prefs.edit().putBoolean("tutorialSeen", true).apply()
    }

    fun logout() {
        tutorialSeen = false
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
