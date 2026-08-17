package com.meozofcw.nexuscarmesin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Crimson,
    onPrimary = Parchment,
    secondary = Gold,
    background = Night,
    onBackground = Parchment,
    surface = Surface,
    onSurface = Parchment,
    surfaceVariant = SurfaceRaised,
    outline = Wine
)

@Composable
fun NexusCarmesinTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
