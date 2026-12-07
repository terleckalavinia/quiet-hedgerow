package com.Harfuzu5.Begrab.presentation.dialog

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Harfuzu5.Begrab.R
import com.Harfuzu5.Begrab.core.theme.CanvasSurface
import com.Harfuzu5.Begrab.core.theme.ClayDeep
import com.Harfuzu5.Begrab.core.theme.TextPrimary
import com.Harfuzu5.Begrab.core.theme.TextSecondary

@Composable
fun ConfirmResetDialog(onErase: () -> Unit, onKeep: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeep,
        shape = RoundedCornerShape(22.dp),
        containerColor = CanvasSurface,
        title = {
            Text(
                text = stringResource(id = R.string.confirm_reset_title),
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
        },
        text = {
            Text(
                text = stringResource(id = R.string.confirm_reset_body),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onErase) {
                Text(
                    text = stringResource(id = R.string.confirm_erase),
                    style = MaterialTheme.typography.labelLarge,
                    color = ClayDeep
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onKeep) {
                Text(
                    text = stringResource(id = R.string.confirm_keep),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}
