package com.Harfuzu5.Begrab.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.Harfuzu5.Begrab.R

private val laneNameIds = intArrayOf(
    R.string.lane_1,
    R.string.lane_2,
    R.string.lane_3,
    R.string.lane_4,
    R.string.lane_5,
    R.string.lane_6,
    R.string.lane_7,
    R.string.lane_8
)

@Composable
fun laneName(index: Int): String =
    stringResource(id = laneNameIds[index.coerceIn(0, laneNameIds.size - 1)])
