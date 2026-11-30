package com.example.chess.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ui.theme.BoardDarkSquare
import com.example.chess.ui.theme.BoardLightSquare
import com.example.chess.ui.theme.BoardSelected
import com.example.chess.ui.theme.BoardTarget

private const val FILES = "abcdefgh"
private const val RANKS_TOP_DOWN = "87654321"

private val WhiteShadow = TextStyle(shadow = Shadow(Color.Black, blurRadius = 4f))
private val WhitePiece = Color.White
private val BlackPiece = Color(0xFF1B1B1B)
private val TargetDot = Color(0x88000000)

@Composable
fun ChessBoard(
    pieces: Map<String, String>,
    selectedSquare: String?,
    legalTargets: Set<String>,
    flipped: Boolean,
    onSquareClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val files = if (flipped) FILES.reversed() else FILES
    val ranks = if (flipped) RANKS_TOP_DOWN.reversed() else RANKS_TOP_DOWN

    Column(modifier.fillMaxWidth().aspectRatio(1f).padding(2.dp)) {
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
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(background)
                            .clickable { onSquareClick(square) },
                        contentAlignment = Alignment.Center,
                    ) {
                        val piece = pieces[square]
                        if (piece != null) {
                            val white = piece.startsWith("WHITE_")
                            Text(
                                text = symbol(piece),
                                fontSize = 34.sp,
                                color = if (white) WhitePiece else BlackPiece,
                                style = if (white) WhiteShadow else TextStyle.Default,
                            )
                        } else if (square in legalTargets) {
                            Box(Modifier.fillMaxWidth(0.2f).aspectRatio(1f).background(TargetDot, CircleShape))
                        }
                        if (colIndex == 0) {
                            Text(rank.toString(), Modifier.align(Alignment.TopStart).padding(2.dp), fontSize = 9.sp)
                        }
                        if (rowIndex == 7) {
                            Text(file.toString(), Modifier.align(Alignment.BottomEnd).padding(2.dp), fontSize = 9.sp)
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
