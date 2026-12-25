package com.example.engine

import com.example.model.PuzzleDifficulty
import com.example.model.PuzzleItem
import kotlin.math.abs

internal class PuzzleBuilder {
    val seenSigs = HashSet<String>()
    private val skeletonCounts = HashMap<String, Int>()
    private val neighborhoodCounts = HashMap<String, Int>()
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

    fun flipColors(state: ChessState): ChessState {
        val nb = IntArray(64)
        for (i in 0..63) {
            val p = state.board[i]
            if (p != 0) {
                nb[ChessEngine.indexOf(7 - ChessEngine.rowOf(i), ChessEngine.colOf(i))] = -p
            }
        }
        return ChessState(nb.toList(), state.sideToMove.opposite(), 0, -1, 0, 1)
    }

    fun mirrorFiles(state: ChessState): ChessState {
        val nb = IntArray(64)
        for (i in 0..63) {
            val p = state.board[i]
            if (p != 0) {
                nb[ChessEngine.indexOf(ChessEngine.rowOf(i), 7 - ChessEngine.colOf(i))] = p
            }
        }
        return ChessState(nb.toList(), state.sideToMove, 0, -1, 0, 1)
    }

    fun flipUciRank(uci: String): String =
        "${uci[0]}${'9' - (uci[1] - '0')}${uci[2]}${'9' - (uci[3] - '0')}${uci.drop(4)}"

    fun mirrorUciFile(uci: String): String =
        "${'h' - (uci[0] - 'a')}${uci[1]}${'h' - (uci[2] - 'a')}${uci[3]}${uci.drop(4)}"

    fun boardSignature(fen: String): String = fen.split(" ").take(2).joinToString(" ")

    /**
     * Canonical shape around the defending king + material counts + theme, used to block
     * visually repetitive "shift the rook down 1 empty rank" clones!
     */
    private fun structuralSkeleton(state: ChessState, theme: String): String {
        val defColor = state.sideToMove.opposite()
        val dk = ChessEngine.findKing(state.board, defColor)
        val dr = if (dk != -1) ChessEngine.rowOf(dk) else 0
        val dc = if (dk != -1) ChessEngine.colOf(dk) else 0
        val counts = IntArray(13)
        for (p in state.board) counts[p + 6]++
        val sb = StringBuilder(theme).append('|').append(state.sideToMove.name[0]).append('|')
        sb.append(dr).append(',').append(dc).append('|')
        for (c in counts) sb.append(c)
        return sb.toString()
    }

    /**
     * Even tighter king-zone neighborhood signature (ignoring distant rook/bishop start squares)
     * so sliding one attacker back along an empty line is rejected immediately.
     */
    private fun kingZoneKey(state: ChessState, moveDest: Int, theme: String): String {
        val defColor = state.sideToMove.opposite()
        val dk = ChessEngine.findKing(state.board, defColor)
        val kr = if (dk != -1) ChessEngine.rowOf(dk) else 0
        val kc = if (dk != -1) ChessEngine.colOf(dk) else 0
        val sb = StringBuilder(theme).append(':').append(state.sideToMove.name[0]).append(':')
        sb.append(kr).append(kc).append(':').append(moveDest).append(':')
        for (rr in (kr - 2)..(kr + 2)) {
            for (cc in (kc - 2)..(kc + 2)) {
                if (rr in 0..7 && cc in 0..7) {
                    val p = state.board[ChessEngine.indexOf(rr, cc)]
                    if (p != 0) sb.append(rr - kr).append(cc - kc).append(p).append('.')
                }
            }
        }
        return sb.toString()
    }

    private fun canAcceptGenerated(state: ChessState, moveDest: Int, theme: String, maxSkeleton: Int = 2, maxZone: Int = 1): Boolean {
        val fen = ChessEngine.toFen(state)
        val sig = boardSignature(fen)
        if (sig in seenSigs) return false
        val skel = structuralSkeleton(state, theme)
        if ((skeletonCounts[skel] ?: 0) >= maxSkeleton) return false
        val zone = kingZoneKey(state, moveDest, theme)
        if ((neighborhoodCounts[zone] ?: 0) >= maxZone) return false
        return true
    }

