package com.example.engine

import com.example.model.PuzzleDifficulty
import com.example.model.PuzzleItem
import kotlin.math.abs

internal fun PuzzleBuilder.buildHardPuzzles(): List<PuzzleItem> {
    val qb = mutableListOf<PuzzleItem>()
    val qr = mutableListOf<PuzzleItem>()
    val qn = mutableListOf<PuzzleItem>()
    val zug = mutableListOf<PuzzleItem>()
    val bSkew = mutableListOf<PuzzleItem>()
    val qFork = mutableListOf<PuzzleItem>()
    val rookBat = mutableListOf<PuzzleItem>()
    val rSkew = mutableListOf<PuzzleItem>()
    val deflM2 = mutableListOf<PuzzleItem>()
    val dblCheckM2 = mutableListOf<PuzzleItem>()

    // 1. Queen + Bishop forced M2 — capped at 14
    for (kc in listOf(4, 5, 6, 7)) for (bOffset in listOf(2, 3, 4)) {
        val bR = bOffset; val bC = kc - bOffset
        if (bR !in 0..7 || bC !in 0..7) continue
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, if (kc < 7) kc + 1 else 6) to -1, sq(bR, bC) to 3, sq(3, kc - 1) to 5, sq(7, 6) to 6))?.let {
            addMate2Sym(qb, 14, it, ChessMove(sq(3, kc - 1), sq(1, kc - 1)), PuzzleDifficulty.HARD, "mate_in_2_q_b", false)
        }
    }

    // 2. King + Two-Rooks Ladder forced M2 — capped at 14
    for (kc in listOf(1, 2, 3, 4, 5, 6)) for (r1C in listOf(0, 7)) {
        if (abs(r1C - kc) <= 1) continue
        val r2C = if (r1C == 0) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(2, r1C) to 4, sq(3, r2C) to 4))?.let {
            addMate2Sym(qr, 14, it, ChessMove(sq(2, r1C), sq(1, r1C)), PuzzleDifficulty.HARD, "mate_in_2_q_r", false)
        }
    }
    for (kc in listOf(2, 3, 4, 5)) for (qR in listOf(2, 3, 4)) {
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(qR, 0) to 5, sq(3, 7) to 4))?.let {
            addMate2Sym(qr, 14, it, ChessMove(sq(qR, 0), sq(1, 0)), PuzzleDifficulty.HARD, "mate_in_2_q_r", false)
        }
    }

    // 3. Hard Knight Forks (crowded board) — capped at 14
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
                    if (nr !in 3..7 || nc !in 0..7 || qn.size >= 14) continue
                    val rCol = if (kCol <= 3) 7 else 0
                    val pieces = listOf(
                        sq(kRow, kCol) to -6, sq(qRow, qCol) to -5, sq(0, rCol) to -4, sq(nr, nc) to 2,
                        sq(7, if (kCol <= 3) 6 else 1) to 6, sq(6, if (kCol <= 3) 5 else 2) to 1,
                        sq(6, if (kCol <= 3) 6 else 1) to 1, sq(6, if (kCol <= 3) 7 else 0) to 1
                    )
                    buildState(pieces)?.let { addForkOrSkewer(qn, 14, it, ChessMove(sq(nr, nc), forkSq), sq(qRow, qCol), PuzzleDifficulty.HARD, "hard_knight_fork", 800) }
                }
            }
        }
    }

    // 4. Queen + King zugzwang M2 — capped at 12
    for (kc in listOf(1, 2, 3, 4, 5, 6)) for (qStartCol in listOf(0, 1, 6, 7)) {
        if (abs(qStartCol - kc) <= 1) continue
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(3, qStartCol) to 5))?.let {
            addMate2Sym(zug, 12, it, ChessMove(sq(3, qStartCol), sq(1, qStartCol)), PuzzleDifficulty.HARD, "mate_in_2_zugzwang", false)
        }
    }

    // 5. Hard Bishop Skewers — capped at 12
    for (cfg in listOf(
        listOf("d6", "b8", "f4", "e3"), listOf("e6", "c8", "g4", "f3"), listOf("d5", "b7", "g2", "f1"),
        listOf("e5", "g7", "b2", "c1"), listOf("c5", "a7", "f2", "g3"), listOf("f5", "h7", "c2", "b3")
    )) {
        val kSq = ChessEngine.parseSquare(cfg[0])!!; val qSq = ChessEngine.parseSquare(cfg[1])!!
        val bTo = ChessEngine.parseSquare(cfg[2])!!; val bFrom = ChessEngine.parseSquare(cfg[3])!!
        buildState(listOf(kSq to -6, qSq to -5, bFrom to 3, ChessEngine.parseSquare("g1")!! to 6, ChessEngine.parseSquare("f2")!! to 1, ChessEngine.parseSquare("g2")!! to 1, ChessEngine.parseSquare("h2")!! to 1, ChessEngine.parseSquare("a7")!! to -1, ChessEngine.parseSquare("h7")!! to -1))?.let {
            addForkOrSkewer(bSkew, 12, it, ChessMove(bFrom, bTo), qSq, PuzzleDifficulty.HARD, "hard_bishop_skewer", 800)
        }
    }

    // 6. Hard Queen Forks — capped at 12
    for (kr in 0..2) for (kc in 1..3) {
        val rCol = kc + 4; val qToC = kc + 2
        if (rCol !in 0..7 || qToC !in 0..7) continue
        buildState(listOf(sq(kr, kc) to -6, sq(kr + 2, rCol) to -4, sq(kr + 4, qToC) to 5, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 6) to 1, sq(6, 7) to 1))?.let {
            addForkOrSkewer(qFork, 12, it, ChessMove(sq(kr + 4, qToC), sq(kr, qToC)), sq(kr + 2, rCol), PuzzleDifficulty.HARD, "hard_queen_fork", 450)
        }
    }

    // 7. Rook Battery M2 — capped at 10
    for (kc in listOf(6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
        for (d1 in listOf(2, 3, 4)) for (d2 in listOf(0, 1)) {
            if (d2 >= d1) continue
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d2) to -4, sq(4, d1) to 4, sq(7, d1) to 4, sq(7, 6) to 6))?.let {
                addMate2Sym(rookBat, 10, it, ChessMove(sq(4, d1), sq(0, d1)), PuzzleDifficulty.HARD, "mate_in_2_rook_battery", false)
            }
        }
    }

    // 8. Hard Rook Skewers w/ pawn shields — capped at 12
    for (rank in listOf(0, 1, 2, 3)) for (kc in listOf(2, 3, 4)) for (qDist in listOf(2, 3)) {
        val qc = kc + qDist; val rFromR = rank + 3
        if (qc !in 0..7 || rFromR !in 0..7) continue
        buildState(listOf(sq(rank, kc) to -6, sq(rank, qc) to -5, sq(rFromR, 0) to 4, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 6) to 1, sq(6, 7) to 1, sq(5, 0) to -1))?.let {
            addForkOrSkewer(rSkew, 12, it, ChessMove(sq(rFromR, 0), sq(rank, 0)), sq(rank, qc), PuzzleDifficulty.HARD, "hard_rook_skewer", 800)
        }
    }

    // 9. Deflection Mate-in-2 (Rook/Queen forces King or Rook aside, then mate!) — capped at 14
    for (kc in listOf(1, 2, 3, 4, 5, 6)) for (rStart in listOf(3, 4, 5)) {
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(rStart, 0) to 4, sq(2, 7) to 5))?.let {
            addMate2Sym(deflM2, 14, it, ChessMove(sq(rStart, 0), sq(1, 0)), PuzzleDifficulty.HARD, "deflection_mate2", false)
        }
    }
    for (kc in listOf(1, 2, 3, 4, 5, 6)) for (qC in listOf(0, 7)) {
        if (abs(qC - kc) <= 1) continue
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(2, kc) to 6, sq(3, qC) to 5))?.let {
            addMate2Sym(deflM2, 14, it, ChessMove(sq(3, qC), sq(1, qC)), PuzzleDifficulty.HARD, "deflection_mate2", false)
        }
    }

    // 10. Knight+Queen Corner Mate-in-2 (quiet approach or forcing check!) — capped at 14
    for (qFromR in listOf(2, 3, 4, 5)) for (rFile in listOf(0, 1, 2, 3)) {
        // Black King h8, Rook g8, pawns h7; White Queen + Bishop + Rook battery
        buildState(listOf(sq(0, 6) to -6, sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, 5) to -4, sq(3, 2) to 3, sq(qFromR, 7) to 5, sq(7, rFile) to 4, sq(7, 6) to 6))?.let {
            addMate2Sym(dblCheckM2, 14, it, ChessMove(sq(qFromR, 7), sq(1, 7)), PuzzleDifficulty.HARD, "double_check_mate2", false)
        }
    }
    for (kc in listOf(2, 3, 4, 5)) for (rFile in listOf(0, 7)) {
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(2, kc) to 2, sq(3, rFile) to 4, sq(2, if (rFile == 0) 7 else 0) to 4, sq(7, 6) to 6))?.let {
            addMate2Sym(dblCheckM2, 14, it, ChessMove(sq(3, rFile), sq(1, rFile)), PuzzleDifficulty.HARD, "double_check_mate2", false)
        }
    }

    val list = interleave(listOf(qb, qr, qn, zug, bSkew, qFork, rookBat, rSkew, deflM2, dblCheckM2), 110).toMutableList()
    if (list.size < 110) {
        for (kc in listOf(1, 2, 3, 4, 5, 6)) for (qStartCol in listOf(0, 7)) {
            buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(4, qStartCol) to 5, sq(6, 0) to 1))?.let {
                addMate2Sym(list, 110, it, ChessMove(sq(4, qStartCol), sq(1, qStartCol)), PuzzleDifficulty.HARD, "mate_in_2_zugzwang", false)
            }
        }
    }
    return list
}

