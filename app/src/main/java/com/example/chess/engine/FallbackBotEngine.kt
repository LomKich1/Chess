package com.example.chess.engine

import com.example.chess.data.ChessRepository
import com.example.chess.domain.BotDifficulty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FallbackBotEngine : StockfishEngine {
    override val displayName = "Базовый бот"
    override val isAvailable = true
    override suspend fun initialize() = Unit
    override suspend fun bestMove(fen: String, legalMoves: List<String>, difficulty: BotDifficulty): String? = withContext(Dispatchers.Default) {
        val candidates = legalMoves.filter { uci ->
            if (uci.length < 4) false else {
                val repo = ChessRepository(fen)
                val moving = repo.pieceAt(uci.take(2))
                val captured = repo.pieceAt(uci.substring(2,4))
                val value = pieceValue(moving)
                val next = ChessRepository(fen)
                if (!next.makeMove(uci)) false else {
                    val attacked = next.legalMoves().any { it.to == uci.substring(2,4) }
                    !(attacked && value >= 5 && pieceValue(captured) < value)
                }
            }
        }
        (candidates.ifEmpty { legalMoves }).randomOrNull()
    }
    private fun pieceValue(p: String) = when { "QUEEN" in p -> 9; "ROOK" in p -> 5; "BISHOP" in p || "KNIGHT" in p -> 3; "PAWN" in p -> 1; else -> 0 }
    override fun stop() = Unit
    override fun close() = Unit
}
