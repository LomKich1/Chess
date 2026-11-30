package com.example.chess.engine

import android.util.Log
import kotlinx.coroutines.CancellationException

object BotEngineFactory {
    private const val TAG = "BotEngineFactory"

    suspend fun create(): BotEngine {
        val candidate = StockfishBotEngine()
        return try {
            candidate.initialize()
            if (candidate.isAvailable) candidate else FallbackBotEngine()
        } catch (e: CancellationException) {
            candidate.close()
            throw e
        } catch (t: Throwable) {
            Log.e(TAG, "Stockfish unavailable; using fallback", t)
            candidate.close()
            FallbackBotEngine()
        }
    }
}