internal fun PuzzleBuilder.buildBrilliantPuzzles(): List<PuzzleItem> {
    val windmill = mutableListOf<PuzzleItem>()
    val smothered = mutableListOf<PuzzleItem>()
    val bishopDeflect = mutableListOf<PuzzleItem>()
    val queenSac = mutableListOf<PuzzleItem>()
    val decoy = mutableListOf<PuzzleItem>()
    val greekGiftSac = mutableListOf<PuzzleItem>()
    val rookSac = mutableListOf<PuzzleItem>()
    val clearanceSac = mutableListOf<PuzzleItem>()
    val queenWindmill = mutableListOf<PuzzleItem>()

    // 1. Classic 7-ply Windmill (Knight + Bishop) — strictly capped at 16!
    val windmillConfigs = listOf(
        listOf("e5", "c4", "d6", "g5", "p:f5"),
        listOf("g5", "c4", "d6", "e5", "p:f5"),
        listOf("e5", "b3", "d6", "g5", "p:f5"),
        listOf("g5", "b3", "d6", "e5", "p:f5"),
        listOf("e5", "a2", "d6", "g5", "p:f5"),
        listOf("g5", "a2", "d6", "e5", "p:f5"),
        listOf("d6", "c4", "e5", "g5", "p:f5"),
        listOf("d6", "b3", "e5", "g5", "p:f5"),
        listOf("e5", "c4", "d6", "h6", "p:g6"),
        listOf("e5", "c4", "d8", "g5", "p:f5"),
        listOf("g5", "c4", "d8", "e5", "p:f5"),
        listOf("d6", "c4", "e5", "h6", "p:g6")
    )
    for (cfg in windmillConfigs) {
        addWindmillVariant(windmill, 16, cfg[0], cfg[1], cfg[2], cfg[3], cfg.drop(4))
    }

    // 2. Philidor Smothered Mate Sacrifices — capped at 14
    for (rFile in 0..5) for (qStartRow in 1..6) {
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, rFile) to -4, sq(2, 7) to 2, sq(qStartRow, 6) to 5, sq(7, 6) to 6, sq(6, 6) to 1, sq(6, 7) to 1))?.let {
            addMate2Sym(smothered, 14, it, ChessMove(sq(qStartRow, 6), sq(0, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_smothered_sac", true)
        }
    }

    // 3. Bishop Deflection Queen Sacrifices — capped at 14
    for (kc in listOf(5, 6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
        for (dCol in listOf(2, 3, 4)) for (qRow in listOf(2, 3, 4, 5)) for (bRow in listOf(1, 2)) {
            val bCol = dCol - bRow
            if (bCol !in 0..7 || dCol >= kc) continue
            buildState(shield + listOf(sq(0, kc) to -6, sq(bRow, bCol) to -3, sq(qRow, dCol) to 5, sq(7, dCol) to 4, sq(7, 6) to 6))?.let {
                addMate2Sym(bishopDeflect, 14, it, ChessMove(sq(qRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_bishop_deflect", true)
            }
        }
    }

    // 4. Queen Back-Rank Sacrifices — capped at 14
    for (kc in listOf(5, 6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
        for (d1 in listOf(2, 3, 4)) for (d2 in listOf(0, 1, 2)) {
            if (d2 >= d1 || d1 >= kc) continue
            for (qRow in listOf(2, 3, 4, 5)) {
                buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d2) to -4, sq(qRow, d1) to 5, sq(7, d1) to 4, sq(7, 6) to 6))?.let {
                    addMate2Sym(queenSac, 14, it, ChessMove(sq(qRow, d1), sq(0, d1)), PuzzleDifficulty.BRILLIANT, "brilliant_queen_sac", true)
                }
            }
        }
    }

    // 5. King Decoy Queen Sacrifices (Qxh7+! Kxh7 Rh1# / Qg8+! Kxg8!) — capped at 14
    for (rCol in listOf(0, 1, 2, 3, 4, 5)) for (qRow in listOf(2, 3, 4, 5)) {
        buildState(listOf(sq(0, 6) to -6, sq(0, 5) to -4, sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1, sq(3, 5) to 1, sq(qRow, 7) to 5, sq(7, rCol) to 4, sq(7, 6) to 6))?.let {
            addMate2Sym(decoy, 14, it, ChessMove(sq(qRow, 7), sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_king_decoy", true)
        }
        buildState(listOf(sq(0, 6) to -6, sq(0, 5) to -4, sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1, sq(2, 4) to 2, sq(qRow, 7) to 5, sq(7, rCol) to 4, sq(7, 6) to 6))?.let {
            addMate2Sym(decoy, 14, it, ChessMove(sq(qRow, 7), sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_king_decoy", true)
        }
    }
    for (qFrom in listOf("d5", "e6", "f5", "g6")) {
        val qIdx = ChessEngine.parseSquare(qFrom) ?: continue
        buildState(listOf(sq(0, 6) to -6, sq(0, 5) to -4, sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1, sq(3, 5) to 1, qIdx to 5, sq(7, 0) to 4, sq(7, 6) to 6))?.let {
            addMate2Sym(decoy, 14, it, ChessMove(qIdx, sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_king_decoy", true)
        }
    }

    // 6. Greek Gift / Diagonal Bishop Sacrifice forcing Mate-in-2 — capped at 14
    for (rFile in listOf(5, 7)) for (bStart in listOf("d3", "e4", "c2", "b1")) {
        val bIdx = ChessEngine.parseSquare(bStart) ?: continue
        buildState(listOf(sq(0, 6) to -6, sq(1, 6) to -1, sq(1, 7) to -1, bIdx to 3, sq(3, 7) to 5, sq(7, rFile) to 4, sq(7, 6) to 6))?.let {
            addMate2Sym(greekGiftSac, 14, it, ChessMove(bIdx, sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_greek_gift_sac", true)
        }
    }
    for (qPos in listOf("h3", "h4", "h5", "f3", "g4")) {
        val qIdx = ChessEngine.parseSquare(qPos) ?: continue
        buildState(listOf(sq(0, 6) to -6, sq(1, 5) to -1, sq(1, 7) to -1, sq(4, 3) to 3, qIdx to 5, sq(7, 6) to 6, sq(6, 5) to 1))?.let {
            addMate2Sym(greekGiftSac, 14, it, ChessMove(sq(4, 3), sq(1, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_greek_gift_sac", true)
        }
    }

    // 7. Rook Sacrifice forcing Mate-in-2 (Rxh7+! Kxh7 Qh5# / Rxg7+! Kxg7!) — capped at 14
    for (qFromR in listOf(3, 4, 5)) {
        // White Rook on g-file sacs Rxg7+! (Kxg7 forced) then Qg5#? Better: R on (3,7) -> Rh8+!! Kxh8 forced, Qh5#? No, Qg7# with Knight on f6/h6!
        // Classic: Black King h8, pawn h7, g7; White Rook on (3, 7) sacs Rxh7+! Kxh7? Wait Queen on g5?
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(3, 7) to 4, sq(qFromR, 5) to 5, sq(2, 6) to 1, sq(7, 6) to 6))?.let {
            addMate2Sym(rookSac, 14, it, ChessMove(sq(3, 7), sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_sac", true)
        }
        // Sac Rook on g7+! (Kxg7 -> Qh6+?) Better: Black King h8, pawns g7/h7, White Rook on g-file + White Rook on h-file + Bishop on diagonal!
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(qFromR, 7) to 4, sq(4, 3) to 3, sq(2, 7) to 5, sq(7, 6) to 6))?.let {
            addMate2Sym(rookSac, 14, it, ChessMove(sq(qFromR, 7), sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_sac", true)
        }
    }
    for (rCol in listOf(0, 1, 2, 3)) {
        // Anastasian Rook Sac! Black King h7, pawn g7, White Knight e7, White Rook sacs on h7? No, Qh5!
        buildState(listOf(sq(1, 7) to -6, sq(1, 6) to -1, sq(1, 4) to 2, sq(4, 7) to 4, sq(4, rCol) to 5, sq(7, 6) to 6))?.let {
            addMate2Sym(rookSac, 14, it, ChessMove(sq(4, 7), sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_sac", true)
        }
        // Classic Anastasia R sac: Black King g8, White Knight on f6, White Rook h8+! (Kxh8 -> Qh7#? No, Qg7#!)
        buildState(listOf(sq(0, 6) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(2, 5) to 2, sq(4, 7) to 4, sq(7, 7) to 4, sq(7, 6) to 6))?.let {
            addMate2Sym(rookSac, 14, it, ChessMove(sq(4, 7), sq(0, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_sac", true)
        }
    }
    // Back-rank Rook Sacrifice deflecting Black Rook!
    for (rStart in listOf(3, 4, 5, 6)) for (bCol in listOf(0, 1, 2)) {
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, 4) to -4, sq(rStart, 4) to 4, sq(7, bCol) to 5, sq(7, 6) to 6))?.let {
            addMate2Sym(rookSac, 14, it, ChessMove(sq(rStart, 4), sq(0, 4)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_sac", true)
        }
    }

    // 8. Clearance / Knight Sacrifice forcing Mate-in-2 (e.g. Nf6+! gxf6 / Nxg7+! Qxg7) — capped at 14
    for (rStart in listOf(3, 4, 5, 6)) {
        // Black King h8, pawns g7/h7, White Knight f7->g6+? No: Nf7+! Rxf7 Re8+!
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, 4) to -4, sq(rStart, 4) to 4, sq(2, 4) to 2, sq(7, 6) to 6))?.let {
            addMate2Sym(clearanceSac, 14, it, ChessMove(sq(2, 4), sq(1, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_clearance_sac", true)
        }
        // Sac Knight on g7+/h7+ clearing the g-file/h-file for Queen/Rook mate!
        buildState(listOf(sq(0, 6) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(2, 5) to 2, sq(rStart, 6) to 5, sq(7, 5) to 4, sq(7, 6) to 6))?.let {
            addMate2Sym(clearanceSac, 14, it, ChessMove(sq(2, 5), sq(0, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_clearance_sac", true)
        }
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(2, 7) to 2, sq(rStart, 7) to 4, sq(4, 3) to 3, sq(7, 6) to 6))?.let {
            addMate2Sym(clearanceSac, 14, it, ChessMove(sq(2, 7), sq(0, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_clearance_sac", true)
        }
    }
    for (qFile in listOf(0, 1, 2, 3, 4)) {
        // Classic Nf6+! opening h-file/g-file:
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(2, 4) to 2, sq(3, qFile) to 5, sq(7, 7) to 4, sq(7, 6) to 6))?.let {
            addMate2Sym(clearanceSac, 14, it, ChessMove(sq(2, 4), sq(1, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_clearance_sac", true)
        }
    }

    // 8. Back-Rank Rook Deflection Sacrifices (Rd8+! Rxd8 Qxd8# / Rb8+! Nxb8!) — capped at 14
    for (kc in listOf(5, 6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
        for (dCol in listOf(1, 2, 3)) for (rRow in listOf(3, 4, 5)) {
            if (dCol >= kc - 1) continue
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -2, sq(0, dCol + 1) to -4, sq(rRow, dCol) to 4, sq(7, dCol) to 5, sq(7, 6) to 6))?.let {
                addMate2Sym(clearanceSac, 14, it, ChessMove(sq(rRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_deflect_sac", true)
            }
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -3, sq(0, dCol + 1) to -4, sq(rRow, dCol) to 4, sq(7, dCol) to 5, sq(7, 6) to 6))?.let {
                addMate2Sym(clearanceSac, 14, it, ChessMove(sq(rRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_deflect_sac", true)
            }
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol + 1) to -4, sq(rRow, dCol) to 4, sq(7, dCol) to 5, sq(7, 6) to 6))?.let {
                addMate2Sym(clearanceSac, 14, it, ChessMove(sq(rRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_deflect_sac", true)
            }
        }
    }

    // 9. Diagonal Philidor Smothered Mate Sacrifices (Qg8+! Rxg8 Nf7#!) — capped at 14
    for (rFile in 0..5) for (qPos in listOf("a2", "b3", "c4", "d5", "e6")) {
        val qIdx = ChessEngine.parseSquare(qPos) ?: continue
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, rFile) to -4, sq(2, 7) to 2, qIdx to 5, sq(7, 6) to 6, sq(6, 6) to 1, sq(6, 7) to 1))?.let {
            addMate2Sym(smothered, 14, it, ChessMove(qIdx, sq(0, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_smothered_sac", true)
        }
    }

    // 10. Alternate-anchor Windmill (distinct White king + bishop geometries) — capped at 12
    for (wk in listOf("c1", "b1", "e1", "f1")) {
        for (cfg in listOf(
            listOf("e5", "c4", "d6", "g5", "p:f5"),
            listOf("g5", "b3", "d8", "e5", "p:f5"),
            listOf("d6", "a2", "e5", "h6", "p:g6"),
            listOf("e5", "c4", "h6", "d6", "p:g6"),
            listOf("g5", "a2", "d8", "h6", "p:f5")
        )) {
            addWindmillVariant(queenWindmill, 12, cfg[0], cfg[1], cfg[2], cfg[3], cfg.drop(4), wkSq = wk, theme = "brilliant_alt_windmill")
        }
    }

    val list = interleave(listOf(windmill, smothered, bishopDeflect, queenSac, decoy, greekGiftSac, rookSac, clearanceSac, queenWindmill), 110).toMutableList()
    if (list.size < 110) {
        for (kc in listOf(5, 6, 7)) {
            val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
            for (dCol in listOf(1, 2, 3, 4)) for (qRow in listOf(2, 3, 4, 5)) {
                if (dCol >= kc) continue
                buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -2, sq(0, dCol - 1) to -4, sq(qRow, dCol) to 5, sq(7, dCol) to 4, sq(7, 6) to 6))?.let {
                    addMate2Sym(list, 110, it, ChessMove(sq(qRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_knight_deflect_sac", true)
                }
            }
        }
        // Distinct Queen+Bishop diagonal sacrifice variants if any slots remain
        for (rFile in 0..5) for (qPos in listOf("a2", "b3", "c4", "d5", "e6")) {
            val qIdx = ChessEngine.parseSquare(qPos) ?: continue
            buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, rFile) to -4, sq(2, 7) to 2, qIdx to 5, sq(7, 6) to 6, sq(6, 5) to 1))?.let {
                addMate2Sym(list, 110, it, ChessMove(qIdx, sq(0, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_diag_philidor_sac", true)
            }
        }
    }
    return list
}
