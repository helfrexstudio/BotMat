package com.example.engine

import com.example.model.PuzzleDifficulty
import com.example.model.PuzzleItem
import kotlin.math.abs

/**
 * Extra genuinely distinct tactical & forced Mate-in-3 generators so every tier hits
 * its exact count (E=140, M=130, H=130, B=100 = 500) with zero repetitive clusters
 * and strong 5-ply Mate-in-3 depth in the final 100 Brilliant puzzles.
 */
internal fun PuzzleBuilder.buildEasyExtras(needed: Int): List<PuzzleItem> {
    if (needed <= 0) return emptyList()
    val bRookSkewer = mutableListOf<PuzzleItem>()
    val qDiagFork = mutableListOf<PuzzleItem>()
    val rDoubleM1 = mutableListOf<PuzzleItem>()
    val qBishopEdge = mutableListOf<PuzzleItem>()
    val nRookSkewer = mutableListOf<PuzzleItem>()

    // 1. Bishop skewers King + Rook (Easy)
    var f1 = false
    for (kr in 1..4) for (kc in 2..5) {
        if (bRookSkewer.size >= 10) break
        val br = kr + 2; val bc = kc + 2; val rR = kr - 1; val rC = kc - 1
        if (br !in 0..6 || bc !in 0..7 || rR !in 0..7 || rC !in 0..7) continue
        val before = bRookSkewer.size
        buildState(listOf(sq(kr, kc) to -6, sq(rR, rC) to -4, sq(br + 1, bc - 1) to 3, sq(7, 5) to 6, sq(6, 5) to 1))?.let {
            addForkOrSkewer(bRookSkewer, 10, it, ChessMove(sq(br + 1, bc - 1), sq(br, bc)), sq(rR, rC), PuzzleDifficulty.EASY, "bishop_rook_fork", 450, flipToBlack = f1)
        }
        if (bRookSkewer.size > before) f1 = !f1
    }

    // 2. Queen diagonal forks (King + Rook)
    var f2 = true
    for (kr in 0..3) for (kc in 2..5) {
        if (qDiagFork.size >= 10) break
        val qToR = kr + 2; val qToC = kc; val qFromR = kr + 4; val qFromC = kc + 2
        val rR = kr + 2; val rC = kc - 3
        if (qFromR !in 0..7 || qFromC !in 0..7 || rC !in 0..7) continue
        val before = qDiagFork.size
        buildState(listOf(sq(kr, kc) to -6, sq(rR, rC) to -4, sq(qFromR, qFromC) to 5, sq(7, 1) to 6, sq(6, 0) to 1))?.let {
            addForkOrSkewer(qDiagFork, 10, it, ChessMove(sq(qFromR, qFromC), sq(qToR, qToC)), sq(rR, rC), PuzzleDifficulty.EASY, "queen_diag_fork_easy", 450, flipToBlack = f2)
        }
        if (qDiagFork.size > before) f2 = !f2
    }

    // 3. Double-Rook edge mates on diverse files (a/b/g/h)
    for (kr in 1..6) for (side in listOf(0, 7)) {
        if (rDoubleM1.size >= 10) break
        val cutC = if (side == 0) 1 else 6
        val rFromR = if (kr <= 3) 7 else 0
        buildState(listOf(sq(kr, side) to -6, sq(0, cutC) to 4, sq(rFromR, side) to 4, sq(7, 4) to 6))?.let {
            addMate1Diverse(rDoubleM1, 10, it, ChessMove(sq(rFromR, side), sq(kr, side)), PuzzleDifficulty.EASY, "file_ladder_m1", useBlackFlip = (side == 7))
        }
    }

    // 4. Queen + Bishop edge mates on a-file / h-file
    for (kr in 2..5) {
        if (qBishopEdge.size >= 10) break
        buildState(listOf(sq(kr, 7) to -6, sq(kr - 1, 7) to -1, sq(kr + 1, 7) to -1, sq(kr + 2, 4) to 3, sq(kr, 2) to 5, sq(7, 1) to 6))?.let {
            if (kr + 2 <= 7) addMate1Diverse(qBishopEdge, 10, it, ChessMove(sq(kr, 2), sq(kr, 6)), PuzzleDifficulty.EASY, "edge_bq_m1", useBlackFlip = (kr % 2 == 1))
        }
        buildState(listOf(sq(kr, 0) to -6, sq(kr - 1, 0) to -1, sq(kr + 1, 0) to -1, sq(kr + 2, 3) to 3, sq(kr, 5) to 5, sq(7, 6) to 6))?.let {
            if (kr + 2 <= 7) addMate1Diverse(qBishopEdge, 10, it, ChessMove(sq(kr, 5), sq(kr, 1)), PuzzleDifficulty.EASY, "edge_bq_m1", useBlackFlip = (kr % 2 == 0))
        }
    }

    // 5. Rook skewers King + Rook on rank/file (Easy)
    var f5 = false
    for (rank in listOf(0, 1, 2, 3, 4)) for (kc in listOf(2, 3, 4)) {
        if (nRookSkewer.size >= 10) break
        val rc = kc + 2; val rFromR = rank + 2
        if (rc !in 0..7 || rFromR !in 0..7) continue
        val before = nRookSkewer.size
        buildState(listOf(sq(rank, kc) to -6, sq(rank, rc) to -4, sq(rFromR, 0) to 4, sq(7, 6) to 6, sq(6, 7) to 1))?.let {
            addForkOrSkewer(nRookSkewer, 10, it, ChessMove(sq(rFromR, 0), sq(rank, 0)), sq(rank, rc), PuzzleDifficulty.EASY, "rook_r_skewer_easy", 450, flipToBlack = f5)
        }
        if (nRookSkewer.size > before) f5 = !f5
    }

    // 6. Reverse-diagonal Bishop skewers King + Queen (Easy)
    val revBSkewer = mutableListOf<PuzzleItem>()
    var f6 = true
    for (kr in 1..4) for (kc in 2..5) {
        if (revBSkewer.size >= 10) break
        val br = kr + 2; val bc = kc - 2; val qR = kr - 1; val qC = kc + 1
        if (br !in 0..6 || bc !in 0..7 || qR !in 0..7 || qC !in 0..7 || bc + 1 > 7) continue
        val before = revBSkewer.size
        buildState(listOf(sq(kr, kc) to -6, sq(qR, qC) to -5, sq(br + 1, bc + 1) to 3, sq(7, 2) to 6, sq(6, 1) to 1))?.let {
            addForkOrSkewer(revBSkewer, 10, it, ChessMove(sq(br + 1, bc + 1), sq(br, bc)), sq(qR, qC), PuzzleDifficulty.EASY, "rev_b_skewer_easy", 800, flipToBlack = f6)
        }
        if (revBSkewer.size > before) f6 = !f6
    }

    // 7. Rook file skewers King + Rook (Easy)
    val rFileSkewer = mutableListOf<PuzzleItem>()
    var f7 = false
    for (file in listOf(0, 1, 2, 4, 5, 6, 7)) for (kr in listOf(1, 2, 3)) {
        if (rFileSkewer.size >= 10 || kr + 2 > 7) continue
        val before = rFileSkewer.size
        buildState(listOf(sq(kr, file) to -6, sq(kr + 2, file) to -4, sq(0, (file + 3) % 8) to 4, sq(7, if (file >= 4) 1 else 6) to 6))?.let {
            addForkOrSkewer(rFileSkewer, 10, it, ChessMove(sq(0, (file + 3) % 8), sq(0, file)), sq(kr + 2, file), PuzzleDifficulty.EASY, "rook_file_skewer_easy", 450, flipToBlack = f7)
        }
        if (rFileSkewer.size > before) f7 = !f7
    }

    // 8. Queen rank fork/skewer King + Queen/Rook (Easy)
    val qRankSkewer = mutableListOf<PuzzleItem>()
    var f8 = true
    for (kr in 0..3) for (kc in 1..4) {
        if (qRankSkewer.size >= 10) break
        val qFromR = kr + 2; val qFromC = kc + 3; val rR = kr; val rC = kc + 4
        if (qFromR !in 0..7 || qFromC !in 0..7 || rC !in 0..7) continue
        val before = qRankSkewer.size
        buildState(listOf(sq(kr, kc) to -6, sq(rR, rC) to -5, sq(qFromR, qFromC) to 5, sq(7, 2) to 6))?.let {
            addForkOrSkewer(qRankSkewer, 10, it, ChessMove(sq(qFromR, qFromC), sq(kr, kc + 2)), sq(rR, rC), PuzzleDifficulty.EASY, "queen_rank_skewer_easy", 800, flipToBlack = f8)
        }
        if (qRankSkewer.size > before) f8 = !f8
    }

    // 9. Rook skewers King + Queen (rank, Easy)
    val rQSkewer = mutableListOf<PuzzleItem>()
    var f9 = false
    for (rank in listOf(0, 1, 2, 3, 4)) for (kc in listOf(1, 2, 3)) {
        if (rQSkewer.size >= 10) break
        val qc = kc + 3; val rFromR = rank + 2
        if (qc !in 0..7 || rFromR !in 0..7) continue
        val before = rQSkewer.size
        buildState(listOf(sq(rank, kc) to -6, sq(rank, qc) to -5, sq(rFromR, 0) to 4, sq(7, 6) to 6))?.let {
            addForkOrSkewer(rQSkewer, 10, it, ChessMove(sq(rFromR, 0), sq(rank, 0)), sq(rank, qc), PuzzleDifficulty.EASY, "rook_q_skewer_easy", 800, flipToBlack = f9)
        }
        if (rQSkewer.size > before) f9 = !f9
    }

    return interleave(listOf(bRookSkewer, qDiagFork, rDoubleM1, qBishopEdge, nRookSkewer, revBSkewer, rFileSkewer, qRankSkewer, rQSkewer), needed)
}

