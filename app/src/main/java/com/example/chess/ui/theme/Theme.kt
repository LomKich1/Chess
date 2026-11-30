package com.example.chess.ui.theme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
private val Light=lightColorScheme(primary=ChessLightPrimary,background=ChessLightBackground,surface=ChessLightSurface,onSurface=ChessLightOnSurface)
private val Dark=darkColorScheme(primary=ChessDarkPrimary,background=ChessDarkBackground,surface=ChessDarkSurface)
@Composable fun ChessTheme(darkTheme:Boolean=isSystemInDarkTheme(),content:@Composable()->Unit){MaterialTheme(colorScheme=if(darkTheme)Dark else Light,typography=ChessTypography,content=content)}
