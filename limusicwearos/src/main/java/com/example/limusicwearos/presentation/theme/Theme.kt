package com.example.limusic_wearos.presentation.theme

import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.MaterialTheme

import androidx.wear.compose.material3.ColorScheme

private val WearLimusicDefaultColorScheme = ColorScheme(
    primary = LimusicColors.primary,
    onPrimary = LimusicColors.onPrimary,
    primaryContainer = LimusicColors.primaryContainer,
    onPrimaryContainer = LimusicColors.onPrimaryContainer,
    secondary = LimusicColors.mutedForeground,
    onSecondary = LimusicColors.background,
    secondaryContainer = LimusicColors.secondary,
    onSecondaryContainer = LimusicColors.foreground,
    background = LimusicColors.background,
    onBackground = LimusicColors.foreground,
    surfaceContainer = LimusicColors.surface,
    onSurface = LimusicColors.foreground,
    onSurfaceVariant = LimusicColors.mutedForeground,
    error = LimusicColors.destructive,
    onError = LimusicColors.background,
)

@Composable
public fun LimusicwearosTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WearLimusicDefaultColorScheme,
        content = content
    )
}