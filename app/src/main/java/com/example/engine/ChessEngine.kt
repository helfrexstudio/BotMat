package com.example.engine

import com.example.model.MoveBadge
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class PieceColor {
    WHITE, BLACK;
    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val value: Int, val fenChar: Char, val sanChar: Char) {
    PAWN(1, 'p', 'P'),
    KNIGHT(2, 'n', 'N'),
    BISHOP(3, 'b', 'B'),
    ROOK(4, 'r', 'R'),
    QUEEN(5, 'q', 'Q'),
    KING(6, 'k', 'K');

    companion object {
        fun fromCode(code: Int): PieceType? = entries.firstOrNull { it.value == abs(code) }
        fun fromChar(c: Char): PieceType? = entries.firstOrNull { it.fenChar == c.lowercaseChar() }
    }
}

data class ChessMove(
    val from: Int,
    val to: Int,
    val promotion: PieceType? = null
) {
    fun toUci(): String {
        val base = "${ChessEngine.squareName(from)}${ChessEngine.squareName(to)}"
        return if (promotion != null) "$base${promotion.fenChar}" else base
    }
}

data class ChessState(
    val board: List<Int>,
    val sideToMove: PieceColor = PieceColor.WHITE,
    val castlingRights: Int = 15,
    val enPassantSquare: Int = -1,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1
) {
    fun pieceAt(sq: Int): Int = board[sq]
    fun colorAt(sq: Int): PieceColor? {
        val p = board[sq]
        return when {
            p > 0 -> PieceColor.WHITE
            p < 0 -> PieceColor.BLACK
            else -> null
        }
    }
    fun typeAt(sq: Int): PieceType? = PieceType.fromCode(board[sq])
}

data class AppliedMove(
    val newState: ChessState,
    val move: ChessMove,
    val san: String,
    val capturedPiece: Int,
    val isEnPassant: Boolean,
    val isCastleKingSide: Boolean,
    val isCastleQueenSide: Boolean,
    val isPromotion: Boolean,
    val isCheck: Boolean,
    val isCheckmate: Boolean,
    val isStalemate: Boolean,
    val isInsufficientMaterial: Boolean,
    val isHalfMoveDraw: Boolean
) {
    val isGameOver: Boolean get() = isCheckmate || isStalemate || isInsufficientMaterial || isHalfMoveDraw
}

object ChessEngine {
    const val CASTLE_WK = 1
    const val CASTLE_WQ = 2
    const val CASTLE_BK = 4
    const val CASTLE_BQ = 8

    const val START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    private val KNIGHT_OFFSETS = arrayOf(
        -2 to -1, -2 to 1, -1 to -2, -1 to 2,
        1 to -2, 1 to 2, 2 to -1, 2 to 1
    )
    private val KING_OFFSETS = arrayOf(
        -1 to -1, -1 to 0, -1 to 1,
        0 to -1, 0 to 1,
        1 to -1, 1 to 0, 1 to 1
    )
    private val BISHOP_DIRS = arrayOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
    private val ROOK_DIRS = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

    private val PIECE_VALUES = intArrayOf(0, 100, 320, 335, 500, 900, 20000)

    private val PAWN_PST = intArrayOf(
         0,  0,  0,  0,  0,  0,  0,  0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
         5,  5, 10, 28, 28, 10,  5,  5,
         0,  0,  0, 24, 24,  0,  0,  0,
         5, -5,-10,  0,  0,-10, -5,  5,
         5, 10, 10,-20,-20, 10, 10,  5,
         0,  0,  0,  0,  0,  0,  0,  0
    )
    private val KNIGHT_PST = intArrayOf(
        -50,-40,-30,-30,-30,-30,-40,-50,
        -40,-20,  0,  0,  0,  0,-20,-40,
        -30,  0, 12, 16, 16, 12,  0,-30,
        -30,  5, 16, 22, 22, 16,  5,-30,
        -30,  0, 16, 22, 22, 16,  0,-30,
        -30,  5, 12, 16, 16, 12,  5,-30,
        -40,-20,  0,  5,  5,  0,-20,-40,
        -50,-40,-30,-30,-30,-30,-40,-50
    )
    private val BISHOP_PST = intArrayOf(
        -20,-10,-10,-10,-10,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  6, 12, 12,  6,  0,-10,
        -10,  5,  8, 14, 14,  8,  5,-10,
        -10,  0, 12, 14, 14, 12,  0,-10,
        -10, 10, 10, 10, 10, 10, 10,-10,
        -10,  6,  0,  0,  0,  0,  6,-10,
        -20,-10,-10,-10,-10,-10,-10,-20
    )
    private val ROOK_PST = intArrayOf(
         0,  0,  0,  0,  0,  0,  0,  0,
         5, 12, 12, 12, 12, 12, 12,  5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
         0,  0,  0,  6,  6,  0,  0,  0
    )
    private val QUEEN_PST = intArrayOf(
        -20,-10,-10, -5, -5,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  5,  5,  5,  5,  0,-10,
         -5,  0,  5,  5,  5,  5,  0, -5,
          0,  0,  5,  5,  5,  5,  0, -5,
        -10,  5,  5,  5,  5,  5,  0,-10,
        -10,  0,  5,  0,  0,  0,  0,-10,
        -20,-10,-10, -5, -5,-10,-10,-20
    )
    private val KING_PST = intArrayOf(
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -20,-30,-30,-40,-40,-30,-30,-20,
        -10,-20,-20,-20,-20,-20,-20,-10,
         20, 20,  0,  0,  0,  0, 20, 20,
         20, 32, 10,  0,  0, 10, 32, 20
    )

