package com.example.engine

import com.example.model.PuzzleDifficulty
import com.example.model.PuzzleItem
import kotlin.math.abs

internal fun PuzzleBuilder.buildHardPuzzles(): List<PuzzleItem> {
    val curated = buildCuratedHard()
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
    val hardBishopRook = mutableListOf<PuzzleItem>()
    val hardQueenSkewer = mutableListOf<PuzzleItem>()
    val hardRookFileSkewer = mutableListOf<PuzzleItem>()
    val hardKnightRook = mutableListOf<PuzzleItem>()

    // 1. Queen + Bishop forced M2 — capped at 10
    var qbFlip = false
    for (kc in listOf(4, 5, 6, 7)) for (bOffset in listOf(2, 3)) {
        val bR = bOffset; val bC = kc - bOffset
        if (bR !in 0..7 || bC !in 0..7) continue
        val before = qb.size
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, if (kc < 7) kc + 1 else 6) to -1, sq(bR, bC) to 3, sq(3, kc - 1) to 5, sq(7, 6) to 6))?.let {
            addMate2Diverse(qb, 10, it, ChessMove(sq(3, kc - 1), sq(1, kc - 1)), PuzzleDifficulty.HARD, "mate_in_2_q_b", false, useBlackFlip = qbFlip)
        }
        if (qb.size > before) qbFlip = !qbFlip
    }

    // 2. King + Two-Rooks / Q+R Ladder forced M2 — capped at 10
    var qrFlip = false
    for (kc in listOf(1, 2, 3, 4, 5, 6)) {
        val r1C = if (kc <= 3) 7 else 0; val r2C = if (r1C == 0) 7 else 0
        val before = qr.size
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(2, r1C) to 4, sq(3, r2C) to 4))?.let {
            addMate2Diverse(qr, 10, it, ChessMove(sq(2, r1C), sq(1, r1C)), PuzzleDifficulty.HARD, "mate_in_2_q_r", false, useBlackFlip = qrFlip)
        }
        if (qr.size > before) qrFlip = !qrFlip
    }
    for (kc in listOf(2, 3, 4, 5)) {
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(3, 0) to 5, sq(3, 7) to 4))?.let {
            addMate2Diverse(qr, 10, it, ChessMove(sq(3, 0), sq(1, 0)), PuzzleDifficulty.HARD, "mate_in_2_q_r", false, useBlackFlip = (kc % 2 == 1))
        }
    }

    // 3. Hard Knight Forks (crowded board) — strictly capped at 12!
    var qnFlip = false
    for (fr in 2..4) for (fc in 2..5) {
        if (qn.size >= 12) break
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
                    if (nr !in 3..7 || nc !in 0..7 || qn.size >= 12) continue
                    val before = qn.size
                    val rCol = if (kCol <= 3) 7 else 0
                    val pieces = listOf(
                        sq(kRow, kCol) to -6, sq(qRow, qCol) to -5, sq(0, rCol) to -4, sq(nr, nc) to 2,
                        sq(7, if (kCol <= 3) 6 else 1) to 6, sq(6, if (kCol <= 3) 5 else 2) to 1,
                        sq(6, if (kCol <= 3) 6 else 1) to 1, sq(6, if (kCol <= 3) 7 else 0) to 1
                    )
                    buildState(pieces)?.let { addForkOrSkewer(qn, 12, it, ChessMove(sq(nr, nc), forkSq), sq(qRow, qCol), PuzzleDifficulty.HARD, "hard_knight_fork", 800, flipToBlack = qnFlip) }
                    if (qn.size > before) qnFlip = !qnFlip
                }
            }
        }
    }

    // 4. Queen + King zugzwang M2 — capped at 10
    for (kc in listOf(1, 2, 3, 4, 5, 6)) {
        val qStartCol = if (kc <= 3) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(3, qStartCol) to 5))?.let {
            addMate2Diverse(zug, 10, it, ChessMove(sq(3, qStartCol), sq(1, qStartCol)), PuzzleDifficulty.HARD, "mate_in_2_zugzwang", false, useBlackFlip = (kc % 2 == 0))
        }
    }
    for (kc in listOf(1, 2, 3, 4, 5, 6)) {
        val qCol = if (kc <= 3) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(4, qCol) to 5, sq(6, if (qCol == 0) 7 else 0) to 1))?.let {
            addMate2Diverse(zug, 10, it, ChessMove(sq(4, qCol), sq(1, qCol)), PuzzleDifficulty.HARD, "mate_in_2_zugzwang", false, useBlackFlip = (qCol == 7))
        }
    }

    // 5. Hard Bishop Skewers — capped at 10
    var bsFlip = false
    for (cfg in listOf(
        listOf("d6", "b8", "f4", "e3"), listOf("e6", "c8", "g4", "f3"), listOf("d5", "b7", "g2", "f1"),
        listOf("e5", "g7", "b2", "c1"), listOf("c5", "a7", "f2", "g3"), listOf("f5", "h7", "c2", "b3"),
        listOf("d7", "b5", "f3", "e2"), listOf("e7", "g5", "c3", "d2")
    )) {
        val kSq = ChessEngine.parseSquare(cfg[0])!!; val qSq = ChessEngine.parseSquare(cfg[1])!!
        val bTo = ChessEngine.parseSquare(cfg[2])!!; val bFrom = ChessEngine.parseSquare(cfg[3])!!
        val before = bSkew.size
        buildState(listOf(kSq to -6, qSq to -5, bFrom to 3, ChessEngine.parseSquare("g1")!! to 6, ChessEngine.parseSquare("f2")!! to 1, ChessEngine.parseSquare("g2")!! to 1, ChessEngine.parseSquare("h2")!! to 1, ChessEngine.parseSquare("a7")!! to -1, ChessEngine.parseSquare("h7")!! to -1))?.let {
            addForkOrSkewer(bSkew, 10, it, ChessMove(bFrom, bTo), qSq, PuzzleDifficulty.HARD, "hard_bishop_skewer", 800, flipToBlack = bsFlip)
        }
        if (bSkew.size > before) bsFlip = !bsFlip
    }

    // 6. Hard Queen Forks — capped at 10
    var qfFlip = false
    for (kr in 0..2) for (kc in 1..3) {
        val rCol = kc + 4; val qToC = kc + 2
        if (rCol !in 0..7 || qToC !in 0..7) continue
        val before = qFork.size
        buildState(listOf(sq(kr, kc) to -6, sq(kr + 2, rCol) to -4, sq(kr + 4, qToC) to 5, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 6) to 1, sq(6, 7) to 1))?.let {
            addForkOrSkewer(qFork, 10, it, ChessMove(sq(kr + 4, qToC), sq(kr, qToC)), sq(kr + 2, rCol), PuzzleDifficulty.HARD, "hard_queen_fork", 450, flipToBlack = qfFlip)
        }
        if (qFork.size > before) qfFlip = !qfFlip
    }

    // 7. Rook Battery M2 — capped at 8
    for (kc in listOf(6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
        for (d1 in listOf(2, 3, 4)) {
            val d2 = d1 - 2
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d2) to -4, sq(4, d1) to 4, sq(7, d1) to 4, sq(7, 6) to 6))?.let {
                addMate2Diverse(rookBat, 8, it, ChessMove(sq(4, d1), sq(0, d1)), PuzzleDifficulty.HARD, "mate_in_2_rook_battery", false, useBlackFlip = (d1 == 3))
            }
        }
    }

    // 8. Hard Rook Skewers — capped at 10
    var rsFlip = false
    for (rank in listOf(0, 1, 2, 3)) for (kc in listOf(2, 3, 4)) {
        val qc = kc + 3; val rFromR = rank + 3
        if (qc !in 0..7 || rFromR !in 0..7) continue
        val before = rSkew.size
        buildState(listOf(sq(rank, kc) to -6, sq(rank, qc) to -5, sq(rFromR, 0) to 4, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 6) to 1, sq(6, 7) to 1, sq(5, 0) to -1))?.let {
            addForkOrSkewer(rSkew, 10, it, ChessMove(sq(rFromR, 0), sq(rank, 0)), sq(rank, qc), PuzzleDifficulty.HARD, "hard_rook_skewer", 800, flipToBlack = rsFlip)
        }
        if (rSkew.size > before) rsFlip = !rsFlip
    }

    // 9. Deflection Mate-in-2 — capped at 10
    for (kc in listOf(1, 2, 3, 4, 5, 6)) {
        val rC = if (kc <= 3) 7 else 0; val qC = if (rC == 0) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(4, rC) to 4, sq(2, qC) to 5))?.let {
            addMate2Diverse(deflM2, 10, it, ChessMove(sq(4, rC), sq(1, rC)), PuzzleDifficulty.HARD, "deflection_mate2", false, useBlackFlip = (kc % 2 == 1))
        }
    }
    for (kc in listOf(1, 2, 3, 4, 5, 6)) {
        val qC = if (kc <= 3) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(2, kc) to 6, sq(3, qC) to 5))?.let {
            addMate2Diverse(deflM2, 10, it, ChessMove(sq(3, qC), sq(1, qC)), PuzzleDifficulty.HARD, "deflection_mate2", false, useBlackFlip = (kc % 2 == 0))
        }
    }

    // 10. Double-Check & Corner Mate-in-2 — capped at 10
    for (kc in listOf(2, 3, 4, 5)) {
        val rFile = if (kc <= 3) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(2, kc) to 2, sq(3, rFile) to 4, sq(2, if (rFile == 0) 7 else 0) to 4, sq(7, 6) to 6))?.let {
            addMate2Diverse(dblCheckM2, 10, it, ChessMove(sq(3, rFile), sq(1, rFile)), PuzzleDifficulty.HARD, "double_check_mate2", false, useBlackFlip = (kc % 2 == 1))
        }
    }

    // 11. Hard Bishop+Rook Skewers (crowded pawn structure) — capped at 10
    var hbrFlip = false
    for (kr in 1..4) for (kc in 2..5) {
        if (hardBishopRook.size >= 10) break
        val br = kr + 2; val bc = kc + 2; val rR = kr - 1; val rC = kc - 1
        if (br !in 0..7 || bc !in 0..7 || rR !in 0..7 || rC !in 0..7 || br + 1 > 7 || bc - 1 < 0) continue
        val before = hardBishopRook.size
        buildState(listOf(sq(kr, kc) to -6, sq(rR, rC) to -4, sq(br + 1, bc - 1) to 3, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 6) to 1, sq(6, 7) to 1, sq(1, 0) to -1, sq(2, 7) to -1))?.let {
            addForkOrSkewer(hardBishopRook, 10, it, ChessMove(sq(br + 1, bc - 1), sq(br, bc)), sq(rR, rC), PuzzleDifficulty.HARD, "hard_bishop_rook_skewer", 450, flipToBlack = hbrFlip)
        }
        if (hardBishopRook.size > before) hbrFlip = !hbrFlip
    }

    // 12. Hard Queen Skewers (crowded) — capped at 10
    var hqsFlip = false
    for (kr in 0..3) for (kc in 1..4) {
        if (hardQueenSkewer.size >= 10) break
        val rCol = kc + 3; val qToC = kc + 1
        if (rCol !in 0..7 || qToC !in 0..7 || kr + 4 > 7) continue
        val before = hardQueenSkewer.size
        buildState(listOf(sq(kr, kc) to -6, sq(kr + 2, rCol) to -4, sq(kr + 4, qToC) to 5, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 6) to 1, sq(6, 7) to 1, sq(1, 7) to -1))?.let {
            addForkOrSkewer(hardQueenSkewer, 10, it, ChessMove(sq(kr + 4, qToC), sq(kr, qToC)), sq(kr + 2, rCol), PuzzleDifficulty.HARD, "hard_queen_skewer", 450, flipToBlack = hqsFlip)
        }
        if (hardQueenSkewer.size > before) hqsFlip = !hqsFlip
    }

    // 13. Hard Rook File Skewers — capped at 10
    var hrfsFlip = false
    for (file in listOf(0, 1, 2, 4, 5, 6, 7)) for (kr in listOf(1, 2, 3)) {
        if (hardRookFileSkewer.size >= 10 || kr + 3 > 7) continue
        val before = hardRookFileSkewer.size
        buildState(listOf(sq(kr, file) to -6, sq(kr + 3, file) to -5, sq(0, (file + 3) % 8) to 4, sq(7, if (file >= 4) 1 else 6) to 6, sq(6, if (file >= 4) 1 else 6) to 1, sq(6, if (file >= 4) 2 else 5) to 1))?.let {
            addForkOrSkewer(hardRookFileSkewer, 10, it, ChessMove(sq(0, (file + 3) % 8), sq(0, file)), sq(kr + 3, file), PuzzleDifficulty.HARD, "hard_rook_file_skewer", 800, flipToBlack = hrfsFlip)
        }
        if (hardRookFileSkewer.size > before) hrfsFlip = !hrfsFlip
    }

    // 14. Hard Knight+Rook Forks (crowded) — capped at 10
    var hkrFlip = false
    for (fr in 2..5) for (fc in 1..6) {
        if (hardKnightRook.size >= 10) break
        val forkSq = sq(fr, fc)
        for ((kr, kc) in knightOffsets) {
            val kRow = fr + kr; val kCol = fc + kc
            if (kRow !in 0..5 || kCol !in 0..7) continue
            for ((rr, rc) in knightOffsets) {
                if (rr == kr && rc == kc) continue
                val rRow = fr + rr; val rCol = fc + rc
                if (rRow !in 0..6 || rCol !in 0..7) continue
                for ((sr, sc) in knightOffsets) {
                    val nr = fr + sr; val nc = fc + sc
                    if (nr !in 2..7 || nc !in 0..7 || hardKnightRook.size >= 10) continue
                    val before = hardKnightRook.size
                    buildState(listOf(sq(kRow, kCol) to -6, sq(rRow, rCol) to -4, sq(nr, nc) to 2, sq(7, 4) to 6, sq(6, 5) to 1, sq(6, 4) to 1, sq(1, 0) to -1))?.let {
                        addForkOrSkewer(hardKnightRook, 10, it, ChessMove(sq(nr, nc), forkSq), sq(rRow, rCol), PuzzleDifficulty.HARD, "hard_knight_rook_fork", 450, flipToBlack = hkrFlip)
                    }
                    if (hardKnightRook.size > before) hkrFlip = !hkrFlip
                }
            }
        }
    }

    val list = interleave(
        listOf(curated, qb, qr, qn, zug, bSkew, qFork, rookBat, rSkew, deflM2, dblCheckM2, hardBishopRook, hardQueenSkewer, hardRookFileSkewer, hardKnightRook),
        130
    ).toMutableList()
    if (list.size < 130) {
        list.addAll(buildHardExtras(130 - list.size))
    }
    return list
}

