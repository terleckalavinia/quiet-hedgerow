package com.Harfuzu5.Begrab.domain.usecase

import com.Harfuzu5.Begrab.core.config.GameConfig
import com.Harfuzu5.Begrab.domain.model.Lane
import com.Harfuzu5.Begrab.domain.model.LaneRow
import com.Harfuzu5.Begrab.domain.model.LevelSpec
import kotlin.random.Random

class GenerateLaneUseCase(private val resolve: ResolveTurnUseCase) {

    operator fun invoke(spec: LevelSpec, attempt: Int): Lane {
        for (step in 0 until GameConfig.GENERATION_ATTEMPTS) {
            val seed = spec.index * 7919L xor ((attempt + step + 1) * 104729L)
            val candidate = build(spec, seed)
            if (candidate != null && verified(candidate, spec)) return candidate
        }
        return fallback(spec)
    }

    private fun build(spec: LevelSpec, seed: Long): Lane? {
        val random = Random(seed)
        val rusted = pickRusted(spec, random)
        val rows = ArrayList<LaneRow>(spec.stops)
        var stopCol = random.nextInt(GameConfig.COLS)
        var par = 0
        for (index in 0 until spec.stops) {
            if (index > 0) {
                stopCol = (stopCol + random.nextInt(3) - 1).coerceIn(0, GameConfig.COLS - 1)
            }
            val blind = index < GameConfig.BLIND_LOSS_ROWS
            val isRusted = rusted.contains(index)
            val blindLeft = (GameConfig.BLIND_LOSS_ROWS - index - 1).coerceAtLeast(0)
            val budget = (spec.adjustments - par - blindLeft).coerceAtLeast(0)
            val cap = when {
                isRusted -> 0
                blind -> minOf(2, budget)
                else -> minOf(1, budget)
            }
            if (blind && cap < 1) return null
            val row = placeRow(index, stopCol, blind, isRusted, cap, random) ?: return null
            par += resolve.rowCost(row) ?: return null
            rows.add(row)
        }
        if (par < GameConfig.BLIND_LOSS_ROWS || par > spec.adjustments) return null
        return Lane(
            levelIndex = spec.index,
            rows = rows,
            adjustments = spec.adjustments,
            par = par,
            seed = seed
        )
    }

    private fun placeRow(
        index: Int,
        stopCol: Int,
        blind: Boolean,
        isRusted: Boolean,
        cap: Int,
        random: Random
    ): LaneRow? {
        val anchors = (0 until GameConfig.COLS).shuffled(random)
        for (anchor in anchors) {
            val covering = resolve.coveringTilts(anchor, index, stopCol)
            if (covering.isEmpty()) continue
            val options = resolve.tilts().filter { tilt ->
                val cost = resolve.cheapestCost(tilt, covering) ?: return@filter false
                val uncovered = !covering.contains(tilt)
                cost <= cap && (!blind || uncovered) && (!isRusted || !uncovered)
            }
            if (options.isEmpty()) continue
            return LaneRow(
                index = index,
                stopCol = stopCol,
                anchorCol = anchor,
                startTilt = options[random.nextInt(options.size)],
                rusted = isRusted
            )
        }
        return null
    }

    private fun pickRusted(spec: LevelSpec, random: Random): Set<Int> {
        if (spec.rustCount <= 0) return emptySet()
        val pool = (GameConfig.BLIND_LOSS_ROWS until spec.stops).toMutableList()
        val picked = LinkedHashSet<Int>()
        var left = spec.rustCount
        while (left > 0 && pool.isNotEmpty()) {
            picked.add(pool.removeAt(random.nextInt(pool.size)))
            left -= 1
        }
        return picked
    }

    private fun verified(lane: Lane, spec: LevelSpec): Boolean {
        var par = 0
        for (row in lane.rows) {
            val coveredAtStart = resolve.covers(row, row.startTilt, row.index)
            if (row.index < GameConfig.BLIND_LOSS_ROWS && coveredAtStart) return false
            if (row.rusted && !coveredAtStart) return false
            par += resolve.rowCost(row) ?: return false
        }
        return par == lane.par && par <= spec.adjustments
    }

    private fun fallback(spec: LevelSpec): Lane {
        val rows = ArrayList<LaneRow>(spec.stops)
        var par = 0
        for (index in 0 until spec.stops) {
            val stopCol = spec.fallbackStops[index % spec.fallbackStops.size]
            val anchor = (stopCol - GameConfig.sunOffset(index)).coerceIn(0, GameConfig.COLS - 1)
            val covering = resolve.coveringTilts(anchor, index, stopCol)
            val base = covering.firstOrNull() ?: 0
            val startTilt = if (index < GameConfig.BLIND_LOSS_ROWS) {
                resolve.shiftTilt(base, -2)
            } else {
                base
            }
            val row = LaneRow(
                index = index,
                stopCol = stopCol,
                anchorCol = anchor,
                startTilt = startTilt,
                rusted = false
            )
            par += resolve.rowCost(row) ?: 0
            rows.add(row)
        }
        return Lane(
            levelIndex = spec.index,
            rows = rows,
            adjustments = spec.adjustments,
            par = par.coerceIn(1, spec.adjustments),
            seed = spec.index.toLong()
        )
    }
}
