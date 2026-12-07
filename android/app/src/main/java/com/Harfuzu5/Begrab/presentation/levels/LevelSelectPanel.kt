package com.Harfuzu5.Begrab.presentation.levels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Harfuzu5.Begrab.R
import com.Harfuzu5.Begrab.core.di.ServiceLocator
import com.Harfuzu5.Begrab.core.theme.CanvasSeam
import com.Harfuzu5.Begrab.core.theme.CanvasSurface
import com.Harfuzu5.Begrab.core.theme.Clay
import com.Harfuzu5.Begrab.core.theme.SunGold
import com.Harfuzu5.Begrab.core.theme.TextPrimary
import com.Harfuzu5.Begrab.core.theme.TextSecondary
import com.Harfuzu5.Begrab.core.ui.ScreenBackground
import com.Harfuzu5.Begrab.core.ui.ScreenHeader
import com.Harfuzu5.Begrab.core.ui.SecondaryButton
import com.Harfuzu5.Begrab.core.ui.StarRow
import com.Harfuzu5.Begrab.core.ui.laneName

private val PanelOverlay = listOf(
    Color(0x7AF2EAD8),
    Color(0xD1E8DDC4),
    Color(0xEBD8C9A8)
)

@Composable
fun LevelSelectPanel(onLane: (Int) -> Unit, onMenu: () -> Unit) {
    val levelViewModel: LevelSelectViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by levelViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        levelViewModel.refresh()
    }

    ScreenBackground(overlay = PanelOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(id = R.string.levels_title),
                subtitle = stringResource(id = R.string.levels_subtitle)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (state.totalStars > 0) {
                        stringResource(id = R.string.fmt_pair, state.totalStars, state.maxStars)
                    } else {
                        stringResource(id = R.string.no_stars_yet)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                val rows = state.tiles.chunked(2)
                for (pair in rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (tile in pair) {
                            LaneCard(
                                tile = tile,
                                onLane = onLane,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
            ) {
                SecondaryButton(
                    text = stringResource(id = R.string.cta_menu),
                    onClick = onMenu,
                    icon = painterResource(id = R.drawable.icon_home),
                    height = 56,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun LaneCard(tile: LaneTile, onLane: (Int) -> Unit, modifier: Modifier = Modifier) {
    val stateLabel = if (tile.unlocked) {
        stringResource(id = R.string.a11y_lane_open)
    } else {
        stringResource(id = R.string.a11y_lane_locked)
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CanvasSurface.copy(alpha = if (tile.unlocked) 0.96f else 0.68f),
        border = BorderStroke(1.dp, CanvasSeam),
        shadowElevation = if (tile.unlocked) 8.dp else 2.dp,
        modifier = modifier
            .height(132.dp)
            .semantics { stateDescription = stateLabel }
            .clickable(enabled = tile.unlocked) { onLane(tile.index) }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.sprite_5),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .size(34.dp)
                    .alpha(if (tile.unlocked) 0.55f else 0.25f)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(id = R.string.lane_tile_label, tile.index + 1),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    text = laneName(tile.index),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (tile.unlocked) TextPrimary else TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (tile.unlocked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StarRow(earned = tile.stars, total = 3, size = 14)
                        if (tile.best > 0) {
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = stringResource(id = R.string.lane_best, tile.best),
                                style = MaterialTheme.typography.labelSmall,
                                color = SunGold
                            )
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_lock),
                            contentDescription = null,
                            tint = Clay,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(id = R.string.locked_lane_hint, tile.index),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
