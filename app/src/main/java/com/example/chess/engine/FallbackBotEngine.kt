package com.example.chess.engine

import com.example.chess.data.ChessRepository
import com.example.chess.domain.BotDifficulty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Simple legal-move bot: random move that does not hang a rook or queen to a cheaper piece. */
class FallbackBotEngine : BotEngine {
    override val displayName = "Базовый бот"
    override val isAvailable = true

    override suspend fun initialize() = Unit

    override suspend fun bestMove(fen: String, legalMoves: List<String>, difficulty: BotDifficulty): String? =
        withContext(Dispatchers.Default) {
            val position = ChessRepository(fen)
            val safe = legalMoves.filter { uci ->
                if (uci.length < 4) return@filter false
                val target = uci.substring(2, 4)
                val moving = pieceValue(position.pieceAt(uci.take(2)))
                val captured = pieceValue(position.pieceAt(target))
                val next = ChessRepository(fen)
                if (!next.makeMove(uci)) return@filter false
                val attacked = next.legalMoves().any { it.to == target }
                !(attacked && moving >= 5 && captured < moving)
            }
            safe.ifEmpty { legalMoves }.randomOrNull()
        }

    private fun pieceValue(piece: String) = when {
        "QUEEN" in piece -> 9
        "ROOK" in piece -> 5
        "BISHOP" in piece || "KNIGHT" in piece -> 3
        "PAWN" in piece -> 1
        else -> 0
    }

    override fun stop() = Unit
    override fun close() = Unit
}
