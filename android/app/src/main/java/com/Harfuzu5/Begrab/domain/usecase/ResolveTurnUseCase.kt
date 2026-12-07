package com.Harfuzu5.Begrab.domain.usecase

import com.Harfuzu5.Begrab.core.config.GameConfig
import com.Harfuzu5.Begrab.domain.model.LaneRow

class ResolveTurnUseCase {

    fun span(anchorCol: Int, tilt: Int, sunStep: Int): IntRange {
        val start = anchorCol + tilt + GameConfig.sunOffset(sunStep)
        val end = start + GameConfig.sunSpread(sunStep) - 1
        val low = start.coerceAtLeast(0)
        val high = end.coerceAtMost(GameConfig.COLS - 1)
        return if (low > high) IntRange.EMPTY else low..high
    }

    fun covers(anchorCol: Int, tilt: Int, sunStep: Int, stopCol: Int): Boolean =
        span(anchorCol, tilt, sunStep).contains(stopCol)

    fun covers(row: LaneRow, tilt: Int, sunStep: Int): Boolean =
        covers(row.anchorCol, tilt, sunStep, row.stopCol)

    fun tilts(): List<Int> =
        (0 until GameConfig.TILT_STATES).map { GameConfig.TILT_MIN + it }

    fun coveringTilts(anchorCol: Int, sunStep: Int, stopCol: Int): List<Int> =
        tilts().filter { covers(anchorCol, it, sunStep, stopCol) }

    fun nextTilt(tilt: Int): Int = shiftTilt(tilt, 1)

    fun shiftTilt(tilt: Int, notches: Int): Int {
        val raw = tilt - GameConfig.TILT_MIN + notches
        val states = GameConfig.TILT_STATES
        return GameConfig.TILT_MIN + (((raw % states) + states) % states)
    }

    fun notchCost(from: Int, to: Int): Int {
        val raw = to - from
        val states = GameConfig.TILT_STATES
        return ((raw % states) + states) % states
    }

    fun cheapestCost(from: Int, covering: List<Int>): Int? {
        if (covering.isEmpty()) return null
        return covering.minOf { notchCost(from, it) }
    }

    fun rowCost(row: LaneRow): Int? =
        cheapestCost(row.startTilt, coveringTilts(row.anchorCol, row.index, row.stopCol))
}
