package com.Harfuzu5.Begrab.presentation.game

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Harfuzu5.Begrab.R
import com.Harfuzu5.Begrab.core.config.GameConfig
import com.Harfuzu5.Begrab.core.theme.CanvasSeam
import com.Harfuzu5.Begrab.core.theme.Cream
import com.Harfuzu5.Begrab.core.theme.SunGold
import com.Harfuzu5.Begrab.core.theme.TextPrimary
import com.Harfuzu5.Begrab.core.theme.TextSecondary

@Composable
fun SunDial(sunStep: Int, stops: Int, modifier: Modifier = Modifier) {
    val progress = if (stops <= 1) 0f else (sunStep.toFloat() / (stops - 1).toFloat()).coerceIn(0f, 1f)
    val slide by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = GameConfig.SHADOW_SHIFT_MS, easing = EaseInOutCubic),
        label = "sunSlide"
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
        ) {
            val travel = maxWidth - 30.dp
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.width * 0.6f
                val centerY = size.height + radius * 0.52f
                val steps = 36
                var previous: Offset? = null
                for (index in 0..steps) {
                    val t = index / steps.toFloat()
                    val x = size.width * t
                    val normalized = (t - 0.5f) * 2f
                    val y = centerY - radius * (1f - normalized * normalized) * 0.42f - radius * 0.1f
                    val point = Offset(x, y)
                    val from = previous
                    if (from != null) {
                        drawLine(
                            color = CanvasSeam,
                            start = from,
                            end = point,
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                    }
                    previous = point
                }
            }
            Image(
                painter = painterResource(id = R.drawable.sprite_4),
                contentDescription = stringResource(id = R.string.a11y_sun),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = travel * slide)
                    .size(30.dp)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            for (index in 0 until 3) {
                val step = sunStep + index
                val active = index == 0
                Box(
                    modifier = Modifier
                        .size(width = 30.dp, height = 24.dp)
                        .background(
                            color = if (active) SunGold else Cream.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = CanvasSeam,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = offsetLabel(step, stops),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) TextPrimary else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun offsetLabel(step: Int, stops: Int): String {
    if (step >= stops) return "-"
    val value = GameConfig.sunOffset(step)
    return when {
        value > 0 -> "+" + value
        else -> value.toString()
    }
}
