package com.Harfuzu5.Begrab.core.navigation

import com.Harfuzu5.Begrab.domain.model.RoundResult

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data object Levels : Screen

    data object Rules : Screen

    data object Settings : Screen

    data class Game(val levelIndex: Int, val token: Int) : Screen

    data class Result(val result: RoundResult) : Screen
}
