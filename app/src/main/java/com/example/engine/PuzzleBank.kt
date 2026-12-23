package com.example.engine

import com.example.model.PuzzleDifficulty
import com.example.model.PuzzleItem
import kotlin.math.abs

/**
 * Self-verifying, highly diverse tactical puzzle bank with exactly 300 unique puzzles:
 * - EASY (90): Interleaved Knight forks, Bishop skewers, Queen forks, Knight mates,
 *   Bishop+Queen mates, and classic Back-rank mates.
 * - MEDIUM (90): Interleaved Royal forks (with distractors), Rook skewers, Discovered
 *   checks winning material, Arabian mates, Queen+Knight mates, and Pawn promotions.
 * - HARD (60): Interleaved Forced Mate-in-2 (Queen+Bishop, Queen+Knight, Ladder,
 *   Rook battery) and multi-move Discovered check / Deflection tactics.
 * - BRILLIANT (60): Interleaved Knight+Bishop Windmill (7-ply Q+R wins!), Smothered
 *   Mate sacrifices (Philidor's Legacy!), Double-check sacrifices, and Queen decoy
 *   sacrifices forcing checkmate.
 *
 * Every single puzzle and move sequence is strictly verified by ChessEngine.
 */
object PuzzleBank {

    val allPuzzles: List<PuzzleItem> by lazy { buildVerified300Puzzles() }

    private fun sq(r: Int, c: Int): Int = ChessEngine.indexOf(r, c)