    private fun markAccepted(state: ChessState, moveDest: Int, theme: String) {
        val fen = ChessEngine.toFen(state)
        seenSigs.add(boardSignature(fen))
        val skel = structuralSkeleton(state, theme)
        skeletonCounts[skel] = (skeletonCounts[skel] ?: 0) + 1
        val zone = kingZoneKey(state, moveDest, theme)
        neighborhoodCounts[zone] = (neighborhoodCounts[zone] ?: 0) + 1
    }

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

    /**
     * Adds a handcrafted curated puzzle after verifying every move is legal and matches the declared intent
     * (mate-in-1, forced mate-in-2, forced mate-in-3, or decisive tactical line).
     */
    fun tryAddCuratedMate1(target: MutableList<PuzzleItem>, fen: String, uci: String, diff: PuzzleDifficulty, theme: String): Boolean {
        val state = ChessEngine.parseFen(fen)
        if (ChessEngine.isInCheck(state, state.sideToMove.opposite())) return false
        val mv = ChessEngine.parseUci(uci) ?: return false
        val applied = ChessEngine.applyMove(state, mv) ?: return false
        if (!applied.isCheckmate) return false
        val sig = boardSignature(ChessEngine.toFen(state))
        if (!seenSigs.add(sig)) return false
        target.add(PuzzleItem(0, ChessEngine.toFen(state), listOf(applied.move.toUci()), diff, theme, diff == PuzzleDifficulty.BRILLIANT))
        return true
    }

    fun tryAddCuratedMate2(target: MutableList<PuzzleItem>, fen: String, firstUci: String, diff: PuzzleDifficulty, theme: String, isBrilliant: Boolean = diff == PuzzleDifficulty.BRILLIANT): Boolean {
        val state = ChessEngine.parseFen(fen)
        if (ChessEngine.isInCheck(state, state.sideToMove.opposite())) return false
        val mv = ChessEngine.parseUci(firstUci) ?: return false
        val a1 = ChessEngine.applyMove(state, mv) ?: return false
        if (a1.isCheckmate) return false
        val (reply, mate) = ChessEngine.verifyForcedMateIn2(state, a1.move) ?: return false
        val a2 = ChessEngine.applyMove(a1.newState, reply) ?: return false
        val a3 = ChessEngine.applyMove(a2.newState, mate) ?: return false
        if (!a3.isCheckmate) return false
        val normFen = ChessEngine.toFen(state)
        if (!seenSigs.add(boardSignature(normFen))) return false
        target.add(PuzzleItem(0, normFen, listOf(a1.move.toUci(), a2.move.toUci(), a3.move.toUci()), diff, theme, isBrilliant))
        return true
    }

    fun tryAddCuratedMate3(target: MutableList<PuzzleItem>, fen: String, firstUci: String, diff: PuzzleDifficulty, theme: String, isBrilliant: Boolean = diff == PuzzleDifficulty.BRILLIANT): Boolean {
        val state = ChessEngine.parseFen(fen)
        if (ChessEngine.isInCheck(state, state.sideToMove.opposite())) return false
        val mv = ChessEngine.parseUci(firstUci) ?: return false
        val line = ChessEngine.findForcedMateIn3Line(state, mv) ?: return false
        if (line.size != 5) return false
        var cur = state
        val ucis = ArrayList<String>(5)
        for (m in line) {
            val app = ChessEngine.applyMove(cur, m) ?: return false
            ucis.add(app.move.toUci())
            cur = app.newState
        }
        if (!ChessEngine.isInCheck(cur, cur.sideToMove) || ChessEngine.generateLegalMoves(cur).isNotEmpty()) return false
        val normFen = ChessEngine.toFen(state)
        if (!seenSigs.add(boardSignature(normFen))) return false
        target.add(PuzzleItem(0, normFen, ucis, diff, theme, isBrilliant))
        return true
    }

