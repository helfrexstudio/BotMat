package com.example.engine

import com.example.model.PuzzleDifficulty
import com.example.model.PuzzleItem
import kotlin.math.abs

internal fun PuzzleBuilder.buildEasyPuzzles(): List<PuzzleItem> {
    val curated = buildCuratedEasy()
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
    val rookCorner = mutableListOf<PuzzleItem>()
    val knightRookFork = mutableListOf<PuzzleItem>()
    val bishopRook = mutableListOf<PuzzleItem>()

    // 1. Knight Forks (King + Queen) — capped at 10, mixed W/B
    var kfFlip = false
    for (fr in 2..5) for (fc in 2..5) {
        if (knightForks.size >= 10) break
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
                    if (nr !in 2..7 || nc !in 0..7 || knightForks.size >= 10) continue
                    val before = knightForks.size
                    val pieces = listOf(sq(kRow, kCol) to -6, sq(qRow, qCol) to -5, sq(nr, nc) to 2, sq(7, 4) to 6, sq(6, 6) to 1, sq(1, if (kCol <= 3) 6 else 1) to -1)
                    buildState(pieces)?.let {
                        addForkOrSkewer(knightForks, 10, it, ChessMove(sq(nr, nc), forkSq), sq(qRow, qCol), PuzzleDifficulty.EASY, "knight_fork", 800, flipToBlack = kfFlip)
                    }
                    if (knightForks.size > before) kfFlip = !kfFlip
                }
            }
        }
    }

    // 2. Bishop Skewers — capped at 10, mixed W/B
    var bsFlip = false
    for (cfg in listOf(
        listOf("d6", "b8", "f4", "e3"), listOf("e6", "c8", "g4", "f3"), listOf("d5", "b7", "g2", "f1"),
        listOf("e5", "g7", "b2", "c1"), listOf("c5", "a7", "f2", "g3"), listOf("f5", "h7", "c2", "b3"),
        listOf("c6", "a8", "e4", "d3"), listOf("f6", "h8", "d4", "e3")
    )) {
        val before = bishopSkewers.size
        buildState(listOf(ChessEngine.parseSquare(cfg[0])!! to -6, ChessEngine.parseSquare(cfg[1])!! to -5, ChessEngine.parseSquare(cfg[3])!! to 3, ChessEngine.parseSquare("g1")!! to 6, ChessEngine.parseSquare("f2")!! to 1, ChessEngine.parseSquare("h2")!! to 1))?.let {
            addForkOrSkewer(bishopSkewers, 10, it, ChessMove(ChessEngine.parseSquare(cfg[3])!!, ChessEngine.parseSquare(cfg[2])!!), ChessEngine.parseSquare(cfg[1])!!, PuzzleDifficulty.EASY, "bishop_skewer", 800, flipToBlack = bsFlip)
        }
        if (bishopSkewers.size > before) bsFlip = !bsFlip
    }
    for (kr in 0..2) for (kc in 1..4) {
        if (bishopSkewers.size >= 10) break
        val br = kr + 2; val bc = kc + 2; val qR = kr - 2; val qC = kc - 2
        val bStartR = br + 1; val bStartC = bc - 1
        if (qR in 0..7 && qC in 0..7 && br in 0..7 && bc in 0..7 && bStartR in 0..7 && bStartC in 0..7) {
            val before = bishopSkewers.size
            buildState(listOf(sq(kr, kc) to -6, sq(qR, qC) to -5, sq(bStartR, bStartC) to 3, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 7) to 1))?.let {
                addForkOrSkewer(bishopSkewers, 10, it, ChessMove(sq(bStartR, bStartC), sq(br, bc)), sq(qR, qC), PuzzleDifficulty.EASY, "bishop_skewer", 800, flipToBlack = bsFlip)
            }
            if (bishopSkewers.size > before) bsFlip = !bsFlip
        }
    }

    // 3. Queen Forks (King + Rook) — capped at 10, mixed W/B
    var qfFlip = false
    for (kr in 0..2) for (kc in 1..3) {
        if (queenForks.size >= 10) break
        val rCol = kc + 4; val qToC = kc + 2; val qFromR = kr + 3
        if (rCol !in 0..7 || qToC !in 0..7 || qFromR !in 0..7) continue
        val before = queenForks.size
        buildState(listOf(sq(kr, kc) to -6, sq(kr + 2, rCol) to -4, sq(qFromR, qToC) to 5, sq(7, 6) to 6, sq(6, 6) to 1))?.let {
            addForkOrSkewer(queenForks, 10, it, ChessMove(sq(qFromR, qToC), sq(kr, qToC)), sq(kr + 2, rCol), PuzzleDifficulty.EASY, "queen_fork", 450, flipToBlack = qfFlip)
        }
        if (queenForks.size > before) qfFlip = !qfFlip
    }

    // 4. Corner Knight+Rook Mates — capped at 8
    for ((idx, cfg) in listOf(
        Triple(0, 0, false), Triple(0, 7, false), Triple(0, 0, true), Triple(0, 7, true),
        Triple(0, 1, false), Triple(0, 6, true), Triple(0, 2, false), Triple(0, 5, true)
    ).withIndex()) {
        val (kr, kc, flip) = cfg
        val nc = if (kc <= 3) kc + 2 else kc - 2
        val rc = if (kc == 0) 1 else if (kc == 7) 6 else if (kc <= 3) kc - 1 else kc + 1
        if (nc !in 0..7 || rc !in 0..7) continue
        val rStart = 2 + (idx % 4)
        buildState(listOf(sq(kr, kc) to -6, sq(kr + 2, nc) to 2, sq(rStart, rc) to 4, sq(7, if (kc <= 3) 4 else 2) to 6))?.let {
            addMate1Diverse(knightMates, 8, it, ChessMove(sq(rStart, rc), sq(kr, rc)), PuzzleDifficulty.EASY, "knight_mate", useBlackFlip = flip)
        }
    }

    // 5. Anastasia's Mate — capped at 8
    var anFlip = false
    for (kRow in 1..4) {
        val before = anastasia.size
        val rRow = kRow + 2
        if (rRow > 7) continue
        buildState(listOf(sq(kRow, 7) to -6, sq(kRow, 6) to -1, sq(kRow, 4) to 2, sq(rRow, 1 + (kRow % 4)) to 4, sq(7, 4) to 6))?.let {
            addMate1Diverse(anastasia, 8, it, ChessMove(sq(rRow, 1 + (kRow % 4)), sq(rRow, 7)), PuzzleDifficulty.EASY, "anastasia_mate", useBlackFlip = anFlip)
        }
        if (anastasia.size > before) anFlip = !anFlip
    }
    for (kRow in 1..4) {
        val before = anastasia.size
        val rRow = kRow + 2
        if (rRow > 7) continue
        buildState(listOf(sq(kRow, 0) to -6, sq(kRow, 1) to -1, sq(kRow, 3) to 2, sq(rRow, 6 - (kRow % 3)) to 4, sq(7, 4) to 6))?.let {
            addMate1Diverse(anastasia, 8, it, ChessMove(sq(rRow, 6 - (kRow % 3)), sq(rRow, 0)), PuzzleDifficulty.EASY, "anastasia_mate", useBlackFlip = anFlip)
        }
        if (anastasia.size > before) anFlip = !anFlip
    }

    // 6. Bishop + Queen diagonal mates — capped at 8
    var bqFlip = false
    for (kc in listOf(2, 3, 4, 5, 7)) {
        val before = bqMates.size
        if (kc == 7) {
            buildState(listOf(sq(0, 7) to -6, sq(0, 6) to -4, sq(1, 7) to -1, sq(3, 4) to 3, sq(1, 2) to 5, sq(7, 6) to 6))?.let {
                addMate1Diverse(bqMates, 8, it, ChessMove(sq(1, 2), sq(1, 6)), PuzzleDifficulty.EASY, "bishop_queen_mate", useBlackFlip = bqFlip)
            }
        } else {
            buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(3, kc - 2) to 3, sq(1, 7) to 5, sq(7, 4) to 6))?.let {
                addMate1Diverse(bqMates, 8, it, ChessMove(sq(1, 7), sq(1, kc)), PuzzleDifficulty.EASY, "bishop_queen_mate", useBlackFlip = bqFlip)
            }
        }
        if (bqMates.size > before) bqFlip = !bqFlip
    }
    for (kc in listOf(0, 2, 3, 4, 5)) {
        val before = bqMates.size
        if (kc == 0) {
            buildState(listOf(sq(0, 0) to -6, sq(0, 1) to -4, sq(1, 0) to -1, sq(3, 3) to 3, sq(1, 5) to 5, sq(7, 2) to 6))?.let {
                addMate1Diverse(bqMates, 8, it, ChessMove(sq(1, 5), sq(1, 1)), PuzzleDifficulty.EASY, "bishop_queen_mate", useBlackFlip = true)
            }
        } else if (kc + 2 <= 7) {
            buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(3, kc + 2) to 3, sq(1, 0) to 5, sq(7, 4) to 6))?.let {
                addMate1Diverse(bqMates, 8, it, ChessMove(sq(1, 0), sq(1, kc)), PuzzleDifficulty.EASY, "bishop_queen_mate", useBlackFlip = bqFlip)
            }
        }
        if (bqMates.size > before) bqFlip = !bqFlip
    }

    // 7. Dovetail / Kiss mates — capped at 8
    for (kc in 0..7) {
        val qc = if (kc <= 5) kc + 2 else kc - 2
        buildState(listOf(sq(0, kc) to -6, sq(2, kc) to 6, sq(3 + (kc % 2), qc) to 5))?.let {
            addMate1Diverse(dovetail, 8, it, ChessMove(sq(3 + (kc % 2), qc), sq(1, kc)), PuzzleDifficulty.EASY, "dovetail_mate", useBlackFlip = (kc % 2 == 1))
        }
    }

    // 8. Back-Rank mates — capped at 6
    for (kc in listOf(1, 2, 4, 5, 6)) {
        val rc = if (kc <= 4) kc + 2 else kc - 2
        val shield = listOf(sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1)
        buildState(shield + listOf(sq(0, kc) to -6, sq(4, rc) to 4, sq(7, 6) to 6, sq(6, 6) to 1))?.let {
            addMate1Diverse(backRank, 6, it, ChessMove(sq(4, rc), sq(0, rc)), PuzzleDifficulty.EASY, "back_rank", useBlackFlip = (kc % 2 == 0))
        }
    }

    // 9. Opera Mate — capped at 8
    for (kc in 2..5) {
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(2, kc - 1) to 3, sq(3 + (kc % 2), kc + 1) to 4, sq(7, 4) to 6))?.let {
            addMate1Diverse(operaMates, 8, it, ChessMove(sq(3 + (kc % 2), kc + 1), sq(0, kc + 1)), PuzzleDifficulty.EASY, "opera_mate", useBlackFlip = (kc % 2 == 1))
        }
        buildState(listOf(sq(0, kc) to -6, sq(0, kc + 1) to -4, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(2, kc + 1) to 3, sq(4, kc - 1) to 4, sq(7, 4) to 6))?.let {
            addMate1Diverse(operaMates, 8, it, ChessMove(sq(4, kc - 1), sq(0, kc - 1)), PuzzleDifficulty.EASY, "opera_mate", useBlackFlip = (kc % 2 == 0))
        }
    }

    // 10. Boden's Mate — capped at 8
    for (kc in 2..4) {
        if (kc + 2 <= 7) {
            buildState(listOf(sq(0, kc) to -6, sq(0, kc + 1) to -4, sq(1, kc + 1) to -1, sq(3, kc + 2) to 3, sq(3, kc - 1) to 3, sq(7, 6) to 6))?.let {
                addMate1Diverse(bodenMates, 8, it, ChessMove(sq(3, kc - 1), sq(2, kc - 2)), PuzzleDifficulty.EASY, "boden_mate", useBlackFlip = (kc % 2 == 1))
            }
        }
        if (kc - 2 >= 0) {
            buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(1, kc - 1) to -1, sq(3, kc - 2) to 3, sq(3, kc + 1) to 3, sq(7, 6) to 6))?.let {
                addMate1Diverse(bodenMates, 8, it, ChessMove(sq(3, kc + 1), sq(2, kc + 2)), PuzzleDifficulty.EASY, "boden_mate", useBlackFlip = (kc % 2 == 0))
            }
        }
    }

    // 11. Epaulette Mate — capped at 8
    for (kc in 2..5) {
        val qFromC = if (kc <= 3) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(2, qFromC) to 5, sq(7, 4) to 6))?.let {
            addMate1Diverse(epauletteMates, 8, it, ChessMove(sq(2, qFromC), sq(2, kc)), PuzzleDifficulty.EASY, "epaulette_mate", useBlackFlip = (kc % 2 == 1))
        }
    }

    // 12. Damiano Mate — capped at 8
    for (kc in 1..6) {
        val pCol = if (kc <= 3) kc + 1 else kc - 1
        val qFromC = if (kc <= 3) 7 else 0
        if (kc + 1 <= 7) {
            buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(2, pCol) to 1, sq(1, qFromC) to 5, sq(7, 4) to 6))?.let {
                addMate1Diverse(damianoMates, 8, it, ChessMove(sq(1, qFromC), sq(1, kc)), PuzzleDifficulty.EASY, "damiano_mate", useBlackFlip = (kc % 2 == 0))
            }
        }
    }

    // 13. Rook Corner / Corridor Mate — capped at 8
    for (kc in 1..6) for (rc in listOf(0, 7)) {
        if (rookCorner.size >= 8 || abs(rc - kc) <= 1) continue
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1, sq(3, rc) to 4, sq(5, (kc + 3) % 8) to 3, sq(7, if (kc >= 4) 1 else 6) to 6))?.let {
            addMate1Diverse(rookCorner, 8, it, ChessMove(sq(3, rc), sq(0, rc)), PuzzleDifficulty.EASY, "bishop_rook_mate", useBlackFlip = (rc == 7))
        }
    }

    // 14. Knight-Rook Forks (Easy) — capped at 10
    var nrfFlip = false
    for (fr in 2..5) for (fc in 1..6) {
        if (knightRookFork.size >= 10) break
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
                    if (nr !in 2..7 || nc !in 0..7 || knightRookFork.size >= 10) continue
                    val before = knightRookFork.size
                    buildState(listOf(sq(kRow, kCol) to -6, sq(rRow, rCol) to -4, sq(nr, nc) to 2, sq(7, 4) to 6))?.let {
                        addForkOrSkewer(knightRookFork, 10, it, ChessMove(sq(nr, nc), forkSq), sq(rRow, rCol), PuzzleDifficulty.EASY, "knight_rook_fork", 450, flipToBlack = nrfFlip)
                    }
                    if (knightRookFork.size > before) nrfFlip = !nrfFlip
                }
            }
        }
    }

    // 15. Queen Kiss mates — capped at 8
    for (kc in 1..6) for (qFromC in listOf(0, 7)) {
        if (bishopRook.size >= 8 || abs(qFromC - kc) <= 1) continue
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(2, kc) to 6, sq(1, qFromC) to 5))?.let {
            addMate1Diverse(bishopRook, 8, it, ChessMove(sq(1, qFromC), sq(1, kc)), PuzzleDifficulty.EASY, "queen_kiss_mate", useBlackFlip = (qFromC == 7))
        }
    }

    val list = interleave(
        listOf(curated, knightForks, bishopSkewers, queenForks, knightMates, anastasia, bqMates, dovetail, backRank, operaMates, bodenMates, epauletteMates, damianoMates, rookCorner, knightRookFork, bishopRook),
        140
    ).toMutableList()
    if (list.size < 140) {
        list.addAll(buildEasyExtras(140 - list.size))
    }
    return list
}

