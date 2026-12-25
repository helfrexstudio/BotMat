package com.example.engine

import com.example.model.PuzzleDifficulty
import com.example.model.PuzzleItem
import kotlin.math.abs

internal fun PuzzleBuilder.buildEasyPuzzles(): List<PuzzleItem> {
    val knightForks = mutableListOf<PuzzleItem>()
    val bishopSkewers = mutableListOf<PuzzleItem>()
    val queenForks = mutableListOf<PuzzleItem>()
    val knightMates = mutableListOf<PuzzleItem>()
    val anastasia = mutableListOf<PuzzleItem>()
    val bqMates = mutableListOf<PuzzleItem>()
    val dovetail = mutableListOf<PuzzleItem>()
    val backRank = mutableListOf<PuzzleItem>()
    val operaMates = mutableListOf<PuzzleItem>()
    val bodenMates = mutableListOf<PuzzleItem>()
    val epauletteMates = mutableListOf<PuzzleItem>()
    val damianoMates = mutableListOf<PuzzleItem>()

    // 1. Knight Forks (King + Queen) — capped at 14
    for (fr in 2..5) for (fc in 2..5) {
        val forkSq = sq(fr, fc)
        for ((kr, kc) in knightOffsets) {
            val kRow = fr + kr; val kCol = fc + kc
            if (kRow !in 0..5 || kCol !in 0..7) continue
            for ((qr, qc) in knightOffsets) {
                if (qr == kr && qc == kc) continue
                val qRow = fr + qr; val qCol = fc + qc
                if (qRow !in 0..6 || qCol !in 0..7) continue
                for ((sr, sc) in knightOffsets) {
                    val nr = fr + sr; val nc = fc + sc
                    if (nr !in 2..7 || nc !in 0..7 || knightForks.size >= 14) continue
                    val pieces = listOf(sq(kRow, kCol) to -6, sq(qRow, qCol) to -5, sq(nr, nc) to 2, sq(7, 4) to 6, sq(6, 6) to 1, sq(1, if (kCol <= 3) 6 else 1) to -1)
                    buildState(pieces)?.let { addForkOrSkewer(knightForks, 14, it, ChessMove(sq(nr, nc), forkSq), sq(qRow, qCol), PuzzleDifficulty.EASY, "knight_fork", 800) }
                }
            }
        }
    }

    // 2. Bishop Skewers — capped at 14
    for (kr in 0..2) for (kc in 1..4) {
        if (bishopSkewers.size >= 14) break
        val br = kr + 2; val bc = kc + 2; val qR = kr - 2; val qC = kc - 2
        val bStartR = br + 1; val bStartC = bc - 1
        if (qR in 0..7 && qC in 0..7 && br in 0..7 && bc in 0..7 && bStartR in 0..7 && bStartC in 0..7) {
            buildState(listOf(sq(kr, kc) to -6, sq(qR, qC) to -5, sq(bStartR, bStartC) to 3, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 7) to 1))?.let {
                addForkOrSkewer(bishopSkewers, 14, it, ChessMove(sq(bStartR, bStartC), sq(br, bc)), sq(qR, qC), PuzzleDifficulty.EASY, "bishop_skewer", 800)
            }
        }
    }
    for (cfg in listOf(
        listOf("d6", "b8", "f4", "e3"), listOf("e6", "c8", "g4", "f3"), listOf("d5", "b7", "g2", "f1"),
        listOf("e5", "g7", "b2", "c1"), listOf("c5", "a7", "f2", "g3"), listOf("f5", "h7", "c2", "b3")
    )) {
        buildState(listOf(ChessEngine.parseSquare(cfg[0])!! to -6, ChessEngine.parseSquare(cfg[1])!! to -5, ChessEngine.parseSquare(cfg[3])!! to 3, ChessEngine.parseSquare("g1")!! to 6, ChessEngine.parseSquare("f2")!! to 1, ChessEngine.parseSquare("h2")!! to 1))?.let {
            addForkOrSkewer(bishopSkewers, 14, it, ChessMove(ChessEngine.parseSquare(cfg[3])!!, ChessEngine.parseSquare(cfg[2])!!), ChessEngine.parseSquare(cfg[1])!!, PuzzleDifficulty.EASY, "bishop_skewer", 800)
        }
    }

    // 3. Queen Forks (King + Rook) — capped at 14
    for (kr in 0..2) for (kc in 1..3) {
        val rCol = kc + 4; val qToC = kc + 2; val qFromR = kr + 3
        if (rCol !in 0..7 || qToC !in 0..7 || qFromR !in 0..7) continue
        buildState(listOf(sq(kr, kc) to -6, sq(kr + 2, rCol) to -4, sq(qFromR, qToC) to 5, sq(7, 6) to 6, sq(6, 6) to 1))?.let {
            addForkOrSkewer(queenForks, 14, it, ChessMove(sq(qFromR, qToC), sq(kr, qToC)), sq(kr + 2, rCol), PuzzleDifficulty.EASY, "queen_fork", 450)
        }
    }

    // 4. Corner Knight+Rook Mates — capped at 10
    for (rStart in 2..6) {
        buildState(listOf(sq(0, 0) to -6, sq(2, 2) to 2, sq(rStart, 1) to 4, sq(7, 4) to 6))?.let {
            addMate1Sym(knightMates, 10, it, ChessMove(sq(rStart, 1), sq(0, 1)), PuzzleDifficulty.EASY, "knight_mate")
        }
    }

    // 5. Anastasia's Mate — capped at 10
    for (rRow in 2..5) for (rStart in 1..6) {
        buildState(listOf(sq(1, 7) to -6, sq(1, 6) to -1, sq(1, 4) to 2, sq(rRow, rStart) to 4, sq(7, 4) to 6))?.let {
            addMate1Sym(anastasia, 10, it, ChessMove(sq(rRow, rStart), sq(rRow, 7)), PuzzleDifficulty.EASY, "anastasia_mate")
        }
    }

    // 6. Bishop + Queen diagonal mates (Queen slides horizontally on rank 1 to g7/b7 guarded by Bishop!) — capped at 12
    for (qFromC in listOf(0, 1, 2, 3, 4)) for (bDist in listOf(2, 3, 4)) {
        val br = 1 + bDist; val bc = 6 - bDist
        if (br in 0..7 && bc in 0..7) {
            buildState(listOf(sq(0, 7) to -6, sq(0, 6) to -4, sq(1, 7) to -1, sq(br, bc) to 3, sq(1, qFromC) to 5, sq(7, 6) to 6))?.let {
                addMate1Sym(bqMates, 12, it, ChessMove(sq(1, qFromC), sq(1, 6)), PuzzleDifficulty.EASY, "bishop_queen_mate")
            }
        }
    }
    for (qFromR in listOf(2, 3, 4, 5, 6)) {
        buildState(listOf(sq(0, 7) to -6, sq(1, 7) to -1, sq(0, 6) to -4, sq(3, 4) to 3, sq(qFromR, 6) to 5, sq(7, 4) to 6))?.let {
            addMate1Sym(bqMates, 12, it, ChessMove(sq(qFromR, 6), sq(1, 6)), PuzzleDifficulty.EASY, "bishop_queen_mate")
        }
    }
    for (kc in listOf(2, 3, 4, 5)) {
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(3, kc - 2) to 3, sq(1, 7) to 5, sq(7, 4) to 6))?.let {
            addMate1Sym(bqMates, 12, it, ChessMove(sq(1, 7), sq(1, kc)), PuzzleDifficulty.EASY, "bishop_queen_mate")
        }
    }

    // 7. Dovetail / Kiss mates — capped at 12
    for (kc in 0..7) for (sr in listOf(3, 4, 5)) {
        val qc = if (kc <= 5) kc + 2 else kc - 2
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(sr, qc) to 5))?.let {
            addMate1Sym(dovetail, 12, it, ChessMove(sq(sr, qc), sq(1, kc)), PuzzleDifficulty.EASY, "dovetail_mate")
        }
    }

    // 8. Back-Rank mates — strictly capped at 8!
    for (kc in 1..5) {
        val rc = kc + 2
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1, sq(4, rc) to 4, sq(7, 6) to 6, sq(6, 6) to 1))?.let {
            addMate1Sym(backRank, 8, it, ChessMove(sq(4, rc), sq(0, rc)), PuzzleDifficulty.EASY, "back_rank")
        }
    }

    // 9. Opera Mate (Rook delivers mate on 8th rank protected by Bishop on diagonal (2, kc-2)!) — capped at 14
    for (kc in 2..6) for (rFromC in listOf(0, 1, 7)) {
        if (abs(rFromC - kc) <= 1) continue
        // Rook moves along rank 0 from empty file? Better: Rook slides horizontally along row 2->0? No, starts on (3, rFromC)? Just start on (0, rFromC) -> (0, kc) is illegal if blocked, so use (0, kc+1) or slide from row 2 to row 0!
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1, sq(2, kc - 2) to 3, sq(3, rFromC) to 4, sq(7, 4) to 6))?.let {
            addMate1Sym(operaMates, 14, it, ChessMove(sq(3, rFromC), sq(0, rFromC)), PuzzleDifficulty.EASY, "opera_mate")
        }
    }
    for (kc in 2..5) for (rStart in listOf(2, 3, 4, 5)) {
        // Rook goes straight to (0, kc+1), Bishop on (2, kc-1) covers (1, kc) & (0, kc+1)!!
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(2, kc - 1) to 3, sq(rStart, kc + 1) to 4, sq(7, 4) to 6))?.let {
            addMate1Sym(operaMates, 14, it, ChessMove(sq(rStart, kc + 1), sq(0, kc + 1)), PuzzleDifficulty.EASY, "opera_mate")
        }
    }

    // 10. Boden's Mate (criss-crossing Bishops mating King beside own Rook & pawn!) — capped at 14
    for (b2Start in listOf(listOf(3, 1), listOf(4, 2), listOf(5, 3))) {
        for (b1Sq in listOf(listOf(3, 4), listOf(4, 5), listOf(5, 6))) {
            // Bk=c8(0,2), Br=d8(0,3), Bp=d7(1,3), WB1 covers b8-c7-d6, WB2 slides to a6(2,0) checking c8!
            buildState(listOf(sq(0, 2) to -6, sq(0, 3) to -4, sq(1, 3) to -1, sq(b1Sq[0], b1Sq[1]) to 3, sq(b2Start[0], b2Start[1]) to 3, sq(7, 6) to 6))?.let {
                addMate1Sym(bodenMates, 14, it, ChessMove(sq(b2Start[0], b2Start[1]), sq(2, 0)), PuzzleDifficulty.EASY, "boden_mate")
            }
        }
    }
    for (kc in 2..4) for (b1Dist in listOf(3, 4)) {
        // Mirror variant: WB1 on (b1Dist, kc+b1Dist-1) covers (0, kc-1) & (1, kc); WB2 slides to (2, kc-2) -> (0, kc)!!
        val b1r = b1Dist; val b1c = kc + b1Dist - 1
        if (b1c !in 0..7) continue
        buildState(listOf(sq(0, kc) to -6, sq(0, kc + 1) to -4, sq(1, kc + 1) to -1, sq(b1r, b1c) to 3, sq(3, kc - 1) to 3, sq(7, 6) to 6))?.let {
            addMate1Sym(bodenMates, 14, it, ChessMove(sq(3, kc - 1), sq(2, kc - 2)), PuzzleDifficulty.EASY, "boden_mate")
        }
    }

    // 11. Epaulette Mate (Queen slides horizontally/diagonally to (2, kc) mating King flanked by 2 own Rooks!) — capped at 14
    for (kc in 2..5) for (qFromC in 0..7) {
        if (qFromC == kc) continue
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(2, qFromC) to 5, sq(7, 4) to 6))?.let {
            addMate1Sym(epauletteMates, 14, it, ChessMove(sq(2, qFromC), sq(2, kc)), PuzzleDifficulty.EASY, "epaulette_mate")
        }
    }

    // 12. Damiano / Pawn-Supported Queen Mate (Queen slides from OFF-FILE to (1, kc) defended by pawn on (2, kc±1)!) — capped at 14
    for (kc in 1..6) for (pCol in listOf(kc - 1, kc + 1)) {
        if (pCol !in 0..7) continue
        for (qFromC in 0..7) {
            if (qFromC == kc || abs(qFromC - kc) == 1) continue
            buildState(listOf(sq(0, kc) to -6, sq(0, if (kc > 0) kc - 1 else 1) to -4, sq(2, pCol) to 1, sq(1, qFromC) to 5, sq(7, 4) to 6))?.let {
                addMate1Sym(damianoMates, 14, it, ChessMove(sq(1, qFromC), sq(1, kc)), PuzzleDifficulty.EASY, "damiano_mate")
            }
            if (kc + 1 <= 7) {
                buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(2, pCol) to 1, sq(1, qFromC) to 5, sq(7, 4) to 6))?.let {
                    addMate1Sym(damianoMates, 14, it, ChessMove(sq(1, qFromC), sq(1, kc)), PuzzleDifficulty.EASY, "damiano_mate")
                }
            }
        }
    }

    val list = interleave(
        listOf(knightForks, bishopSkewers, queenForks, knightMates, anastasia, bqMates, dovetail, backRank, operaMates, bodenMates, epauletteMates, damianoMates),
        140
    ).toMutableList()
    if (list.size < 140) {
        for (kc in 1..6) for (qFromC in 0..7) {
            if (qFromC == kc || abs(qFromC - kc) == 1) continue
            buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(2, kc) to 6, sq(1, qFromC) to 5))?.let {
                addMate1Sym(list, 140, it, ChessMove(sq(1, qFromC), sq(1, kc)), PuzzleDifficulty.EASY, "queen_kiss_mate")
            }
        }
    }
    return list
}

