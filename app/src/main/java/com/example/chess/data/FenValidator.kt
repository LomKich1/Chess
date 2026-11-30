package com.example.chess.data

import com.github.bhlangonijr.chesslib.Board

object FenValidator {
    fun isValid(fen: String): Boolean = fen.isNotBlank() && runCatching {
        val board = Board(); board.loadFromFen(fen.trim()); board.legalMoves(); board.fen.isNotBlank()
    }.getOrDefault(false)
    fun validateOrThrow(fen: String): String { require(isValid(fen)) { "Некорректная FEN-позиция" }; return fen.trim() }
}
