package com.example.chess
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.example.chess.ui.ChessViewModel
import com.example.chess.ui.screens.*
private object Routes{const val GAME="game";const val LEVELS="levels";const val SETTINGS="settings"}
@Composable fun ChessApp(viewModel:ChessViewModel){val nav= rememberNavController();val entry by nav.currentBackStackEntryAsState();val route=entry?.destination?.route?:Routes.GAME;Scaffold(bottomBar={NavigationBar{NavigationBarItem(route==Routes.GAME,{nav.navigate(Routes.GAME){launchSingleTop=true;popUpTo(Routes.GAME){inclusive=false}}},{icon={Text("♟")},label={Text("Игра")});NavigationBarItem(route==Routes.LEVELS,{nav.navigate(Routes.LEVELS){launchSingleTop=true}},{icon={Text("♜")},label={Text("Позиции")});NavigationBarItem(route==Routes.SETTINGS,{nav.navigate(Routes.SETTINGS){launchSingleTop=true}},{icon={Text("⚙")},label={Text("Настройки")})}}){padding->NavHost(nav,Routes.GAME,Modifier.padding(padding)){composable(Routes.GAME){e->val fen=e.savedStateHandle.get<String>("level_fen");GameScreen(viewModel,fen,{e.savedStateHandle.remove<String>("level_fen")},{nav.navigate(Routes.LEVELS)})};composable(Routes.LEVELS){LevelsScreen{fen->nav.getBackStackEntry(Routes.GAME).savedStateHandle["level_fen"]=fen;nav.popBackStack(Routes.GAME,false)}};composable(Routes.SETTINGS){SettingsScreen(viewModel)}}}}
