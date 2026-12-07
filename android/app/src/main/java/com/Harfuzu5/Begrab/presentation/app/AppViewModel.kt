package com.Harfuzu5.Begrab.presentation.app

import androidx.lifecycle.ViewModel
import com.Harfuzu5.Begrab.core.navigation.Screen
import com.Harfuzu5.Begrab.domain.model.RoundResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val backStack = mutableListOf<Screen>()

    private val current = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = current.asStateFlow()

    private var roundToken = 0

    private var lastLevelIndex = 0

    fun openMenu() {
        backStack.clear()
        current.value = Screen.Menu
    }

    fun push(target: Screen) {
        val present = current.value
        if (present != Screen.Splash) backStack.add(present)
        current.value = target
    }

    fun startLane(levelIndex: Int) {
        lastLevelIndex = levelIndex
        roundToken += 1
        push(Screen.Game(levelIndex, roundToken))
    }

    fun replayLane() {
        roundToken += 1
        current.value = Screen.Game(lastLevelIndex, roundToken)
    }

    fun nextLane(levelIndex: Int) {
        lastLevelIndex = levelIndex
        roundToken += 1
        current.value = Screen.Game(levelIndex, roundToken)
    }

    fun finishRound(result: RoundResult) {
        current.value = Screen.Result(result)
    }

    fun back() {
        val previous = backStack.removeLastOrNull()
        current.value = previous ?: Screen.Menu
    }
}
