package com.taskflow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkGlassmorphicColorScheme = darkColorScheme(
    primary = AccentIndigo,
    onPrimary = Color.White,
    primaryContainer = DarkInputBg,
    onPrimaryContainer = SplashSubtitleColor,
    secondary = AccentCyan,
    onSecondary = Color.White,
    tertiary = AccentPurple,
    background = DarkBgBase,
    onBackground = DarkTextPrimary,
    surface = DarkCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkInputBg,
    onSurfaceVariant = DarkTextSecondary,
)

@Composable
fun TaskFlowTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkGlassmorphicColorScheme,
        typography = Typography,
        content = content,
    )
}
