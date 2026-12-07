package com.Harfuzu5.Begrab.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Harfuzu5.Begrab.domain.repository.ProgressRepository
import com.Harfuzu5.Begrab.domain.repository.SettingsRepository
import com.Harfuzu5.Begrab.domain.usecase.GenerateLaneUseCase
import com.Harfuzu5.Begrab.domain.usecase.ResolveTurnUseCase
import com.Harfuzu5.Begrab.domain.usecase.ScoreLaneUseCase
import com.Harfuzu5.Begrab.presentation.app.AppViewModel
import com.Harfuzu5.Begrab.presentation.game.GameViewModel
import com.Harfuzu5.Begrab.presentation.gameover.GameOverViewModel
import com.Harfuzu5.Begrab.presentation.levels.LevelSelectViewModel
import com.Harfuzu5.Begrab.presentation.menu.MenuViewModel
import com.Harfuzu5.Begrab.presentation.settings.SettingsViewModel
import com.Harfuzu5.Begrab.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository
) : ViewModelProvider.Factory {

    private val resolveTurn = ResolveTurnUseCase()

    private val generateLane = GenerateLaneUseCase(resolveTurn)

    private val scoreLane = ScoreLaneUseCase()

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(progress)
            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(progress, settings, generateLane, resolveTurn, scoreLane)
            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(progress)
            modelClass.isAssignableFrom(LevelSelectViewModel::class.java) ->
                LevelSelectViewModel(progress)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(progress, settings)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