    private val BOOK_OPENING_MOVES = mapOf(
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -" to setOf("e2e4", "d2d4", "c2c4", "g1f3", "b1c3", "g2g3"),
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq -" to setOf("e7e5", "c7c5", "e7e6", "c7c6", "d7d5", "g8f6", "d7d6"),
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3" to setOf("e7e5", "c7c5", "e7e6", "c7c6", "d7d5", "g8f6", "d7d6"),
        "rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR b KQkq -" to setOf("d7d5", "g8f6", "e7e6", "f7f5", "c7c5", "g7g6"),
        "rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR b KQkq d3" to setOf("d7d5", "g8f6", "e7e6", "f7f5", "c7c5", "g7g6"),
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to setOf("g1f3", "b1c3", "f2f4", "f1c4", "d2d4"),
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to setOf("g1f3", "b1c3", "c2c3", "d2d4"),
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq -" to setOf("b8c6", "g8f6", "d7d6"),
        "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq -" to setOf("f1b5", "f1c4", "d2d4", "b1c3"),
        "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w KQkq -" to setOf("c2c4", "g1f3", "c1f4", "b1c3"),
        "rnbqkbnr/pppppppp/8/8/2P5/8/PP1PPPPP/RNBQKBNR b KQkq -" to setOf("e7e5", "c7c5", "g8f6", "e7e6")
    )

    fun rowOf(sq: Int): Int = sq / 8
    fun colOf(sq: Int): Int = sq % 8
    fun indexOf(row: Int, col: Int): Int = row * 8 + col
    fun isValidSquare(row: Int, col: Int): Boolean = row in 0..7 && col in 0..7

    fun squareName(sq: Int): String = "${'a' + colOf(sq)}${'8' - rowOf(sq)}"

    fun parseSquare(name: String): Int? {
        if (name.length != 2) return null
        val col = name[0] - 'a'
        val row = '8' - name[1]
        return if (isValidSquare(row, col)) indexOf(row, col) else null
    }

    fun parseUci(uci: String): ChessMove? {
        val cleaned = uci.trim().lowercase()
        if (cleaned.length < 4) return null
        val from = parseSquare(cleaned.substring(0, 2)) ?: return null
        val to = parseSquare(cleaned.substring(2, 4)) ?: return null
        val promo = if (cleaned.length >= 5) PieceType.fromChar(cleaned[4]) else null
        return ChessMove(from, to, promo)
    }

    fun initialState(): ChessState = parseFen(START_FEN)

    fun parseFen(fen: String): ChessState {
        val parts = fen.trim().split(Regex("\\s+"))
        val board = IntArray(64)
        val rows = parts[0].split("/")
        for (r in 0 until min(8, rows.size)) {
            var c = 0
            for (ch in rows[r]) {
                if (ch.isDigit()) c += ch - '0'
                else {
                    val type = PieceType.fromChar(ch) ?: continue
                    val signed = if (ch.isUpperCase()) type.value else -type.value
                    if (c in 0..7) board[indexOf(r, c)] = signed
                    c++
                }
            }
        }
        val side = if (parts.getOrNull(1) == "b") PieceColor.BLACK else PieceColor.WHITE
        val castleStr = parts.getOrNull(2) ?: "-"
        var castle = 0
        if ('K' in castleStr) castle = castle or CASTLE_WK
        if ('Q' in castleStr) castle = castle or CASTLE_WQ
        if ('k' in castleStr) castle = castle or CASTLE_BK
        if ('q' in castleStr) castle = castle or CASTLE_BQ
        val ep = parts.getOrNull(3)?.let { if (it == "-") -1 else parseSquare(it) ?: -1 } ?: -1
        val half = parts.getOrNull(4)?.toIntOrNull() ?: 0
        val full = parts.getOrNull(5)?.toIntOrNull() ?: 1
        return ChessState(board.toList(), side, castle, ep, half, full)
    }

    fun toFen(state: ChessState): String {
        val sb = StringBuilder()
        for (r in 0..7) {
            var empty = 0
            for (c in 0..7) {
                val p = state.board[indexOf(r, c)]
                if (p == 0) empty++
                else {
                    if (empty > 0) { sb.append(empty); empty = 0 }
                    val type = PieceType.fromCode(p)!!
                    sb.append(if (p > 0) type.fenChar.uppercaseChar() else type.fenChar)
                }
            }
            if (empty > 0) sb.append(empty)
            if (r < 7) sb.append('/')
        }
        sb.append(if (state.sideToMove == PieceColor.WHITE) " w " else " b ")
        val cStr = buildString {
            if (state.castlingRights and CASTLE_WK != 0) append('K')
            if (state.castlingRights and CASTLE_WQ != 0) append('Q')
            if (state.castlingRights and CASTLE_BK != 0) append('k')
            if (state.castlingRights and CASTLE_BQ != 0) append('q')
        }.ifEmpty { "-" }
        sb.append(cStr).append(' ')
        sb.append(if (state.enPassantSquare == -1) "-" else squareName(state.enPassantSquare))
        sb.append(' ').append(state.halfMoveClock).append(' ').append(state.fullMoveNumber)
        return sb.toString()
    }

