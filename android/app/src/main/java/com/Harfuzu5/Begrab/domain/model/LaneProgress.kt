package com.Harfuzu5.Begrab.domain.model

data class LaneProgress(
    val stars: Int,
    val bestAdjustments: Int
)

data class Progress(
    val unlocked: Int,
    val lanes: List<LaneProgress>
) {
    val totalStars: Int get() = lanes.sumOf { it.stars }

    val bestLane: Int
        get() = lanes.filter { it.bestAdjustments > 0 }.minOfOrNull { it.bestAdjustments } ?: 0
}
