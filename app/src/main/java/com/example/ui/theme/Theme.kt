package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ZikuDarkColorScheme = darkColorScheme(
    primary = ZikuMagenta,
    onPrimary = ZikuTextPrimary,
    primaryContainer = ZikuCardElevated,
    onPrimaryContainer = ZikuGold,
    secondary = ZikuCyan,
    onSecondary = ZikuObsidian,
    secondaryContainer = ZikuCardSurface,
    onSecondaryContainer = ZikuCyan,
    tertiary = ZikuGold,
    onTertiary = ZikuObsidian,
    background = ZikuObsidian,
    onBackground = ZikuTextPrimary,
    surface = ZikuMidnight,
    onSurface = ZikuTextPrimary,
    surfaceVariant = ZikuCardSurface,
    onSurfaceVariant = ZikuTextSecondary,
    error = ZikuRuby,
    onError = ZikuTextPrimary,
    outline = ZikuBorderGlow
)

private val ZikuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZikuVoicePartyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ZikuDarkColorScheme,
        typography = ZikuTypography,
        shapes = ZikuShapes,
        content = content
    )
}