    private fun fenPositionKey(state: ChessState): String = toFen(state).split(" ").take(4).joinToString(" ")

    fun findKing(board: List<Int>, color: PieceColor): Int {
        val target = if (color == PieceColor.WHITE) PieceType.KING.value else -PieceType.KING.value
        for (i in 0..63) if (board[i] == target) return i
        return -1
    }

    fun isSquareAttacked(board: List<Int>, square: Int, byColor: PieceColor): Boolean {
        val r = rowOf(square)
        val c = colOf(square)
        val sign = if (byColor == PieceColor.WHITE) 1 else -1

        val pawnRow = if (byColor == PieceColor.WHITE) r + 1 else r - 1
        if (pawnRow in 0..7) {
            if (c - 1 >= 0 && board[indexOf(pawnRow, c - 1)] == sign * PieceType.PAWN.value) return true
            if (c + 1 <= 7 && board[indexOf(pawnRow, c + 1)] == sign * PieceType.PAWN.value) return true
        }
        for ((dr, dc) in KNIGHT_OFFSETS) {
            val nr = r + dr; val nc = c + dc
            if (isValidSquare(nr, nc) && board[indexOf(nr, nc)] == sign * PieceType.KNIGHT.value) return true
        }
        for ((dr, dc) in KING_OFFSETS) {
            val nr = r + dr; val nc = c + dc
            if (isValidSquare(nr, nc) && board[indexOf(nr, nc)] == sign * PieceType.KING.value) return true
        }
        for ((dr, dc) in BISHOP_DIRS) {
            var nr = r + dr; var nc = c + dc
            while (isValidSquare(nr, nc)) {
                val p = board[indexOf(nr, nc)]
                if (p != 0) {
                    if (p == sign * PieceType.BISHOP.value || p == sign * PieceType.QUEEN.value) return true
                    break
                }
                nr += dr; nc += dc
            }
        }
        for ((dr, dc) in ROOK_DIRS) {
            var nr = r + dr; var nc = c + dc
            while (isValidSquare(nr, nc)) {
                val p = board[indexOf(nr, nc)]
                if (p != 0) {
                    if (p == sign * PieceType.ROOK.value || p == sign * PieceType.QUEEN.value) return true
                    break
                }
                nr += dr; nc += dc
            }
        }
        return false
    }

    fun isInCheck(state: ChessState, color: PieceColor = state.sideToMove): Boolean {
        val kingSq = findKing(state.board, color)
        if (kingSq == -1) return false
        return isSquareAttacked(state.board, kingSq, color.opposite())
    }

    fun generateLegalMoves(state: ChessState): List<ChessMove> {
        val pseudo = generatePseudoLegalMoves(state)
        val legal = ArrayList<ChessMove>(pseudo.size)
        for (move in pseudo) {
            val next = makeMoveUnchecked(state, move)
            if (!isInCheck(next, state.sideToMove)) legal.add(move)
        }
        return legal
    }

    fun legalMovesFrom(state: ChessState, fromSquare: Int): List<ChessMove> =
        generateLegalMoves(state).filter { it.from == fromSquare }

