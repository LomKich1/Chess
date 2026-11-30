package com.example.chess

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.chess.ui.ChessViewModel
import com.example.chess.ui.screens.GameScreen
import com.example.chess.ui.screens.LevelsScreen
import com.example.chess.ui.screens.SettingsScreen
import kotlinx.coroutines.launch

private class Tab(val label: String, val selectedIcon: ImageVector, val icon: ImageVector)

private val Tabs = listOf(
    Tab("Игра", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    Tab("Позиции", Icons.Filled.GridView, Icons.Outlined.GridView),
    Tab("Настройки", Icons.Filled.Settings, Icons.Outlined.Settings),
)

private const val PAGE_GAME = 0
private const val PAGE_LEVELS = 1
private const val PAGE_SETTINGS = 2

@Composable
fun ChessApp(viewModel: ChessViewModel) {
    val pagerState = rememberPagerState { Tabs.size }
    val scope = rememberCoroutineScope()
    fun goTo(page: Int) {
        scope.launch { pagerState.animateScrollToPage(page) }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tabs.forEachIndexed { index, tab ->
                    val selected = pagerState.currentPage == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { goTo(index) },
                        icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) { page ->
            when (page) {
                PAGE_GAME -> GameScreen(viewModel = viewModel, onOpenLevels = { goTo(PAGE_LEVELS) })
                PAGE_LEVELS -> LevelsScreen { fen ->
                    viewModel.newGame(fen)
                    goTo(PAGE_GAME)
                }
                PAGE_SETTINGS -> SettingsScreen(viewModel)
                else -> Unit
            }
        }
    }
}
