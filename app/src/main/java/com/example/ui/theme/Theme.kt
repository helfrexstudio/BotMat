package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BotMatDarkColorScheme = darkColorScheme(
    primary = Color(0xFFD1D5DB),
    onPrimary = Color(0xFF1E2024),
    primaryContainer = Color(0xFF454952),
    onPrimaryContainer = Color(0xFFECEEF2),
    secondary = BotMatEmeraldLight,
    onSecondary = Color(0xFF142214),
    secondaryContainer = Color(0xFF3A4E38),
    onSecondaryContainer = Color(0xFFDDF3DA),
    tertiary = BotMatGold,
    onTertiary = Color(0xFF221A0B),
    background = DarkGrayBg,
    onBackground = DarkLightGrayText,
    surface = DarkGraySurface,
    onSurface = DarkLightGrayText,
    surfaceVariant = DarkGraySurfaceHigh,
    onSurfaceVariant = DarkLightGrayMuted,
    outline = DarkGrayOutline,
    outlineVariant = Color(0xFF3F434B),
    error = Color(0xFFEF6B6B),
    onError = Color(0xFF2D0A0A)
)

private val BotMatLightColorScheme = lightColorScheme(
    primary = BotMatEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9EED6),
    onPrimaryContainer = Color(0xFF1A3A16),
    secondary = Color(0xFF3B4351),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4E7ED),
    onSecondaryContainer = Color(0xFF1F242D),
    tertiary = BotMatGold,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightOnBg,
    surface = LightSurface,
    onSurface = LightOnBg,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightOutline,
    outlineVariant = Color(0xFFE5E7EB),
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun BotMatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) BotMatDarkColorScheme else BotMatLightColorScheme,
        typography = BotMatTypography,
        content = content
    )
}
