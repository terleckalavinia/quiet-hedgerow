package com.Harfuzu5.Begrab.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Harfuzu5.Begrab.core.di.ServiceLocator
import com.Harfuzu5.Begrab.core.navigation.Screen
import com.Harfuzu5.Begrab.presentation.game.GameScreen
import com.Harfuzu5.Begrab.presentation.gameover.GameOverScreen
import com.Harfuzu5.Begrab.presentation.levels.LevelSelectPanel
import com.Harfuzu5.Begrab.presentation.menu.MenuScreen
import com.Harfuzu5.Begrab.presentation.rules.RulesPanel
import com.Harfuzu5.Begrab.presentation.settings.SettingsPanel
import com.Harfuzu5.Begrab.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()

    BackHandler(enabled = screen != Screen.Menu && screen != Screen.Splash) {
        appViewModel.back()
    }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            fadeIn(animationSpec = tween(durationMillis = 220))
                .togetherWith(fadeOut(animationSpec = tween(durationMillis = 180)))
        },
        label = "destinations",
        modifier = Modifier.fillMaxSize()
    ) { target ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (target) {
                is Screen.Splash -> SplashScreen(onFinished = { appViewModel.openMenu() })
                is Screen.Menu -> MenuScreen(
                    onPlay = { levelIndex -> appViewModel.startLane(levelIndex) },
                    onLevels = { appViewModel.push(Screen.Levels) },
                    onRules = { appViewModel.push(Screen.Rules) },
                    onSettings = { appViewModel.push(Screen.Settings) }
                )
                is Screen.Game -> GameScreen(
                    levelIndex = target.levelIndex,
                    roundToken = target.token,
                    onRoundFinished = { result -> appViewModel.finishRound(result) },
                    onMenu = { appViewModel.openMenu() }
                )
                is Screen.Result -> GameOverScreen(
                    result = target.result,
                    onPlayAgain = { appViewModel.replayLane() },
                    onNextLane = { levelIndex -> appViewModel.nextLane(levelIndex) },
                    onLevels = { appViewModel.push(Screen.Levels) },
                    onMenu = { appViewModel.openMenu() }
                )
                is Screen.Levels -> LevelSelectPanel(
                    onLane = { levelIndex -> appViewModel.startLane(levelIndex) },
                    onMenu = { appViewModel.openMenu() }
                )
                is Screen.Rules -> RulesPanel(
                    onMenu = { appViewModel.openMenu() }
                )
                is Screen.Settings -> SettingsPanel(
                    onMenu = { appViewModel.openMenu() }
                )
            }
        }
    }
}
