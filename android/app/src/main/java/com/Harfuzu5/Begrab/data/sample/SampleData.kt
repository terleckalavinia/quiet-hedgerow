package com.Harfuzu5.Begrab.data.sample

import com.Harfuzu5.Begrab.domain.model.LevelSpec

object SampleData {

    val lanes: List<LevelSpec> = listOf(
        LevelSpec(
            index = 0,
            stops = 6,
            adjustments = 9,
            rustCount = 0,
            fallbackStops = listOf(2, 2, 3, 3, 2, 1)
        ),
        LevelSpec(
            index = 1,
            stops = 6,
            adjustments = 8,
            rustCount = 0,
            fallbackStops = listOf(1, 2, 2, 3, 4, 3)
        ),
        LevelSpec(
            index = 2,
            stops = 7,
            adjustments = 9,
            rustCount = 1,
            fallbackStops = listOf(3, 3, 2, 1, 1, 2, 2)
        ),
        LevelSpec(
            index = 3,
            stops = 7,
            adjustments = 8,
            rustCount = 1,
            fallbackStops = listOf(0, 1, 1, 2, 3, 3, 4)
        ),
        LevelSpec(
            index = 4,
            stops = 7,
            adjustments = 7,
            rustCount = 1,
            fallbackStops = listOf(4, 3, 3, 2, 2, 1, 1)
        ),
        LevelSpec(
            index = 5,
            stops = 8,
            adjustments = 8,
            rustCount = 2,
            fallbackStops = listOf(2, 1, 1, 0, 1, 2, 3, 3)
        ),
        LevelSpec(
            index = 6,
            stops = 8,
            adjustments = 7,
            rustCount = 2,
            fallbackStops = listOf(1, 1, 2, 3, 4, 4, 3, 2)
        ),
        LevelSpec(
            index = 7,
            stops = 8,
            adjustments = 6,
            rustCount = 2,
            fallbackStops = listOf(3, 2, 2, 3, 3, 4, 3, 2)
        )
    )

    val laneCount: Int get() = lanes.size

    val maxStars: Int get() = lanes.size * 3

    fun spec(index: Int): LevelSpec = lanes[index.coerceIn(0, lanes.size - 1)]
}
