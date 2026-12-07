package com.Harfuzu5.Begrab.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.Harfuzu5.Begrab.R
import com.Harfuzu5.Begrab.core.theme.SunGold

@Composable
fun StarRow(
    earned: Int,
    total: Int,
    modifier: Modifier = Modifier,
    size: Int = 24,
    earnedColor: Color = SunGold,
    emptyColor: Color = SunGold.copy(alpha = 0.22f)
) {
    val description = stringResource(id = R.string.a11y_stars, earned, total)
    Row(
        modifier = modifier.semantics { stateDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until total) {
            Icon(
                painter = painterResource(id = R.drawable.ic_star),
                contentDescription = null,
                tint = if (index < earned) earnedColor else emptyColor,
                modifier = Modifier.size(size.dp)
            )
        }
    }
}
