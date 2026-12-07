package com.Harfuzu5.Begrab.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.Harfuzu5.Begrab.core.theme.CanvasSeam
import com.Harfuzu5.Begrab.core.theme.Clay
import com.Harfuzu5.Begrab.core.theme.ClayDeep
import com.Harfuzu5.Begrab.core.theme.Cream
import com.Harfuzu5.Begrab.core.theme.Sage
import com.Harfuzu5.Begrab.core.theme.SunGold
import com.Harfuzu5.Begrab.core.theme.TextPrimary
import com.Harfuzu5.Begrab.core.theme.TextSecondary
import com.Harfuzu5.Begrab.core.ui.PrimaryButton
import com.Harfuzu5.Begrab.core.ui.ScreenBackground
import com.Harfuzu5.Begrab.core.ui.ScreenHeader
import com.Harfuzu5.Begrab.core.ui.SecondaryButton
import com.Harfuzu5.Begrab.core.ui.StatCard
import com.Harfuzu5.Begrab.core.ui.laneName
import com.Harfuzu5.Begrab.domain.model.RoundResult
import com.Harfuzu5.Begrab.presentation.dialog.PauseDialog

private val GameOverlay = listOf(
    Color(0x9EF2EAD8),
    Color(0xCCE8DDC4),
    Color(0xE6D8C9A8)
)

@Composable
fun GameScreen(
    levelIndex: Int,
    roundToken: Int,
    onRoundFinished: (RoundResult) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by gameViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(roundToken) {
        gameViewModel.openLane(levelIndex)
    }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onRoundFinished(event.result)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pauseRound() }
    }

    val flash = remember { Animatable(0f) }
    LaunchedEffect(state.flashToken) {
        if (state.flashToken > 0) {
            flash.snapTo(0.55f)
            flash.animateTo(targetValue = 0f, animationSpec = tween(durationMillis = 260))
        }
    }

    ScreenBackground(overlay = GameOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(
                    id = R.string.header_lane,
                    state.levelIndex + 1,
                    laneName(state.levelIndex)
                ),
                subtitle = stringResource(
                    id = R.string.header_sun,
                    (state.sunStep + 1).coerceAtMost(state.stops.coerceAtLeast(1)),
                    state.stops.coerceAtLeast(1)
                ),
                leading = {
                    IconButton(onClick = { gameViewModel.setPaused(true) }) {
                        Image(
                            painter = painterResource(id = R.drawable.icon_pause),
                            contentDescription = stringResource(id = R.string.a11y_pause),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                },
                trailing = {
                    HeatPips(heat = state.heat, max = GameConfig.MAX_HEAT)
                }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                SunDial(sunStep = state.sunStep, stops = state.stops)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.hint_controls),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LaneBoard(
                        state = state,
                        onTiltAwning = { row -> gameViewModel.tiltAwning(row) },
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = if (state.flashShaded) {
                                    Sage.copy(alpha = flash.value * 0.55f)
                                } else {
                                    Clay.copy(alpha = flash.value * 0.55f)
                                }
                            )
                    )
                }
                AnimatedVisibility(
                    visible = state.coachStep > 0,
                    enter = fadeIn(animationSpec = tween(durationMillis = 220)),
                    exit = fadeOut(animationSpec = tween(durationMillis = 180))
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        CoachCard(
                            step = state.coachStep,
                            onDismiss = { gameViewModel.dismissCoach() }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            GameStatStrip(state = state)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                PrimaryButton(
                    text = stringResource(id = R.string.cta_advance),
                    onClick = { gameViewModel.advanceSun() },
                    enabled = state.ready && !state.resolving && !state.paused,
                    icon = painterResource(id = R.drawable.ic_play),
                    gradient = listOf(Clay, ClayDeep),
                    glow = ClayDeep
                )
                Spacer(modifier = Modifier.height(12.dp))
                SecondaryButton(
                    text = stringResource(id = R.string.cta_reset_tilts),
                    onClick = { gameViewModel.resetTilts() },
                    enabled = state.canReset && !state.resolving,
                    height = 48,
                    icon = painterResource(id = R.drawable.ic_reset),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (state.paused) {
        PauseDialog(
            onResume = { gameViewModel.setPaused(false) },
            onMenu = onMenu
        )
    }
}

@Composable
private fun GameStatStrip(state: GameUiState) {
    val shadedValue = stringResource(id = R.string.fmt_pair, state.shaded, state.stops)
    val adjustmentsValue = if (state.locked) {
        stringResource(id = R.string.stat_locked)
    } else {
        stringResource(id = R.string.fmt_count, state.adjustmentsLeft)
    }
    val streakValue = stringResource(id = R.string.fmt_count, state.streak)
    val shadedState = stringResource(id = R.string.a11y_shaded, state.shaded, state.stops)
    val showShaded = state.shaded > 0
    val showStreak = state.streak > 0
    Surface(
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = Cream.copy(alpha = 0.92f),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CanvasSeam)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                horizontalArrangement = if (showShaded || showStreak) {
                    Arrangement.spacedBy(10.dp)
                } else {
                    Arrangement.Center
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatCard(
                    caption = stringResource(id = R.string.stat_adjustments),
                    value = adjustmentsValue,
                    accent = if (state.locked) ClayDeep else Sage,
                    locked = state.locked,
                    lockedIcon = painterResource(id = R.drawable.ic_lock),
                    modifier = if (showShaded || showStreak) {
                        Modifier.weight(1f)
                    } else {
                        Modifier.fillMaxWidth(0.6f)
                    }
                )
                if (showShaded) {
                    StatCard(
                        caption = stringResource(id = R.string.stat_shaded),
                        value = shadedValue,
                        accent = SunGold,
                        state = shadedState,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (showStreak) {
                    StatCard(
                        caption = stringResource(id = R.string.stat_streak),
                        value = streakValue,
                        accent = Clay,
                        captionColor = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
