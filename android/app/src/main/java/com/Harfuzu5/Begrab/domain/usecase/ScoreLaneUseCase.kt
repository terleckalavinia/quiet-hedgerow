package com.Harfuzu5.Begrab.domain.usecase

import com.Harfuzu5.Begrab.domain.model.RoundOutcome

class ScoreLaneUseCase {

    operator fun invoke(
        outcome: RoundOutcome,
        heat: Int,
        adjustmentsUsed: Int,
        par: Int
    ): Int = when {
        outcome != RoundOutcome.HOME -> 0
        heat == 0 && adjustmentsUsed <= par -> 3
        heat == 0 -> 2
        else -> 1
    }
}
