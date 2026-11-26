package com.Guzvowi6.Didlin.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RelayColorScheme = darkColorScheme(
    primary = CoralPrimary,
    onPrimary = NavyDeep,
    primaryContainer = CoralDeep,
    onPrimaryContainer = TextPrimary,
    secondary = MintSecondary,
    onSecondary = NavyDeep,
    secondaryContainer = MintDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = GoldSurge,
    onTertiary = NavyDeep,
    background = NavyDeep,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = NavyElevated,
    surfaceContainerHigh = NavyElevated,
    outline = NavyBorder,
    outlineVariant = NavyBorder,
    error = CoralPrimary,
    onError = NavyDeep,
    scrim = NavyNight
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RelayColorScheme,
        typography = AppTypography,
        content = content
    )
}
