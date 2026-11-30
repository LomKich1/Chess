package com.example.chess.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chess.domain.BotDifficulty
import com.example.chess.ui.ChessViewModel
@Composable fun SettingsScreen(viewModel:ChessViewModel){val s by viewModel.state.collectAsState();Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){Text("Настройки",style=MaterialTheme.typography.headlineMedium);Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){Column(Modifier.weight(1f)){Text("Перевернуть доску");Text("Поменять расположение фигур",style=MaterialTheme.typography.bodySmall)};Switch(s.flipped,viewModel::setFlipped)};HorizontalDivider();Text("Сложность соперника",style=MaterialTheme.typography.titleMedium);BotDifficulty.entries.forEach{d->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(s.difficulty==d,{viewModel.setDifficulty(d)});Text(d.title)}};HorizontalDivider();Text("Текущий движок: ${s.engineName}")}}
