package com.Harfuzu5.Begrab.domain.model

enum class RoundOutcome {
    HOME,
    OVERHEATED
}

data class RoundResult(
    val levelIndex: Int,
    val outcome: RoundOutcome,
    val shaded: Int,
    val stops: Int,
    val adjustmentsUsed: Int,
    val par: Int,
    val stars: Int,
    val newBest: Boolean,
    val nextLaneUnlocked: Boolean
) {
    val perfect: Boolean get() = outcome == RoundOutcome.HOME && shaded == stops
}
