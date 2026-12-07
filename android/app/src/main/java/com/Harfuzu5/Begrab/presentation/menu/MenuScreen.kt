package com.Harfuzu5.Begrab.presentation.menu

import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Harfuzu5.Begrab.R
import com.Harfuzu5.Begrab.core.di.ServiceLocator
import com.Harfuzu5.Begrab.core.theme.CanvasSeam
import com.Harfuzu5.Begrab.core.theme.Clay
import com.Harfuzu5.Begrab.core.theme.Cream
import com.Harfuzu5.Begrab.core.theme.Sage
import com.Harfuzu5.Begrab.core.theme.SageDeep
import com.Harfuzu5.Begrab.core.theme.SunGold
import com.Harfuzu5.Begrab.core.theme.TextPrimary
import com.Harfuzu5.Begrab.core.theme.TextSecondary
import com.Harfuzu5.Begrab.core.ui.PrimaryButton
import com.Harfuzu5.Begrab.core.ui.ScreenBackground
import com.Harfuzu5.Begrab.core.ui.SecondaryButton
import com.Harfuzu5.Begrab.core.ui.StatCard

private val MenuOverlay = listOf(
    Color(0x1AFAF5EC),
    Color(0x57F2EAD8),
    Color(0xEBE8DDC4)
)

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by menuViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    var settled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        settled = true
    }
    val sunAngle by animateFloatAsState(
        targetValue = if (settled) 0f else -8f,
        animationSpec = tween(durationMillis = 1600, easing = EaseOutBack),
        label = "menuSun"
    )
    val sheetLift by animateDpAsState(
        targetValue = if (settled) 0.dp else 56.dp,
        animationSpec = tween(durationMillis = 420, easing = EaseOutCubic),
        label = "menuSheet"
    )
    val sheetFade by animateFloatAsState(
        targetValue = if (settled) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = EaseOutCubic),
        label = "menuSheetFade"
    )

    ScreenBackground(overlay = MenuOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            MenuArtBand(
                sunAngle = sunAngle,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
                color = Cream.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, CanvasSeam),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = sheetLift)
                    .alpha(sheetFade)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(4.dp)
                            .background(color = CanvasSeam, shape = RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = stringResource(id = R.string.a11y_logo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(id = R.string.splash_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(id = R.string.menu_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    MenuStatRow(state = state)
                    PrimaryButton(
                        text = stringResource(id = R.string.cta_play),
                        onClick = { onPlay(state.nextLaneIndex) },
                        icon = painterResource(id = R.drawable.ic_play),
                        gradient = listOf(Sage, SageDeep),
                        glow = SageDeep
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SecondaryButton(
                            text = stringResource(id = R.string.cta_levels),
                            onClick = onLevels,
                            icon = painterResource(id = R.drawable.ic_grid),
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryButton(
                            text = stringResource(id = R.string.cta_rules),
                            onClick = onRules,
                            icon = painterResource(id = R.drawable.ic_scroll),
                            modifier = Modifier.weight(1.2f)
                        )
                        SecondaryButton(
                            text = stringResource(id = R.string.cta_settings),
                            onClick = onSettings,
                            icon = painterResource(id = R.drawable.ic_gear),
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun MenuStatRow(state: MenuUiState) {
    val levelValue = stringResource(id = R.string.fmt_pair, state.unlocked, state.laneCount)
    val starValue = stringResource(id = R.string.fmt_pair, state.totalStars, state.maxStars)
    val bestValue = stringResource(id = R.string.fmt_count, state.bestLane)
    val showStars = state.totalStars > 0
    val showBest = state.bestLane > 0
    val visible = 1 + (if (showStars) 1 else 0) + (if (showBest) 1 else 0)
    if (visible < 2) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            caption = stringResource(id = R.string.stat_level),
            value = levelValue,
            accent = Sage,
            modifier = Modifier.weight(1f)
        )
        if (showStars) {
            StatCard(
                caption = stringResource(id = R.string.stat_stars),
                value = starValue,
                accent = SunGold,
                modifier = Modifier.weight(1f)
            )
        }
        if (showBest) {
            StatCard(
                caption = stringResource(id = R.string.stat_best),
                value = bestValue,
                accent = Clay,
                modifier = Modifier.weight(1f)
            )
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
private fun MenuArtBand(sunAngle: Float, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.sprite_3),
            contentDescription = stringResource(id = R.string.a11y_coop),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 34.dp, bottom = 26.dp)
                .size(108.dp)
        )
        Image(
            painter = painterResource(id = R.drawable.sprite_1),
            contentDescription = stringResource(id = R.string.a11y_flock),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 28.dp, bottom = 18.dp)
                .width(128.dp)
                .height(88.dp)
        )
        Image(
            painter = painterResource(id = R.drawable.sprite_4),
            contentDescription = stringResource(id = R.string.a11y_sun),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(64.dp)
                .rotate(sunAngle)
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(id = R.drawable.sprite_5),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(72.dp).alpha(0.9f)
            )
            Image(
                painter = painterResource(id = R.drawable.sprite_5),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(58.dp).alpha(0.75f)
            )
            Image(
                painter = painterResource(id = R.drawable.sprite_5),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(48.dp).alpha(0.6f)
            )
        }
    }
}
