package com.Harfuzu5.Begrab.core.config

object GameConfig {

    const val LOADER_DURATION_MS = 8000L

    const val COLS = 5

    const val MAX_HEAT = 3

    const val TILT_STATES = 5

    const val TILT_MIN = -2

    const val STREAK_REFUND_AT = 3

    const val GENERATION_ATTEMPTS = 20

    const val BLIND_LOSS_ROWS = 3

    const val SHADOW_SHIFT_MS = 420

    const val FLOCK_WALK_MS = 520

    const val FLASH_MS = 260L

    const val MAX_STARS_PER_LANE = 3

    val SUN_OFFSET = intArrayOf(2, 1, 1, 0, 0, -1, -1, -2)

    val SUN_SPREAD = intArrayOf(2, 2, 1, 1, 1, 1, 2, 2)

    fun sunOffset(step: Int): Int = SUN_OFFSET[step.coerceIn(0, SUN_OFFSET.size - 1)]

    fun sunSpread(step: Int): Int = SUN_SPREAD[step.coerceIn(0, SUN_SPREAD.size - 1)]
}