    private fun generatePseudoLegalMoves(state: ChessState): List<ChessMove> {
        val moves = ArrayList<ChessMove>(40)
        val color = state.sideToMove
        val board = state.board
        for (sq in 0..63) {
            val p = board[sq]
            if (p == 0 || (p > 0) != (color == PieceColor.WHITE)) continue
            val r = rowOf(sq); val c = colOf(sq)
            when (abs(p)) {
                PieceType.PAWN.value -> {
                    val dir = if (color == PieceColor.WHITE) -1 else 1
                    val startRow = if (color == PieceColor.WHITE) 6 else 1
                    val promoRow = if (color == PieceColor.WHITE) 0 else 7
                    val nr = r + dir
                    if (nr in 0..7) {
                        val oneSq = indexOf(nr, c)
                        if (board[oneSq] == 0) {
                            if (nr == promoRow) addPromotions(moves, sq, oneSq)
                            else {
                                moves.add(ChessMove(sq, oneSq))
                                if (r == startRow) {
                                    val twoSq = indexOf(r + dir * 2, c)
                                    if (board[twoSq] == 0) moves.add(ChessMove(sq, twoSq))
                                }
                            }
                        }
                        for (dc in intArrayOf(-1, 1)) {
                            val nc = c + dc
                            if (nc in 0..7) {
                                val capSq = indexOf(nr, nc)
                                val target = board[capSq]
                                if (target != 0 && (target > 0) != (color == PieceColor.WHITE)) {
                                    if (nr == promoRow) addPromotions(moves, sq, capSq)
                                    else moves.add(ChessMove(sq, capSq))
                                } else if (capSq == state.enPassantSquare) {
                                    moves.add(ChessMove(sq, capSq))
                                }
                            }
                        }
                    }
                }
                PieceType.KNIGHT.value -> {
                    for ((dr, dc) in KNIGHT_OFFSETS) {
                        val nr = r + dr; val nc = c + dc
                        if (isValidSquare(nr, nc)) {
                            val to = indexOf(nr, nc)
                            val target = board[to]
                            if (target == 0 || (target > 0) != (color == PieceColor.WHITE)) moves.add(ChessMove(sq, to))
                        }
                    }
                }
                PieceType.BISHOP.value -> addSlidingMoves(board, sq, r, c, BISHOP_DIRS, color, moves)
                PieceType.ROOK.value -> addSlidingMoves(board, sq, r, c, ROOK_DIRS, color, moves)
                PieceType.QUEEN.value -> {
                    addSlidingMoves(board, sq, r, c, BISHOP_DIRS, color, moves)
                    addSlidingMoves(board, sq, r, c, ROOK_DIRS, color, moves)
                }
                PieceType.KING.value -> {
                    for ((dr, dc) in KING_OFFSETS) {
                        val nr = r + dr; val nc = c + dc
                        if (isValidSquare(nr, nc)) {
                            val to = indexOf(nr, nc)
                            val target = board[to]
                            if (target == 0 || (target > 0) != (color == PieceColor.WHITE)) moves.add(ChessMove(sq, to))
                        }
                    }
                    val opp = color.opposite()
                    if (color == PieceColor.WHITE && sq == indexOf(7, 4) && !isSquareAttacked(board, sq, opp)) {
                        if (state.castlingRights and CASTLE_WK != 0 &&
                            board[indexOf(7, 5)] == 0 && board[indexOf(7, 6)] == 0 &&
                            board[indexOf(7, 7)] == PieceType.ROOK.value &&
                            !isSquareAttacked(board, indexOf(7, 5), opp) &&
                            !isSquareAttacked(board, indexOf(7, 6), opp)
                        ) moves.add(ChessMove(sq, indexOf(7, 6)))
                        if (state.castlingRights and CASTLE_WQ != 0 &&
                            board[indexOf(7, 3)] == 0 && board[indexOf(7, 2)] == 0 && board[indexOf(7, 1)] == 0 &&
                            board[indexOf(7, 0)] == PieceType.ROOK.value &&
                            !isSquareAttacked(board, indexOf(7, 3), opp) &&
                            !isSquareAttacked(board, indexOf(7, 2), opp)
                        ) moves.add(ChessMove(sq, indexOf(7, 2)))
                    } else if (color == PieceColor.BLACK && sq == indexOf(0, 4) && !isSquareAttacked(board, sq, opp)) {
                        if (state.castlingRights and CASTLE_BK != 0 &&
                            board[indexOf(0, 5)] == 0 && board[indexOf(0, 6)] == 0 &&
                            board[indexOf(0, 7)] == -PieceType.ROOK.value &&
                            !isSquareAttacked(board, indexOf(0, 5), opp) &&
                            !isSquareAttacked(board, indexOf(0, 6), opp)
                        ) moves.add(ChessMove(sq, indexOf(0, 6)))
                        if (state.castlingRights and CASTLE_BQ != 0 &&
                            board[indexOf(0, 3)] == 0 && board[indexOf(0, 2)] == 0 && board[indexOf(0, 1)] == 0 &&
                            board[indexOf(0, 0)] == -PieceType.ROOK.value &&
                            !isSquareAttacked(board, indexOf(0, 3), opp) &&
                            !isSquareAttacked(board, indexOf(0, 2), opp)
                        ) moves.add(ChessMove(sq, indexOf(0, 2)))
                    }
                }
            }
        }
        return moves
    }

    private fun addPromotions(moves: MutableList<ChessMove>, from: Int, to: Int) {
        moves.add(ChessMove(from, to, PieceType.QUEEN))
        moves.add(ChessMove(from, to, PieceType.ROOK))
        moves.add(ChessMove(from, to, PieceType.BISHOP))
        moves.add(ChessMove(from, to, PieceType.KNIGHT))
    }

    private fun addSlidingMoves(
        board: List<Int>, sq: Int, r: Int, c: Int,
        dirs: Array<Pair<Int, Int>>, color: PieceColor, moves: MutableList<ChessMove>
    ) {
        for ((dr, dc) in dirs) {
            var nr = r + dr; var nc = c + dc
            while (isValidSquare(nr, nc)) {
                val to = indexOf(nr, nc)
                val target = board[to]
                if (target == 0) moves.add(ChessMove(sq, to))
                else {
                    if ((target > 0) != (color == PieceColor.WHITE)) moves.add(ChessMove(sq, to))
                    break
                }
                nr += dr; nc += dc
            }
        }
    }

