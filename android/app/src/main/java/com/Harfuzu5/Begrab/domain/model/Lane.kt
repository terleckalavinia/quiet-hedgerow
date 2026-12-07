package com.Harfuzu5.Begrab.domain.model

data class LaneRow(
    val index: Int,
    val stopCol: Int,
    val anchorCol: Int,
    val startTilt: Int,
    val rusted: Boolean
)

data class Lane(
    val levelIndex: Int,
    val rows: List<LaneRow>,
    val adjustments: Int,
    val par: Int,
    val seed: Long
) {
    val stops: Int get() = rows.size
}
