package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BotMatDarkColorScheme = darkColorScheme(
    primary = BotMatGrayPrimaryDark,
    onPrimary = Color(0xFF15171A),
    primaryContainer = Color(0xFF3E424A),
    onPrimaryContainer = Color(0xFFF0F1F4),
    secondary = BotMatGraySecondaryDark,
    onSecondary = Color(0xFF1A1C20),
    secondaryContainer = Color(0xFF373B42),
    onSecondaryContainer = Color(0xFFE4E6EB),
    tertiary = BotMatGrayTertiaryDark,
    onTertiary = Color(0xFF181A1E),
    background = DarkGrayBg,
    onBackground = DarkLightGrayText,
    surface = DarkGraySurface,
    onSurface = DarkLightGrayText,
    surfaceVariant = DarkGraySurfaceHigh,
    onSurfaceVariant = DarkLightGrayMuted,
    outline = DarkGrayOutline,
    outlineVariant = Color(0xFF3C4048),
    error = Color(0xFFD4D7DC),
    onError = Color(0xFF1A1C20)
)

private val BotMatLightColorScheme = lightColorScheme(
    primary = BotMatGrayPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCDFE5),
    onPrimaryContainer = Color(0xFF1E2025),
    secondary = BotMatGraySecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6E8EC),
    onSecondaryContainer = Color(0xFF23262C),
    tertiary = BotMatGrayTertiaryLight,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightOnBg,
    surface = LightSurface,
    onSurface = LightOnBg,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightOutline,
    outlineVariant = Color(0xFFE1E4E9),
    error = Color(0xFF42464E),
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
