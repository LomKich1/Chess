package com.example.chess.ui.components
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale
@Composable fun PlayerPanel(name:String,seconds:Long,active:Boolean,modifier:Modifier=Modifier){Surface(modifier.fillMaxWidth(),color=if(active)MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,shape=MaterialTheme.shapes.large){Row(Modifier.fillMaxWidth().padding(12.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Column{Text(name,style=MaterialTheme.typography.titleMedium);Text(if(active)"Сейчас ходит" else "Ожидание",style=MaterialTheme.typography.bodySmall)};Text(String.format(Locale.ROOT,"%02d:%02d",seconds.coerceAtLeast(0)/60,seconds.coerceAtLeast(0)%60),style=MaterialTheme.typography.headlineSmall)}}}
