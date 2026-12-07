package com.Harfuzu5.Begrab.presentation.game

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Harfuzu5.Begrab.R
import com.Harfuzu5.Begrab.core.config.GameConfig
import com.Harfuzu5.Begrab.core.theme.BarkDeep
import com.Harfuzu5.Begrab.core.theme.BarkMid
import com.Harfuzu5.Begrab.core.theme.CanvasSeam
import com.Harfuzu5.Begrab.core.theme.CanvasSurface
import com.Harfuzu5.Begrab.core.theme.Clay
import com.Harfuzu5.Begrab.core.theme.PackedEarth
import com.Harfuzu5.Begrab.core.theme.PackedEarthRing
import com.Harfuzu5.Begrab.core.theme.Sage
import com.Harfuzu5.Begrab.core.theme.SunGold
import com.Harfuzu5.Begrab.core.theme.Wood

private val BoardPad = 8.dp
private val BoardBorder = 2.dp
private val BoardFrame = BoardPad + BoardBorder

@Composable
fun LaneBoard(
    state: GameUiState,
    onTiltAwning: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val rows = state.rows.size.coerceAtLeast(1)
        val widthCap = minOf(maxWidth - 32.dp, 380.dp)
        val byWidth = (widthCap - BoardFrame * 2) / GameConfig.COLS
        val byHeight = (maxHeight - BoardFrame * 2) / rows
        val cell = minOf(byWidth, byHeight).coerceIn(34.dp, 72.dp)
        val boardWidth = cell * GameConfig.COLS + BoardFrame * 2
        val boardHeight = cell * rows + BoardFrame * 2

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CanvasSurface,
            border = BorderStroke(BoardBorder, PackedEarthRing),
            shadowElevation = 12.dp,
            modifier = Modifier
                .width(boardWidth)
                .height(boardHeight)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLane(state = state, rows = rows, cell = cell.toPx(), frame = BoardFrame.toPx())
                }
                for (row in state.rows) {
                    AwningPiece(
                        row = row,
                        rows = rows,
                        cell = cell,
                        locked = state.locked || state.resolving,
                        onTiltAwning = onTiltAwning
                    )
                }
                CoopPiece(state = state, rows = rows, cell = cell)
                FlockPiece(state = state, rows = rows, cell = cell)
            }
        }
    }
}

@Composable
private fun AwningPiece(
    row: RowUiState,
    rows: Int,
    cell: Dp,
    locked: Boolean,
    onTiltAwning: (Int) -> Unit
) {
    val tiltAngle by animateFloatAsState(
        targetValue = row.tilt * 9f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "awningTilt"
    )
    val shift by animateDpAsState(
        targetValue = cell * 0.34f * row.tilt,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "awningShift"
    )
    val target = (cell.value.coerceAtLeast(48f)).dp
    val baseX = BoardFrame + cell * row.anchorCol + cell / 2
    val baseY = BoardFrame + cell * (rows - 1 - row.index) + cell / 2
    val description = if (row.rusted) {
        stringResource(id = R.string.a11y_awning_rusted, row.index + 1)
    } else {
        stringResource(id = R.string.a11y_awning_free, row.index + 1, row.tilt)
    }
    Box(
        modifier = Modifier
            .offset(x = baseX - target / 2 + shift, y = baseY - target / 2)
            .size(target)
            .semantics { contentDescription = description }
            .clickable(enabled = !row.rusted && !row.resolved && !locked) {
                onTiltAwning(row.index)
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(cell * 0.46f)
                .align(Alignment.BottomCenter)
                .offset(y = (-2).dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = Wood)
            }
        }
        Image(
            painter = painterResource(id = R.drawable.sprite_2),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(cell * 1.05f)
                .height(cell * 0.46f)
                .rotate(tiltAngle)
                .alpha(if (row.rusted) 0.72f else 1f)
        )
        if (row.rusted) {
            Icon(
                painter = painterResource(id = R.drawable.ic_lock),
                contentDescription = null,
                tint = BarkDeep,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(14.dp)
            )
        }
    }
}

@Composable
private fun CoopPiece(state: GameUiState, rows: Int, cell: Dp) {
    val top = state.rows.lastOrNull() ?: return
    val size = cell * 1.1f
    val x = BoardFrame + cell * top.stopCol + cell / 2 - size / 2
    val y = BoardFrame + cell * (rows - 1 - top.index) + cell / 2 - size / 2
    Image(
        painter = painterResource(id = R.drawable.sprite_3),
        contentDescription = stringResource(id = R.string.a11y_coop),
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .offset(x = x, y = y)
            .size(size)
            .alpha(0.92f)
    )
}

