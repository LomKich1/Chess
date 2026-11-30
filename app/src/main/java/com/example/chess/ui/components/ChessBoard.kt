package com.example.chess.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.chess.ui.LastMove
import com.example.chess.ui.theme.BoardDarkSquare
import com.example.chess.ui.theme.BoardLightSquare
import com.example.chess.ui.theme.BoardSelected
import com.example.chess.ui.theme.BoardTarget

private const val FILES = "abcdefgh"
private const val RANKS_TOP_DOWN = "87654321"
private const val MOVE_ANIMATION_MS = 250

private val WhiteShadow = TextStyle(shadow = Shadow(Color.Black, blurRadius = 4f))
private val WhitePiece = Color.White
private val BlackPiece = Color(0xFF1B1B1B)
private val TargetDot = Color(0x88000000)

/**
 * The board is two stacked layers: squares (backgrounds, taps, coordinates) and pieces.
 * The piece that just moved is drawn from its origin square to its destination.
 */
@Composable
fun ChessBoard(
    pieces: Map<String, String>,
    selectedSquare: String?,
    legalTargets: Set<String>,
    lastMove: LastMove?,
    flipped: Boolean,
    onSquareClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val files = if (flipped) FILES.reversed() else FILES
    val ranks = if (flipped) RANKS_TOP_DOWN.reversed() else RANKS_TOP_DOWN

    // Start with the current move already "seen" so returning to this screen does not replay it.
    val progress = remember { Animatable(1f) }
    var seenId by remember { mutableIntStateOf(lastMove?.id ?: 0) }
    LaunchedEffect(lastMove?.id) {
        val move = lastMove ?: return@LaunchedEffect
        if (move.id == seenId) return@LaunchedEffect
        progress.snapTo(0f)
        seenId = move.id
        progress.animateTo(1f, tween(MOVE_ANIMATION_MS, easing = FastOutSlowInEasing))
    }
    val moveProgress = if (lastMove != null && lastMove.id != seenId) 0f else progress.value

    Box(modifier.fillMaxWidth().aspectRatio(1f).padding(2.dp)) {
        Column(Modifier.fillMaxSize()) {
            ranks.forEachIndexed { rowIndex, rank ->
                Row(Modifier.weight(1f)) {
                    files.forEachIndexed { colIndex, file ->
                        val square = "$file$rank"
                        val isLight = (FILES.indexOf(file) + RANKS_TOP_DOWN.indexOf(rank)) % 2 == 0
                        val background = when {
                            selectedSquare == square -> BoardSelected
                            square in legalTargets -> BoardTarget
                            isLight -> BoardLightSquare
                            else -> BoardDarkSquare
                        }
                        val labelColor = if (isLight) BoardDarkSquare else BoardLightSquare
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(background)
                                .clickable { onSquareClick(square) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (square in legalTargets && pieces[square] == null) {
                                Box(Modifier.fillMaxWidth(0.2f).aspectRatio(1f).background(TargetDot, CircleShape))
                            }
                            if (colIndex == 0) {
                                Text(
                                    rank.toString(),
                                    Modifier.align(Alignment.TopStart).padding(2.dp),
                                    color = labelColor,
                                    fontSize = 9.sp,
                                )
                            }
                            if (rowIndex == 7) {
                                Text(
                                    file.toString(),
                                    Modifier.align(Alignment.BottomEnd).padding(2.dp),
                                    color = labelColor,
                                    fontSize = 9.sp,
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(Modifier.fillMaxSize()) {
            ranks.forEach { rank ->
                val rowHasMovingPiece = lastMove != null && lastMove.to[1] == rank
                Row(Modifier.weight(1f).zIndex(if (rowHasMovingPiece) 1f else 0f)) {
                    files.forEach { file ->
                        val square = "$file$rank"
                        val piece = pieces[square]
                        var cell = Modifier.weight(1f).fillMaxHeight()
                        if (lastMove != null && lastMove.to == square && moveProgress < 1f) {
                            val dx = (files.indexOf(lastMove.from[0]) - files.indexOf(file)).toFloat()
                            val dy = (ranks.indexOf(lastMove.from[1]) - ranks.indexOf(rank)).toFloat()
                            val remaining = 1f - moveProgress
                            cell = cell.graphicsLayer {
                                translationX = dx * size.width * remaining
                                translationY = dy * size.height * remaining
                            }
                        }
                        Box(cell, contentAlignment = Alignment.Center) {
                            if (piece != null) {
                                val white = piece.startsWith("WHITE_")
                                Text(
                                    text = symbol(piece),
                                    fontSize = 34.sp,
                                    color = if (white) WhitePiece else BlackPiece,
                                    style = if (white) WhiteShadow else TextStyle.Default,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Filled glyphs for both sides (outline glyphs vanish on light squares); U+FE0E forces text rendering, not emoji. */
private fun symbol(piece: String): String {
    val glyph = when (piece.substringAfter('_')) {
        "KING" -> "♚"
        "QUEEN" -> "♛"
        "ROOK" -> "♜"
        "BISHOP" -> "♝"
        "KNIGHT" -> "♞"
        "PAWN" -> "♟"
        else -> return ""
    }
    return glyph + "\uFE0E"
}
