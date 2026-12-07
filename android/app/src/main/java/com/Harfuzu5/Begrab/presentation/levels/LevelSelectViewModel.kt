package com.Harfuzu5.Begrab.presentation.levels

import androidx.lifecycle.ViewModel
import com.Harfuzu5.Begrab.data.sample.SampleData
import com.Harfuzu5.Begrab.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LaneTile(
    val index: Int,
    val stars: Int,
    val best: Int,
    val unlocked: Boolean
)

data class LevelSelectUiState(
    val tiles: List<LaneTile> = emptyList(),
    val totalStars: Int = 0,
    val maxStars: Int = 24
)

class LevelSelectViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val state = MutableStateFlow(LevelSelectUiState())
    val uiState: StateFlow<LevelSelectUiState> = state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val stored = progress.load()
        val tiles = (0 until SampleData.laneCount).map { index ->
            val lane = stored.lanes.getOrNull(index)
            LaneTile(
                index = index,
                stars = lane?.stars ?: 0,
                best = lane?.bestAdjustments ?: 0,
                unlocked = index < stored.unlocked
            )
        }
        state.update {
            it.copy(
                tiles = tiles,
                totalStars = stored.totalStars,
                maxStars = SampleData.maxStars
            )
        }
    }
}
