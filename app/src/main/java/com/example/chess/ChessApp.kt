package com.example.chess

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.chess.ui.ChessViewModel
import com.example.chess.ui.screens.GameScreen
import com.example.chess.ui.screens.LevelsScreen
import com.example.chess.ui.screens.SettingsScreen

private object Routes {
    const val GAME = "game"
    const val LEVELS = "levels"
    const val SETTINGS = "settings"
}

private class Tab(val route: String, val icon: String, val label: String)

private val Tabs = listOf(
    Tab(Routes.GAME, "♟\uFE0E", "Игра"),
    Tab(Routes.LEVELS, "♜\uFE0E", "Позиции"),
    Tab(Routes.SETTINGS, "⚙", "Настройки"),
)

/** Switches tabs without growing the back stack: the stack is always [game] or [game, tab]. */
private fun NavController.switchTo(route: String) {
    val options = NavOptions.Builder()
        .setLaunchSingleTop(true)
        .setPopUpTo(Routes.GAME, false)
        .build()
    navigate(route, options)
}

@Composable
fun ChessApp(viewModel: ChessViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route ?: Routes.GAME

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = { nav.switchTo(tab.route) },
                        icon = { Text(tab.icon) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(nav, Routes.GAME, Modifier.padding(padding)) {
            composable(Routes.GAME) {
                GameScreen(viewModel = viewModel, onOpenLevels = { nav.switchTo(Routes.LEVELS) })
            }
            composable(Routes.LEVELS) {
                LevelsScreen { fen ->
                    viewModel.newGame(fen)
                    nav.popBackStack(Routes.GAME, false)
                }
            }
            composable(Routes.SETTINGS) { SettingsScreen(viewModel) }
        }
    }
}
