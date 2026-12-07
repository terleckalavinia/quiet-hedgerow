package com.Harfuzu5.Begrab.data.repository

import com.Harfuzu5.Begrab.data.local.PreferencesStore
import com.Harfuzu5.Begrab.data.sample.SampleData
import com.Harfuzu5.Begrab.domain.model.LaneProgress
import com.Harfuzu5.Begrab.domain.model.Progress
import com.Harfuzu5.Begrab.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val store: PreferencesStore) : ProgressRepository {

    override fun load(): Progress {
        val unlocked = store.readInt(KEY_UNLOCKED, 1).coerceIn(1, SampleData.laneCount)
        val lanes = (0 until SampleData.laneCount).map { index ->
            LaneProgress(
                stars = store.readInt(KEY_STARS + index, 0).coerceIn(0, 3),
                bestAdjustments = store.readInt(KEY_BEST + index, 0).coerceAtLeast(0)
            )
        }
        return Progress(unlocked = unlocked, lanes = lanes)
    }

    override fun record(
        levelIndex: Int,
        stars: Int,
        adjustmentsUsed: Int,
        cleared: Boolean
    ): Progress {
        val previousStars = store.readInt(KEY_STARS + levelIndex, 0)
        if (stars > previousStars) store.writeInt(KEY_STARS + levelIndex, stars)
        if (cleared) {
            val previousBest = store.readInt(KEY_BEST + levelIndex, 0)
            if (previousBest == 0 || adjustmentsUsed < previousBest) {
                store.writeInt(KEY_BEST + levelIndex, adjustmentsUsed.coerceAtLeast(1))
            }
            val unlocked = store.readInt(KEY_UNLOCKED, 1)
            val reached = (levelIndex + 2).coerceAtMost(SampleData.laneCount)
            if (reached > unlocked) store.writeInt(KEY_UNLOCKED, reached)
        }
        return load()
    }

    override fun clear(): Progress {
        store.removeByPrefix(KEY_STARS)
        store.removeByPrefix(KEY_BEST)
        store.writeInt(KEY_UNLOCKED, 1)
        return load()
    }

    private companion object {
        const val KEY_UNLOCKED = "lane_unlocked"
        const val KEY_STARS = "lane_stars_"
        const val KEY_BEST = "lane_best_"
    }
}
