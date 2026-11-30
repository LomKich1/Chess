package com.example.chess.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = ChessLightPrimary,
    background = ChessLightBackground,
    surface = ChessLightSurface,
    onSurface = ChessLightOnSurface,
)

private val DarkColors = darkColorScheme(
    primary = ChessDarkPrimary,
    background = ChessDarkBackground,
    surface = ChessDarkSurface,
)

@Composable
fun ChessTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ChessTypography,
        content = content,
    )
}
