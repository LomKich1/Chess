package com.example.chess.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chess.data.FenGenerator
@Composable fun LevelsScreen(onStartPosition:(String)->Unit){Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){Text("Позиции",style=MaterialTheme.typography.headlineMedium);Text("Выбери начальную или случайную легальную позицию.");Button(onClick={onStartPosition("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")},Modifier.fillMaxWidth()){Text("Начальная позиция")};OutlinedButton(onClick={onStartPosition(FenGenerator.generateRandomPosition())},Modifier.fillMaxWidth()){Text("Случайная позиция")}}}
