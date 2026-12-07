package com.Harfuzu5.Begrab.presentation.gameover

import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Harfuzu5.Begrab.R
import com.Harfuzu5.Begrab.core.config.GameConfig
import com.Harfuzu5.Begrab.core.di.ServiceLocator
import com.Harfuzu5.Begrab.core.theme.Clay
import com.Harfuzu5.Begrab.core.theme.Cream
import com.Harfuzu5.Begrab.core.theme.Sage
import com.Harfuzu5.Begrab.core.theme.SageDeep
import com.Harfuzu5.Begrab.core.theme.SunGold
import com.Harfuzu5.Begrab.core.theme.TextOnDark
import com.Harfuzu5.Begrab.core.theme.TextOnDarkMuted
import com.Harfuzu5.Begrab.core.ui.GlassCard
import com.Harfuzu5.Begrab.core.ui.PrimaryButton
import com.Harfuzu5.Begrab.core.ui.ScreenBackground
import com.Harfuzu5.Begrab.core.ui.SecondaryButton
import com.Harfuzu5.Begrab.core.ui.StarRow
import com.Harfuzu5.Begrab.core.ui.StatCard
import com.Harfuzu5.Begrab.core.ui.laneName
import com.Harfuzu5.Begrab.domain.model.RoundOutcome
import com.Harfuzu5.Begrab.domain.model.RoundResult

private val WinOverlay = listOf(
    Color(0x4D7FA46B),
    Color(0x993B2F21),
    Color(0xBC2E2419)
)

private val LossOverlay = listOf(
    Color(0x57D97B4D),
    Color(0xA34A3826),
    Color(0xC92E2419)
)

@Composable
fun GameOverScreen(
    result: RoundResult,
    onPlayAgain: () -> Unit,
    onNextLane: (Int) -> Unit,
    onLevels: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by gameOverViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        gameOverViewModel.refresh()
    }

    var settled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        settled = true
    }
    val starScale by animateFloatAsState(
        targetValue = if (settled) 1f else 0.6f,
        animationSpec = tween(durationMillis = 520, easing = EaseOutBack),
        label = "resultStars"
    )

    val won = result.outcome == RoundOutcome.HOME
    val banner = when {
        result.perfect -> stringResource(id = R.string.result_perfect)
        won -> stringResource(id = R.string.result_home)
        else -> stringResource(id = R.string.result_hot)
    }
    val caption = if (won) {
        stringResource(id = R.string.result_caption_home)
    } else {
        stringResource(id = R.string.result_caption_hot)
    }

    ScreenBackground(overlay = if (won) WinOverlay else LossOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(
                    id = R.string.header_lane,
                    result.levelIndex + 1,
                    laneName(result.levelIndex)
                ),
                style = MaterialTheme.typography.labelLarge,
                color = TextOnDarkMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = banner,
                style = MaterialTheme.typography.displaySmall,
                color = TextOnDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(16.dp))
            StarRow(
                earned = result.stars,
                total = GameConfig.MAX_STARS_PER_LANE,
                size = 40,
                modifier = Modifier.scale(starScale)
            )
            Spacer(modifier = Modifier.height(18.dp))
            ResultArt(won = won)
            Spacer(modifier = Modifier.height(18.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        caption = stringResource(id = R.string.stat_shaded),
                        value = stringResource(
                            id = R.string.fmt_pair,
                            result.shaded,
                            result.stops
                        ),
                        accent = SunGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        caption = stringResource(id = R.string.stat_adjustments_used),
                        value = stringResource(id = R.string.fmt_count, result.adjustmentsUsed),
                        accent = Clay,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        caption = stringResource(id = R.string.stat_par),
                        value = stringResource(id = R.string.fmt_count, result.par),
                        accent = Sage,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextOnDarkMuted,
                    textAlign = TextAlign.Center
                )
                if (state.totalStars > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(
                            id = R.string.fmt_pair,
                            state.totalStars,
                            state.maxStars
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = SunGold
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            PrimaryButton(
                text = stringResource(id = R.string.cta_play_again),
                onClick = onPlayAgain,
                icon = painterResource(id = R.drawable.ic_play),
                gradient = listOf(Sage, SageDeep),
                glow = SageDeep
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (result.nextLaneUnlocked && result.levelIndex + 1 < state.laneCount) {
                    SecondaryButton(
                        text = stringResource(id = R.string.cta_next_lane),
                        onClick = { onNextLane(result.levelIndex + 1) },
                        icon = painterResource(id = R.drawable.ic_play),
                        modifier = Modifier.weight(1.2f)
                    )
                }
                SecondaryButton(
                    text = stringResource(id = R.string.cta_levels),
                    onClick = onLevels,
                    icon = painterResource(id = R.drawable.ic_grid),
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(id = R.string.cta_menu),
                    onClick = onMenu,
                    icon = painterResource(id = R.drawable.icon_home),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ResultArt(won: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp),
        contentAlignment = Alignment.Center
    ) {
        if (won) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sprite_3),
                    contentDescription = stringResource(id = R.string.a11y_coop),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(92.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Image(
                    painter = painterResource(id = R.drawable.sprite_1),
                    contentDescription = stringResource(id = R.string.a11y_flock),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(76.dp)
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sprite_4),
                    contentDescription = stringResource(id = R.string.a11y_sun),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(84.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Image(
                    painter = painterResource(id = R.drawable.sprite_5),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(64.dp)
                )
            }
        }
    }
}
