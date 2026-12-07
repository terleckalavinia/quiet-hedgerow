package com.Harfuzu5.Begrab.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val WarmEarthyScheme = lightColorScheme(
    primary = Sage,
    onPrimary = Cream,
    primaryContainer = SageDeep,
    onPrimaryContainer = Cream,
    secondary = Clay,
    onSecondary = Cream,
    secondaryContainer = ClayDeep,
    onSecondaryContainer = Cream,
    tertiary = SunGold,
    onTertiary = BarkDeep,
    background = Cream,
    onBackground = TextPrimary,
    surface = CanvasSurface,
    onSurface = TextPrimary,
    surfaceVariant = CreamAlt,
    onSurfaceVariant = TextSecondary,
    outline = CanvasSeam,
    outlineVariant = PackedEarthRing,
    error = ClayDeep,
    onError = Cream,
    scrim = BarkDeep
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarmEarthyScheme,
        typography = AppTypography,
        content = content
    )
}
