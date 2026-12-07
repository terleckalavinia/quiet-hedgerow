package com.Harfuzu5.Begrab.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.Harfuzu5.Begrab.R
import com.Harfuzu5.Begrab.core.theme.CanvasSeam
import com.Harfuzu5.Begrab.core.theme.Clay
import com.Harfuzu5.Begrab.core.theme.ClayDeep

@Composable
fun HeatPips(heat: Int, max: Int, modifier: Modifier = Modifier) {
    val description = stringResource(id = R.string.a11y_heat, heat, max)
    Row(
        modifier = modifier.semantics {
            contentDescription = description
            liveRegion = LiveRegionMode.Polite
        },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until max) {
            val spent = index < heat
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        color = if (spent) Clay else CanvasSeam,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .border(
                        width = if (spent) 2.dp else 1.dp,
                        color = if (spent) ClayDeep else CanvasSeam,
                        shape = RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}
