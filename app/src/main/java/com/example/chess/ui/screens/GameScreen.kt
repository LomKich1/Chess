package com.example.chess.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chess.data.GameResult
import com.example.chess.ui.ChessViewModel
import com.example.chess.ui.components.*
@Composable fun GameScreen(viewModel:ChessViewModel,incomingFen:String?=null,onFenConsumed:()->Unit={},onOpenLevels:()->Unit){val s by viewModel.state.collectAsState();LaunchedEffect(incomingFen){if(!incomingFen.isNullOrBlank()){viewModel.newGame(incomingFen);onFenConsumed()}};val black=s.fen.split(" ").getOrNull(1)=="b"
 Column(Modifier.fillMaxSize().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){PlayerPanel("Соперник · ${s.engineName}",s.blackSeconds,black);Text(s.statusText,style=MaterialTheme.typography.titleMedium);ChessBoard(s.board,s.selectedSquare,s.legalTargets,s.flipped,viewModel::onSquareTap,Modifier.fillMaxWidth().weight(1f));PlayerPanel("Вы · Белые",s.whiteSeconds,!black);Text("Сложность: ${s.difficulty.title}",style=MaterialTheme.typography.bodyMedium);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedButton(onClick=viewModel::undo){Text("Отменить")};OutlinedButton(onClick=onOpenLevels){Text("Позиции")};Button(onClick={viewModel.newGame()}){Text("Новая")}};if(s.isThinking)Text("Соперник рассчитывает ход…")}
 if(s.promotionPending)PromotionDialog(viewModel::choosePromotion,viewModel::dismissPromotion)
 if(s.gameResult!=GameResult.PLAYING)AlertDialog(onDismissRequest={},title={Text("Партия завершена")},text={Text(s.statusText)},confirmButton={TextButton(onClick={viewModel.newGame()}){Text("Новая партия")}})
}
