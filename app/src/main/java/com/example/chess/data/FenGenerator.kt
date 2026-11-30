package com.example.chess.data

import com.github.bhlangonijr.chesslib.Board

object FenGenerator {
    fun generateRandomPosition(): String {
        repeat(100) {
            val board = Board()
            val plies = (2..20).random() * 2
            for (i in 0 until plies) {
                val moves = board.legalMoves()
                if (moves.isEmpty()) break
                board.doMove(moves.random())
            }
            val fen = board.fen
            if (FenValidator.isValid(fen) && runCatching {
                val test = Board(); test.loadFromFen(fen)
                test.legalMoves().isNotEmpty() && !test.isMated && !test.isStaleMate
            }.getOrDefault(false)) return fen
        }
        return Board().fen
    }
}
