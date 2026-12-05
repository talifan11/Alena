package com.talifan11.sovenok.state

sealed interface Screen {
    data object Onboarding : Screen
    data object Tutorial : Screen
    data object Home : Screen
    data object Tasks : Screen
    data object Mistakes : Screen
    data object Marathon : Screen
    data object Reference : Screen
    data object Pochemuchka : Screen
    data class Lesson(val taskId: Int = 1) : Screen
    data object Quiz : Screen
    data class QuizResult(val score: Int, val total: Int) : Screen
    data object Materials : Screen
    data object Chat : Screen
    data object Achievements : Screen
    data object Profile : Screen
    data object Day : Screen
    data class Mistake(val answer: String) : Screen
    data object Report : Screen
    data object Settings : Screen
    data object Shop : Screen
}

val Screen.showsNav: Boolean
    get() = this == Screen.Home ||
        this == Screen.Achievements ||
        this == Screen.Chat ||
        this == Screen.Profile

data class ChatMessage(val text: String, val fromUser: Boolean)
