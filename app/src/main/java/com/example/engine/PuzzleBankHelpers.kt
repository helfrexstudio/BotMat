package com.example.engine

import com.example.model.PuzzleDifficulty
import com.example.model.PuzzleItem
import kotlin.math.abs

internal class PuzzleBuilder {
    val seenSigs = HashSet<String>()
    val knightOffsets = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)

    fun sq(r: Int, c: Int): Int = ChessEngine.indexOf(r, c)

    fun buildState(
        pieces: List<Pair<Int, Int>>,
        side: PieceColor = PieceColor.WHITE
    ): ChessState? {
        val board = IntArray(64)
        for ((square, code) in pieces) {
            if (square !in 0..63 || board[square] != 0) return null
            board[square] = code
        }
        val state = ChessState(board.toList(), side, 0, -1, 0, 1)
        val wk = ChessEngine.findKing(state.board, PieceColor.WHITE)
        val bk = ChessEngine.findKing(state.board, PieceColor.BLACK)
        if (wk == -1 || bk == -1) return null
        if (abs(ChessEngine.rowOf(wk) - ChessEngine.rowOf(bk)) <= 1 &&
            abs(ChessEngine.colOf(wk) - ChessEngine.colOf(bk)) <= 1
        ) return null
        if (ChessEngine.isInCheck(state, side.opposite())) return null
        return state
    }

    private fun flipColors(state: ChessState): ChessState {
        val nb = IntArray(64)
        for (i in 0..63) {
            val p = state.board[i]
            if (p != 0) {
                nb[ChessEngine.indexOf(7 - ChessEngine.rowOf(i), ChessEngine.colOf(i))] = -p
            }
        }
        return ChessState(nb.toList(), state.sideToMove.opposite(), 0, -1, 0, 1)
    }

    private fun mirrorFiles(state: ChessState): ChessState {
        val nb = IntArray(64)
        for (i in 0..63) {
            val p = state.board[i]
            if (p != 0) {
                nb[ChessEngine.indexOf(ChessEngine.rowOf(i), 7 - ChessEngine.colOf(i))] = p
            }
        }
        return ChessState(nb.toList(), state.sideToMove, 0, -1, 0, 1)
    }

    private fun flipUciRank(uci: String): String =
        "${uci[0]}${'9' - (uci[1] - '0')}${uci[2]}${'9' - (uci[3] - '0')}${uci.drop(4)}"

    private fun mirrorUciFile(uci: String): String =
        "${'h' - (uci[0] - 'a')}${uci[1]}${'h' - (uci[2] - 'a')}${uci[3]}${uci.drop(4)}"

    private fun boardSignature(fen: String): String = fen.split(" ").take(2).joinToString(" ")

    fun pieceValue(code: Int): Int = when (abs(code)) {
        1 -> 100; 2 -> 320; 3 -> 335; 4 -> 500; 5 -> 900; else -> 0
    }

    fun materialFor(state: ChessState, color: PieceColor): Int {
        var total = 0
        for (p in state.board) {
            if (p == 0 || abs(p) == 6) continue
            val v = pieceValue(p)
            total += if ((p > 0) == (color == PieceColor.WHITE)) v else -v
        }
        return total
    }

    private fun isSacrificialMove(state: ChessState, move: ChessMove): Boolean {
        val moverVal = pieceValue(state.board[move.from])
        val capVal = pieceValue(state.board[move.to])
        val after = ChessEngine.makeMoveUnchecked(state, move)
        return ChessEngine.isSquareAttacked(after.board, move.to, after.sideToMove) && moverVal > capVal + 50
    }

    fun interleave(buckets: List<List<PuzzleItem>>, limit: Int): List<PuzzleItem> {
        val result = ArrayList<PuzzleItem>(limit)
        val indices = IntArray(buckets.size)
        var added = true
        while (result.size < limit && added) {
            added = false
            for (b in buckets.indices) {
                if (result.size >= limit) break
                val list = buckets[b]
                if (indices[b] < list.size) {
                    result.add(list[indices[b]++])
                    added = true
                }
            }
        }
        return result
    }

    fun tryAddMate1(target: MutableList<PuzzleItem>, max: Int, state: ChessState, move: ChessMove, diff: PuzzleDifficulty, theme: String) {
        if (target.size >= max) return
        val applied = ChessEngine.applyMove(state, move) ?: return
        if (!applied.isCheckmate) return
        val fen = ChessEngine.toFen(state)
        if (!seenSigs.add(boardSignature(fen))) return
        target.add(PuzzleItem(0, fen, listOf(applied.move.toUci()), diff, theme, false))
    }

    fun addMate1Sym(target: MutableList<PuzzleItem>, max: Int, base: ChessState, move: ChessMove, diff: PuzzleDifficulty, theme: String) {
        val uci = move.toUci()
        tryAddMate1(target, max, base, move, diff, theme)
        ChessEngine.parseUci(mirrorUciFile(uci))?.let { tryAddMate1(target, max, mirrorFiles(base), it, diff, theme) }
        ChessEngine.parseUci(flipUciRank(uci))?.let { tryAddMate1(target, max, flipColors(base), it, diff, theme) }
        ChessEngine.parseUci(mirrorUciFile(flipUciRank(uci)))?.let { tryAddMate1(target, max, mirrorFiles(flipColors(base)), it, diff, theme) }
    }

    fun tryAddMate2(target: MutableList<PuzzleItem>, max: Int, state: ChessState, move1: ChessMove, diff: PuzzleDifficulty, theme: String, requireSac: Boolean) {
        if (target.size >= max) return
        val a1 = ChessEngine.applyMove(state, move1) ?: return
        if (a1.isCheckmate) return
        if (requireSac && !isSacrificialMove(state, a1.move)) return
        val (reply, mate) = ChessEngine.verifyForcedMateIn2(state, a1.move) ?: return
        val a2 = ChessEngine.applyMove(a1.newState, reply) ?: return
        val a3 = ChessEngine.applyMove(a2.newState, mate) ?: return
        if (!a3.isCheckmate) return
        val fen = ChessEngine.toFen(state)
        if (!seenSigs.add(boardSignature(fen))) return
        target.add(PuzzleItem(0, fen, listOf(a1.move.toUci(), a2.move.toUci(), a3.move.toUci()), diff, theme, diff == PuzzleDifficulty.BRILLIANT))
    }

    fun addMate2Sym(target: MutableList<PuzzleItem>, max: Int, base: ChessState, move1: ChessMove, diff: PuzzleDifficulty, theme: String, requireSac: Boolean) {
        val uci = move1.toUci()
        tryAddMate2(target, max, base, move1, diff, theme, requireSac)
        ChessEngine.parseUci(mirrorUciFile(uci))?.let { tryAddMate2(target, max, mirrorFiles(base), it, diff, theme, requireSac) }
        ChessEngine.parseUci(flipUciRank(uci))?.let { tryAddMate2(target, max, flipColors(base), it, diff, theme, requireSac) }
        ChessEngine.parseUci(mirrorUciFile(flipUciRank(uci)))?.let { tryAddMate2(target, max, mirrorFiles(flipColors(base)), it, diff, theme, requireSac) }
    }

    fun tryAddLine(
        target: MutableList<PuzzleItem>,
        max: Int,
        state: ChessState,
        movesUci: List<String>,
        diff: PuzzleDifficulty,
        theme: String,
        isBrilliant: Boolean = diff == PuzzleDifficulty.BRILLIANT,
        minMaterialGain: Int = 300,
        requireCheckFirst: Boolean = true
    ) {
        if (target.size >= max || movesUci.isEmpty()) return
        val moverColor = state.sideToMove
        val startMat = materialFor(state, moverColor)
        var cur = state
        val verified = ArrayList<String>(movesUci.size)
        for ((idx, uci) in movesUci.withIndex()) {
            val mv = ChessEngine.parseUci(uci) ?: return
            val applied = ChessEngine.applyMove(cur, mv) ?: return
            if (idx == 0 && requireCheckFirst && !applied.isCheck && !applied.isCheckmate) return
            if (idx == 0 && !isBrilliant && applied.newState.let { ChessEngine.isSquareAttacked(it.board, mv.to, it.sideToMove) }) {
                val moverVal = pieceValue(cur.board[mv.from])
                val capVal = pieceValue(cur.board[mv.to])
                if (moverVal > capVal + 50) return
            }
            verified.add(applied.move.toUci())
            cur = applied.newState
        }
        if (materialFor(cur, moverColor) - startMat < minMaterialGain) return
        val fen = ChessEngine.toFen(state)
        if (!seenSigs.add(boardSignature(fen))) return
        target.add(PuzzleItem(0, fen, verified, diff, theme, isBrilliant))
    }

    fun addLineSym(
        target: MutableList<PuzzleItem>,
        max: Int,
        base: ChessState,
        movesUci: List<String>,
        diff: PuzzleDifficulty,
        theme: String,
        isBrilliant: Boolean = diff == PuzzleDifficulty.BRILLIANT,
        minMaterialGain: Int = 300,
        requireCheckFirst: Boolean = true
    ) {
        tryAddLine(target, max, base, movesUci, diff, theme, isBrilliant, minMaterialGain, requireCheckFirst)
        tryAddLine(target, max, mirrorFiles(base), movesUci.map(::mirrorUciFile), diff, theme, isBrilliant, minMaterialGain, requireCheckFirst)
        tryAddLine(target, max, flipColors(base), movesUci.map(::flipUciRank), diff, theme, isBrilliant, minMaterialGain, requireCheckFirst)
        tryAddLine(target, max, mirrorFiles(flipColors(base)), movesUci.map { mirrorUciFile(flipUciRank(it)) }, diff, theme, isBrilliant, minMaterialGain, requireCheckFirst)
    }

    fun addForkOrSkewer(
        target: MutableList<PuzzleItem>,
        max: Int,
        state: ChessState,
        move1: ChessMove,
        expectedTargetSq: Int,
        diff: PuzzleDifficulty,
        theme: String,
        minGain: Int = 450
    ) {
        if (target.size >= max) return
        val a1 = ChessEngine.applyMove(state, move1) ?: return
        if (!a1.isCheck || a1.isCheckmate) return
        if (ChessEngine.isSquareAttacked(a1.newState.board, move1.to, a1.newState.sideToMove)) return
        val replies = ChessEngine.generateLegalMoves(a1.newState)
        if (replies.isEmpty()) return
        var chosenReply: ChessMove? = null
        var chosenFollowUp: ChessMove? = null
        val targetVal = pieceValue(a1.newState.board[expectedTargetSq])
        if (targetVal < minGain) return
        for (r in replies) {
            if (r.from == expectedTargetSq) return
            val a2 = ChessEngine.applyMove(a1.newState, r) ?: continue
            val capture = ChessEngine.legalMovesFrom(a2.newState, move1.to).firstOrNull { it.to == expectedTargetSq }
                ?: return
            val a3 = ChessEngine.applyMove(a2.newState, capture) ?: return
            val gain = materialFor(a3.newState, state.sideToMove) - materialFor(state, state.sideToMove)
            if (gain < minGain) return
            if (chosenReply == null) {
                chosenReply = r
                chosenFollowUp = capture
            }
        }
        if (chosenReply != null && chosenFollowUp != null) {
            addLineSym(target, max, state, listOf(a1.move.toUci(), chosenReply.toUci(), chosenFollowUp.toUci()), diff, theme, false, minGain, true)
        }
    }

    fun addWindmillVariant(
        target: MutableList<PuzzleItem>,
        max: Int,
        knightStart: String,
        bishopSq: String,
        queenSq: String,
        rookSq: String,
        extraBlockers: List<String> = emptyList(),
        wkSq: String = "g1",
        theme: String = "brilliant_windmill"
    ) {
        if (target.size >= max) return
        val pieces = mutableListOf(
            ChessEngine.parseSquare("h8")!! to -6,
            ChessEngine.parseSquare("f8")!! to -3,
            ChessEngine.parseSquare("g7")!! to -1,
            ChessEngine.parseSquare("h7")!! to -1,
            ChessEngine.parseSquare(queenSq)!! to -5,
            ChessEngine.parseSquare(rookSq)!! to -4,
            ChessEngine.parseSquare(wkSq)!! to 6,
            ChessEngine.parseSquare("g2")!! to 1,
            ChessEngine.parseSquare("h2")!! to 1,
            ChessEngine.parseSquare(bishopSq)!! to 3,
            ChessEngine.parseSquare(knightStart)!! to 2
        )
        extraBlockers.forEach { code ->
            val parts = code.split(":")
            val sqIdx = ChessEngine.parseSquare(parts[1]) ?: return
            val pieceCode = when (parts[0]) {
                "p" -> -1; "P" -> 1; "n" -> -2; "N" -> 2; "b" -> -3; "B" -> 3; "r" -> -4; "R" -> 4
                else -> return
            }
            pieces.add(sqIdx to pieceCode)
        }
        val st = buildState(pieces) ?: return
        val line = listOf(
            "${knightStart}f7",
            "h8g8",
            "f7$queenSq",
            "g8h8",
            "${queenSq}f7",
            "h8g8",
            "f7$rookSq"
        )
        var checkCur = st
        for ((idx, uci) in line.withIndex()) {
            val mv = ChessEngine.parseUci(uci) ?: return
            val app = ChessEngine.applyMove(checkCur, mv) ?: return
            if (idx % 2 == 0) {
                if (!app.isCheck) return
                val legalReplies = ChessEngine.generateLegalMoves(app.newState)
                if (idx < line.lastIndex && legalReplies.size != 1) return
            }
            checkCur = app.newState
        }
        addLineSym(target, max, st, line, PuzzleDifficulty.BRILLIANT, theme, true, 1200, true)
    }
}
