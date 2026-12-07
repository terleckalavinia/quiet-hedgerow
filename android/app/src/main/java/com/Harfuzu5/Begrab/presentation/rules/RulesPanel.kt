package com.Harfuzu5.Begrab.presentation.rules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Harfuzu5.Begrab.R
import com.Harfuzu5.Begrab.core.config.GameConfig
import com.Harfuzu5.Begrab.core.di.ServiceLocator
import com.Harfuzu5.Begrab.core.theme.BarkMid
import com.Harfuzu5.Begrab.core.theme.CanvasSeam
import com.Harfuzu5.Begrab.core.theme.CanvasSurface
import com.Harfuzu5.Begrab.core.theme.Cream
import com.Harfuzu5.Begrab.core.theme.PackedEarth
import com.Harfuzu5.Begrab.core.theme.PackedEarthRing
import com.Harfuzu5.Begrab.core.theme.Sage
import com.Harfuzu5.Begrab.core.theme.SunGold
import com.Harfuzu5.Begrab.core.theme.TextPrimary
import com.Harfuzu5.Begrab.core.theme.TextSecondary
import com.Harfuzu5.Begrab.core.ui.ScreenBackground
import com.Harfuzu5.Begrab.core.ui.ScreenHeader
import com.Harfuzu5.Begrab.core.ui.SecondaryButton
import com.Harfuzu5.Begrab.presentation.settings.SettingsViewModel

private val PanelOverlay = listOf(
    Color(0x7AF2EAD8),
    Color(0xD1E8DDC4),
    Color(0xEBD8C9A8)
)

@Composable
fun RulesPanel(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)

    ScreenBackground(overlay = PanelOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(id = R.string.rules_title),
                subtitle = stringResource(id = R.string.rules_subtitle)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                RuleCard(
                    title = stringResource(id = R.string.rules_1_title),
                    body = stringResource(id = R.string.rules_1_body),
                    diagram = 0
                )
                Spacer(modifier = Modifier.height(12.dp))
                RuleCard(
                    title = stringResource(id = R.string.rules_2_title),
                    body = stringResource(id = R.string.rules_2_body),
                    diagram = 1
                )
                Spacer(modifier = Modifier.height(12.dp))
                RuleCard(
                    title = stringResource(id = R.string.rules_3_title),
                    body = stringResource(id = R.string.rules_3_body),
                    diagram = 2
                )
                Spacer(modifier = Modifier.height(12.dp))
                RuleCard(
                    title = stringResource(id = R.string.rules_4_title),
                    body = stringResource(id = R.string.rules_4_body),
                    diagram = 3
                )
                Spacer(modifier = Modifier.height(14.dp))
                SunTableCard()
                Spacer(modifier = Modifier.height(16.dp))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
            ) {
                SecondaryButton(
                    text = stringResource(id = R.string.cta_show_coach),
                    onClick = { settingsViewModel.armCoach() },
                    icon = painterResource(id = R.drawable.ic_arrow_up),
                    height = 50,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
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
private fun RuleCard(title: String, body: String, diagram: Int) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Cream.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, CanvasSeam),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(58.dp)) {
                val cell = size.width / 4f
                drawRoundRect(
                    color = CanvasSurface,
                    cornerRadius = CornerRadius(8f, 8f)
                )
                when (diagram) {
                    0 -> {
                        drawCircle(
                            color = PackedEarth,
                            radius = cell * 0.5f,
                            center = Offset(cell * 1.2f, size.height - cell * 0.9f)
                        )
                        drawCircle(
                            color = Sage,
                            radius = cell * 0.5f,
                            center = Offset(cell * 2.8f, cell * 0.9f)
                        )
                    }
                    1 -> {
                        drawRoundRect(
                            color = BarkMid,
                            topLeft = Offset(cell * 0.6f, cell * 1.6f),
                            size = Size(cell * 2.2f, cell * 0.7f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        drawRoundRect(
                            color = PackedEarthRing,
                            topLeft = Offset(cell * 1.2f, cell * 0.7f),
                            size = Size(cell * 2.4f, cell * 0.5f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                    2 -> {
                        drawCircle(
                            color = SunGold,
                            radius = cell * 0.55f,
                            center = Offset(cell * 1f, cell * 1f)
                        )
                        drawRoundRect(
                            color = BarkMid.copy(alpha = 0.6f),
                            topLeft = Offset(cell * 1.6f, cell * 2.2f),
                            size = Size(cell * 2f, cell * 0.9f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                    else -> {
                        drawRoundRect(
                            color = Sage,
                            topLeft = Offset(cell * 2.2f, cell * 0.6f),
                            size = Size(cell * 1.4f, cell * 1.4f),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                        drawCircle(
                            color = PackedEarth,
                            radius = cell * 0.4f,
                            center = Offset(cell * 1f, size.height - cell * 0.8f)
                        )
                        drawRoundRect(
                            color = PackedEarthRing,
                            topLeft = Offset(cell * 0.4f, cell * 0.4f),
                            size = Size(size.width - cell * 0.8f, size.height - cell * 0.8f),
                            cornerRadius = CornerRadius(6f, 6f),
                            style = Stroke(width = 2f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SunTableCard() {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CanvasSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, CanvasSeam),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.rules_table_title),
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.rules_table_head),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            for (step in GameConfig.SUN_OFFSET.indices) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(
                            id = R.string.rules_table_row,
                            step + 1,
                            signed(GameConfig.sunOffset(step)),
                            GameConfig.sunSpread(step)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (step % 2 == 0) TextPrimary else TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private fun signed(value: Int): String = if (value > 0) "+" + value else value.toString()