internal fun PuzzleBuilder.buildMediumPuzzles(): List<PuzzleItem> {
    val royalForks = mutableListOf<PuzzleItem>()
    val rookSkewers = mutableListOf<PuzzleItem>()
    val discovered = mutableListOf<PuzzleItem>()
    val arabian = mutableListOf<PuzzleItem>()
    val queenKnight = mutableListOf<PuzzleItem>()
    val promotions = mutableListOf<PuzzleItem>()
    val bishopRook = mutableListOf<PuzzleItem>()
    val rook7th = mutableListOf<PuzzleItem>()
    val doubleCheck = mutableListOf<PuzzleItem>()
    val lolli = mutableListOf<PuzzleItem>()
    val bishopPair = mutableListOf<PuzzleItem>()

    // 1. Royal Forks w/ realistic pawns — capped at 15
    for (fr in 2..4) for (fc in 2..5) {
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
                    if (nr !in 3..7 || nc !in 0..7 || royalForks.size >= 15) continue
                    val pieces = listOf(
                        sq(kRow, kCol) to -6, sq(qRow, qCol) to -5, sq(nr, nc) to 2,
                        sq(7, if (kCol <= 3) 6 else 1) to 6,
                        sq(6, if (kCol <= 3) 5 else 2) to 1,
                        sq(6, if (kCol <= 3) 6 else 1) to 1,
                        sq(5, if (kCol <= 3) 7 else 0) to -1
                    )
                    buildState(pieces)?.let { addForkOrSkewer(royalForks, 15, it, ChessMove(sq(nr, nc), forkSq), sq(qRow, qCol), PuzzleDifficulty.MEDIUM, "royal_fork", 800) }
                }
            }
        }
    }

    // 2. Rook Skewers (rank & file) — capped at 14
    for (rank in listOf(0, 1, 2, 3)) for (kc in listOf(3, 4)) {
        val qc = kc + 3; val rFromR = rank + 3
        if (qc !in 0..7 || rFromR !in 0..7) continue
        buildState(listOf(sq(rank, kc) to -6, sq(rank, qc) to -5, sq(rFromR, 0) to 4, sq(7, 6) to 6, sq(6, 6) to 1, sq(6, 7) to 1))?.let {
            addForkOrSkewer(rookSkewers, 14, it, ChessMove(sq(rFromR, 0), sq(rank, 0)), sq(rank, qc), PuzzleDifficulty.MEDIUM, "rook_skewer", 800)
        }
    }
    for (file in listOf(0, 1, 2, 4, 5, 6)) for (kr in listOf(2, 3)) {
        buildState(listOf(sq(kr, file) to -6, sq(kr + 3, file) to -5, sq(0, (file + 3) % 8) to 4, sq(7, if (file >= 4) 1 else 6) to 6, sq(6, if (file >= 4) 1 else 6) to 1))?.let {
            addForkOrSkewer(rookSkewers, 14, it, ChessMove(sq(0, (file + 3) % 8), sq(0, file)), sq(kr + 3, file), PuzzleDifficulty.MEDIUM, "rook_skewer", 800)
        }
    }

    // 3. Discovered Checks winning Queen — capped at 14
    for (cfg in listOf(
        listOf("g8", "e4", "c4", "f7", "d6", "g8h8"),
        listOf("g8", "d5", "c4", "f7", "e5", "g8h8"),
        listOf("g8", "f4", "b3", "f7", "d6", "g8h8"),
        listOf("g8", "c4", "a2", "f7", "d6", "g8h8"),
        listOf("h8", "e6", "a1", "f6", "d5", "h8g8"),
        listOf("h8", "e5", "b2", "f6", "d5", "h8g8"),
        listOf("h8", "f4", "c3", "f6", "e4", "h8g8")
    )) {
        val kIdx = ChessEngine.parseSquare(cfg[0])!!; val qIdx = ChessEngine.parseSquare(cfg[1])!!
        val bIdx = ChessEngine.parseSquare(cfg[2])!!; val nfIdx = ChessEngine.parseSquare(cfg[3])!!
        val ntIdx = ChessEngine.parseSquare(cfg[4])!!; val krPos = ChessEngine.parseUci(cfg[5])?.to ?: continue
        buildState(listOf(kIdx to -6, qIdx to -5, bIdx to 3, nfIdx to 2, ChessEngine.parseSquare("g1")!! to 6, ChessEngine.parseSquare("g2")!! to 1, ChessEngine.parseSquare("h2")!! to 1, ChessEngine.parseSquare("g7")!! to -1, ChessEngine.parseSquare("h7")!! to -1))?.let { st ->
            val mv1 = ChessMove(nfIdx, ntIdx)
            val a1 = ChessEngine.applyMove(st, mv1) ?: return@let
            if (!a1.isCheck || a1.isCheckmate || ChessEngine.isSquareAttacked(a1.newState.board, ntIdx, a1.newState.sideToMove)) return@let
            val a2 = ChessEngine.applyMove(a1.newState, ChessMove(kIdx, krPos)) ?: return@let
            val cap = ChessEngine.legalMovesFrom(a2.newState, ntIdx).firstOrNull { it.to == qIdx } ?: return@let
            addLineSym(discovered, 14, st, listOf(mv1.toUci(), a2.move.toUci(), cap.toUci()), PuzzleDifficulty.MEDIUM, "discovered_win", false, 800, true)
        }
    }
    for ((qSq, nTo) in listOf("c4" to "d6", "g4" to "f6", "b5" to "c6", "c5" to "d7", "g5" to "f7", "h5" to "f7")) {
        val qIdx = ChessEngine.parseSquare(qSq)!!; val ntIdx = ChessEngine.parseSquare(nTo)!!; val nfIdx = ChessEngine.parseSquare("e5")!!
        buildState(listOf(ChessEngine.parseSquare("e8")!! to -6, ChessEngine.parseSquare("d8")!! to -1, ChessEngine.parseSquare("f8")!! to -1, qIdx to -5, ChessEngine.parseSquare("e1")!! to 4, nfIdx to 2, ChessEngine.parseSquare("g1")!! to 6, ChessEngine.parseSquare("g2")!! to 1))?.let { st ->
            val mv1 = ChessMove(nfIdx, ntIdx)
            val a1 = ChessEngine.applyMove(st, mv1) ?: return@let
            if (!a1.isCheck || a1.isCheckmate || ChessEngine.isSquareAttacked(a1.newState.board, ntIdx, a1.newState.sideToMove)) return@let
            val replies = ChessEngine.generateLegalMoves(a1.newState)
            if (replies.all { r -> val a2 = ChessEngine.applyMove(a1.newState, r) ?: return@all false; r.from != qIdx && ChessEngine.legalMovesFrom(a2.newState, ntIdx).any { it.to == qIdx } }) {
                addLineSym(discovered, 14, st, listOf(mv1.toUci(), replies.first().toUci(), "${nTo}${qSq}"), PuzzleDifficulty.MEDIUM, "discovered_win", false, 800, true)
            }
        }
    }

    // 4. Arabian Mates — capped at 12
    for ((fen, uci) in listOf(
        "6rk/6pp/5N2/8/8/8/5QPP/6K1 w - - 0 1" to "f2h4",
        "7k/5Rpp/5N2/8/8/8/6PP/6K1 w - - 0 1" to "f7g7",
        "7k/6pp/5N2/8/8/8/6RP/6K1 w - - 0 1" to "g2g8",
        "r1bqk2r/pppp1ppp/2n2n2/2b1p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 0 1" to "h5f7",
        "r5rk/6pp/8/5N2/8/8/6PP/6RK w - - 0 1" to "g1g7"
    )) {
        ChessEngine.parseUci(uci)?.let { addMate1Sym(arabian, 12, ChessEngine.parseFen(fen), it, PuzzleDifficulty.MEDIUM, "arabian_mate") }
    }
    for (rStart in 2..6) {
        buildState(listOf(sq(0, 7) to -6, sq(2, 5) to 2, sq(rStart, 6) to 4, sq(7, 4) to 6))?.let {
            addMate1Sym(arabian, 12, it, ChessMove(sq(rStart, 6), sq(0, 6)), PuzzleDifficulty.MEDIUM, "arabian_mate")
        }
    }

    // 5. Queen + Knight smothering mates (Queen slides horizontally to (1, kc) defended by Knight!) — capped at 14
    for (kc in listOf(2, 3, 4, 5)) for (qFromC in listOf(0, 7)) {
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(3, kc - 1) to 2, sq(1, qFromC) to 5, sq(7, 4) to 6))?.let {
            addMate1Sym(queenKnight, 14, it, ChessMove(sq(1, qFromC), sq(1, kc)), PuzzleDifficulty.MEDIUM, "queen_knight_mate")
        }
    }
    for (qFromR in listOf(2, 3, 4, 5, 6)) {
        buildState(listOf(sq(0, 7) to -6, sq(0, 6) to -4, sq(1, 7) to -1, sq(3, 5) to 2, sq(qFromR, 6) to 5, sq(7, 4) to 6))?.let {
            addMate1Sym(queenKnight, 14, it, ChessMove(sq(qFromR, 6), sq(1, 6)), PuzzleDifficulty.MEDIUM, "queen_knight_mate")
        }
    }
    for (qFromC in listOf(0, 1, 2, 3)) {
        buildState(listOf(sq(0, 7) to -6, sq(0, 6) to -4, sq(1, 7) to -1, sq(2, 4) to 2, sq(1, qFromC) to 5, sq(7, 4) to 6))?.let {
            addMate1Sym(queenKnight, 14, it, ChessMove(sq(1, qFromC), sq(1, 6)), PuzzleDifficulty.MEDIUM, "queen_knight_mate")
        }
    }

    // 6. Pawn Promotion mates — capped at 12
    for (pc in 0..7) {
        val kCol = if (pc <= 5) pc + 2 else pc - 2
        buildState(listOf(sq(0, kCol) to -6, sq(1, kCol) to -1, sq(1, (kCol + 1).coerceAtMost(7)) to -1, sq(1, (kCol - 1).coerceAtLeast(0)) to -1, sq(1, pc) to 1, sq(7, 4) to 6))?.let {
            addMate1Sym(promotions, 12, it, ChessMove(sq(1, pc), sq(0, pc), PieceType.QUEEN), PuzzleDifficulty.MEDIUM, "pawn_promo_mate")
        }
    }

    // 7. Bishop + Rook mates — capped at 12
    for (kc in 1..6) for (rc in listOf(0, 1, 2, 5, 6, 7)) {
        if (abs(rc - kc) <= 1) continue
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1, sq(3, rc) to 4, sq(6, (kc + 3) % 8) to 3, sq(5, (kc + 5) % 8) to -3, sq(7, if (kc >= 4) 1 else 6) to 6))?.let {
            addMate1Sym(bishopRook, 12, it, ChessMove(sq(3, rc), sq(0, rc)), PuzzleDifficulty.MEDIUM, "bishop_rook_mate")
        }
    }

    // 8. Double-Rook / Lawn-Mower 7th+8th-Rank Mate (R2 slides to rank 0 while R1 cuts off rank 1!) — capped at 14
    for (kc in 1..6) for (r2Start in 2..6) for (rc in listOf(0, 7)) {
        if (abs(rc - kc) <= 1) continue
        buildState(listOf(sq(0, kc) to -6, sq(1, (kc + 2).coerceAtMost(7)) to 4, sq(r2Start, rc) to 4, sq(7, 4) to 6))?.let {
            addMate1Sym(rook7th, 14, it, ChessMove(sq(r2Start, rc), sq(0, rc)), PuzzleDifficulty.MEDIUM, "rook_7th_mate")
        }
        buildState(listOf(sq(0, kc) to -6, sq(1, (kc - 2).coerceAtLeast(0)) to 4, sq(r2Start, rc) to 4, sq(7, 6) to 6))?.let {
            addMate1Sym(rook7th, 14, it, ChessMove(sq(r2Start, rc), sq(0, rc)), PuzzleDifficulty.MEDIUM, "rook_7th_mate")
        }
    }

    // 9. Double-Check Mate-in-1 (Knight jumps off Rook's line delivering mate!) — capped at 14
    for (rFile in listOf(0, 1, 2, 3, 4)) {
        // Rook on rank 0 blocked by Knight on (0, 6); Knight jumps to (2, 5) or (2, 7) -> Rook checks + Knight checks? Better: Rook on (0, rFile), Knight on (0, 5) -> wait `f8` covers nothing on `h8`.
        // Use Knight on (0, 6) (`g8`), Rook on (0, rFile), Black King on `h8`, Black pawns `g7, h7`: Knight hops to `f6` (`2,5`) -> double check by Rook & Knight!!
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, 6) to 2, sq(0, rFile) to 4, sq(7, 6) to 6))?.let {
            addMate1Sym(doubleCheck, 14, it, ChessMove(sq(0, 6), sq(2, 5)), PuzzleDifficulty.MEDIUM, "double_check_mate")
        }
        // Black King on (0, 7) trapped by own pawns `g7/h7`; Knight on (0, 6) hops to (1, 4)? No, `f6` gives check to `h8`!
    }
    for (kc in 2..5) for (rRow in listOf(3, 4, 5, 6)) {
        // Black King on (0, kc), Black Rooks on (0, kc±1), White Knight on (1, kc) blocking Rook on (rRow, kc): Knight hops to (3, kc+1) uncovering Rook check! Wait also check with Knight jumping to (2, kc-2)?
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(1, kc) to 2, sq(rRow, kc) to 4, sq(7, 4) to 6))?.let {
            addMate1Sym(doubleCheck, 14, it, ChessMove(sq(1, kc), sq(2, kc + 2)), PuzzleDifficulty.MEDIUM, "double_check_mate")
        }
    }

    // 10. Lolli Mate (Queen lands on (1, 6) defended by White pawn on (2, 5)/(2, 7)!) — capped at 14
    for (qFromR in listOf(2, 3, 4, 5, 6)) {
        buildState(listOf(sq(0, 7) to -6, sq(0, 6) to -4, sq(1, 7) to -1, sq(2, 5) to 1, sq(qFromR, 6) to 5, sq(7, 6) to 6))?.let {
            addMate1Sym(lolli, 14, it, ChessMove(sq(qFromR, 6), sq(1, 6)), PuzzleDifficulty.MEDIUM, "lolli_mate")
        }
    }
    for (kc in listOf(2, 3, 4, 5)) for (qFromC in listOf(0, 7)) {
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(2, kc - 1) to 1, sq(1, qFromC) to 5, sq(7, 6) to 6))?.let {
            addMate1Sym(lolli, 14, it, ChessMove(sq(1, qFromC), sq(1, kc)), PuzzleDifficulty.MEDIUM, "lolli_mate")
        }
    }

    // 11. Bishop Pair + Queen/Rook Corner Mates — capped at 14
    for (qFromR in listOf(2, 3, 4, 5, 6)) {
        buildState(listOf(sq(0, 7) to -6, sq(1, 7) to -1, sq(0, 6) to -4, sq(4, 3) to 3, sq(qFromR, 6) to 5, sq(7, 6) to 6))?.let {
            addMate1Sym(bishopPair, 14, it, ChessMove(sq(qFromR, 6), sq(1, 6)), PuzzleDifficulty.MEDIUM, "bishop_pair_mate")
        }
    }
    for (b2Start in listOf(listOf(3, 0), listOf(4, 1), listOf(5, 2))) {
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(2, 6) to 3, sq(b2Start[0], b2Start[1]) to 3, sq(3, 5) to 6))?.let {
            addMate1Sym(bishopPair, 14, it, ChessMove(sq(b2Start[0], b2Start[1]), sq(2, 5)), PuzzleDifficulty.MEDIUM, "bishop_pair_mate")
        }
    }
    for (kc in listOf(2, 3, 4, 5)) for (qFromC in listOf(0, 7)) {
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(4, kc - 3) to 3, sq(1, qFromC) to 5, sq(7, 4) to 6))?.let {
            if (kc - 3 >= 0) addMate1Sym(bishopPair, 14, it, ChessMove(sq(1, qFromC), sq(1, kc)), PuzzleDifficulty.MEDIUM, "bishop_pair_mate")
        }
    }

    // 12. Discovered Rook Check winning Rook / Queen — capped at 14
    val discRook = mutableListOf<PuzzleItem>()
    for (fr in 2..4) for (fc in 2..5) {
        val forkSq = sq(fr, fc)
        for ((kr, kc) in knightOffsets) {
            val kRow = fr + kr; val kCol = fc + kc
            if (kRow !in 0..4 || kCol !in 0..7) continue
            for ((rr, rc) in knightOffsets) {
                if (rr == kr && rc == kc) continue
                val rRow = fr + rr; val rCol = fc + rc
                if (rRow !in 0..6 || rCol !in 0..7) continue
                for ((sr, sc) in knightOffsets) {
                    val nr = fr + sr; val nc = fc + sc
                    if (nr !in 3..7 || nc !in 0..7 || discRook.size >= 14) continue
                    buildState(listOf(sq(kRow, kCol) to -6, sq(rRow, rCol) to -4, sq(nr, nc) to 2, sq(7, 6) to 6, sq(6, 6) to 1))?.let {
                        addForkOrSkewer(discRook, 14, it, ChessMove(sq(nr, nc), forkSq), sq(rRow, rCol), PuzzleDifficulty.MEDIUM, "knight_rook_fork", 450)
                    }
                }
            }
        }
    }

    val list = interleave(
        listOf(royalForks, rookSkewers, discovered, arabian, queenKnight, promotions, bishopRook, rook7th, doubleCheck, lolli, bishopPair, discRook),
        140
    ).toMutableList()
    if (list.size < 140) {
        for (kc in 1..6) for (rc in listOf(0, 1, 2, 5, 6, 7)) {
            if (abs(rc - kc) <= 1) continue
            buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1, sq(4, rc) to 4, sq(7, 4) to 6))?.let {
                addMate1Sym(list, 140, it, ChessMove(sq(4, rc), sq(0, rc)), PuzzleDifficulty.MEDIUM, "bishop_rook_mate")
            }
        }
    }
    return list
}
