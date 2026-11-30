package com.example.chess.engine

import com.example.chess.domain.BotDifficulty
import fr.axl_lvy.stockfish_multiplatform.getStockfish
import fr.axl_lvy.stockfish_multiplatform.StockfishEngine as NativeStockfish

/**
 * Adapter over fr.axl-lvy:stockfish-multiplatform.
 * getStockfish() returns a process-wide singleton; setPosition() and search() are suspend
 * functions that are serialized inside the library.
 */
class StockfishBotEngine : BotEngine {
    private var native: NativeStockfish? = null

    override val displayName = "Stockfish 18"
    override val isAvailable: Boolean get() = native?.isClosed == false

    override suspend fun initialize() {
        native = getStockfish()
    }

    override suspend fun bestMove(fen: String, legalMoves: List<String>, difficulty: BotDifficulty): String? {
        val engine = native ?: return null
        engine.setPosition(fen = fen)
        val best = engine.search(depth = difficulty.stockfishDepth).bestMove.lowercase()
        return best.takeIf { it in legalMoves }
    }

    override fun stop() {
        runCatching { native?.stop() }
    }

    override fun close() {
        runCatching { native?.close() }
        native = null
    }
}
