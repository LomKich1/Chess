package com.example.chess.ui

import com.example.chess.data.GameResult
import com.example.chess.domain.BotDifficulty

data class ChessUiState(
    val fen: String = "",
    val board: Map<String,String> = emptyMap(),
    val selectedSquare: String? = null,
    val legalTargets: Set<String> = emptySet(),
    val flipped: Boolean = false,
    val difficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val engineName: String = "Подключение движка…",
    val isThinking: Boolean = false,
    val gameResult: GameResult = GameResult.PLAYING,
    val statusText: String = "Ваш ход",
    val whiteSeconds: Long = 600,
    val blackSeconds: Long = 600,
    val promotionPending: Boolean = false,
    val promotionFrom: String? = null,
    val promotionTo: String? = null,
    val lastMove: LastMove? = null
)

/** Last move played on the board; [id] is unique per move and drives the piece animation. */
data class LastMove(val from: String, val to: String, val id: Int)
