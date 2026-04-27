package com.example.voiden.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VoidenColorScheme = darkColorScheme(
    primary = White,
    onPrimary = Black,
    secondary = LightGray,
    onSecondary = Black,
    tertiary = LightGray,
    onTertiary = Black,
    background = Black,
    onBackground = White,
    surface = DarkGray,
    onSurface = White,
    surfaceVariant = MediumGray,
    onSurfaceVariant = LightGray,
    outline = SubtleGray
)

@Composable
fun VoidenTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VoidenColorScheme,
        typography = Typography,
        content = content
    )
}