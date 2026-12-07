package com.Harfuzu5.Begrab.presentation.splash

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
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
import com.Harfuzu5.Begrab.core.theme.Cream
import com.Harfuzu5.Begrab.core.theme.SunGold
import com.Harfuzu5.Begrab.core.theme.TextOnDarkMuted
import com.Harfuzu5.Begrab.core.ui.ScreenBackground
import kotlin.math.sin

private val SplashOverlay = listOf(
    Color(0xF02E2419),
    Color(0xE64A3826),
    Color(0xF52A2017)
)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    val loop = rememberInfiniteTransition(label = "splashLoop")
    val breathe by loop.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splashBreathe"
    )
    val drift by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200),
            repeatMode = RepeatMode.Restart
        ),
        label = "splashDrift"
    )
    val emberPulse by loop.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splashEmber"
    )

    ScreenBackground(overlay = SplashOverlay) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.BottomStart)
                .alpha(0.22f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.sprite_5),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomStart,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .align(Alignment.BottomEnd)
                .alpha(0.14f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.sprite_5),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomEnd,
                modifier = Modifier.fillMaxSize()
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val columns = 14
            for (index in 0 until columns) {
                val phase = (drift + index * 0.0714f) % 1f
                val x = size.width * ((index + 1) / (columns + 1f))
                val wobble = sin((phase + index) * 6.283f) * size.width * 0.03f
                val y = size.height * (1f - phase) * 0.92f + size.height * 0.04f
                val radius = 2f + (index % 4) * 1.2f
                drawCircle(
                    color = SunGold.copy(alpha = 0.10f + (index % 5) * 0.035f),
                    radius = radius * 1.6f,
                    center = Offset(x + wobble, y)
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(34.dp),
                color = Color(0xB83B2F21),
                border = BorderStroke(1.5.dp, SunGold.copy(alpha = 0.35f)),
                shadowElevation = 16.dp,
                modifier = Modifier.scale(breathe)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = stringResource(id = R.string.a11y_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .padding(22.dp)
                        .size(148.dp)
                )
            }
            Spacer(modifier = Modifier.height(38.dp))
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(id = R.string.splash_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = SunGold.copy(alpha = emberPulse),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.scale(1.03f)
                )
                Text(
                    text = stringResource(id = R.string.splash_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = Cream,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(id = R.string.splash_tagline),
                style = MaterialTheme.typography.labelLarge,
                color = TextOnDarkMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(40.dp))
            LinearProgressIndicator(
                color = SunGold,
                trackColor = Cream.copy(alpha = 0.14f),
                modifier = Modifier
                    .width(190.dp)
                    .height(5.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(id = R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                color = TextOnDarkMuted.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
        }
    }
}
