package com.example.chess.engine

import android.util.Log

object BotEngineFactory {
    suspend fun create(): StockfishEngine {
        val candidate = StockfishMultiplatformEngine()
        return try { candidate.initialize(); if (candidate.isAvailable) candidate else FallbackBotEngine() }
        catch (t: Throwable) { Log.e("BotEngineFactory", "Stockfish unavailable; using fallback", t); runCatching { candidate.close() }; FallbackBotEngine() }
    }
}
