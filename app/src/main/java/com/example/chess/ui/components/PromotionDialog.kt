package com.example.chess.ui.components
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
@Composable fun PromotionDialog(onChoose:(Char)->Unit,onDismiss:()->Unit){AlertDialog(onDismissRequest=onDismiss,title={Text("Превращение пешки")},text={Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){listOf('q' to "Ферзь",'r' to "Ладья",'b' to "Слон",'n' to "Конь").forEach{(c,t)->TextButton(onClick={onChoose(c)}){Text(t)}}}},confirmButton={})}