    fun makeMoveUnchecked(state: ChessState, move: ChessMove): ChessState {
        val board = state.board.toMutableList()
        val movingPiece = board[move.from]
        val type = PieceType.fromCode(movingPiece)
        val color = state.sideToMove
        val sign = if (color == PieceColor.WHITE) 1 else -1
        var captured = board[move.to]
        var newEp = -1
        var newCastle = state.castlingRights

        if (type == PieceType.PAWN && move.to == state.enPassantSquare && captured == 0) {
            val capturedSq = indexOf(rowOf(move.from), colOf(move.to))
            captured = board[capturedSq]
            board[capturedSq] = 0
        }

        board[move.from] = 0
        board[move.to] = if (move.promotion != null) sign * move.promotion.value else movingPiece

        if (type == PieceType.PAWN && abs(rowOf(move.to) - rowOf(move.from)) == 2) {
            newEp = indexOf((rowOf(move.from) + rowOf(move.to)) / 2, colOf(move.from))
        }

        if (type == PieceType.KING) {
            val colDiff = colOf(move.to) - colOf(move.from)
            if (colDiff == 2) {
                val row = rowOf(move.from)
                board[indexOf(row, 5)] = board[indexOf(row, 7)]
                board[indexOf(row, 7)] = 0
            } else if (colDiff == -2) {
                val row = rowOf(move.from)
                board[indexOf(row, 3)] = board[indexOf(row, 0)]
                board[indexOf(row, 0)] = 0
            }
            newCastle = if (color == PieceColor.WHITE) newCastle and (CASTLE_WK or CASTLE_WQ).inv()
            else newCastle and (CASTLE_BK or CASTLE_BQ).inv()
        }

        if (move.from == indexOf(7, 0) || move.to == indexOf(7, 0)) newCastle = newCastle and CASTLE_WQ.inv()
        if (move.from == indexOf(7, 7) || move.to == indexOf(7, 7)) newCastle = newCastle and CASTLE_WK.inv()
        if (move.from == indexOf(0, 0) || move.to == indexOf(0, 0)) newCastle = newCastle and CASTLE_BQ.inv()
        if (move.from == indexOf(0, 7) || move.to == indexOf(0, 7)) newCastle = newCastle and CASTLE_BK.inv()

        val nextHalf = if (type == PieceType.PAWN || captured != 0) 0 else state.halfMoveClock + 1
        val nextFull = if (color == PieceColor.BLACK) state.fullMoveNumber + 1 else state.fullMoveNumber
        return ChessState(board, color.opposite(), newCastle, newEp, nextHalf, nextFull)
    }

    fun applyMove(state: ChessState, move: ChessMove): AppliedMove? {
        val legal = generateLegalMoves(state)
        val matched = legal.firstOrNull {
            it.from == move.from && it.to == move.to &&
                (it.promotion == move.promotion || (move.promotion == null && it.promotion == PieceType.QUEEN))
        } ?: return null
        val movingPiece = state.board[matched.from]
        val type = PieceType.fromCode(movingPiece)!!
        val isEnPassant = type == PieceType.PAWN && matched.to == state.enPassantSquare && state.board[matched.to] == 0
        val capturedPiece = if (isEnPassant) state.board[indexOf(rowOf(matched.from), colOf(matched.to))] else state.board[matched.to]
        val isCastleK = type == PieceType.KING && colOf(matched.to) - colOf(matched.from) == 2
        val isCastleQ = type == PieceType.KING && colOf(matched.to) - colOf(matched.from) == -2
        val newState = makeMoveUnchecked(state, matched)
        val inCheck = isInCheck(newState, newState.sideToMove)
        val nextMoves = generateLegalMoves(newState)
        val isCheckmate = inCheck && nextMoves.isEmpty()
        val isStalemate = !inCheck && nextMoves.isEmpty()
        val isInsufficient = isInsufficientMaterial(newState.board)
        val isHalfMoveDraw = newState.halfMoveClock >= 100
        val san = buildSan(state, legal, matched, type, capturedPiece != 0 || isEnPassant, isCastleK, isCastleQ, inCheck, isCheckmate)
        return AppliedMove(newState, matched, san, capturedPiece, isEnPassant, isCastleK, isCastleQ, matched.promotion != null, inCheck, isCheckmate, isStalemate, isInsufficient, isHalfMoveDraw)
    }

    private fun buildSan(
        state: ChessState, allLegal: List<ChessMove>, move: ChessMove, type: PieceType,
        isCapture: Boolean, isCastleK: Boolean, isCastleQ: Boolean, isCheck: Boolean, isCheckmate: Boolean
    ): String {
        val base = when {
            isCastleK -> "O-O"
            isCastleQ -> "O-O-O"
            type == PieceType.PAWN -> {
                val cap = if (isCapture) "${'a' + colOf(move.from)}x" else ""
                val promo = if (move.promotion != null) "=${move.promotion.sanChar}" else ""
                "$cap${squareName(move.to)}$promo"
            }
            else -> {
                val ambig = allLegal.filter { it.to == move.to && it.from != move.from && state.typeAt(it.from) == type }
                val disambig = when {
                    ambig.isEmpty() -> ""
                    ambig.none { colOf(it.from) == colOf(move.from) } -> "${'a' + colOf(move.from)}"
                    ambig.none { rowOf(it.from) == rowOf(move.from) } -> "${'8' - rowOf(move.from)}"
                    else -> squareName(move.from)
                }
                val cap = if (isCapture) "x" else ""
                "${type.sanChar}$disambig$cap${squareName(move.to)}"
            }
        }
        return when {
            isCheckmate -> "$base#"
            isCheck -> "$base+"
            else -> base
        }
    }

