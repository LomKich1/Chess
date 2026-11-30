package com.example.chess.data

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square

data class ChessMove(val uci: String, val from: String, val to: String, val promotion: Char? = null)
enum class GameResult { PLAYING, WHITE_WINS, BLACK_WINS, DRAW }

class ChessRepository(initialFen: String? = null) {
    private var board = Board()
    private val history = ArrayDeque<String>()
    init { if (!initialFen.isNullOrBlank()) board.loadFromFen(FenValidator.validateOrThrow(initialFen)) }
    val fen: String get() = board.fen
    val isWhiteToMove: Boolean get() = board.sideToMove == Side.WHITE
    fun legalMoves(): List<ChessMove> = board.legalMoves().mapNotNull { m ->
        val s = m.toString().trim().lowercase()
        if (s.length < 4) null else ChessMove(s, s.substring(0,2), s.substring(2,4), s.getOrNull(4))
    }
    fun legalMovesFrom(square: String) = legalMoves().filter { it.from == square.lowercase() }
    fun makeMove(uci: String): Boolean {
        val m = board.legalMoves().firstOrNull { it.toString().trim().equals(uci.trim(), true) } ?: return false
        history.addLast(board.fen); board.doMove(m); return true
    }
    fun undoMove(): Boolean {
        if (history.isEmpty()) return false
        board = Board(); board.loadFromFen(history.removeLast()); return true
    }
    fun undoMoves(count: Int): Int { var n=0; repeat(count.coerceAtLeast(0)) { if (undoMove()) n++ }; return n }
    fun pieceAt(square: String): String = runCatching { board.getPiece(Square.valueOf(square.uppercase())).toString().uppercase() }.getOrDefault("NONE")
    fun result(): GameResult = when {
        board.isMated -> if (isWhiteToMove) GameResult.BLACK_WINS else GameResult.WHITE_WINS
        board.isStaleMate || board.isDraw -> GameResult.DRAW
        else -> GameResult.PLAYING
    }
    fun reset(fen: String? = null) { board=Board(); history.clear(); if (!fen.isNullOrBlank()) board.loadFromFen(FenValidator.validateOrThrow(fen)) }
}