internal fun PuzzleBuilder.buildMediumExtras(needed: Int): List<PuzzleItem> {
    if (needed <= 0) return emptyList()
    val rXray = mutableListOf<PuzzleItem>()
    val qXray = mutableListOf<PuzzleItem>()
    val rKnightNet = mutableListOf<PuzzleItem>()
    val bDoubleDiag = mutableListOf<PuzzleItem>()
    val nMidFork = mutableListOf<PuzzleItem>()

    // 1. Rook skewers King + Rook (Medium)
    var f1 = true
    for (rank in listOf(0, 1, 2, 3, 4)) for (kc in listOf(2, 3, 4)) {
        if (rXray.size >= 10) break
        val rc = kc + 2; val rFromR = rank + 2
        if (rc !in 0..7 || rFromR !in 0..7) continue
        val before = rXray.size
        buildState(listOf(sq(rank, kc) to -6, sq(rank, rc) to -4, sq(rFromR, 0) to 4, sq(7, 6) to 6, sq(6, 6) to 1, sq(6, 7) to 1))?.let {
            addForkOrSkewer(rXray, 10, it, ChessMove(sq(rFromR, 0), sq(rank, 0)), sq(rank, rc), PuzzleDifficulty.MEDIUM, "rook_x_ray_med", 450, flipToBlack = f1)
        }
        if (rXray.size > before) f1 = !f1
    }

    // 2. Queen x-ray fork (King + Queen)
    var f2 = false
    for (kr in 0..3) for (kc in 1..4) {
        if (qXray.size >= 10) break
        val qFromR = kr + 2; val qFromC = kc + 3; val rR = kr; val rC = kc + 4
        if (qFromR !in 0..7 || qFromC !in 0..7 || rC !in 0..7) continue
        val before = qXray.size
        buildState(listOf(sq(kr, kc) to -6, sq(rR, rC) to -5, sq(qFromR, qFromC) to 5, sq(7, 2) to 6, sq(6, 2) to 1, sq(6, 3) to 1))?.let {
            addForkOrSkewer(qXray, 10, it, ChessMove(sq(qFromR, qFromC), sq(kr, kc + 2)), sq(rR, rC), PuzzleDifficulty.MEDIUM, "queen_x_ray_med", 800, flipToBlack = f2)
        }
        if (qXray.size > before) f2 = !f2
    }

    // 3. Rook + Knight edge mating net
    for (kr in 1..6) for (side in listOf(0, 7)) {
        if (rKnightNet.size >= 10) break
        val nc = if (side == 0) 2 else 5
        val rFromR = if (kr <= 3) 7 else 0
        buildState(listOf(sq(kr, side) to -6, sq(kr, nc) to 2, sq(rFromR, side) to 4, sq(7, 4) to 6, sq(6, 4) to 1))?.let {
            addMate1Diverse(rKnightNet, 10, it, ChessMove(sq(rFromR, side), sq(kr, side)), PuzzleDifficulty.MEDIUM, "rook_knight_edge", useBlackFlip = (side == 0))
        }
    }

    // 4. Bishop skewers King + Queen along reverse diagonal
    var f4 = false
    for (kr in 1..4) for (kc in 2..5) {
        if (bDoubleDiag.size >= 10) break
        val br = kr + 2; val bc = kc - 2; val qR = kr - 1; val qC = kc + 1
        if (br !in 0..6 || bc !in 0..7 || qR !in 0..7 || qC !in 0..7 || bc + 1 > 7) continue
        val before = bDoubleDiag.size
        buildState(listOf(sq(kr, kc) to -6, sq(qR, qC) to -5, sq(br + 1, bc + 1) to 3, sq(7, 2) to 6, sq(6, 2) to 1, sq(6, 1) to 1))?.let {
            addForkOrSkewer(bDoubleDiag, 10, it, ChessMove(sq(br + 1, bc + 1), sq(br, bc)), sq(qR, qC), PuzzleDifficulty.MEDIUM, "rev_bishop_skewer", 800, flipToBlack = f4)
        }
        if (bDoubleDiag.size > before) f4 = !f4
    }

    // 5. Knight Fork winning Queen (reverse board orientation + center pawns)
    var f5 = true
    for (fr in 2..5) for (fc in 1..6) {
        if (nMidFork.size >= 10) break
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
                    if (nr !in 2..7 || nc !in 0..7 || nMidFork.size >= 10) continue
                    val before = nMidFork.size
                    buildState(listOf(sq(kRow, kCol) to -6, sq(qRow, qCol) to -5, sq(nr, nc) to 2, sq(7, 3) to 6, sq(4, 3) to 1, sq(3, 4) to -1))?.let {
                        addForkOrSkewer(nMidFork, 10, it, ChessMove(sq(nr, nc), forkSq), sq(qRow, qCol), PuzzleDifficulty.MEDIUM, "center_knight_fork", 800, flipToBlack = f5)
                    }
                    if (nMidFork.size > before) f5 = !f5
                }
            }
        }
    }

    return interleave(listOf(rXray, qXray, rKnightNet, bDoubleDiag, nMidFork), needed)
}

