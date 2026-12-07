package com.Harfuzu5.Begrab.presentation.menu

import androidx.lifecycle.ViewModel
import com.Harfuzu5.Begrab.data.sample.SampleData
import com.Harfuzu5.Begrab.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val state = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val stored = progress.load()
        state.update {
            it.copy(
                unlocked = stored.unlocked,
                laneCount = SampleData.laneCount,
                totalStars = stored.totalStars,
                maxStars = SampleData.maxStars,
                bestLane = stored.bestLane
            )
        }
    }
}
