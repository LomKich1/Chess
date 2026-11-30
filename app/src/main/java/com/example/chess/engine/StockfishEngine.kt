package com.example.chess.engine

import com.example.chess.domain.BotDifficulty

interface StockfishEngine {
    val displayName: String
    val isAvailable: Boolean
    suspend fun initialize()
    suspend fun bestMove(fen: String, legalMoves: List<String>, difficulty: BotDifficulty): String?
    fun stop()
    fun close()
}