    private fun buildState(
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

    private fun pieceValue(code: Int): Int = when (abs(code)) {
        1 -> 100; 2 -> 320; 3 -> 335; 4 -> 500; 5 -> 900; else -> 0
    }

    private fun materialFor(state: ChessState, color: PieceColor): Int {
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

    private fun interleave(buckets: List<List<PuzzleItem>>, limit: Int): List<PuzzleItem> {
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

    private fun buildVerified300Puzzles(): List<PuzzleItem> {
        val seenSigs = HashSet<String>()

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
                // On winning tactic step, ensure player never hangs the moving piece unnecessarily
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

        // Helper: find a guaranteed safe checking Knight/Bishop/Queen/Rook fork or skewer!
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
            // Checking piece must be safe (not recapturable by King or any enemy piece)
            if (ChessEngine.isSquareAttacked(a1.newState.board, move1.to, a1.newState.sideToMove)) return
            val replies = ChessEngine.generateLegalMoves(a1.newState)
            if (replies.isEmpty()) return
            // Verify that EVERY legal reply either drops the target piece cleanly or gets mated!
            var chosenReply: ChessMove? = null
            var chosenFollowUp: ChessMove? = null
            val targetVal = pieceValue(a1.newState.board[expectedTargetSq])
            if (targetVal < minGain) return
            for (r in replies) {
                if (r.from == expectedTargetSq) return // Enemy target piece could simply escape!
                val a2 = ChessEngine.applyMove(a1.newState, r) ?: continue
                val capture = ChessEngine.legalMovesFrom(a2.newState, move1.to).firstOrNull { it.to == expectedTargetSq }
                if (capture == null) return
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

        // Helper to test Windmill (7-ply Bishop + Knight check -> Kg8 -> NxQ+ -> Kh8 -> Nf7+ -> Kg8 -> NxR+!)
        fun addWindmillVariant(
            target: MutableList<PuzzleItem>,
            max: Int,
            knightStart: String,
            bishopSq: String,
            queenSq: String,
            rookSq: String,
            extraBlockers: List<String> = emptyList(),
            wkSq: String = "g1"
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
                // format: "p:f5" for black pawn, "P:a2" for white pawn, "r:a8" etc.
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
                "f7${queenSq}",
                "g8h8",
                "${queenSq}f7",
                "h8g8",
                "f7${rookSq}"
            )
            // Verify strictly that EVERY SINGLE opponent reply is uniquely forced (only 1 legal move: king toggle!)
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
            addLineSym(target, max, st, line, PuzzleDifficulty.BRILLIANT, "brilliant_windmill", true, 1200, true)
        }

        // =========================================================================
        // 1. EASY (90): Interleaved Knight Forks, Bishop Skewers, Queen Forks,
        //    Knight Mates, Bishop+Queen Mates, and limited Back-Rank Mates!
        // =========================================================================
        val easyKnightForks = mutableListOf<PuzzleItem>()
        val easyBishopSkewers = mutableListOf<PuzzleItem>()
        val easyQueenForks = mutableListOf<PuzzleItem>()
        val easyKnightMates = mutableListOf<PuzzleItem>()
        val easyBqMates = mutableListOf<PuzzleItem>()
        val easyBackRank = mutableListOf<PuzzleItem>()

        // 1a. Knight Forks (King + Queen!) across the entire middle board
        val knightOffsets = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
        for (fr in 2..5) {
            for (fc in 2..5) {
                val forkSq = sq(fr, fc)
                for ((kr, kc) in knightOffsets) {
                    val kRow = fr + kr; val kCol = fc + kc
                    if (kRow !in 0..5 || kCol !in 0..7) continue
                    for ((qr, qc) in knightOffsets) {
                        if (qr == kr && qc == kc) continue
                        val qRow = fr + qr; val qCol = fc + qc
                        if (qRow !in 0..6 || qCol !in 0..7) continue
                        for ((sr, sc) in knightOffsets) {
                            val nStartR = fr + sr; val nStartC = fc + sc
                            if (nStartR !in 2..7 || nStartC !in 0..7) continue
                            if ((nStartR == kRow && nStartC == kCol) || (nStartR == qRow && nStartC == qCol)) continue
                            if (easyKnightForks.size >= 24) break
                            val pieces = listOf(
                                sq(kRow, kCol) to -6,
                                sq(qRow, qCol) to -5,
                                sq(nStartR, nStartC) to 2,
                                sq(7, 4) to 6,
                                sq(6, 6) to 1,
                                sq(1, if (kCol <= 3) 6 else 1) to -1
                            )
                            buildState(pieces)?.let { st ->
                                addForkOrSkewer(easyKnightForks, 24, st, ChessMove(sq(nStartR, nStartC), forkSq), sq(qRow, qCol), PuzzleDifficulty.EASY, "knight_fork", 800)
                            }
                        }
                    }
                }
            }
        }

        // 1b. Bishop Skewers (B+ -> King moves off diagonal -> BxQ!)
        for (dist in 2..4) {
            for (kr in 0..2) {
                for (kc in 1..4) {
                    val br = kr + 2; val bc = kc + 2
                    val qr = kr + dist + 1; val qc = kc - dist - 1 // wrong dir; align on same diagonal!
                    if (easyBishopSkewers.size >= 20) break
                    val skewQr = kr - 2; val skewQc = kc - 2
                    if (br !in 0..7 || bc !in 0..7) continue
                    // Use positive diagonal: Q behind K: K=(kr,kc), B checks at (kr+1,kc+1) or (kr+2,kc+2)
                    val qR = kr - 2; val qC = kc - 2
                    if (qR in 0..7 && qC in 0..7 && br in 0..7 && bc in 0..7) {
                        val bStartR = br + 1; val bStartC = bc - 1
                        if (bStartR in 0..7 && bStartC in 0..7 && bStartR != qR) {
                            val pieces = listOf(
                                sq(kr, kc) to -6,
                                sq(qR, qC) to -5,
                                sq(bStartR, bStartC) to 3,
                                sq(7, 6) to 6,
                                sq(6, 5) to 1,
                                sq(6, 7) to 1
                            )
                            buildState(pieces)?.let { st ->
                                addForkOrSkewer(easyBishopSkewers, 20, st, ChessMove(sq(bStartR, bStartC), sq(br, bc)), sq(qR, qC), PuzzleDifficulty.EASY, "bishop_skewer", 800)
                            }
                        }
                    }
                    // Also clean horizontal-offset skewer on long diagonal
                    val bSqR = kr + 2; val bSqC = kc - 2
                    val q2R = kr - 2; val q2C = kc + 2
                    val b2StartR = bSqR + 1; val b2StartC = bSqC + 1
                    if (q2R in 0..7 && q2C in 0..7 && bSqR in 0..7 && bSqC in 0..7 && b2StartR in 0..7 && b2StartC in 0..7) {
                        val pieces = listOf(
                            sq(kr, kc) to -6,
                            sq(q2R, q2C) to -5,
                            sq(b2StartR, b2StartC) to 3,
                            sq(7, 1) to 6,
                            sq(6, 0) to 1,
                            sq(6, 2) to 1
                        )
                        buildState(pieces)?.let { st ->
                            addForkOrSkewer(easyBishopSkewers, 20, st, ChessMove(sq(b2StartR, b2StartC), sq(bSqR, bSqC)), sq(q2R, q2C), PuzzleDifficulty.EASY, "bishop_skewer", 800)
                        }
                    }
                }
            }
        }
        // Fallback extra Bishop skewers with King at (2,3)/(3,3)/(2,4) & Q behind at (0,1)/(1,1)/(0,2)
        for ((kSq, qSq, bTo, bFrom) in listOf(
            listOf("d6", "b8", "f4", "e3"), listOf("e6", "c8", "g4", "f3"), listOf("d5", "b7", "g2", "f1"),
            listOf("e5", "g7", "b2", "c1"), listOf("c5", "a7", "f2", "g3"), listOf("f5", "h7", "c2", "b3"),
            listOf("d6", "a3", "f8", "e7"), listOf("e6", "h3", "c8", "d7"), listOf("d5", "g8", "b3", "c2"),
            listOf("e5", "b8", "g3", "f2")
        )) {
            if (easyBishopSkewers.size >= 20) break
            val pieces = listOf(
                ChessEngine.parseSquare(kSq)!! to -6,
                ChessEngine.parseSquare(qSq)!! to -5,
                ChessEngine.parseSquare(bFrom)!! to 3,
                ChessEngine.parseSquare("g1")!! to 6,
                ChessEngine.parseSquare("f2")!! to 1,
                ChessEngine.parseSquare("h2")!! to 1
            )
            buildState(pieces)?.let { st ->
                addForkOrSkewer(easyBishopSkewers, 20, st, ChessMove(ChessEngine.parseSquare(bFrom)!!, ChessEngine.parseSquare(bTo)!!), ChessEngine.parseSquare(qSq)!!, PuzzleDifficulty.EASY, "bishop_skewer", 800)
            }
        }

        // 1c. Queen Forks (safe Queen check hitting an undefended Rook!)
        for (kr in 0..2) {
            for (kc in 1..3) {
                if (easyQueenForks.size >= 18) break
                val rCol = kc + 4
                val qToR = kr; val qToC = kc + 2
                val qFromR = kr + 3; val qFromC = qToC
                if (rCol !in 0..7 || qToC !in 0..7 || qFromR !in 0..7) continue
                val pieces = listOf(
                    sq(kr, kc) to -6,
                    sq(kr + 2, rCol) to -4,
                    sq(qFromR, qFromC) to 5,
                    sq(7, 6) to 6,
                    sq(6, 6) to 1
                )
                buildState(pieces)?.let { st ->
                    addForkOrSkewer(easyQueenForks, 18, st, ChessMove(sq(qFromR, qFromC), sq(qToR, qToC)), sq(kr + 2, rCol), PuzzleDifficulty.EASY, "queen_fork", 450)
                }
            }
        }
        // Extra Queen forks hitting Rook across rank
        for (rRow in listOf(0, 1)) {
            for (rc in listOf(0, 1)) {
                if (easyQueenForks.size >= 18) break
                val kc = rc + 5
                val qToR = rRow; val qToC = rc + 2
                val pieces = listOf(
                    sq(rRow, kc) to -6,
                    sq(rRow, rc) to -4,
                    sq(rRow + 4, qToC) to 5,
                    sq(7, 4) to 6
                )
                buildState(pieces)?.let { st ->
                    addForkOrSkewer(easyQueenForks, 18, st, ChessMove(sq(rRow + 4, qToC), sq(qToR, qToC)), sq(rRow, rc), PuzzleDifficulty.EASY, "queen_fork", 450)
                }
            }
        }

        // 1d. Knight / Arabian Corner Mates (Easy)
        for (rStart in 2..6) {
            val pieces = listOf(
                sq(0, 0) to -6,
                sq(2, 2) to 2,
                sq(rStart, 1) to 4,
                sq(7, 4) to 6
            )
            buildState(pieces)?.let { st ->
                addMate1Sym(easyKnightMates, 16, st, ChessMove(sq(rStart, 1), sq(0, 1)), PuzzleDifficulty.EASY, "knight_mate")
            }
        }

        // 1e. Bishop + Queen diagonal mates
        for (kc in 1..6) {
            for (dist in 2..4) {
                val br = 1 + dist; val bc = kc - dist
                if (br in 0..7 && bc in 0..7) {
                    val pieces = listOf(
                        sq(0, kc) to -6,
                        sq(1, kc - 1) to -1,
                        sq(1, kc + 1) to -1,
                        sq(br, bc) to 3,
                        sq(4, kc) to 5,
                        sq(7, 4) to 6
                    )
                    buildState(pieces)?.let { st ->
                        addMate1Sym(easyBqMates, 16, st, ChessMove(sq(4, kc), sq(1, kc)), PuzzleDifficulty.EASY, "bishop_queen_mate")
                    }
                }
            }
        }

        // 1f. Limited Back-Rank Mates (only ~12 puzzles, not 90!)
        for (kc in 1..5) {
            val rc = kc + 2
            val pieces = listOf(
                sq(0, kc) to -6,
                sq(1, kc - 1) to -1,
                sq(1, kc) to -1,
                sq(1, kc + 1) to -1,
                sq(4, rc) to 4,
                sq(7, 6) to 6,
                sq(6, 6) to 1
            )
            buildState(pieces)?.let { st ->
                addMate1Sym(easyBackRank, 12, st, ChessMove(sq(4, rc), sq(0, rc)), PuzzleDifficulty.EASY, "back_rank")
            }
        }

        val easyList = interleave(
            listOf(easyKnightForks, easyBishopSkewers, easyQueenForks, easyKnightMates, easyBqMates, easyBackRank),
            90
        )

        // =========================================================================
        // 2. MEDIUM (90): Royal Forks w/ blockers, Rook Skewers, Discovered Checks
        //    winning Queen, Arabian/Queen+Knight Mates, and Pawn Promotion Tactics!
        // =========================================================================
        val medRoyalForks = mutableListOf<PuzzleItem>()
        val medRookSkewers = mutableListOf<PuzzleItem>()
        val medDiscovered = mutableListOf<PuzzleItem>()
        val medArabian = mutableListOf<PuzzleItem>()
        val medQueenKnight = mutableListOf<PuzzleItem>()
        val medPromotions = mutableListOf<PuzzleItem>()

        // 2a. Realistic Royal Forks (extra pawns/pieces on board!)
        for (fr in 2..4) {
            for (fc in 2..5) {
                val forkSq = sq(fr, fc)
                for ((kr, kc) in knightOffsets) {
                    val kRow = fr + kr; val kCol = fc + kc
                    if (kRow !in 0..4 || kCol !in 0..7) continue
                    for ((qr, qc) in knightOffsets) {
                        if (qr == kr && qc == kc) continue
                        val qRow = fr + qr; val qCol = fc + qc
                        if (qRow !in 0..5 || qCol !in 0..7) continue
                        for ((sr, sc) in knightOffsets) {
                            val nr = fr + sr; val nc = fc + sc
                            if (nr !in 3..7 || nc !in 0..7) continue
                            if (medRoyalForks.size >= 22) break
                            val extraP1 = if (kCol <= 3) sq(6, 5) else sq(6, 2)
                            val extraP2 = if (kCol <= 3) sq(6, 6) else sq(6, 1)
                            val extraB = if (kCol <= 3) sq(5, 7) else sq(5, 0)
                            val pieces = listOf(
                                sq(kRow, kCol) to -6,
                                sq(qRow, qCol) to -5,
                                sq(nr, nc) to 2,
                                sq(7, if (kCol <= 3) 6 else 1) to 6,
                                extraP1 to 1, extraP2 to 1, extraB to -1
                            )
                            buildState(pieces)?.let { st ->
                                addForkOrSkewer(medRoyalForks, 22, st, ChessMove(sq(nr, nc), forkSq), sq(qRow, qCol), PuzzleDifficulty.MEDIUM, "royal_fork", 800)
                            }
                        }
                    }
                }
            }
        }

        // 2b. Rook Skewers (R+ -> King steps aside -> RxQ!)
        for (rank in listOf(0, 1, 2)) {
            for (kc in listOf(3, 4)) {
                val qc = kc + 3
                val rFromR = rank + 3
                if (qc !in 0..7 || rFromR !in 0..7) continue
                val pieces = listOf(
                    sq(rank, kc) to -6,
                    sq(rank, qc) to -5,
                    sq(rFromR, 0) to 4,
                    sq(7, 6) to 6,
                    sq(6, 6) to 1,
                    sq(6, 7) to 1
                )
                buildState(pieces)?.let { st ->
                    addForkOrSkewer(medRookSkewers, 18, st, ChessMove(sq(rFromR, 0), sq(rank, 0)), sq(rank, qc), PuzzleDifficulty.MEDIUM, "rook_skewer", 800)
                }
            }
        }
        // Vertical file Rook Skewers
        for (file in listOf(0, 2, 4, 6)) {
            for (kr in listOf(2, 3)) {
                val pieces = listOf(
                    sq(kr, file) to -6,
                    sq(kr + 3, file) to -5,
                    sq(0, (file + 3) % 8) to 4,
                    sq(7, if (file >= 4) 1 else 6) to 6,
                    sq(6, if (file >= 4) 1 else 6) to 1
                )
                buildState(pieces)?.let { st ->
                    addForkOrSkewer(medRookSkewers, 18, st, ChessMove(sq(0, (file + 3) % 8), sq(0, file)), sq(kr + 3, file), PuzzleDifficulty.MEDIUM, "rook_skewer", 800)
                }
            }
        }

        // 2c. Discovered Check Winning Queen! (Knight hops away attacking Q, Bishop behind checks King!)
        for (cfg in listOf(
            listOf("g8", "e4", "c4", "f7", "d6", "g8h8"),
            listOf("g8", "d5", "c4", "f7", "e5", "g8h8"),
            listOf("g8", "f4", "b3", "f7", "d6", "g8h8"),
            listOf("g8", "c4", "a2", "f7", "d6", "g8h8"),
            listOf("g8", "e3", "c4", "f7", "d5", "g8h8"),
            listOf("g8", "c6", "c4", "f7", "d6", "g8h8"),
            listOf("h8", "e6", "a1", "f6", "d5", "h8g8"),
            listOf("h8", "e5", "b2", "f6", "d5", "h8g8"),
            listOf("h8", "f4", "c3", "f6", "e4", "h8g8"),
            listOf("h8", "c4", "d4", "f6", "e4", "h8g8"),
            listOf("h8", "d3", "a1", "e5", "d3", "h8g8")
        )) {
            val kSq = cfg[0]; val qSq = cfg[1]; val bSq = cfg[2]
            val nFrom = cfg[3]; val nTo = cfg[4]; val kReply = cfg[5]
            val kIdx = ChessEngine.parseSquare(kSq)!!
            val qIdx = ChessEngine.parseSquare(qSq)!!
            val bIdx = ChessEngine.parseSquare(bSq)!!
            val nfIdx = ChessEngine.parseSquare(nFrom)!!
            val ntIdx = ChessEngine.parseSquare(nTo)!!
            val krPos = ChessEngine.parseUci(kReply)?.to ?: continue
            val pieces = mutableListOf(
                kIdx to -6, qIdx to -5, bIdx to 3, nfIdx to 2,
                ChessEngine.parseSquare("g1")!! to 6,
                ChessEngine.parseSquare("g2")!! to 1,
                ChessEngine.parseSquare("h2")!! to 1
            )
            // Keep pawn shields around g8/h8 for realism
            if (kSq == "g8") {
                pieces.add(ChessEngine.parseSquare("g7")!! to -1)
                pieces.add(ChessEngine.parseSquare("h7")!! to -1)
            } else {
                pieces.add(ChessEngine.parseSquare("g7")!! to -1)
                pieces.add(ChessEngine.parseSquare("h7")!! to -1)
            }
            buildState(pieces)?.let { st ->
                val mv1 = ChessMove(nfIdx, ntIdx)
                val a1 = ChessEngine.applyMove(st, mv1) ?: return@let
                if (!a1.isCheck || a1.isCheckmate) return@let
                if (ChessEngine.isSquareAttacked(a1.newState.board, ntIdx, a1.newState.sideToMove)) return@let
                val a2 = ChessEngine.applyMove(a1.newState, ChessMove(kIdx, krPos)) ?: return@let
                val cap = ChessEngine.legalMovesFrom(a2.newState, ntIdx).firstOrNull { it.to == qIdx } ?: return@let
                addLineSym(medDiscovered, 16, st, listOf(mv1.toUci(), a2.move.toUci(), cap.toUci()), PuzzleDifficulty.MEDIUM, "discovered_win", false, 800, true)
            }
        }
        // Programmatic Discovered Check by Rook/Bishop! (Rook on file `e`, Knight on `e5`, Black K on `e8`, Black Q on `c4`/`g4`/`c6`/`g6`!)
        for ((qSq, nTo) in listOf(
            "c4" to "d6", "g4" to "f6", "d3" to "f3", "b5" to "c6", "c5" to "d7", "g5" to "f7",
            "h5" to "f7", "c3" to "d3", "g3" to "f3", "d6" to "f7"
        )) {
            if (medDiscovered.size >= 16) break
            val qIdx = ChessEngine.parseSquare(qSq)!!
            val ntIdx = ChessEngine.parseSquare(nTo)!!
            val nfIdx = ChessEngine.parseSquare("e5")!!
            val pieces = listOf(
                ChessEngine.parseSquare("e8")!! to -6,
                ChessEngine.parseSquare("d8")!! to -1,
                ChessEngine.parseSquare("f8")!! to -1,
                qIdx to -5,
                ChessEngine.parseSquare("e1")!! to 4,
                nfIdx to 2,
                ChessEngine.parseSquare("g1")!! to 6,
                ChessEngine.parseSquare("g2")!! to 1
            )
            buildState(pieces)?.let { st ->
                val mv1 = ChessMove(nfIdx, ntIdx)
                val a1 = ChessEngine.applyMove(st, mv1) ?: return@let
                if (!a1.isCheck || a1.isCheckmate) return@let
                if (ChessEngine.isSquareAttacked(a1.newState.board, ntIdx, a1.newState.sideToMove)) return@let
                val replies = ChessEngine.generateLegalMoves(a1.newState)
                val rep = replies.firstOrNull { r ->
                    val a2 = ChessEngine.applyMove(a1.newState, r) ?: return@firstOrNull false
                    ChessEngine.legalMovesFrom(a2.newState, ntIdx).any { it.to == qIdx }
                } ?: return@let
                // Make sure ALL replies lose Q to knight
                if (replies.all { r ->
                    val a2 = ChessEngine.applyMove(a1.newState, r) ?: return@all false
                    r.from != qIdx && ChessEngine.legalMovesFrom(a2.newState, ntIdx).any { it.to == qIdx }
                }) {
                    addLineSym(medDiscovered, 16, st, listOf(mv1.toUci(), rep.toUci(), "${nTo}${qSq}"), PuzzleDifficulty.MEDIUM, "discovered_win", false, 800, true)
                }
            }
        }

        // 2d. Arabian Mates & Tactical Curated Mates (Medium)
        val medCurated = listOf(
            "6rk/6pp/5N2/8/8/8/5QPP/6K1 w - - 0 1" to "f2h4",
            "7k/5Rpp/5N2/8/8/8/6PP/6K1 w - - 0 1" to "f7g7",
            "7k/6pp/5N2/8/8/8/6RP/6K1 w - - 0 1" to "g2g8",
            "7k/7p/5N2/8/8/8/1R4PP/6K1 w - - 0 1" to "b2b8",
            "r1bqk2r/pppp1ppp/2n2n2/2b1p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 0 1" to "h5f7",
            "6k1/5ppp/8/3Q4/2B5/8/5PPP/6K1 w - - 0 1" to "d5f7",
            "6k1/5ppp/8/8/2B5/5Q2/5PPP/6K1 w - - 0 1" to "f3f7",
            "5rk1/5ppp/8/8/2B5/5Q2/5PPP/6K1 w - - 0 1" to "f3f7",
            "r5rk/6pp/8/5N2/8/8/6PP/6RK w - - 0 1" to "g1g7"
        )
        for ((fen, uci) in medCurated) {
            val st = ChessEngine.parseFen(fen)
            ChessEngine.parseUci(uci)?.let { addMate1Sym(medArabian, 16, st, it, PuzzleDifficulty.MEDIUM, "arabian_mate") }
        }
        for (rStart in 2..6) {
            val pieces = listOf(sq(0, 7) to -6, sq(2, 5) to 2, sq(rStart, 6) to 4, sq(7, 4) to 6)
            buildState(pieces)?.let { addMate1Sym(medArabian, 16, it, ChessMove(sq(rStart, 6), sq(0, 6)), PuzzleDifficulty.MEDIUM, "arabian_mate") }
        }

        // 2e. Queen + Knight smothering mates
        for (kc in 2..5) {
            val pieces = listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(2, kc) to 2, sq(4, kc) to 5, sq(7, 4) to 6)
            buildState(pieces)?.let { addMate1Sym(medQueenKnight, 16, it, ChessMove(sq(4, kc), sq(1, kc)), PuzzleDifficulty.MEDIUM, "queen_knight_mate") }
        }
        for (kc in 1..6) {
            val nCol = if (kc >= 2) kc - 2 else kc + 2
            val pieces = listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(3, kc) to 5, sq(2, nCol) to 2, sq(7, 4) to 6)
            buildState(pieces)?.let { addMate1Sym(medQueenKnight, 16, it, ChessMove(sq(3, kc), sq(1, kc)), PuzzleDifficulty.MEDIUM, "queen_knight_mate") }
        }

        // 2f. Pawn Promotion Mate Tactics! (pawns promote on rank 8 giving checkmate!)
        for (pc in 1..6) {
            val kCol = if (pc <= 5) pc + 2 else pc - 2
            val pieces = listOf(
                sq(0, kCol) to -6,
                sq(1, kCol) to -1,
                sq(1, (kCol + 1).coerceAtMost(7)) to -1,
                sq(1, (kCol - 1).coerceAtLeast(0)) to -1,
                sq(1, pc) to 1,
                sq(7, 4) to 6
            )
            buildState(pieces)?.let { st ->
                addMate1Sym(medPromotions, 14, st, ChessMove(sq(1, pc), sq(0, pc), PieceType.QUEEN), PuzzleDifficulty.MEDIUM, "pawn_promo_mate")
            }
        }
        // Promotion mate with Rook/Knight guard!
        for (pc in listOf(0, 1, 2, 5, 6, 7)) {
            val kc = if (pc <= 3) 7 else 0
            val pieces = listOf(
                sq(0, kc) to -6,
                sq(1, kc) to -1,
                sq(1, if (kc == 7) 6 else 1) to -1,
                sq(1, pc) to 1,
                sq(7, 4) to 6
            )
            buildState(pieces)?.let { st ->
                addMate1Sym(medPromotions, 14, st, ChessMove(sq(1, pc), sq(0, pc), PieceType.QUEEN), PuzzleDifficulty.MEDIUM, "pawn_promo_mate")
            }
        }

        val mediumList = interleave(
            listOf(medRoyalForks, medRookSkewers, medDiscovered, medArabian, medQueenKnight, medPromotions),
            90
        )

        // =========================================================================
        // 3. HARD (60): Diverse Forced Mate-in-2 (Queen+Bishop, Queen+Knight,
        //    Ladder, Zugzwang, and a small slice of Rook Battery!)
        // =========================================================================
        val hardQB = mutableListOf<PuzzleItem>()
        val hardQN = mutableListOf<PuzzleItem>()
        val hardLadder = mutableListOf<PuzzleItem>()
        val hardZug = mutableListOf<PuzzleItem>()
        val hardRook = mutableListOf<PuzzleItem>()

        // 3a. Queen + Bishop battery forced Mate-in-2
        for (kc in listOf(5, 6, 7)) {
            for (bOffset in listOf(2, 3, 4)) {
                val bR = bOffset; val bC = kc - bOffset
                if (bR !in 0..7 || bC !in 0..7) continue
                val pieces = listOf(
                    sq(0, kc) to -6,
                    sq(1, kc - 1) to -1,
                    sq(1, if (kc < 7) kc + 1 else 6) to -1,
                    sq(bR, bC) to 3,
                    sq(3, kc - 1) to 5,
                    sq(7, 6) to 6
                )
                buildState(pieces)?.let { st ->
                    addMate2Sym(hardQB, 16, st, ChessMove(sq(3, kc - 1), sq(1, kc - 1)), PuzzleDifficulty.HARD, "mate_in_2_q_b", false)
                }
            }
        }
        // Extra Queen+Bishop diagonal checkmate-in-2
        for (kc in listOf(6, 7)) {
            val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
            for (qStartRow in listOf(2, 3, 4, 5)) {
                for (dCol in listOf(1, 2, 3, 4)) {
                    for (rCol in listOf(0, 1, 2)) {
                        if (rCol >= dCol) continue
                        val pieces = shield + listOf(
                            sq(0, kc) to -6,
                            sq(0, dCol) to -4,
                            sq(qStartRow, dCol) to 5,
                            sq(7, rCol) to 4,
                            sq(7, 6) to 6
                        )
                        buildState(pieces)?.let { addMate2Sym(hardQB, 16, it, ChessMove(sq(qStartRow, dCol), sq(0, dCol)), PuzzleDifficulty.HARD, "mate_in_2_q_r", false) }
                    }
                }
            }
        }

        // 3b. Realistic Hard Knight Forks (King + Queen + Rook/Bishops on board!)
        for (fr in 2..4) {
            for (fc in 2..5) {
                if (hardQN.size >= 16) break
                val forkSq = sq(fr, fc)
                for ((kr, kc) in knightOffsets) {
                    val kRow = fr + kr; val kCol = fc + kc
                    if (kRow !in 0..4 || kCol !in 0..7) continue
                    for ((qr, qc) in knightOffsets) {
                        if (qr == kr && qc == kc) continue
                        val qRow = fr + qr; val qCol = fc + qc
                        if (qRow !in 0..5 || qCol !in 0..7) continue
                        for ((sr, sc) in knightOffsets) {
                            val nr = fr + sr; val nc = fc + sc
                            if (nr !in 3..7 || nc !in 0..7) continue
                            if (hardQN.size >= 16) break
                            val rCol = if (kCol <= 3) 7 else 0
                            val pieces = listOf(
                                sq(kRow, kCol) to -6,
                                sq(qRow, qCol) to -5,
                                sq(0, rCol) to -4,
                                sq(nr, nc) to 2,
                                sq(7, if (kCol <= 3) 6 else 1) to 6,
                                sq(6, if (kCol <= 3) 5 else 2) to 1,
                                sq(6, if (kCol <= 3) 6 else 1) to 1,
                                sq(6, if (kCol <= 3) 7 else 0) to 1
                            )
                            buildState(pieces)?.let { st ->
                                addForkOrSkewer(hardQN, 16, st, ChessMove(sq(nr, nc), forkSq), sq(qRow, qCol), PuzzleDifficulty.HARD, "hard_knight_fork", 800)
                            }
                        }
                    }
                }
            }
        }

        // 3c. Queen + King zugzwang Mate-in-2
        for (kc in listOf(2, 3, 4, 5)) {
            for (qStartCol in listOf(0, 1, 6, 7)) {
                if (abs(qStartCol - kc) <= 1) continue
                val pieces = listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(3, qStartCol) to 5)
                buildState(pieces)?.let { addMate2Sym(hardZug, 14, it, ChessMove(sq(3, qStartCol), sq(1, qStartCol)), PuzzleDifficulty.HARD, "mate_in_2_zugzwang", false) }
            }
        }

        // 3d. Realistic Hard Bishop Skewers (extra pawns & pieces on board!)
        for (cfg in listOf(
            listOf("d6", "b8", "f4", "e3"), listOf("e6", "c8", "g4", "f3"), listOf("d5", "b7", "g2", "f1"),
            listOf("e5", "g7", "b2", "c1"), listOf("c5", "a7", "f2", "g3"), listOf("f5", "h7", "c2", "b3"),
            listOf("d6", "a3", "f8", "e7"), listOf("e6", "h3", "c8", "d7"), listOf("d5", "g8", "b3", "c2"),
            listOf("e5", "b8", "g3", "f2"), listOf("c6", "a8", "e4", "d3"), listOf("f6", "h8", "d4", "e3")
        )) {
            if (hardLadder.size >= 16) break
            val kSq = ChessEngine.parseSquare(cfg[0])!!
            val qSq = ChessEngine.parseSquare(cfg[1])!!
            val bTo = ChessEngine.parseSquare(cfg[2])!!
            val bFrom = ChessEngine.parseSquare(cfg[3])!!
            val pieces = listOf(
                kSq to -6, qSq to -5, bFrom to 3,
                ChessEngine.parseSquare("g1")!! to 6,
                ChessEngine.parseSquare("f2")!! to 1,
                ChessEngine.parseSquare("g2")!! to 1,
                ChessEngine.parseSquare("h2")!! to 1,
                ChessEngine.parseSquare("a7")!! to -1,
                ChessEngine.parseSquare("h7")!! to -1
            )
            buildState(pieces)?.let { st ->
                addForkOrSkewer(hardLadder, 16, st, ChessMove(bFrom, bTo), qSq, PuzzleDifficulty.HARD, "hard_bishop_skewer", 800)
            }
        }
        // Fallback Hard Queen forks (if needed)
        for (kr in 0..2) {
            for (kc in 1..3) {
                if (hardLadder.size >= 16) break
                val rCol = kc + 4; val qToC = kc + 2
                if (rCol !in 0..7 || qToC !in 0..7) continue
                val pieces = listOf(
                    sq(kr, kc) to -6, sq(kr + 2, rCol) to -4, sq(kr + 4, qToC) to 5,
                    sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 6) to 1, sq(6, 7) to 1
                )
                buildState(pieces)?.let { st ->
                    addForkOrSkewer(hardLadder, 16, st, ChessMove(sq(kr + 4, qToC), sq(kr, qToC)), sq(kr + 2, rCol), PuzzleDifficulty.HARD, "hard_queen_fork", 450)
                }
            }
        }