    fun tryAddCuratedLine(
        target: MutableList<PuzzleItem>,
        fen: String,
        movesUci: List<String>,
        diff: PuzzleDifficulty,
        theme: String,
        isBrilliant: Boolean = diff == PuzzleDifficulty.BRILLIANT,
        minMaterialGain: Int = 300
    ): Boolean {
        val state = ChessEngine.parseFen(fen)
        if (ChessEngine.isInCheck(state, state.sideToMove.opposite())) return false
        val mover = state.sideToMove
        val startMat = materialFor(state, mover)
        var cur = state
        val verified = ArrayList<String>(movesUci.size)
        var endsInMate = false
        for (uci in movesUci) {
            val mv = ChessEngine.parseUci(uci) ?: return false
            val app = ChessEngine.applyMove(cur, mv) ?: return false
            verified.add(app.move.toUci())
            cur = app.newState
            endsInMate = app.isCheckmate
        }
        if (!endsInMate && materialFor(cur, mover) - startMat < minMaterialGain) return false
        val normFen = ChessEngine.toFen(state)
        if (!seenSigs.add(boardSignature(normFen))) return false
        target.add(PuzzleItem(0, normFen, verified, diff, theme, isBrilliant))
        return true
    }

    fun tryAddMate1(target: MutableList<PuzzleItem>, max: Int, state: ChessState, move: ChessMove, diff: PuzzleDifficulty, theme: String, maxSkeleton: Int = 2, maxZone: Int = 1) {
        if (target.size >= max) return
        if (!canAcceptGenerated(state, move.to, theme, maxSkeleton, maxZone)) return
        val applied = ChessEngine.applyMove(state, move) ?: return
        if (!applied.isCheckmate) return
        markAccepted(state, move.to, theme)
        target.add(PuzzleItem(0, ChessEngine.toFen(state), listOf(applied.move.toUci()), diff, theme, false))
    }

    /** Adds at most the base position OR its color-flipped black-to-move counterpart for variety (no 4x identical clones!). */
    fun addMate1Diverse(target: MutableList<PuzzleItem>, max: Int, base: ChessState, move: ChessMove, diff: PuzzleDifficulty, theme: String, useBlackFlip: Boolean = false) {
        if (useBlackFlip) {
            val flipped = flipColors(base)
            ChessEngine.parseUci(flipUciRank(move.toUci()))?.let { tryAddMate1(target, max, flipped, it, diff, theme, maxSkeleton = 2, maxZone = 1) }
        } else {
            tryAddMate1(target, max, base, move, diff, theme, maxSkeleton = 2, maxZone = 1)
        }
    }

    fun tryAddMate2(target: MutableList<PuzzleItem>, max: Int, state: ChessState, move1: ChessMove, diff: PuzzleDifficulty, theme: String, requireSac: Boolean, maxSkeleton: Int = 2, maxZone: Int = 1) {
        if (target.size >= max) return
        if (!canAcceptGenerated(state, move1.to, theme, maxSkeleton, maxZone)) return
        val a1 = ChessEngine.applyMove(state, move1) ?: return
        if (a1.isCheckmate) return
        if (requireSac && !isSacrificialMove(state, a1.move)) return
        val (reply, mate) = ChessEngine.verifyForcedMateIn2(state, a1.move) ?: return
        val a2 = ChessEngine.applyMove(a1.newState, reply) ?: return
        val a3 = ChessEngine.applyMove(a2.newState, mate) ?: return
        if (!a3.isCheckmate) return
        markAccepted(state, move1.to, theme)
        target.add(PuzzleItem(0, ChessEngine.toFen(state), listOf(a1.move.toUci(), a2.move.toUci(), a3.move.toUci()), diff, theme, diff == PuzzleDifficulty.BRILLIANT))
    }

    fun addMate2Diverse(target: MutableList<PuzzleItem>, max: Int, base: ChessState, move1: ChessMove, diff: PuzzleDifficulty, theme: String, requireSac: Boolean, useBlackFlip: Boolean = false) {
        if (useBlackFlip) {
            val flipped = flipColors(base)
            ChessEngine.parseUci(flipUciRank(move1.toUci()))?.let { tryAddMate2(target, max, flipped, it, diff, theme, requireSac, maxSkeleton = 2, maxZone = 1) }
        } else {
            tryAddMate2(target, max, base, move1, diff, theme, requireSac, maxSkeleton = 2, maxZone = 1)
        }
    }