internal fun PuzzleBuilder.buildMediumPuzzles(): List<PuzzleItem> {
    val curated = buildCuratedMedium()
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
    val knightRookFork = mutableListOf<PuzzleItem>()
    val bishopSkewerMed = mutableListOf<PuzzleItem>()
    val queenSkewerMed = mutableListOf<PuzzleItem>()
    val rookFileSkewer = mutableListOf<PuzzleItem>()
    val rookCorridor = mutableListOf<PuzzleItem>()
    val knightQueenEdge = mutableListOf<PuzzleItem>()
    val queenRookEdge = mutableListOf<PuzzleItem>()

    // 1. Royal Forks — capped at 10
    var rfFlip = false
    for (fr in 2..4) for (fc in 2..5) {
        if (royalForks.size >= 10) break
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
                    if (nr !in 3..7 || nc !in 0..7 || royalForks.size >= 10) continue
                    val before = royalForks.size
                    val pieces = listOf(
                        sq(kRow, kCol) to -6, sq(qRow, qCol) to -5, sq(nr, nc) to 2,
                        sq(7, if (kCol <= 3) 6 else 1) to 6, sq(6, if (kCol <= 3) 5 else 2) to 1,
                        sq(6, if (kCol <= 3) 6 else 1) to 1, sq(5, if (kCol <= 3) 7 else 0) to -1
                    )
                    buildState(pieces)?.let { addForkOrSkewer(royalForks, 10, it, ChessMove(sq(nr, nc), forkSq), sq(qRow, qCol), PuzzleDifficulty.MEDIUM, "royal_fork", 800, flipToBlack = rfFlip) }
                    if (royalForks.size > before) rfFlip = !rfFlip
                }
            }
        }
    }

    // 2. Rook Skewers (rank) — capped at 10
    var rsFlip = false
    for (rank in listOf(0, 1, 2, 3)) for (kc in listOf(2, 3, 4)) {
        val qc = kc + 3; val rFromR = rank + 3
        if (qc !in 0..7 || rFromR !in 0..7) continue
        val before = rookSkewers.size
        buildState(listOf(sq(rank, kc) to -6, sq(rank, qc) to -5, sq(rFromR, 0) to 4, sq(7, 6) to 6, sq(6, 6) to 1, sq(6, 7) to 1))?.let {
            addForkOrSkewer(rookSkewers, 10, it, ChessMove(sq(rFromR, 0), sq(rank, 0)), sq(rank, qc), PuzzleDifficulty.MEDIUM, "rook_skewer", 800, flipToBlack = rsFlip)
        }
        if (rookSkewers.size > before) rsFlip = !rsFlip
    }

    // 3. Rook File Skewers — capped at 10
    var rfsFlip = false
    for (file in listOf(0, 1, 2, 4, 5, 6, 7)) for (kr in listOf(1, 2, 3)) {
        if (rookFileSkewer.size >= 10 || kr + 3 > 7) continue
        val before = rookFileSkewer.size
        buildState(listOf(sq(kr, file) to -6, sq(kr + 3, file) to -5, sq(0, (file + 3) % 8) to 4, sq(7, if (file >= 4) 1 else 6) to 6, sq(6, if (file >= 4) 1 else 6) to 1))?.let {
            addForkOrSkewer(rookFileSkewer, 10, it, ChessMove(sq(0, (file + 3) % 8), sq(0, file)), sq(kr + 3, file), PuzzleDifficulty.MEDIUM, "rook_file_skewer", 800, flipToBlack = rfsFlip)
        }
        if (rookFileSkewer.size > before) rfsFlip = !rfsFlip
    }

    // 4. Discovered Checks winning Queen — capped at 10
    var dcFlip = false
    for ((qSq, nTo) in listOf("c4" to "d6", "g4" to "f6", "b5" to "c6", "c5" to "d7", "g5" to "f7", "h5" to "f7")) {
        val qIdx = ChessEngine.parseSquare(qSq)!!; val ntIdx = ChessEngine.parseSquare(nTo)!!; val nfIdx = ChessEngine.parseSquare("e5")!!
        buildState(listOf(ChessEngine.parseSquare("e8")!! to -6, ChessEngine.parseSquare("d8")!! to -1, ChessEngine.parseSquare("f8")!! to -1, qIdx to -5, ChessEngine.parseSquare("e1")!! to 4, nfIdx to 2, ChessEngine.parseSquare("g1")!! to 6, ChessEngine.parseSquare("g2")!! to 1))?.let { st ->
            val mv1 = ChessMove(nfIdx, ntIdx)
            val a1 = ChessEngine.applyMove(st, mv1) ?: return@let
            if (!a1.isCheck || a1.isCheckmate || ChessEngine.isSquareAttacked(a1.newState.board, ntIdx, a1.newState.sideToMove)) return@let
            val replies = ChessEngine.generateLegalMoves(a1.newState)
            if (replies.all { r -> val a2 = ChessEngine.applyMove(a1.newState, r) ?: return@all false; r.from != qIdx && ChessEngine.legalMovesFrom(a2.newState, ntIdx).any { it.to == qIdx } }) {
                val before = discovered.size
                val baseLine = listOf(mv1.toUci(), replies.first().toUci(), "${nTo}${qSq}")
                tryAddLine(discovered, 10, if (dcFlip) flipColors(st) else st, if (dcFlip) baseLine.map(::flipUciRank) else baseLine, PuzzleDifficulty.MEDIUM, "discovered_win", false, 800, true)
                if (discovered.size > before) dcFlip = !dcFlip
            }
        }
    }

    // 5. Arabian Mates — capped at 8
    for ((fen, uci) in listOf(
        "6rk/6pp/5N2/8/8/8/5QPP/6K1 w - - 0 1" to "f2h4",
        "7k/5Rpp/5N2/8/8/8/6PP/6K1 w - - 0 1" to "f7g7",
        "7k/6pp/5N2/8/8/8/6RP/6K1 w - - 0 1" to "g2g8",
        "r5rk/6pp/8/5N2/8/8/6PP/6RK w - - 0 1" to "g1g7"
    )) {
        ChessEngine.parseUci(uci)?.let { tryAddMate1(arabian, 8, ChessEngine.parseFen(fen), it, PuzzleDifficulty.MEDIUM, "arabian_mate") }
    }
    for ((kc, nc, rc, flip) in listOf(listOf(7, 5, 6, 0), listOf(0, 2, 1, 0), listOf(7, 5, 6, 1), listOf(0, 2, 1, 1))) {
        buildState(listOf(sq(0, kc) to -6, sq(2, nc) to 2, sq(3 + (kc % 2), rc) to 4, sq(7, 4) to 6))?.let {
            addMate1Diverse(arabian, 8, it, ChessMove(sq(3 + (kc % 2), rc), sq(0, rc)), PuzzleDifficulty.MEDIUM, "arabian_mate", useBlackFlip = flip == 1)
        }
    }

    // 6. Queen + Knight smothering mates — capped at 8
    for (kc in listOf(2, 3, 4, 5)) {
        val qFromC = if (kc <= 3) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(3, kc - 1) to 2, sq(1, qFromC) to 5, sq(7, 4) to 6))?.let {
            addMate1Diverse(queenKnight, 8, it, ChessMove(sq(1, qFromC), sq(1, kc)), PuzzleDifficulty.MEDIUM, "queen_knight_mate", useBlackFlip = (kc % 2 == 1))
        }
    }
    for (kc in listOf(0, 7)) {
        val qFromC = if (kc == 7) 1 else 6; val nc = if (kc == 7) 5 else 2; val rc = if (kc == 7) 6 else 1
        buildState(listOf(sq(0, kc) to -6, sq(0, rc) to -4, sq(1, kc) to -1, sq(3, nc) to 2, sq(1, qFromC) to 5, sq(7, 4) to 6))?.let {
            addMate1Diverse(queenKnight, 8, it, ChessMove(sq(1, qFromC), sq(1, rc)), PuzzleDifficulty.MEDIUM, "queen_knight_mate", useBlackFlip = (kc == 0))
        }
    }

    // 7. Pawn Promotion mates — capped at 8
    for (pc in 0..7) {
        val kCol = if (pc <= 5) pc + 2 else pc - 2
        buildState(listOf(sq(0, kCol) to -6, sq(1, kCol) to -1, sq(1, (kCol + 1).coerceAtMost(7)) to -1, sq(1, (kCol - 1).coerceAtLeast(0)) to -1, sq(1, pc) to 1, sq(7, 4) to 6))?.let {
            addMate1Diverse(promotions, 8, it, ChessMove(sq(1, pc), sq(0, pc), PieceType.QUEEN), PuzzleDifficulty.MEDIUM, "pawn_promo_mate", useBlackFlip = (pc % 2 == 1))
        }
    }

    // 8. Bishop + Rook mates — capped at 8
    for (kc in 1..6) {
        val rc = if (kc <= 3) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1, sq(3, rc) to 4, sq(6, (kc + 3) % 8) to 3, sq(5, (kc + 5) % 8) to -3, sq(7, if (kc >= 4) 1 else 6) to 6))?.let {
            addMate1Diverse(bishopRook, 8, it, ChessMove(sq(3, rc), sq(0, rc)), PuzzleDifficulty.MEDIUM, "bishop_rook_mate", useBlackFlip = (kc % 2 == 0))
        }
    }

    // 9. Double-Rook 7th+8th-Rank Mate — capped at 8
    for (kc in 1..6) {
        val rc = if (kc <= 3) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(1, (kc + 2).coerceAtMost(7)) to 4, sq(2 + (kc % 3), rc) to 4, sq(7, 4) to 6))?.let {
            addMate1Diverse(rook7th, 8, it, ChessMove(sq(2 + (kc % 3), rc), sq(0, rc)), PuzzleDifficulty.MEDIUM, "rook_7th_mate", useBlackFlip = (kc % 2 == 1))
        }
    }

    // 10. Double-Check Mate-in-1 — capped at 8
    for (kc in 2..5) {
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc + 1) to -1, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(1, kc) to 2, sq(4, kc) to 4, sq(7, 4) to 6))?.let {
            addMate1Diverse(doubleCheck, 8, it, ChessMove(sq(1, kc), sq(2, kc + 2)), PuzzleDifficulty.MEDIUM, "double_check_mate", useBlackFlip = (kc % 2 == 0))
        }
    }
    for (rFile in listOf(0, 2, 4)) {
        buildState(listOf(sq(0, 7) to -6, sq(1, 6) to -1, sq(1, 7) to -1, sq(0, 6) to 2, sq(0, rFile) to 4, sq(7, 6) to 6))?.let {
            addMate1Diverse(doubleCheck, 8, it, ChessMove(sq(0, 6), sq(2, 5)), PuzzleDifficulty.MEDIUM, "double_check_mate", useBlackFlip = (rFile == 2))
        }
    }

    // 11. Lolli Mate — capped at 8
    for (kc in listOf(2, 3, 4, 5)) {
        val qFromC = if (kc <= 3) 7 else 0
        buildState(listOf(sq(0, kc) to -6, sq(0, kc - 1) to -4, sq(0, kc + 1) to -4, sq(2, kc - 1) to 1, sq(1, qFromC) to 5, sq(7, 6) to 6))?.let {
            addMate1Diverse(lolli, 8, it, ChessMove(sq(1, qFromC), sq(1, kc)), PuzzleDifficulty.MEDIUM, "lolli_mate", useBlackFlip = (kc % 2 == 1))
        }
    }

    // 12. Bishop Pair + Queen/Rook Corner Mates — capped at 8
    for (kc in listOf(0, 7)) {
        val rc = if (kc == 7) 6 else 1; val bc = if (kc == 7) 3 else 4
        buildState(listOf(sq(0, kc) to -6, sq(1, kc) to -1, sq(0, rc) to -4, sq(4, bc) to 3, sq(5, rc) to 5, sq(7, 6) to 6))?.let {
            addMate1Diverse(bishopPair, 8, it, ChessMove(sq(5, rc), sq(1, rc)), PuzzleDifficulty.MEDIUM, "bishop_pair_mate", useBlackFlip = (kc == 0))
        }
    }

    // 13. Knight Fork winning Rook — capped at 10
    var nrFlip = false
    for (fr in 2..4) for (fc in 2..5) {
        if (knightRookFork.size >= 10) break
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
                    if (nr !in 3..7 || nc !in 0..7 || knightRookFork.size >= 10) continue
                    val before = knightRookFork.size
                    buildState(listOf(sq(kRow, kCol) to -6, sq(rRow, rCol) to -4, sq(nr, nc) to 2, sq(7, 6) to 6, sq(6, 6) to 1))?.let {
                        addForkOrSkewer(knightRookFork, 10, it, ChessMove(sq(nr, nc), forkSq), sq(rRow, rCol), PuzzleDifficulty.MEDIUM, "knight_rook_fork", 450, flipToBlack = nrFlip)
                    }
                    if (knightRookFork.size > before) nrFlip = !nrFlip
                }
            }
        }
    }

    // 14. Bishop Skewer winning Rook (Medium) — capped at 10
    var bsmFlip = false
    for (kr in 1..4) for (kc in 2..5) {
        if (bishopSkewerMed.size >= 10) break
        val br = kr + 2; val bc = kc + 2; val rR = kr - 1; val rC = kc - 1
        if (br !in 0..7 || bc !in 0..7 || rR !in 0..7 || rC !in 0..7 || br + 1 > 7 || bc - 1 < 0) continue
        val before = bishopSkewerMed.size
        buildState(listOf(sq(kr, kc) to -6, sq(rR, rC) to -4, sq(br + 1, bc - 1) to 3, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 7) to 1, sq(1, 0) to -1))?.let {
            addForkOrSkewer(bishopSkewerMed, 10, it, ChessMove(sq(br + 1, bc - 1), sq(br, bc)), sq(rR, rC), PuzzleDifficulty.MEDIUM, "bishop_rook_skewer", 450, flipToBlack = bsmFlip)
        }
        if (bishopSkewerMed.size > before) bsmFlip = !bsmFlip
    }

    // 15. Queen Skewer winning Rook (Medium) — capped at 10
    var qsmFlip = false
    for (kr in 0..3) for (kc in 1..4) {
        if (queenSkewerMed.size >= 10) break
        val rCol = kc + 3; val qToC = kc + 1
        if (rCol !in 0..7 || qToC !in 0..7 || kr + 4 > 7) continue
        val before = queenSkewerMed.size
        buildState(listOf(sq(kr, kc) to -6, sq(kr + 2, rCol) to -4, sq(kr + 4, qToC) to 5, sq(7, 6) to 6, sq(6, 5) to 1, sq(6, 7) to 1))?.let {
            addForkOrSkewer(queenSkewerMed, 10, it, ChessMove(sq(kr + 4, qToC), sq(kr, qToC)), sq(kr + 2, rCol), PuzzleDifficulty.MEDIUM, "queen_skewer_med", 450, flipToBlack = qsmFlip)
        }
        if (queenSkewerMed.size > before) qsmFlip = !qsmFlip
    }

    // 16. Rook Corridor Mate — capped at 10
    for (kc in 1..6) for (rc in listOf(0, 1, 6, 7)) {
        if (rookCorridor.size >= 10 || abs(rc - kc) <= 1) continue
        buildState(listOf(sq(0, kc) to -6, sq(1, kc - 1) to -1, sq(1, kc) to -1, sq(1, kc + 1) to -1, sq(4, rc) to 4, sq(7, 4) to 6, sq(6, 4) to 1))?.let {
            addMate1Diverse(rookCorridor, 10, it, ChessMove(sq(4, rc), sq(0, rc)), PuzzleDifficulty.MEDIUM, "rook_corridor_mate", useBlackFlip = (rc >= 6))
        }
    }

    // 17. Knight+Queen Fork (Queen forks King + Knight/Bishop-guarded Rook via diagonal) — capped at 10
    var qreFlip = false
    for (kr in 0..3) for (kc in 2..5) {
        if (queenRookEdge.size >= 10) break
        val qToR = kr + 2; val qToC = kc; val qFromR = kr + 4; val qFromC = kc + 2
        val rR = kr + 2; val rC = kc - 3
        if (qFromR !in 0..7 || qFromC !in 0..7 || rC !in 0..7) continue
        val before = queenRookEdge.size
        buildState(listOf(sq(kr, kc) to -6, sq(rR, rC) to -4, sq(qFromR, qFromC) to 5, sq(7, 1) to 6, sq(6, 1) to 1, sq(6, 2) to 1))?.let {
            addForkOrSkewer(queenRookEdge, 10, it, ChessMove(sq(qFromR, qFromC), sq(qToR, qToC)), sq(rR, rC), PuzzleDifficulty.MEDIUM, "queen_diag_fork", 450, flipToBlack = qreFlip)
        }
        if (queenRookEdge.size > before) qreFlip = !qreFlip
    }

    // 18. Knight Fork winning Queen on crowded middlegame board — capped at 10
    var nkeFlip = false
    for (fr in 1..4) for (fc in 1..6) {
        if (knightQueenEdge.size >= 10) break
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
                    if (nr !in 2..7 || nc !in 0..7 || knightQueenEdge.size >= 10) continue
                    val before = knightQueenEdge.size
                    buildState(listOf(sq(kRow, kCol) to -6, sq(qRow, qCol) to -5, sq(nr, nc) to 2, sq(7, 4) to 6, sq(6, 4) to 1, sq(6, 3) to 1, sq(1, 7) to -1, sq(1, 0) to -1))?.let {
                        addForkOrSkewer(knightQueenEdge, 10, it, ChessMove(sq(nr, nc), forkSq), sq(qRow, qCol), PuzzleDifficulty.MEDIUM, "middlegame_n_fork", 800, flipToBlack = nkeFlip)
                    }
                    if (knightQueenEdge.size > before) nkeFlip = !nkeFlip
                }
            }
        }
    }

    val list = interleave(
        listOf(
            curated, royalForks, rookSkewers, rookFileSkewer, discovered, arabian, queenKnight,
            promotions, bishopRook, rook7th, doubleCheck, lolli, bishopPair, knightRookFork,
            bishopSkewerMed, queenSkewerMed, rookCorridor, queenRookEdge, knightQueenEdge
        ),
        130
    ).toMutableList()
    if (list.size < 130) {
        list.addAll(buildMediumExtras(130 - list.size))
    }
    return list
}