@Composable
private fun FlockPiece(state: GameUiState, rows: Int, cell: Dp) {
    val index = state.flockRow.coerceIn(-1, rows - 1)
    val row = state.rows.getOrNull(index.coerceAtLeast(0)) ?: return
    val width = cell * 0.86f
    val targetY = BoardFrame + cell * (rows - 1 - index) + cell / 2 - width / 2
    val restY = BoardFrame + cell * rows - width / 2
    val y by animateDpAsState(
        targetValue = if (index < 0) restY else targetY,
        animationSpec = tween(
            durationMillis = GameConfig.FLOCK_WALK_MS,
            easing = EaseInOutCubic
        ),
        label = "flockWalk"
    )
    val x by animateDpAsState(
        targetValue = BoardFrame + cell * row.stopCol + cell / 2 - width / 2,
        animationSpec = tween(
            durationMillis = GameConfig.FLOCK_WALK_MS,
            easing = EaseInOutCubic
        ),
        label = "flockLane"
    )
    Image(
        painter = painterResource(id = R.drawable.sprite_1),
        contentDescription = stringResource(id = R.string.a11y_flock),
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .offset(x = x, y = y)
            .size(width)
    )
}

private fun DrawScope.drawLane(state: GameUiState, rows: Int, cell: Float, frame: Float) {
    val boardWidth = cell * GameConfig.COLS
    val rut = cell / 3f
    var line = frame
    while (line < frame + cell * rows) {
        drawLine(
            color = CanvasSeam.copy(alpha = 0.5f),
            start = Offset(frame, line),
            end = Offset(frame + boardWidth, line),
            strokeWidth = 1.5f
        )
        line += rut
    }
    for (row in state.rows) {
        val top = frame + cell * (rows - 1 - row.index)
        if (row.hasShade) {
            val left = frame + cell * row.shadeStart
            val spanWidth = cell * (row.shadeEnd - row.shadeStart + 1)
            drawRoundRect(
                color = BarkMid.copy(alpha = 0.52f),
                topLeft = Offset(left, top + cell * 0.06f),
                size = Size(spanWidth, cell * 0.88f),
                cornerRadius = CornerRadius(cell * 0.12f, cell * 0.12f)
            )
            if (state.shadeTexture) {
                drawHatch(left, top + cell * 0.06f, spanWidth, cell * 0.88f, cell)
            }
        }
        if (state.shadePreview && !row.resolved && row.index >= state.sunStep && row.hasPreview) {
            val left = frame + cell * row.previewStart
            val spanWidth = cell * (row.previewEnd - row.previewStart + 1)
            drawRoundRect(
                color = BarkDeep.copy(alpha = 0.32f),
                topLeft = Offset(left + 2f, top + cell * 0.1f),
                size = Size(spanWidth - 4f, cell * 0.8f),
                cornerRadius = CornerRadius(cell * 0.12f, cell * 0.12f),
                style = Stroke(
                    width = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
            )
        }
        val centerX = frame + cell * row.stopCol + cell / 2f
        val centerY = top + cell / 2f
        val radius = cell * 0.31f
        val discColor = when {
            row.resolved && row.shaded -> Sage
            row.resolved -> Clay
            else -> PackedEarth
        }
        drawCircle(color = discColor, radius = radius, center = Offset(centerX, centerY))
        drawCircle(
            color = PackedEarthRing,
            radius = radius,
            center = Offset(centerX, centerY),
            style = Stroke(width = 2f)
        )
        if (!row.resolved && row.index == state.sunStep) {
            drawCircle(
                color = SunGold,
                radius = radius + cell * 0.1f,
                center = Offset(centerX, centerY),
                style = Stroke(width = 3.5f)
            )
        }
        if (state.shadeTexture && row.hasShade &&
            row.stopCol >= row.shadeStart && row.stopCol <= row.shadeEnd
        ) {
            drawCheck(centerX, centerY, radius * 0.7f)
        }
    }
}

private fun DrawScope.drawHatch(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    cell: Float
) {
    val pitch = cell * 0.22f
    var start = left - height
    while (start < left + width) {
        val x1 = start.coerceIn(left, left + width)
        val x2 = (start + height).coerceIn(left, left + width)
        if (x2 > x1) {
            drawLine(
                color = BarkDeep.copy(alpha = 0.3f),
                start = Offset(x1, top + height - (x1 - start)),
                end = Offset(x2, top + height - (x2 - start)),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
        start += pitch
    }
}

private fun DrawScope.drawCheck(centerX: Float, centerY: Float, size: Float) {
    drawLine(
        color = BarkDeep,
        start = Offset(centerX - size * 0.6f, centerY),
        end = Offset(centerX - size * 0.1f, centerY + size * 0.5f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = BarkDeep,
        start = Offset(centerX - size * 0.1f, centerY + size * 0.5f),
        end = Offset(centerX + size * 0.65f, centerY - size * 0.5f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
}
