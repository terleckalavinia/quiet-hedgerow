package com.Harfuzu5.Begrab.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Harfuzu5.Begrab.R
import com.Harfuzu5.Begrab.core.di.ServiceLocator
import com.Harfuzu5.Begrab.core.theme.CanvasSeam
import com.Harfuzu5.Begrab.core.theme.Clay
import com.Harfuzu5.Begrab.core.theme.ClayDeep
import com.Harfuzu5.Begrab.core.theme.Cream
import com.Harfuzu5.Begrab.core.theme.Sage
import com.Harfuzu5.Begrab.core.theme.SageDeep
import com.Harfuzu5.Begrab.core.theme.TextPrimary
import com.Harfuzu5.Begrab.core.theme.TextSecondary
import com.Harfuzu5.Begrab.core.ui.ScreenBackground
import com.Harfuzu5.Begrab.core.ui.ScreenHeader
import com.Harfuzu5.Begrab.core.ui.SecondaryButton
import com.Harfuzu5.Begrab.presentation.dialog.ConfirmResetDialog

private val PanelOverlay = listOf(
    Color(0x7AF2EAD8),
    Color(0xD1E8DDC4),
    Color(0xEBD8C9A8)
)

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by settingsViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        settingsViewModel.refresh()
    }

    ScreenBackground(overlay = PanelOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(id = R.string.settings_title),
                subtitle = stringResource(id = R.string.settings_subtitle)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                SettingRow(
                    title = stringResource(id = R.string.setting_preview),
                    hint = stringResource(id = R.string.setting_preview_hint),
                    checked = state.settings.shadePreview,
                    onToggle = { settingsViewModel.toggleShadePreview() }
                )
                Spacer(modifier = Modifier.height(12.dp))
                SettingRow(
                    title = stringResource(id = R.string.setting_texture),
                    hint = stringResource(id = R.string.setting_texture_hint),
                    checked = state.settings.shadeTexture,
                    onToggle = { settingsViewModel.toggleShadeTexture() }
                )
                Spacer(modifier = Modifier.height(12.dp))
                SettingRow(
                    title = stringResource(id = R.string.setting_coach),
                    hint = stringResource(id = R.string.setting_coach_hint),
                    checked = state.settings.coachHints,
                    onToggle = { settingsViewModel.toggleCoachHints() }
                )
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedButton(
                    onClick = { settingsViewModel.askReset() },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, Clay),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.cta_reset_progress),
                        style = MaterialTheme.typography.labelLarge,
                        color = ClayDeep
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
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

    if (state.confirmVisible) {
        ConfirmResetDialog(
            onErase = { settingsViewModel.confirmReset() },
            onKeep = { settingsViewModel.cancelReset() }
        )
    }
}

@Composable
private fun SettingRow(
    title: String,
    hint: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val label = if (checked) {
        stringResource(id = R.string.state_on)
    } else {
        stringResource(id = R.string.state_off)
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Cream.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, CanvasSeam),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { stateDescription = label }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Cream,
                    checkedTrackColor = Sage,
                    checkedBorderColor = SageDeep,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = CanvasSeam,
                    uncheckedBorderColor = CanvasSeam
                )
            )
        }
    }
}