/**
 * The FINAL 100 puzzles (#401–#500): ALL BRILLIANT deep thinkers!
 * Heavy focus on engine-verified forced Mate-in-3 (5-ply!), 7-ply Windmills,
 * double-deflection sacrifices, smothered mate sacrifices, Bishop deflections,
 * Queen back-rank sacs, King decoys, Greek Gifts, Rook sacs & Clearance Knight sacs!
 */
internal fun PuzzleBuilder.buildBrilliantPuzzles(): List<PuzzleItem> {
    val curated = buildCuratedBrilliant()
    val mate3BackRank = mutableListOf<PuzzleItem>()
    val mate3Battery = mutableListOf<PuzzleItem>()
    val mate3Ladder = mutableListOf<PuzzleItem>()
    val windmill = mutableListOf<PuzzleItem>()
    val smothered = mutableListOf<PuzzleItem>()
    val bishopDeflect = mutableListOf<PuzzleItem>()
    val queenSac = mutableListOf<PuzzleItem>()
    val decoy = mutableListOf<PuzzleItem>()
    val greekGiftSac = mutableListOf<PuzzleItem>()
    val rookSac = mutableListOf<PuzzleItem>()
    val clearanceSac = mutableListOf<PuzzleItem>()
    val rookDeflectSac = mutableListOf<PuzzleItem>()
    val knightDeflectSac = mutableListOf<PuzzleItem>()
    val diagPhilidor = mutableListOf<PuzzleItem>()

    // 1. Engine-verified forced Mate-in-3 (5-ply!) — Back-rank double-sacrifice (Q+R+R vs R+R+B!)
    var m3brFlip = false
    for (kc in listOf(6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
        for (d1 in listOf(3, 4)) {
            // Double-blockade back rank forces 2 sacrifices -> mate on move 3 (5-ply!)
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d1 - 1) to -4, sq(0, d1 - 2) to -3, sq(3, d1) to 5, sq(6, d1) to 4, sq(7, d1) to 4, sq(7, 6) to 6))?.let { base ->
                val st = if (m3brFlip) flipColors(base) else base
                val mv = if (m3brFlip) ChessEngine.parseUci(flipUciRank(ChessMove(sq(3, d1), sq(0, d1)).toUci()))!! else ChessMove(sq(3, d1), sq(0, d1))
                val before = mate3BackRank.size
                tryAddMate3(mate3BackRank, 10, st, mv, PuzzleDifficulty.BRILLIANT, "brilliant_m3_double_sac", requireSac = true, maxSkeleton = 2, maxZone = 1)
                if (mate3BackRank.size > before) m3brFlip = !m3brFlip
            }
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -2, sq(0, d1 - 1) to -4, sq(0, d1 - 2) to -4, sq(3, d1) to 4, sq(6, d1) to 4, sq(7, d1) to 5, sq(7, 6) to 6))?.let { base ->
                val st = if (m3brFlip) flipColors(base) else base
                val mv = if (m3brFlip) ChessEngine.parseUci(flipUciRank(ChessMove(sq(3, d1), sq(0, d1)).toUci()))!! else ChessMove(sq(3, d1), sq(0, d1))
                val before = mate3BackRank.size
                tryAddMate3(mate3BackRank, 10, st, mv, PuzzleDifficulty.BRILLIANT, "brilliant_m3_double_sac", requireSac = true, maxSkeleton = 2, maxZone = 1)
                if (mate3BackRank.size > before) m3brFlip = !m3brFlip
            }
        }
    }

    // 2. Engine-verified forced Mate-in-3 (5-ply!) — Two-Rook / Queen-Rook forcing ladder with King pushed to edge!
    var m3ladFlip = false
    for (kc in listOf(2, 3, 4, 5)) {
        buildState(listOf(sq(0, kc) to -6, sq(3, kc) to 6, sq(3, 0) to 4, sq(4, 7) to 4))?.let { base ->
            val st = if (m3ladFlip) flipColors(base) else base
            val mv = if (m3ladFlip) ChessEngine.parseUci(flipUciRank(ChessMove(sq(3, 0), sq(2, 0)).toUci()))!! else ChessMove(sq(3, 0), sq(2, 0))
            val before = mate3Ladder.size
            tryAddMate3(mate3Ladder, 10, st, mv, PuzzleDifficulty.BRILLIANT, "brilliant_m3_ladder", requireSac = false, maxSkeleton = 2, maxZone = 1)
            if (mate3Ladder.size > before) m3ladFlip = !m3ladFlip
        }
    }
    for (kc in listOf(1, 2, 3, 4, 5, 6)) {
        val qC = if (kc <= 3) 7 else 0
        buildState(listOf(sq(1, kc) to -6, sq(3, kc) to 6, sq(3, qC) to 5))?.let { base ->
            val st = if (m3ladFlip) flipColors(base) else base
            val mv = if (m3ladFlip) ChessEngine.parseUci(flipUciRank(ChessMove(sq(3, qC), sq(2, qC)).toUci()))!! else ChessMove(sq(3, qC), sq(2, qC))
            val before = mate3Ladder.size
            tryAddMate3(mate3Ladder, 10, st, mv, PuzzleDifficulty.BRILLIANT, "brilliant_m3_ladder", requireSac = false, maxSkeleton = 2, maxZone = 1)
            if (mate3Ladder.size > before) m3ladFlip = !m3ladFlip
        }
    }

    // 3. Engine-verified forced Mate-in-3 (5-ply!) — Q+R+B/N mating net battery (distinct pawn shields!)
    var m3batFlip = false
    for (kc in listOf(6, 7)) for (d1 in listOf(2, 3, 4)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
        buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d1 - 1) to -4, sq(3, d1) to 4, sq(5, d1) to 4, sq(7, d1) to 5, sq(7, 6) to 6))?.let { base ->
            val st = if (m3batFlip) flipColors(base) else base
            val mv = if (m3batFlip) ChessEngine.parseUci(flipUciRank(ChessMove(sq(3, d1), sq(0, d1)).toUci()))!! else ChessMove(sq(3, d1), sq(0, d1))
            val before = mate3Battery.size
            tryAddMate3(mate3Battery, 10, st, mv, PuzzleDifficulty.BRILLIANT, "brilliant_m3_battery", requireSac = true, maxSkeleton = 2, maxZone = 1)
            if (mate3Battery.size > before) m3batFlip = !m3batFlip
        }
    }

    // 4. Classic 7-ply Windmills — tightly capped at 8, W & B!
    val windmillConfigs = listOf(
        listOf("e5", "c4", "d6", "g5", "p:f5") to false,
        listOf("g5", "c4", "d6", "e5", "p:f5") to true,
        listOf("d6", "c4", "e5", "g5", "p:f5") to false,
        listOf("e5", "c4", "d6", "h6", "p:g6") to true,
        listOf("e5", "c4", "d8", "g5", "p:f5") to false,
        listOf("g5", "c4", "d8", "e5", "p:f5") to true,
        listOf("d6", "b3", "e5", "h6", "p:g6") to false,
        listOf("g5", "a2", "d8", "h6", "p:f5") to true
    )
    for ((idx, pair) in windmillConfigs.withIndex()) {
        val (cfg, flip) = pair
        addWindmillVariant(windmill, 8, cfg[0], cfg[1], cfg[2], cfg[3], cfg.drop(4), wkSq = listOf("g1", "c1", "e1", "b1")[idx % 4], theme = "brilliant_windmill", flipToBlack = flip)
    }

    // 5. Philidor Smothered Mate Sacrifices — capped at 8
    for ((idx, cfg) in listOf(
        Pair("g2", 0), Pair("g5", 1), Pair("a2", 2), Pair("b3", 3), Pair("c4", 4), Pair("d5", 5), Pair("e6", 0), Pair("g3", 2)
    ).withIndex()) {
        val qIdx = ChessEngine.parseSquare(cfg.first) ?: continue
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, cfg.second) to -4, sq(2, 7) to 2, qIdx to 5, sq(7, 6) to 6, sq(6, 6) to 1, sq(6, 7) to 1))?.let {
            addMate2Diverse(smothered, 8, it, ChessMove(qIdx, sq(0, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_smothered_sac", true, useBlackFlip = (idx % 2 == 1))
        }
    }

    // 6. Bishop Deflection Queen Sacrifices — capped at 8
    var bdFlip = false
    for (kc in listOf(5, 6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
        for (dCol in listOf(2, 3, 4)) for (bRow in listOf(1, 2)) {
            val bCol = dCol - bRow
            if (bCol !in 0..7 || dCol >= kc) continue
            val before = bishopDeflect.size
            buildState(shield + listOf(sq(0, kc) to -6, sq(bRow, bCol) to -3, sq(4, dCol) to 5, sq(7, dCol) to 4, sq(7, 6) to 6))?.let {
                addMate2Diverse(bishopDeflect, 8, it, ChessMove(sq(4, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_bishop_deflect", true, useBlackFlip = bdFlip)
            }
            if (bishopDeflect.size > before) bdFlip = !bdFlip
        }
    }

    // 7. Queen Back-Rank Sacrifices — capped at 8
    var qsFlip = false
    for (kc in listOf(5, 6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
        for (d1 in listOf(2, 3, 4)) {
            val d2 = d1 - 2
            if (d2 < 0 || d1 >= kc) continue
            val before = queenSac.size
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d2) to -4, sq(4, d1) to 5, sq(7, d1) to 4, sq(7, 6) to 6))?.let {
                addMate2Diverse(queenSac, 8, it, ChessMove(sq(4, d1), sq(0, d1)), PuzzleDifficulty.BRILLIANT, "brilliant_queen_sac", true, useBlackFlip = qsFlip)
            }
            if (queenSac.size > before) qsFlip = !qsFlip
        }
    }

    // 8. King Decoy Queen Sacrifices — capped at 8
    for ((idx, cfg) in listOf(Pair("d5", 0), Pair("e6", 1), Pair("f5", 2), Pair("g6", 3), Pair("h5", 4), Pair("h4", 5), Pair("h3", 2), Pair("h2", 0)).withIndex()) {
        val qIdx = ChessEngine.parseSquare(cfg.first) ?: continue
        buildState(listOf(sq(0, 6) to -6, sq(0, 5) to -4, sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1, sq(3, 5) to 1, qIdx to 5, sq(7, cfg.second) to 4, sq(7, 6) to 6))?.let {
            addMate2Diverse(decoy, 8, it, ChessMove(qIdx, sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_king_decoy", true, useBlackFlip = (idx % 2 == 1))
        }
    }

    // 9. Greek Gift Bishop Sacrifices — capped at 8
    for ((idx, bStart) in listOf("d3", "e4", "c2", "b1").withIndex()) {
        val bIdx = ChessEngine.parseSquare(bStart) ?: continue
        buildState(listOf(sq(0, 6) to -6, sq(1, 6) to -1, sq(1, 7) to -1, bIdx to 3, sq(3, 7) to 5, sq(7, if (idx % 2 == 0) 7 else 5) to 4, sq(7, 6) to 6))?.let {
            addMate2Diverse(greekGiftSac, 8, it, ChessMove(bIdx, sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_greek_gift_sac", true, useBlackFlip = (idx % 2 == 1))
        }
    }
    for ((idx, qPos) in listOf("h3", "h5", "f3", "g4").withIndex()) {
        val qIdx = ChessEngine.parseSquare(qPos) ?: continue
        buildState(listOf(sq(0, 6) to -6, sq(1, 5) to -1, sq(1, 7) to -1, sq(4, 3) to 3, qIdx to 5, sq(7, 6) to 6, sq(6, 5) to 1))?.let {
            addMate2Diverse(greekGiftSac, 8, it, ChessMove(sq(4, 3), sq(1, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_greek_gift_sac", true, useBlackFlip = (idx % 2 == 0))
        }
    }

    // 10. Rook Sacrifices — capped at 8
    buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(3, 7) to 4, sq(4, 5) to 5, sq(2, 6) to 1, sq(7, 6) to 6))?.let {
        addMate2Diverse(rookSac, 8, it, ChessMove(sq(3, 7), sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_sac", true, useBlackFlip = false)
    }
    buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(4, 7) to 4, sq(4, 3) to 3, sq(2, 7) to 5, sq(7, 6) to 6))?.let {
        addMate2Diverse(rookSac, 8, it, ChessMove(sq(4, 7), sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_sac", true, useBlackFlip = true)
    }
    buildState(listOf(sq(1, 7) to -6, sq(1, 6) to -1, sq(1, 4) to 2, sq(4, 7) to 4, sq(4, 1) to 5, sq(7, 6) to 6))?.let {
        addMate2Diverse(rookSac, 8, it, ChessMove(sq(4, 7), sq(1, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_sac", true, useBlackFlip = false)
    }
    buildState(listOf(sq(0, 6) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(2, 5) to 2, sq(4, 7) to 4, sq(7, 7) to 4, sq(7, 6) to 6))?.let {
        addMate2Diverse(rookSac, 8, it, ChessMove(sq(4, 7), sq(0, 7)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_sac", true, useBlackFlip = true)
    }

    // 11. Clearance Knight Sacrifices — capped at 8
    for ((idx, qFile) in listOf(0, 1, 2, 3, 4).withIndex()) {
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(2, 4) to 2, sq(3, qFile) to 5, sq(7, 7) to 4, sq(7, 6) to 6))?.let {
            addMate2Diverse(clearanceSac, 8, it, ChessMove(sq(2, 4), sq(1, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_clearance_sac", true, useBlackFlip = (idx % 2 == 1))
        }
    }
    buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, 4) to -4, sq(4, 4) to 4, sq(2, 4) to 2, sq(7, 6) to 6))?.let {
        addMate2Diverse(clearanceSac, 8, it, ChessMove(sq(2, 4), sq(1, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_clearance_sac", true, useBlackFlip = false)
    }

    // 12. Knight Deflection Sacrifices — capped at 10
    for (kc in listOf(5, 6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
        for (dCol in listOf(1, 2, 3, 4)) for (qRow in listOf(2, 4, 5)) {
            if (dCol >= kc || dCol == 0) continue
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -2, sq(0, dCol - 1) to -4, sq(qRow, dCol) to 5, sq(7, dCol) to 4, sq(7, 6) to 6))?.let {
                addMate2Diverse(knightDeflectSac, 10, it, ChessMove(sq(qRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_knight_deflect_sac", true, useBlackFlip = ((dCol + qRow) % 2 == 1))
            }
        }
    }

    // 13. Rook Deflection Sacrifices — capped at 10
    for (kc in listOf(5, 6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
        for (dCol in listOf(1, 2, 3)) for (rRow in listOf(3, 5)) {
            if (dCol >= kc - 1) continue
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -3, sq(0, dCol + 1) to -4, sq(rRow, dCol) to 4, sq(7, dCol) to 5, sq(7, 6) to 6))?.let {
                addMate2Diverse(rookDeflectSac, 10, it, ChessMove(sq(rRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_rook_deflect_sac", true, useBlackFlip = ((dCol + rRow) % 2 == 0))
            }
        }
    }

    // 14. Diagonal Philidor Smothered Sacrifices — capped at 10
    for (rFile in 0..5) for (qPos in listOf("a2", "b3", "c4", "d5", "e6")) {
        val qIdx = ChessEngine.parseSquare(qPos) ?: continue
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, rFile) to -4, sq(2, 7) to 2, qIdx to 5, sq(7, 6) to 6, sq(6, 5) to 1))?.let {
            addMate2Diverse(diagPhilidor, 10, it, ChessMove(qIdx, sq(0, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_diag_philidor_sac", true, useBlackFlip = (rFile % 2 == 1))
        }
    }

    val extras = buildBrilliantExtras(100)
    val list = interleave(
        listOf(
            curated, mate3BackRank, mate3Ladder, mate3Battery, extras, windmill, smothered,
            bishopDeflect, queenSac, decoy, greekGiftSac, rookSac, clearanceSac,
            knightDeflectSac, rookDeflectSac, diagPhilidor
        ),
        100
    ).toMutableList()

    // Balanced Brilliant filler if needed (Q+B / Q+R sacrificial M2s, Q+N corners, alt windmills)
    if (list.size < 100) {
        // Alternate Queen sacrifice on 8th rank with bishop/knight blocker (diverse files & sides!)
        for (kc in listOf(5, 6, 7)) {
            val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
            for (dCol in listOf(1, 2, 3, 4)) {
                if (list.size >= 100 || dCol >= kc) continue
                buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -3, sq(0, dCol - 1) to -4, sq(4, dCol) to 5, sq(7, dCol) to 4, sq(7, 6) to 6))?.let {
                    addMate2Diverse(list, 100, it, ChessMove(sq(4, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_b_backrank_sac", true, useBlackFlip = (dCol % 2 == 1))
                }
            }
        }
        // Extra Queen+Knight smothered sacrifices on opposite corner (a8/a1!)
        for (rFile in 2..7) for (qPos in listOf("h2", "g3", "f4", "e5", "d6")) {
            if (list.size >= 100) break
            val qIdx = ChessEngine.parseSquare(qPos) ?: continue
            buildState(listOf(sq(0, 0) to -6, sq(1, 0) to -1, sq(1, 1) to -1, sq(0, rFile) to -4, sq(2, 0) to 2, qIdx to 5, sq(7, 1) to 6, sq(6, 1) to 1))?.let {
                addMate2Diverse(list, 100, it, ChessMove(qIdx, sq(0, 1)), PuzzleDifficulty.BRILLIANT, "brilliant_q_corner_sac", true, useBlackFlip = (rFile % 2 == 0))
            }
        }
        // Back-rank Rook sacrifice deflecting Queen or Rook (extra files/ranks)
        for (kc in listOf(5, 6, 7)) {
            val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
            for (dCol in listOf(1, 2, 3, 4)) for (rRow in listOf(3, 5)) {
                if (list.size >= 100 || dCol >= kc) continue
                buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -2, sq(0, dCol - 1) to -4, sq(rRow, dCol) to 4, sq(7, dCol) to 5, sq(7, 6) to 6))?.let {
                    addMate2Diverse(list, 100, it, ChessMove(sq(rRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_n_rook_sac", true, useBlackFlip = ((dCol + rRow) % 2 == 0))
                }
            }
        }
        // Forced M2 quiet sacrifice / Rook+Knight / Queen+Bishop edge traps
        for (kc in listOf(5, 6, 7)) {
            val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
            for (d1 in listOf(1, 2, 3, 4)) {
                if (list.size >= 100 || d1 >= kc) continue
                buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d1 - 1) to -2, sq(4, d1) to 5, sq(7, d1) to 4, sq(7, 6) to 6))?.let {
                    addMate2Diverse(list, 100, it, ChessMove(sq(4, d1), sq(0, d1)), PuzzleDifficulty.BRILLIANT, "brilliant_double_pin_sac", true, useBlackFlip = (d1 % 2 == 0))
                }
            }
        }
        // Extra Queen sac on g8/b8 defending opposite corner
        for (rFile in 0..5) for (qRow in 2..6) {
            if (list.size >= 100) break
            buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, rFile) to -4, sq(2, 7) to 2, sq(qRow, 6) to 5, sq(7, 6) to 6, sq(6, 5) to 1))?.let {
                addMate2Diverse(list, 100, it, ChessMove(sq(qRow, 6), sq(0, 6)), PuzzleDifficulty.BRILLIANT, "brilliant_philidor_corner", true, useBlackFlip = ((rFile + qRow) % 2 == 1))
            }
        }
        // Extra Queen deflection sacrificing against Rook + Bishop on 8th rank
        for (kc in listOf(5, 6, 7)) {
            val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
            for (dCol in listOf(1, 2, 3, 4)) for (qRow in listOf(2, 3, 5)) {
                if (list.size >= 100 || dCol >= kc) continue
                buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -4, sq(0, dCol - 1) to -3, sq(qRow, dCol) to 5, sq(7, dCol) to 4, sq(7, 6) to 6))?.let {
                    addMate2Diverse(list, 100, it, ChessMove(sq(qRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_rb_deflect_sac", true, useBlackFlip = ((dCol + qRow) % 2 == 1))
                }
            }
        }
        // Extra Greek Gift / Back-rank Q sac against h7/g7/f7 pawns
        for (kc in listOf(0, 1, 2)) {
            val shield = if (kc == 0) listOf(sq(1, 0) to -1, sq(1, 1) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1)
            for (dCol in listOf(4, 5, 6)) for (qRow in listOf(3, 5)) {
                if (list.size >= 100 || dCol <= kc) continue
                buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -4, sq(0, dCol + 1) to -2, sq(qRow, dCol) to 5, sq(7, dCol) to 4, sq(7, 1) to 6))?.let {
                    addMate2Diverse(list, 100, it, ChessMove(sq(qRow, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_queenside_sac", true, useBlackFlip = ((dCol + qRow) % 2 == 0))
                }
            }
        }
        // Alternate Windmills if any slot remains
        for (wk in listOf("c1", "f1", "d1")) for (cfg in listOf(
            listOf("e5", "c4", "h6", "d6", "p:g6"),
            listOf("g5", "b3", "d6", "h6", "p:f5")
        )) {
            if (list.size >= 100) break
            addWindmillVariant(list, 100, cfg[0], cfg[1], cfg[2], cfg[3], cfg.drop(4), wkSq = wk, theme = "brilliant_alt_windmill", flipToBlack = (wk == "f1"))
        }
    }
    return list
}
