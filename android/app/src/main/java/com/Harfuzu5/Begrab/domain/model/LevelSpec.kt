package com.Harfuzu5.Begrab.domain.model

data class LevelSpec(
    val index: Int,
    val stops: Int,
    val adjustments: Int,
    val rustCount: Int,
    val fallbackStops: List<Int>
)