    fun tryAddMate3(target: MutableList<PuzzleItem>, max: Int, state: ChessState, move1: ChessMove, diff: PuzzleDifficulty, theme: String, requireSac: Boolean = false, maxSkeleton: Int = 2, maxZone: Int = 1) {
        if (target.size >= max) return
        if (!canAcceptGenerated(state, move1.to, theme, maxSkeleton, maxZone)) return
        val a1 = ChessEngine.applyMove(state, move1) ?: return
        if (a1.isCheckmate) return
        if (requireSac && !isSacrificialMove(state, a1.move)) return
        val line = ChessEngine.findForcedMateIn3Line(state, a1.move) ?: return
        if (line.size != 5) return
        var cur = state
        val ucis = ArrayList<String>(5)
        for (m in line) {
            val app = ChessEngine.applyMove(cur, m) ?: return
            ucis.add(app.move.toUci())
            cur = app.newState
        }
        if (!ChessEngine.isInCheck(cur, cur.sideToMove) || ChessEngine.generateLegalMoves(cur).isNotEmpty()) return
        markAccepted(state, move1.to, theme)
        target.add(PuzzleItem(0, ChessEngine.toFen(state), ucis, diff, theme, diff == PuzzleDifficulty.BRILLIANT))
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
        requireCheckFirst: Boolean = true,
        maxSkeleton: Int = 2,
        maxZone: Int = 1
    ) {
        if (target.size >= max || movesUci.isEmpty()) return
        val firstMv = ChessEngine.parseUci(movesUci[0]) ?: return
        if (!canAcceptGenerated(state, firstMv.to, theme, maxSkeleton, maxZone)) return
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
        markAccepted(state, firstMv.to, theme)
        target.add(PuzzleItem(0, ChessEngine.toFen(state), verified, diff, theme, isBrilliant))
    }

    fun addForkOrSkewer(
        target: MutableList<PuzzleItem>,
        max: Int,
        state: ChessState,
        move1: ChessMove,
        expectedTargetSq: Int,
        diff: PuzzleDifficulty,
        theme: String,
        minGain: Int = 450,
        flipToBlack: Boolean = false
    ) {
        if (target.size >= max) return
        val workState = if (flipToBlack) flipColors(state) else state
        val workMove = if (flipToBlack) ChessEngine.parseUci(flipUciRank(move1.toUci())) ?: return else move1
        val workTarget = if (flipToBlack) ChessEngine.indexOf(7 - ChessEngine.rowOf(expectedTargetSq), ChessEngine.colOf(expectedTargetSq)) else expectedTargetSq
        if (!canAcceptGenerated(workState, workMove.to, theme, maxSkeleton = 3, maxZone = 1)) return
        val a1 = ChessEngine.applyMove(workState, workMove) ?: return
        if (!a1.isCheck || a1.isCheckmate) return
        if (ChessEngine.isSquareAttacked(a1.newState.board, workMove.to, a1.newState.sideToMove)) return
        val replies = ChessEngine.generateLegalMoves(a1.newState)
        if (replies.isEmpty()) return
        var chosenReply: ChessMove? = null
        var chosenFollowUp: ChessMove? = null
        val targetVal = pieceValue(a1.newState.board[workTarget])
        if (targetVal < minGain) return
        for (r in replies) {
            if (r.from == workTarget) return
            val a2 = ChessEngine.applyMove(a1.newState, r) ?: continue
            val capture = ChessEngine.legalMovesFrom(a2.newState, workMove.to).firstOrNull { it.to == workTarget }
                ?: return
            val a3 = ChessEngine.applyMove(a2.newState, capture) ?: return
            val gain = materialFor(a3.newState, workState.sideToMove) - materialFor(workState, workState.sideToMove)
            if (gain < minGain) return
            if (chosenReply == null) {
                chosenReply = r
                chosenFollowUp = capture
            }
        }
        if (chosenReply != null && chosenFollowUp != null) {
            tryAddLine(
                target, max, workState,
                listOf(a1.move.toUci(), chosenReply.toUci(), chosenFollowUp.toUci()),
                diff, theme, false, minGain, true, maxSkeleton = 3, maxZone = 1
            )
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
        theme: String = "brilliant_windmill",
        flipToBlack: Boolean = false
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
        val base = buildState(pieces) ?: return
        val baseLine = listOf("${knightStart}f7", "h8g8", "f7$queenSq", "g8h8", "${queenSq}f7", "h8g8", "f7$rookSq")
        val st = if (flipToBlack) flipColors(base) else base
        val line = if (flipToBlack) baseLine.map(::flipUciRank) else baseLine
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
        tryAddLine(target, max, st, line, PuzzleDifficulty.BRILLIANT, theme, true, 1200, true, maxSkeleton = 3, maxZone = 1)
    }
}