    fun isInsufficientMaterial(board: List<Int>): Boolean {
        val minors = mutableListOf<Int>()
        for (p in board) {
            when (abs(p)) {
                0, PieceType.KING.value -> {}
                PieceType.PAWN.value, PieceType.ROOK.value, PieceType.QUEEN.value -> return false
                else -> minors.add(p)
            }
        }
        return minors.size <= 1
    }

    fun evaluate(state: ChessState): Int {
        var score = 0
        for (sq in 0..63) {
            val p = state.board[sq]
            if (p == 0) continue
            val isWhite = p > 0
            val absP = abs(p)
            val pstIndex = if (isWhite) sq else (7 - rowOf(sq)) * 8 + colOf(sq)
            val pst = when (absP) {
                1 -> PAWN_PST[pstIndex]; 2 -> KNIGHT_PST[pstIndex]; 3 -> BISHOP_PST[pstIndex]
                4 -> ROOK_PST[pstIndex]; 5 -> QUEEN_PST[pstIndex]; 6 -> KING_PST[pstIndex]; else -> 0
            }
            val valWithPos = PIECE_VALUES[absP] + pst
            score += if (isWhite) valWithPos else -valWithPos
        }
        return score
    }

    private fun orderMoves(state: ChessState, moves: List<ChessMove>): List<ChessMove> =
        moves.sortedByDescending { move ->
            val target = abs(state.board[move.to])
            val attacker = abs(state.board[move.from])
            var s = 0
            if (target > 0) s += 10 * PIECE_VALUES[target] - PIECE_VALUES[attacker]
            if (move.promotion != null) s += 800
            if (rowOf(move.to) in 2..5 && colOf(move.to) in 2..5) s += 15
            s
        }

    private fun negamax(state: ChessState, depth: Int, alphaInit: Int, beta: Int): Int {
        var alpha = alphaInit
        val legal = generateLegalMoves(state)
        if (legal.isEmpty()) return if (isInCheck(state)) -19000 - depth * 100 else 0
        if (depth <= 0) return quiescence(state, alpha, beta, 2)
        var best = -30000
        for (move in orderMoves(state, legal)) {
            val score = -negamax(makeMoveUnchecked(state, move), depth - 1, -beta, -alpha)
            if (score > best) best = score
            if (score > alpha) alpha = score
            if (alpha >= beta) break
        }
        return best
    }

