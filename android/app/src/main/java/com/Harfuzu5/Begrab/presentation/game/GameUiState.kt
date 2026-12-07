package com.Harfuzu5.Begrab.presentation.game

import com.Harfuzu5.Begrab.domain.model.RoundResult

data class RowUiState(
    val index: Int,
    val stopCol: Int,
    val anchorCol: Int,
    val tilt: Int,
    val rusted: Boolean,
    val shadeStart: Int,
    val shadeEnd: Int,
    val previewStart: Int,
    val previewEnd: Int,
    val resolved: Boolean,
    val shaded: Boolean
) {
    val hasShade: Boolean get() = shadeEnd >= shadeStart

    val hasPreview: Boolean get() = previewEnd >= previewStart
}

data class GameUiState(
    val ready: Boolean = false,
    val levelIndex: Int = 0,
    val stops: Int = 0,
    val rows: List<RowUiState> = emptyList(),
    val sunStep: Int = 0,
    val flockRow: Int = -1,
    val adjustmentsLeft: Int = 0,
    val adjustmentsUsed: Int = 0,
    val shaded: Int = 0,
    val streak: Int = 0,
    val heat: Int = 0,
    val par: Int = 0,
    val resolving: Boolean = false,
    val canReset: Boolean = false,
    val coachStep: Int = 0,
    val shadePreview: Boolean = true,
    val shadeTexture: Boolean = false,
    val paused: Boolean = false,
    val flashToken: Int = 0,
    val flashShaded: Boolean = false
) {
    val locked: Boolean get() = adjustmentsLeft <= 0

    val upcomingStops: Int get() = (stops - sunStep).coerceAtLeast(0)
}

sealed interface GameEvent {

    data class Finished(val result: RoundResult) : GameEvent
}
