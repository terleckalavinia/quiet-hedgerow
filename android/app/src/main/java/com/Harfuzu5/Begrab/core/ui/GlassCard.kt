package com.Harfuzu5.Begrab.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.Harfuzu5.Begrab.core.theme.Cream

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    fill: Color = Cream.copy(alpha = 0.10f),
    seam: Color = Cream.copy(alpha = 0.22f),
    corner: Int = 22,
    innerPadding: Int = 18,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(corner.dp),
        color = fill,
        border = BorderStroke(1.dp, seam),
        shadowElevation = 10.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}