    private fun quiescence(state: ChessState, alphaInit: Int, beta: Int, qDepth: Int): Int {
        var alpha = alphaInit
        val standPat = evaluate(state) * if (state.sideToMove == PieceColor.WHITE) 1 else -1
        if (standPat >= beta) return beta
        if (alpha < standPat) alpha = standPat
        if (qDepth <= 0) return standPat
        val captures = generateLegalMoves(state).filter { state.board[it.to] != 0 || it.promotion != null }
        for (move in orderMoves(state, captures)) {
            val score = -quiescence(makeMoveUnchecked(state, move), -beta, -alpha, qDepth - 1)
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    fun findBestMove(state: ChessState, depth: Int = 2): Pair<ChessMove?, Int> {
        val legal = generateLegalMoves(state)
        if (legal.isEmpty()) return null to 0
        var bestMove = legal.first()
        var bestScore = -30000
        var alpha = -30000
        for (move in orderMoves(state, legal)) {
            val score = -negamax(makeMoveUnchecked(state, move), depth - 1, -30000, -alpha)
            if (score > bestScore) { bestScore = score; bestMove = move }
            if (score > alpha) alpha = score
        }
        return bestMove to bestScore
    }

    /**
     * Returns a legal move that delivers immediate checkmate, or null if none exists.
     */
    fun findMateIn1(state: ChessState): ChessMove? {
        val legal = generateLegalMoves(state)
        for (m in legal) {
            val next = makeMoveUnchecked(state, m)
            if (isInCheck(next, next.sideToMove) && generateLegalMoves(next).isEmpty()) {
                return m
            }
        }
        return null
    }

    /**
     * Strictly verifies whether [firstMove] forces checkmate in 2 (opponent has legal replies,
     * and EVERY single legal opponent reply allows an immediate mate-in-1).
     * Returns (bestDefenseMove, matingReply) if strictly forced, or null otherwise.
     */
    fun verifyForcedMateIn2(state: ChessState, firstMove: ChessMove): Pair<ChessMove, ChessMove>? {
        val legal1 = generateLegalMoves(state)
        if (legal1.none { it.from == firstMove.from && it.to == firstMove.to && (it.promotion == firstMove.promotion || (firstMove.promotion == null && it.promotion == PieceType.QUEEN)) }) {
            return null
        }
        val after1 = makeMoveUnchecked(state, firstMove)
        val replies = generateLegalMoves(after1)
        if (replies.isEmpty()) return null // already mate-in-1 or stalemate
        var chosenReply: ChessMove? = null
        var chosenMate: ChessMove? = null
        for (reply in replies) {
            val afterReply = makeMoveUnchecked(after1, reply)
            val mate = findMateIn1(afterReply) ?: return null // opponent escaped!
            if (chosenReply == null) {
                chosenReply = reply
                chosenMate = mate
            } else if (after1.board[reply.to] != 0 && after1.board[chosenReply.to] == 0) {
                // Prefer showing the most forcing capture reply (e.g. sacrificing into recapture)
                chosenReply = reply
                chosenMate = mate
            }
        }
        return if (chosenReply != null && chosenMate != null) chosenReply to chosenMate else null
    }

    /**
     * Strictly verifies a forced mate-in-3 line [m1, r1, m2, r2, m3] OR checks if m1 forces mate in <= 3
     * against all legal opponent replies.
     */
    fun verifyForcedMateIn3(state: ChessState, firstMove: ChessMove): Boolean {
        val after1 = makeMoveUnchecked(state, firstMove)
        val replies1 = generateLegalMoves(after1)
        if (replies1.isEmpty()) return false
        for (r1 in replies1) {
            val afterR1 = makeMoveUnchecked(after1, r1)
            val hasM2 = findMateIn1(afterR1) != null ||
                generateLegalMoves(afterR1).any { m2 -> verifyForcedMateIn2(afterR1, m2) != null }
            if (!hasM2) return false
        }
        return true
    }

    fun pickEloMove(state: ChessState, elo: Int): ChessMove? {
        val legal = generateLegalMoves(state)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal.first()
        val clamped = elo.coerceIn(1, 2500)
        if (clamped < 250 && Random.nextFloat() < 0.78f) return legal.random()
        val depth = when { clamped < 900 -> 1; clamped < 1850 -> 2; else -> 3 }
        val scored = orderMoves(state, legal).take(16).map { move ->
            move to -negamax(makeMoveUnchecked(state, move), depth - 1, -30000, 30000)
        }.sortedByDescending { it.second }
        val pickIndex = when {
            clamped >= 2200 -> 0
            clamped >= 1800 -> if (Random.nextFloat() < 0.85f) 0 else min(1, scored.lastIndex)
            clamped >= 1300 -> {
                val r = Random.nextFloat()
                when { r < 0.65f -> 0; r < 0.90f -> min(1, scored.lastIndex); else -> min(2, scored.lastIndex) }
            }
            clamped >= 700 -> Random.nextInt(min(4, scored.size))
            else -> Random.nextInt(min(scored.size, max(3, scored.size / 2)))
        }
        return scored[pickIndex].first
    }

    /**
     * Pre-trained offline chess bot move selector (works with zero internet / zero AI API calls).
     * Combines classic opening book theory with Elo-calibrated tactical search.
     */
    fun pickOfflineTrainedMove(state: ChessState, elo: Int): ChessMove? {
        val legal = generateLegalMoves(state)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal.first()
        val clamped = elo.coerceIn(1, 2500)
        if (state.fullMoveNumber <= 5 && clamped >= 650) {
            val bookSet = BOOK_OPENING_MOVES[fenPositionKey(state)]
            if (!bookSet.isNullOrEmpty()) {
                val matching = legal.filter { it.toUci() in bookSet }
                if (matching.isNotEmpty() && Random.nextFloat() < 0.85f) {
                    return matching.random()
                }
            }
        }
        return pickEloMove(state, clamped)
    }

    fun findThreatMove(state: ChessState): ChessMove? {
        if (isInCheck(state)) return null
        val flipped = state.copy(sideToMove = state.sideToMove.opposite(), enPassantSquare = -1)
        val (threat, score) = findBestMove(flipped, depth = 2)
        return if (score > 80) threat else null
    }

    fun isBookMove(stateBefore: ChessState, move: ChessMove): Boolean {
        if (stateBefore.fullMoveNumber > 5) return false
        val set = BOOK_OPENING_MOVES[fenPositionKey(stateBefore)] ?: return false
        return move.toUci() in set
    }

    /**
     * Classifies a player move based on lookahead foresight:
     * - BOOK: recognized opening theory move.
     * - BRILLIANT (!!): checkmate, genuine sacrifice winning decisively 3-ply+, or unique forced mate in 2/3.
     * - GOOD (!): anticipates opponent's reply & follow-up (2-ply+), beating ordinary alternatives by >= 55 cp
     *             or winning material/tactical advantage after opponent's best defense.
     * - NORMAL (!?): solid everyday move without deep tactical breakthrough or serious error.
     * - MISTAKE (?): meaningful error (eval loss >= 140 cp).
     * - BLUNDER (??): major blunder (eval loss >= 280 cp or allows forced mate).
     */
    fun classifyMove(
        stateBefore: ChessState, move: ChessMove, applied: AppliedMove,
        bestMoveBefore: ChessMove?, bestScoreBefore: Int
    ): MoveBadge {
        if (isBookMove(stateBefore, move)) return MoveBadge.BOOK
        if (applied.isCheckmate) return MoveBadge.BRILLIANT

        val legal = generateLegalMoves(stateBefore)
        val evalBeforeStatic = evaluate(stateBefore) * if (stateBefore.sideToMove == PieceColor.WHITE) 1 else -1

        // Score top candidate moves with 2-ply search to know how unique/strong this move really is
        val candidates = orderMoves(stateBefore, legal).take(12)
        val topScores = candidates.map { cand ->
            val sc = -negamax(makeMoveUnchecked(stateBefore, cand), 1, -30000, 30000)
            cand to sc
        }.sortedByDescending { it.second }

        val playedScore = -negamax(applied.newState, 1, -30000, 30000)
        val topScore = max(bestScoreBefore, topScores.firstOrNull()?.second ?: playedScore)
        val secondBestScore = topScores.getOrNull(1)?.second ?: (playedScore - 150)
        val evalLoss = topScore - playedScore
        val gapOverSecond = playedScore - secondBestScore

        val materialBefore = materialBalanceForSide(stateBefore, stateBefore.sideToMove)
        val materialAfter = materialBalanceForSide(applied.newState, stateBefore.sideToMove)
        val sacrificed = materialAfter < materialBefore - 150 &&
            (stateBefore.board[move.to] == 0 || abs(stateBefore.board[move.from]) > abs(stateBefore.board[move.to]))

        // Check for forced 2-move or 3-move win (depth-3 confirmation only for strong/sacrifice candidates)
        val isUniqueTop = (move == bestMoveBefore || evalLoss <= 18)
        if (sacrificed && evalLoss <= 40) {
            val deepAfter = -negamax(applied.newState, 2, -30000, 30000)
            if (deepAfter >= 260 || deepAfter >= 15000) return MoveBadge.BRILLIANT
        }
        if (isUniqueTop && (gapOverSecond >= 200 || playedScore >= 15000)) {
            if (verifyForcedMateIn2(stateBefore, move) != null) return MoveBadge.BRILLIANT
            if (gapOverSecond >= 260 && (applied.isCheck || stateBefore.board[move.to] != 0 || sacrificed)) {
                val deepCheck = -negamax(applied.newState, 2, -30000, 30000)
                if (deepCheck >= 280) return MoveBadge.BRILLIANT
            }
        }

        // Serious errors first
        if (evalLoss >= 280 || (playedScore <= -15000 && topScore > -15000)) return MoveBadge.BLUNDER
        if (evalLoss >= 140) return MoveBadge.MISTAKE

        // GOOD (!) only when the move shows real 2-ply tactical/positional foresight:
        // clearly beats the second-best move OR creates a tangible net gain after opponent's reply.
        val netGainAfterReply = playedScore - evalBeforeStatic
        val showsTwoMoveForesight = isUniqueTop && (
            gapOverSecond >= 55 ||
                (applied.isCheck && netGainAfterReply >= 85) ||
                (netGainAfterReply >= 110 && stateBefore.board[move.to] != 0)
            )
        if (showsTwoMoveForesight) return MoveBadge.GOOD

        return MoveBadge.NORMAL
    }

    private fun materialBalanceForSide(state: ChessState, color: PieceColor): Int {
        var total = 0
        for (p in state.board) {
            if (p == 0 || abs(p) == PieceType.KING.value) continue
            val v = PIECE_VALUES[abs(p)]
            total += if ((p > 0) == (color == PieceColor.WHITE)) v else -v
        }
        return total
    }

    fun detectOpeningName(sanHistory: List<String>): String? {
        if (sanHistory.isEmpty()) return null
        val joined = sanHistory.take(6).joinToString(" ")
        return when {
            joined.startsWith("e4 e5 Nf3 Nc6 Bb5") -> "Ruy Lopez"
            joined.startsWith("e4 e5 Nf3 Nc6 Bc4") -> "Italian Game"
            joined.startsWith("e4 e5 Nf3 Nc6 d4") -> "Scotch Game"
            joined.startsWith("e4 e5 f4") -> "King's Gambit"
            joined.startsWith("e4 c5") -> "Sicilian Defense"
            joined.startsWith("e4 e6") -> "French Defense"
            joined.startsWith("e4 c6") -> "Caro-Kann Defense"
            joined.startsWith("e4 d5") -> "Scandinavian Defense"
            joined.startsWith("d4 d5 c4") -> "Queen's Gambit"
            joined.startsWith("d4 Nf6 c4 g6") -> "King's Indian Defense"
            joined.startsWith("c4") -> "English Opening"
            joined.startsWith("e4") -> "King's Pawn Opening"
            joined.startsWith("d4") -> "Queen's Pawn Opening"
            else -> null
        }
    }

    fun countMaterialDiff(board: List<Int>): Int {
        var diff = 0
        for (p in board) {
            if (p == 0 || abs(p) == PieceType.KING.value) continue
            val v = when (abs(p)) { 1 -> 1; 2 -> 3; 3 -> 3; 4 -> 5; 5 -> 9; else -> 0 }
            diff += if (p > 0) v else -v
        }
        return diff
    }
}
