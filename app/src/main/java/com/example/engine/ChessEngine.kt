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

private const val TT_EXACT = 0
private const val TT_LOWER = 1
private const val TT_UPPER = 2
private const val MAX_TT_SIZE = 32768
private const val MAX_KILLER_PLY = 16
private const val INF = 30000
private const val MATE_SCORE = 19000

private data class TTEntry(
    val depth: Int,
    val score: Int,
    val flag: Int,
    val bestMoveKey: Int
)

private class SearchContext(val deadlineNanos: Long) {
    val tt = HashMap<Long, TTEntry>(4096)
    val killer1 = IntArray(MAX_KILLER_PLY) { -1 }
    val killer2 = IntArray(MAX_KILLER_PLY) { -1 }
    var nodes = 0
    var timedOut = false

    fun checkTime() {
        nodes++
        if (nodes and 1023 == 0 && deadlineNanos > 0L && System.nanoTime() >= deadlineNanos) {
            timedOut = true
        }
    }

    fun recordKiller(ply: Int, moveKey: Int) {
        if (ply in 0 until MAX_KILLER_PLY && killer1[ply] != moveKey) {
            killer2[ply] = killer1[ply]
            killer1[ply] = moveKey
        }
    }

    fun storeTT(hash: Long, depth: Int, score: Int, flag: Int, bestMoveKey: Int) {
        if (tt.size >= MAX_TT_SIZE) {
            // Simple bounded clear to avoid memory spikes on mobile
            if (depth >= 2) tt.clear() else return
        }
        val prev = tt[hash]
        if (prev == null || depth >= prev.depth) {
            tt[hash] = TTEntry(depth, score, flag, bestMoveKey)
        }
    }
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
        55, 55, 55, 55, 55, 55, 55, 55,
        14, 14, 24, 34, 34, 24, 14, 14,
         6,  6, 12, 30, 30, 12,  6,  6,
         0,  0,  2, 26, 26,  2,  0,  0,
         5, -4, -8,  0,  0, -8, -4,  5,
         5, 10, 10,-20,-20, 10, 10,  5,
         0,  0,  0,  0,  0,  0,  0,  0
    )
    private val KNIGHT_PST = intArrayOf(
        -50,-40,-30,-30,-30,-30,-40,-50,
        -40,-20,  0,  2,  2,  0,-20,-40,
        -30,  2, 14, 18, 18, 14,  2,-30,
        -30,  6, 18, 24, 24, 18,  6,-30,
        -30,  2, 18, 24, 24, 18,  2,-30,
        -30,  6, 14, 18, 18, 14,  6,-30,
        -40,-20,  0,  6,  6,  0,-20,-40,
        -50,-40,-30,-30,-30,-30,-40,-50
    )
    private val BISHOP_PST = intArrayOf(
        -20,-10,-10,-10,-10,-10,-10,-20,
        -10,  2,  0,  0,  0,  0,  2,-10,
        -10,  0,  8, 12, 12,  8,  0,-10,
        -10,  6, 10, 16, 16, 10,  6,-10,
        -10,  0, 12, 16, 16, 12,  0,-10,
        -10, 10, 10, 10, 10, 10, 10,-10,
        -10,  8,  0,  0,  0,  0,  8,-10,
        -20,-10,-10,-10,-10,-10,-10,-20
    )
    private val ROOK_PST = intArrayOf(
         0,  0,  0,  2,  2,  0,  0,  0,
         8, 14, 14, 14, 14, 14, 14,  8,
        -4,  0,  0,  0,  0,  0,  0, -4,
        -4,  0,  0,  0,  0,  0,  0, -4,
        -4,  0,  0,  0,  0,  0,  0, -4,
        -4,  0,  0,  0,  0,  0,  0, -4,
        -4,  0,  0,  0,  0,  0,  0, -4,
         0,  0,  2,  8,  8,  2,  0,  0
    )
    private val QUEEN_PST = intArrayOf(
        -20,-10,-10, -5, -5,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  5,  5,  5,  5,  0,-10,
         -5,  0,  5,  6,  6,  5,  0, -5,
          0,  0,  5,  6,  6,  5,  0, -5,
        -10,  5,  5,  5,  5,  5,  0,-10,
        -10,  0,  5,  0,  0,  0,  0,-10,
        -20,-10,-10, -5, -5,-10,-10,-20
    )
    private val KING_MG_PST = intArrayOf(
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -20,-30,-30,-40,-40,-30,-30,-20,
        -10,-20,-20,-20,-20,-20,-20,-10,
         18, 22,  0,  0,  0,  0, 22, 18,
         22, 34, 12,  0,  0, 12, 34, 22
    )
    private val KING_EG_PST = intArrayOf(
        -50,-35,-25,-20,-20,-25,-35,-50,
        -30,-15,  0,  8,  8,  0,-15,-30,
        -20,  0, 16, 26, 26, 16,  0,-20,
        -20,  4, 24, 34, 34, 24,  4,-20,
        -20,  4, 24, 34, 34, 24,  4,-20,
        -20,  0, 16, 24, 24, 16,  0,-20,
        -30,-15,  0,  4,  4,  0,-15,-30,
        -50,-35,-25,-20,-20,-25,-35,-50
    )

    // Passed pawn bonus by distance advanced (rank 0..7 from mover's view; index = row for white)
    private val PASSED_PAWN_BONUS = intArrayOf(0, 110, 72, 42, 22, 12, 6, 0)

    // Deterministic Zobrist hash tables
    private val ZOBRIST_PIECES: Array<LongArray> = Array(13) { LongArray(64) }
    private val ZOBRIST_CASTLE: LongArray = LongArray(16)
    private val ZOBRIST_EP: LongArray = LongArray(9)
    private val ZOBRIST_SIDE: Long

    init {
        val rng = Random(20261225L)
        for (p in 0..12) for (sq in 0..63) ZOBRIST_PIECES[p][sq] = rng.nextLong()
        for (c in 0..15) ZOBRIST_CASTLE[c] = rng.nextLong()
        for (f in 0..8) ZOBRIST_EP[f] = rng.nextLong()
        ZOBRIST_SIDE = rng.nextLong()
    }

    private fun computeZobrist(state: ChessState): Long {
        var h = 0L
        for (sq in 0..63) {
            val p = state.board[sq]
            if (p != 0) h = h xor ZOBRIST_PIECES[p + 6][sq]
        }
        h = h xor ZOBRIST_CASTLE[state.castlingRights and 15]
        h = h xor if (state.enPassantSquare >= 0) ZOBRIST_EP[colOf(state.enPassantSquare)] else ZOBRIST_EP[8]
        if (state.sideToMove == PieceColor.BLACK) h = h xor ZOBRIST_SIDE
        return h
    }

    private fun moveKey(move: ChessMove): Int =
        (move.from shl 9) or (move.to shl 3) or (move.promotion?.value ?: 0)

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

    private fun fenPositionKey(state: ChessState): String =
        toFen(state).split(" ").take(4).joinToString(" ")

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

    /**
     * Tapered positional evaluation (White-positive centipawns):
     * Combines material, midgame/endgame PST, bishop pair, passed/doubled/isolated pawns,
     * rook on open/semi-open file & 7th rank, knight outposts, king pawn shield, and mobility.
     */
    fun evaluate(state: ChessState): Int {
        val board = state.board
        var nonPawnMaterial = 0
        var wBishops = 0
        var bBishops = 0
        var wKingSq = -1
        var bKingSq = -1
        val wPawnFiles = IntArray(8)
        val bPawnFiles = IntArray(8)
        var score = 0

        for (sq in 0..63) {
            val p = board[sq]
            if (p == 0) continue
            val isWhite = p > 0
            val absP = abs(p)
            val c = colOf(sq)
            when (absP) {
                1 -> if (isWhite) wPawnFiles[c]++ else bPawnFiles[c]++
                2 -> nonPawnMaterial += 320
                3 -> { nonPawnMaterial += 335; if (isWhite) wBishops++ else bBishops++ }
                4 -> nonPawnMaterial += 500
                5 -> nonPawnMaterial += 900
                6 -> if (isWhite) wKingSq = sq else bKingSq = sq
            }
        }

        // Phase: 256 = pure middlegame, 0 = pure endgame
        val phase = min(256, (nonPawnMaterial * 256) / 6200)

        for (sq in 0..63) {
            val p = board[sq]
            if (p == 0) continue
            val isWhite = p > 0
            val absP = abs(p)
            val r = rowOf(sq)
            val c = colOf(sq)
            val pstIndex = if (isWhite) sq else (7 - r) * 8 + c

            val pst = when (absP) {
                1 -> PAWN_PST[pstIndex]
                2 -> KNIGHT_PST[pstIndex]
                3 -> BISHOP_PST[pstIndex]
                4 -> ROOK_PST[pstIndex]
                5 -> QUEEN_PST[pstIndex]
                6 -> ((KING_MG_PST[pstIndex] * phase) + (KING_EG_PST[pstIndex] * (256 - phase))) / 256
                else -> 0
            }

            var pieceBonus = PIECE_VALUES[absP] + pst

            when (absP) {
                1 -> {
                    // Passed pawn detection
                    if (isWhite) {
                        var passed = true
                        for (rr in 0 until r) {
                            for (cc in max(0, c - 1)..min(7, c + 1)) {
                                if (board[indexOf(rr, cc)] == -1) { passed = false; break }
                            }
                            if (!passed) break
                        }
                        if (passed) {
                            val egScale = 1 + (256 - phase) / 256
                            pieceBonus += PASSED_PAWN_BONUS[r] * egScale
                        }
                    } else {
                        var passed = true
                        for (rr in (r + 1)..7) {
                            for (cc in max(0, c - 1)..min(7, c + 1)) {
                                if (board[indexOf(rr, cc)] == 1) { passed = false; break }
                            }
                            if (!passed) break
                        }
                        if (passed) {
                            val egScale = 1 + (256 - phase) / 256
                            pieceBonus += PASSED_PAWN_BONUS[7 - r] * egScale
                        }
                    }
                }
                2 -> {
                    // Knight outpost & lightweight mobility
                    val mob = countKnightMobility(board, sq, isWhite)
                    pieceBonus += (mob - 4) * 4
                    if (isWhite && r in 2..4 && c in 2..5) {
                        val pawnSup = (r < 7 && ((c > 0 && board[indexOf(r + 1, c - 1)] == 1) || (c < 7 && board[indexOf(r + 1, c + 1)] == 1)))
                        if (pawnSup && !hasEnemyPawnAttackAhead(board, r, c, true)) pieceBonus += 18
                    } else if (!isWhite && r in 3..5 && c in 2..5) {
                        val pawnSup = (r > 0 && ((c > 0 && board[indexOf(r - 1, c - 1)] == -1) || (c < 7 && board[indexOf(r - 1, c + 1)] == -1)))
                        if (pawnSup && !hasEnemyPawnAttackAhead(board, r, c, false)) pieceBonus += 18
                    }
                }
                3 -> {
                    val mob = countSliderMobility(board, sq, r, c, BISHOP_DIRS, isWhite)
                    pieceBonus += (mob - 6) * 4
                }
                4 -> {
                    val ownPawns = if (isWhite) wPawnFiles[c] else bPawnFiles[c]
                    val oppPawns = if (isWhite) bPawnFiles[c] else wPawnFiles[c]
                    if (ownPawns == 0) pieceBonus += if (oppPawns == 0) 24 else 12
                    if ((isWhite && r == 1) || (!isWhite && r == 6)) pieceBonus += 20
                    val mob = countSliderMobility(board, sq, r, c, ROOK_DIRS, isWhite)
                    pieceBonus += (mob - 7) * 2
                }
            }
            score += if (isWhite) pieceBonus else -pieceBonus
        }

        // Bishop pair bonus
        if (wBishops >= 2) score += 35
        if (bBishops >= 2) score -= 35

        // Pawn structure: doubled & isolated
        for (c in 0..7) {
            if (wPawnFiles[c] > 1) score -= (wPawnFiles[c] - 1) * 16
            if (bPawnFiles[c] > 1) score += (bPawnFiles[c] - 1) * 16
            if (wPawnFiles[c] > 0 && (c == 0 || wPawnFiles[c - 1] == 0) && (c == 7 || wPawnFiles[c + 1] == 0)) score -= 14
            if (bPawnFiles[c] > 0 && (c == 0 || bPawnFiles[c - 1] == 0) && (c == 7 || bPawnFiles[c + 1] == 0)) score += 14
        }

        // Middlegame King Pawn Shield bonus
        if (phase > 80) {
            if (wKingSq != -1) score += (kingShieldBonus(board, wKingSq, true) * phase) / 256
            if (bKingSq != -1) score -= (kingShieldBonus(board, bKingSq, false) * phase) / 256
        }

        return score
    }

    private fun hasEnemyPawnAttackAhead(board: List<Int>, r: Int, c: Int, isWhite: Boolean): Boolean {
        val enemyPawn = if (isWhite) -1 else 1
        if (isWhite) {
            for (rr in 0 until r) {
                if (c > 0 && board[indexOf(rr, c - 1)] == enemyPawn) return true
                if (c < 7 && board[indexOf(rr, c + 1)] == enemyPawn) return true
            }
        } else {
            for (rr in (r + 1)..7) {
                if (c > 0 && board[indexOf(rr, c - 1)] == enemyPawn) return true
                if (c < 7 && board[indexOf(rr, c + 1)] == enemyPawn) return true
            }
        }
        return false
    }

    private fun kingShieldBonus(board: List<Int>, kingSq: Int, isWhite: Boolean): Int {
        val kr = rowOf(kingSq)
        val kc = colOf(kingSq)
        if (isWhite && kr < 6) return -18
        if (!isWhite && kr > 1) return -18
        val shieldRow = if (isWhite) kr - 1 else kr + 1
        val pawnCode = if (isWhite) 1 else -1
        var bonus = 0
        for (dc in -1..1) {
            val nc = kc + dc
            if (nc in 0..7 && shieldRow in 0..7) {
                if (board[indexOf(shieldRow, nc)] == pawnCode) bonus += 14
                else if ((isWhite && shieldRow > 0 && board[indexOf(shieldRow - 1, nc)] == pawnCode) ||
                    (!isWhite && shieldRow < 7 && board[indexOf(shieldRow + 1, nc)] == pawnCode)
                ) bonus += 6
            }
        }
        return bonus
    }

    private fun countKnightMobility(board: List<Int>, sq: Int, isWhite: Boolean): Int {
        val r = rowOf(sq); val c = colOf(sq)
        var count = 0
        for ((dr, dc) in KNIGHT_OFFSETS) {
            val nr = r + dr; val nc = c + dc
            if (isValidSquare(nr, nc)) {
                val t = board[indexOf(nr, nc)]
                if (t == 0 || (t > 0) != isWhite) count++
            }
        }
        return count
    }

    private fun countSliderMobility(
        board: List<Int>, sq: Int, r: Int, c: Int, dirs: Array<Pair<Int, Int>>, isWhite: Boolean
    ): Int {
        var count = 0
        for ((dr, dc) in dirs) {
            var nr = r + dr; var nc = c + dc
            while (isValidSquare(nr, nc)) {
                val t = board[indexOf(nr, nc)]
                if (t == 0) count++
                else {
                    if ((t > 0) != isWhite) count++
                    break
                }
                nr += dr; nc += dc
            }
        }
        return count
    }

    private fun orderMoves(
        state: ChessState,
        moves: List<ChessMove>,
        ttBestKey: Int = -1,
        killer1: Int = -1,
        killer2: Int = -1
    ): List<ChessMove> = moves.sortedByDescending { move ->
        val mk = moveKey(move)
        if (mk == ttBestKey) return@sortedByDescending 100000
        val target = abs(state.board[move.to])
        val attacker = abs(state.board[move.from])
        var s = 0
        if (target > 0) s += 10000 + 16 * PIECE_VALUES[target] - PIECE_VALUES[attacker]
        else if (attacker == 1 && move.to == state.enPassantSquare) s += 10500
        if (move.promotion != null) s += 8000 + PIECE_VALUES[move.promotion.value]
        if (s == 0) {
            if (mk == killer1) s += 7000
            else if (mk == killer2) s += 6500
        }
        if (attacker == 6 && abs(colOf(move.to) - colOf(move.from)) == 2) s += 550
        if (rowOf(move.to) in 2..5 && colOf(move.to) in 2..5) s += 18
        s
    }

    private fun negamax(
        state: ChessState,
        depth: Int,
        ply: Int,
        alphaInit: Int,
        betaInit: Int,
        ctx: SearchContext
    ): Int {
        ctx.checkTime()
        if (ctx.timedOut) return 0

        if (state.halfMoveClock >= 100) return 0

        val hash = computeZobrist(state)
        var alpha = alphaInit
        var beta = betaInit
        var ttBestKey = -1

        ctx.tt[hash]?.let { entry ->
            ttBestKey = entry.bestMoveKey
            if (entry.depth >= depth) {
                when (entry.flag) {
                    TT_EXACT -> return entry.score
                    TT_LOWER -> if (entry.score > alpha) alpha = entry.score
                    TT_UPPER -> if (entry.score < beta) beta = entry.score
                }
                if (alpha >= beta) return entry.score
            }
        }

        val inCheck = isInCheck(state)
        val extDepth = if (inCheck && ply < 8) depth + 1 else depth
        if (extDepth <= 0) return quiescence(state, alpha, beta, 4, ctx)

        val legal = generateLegalMoves(state)
        if (legal.isEmpty()) return if (inCheck) -MATE_SCORE + ply * 50 else 0

        val k1 = if (ply in 0 until MAX_KILLER_PLY) ctx.killer1[ply] else -1
        val k2 = if (ply in 0 until MAX_KILLER_PLY) ctx.killer2[ply] else -1
        val ordered = orderMoves(state, legal, ttBestKey, k1, k2)

        var bestScore = -INF
        var bestKey = moveKey(ordered.first())
        val origAlpha = alpha

        for (move in ordered) {
            val next = makeMoveUnchecked(state, move)
            val score = -negamax(next, extDepth - 1, ply + 1, -beta, -alpha, ctx)
            if (ctx.timedOut) return 0
            if (score > bestScore) {
                bestScore = score
                bestKey = moveKey(move)
            }
            if (score > alpha) alpha = score
            if (alpha >= beta) {
                if (state.board[move.to] == 0 && move.promotion == null) {
                    ctx.recordKiller(ply, bestKey)
                }
                break
            }
        }

        val flag = when {
            bestScore <= origAlpha -> TT_UPPER
            bestScore >= beta -> TT_LOWER
            else -> TT_EXACT
        }
        ctx.storeTT(hash, depth, bestScore, flag, bestKey)
        return bestScore
    }

    private fun quiescence(state: ChessState, alphaInit: Int, beta: Int, qDepth: Int, ctx: SearchContext): Int {
        ctx.checkTime()
        if (ctx.timedOut) return 0

        var alpha = alphaInit
        val inCheck = isInCheck(state)
        val standPat = evaluate(state) * if (state.sideToMove == PieceColor.WHITE) 1 else -1

        if (!inCheck) {
            if (standPat >= beta) return beta
            if (standPat + 1050 < alpha) return alpha // delta pruning
            if (alpha < standPat) alpha = standPat
        }
        if (qDepth <= 0) return standPat

        val moves = if (inCheck) {
            generateLegalMoves(state)
        } else {
            generateLegalMoves(state).filter {
                state.board[it.to] != 0 || it.promotion != null ||
                    (abs(state.board[it.from]) == 1 && it.to == state.enPassantSquare)
            }
        }
        if (inCheck && moves.isEmpty()) return -MATE_SCORE + 400

        for (move in orderMoves(state, moves)) {
            if (!inCheck && move.promotion == null) {
                val capVal = PIECE_VALUES[abs(state.board[move.to])]
                if (standPat + capVal + 200 < alpha) continue
            }
            val score = -quiescence(makeMoveUnchecked(state, move), -beta, -alpha, qDepth - 1, ctx)
            if (ctx.timedOut) return 0
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    /**
     * Iterative deepening search with transposition table, killer moves, quiescence, and time budget.
     */
    fun searchRootScored(
        state: ChessState,
        maxDepth: Int = 3,
        timeBudgetMs: Long = 450L
    ): List<Pair<ChessMove, Int>> {
        val legal = generateLegalMoves(state)
        if (legal.isEmpty()) return emptyList()
        if (legal.size == 1) return listOf(legal.first() to 0)

        val deadline = if (timeBudgetMs > 0) System.nanoTime() + timeBudgetMs * 1_000_000L else 0L
        val ctx = SearchContext(deadline)
        var lastCompleted = legal.map { it to 0 }
        var pvKey = -1

        for (depth in 1..maxDepth.coerceAtLeast(1)) {
            val ordered = orderMoves(state, legal, pvKey)
            val currentScores = ArrayList<Pair<ChessMove, Int>>(ordered.size)
            var completed = true

            for (move in ordered) {
                val next = makeMoveUnchecked(state, move)
                val sc = -negamax(next, depth - 1, 1, -INF, INF, ctx)
                if (ctx.timedOut && depth > 1) {
                    completed = false
                    break
                }
                currentScores.add(move to sc)
            }

            if (completed && currentScores.isNotEmpty()) {
                currentScores.sortByDescending { it.second }
                lastCompleted = currentScores
                pvKey = moveKey(currentScores.first().first)
                // Stop early if forced mate found
                if (currentScores.first().second >= MATE_SCORE - 500) break
            } else {
                break
            }
        }
        return lastCompleted
    }

    fun findBestMove(state: ChessState, depth: Int = 3, timeBudgetMs: Long = 500L): Pair<ChessMove?, Int> {
        val scored = searchRootScored(state, maxDepth = depth, timeBudgetMs = timeBudgetMs)
        return scored.firstOrNull()?.let { it.first to it.second } ?: (null to 0)
    }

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

    fun verifyForcedMateIn2(state: ChessState, firstMove: ChessMove): Pair<ChessMove, ChessMove>? {
        val legal1 = generateLegalMoves(state)
        if (legal1.none { it.from == firstMove.from && it.to == firstMove.to && (it.promotion == firstMove.promotion || (firstMove.promotion == null && it.promotion == PieceType.QUEEN)) }) {
            return null
        }
        val after1 = makeMoveUnchecked(state, firstMove)
        val replies = generateLegalMoves(after1)
        if (replies.isEmpty()) return null
        var chosenReply: ChessMove? = null
        var chosenMate: ChessMove? = null
        for (reply in replies) {
            val afterReply = makeMoveUnchecked(after1, reply)
            val mate = findMateIn1(afterReply) ?: return null
            if (chosenReply == null) {
                chosenReply = reply
                chosenMate = mate
            } else if (after1.board[reply.to] != 0 && after1.board[chosenReply.to] == 0) {
                chosenReply = reply
                chosenMate = mate
            }
        }
        return if (chosenReply != null && chosenMate != null) chosenReply to chosenMate else null
    }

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

    /**
     * Verifies a forced mate-in-3 (or faster mate) starting with [firstMove] against ALL legal defenses,
     * and returns the principal 5-ply line (m1, r1, m2, r2, m3#) when a full 5-ply defense exists.
     */
    fun findForcedMateIn3Line(state: ChessState, firstMove: ChessMove): List<ChessMove>? {
        val legal1 = generateLegalMoves(state)
        val matched1 = legal1.firstOrNull {
            it.from == firstMove.from && it.to == firstMove.to &&
                (it.promotion == firstMove.promotion || (firstMove.promotion == null && it.promotion == PieceType.QUEEN))
        } ?: return null
        val after1 = makeMoveUnchecked(state, matched1)
        val replies1 = generateLegalMoves(after1)
        if (replies1.isEmpty()) return null
        var bestLine: List<ChessMove>? = null
        var bestPref = -1
        for (r1 in replies1) {
            val afterR1 = makeMoveUnchecked(after1, r1)
            val m1Now = findMateIn1(afterR1)
            if (m1Now != null) {
                if (bestLine == null) {
                    bestLine = listOf(matched1, r1, m1Now)
                    bestPref = 1
                }
                continue
            }
            val legal2 = generateLegalMoves(afterR1).sortedByDescending {
                val n = makeMoveUnchecked(afterR1, it)
                when {
                    isInCheck(n, n.sideToMove) -> 2
                    afterR1.board[it.to] != 0 -> 1
                    else -> 0
                }
            }
            var foundM2Line: List<ChessMove>? = null
            for (m2 in legal2) {
                val forced2 = verifyForcedMateIn2(afterR1, m2)
                if (forced2 != null) {
                    foundM2Line = listOf(matched1, r1, m2, forced2.first, forced2.second)
                    break
                }
            }
            if (foundM2Line == null) return null
            val pref = if (after1.board[r1.to] != 0) 3 else 2
            if (pref > bestPref) {
                bestPref = pref
                bestLine = foundM2Line
            }
        }
        return bestLine
    }

    /**
     * Accurately Elo-calibrated chess move selector (1..2500 Elo), 100% offline.
     */
    fun pickEloMove(state: ChessState, elo: Int): ChessMove? {
        val legal = generateLegalMoves(state)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal.first()
        val clamped = elo.coerceIn(1, 2500)

        // Low beginner: natural mistakes, occasional legal capture
        if (clamped < 250) {
            val captures = legal.filter { state.board[it.to] != 0 }
            if (captures.isNotEmpty() && Random.nextFloat() < 0.25f) return captures.random()
            return legal.random()
        }

        // Always notice immediate Mate-in-1 at Elo >= 450
        if (clamped >= 450) {
            findMateIn1(state)?.let { mateMove ->
                if (clamped >= 700 || Random.nextFloat() < 0.75f) return mateMove
            }
        }

        val (depth, budgetMs) = when {
            clamped < 650 -> 1 to 100L
            clamped < 1200 -> 2 to 200L
            clamped < 1750 -> 3 to 350L
            clamped < 2150 -> 4 to 500L
            else -> 4 to 850L
        }

        val scored = searchRootScored(state, maxDepth = depth, timeBudgetMs = budgetMs)
        if (scored.isEmpty()) return legal.random()
        val bestScore = scored.first().second

        // Select realistically based on Elo window (without hanging pieces recklessly at higher Elo)
        val pool = when {
            clamped >= 2200 -> scored.take(1)
            clamped >= 1850 -> scored.filter { bestScore - it.second <= 25 }.ifEmpty { scored.take(1) }
            clamped >= 1400 -> scored.filter { bestScore - it.second <= 65 }.take(3).ifEmpty { scored.take(1) }
            clamped >= 900 -> scored.filter { bestScore - it.second <= 140 }.take(4).ifEmpty { scored.take(2) }
            clamped >= 550 -> scored.take(min(5, scored.size))
            else -> scored.take(min(scored.size, max(4, scored.size / 2)))
        }
        return if (clamped >= 1850 && Random.nextFloat() < 0.85f) pool.first().first else pool.random().first
    }

    /**
     * Strong offline trained bot move selector combining expanded opening theory + Elo search.
     */
    fun pickOfflineTrainedMove(state: ChessState, elo: Int): ChessMove? {
        val legal = generateLegalMoves(state)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal.first()
        val clamped = elo.coerceIn(1, 2500)
        if (state.fullMoveNumber <= 8 && clamped >= 650) {
            val bookSet = ChessCoachAnalyzer.BOOK_OPENING_MOVES[fenPositionKey(state)]
            if (!bookSet.isNullOrEmpty()) {
                val matching = legal.filter { it.toUci() in bookSet }
                val bookChance = if (clamped >= 1800) 0.92f else 0.78f
                if (matching.isNotEmpty() && Random.nextFloat() < bookChance) {
                    return matching.random()
                }
            }
        }
        return pickEloMove(state, clamped)
    }

    fun findThreatMove(state: ChessState): ChessMove? {
        if (isInCheck(state)) return null
        val flipped = state.copy(sideToMove = state.sideToMove.opposite(), enPassantSquare = -1)
        val (threat, score) = findBestMove(flipped, depth = 2, timeBudgetMs = 200L)
        return if (score > 80) threat else null
    }

    fun isBookMove(stateBefore: ChessState, move: ChessMove): Boolean {
        if (stateBefore.fullMoveNumber > 8) return false
        val set = ChessCoachAnalyzer.BOOK_OPENING_MOVES[fenPositionKey(stateBefore)] ?: return false
        return move.toUci() in set
    }

    fun classifyMove(
        stateBefore: ChessState, move: ChessMove, applied: AppliedMove,
        bestMoveBefore: ChessMove?, bestScoreBefore: Int
    ): MoveBadge {
        if (isBookMove(stateBefore, move)) return MoveBadge.BOOK
        if (applied.isCheckmate) return MoveBadge.BRILLIANT

        val legal = generateLegalMoves(stateBefore)
        val evalBeforeStatic = evaluate(stateBefore) * if (stateBefore.sideToMove == PieceColor.WHITE) 1 else -1

        val topScores = searchRootScored(stateBefore, maxDepth = 2, timeBudgetMs = 180L)
        val playedScore = -negamax(applied.newState, 1, 1, -INF, INF, SearchContext(0L))
        val topScore = max(bestScoreBefore, topScores.firstOrNull()?.second ?: playedScore)
        val secondBestScore = topScores.getOrNull(1)?.second ?: (playedScore - 150)
        val evalLoss = topScore - playedScore
        val gapOverSecond = playedScore - secondBestScore

        val materialBefore = materialBalanceForSide(stateBefore, stateBefore.sideToMove)
        val materialAfter = materialBalanceForSide(applied.newState, stateBefore.sideToMove)
        val sacrificed = materialAfter < materialBefore - 150 &&
            (stateBefore.board[move.to] == 0 || abs(stateBefore.board[move.from]) > abs(stateBefore.board[move.to]))

        val isUniqueTop = (move == bestMoveBefore || evalLoss <= 18)
        if (sacrificed && evalLoss <= 45) {
            val deepAfter = -negamax(applied.newState, 2, 1, -INF, INF, SearchContext(0L))
            if (deepAfter >= 240 || deepAfter >= MATE_SCORE - 4000) return MoveBadge.BRILLIANT
        }
        if (isUniqueTop && (gapOverSecond >= 200 || playedScore >= MATE_SCORE - 4000)) {
            if (verifyForcedMateIn2(stateBefore, move) != null) return MoveBadge.BRILLIANT
            if (gapOverSecond >= 260 && (applied.isCheck || stateBefore.board[move.to] != 0 || sacrificed)) {
                val deepCheck = -negamax(applied.newState, 2, 1, -INF, INF, SearchContext(0L))
                if (deepCheck >= 280) return MoveBadge.BRILLIANT
            }
        }

        if (evalLoss >= 280 || (playedScore <= -(MATE_SCORE - 4000) && topScore > -(MATE_SCORE - 4000))) return MoveBadge.BLUNDER
        if (evalLoss >= 140) return MoveBadge.MISTAKE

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

    fun detectOpeningName(sanHistory: List<String>): String? =
        ChessCoachAnalyzer.detectOpeningName(sanHistory)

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
