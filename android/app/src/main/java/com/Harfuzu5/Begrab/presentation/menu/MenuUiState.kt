package com.Harfuzu5.Begrab.presentation.menu

data class MenuUiState(
    val unlocked: Int = 1,
    val laneCount: Int = 8,
    val totalStars: Int = 0,
    val maxStars: Int = 24,
    val bestLane: Int = 0
) {
    val nextLaneIndex: Int get() = (unlocked - 1).coerceAtLeast(0)
}
