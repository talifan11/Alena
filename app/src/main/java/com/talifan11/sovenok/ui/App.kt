package com.talifan11.sovenok.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.talifan11.sovenok.state.AppState
import com.talifan11.sovenok.state.Screen
import com.talifan11.sovenok.state.showsNav
import com.talifan11.sovenok.update.Updater
import kotlinx.coroutines.delay

@Composable
fun SovenokApp(state: AppState) {
    val context = LocalContext.current

    BackHandler(enabled = state.stack.size > 1) { state.back() }

    PaperBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Box(Modifier.weight(1f).clipToBounds()) {
                AnimatedContent(
                    targetState = state.screen,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 16 })
                            .togetherWith(
                                fadeOut(tween(140)) + slideOutHorizontally(tween(140)) { -it / 24 }
                            )
                    },
                    label = "screen"
                ) { screen ->
                    when (screen) {
                        Screen.Onboarding -> OnboardingScreen(state)
                        Screen.Tutorial -> TutorialScreen(state)
                        Screen.Home -> HomeScreen(state)
                        Screen.Tasks -> TasksScreen(state)
                        Screen.Mistakes -> MistakesScreen(state)
                        Screen.Marathon -> MarathonScreen(state)
                        Screen.Reference -> ReferenceScreen(state)
                        Screen.Pochemuchka -> PochemuchkaScreen(state)
                        is Screen.Lesson -> LessonScreen(state, screen.taskId)
                        Screen.Quiz -> QuizScreen(state)
                        is Screen.QuizResult -> QuizResultScreen(state, screen.score, screen.total)
                        Screen.Materials -> MaterialsScreen(state)
                        Screen.Chat -> ChatScreen(state)
                        Screen.Achievements -> AchievementsScreen(state)
                        Screen.Profile -> ProfileScreen(state)
                        Screen.Day -> DayScreen(state)
                        is Screen.Mistake -> MistakeScreen(state, screen.answer)
                        Screen.Report -> ReportScreen(state)
                        Screen.Settings -> SettingsScreen(state)
                        Screen.Shop -> ShopScreen(state)
                    }
                }
                if (state.activeTask != null && state.screen !is Screen.Mistake) {
                    AssistantFab(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 16.dp),
                        onClick = { state.openHelper() }
                    )
                }
            }
            if (state.screen.showsNav) {
                BottomNav(state.screen) { state.root(it) }
            }
        }
    }

    if (state.helperOpen) {
        AssistantSheet(state)
    }

    LaunchedEffect(Unit) {
        delay(900)
        state.checkUpdates(false)
    }

    LaunchedEffect(state.toast) {
        val message = state.toast
        if (message != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            state.toast = null
        }
    }

    val update = state.updateInfo
    if (update != null) {
        UpdateDialog(
            info = update,
            onDismiss = { state.updateInfo = null },
            onInstall = {
                state.updateInfo = null
                Updater.downloadAndInstall(context, update)
            }
        )
    }
}