internal fun PuzzleBuilder.buildHardExtras(needed: Int): List<PuzzleItem> {
    if (needed <= 0) return emptyList()
    val doubleRookBox = mutableListOf<PuzzleItem>()
    val hardRookR = mutableListOf<PuzzleItem>()
    val hardRevBishop = mutableListOf<PuzzleItem>()
    val hardQueenXray = mutableListOf<PuzzleItem>()
    val hardEdgeZug = mutableListOf<PuzzleItem>()

    // 1. Two-Rook file ladder forced M2 (on a/b & g/h files!)
    for (kr in 1..6) for (side in listOf(0, 7)) {
        if (doubleRookBox.size >= 10) break
        val r1C = if (side == 0) 2 else 5
        val r2C = if (side == 0) 3 else 4
        buildState(listOf(sq(kr, side) to -6, sq(kr, if (side == 0) 2 else 5) to 6, sq(0, r1C) to 4, sq(7, r2C) to 4))?.let {
            addMate2Diverse(doubleRookBox, 10, it, ChessMove(sq(0, r1C), sq(0, if (side == 0) 1 else 6)), PuzzleDifficulty.HARD, "mate_in_2_file_ladder", false, useBlackFlip = (kr % 2 == 1))
        }
    }

    // 2. Hard Rook skewers King + Rook (crowded pawns)
    var f2 = false
    for (rank in listOf(0, 1, 2, 3, 4)) for (kc in listOf(2, 3, 4)) {
        if (hardRookR.size >= 10) break
        val rc = kc + 2; val rFromR = rank + 2
        if (rc !in 0..7 || rFromR !in 0..7) continue
        val before = hardRookR.size
        buildState(listOf(sq(rank, kc) to -6, sq(rank, rc) to -4, sq(rFromR, 0) to 4, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 6) to 1, sq(6, 7) to 1, sq(5, 0) to -1))?.let {
            addForkOrSkewer(hardRookR, 10, it, ChessMove(sq(rFromR, 0), sq(rank, 0)), sq(rank, rc), PuzzleDifficulty.HARD, "hard_rook_r_skewer", 450, flipToBlack = f2)
        }
        if (hardRookR.size > before) f2 = !f2
    }

    // 3. Hard Reverse-Diagonal Bishop Skewer (King + Queen)
    var f3 = true
    for (kr in 1..4) for (kc in 2..5) {
        if (hardRevBishop.size >= 10) break
        val br = kr + 2; val bc = kc - 2; val qR = kr - 1; val qC = kc + 1
        if (br !in 0..6 || bc !in 0..7 || qR !in 0..7 || qC !in 0..7 || bc + 1 > 7) continue
        val before = hardRevBishop.size
        buildState(listOf(sq(kr, kc) to -6, sq(qR, qC) to -5, sq(br + 1, bc + 1) to 3, sq(7, 2) to 6, sq(6, 1) to 1, sq(6, 2) to 1, sq(6, 3) to 1, sq(1, 7) to -1))?.let {
            addForkOrSkewer(hardRevBishop, 10, it, ChessMove(sq(br + 1, bc + 1), sq(br, bc)), sq(qR, qC), PuzzleDifficulty.HARD, "hard_rev_bishop_skewer", 800, flipToBlack = f3)
        }
        if (hardRevBishop.size > before) f3 = !f3
    }

    // 4. Hard Queen x-ray skewer (King + Queen, crowded)
    var f4 = false
    for (kr in 0..3) for (kc in 1..4) {
        if (hardQueenXray.size >= 10) break
        val qFromR = kr + 2; val qFromC = kc + 3; val rR = kr; val rC = kc + 4
        if (qFromR !in 0..7 || qFromC !in 0..7 || rC !in 0..7) continue
        val before = hardQueenXray.size
        buildState(listOf(sq(kr, kc) to -6, sq(rR, rC) to -5, sq(qFromR, qFromC) to 5, sq(7, 2) to 6, sq(6, 1) to 1, sq(6, 2) to 1, sq(1, 0) to -1))?.let {
            addForkOrSkewer(hardQueenXray, 10, it, ChessMove(sq(qFromR, qFromC), sq(kr, kc + 2)), sq(rR, rC), PuzzleDifficulty.HARD, "hard_queen_x_ray", 800, flipToBlack = f4)
        }
        if (hardQueenXray.size > before) f4 = !f4
    }

    // 5. Hard Queen + King file zugzwang M2 (a-file & h-file!)
    for (kr in 1..6) for (side in listOf(0, 7)) {
        if (hardEdgeZug.size >= 10) break
        val qR = if (kr <= 3) 7 else 0
        val kCol = if (side == 0) 2 else 5
        buildState(listOf(sq(kr, side) to -6, sq(kr, kCol) to 6, sq(qR, 3) to 5))?.let {
            addMate2Diverse(hardEdgeZug, 10, it, ChessMove(sq(qR, 3), sq(qR, if (side == 0) 1 else 6)), PuzzleDifficulty.HARD, "edge_zugzwang_m2", false, useBlackFlip = (side == 7))
        }
    }

    // 6. Hard Bishop skewers King + Rook (reverse diagonal)
    val revBR = mutableListOf<PuzzleItem>()
    var f6 = false
    for (kr in 1..4) for (kc in 2..5) {
        if (revBR.size >= 10) break
        val br = kr + 2; val bc = kc - 2; val rR = kr - 1; val rC = kc + 1
        if (br !in 0..6 || bc !in 0..7 || rR !in 0..7 || rC !in 0..7 || bc + 1 > 7) continue
        val before = revBR.size
        buildState(listOf(sq(kr, kc) to -6, sq(rR, rC) to -4, sq(br + 1, bc + 1) to 3, sq(7, 1) to 6, sq(6, 1) to 1, sq(6, 2) to 1, sq(1, 7) to -1))?.let {
            addForkOrSkewer(revBR, 10, it, ChessMove(sq(br + 1, bc + 1), sq(br, bc)), sq(rR, rC), PuzzleDifficulty.HARD, "hard_rev_b_rook", 450, flipToBlack = f6)
        }
        if (revBR.size > before) f6 = !f6
    }

    return interleave(listOf(doubleRookBox, hardRookR, hardRevBishop, hardQueenXray, hardEdgeZug, revBR), needed)
}

