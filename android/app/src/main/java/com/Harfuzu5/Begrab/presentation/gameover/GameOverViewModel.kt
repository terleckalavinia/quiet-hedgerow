package com.Harfuzu5.Begrab.presentation.gameover

import androidx.lifecycle.ViewModel
import com.Harfuzu5.Begrab.data.sample.SampleData
import com.Harfuzu5.Begrab.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GameOverUiState(
    val totalStars: Int = 0,
    val maxStars: Int = 24,
    val unlocked: Int = 1,
    val laneCount: Int = 8
)

class GameOverViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val state = MutableStateFlow(GameOverUiState())
    val uiState: StateFlow<GameOverUiState> = state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val stored = progress.load()
        state.update {
            it.copy(
                totalStars = stored.totalStars,
                maxStars = SampleData.maxStars,
                unlocked = stored.unlocked,
                laneCount = SampleData.laneCount
            )
        }
    }
}