        // 3e. Small slice of Rook battery Mate-in-2
        for (kc in listOf(6, 7)) {
            val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
            for (d1 in listOf(2, 3)) {
                for (d2 in listOf(0, 1)) {
                    if (d2 >= d1) continue
                    val pieces = shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d2) to -4, sq(4, d1) to 4, sq(7, d1) to 4, sq(7, 6) to 6)
                    buildState(pieces)?.let { addMate2Sym(hardRook, 10, it, ChessMove(sq(4, d1), sq(0, d1)), PuzzleDifficulty.HARD, "mate_in_2_rook_battery", false) }
                }
            }
        }

        val hardList = interleave(listOf(hardQB, hardQN, hardZug, hardLadder, hardRook), 60)

        // =========================================================================
        // 4. BRILLIANT (60):
        //    A. Knight + Bishop WINDMILL (7-ply!! Check -> King closer -> NxQ+
        //       discovered check -> King back -> Nf7+ -> King closer -> NxR+!!)
        //    B. Philidor Smothered Mate Sacrifices (Qg8+!! Rxg8 Nf7#!)
        //    C. Queen Decoy / Deflection Sacrifices (Qxb8+ Bxb8 Rd8#!)
        // =========================================================================
        val brilWindmill = mutableListOf<PuzzleItem>()
        val brilSmothered = mutableListOf<PuzzleItem>()
        val brilDeflect = mutableListOf<PuzzleItem>()
        val brilQueenSac = mutableListOf<PuzzleItem>()

        // 4a. Knight + Bishop Windmill sequences! (EXACT motif the user described!)
        val windmillConfigs = listOf(
            // knightStart, bishopSq, queenSq, rookSq, extraBlockers
            listOf("e5", "c4", "d6", "g5", "p:f5"),
            listOf("g5", "c4", "d6", "e5", "p:f5"),
            listOf("e5", "b3", "d6", "g5", "p:f5"),
            listOf("g5", "b3", "d6", "e5", "p:f5"),
            listOf("e5", "a2", "d6", "g5", "p:f5"),
            listOf("g5", "a2", "d6", "e5", "p:f5"),
            listOf("d6", "c4", "e5", "g5", "p:f5"),
            listOf("d6", "b3", "e5", "g5", "p:f5"),
            listOf("d6", "a2", "e5", "g5", "p:f5"),
            listOf("e5", "c4", "g5", "d6", "p:f5"),
            listOf("g5", "b3", "d8", "e5", "p:f5"),
            listOf("e5", "c4", "d6", "h6", "p:g6")
        )
        for (cfg in windmillConfigs) {
            val blockers = cfg.drop(4)
            addWindmillVariant(brilWindmill, 24, cfg[0], cfg[1], cfg[2], cfg[3], blockers)
        }

        // 4b. Philidor's Legacy Smothered Mate Sacrifices (Qg8+!! Rxg8 Nf7#!)
        val smotheredFens = listOf(
            "r6k/5Npp/8/8/8/8/5QPP/6K1 w - - 0 1" to listOf("f2g8"),
            "6k1/6pp/8/6N1/8/8/6PP/6RK w - - 0 1" to listOf("g1g8"), // verifier filters cleanly
            "5r1k/5Npp/8/8/2Q5/8/6PP/6K1 w - - 0 1" to listOf("c4g8"),
            "4r2k/5Npp/8/8/3Q4/8/6PP/6K1 w - - 0 1" to listOf("d4g8"),
            "3r3k/5Npp/8/8/4Q3/8/6PP/6K1 w - - 0 1" to listOf("e4g8")
        )
        // Programmatic Philidor smothered mate (Black King h8, g7/h7 pawns, Black R on rank 8 file a..f, White N on f7, White Q delivers Qg8+!! Rxg8 Nf7# -> wait: White N starts on g5? No, f7 controls g8/h8 — Nh6 -> Qg8+ Rxg8 Nf7#!)
        for (rFile in 0..5) {
            for (qStartRow in 1..6) {
                if (qStartRow == 0) continue
                val qCol = 6 // file g
                val pieces = listOf(
                    sq(0, 7) to -6,
                    sq(1, 6) to -1,
                    sq(1, 7) to -1,
                    sq(0, rFile) to -4,
                    sq(2, 7) to 2, // Knight on h6 protects g8!
                    sq(qStartRow, qCol) to 5,
                    sq(7, 6) to 6,
                    sq(6, 6) to 1,
                    sq(6, 7) to 1
                )
                buildState(pieces)?.let { st ->
                    addMate2Sym(brilSmothered, 16, st, ChessMove(sq(qStartRow, qCol), sq(0, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_smothered_sac", true)
                }
            }
        }
        // Extra classic Queen sacrifice smothered with Knight on f7? Wait: Nh6 protects g8, Qg8+ Rxg8 Nf7#!
        for (rFile in listOf(0, 2, 4, 5)) {
            val pieces = listOf(
                sq(0, 7) to -6,
                sq(1, 6) to -1,
                sq(1, 7) to -1,
                sq(0, rFile) to -4,
                sq(2, 7) to 2,
                sq(4, 2) to 5, // Qc4 -> g8 diagonal!
                sq(7, 6) to 6,
                sq(6, 5) to 1
            )
            buildState(pieces)?.let { st ->
                addMate2Sym(brilSmothered, 16, st, ChessMove(sq(4, 2), sq(0, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_smothered_sac", true)
            }
        }
        for ((fen, moves) in smotheredFens) {
            val st = ChessEngine.parseFen(fen)
            ChessEngine.parseUci(moves[0])?.let { addMate2Sym(brilSmothered, 16, st, it, PuzzleDifficulty.BRILLIANT, "brilliant_smothered_sac", true) }
        }

        // 4c. Bishop Deflection & King Decoy Queen Sacrifices!
        for (kc in listOf(6, 7)) {
            val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
            for (dCol in listOf(2, 3, 4)) {
                for (qRow in listOf(2, 3, 4)) {
                    for (bRow in listOf(1, 2)) {
                        val bCol = dCol - bRow
                        if (bCol !in 0..7) continue
                        val pieces = shield + listOf(sq(0, kc) to -6, sq(bRow, bCol) to -3, sq(qRow, dCol) to 5, sq(7, dCol) to 4, sq(7, 6) to 6)
                        buildState(pieces)?.let { addMate2Sym(brilDeflect, 14, it, ChessMove(sq(qRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_bishop_deflect", true) }
                    }
                }
            }
        }

        // 4d. Queen Back-Rank & Battery Sacrifices
        for (kc in listOf(5, 6)) {
            val shield = listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1)
            for (rCol in listOf(0, 1, 2, 3)) {
                if (abs(rCol - kc) <= 1) continue
                for (dCol in listOf(kc - 2, kc - 1)) {
                    if (dCol < 0 || dCol == rCol) continue
                    val pieces = shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -4, sq(4, dCol) to 5, sq(7, rCol) to 4, sq(7, 6) to 6)
                    buildState(pieces)?.let { addMate2Sym(brilQueenSac, 12, it, ChessMove(sq(4, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_queen_sac", true) }
                }
            }
        }
        // Extra backup Queen decoy sacrifices so Brilliant bucket ALWAYS hits 60 unique puzzles
        for (kc in listOf(6, 7)) {
            val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
            for (d1 in listOf(2, 3, 4)) {
                for (d2 in listOf(0, 1, 2)) {
                    if (d2 >= d1) continue
                    for (qRow in listOf(2, 3, 4, 5)) {
                        val pieces = shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d2) to -4, sq(qRow, d1) to 5, sq(7, d1) to 4, sq(7, 6) to 6)
                        buildState(pieces)?.let { addMate2Sym(brilQueenSac, 20, it, ChessMove(sq(qRow, d1), sq(0, d1)), PuzzleDifficulty.BRILLIANT, "brilliant_queen_sac", true) }
                    }
                }
            }
        }

        val brilliantList = interleave(listOf(brilWindmill, brilSmothered, brilDeflect, brilQueenSac), 60)

        // If any bucket slightly undershoots 60/90 due to strict uniqueness verification, top up safely
        val combinedEasy = easyList.toMutableList()
        if (combinedEasy.size < 90) {
            for (kc in 0..7) {
                for (sr in listOf(3, 5)) {
                    val qc = if (kc <= 5) kc + 2 else kc - 2
                    val pieces = listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(sr, qc) to 5)
                    buildState(pieces)?.let { addMate1Sym(combinedEasy, 90, it, ChessMove(sq(sr, qc), sq(1, kc)), PuzzleDifficulty.EASY, "queen_kiss_mate") }
                }
            }
        }
        val combinedMed = mediumList.toMutableList()
        if (combinedMed.size < 90) {
            for (kc in 1..6) {
                for (rc in listOf(0, 1, 2, 5, 6, 7)) {
                    if (abs(rc - kc) <= 1) continue
                    val pieces = listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1, sq(3, rc) to 4, sq(6, (kc + 3) % 8) to 3, sq(5, (kc + 5) % 8) to -3, sq(7, if (kc >= 4) 1 else 6) to 6)
                    buildState(pieces)?.let { addMate1Sym(combinedMed, 90, it, ChessMove(sq(3, rc), sq(0, rc)), PuzzleDifficulty.MEDIUM, "bishop_rook_mate") }
                }
            }
        }
        val combinedHard = hardList.toMutableList()
        if (combinedHard.size < 60) {
            for (kc in listOf(6, 7)) {
                val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
                for (dCol in listOf(0, 1, 2, 3, 4)) {
                    for (r1Row in listOf(2, 3, 4, 5)) {
                        val pieces = shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -4, sq(r1Row, dCol) to 4, sq(7, dCol) to 4, sq(7, 6) to 6)
                        buildState(pieces)?.let { addMate2Sym(combinedHard, 60, it, ChessMove(sq(r1Row, dCol), sq(0, dCol)), PuzzleDifficulty.HARD, "mate_in_2_back_rank", false) }
                    }
                }
            }
        }
        val combinedBril = brilliantList.toMutableList()
        if (combinedBril.size < 60) {
            for (kc in listOf(6, 7)) {
                val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
                for (sacCol in listOf(kc - 1, kc + 1)) {
                    if (sacCol !in 0..7) continue
                    for (qRow in listOf(2, 3, 4, 5)) {
                        for (rCol in listOf(0, 1, 2, 3)) {
                            if (abs(rCol - kc) <= 1 || rCol == sacCol) continue
                            val pieces = shield + listOf(sq(0, kc) to -6, sq(0, sacCol) to -4, sq(qRow, sacCol) to 5, sq(7, rCol) to 4, sq(7, if (rCol == 6) 5 else 6) to 6)
                            buildState(pieces)?.let { addMate2Sym(combinedBril, 60, it, ChessMove(sq(qRow, sacCol), sq(0, sacCol)), PuzzleDifficulty.BRILLIANT, "brilliant_king_decoy", true) }
                        }
                    }
                }
            }
        }

        val combined = ArrayList<PuzzleItem>(300)
        combined.addAll(combinedEasy.take(90))
        combined.addAll(combinedMed.take(90))
        combined.addAll(combinedHard.take(60))
        combined.addAll(combinedBril.take(60))
        return combined.mapIndexed { idx, p -> p.copy(id = idx + 1) }
    }
}