/**
 * Extra deep BRILLIANT forced Mate-in-3 (5-ply!) & sacrificial M2 puzzles so the final 100
 * (#401–#500) contain 20+ genuine 5-ply forced Mate-in-3s + varied sacrifices across both flanks!
 */
internal fun PuzzleBuilder.buildBrilliantExtras(needed: Int): List<PuzzleItem> {
    if (needed <= 0) return emptyList()
    val m3Double = mutableListOf<PuzzleItem>()
    val m3Triple = mutableListOf<PuzzleItem>()
    val m3Queenside = mutableListOf<PuzzleItem>()
    val qSacM2 = mutableListOf<PuzzleItem>()
    val rSacM2 = mutableListOf<PuzzleItem>()
    val qSideSac = mutableListOf<PuzzleItem>()

    // 1. Verified 5-ply forced M3 — Double back-rank sacrifice (varied king squares & defenders, W & B!)
    var f1 = false
    for (kc in listOf(5, 6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
        for (d1 in listOf(2, 3, 4)) {
            if (d1 >= kc || d1 - 2 < 0) continue
            // Q + R + R vs R + R + B
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d1 - 1) to -3, sq(0, d1 - 2) to -4, sq(3, d1) to 5, sq(6, d1) to 4, sq(7, d1) to 4, sq(7, 6) to 6))?.let { base ->
                val st = if (f1) flipColors(base) else base
                val mv = if (f1) ChessEngine.parseUci(flipUciRank(ChessMove(sq(3, d1), sq(0, d1)).toUci()))!! else ChessMove(sq(3, d1), sq(0, d1))
                val before = m3Double.size
                tryAddMate3(m3Double, 10, st, mv, PuzzleDifficulty.BRILLIANT, "brilliant_m3_double_b", requireSac = true, maxSkeleton = 2, maxZone = 1)
                if (m3Double.size > before) f1 = !f1
            }
            // R + R + Q vs N + R + R
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -2, sq(0, d1 - 1) to -4, sq(0, d1 - 2) to -4, sq(3, d1) to 4, sq(5, d1) to 4, sq(7, d1) to 5, sq(7, 6) to 6))?.let { base ->
                val st = if (f1) flipColors(base) else base
                val mv = if (f1) ChessEngine.parseUci(flipUciRank(ChessMove(sq(3, d1), sq(0, d1)).toUci()))!! else ChessMove(sq(3, d1), sq(0, d1))
                val before = m3Double.size
                tryAddMate3(m3Double, 10, st, mv, PuzzleDifficulty.BRILLIANT, "brilliant_m3_double_n", requireSac = true, maxSkeleton = 2, maxZone = 1)
                if (m3Double.size > before) f1 = !f1
            }
        }
    }

    // 2. Verified 5-ply forced M3 — Queenside double-sacrifice (`Kc8/Kb8/Ka8` + flips!)
    var f2 = true
    for (kc in listOf(0, 1, 2)) {
        val shield = if (kc == 0) listOf(sq(1, 0) to -1, sq(1, 1) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1)
        for (d1 in listOf(3, 4, 5)) {
            if (d1 <= kc || d1 + 2 > 7) continue
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d1 + 1) to -4, sq(0, d1 + 2) to -3, sq(3, d1) to 5, sq(6, d1) to 4, sq(7, d1) to 4, sq(7, 1) to 6))?.let { base ->
                val st = if (f2) flipColors(base) else base
                val mv = if (f2) ChessEngine.parseUci(flipUciRank(ChessMove(sq(3, d1), sq(0, d1)).toUci()))!! else ChessMove(sq(3, d1), sq(0, d1))
                val before = m3Queenside.size
                tryAddMate3(m3Queenside, 10, st, mv, PuzzleDifficulty.BRILLIANT, "brilliant_m3_qside", requireSac = true, maxSkeleton = 2, maxZone = 1)
                if (m3Queenside.size > before) f2 = !f2
            }
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -2, sq(0, d1 + 1) to -4, sq(0, d1 + 2) to -4, sq(3, d1) to 4, sq(5, d1) to 4, sq(7, d1) to 5, sq(7, 1) to 6))?.let { base ->
                val st = if (f2) flipColors(base) else base
                val mv = if (f2) ChessEngine.parseUci(flipUciRank(ChessMove(sq(3, d1), sq(0, d1)).toUci()))!! else ChessMove(sq(3, d1), sq(0, d1))
                val before = m3Queenside.size
                tryAddMate3(m3Queenside, 10, st, mv, PuzzleDifficulty.BRILLIANT, "brilliant_m3_qside", requireSac = true, maxSkeleton = 2, maxZone = 1)
                if (m3Queenside.size > before) f2 = !f2
            }
        }
    }

    // 3. Verified 5-ply forced M3 — Queen + Rook + Rook vs double-rook back rank with open escape blocked by pawn/bishop
    var f3 = false
    for (kc in listOf(6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, 5) to -1, sq(1, 6) to -1, sq(1, 7) to -1)
        for (d1 in listOf(2, 3, 4)) {
            if (d1 - 1 < 0 || d1 + 1 >= kc) continue
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, d1) to -4, sq(0, d1 + 1) to -4, sq(0, d1 - 1) to -2, sq(3, d1) to 5, sq(5, d1) to 4, sq(7, d1) to 4, sq(7, 6) to 6))?.let { base ->
                val st = if (f3) flipColors(base) else base
                val mv = if (f3) ChessEngine.parseUci(flipUciRank(ChessMove(sq(3, d1), sq(0, d1)).toUci()))!! else ChessMove(sq(3, d1), sq(0, d1))
                val before = m3Triple.size
                tryAddMate3(m3Triple, 10, st, mv, PuzzleDifficulty.BRILLIANT, "brilliant_m3_triple", requireSac = true, maxSkeleton = 2, maxZone = 1)
                if (m3Triple.size > before) f3 = !f3
            }
        }
    }

    // 4. Queenside Queen Back-Rank Deflection M2 sacrifices (a8/b8/c8 & flips)
    for (kc in listOf(0, 1, 2)) {
        val shield = if (kc == 0) listOf(sq(1, 0) to -1, sq(1, 1) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1)
        for (dCol in listOf(3, 4, 5, 6)) {
            if (dCol <= kc || dCol + 1 > 7) continue
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -4, sq(0, dCol + 1) to -3, sq(4, dCol) to 5, sq(7, dCol) to 4, sq(7, 1) to 6))?.let {
                addMate2Diverse(qSideSac, 10, it, ChessMove(sq(4, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_qside_sac", true, useBlackFlip = (dCol % 2 == 1))
            }
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -3, sq(0, dCol + 1) to -4, sq(4, dCol) to 5, sq(7, dCol) to 4, sq(7, 1) to 6))?.let {
                addMate2Diverse(qSideSac, 10, it, ChessMove(sq(4, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_qside_sac", true, useBlackFlip = (dCol % 2 == 0))
            }
        }
    }

    // 5. Queenside Rook Deflection M2 sacrifices
    for (kc in listOf(0, 1, 2)) {
        val shield = if (kc == 0) listOf(sq(1, 0) to -1, sq(1, 1) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1)
        for (dCol in listOf(3, 4, 5, 6)) {
            if (dCol <= kc || dCol + 1 > 7) continue
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -2, sq(0, dCol + 1) to -4, sq(3, dCol) to 4, sq(7, dCol) to 5, sq(7, 1) to 6))?.let {
                addMate2Diverse(rSacM2, 10, it, ChessMove(sq(3, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_qside_rook_sac", true, useBlackFlip = (dCol % 2 == 0))
            }
        }
    }

    // 6. Opposite-flank Queen back-rank sacrifices with Bishop blocker (Kingside)
    for (kc in listOf(5, 6, 7)) {
        val shield = if (kc == 7) listOf(sq(1, 6) to -1, sq(1, 7) to -1) else listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, (kc + 1).coerceAtMost(7)) to -1)
        for (dCol in listOf(1, 2, 3, 4)) {
            if (dCol >= kc || dCol - 1 < 0) continue
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -4, sq(0, dCol - 1) to -3, sq(4, dCol) to 5, sq(7, dCol) to 4, sq(7, 6) to 6))?.let {
                addMate2Diverse(qSacM2, 10, it, ChessMove(sq(4, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_rb_deflect_sac", true, useBlackFlip = (dCol % 2 == 1))
            }
            buildState(shield + listOf(sq(0, kc) to -6, sq(0, dCol) to -4, sq(0, dCol - 1) to -2, sq(4, dCol) to 5, sq(7, dCol) to 4, sq(7, 6) to 6))?.let {
                addMate2Diverse(qSacM2, 10, it, ChessMove(sq(4, dCol), sq(0, dCol)), PuzzleDifficulty.BRILLIANT, "brilliant_double_pin_sac", true, useBlackFlip = (dCol % 2 == 0))
            }
        }
    }

    return interleave(listOf(m3Double, m3Queenside, m3Triple, qSideSac, rSacM2, qSacM2), needed)
}
