package com.example.engine

import com.example.model.PuzzleDifficulty
import com.example.model.PuzzleItem

/**
 * Handcrafted classic & original chess puzzles across all 4 difficulty tiers.
 * Every position is strictly verified by ChessEngine (mate-in-1, forced mate-in-2,
 * forced mate-in-3, or multi-ply winning tactical lines).
 */
internal fun PuzzleBuilder.buildCuratedEasy(): List<PuzzleItem> {
    val out = mutableListOf<PuzzleItem>()

    val mate1List = listOf(
        // Classic openings & patterns (kept tightly capped per motif!)
        Triple("r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 0 1", "h5f7", "scholars_mate"),
        Triple("rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR b KQkq - 0 1", "h4e1", "fools_mate"),
        Triple("6rk/5Npp/8/8/8/8/5PPP/6K1 w - - 0 1", "f7h6", "smothered_m1"),
        Triple("r5rk/5Npp/8/8/8/8/6PP/6K1 w - - 0 1", "f7h6", "smothered_m1"),
        Triple("5r1k/6pp/6N1/8/8/8/5PPP/6K1 w - - 0 1", "g6f8", "smothered_m1"),
        Triple("k7/pp6/1N6/8/8/8/PP6/R5K1 w - - 0 1", "a1a8", "smothered_m1"),
        Triple("r1b1kb1r/pppp1ppp/2n2n2/4N2Q/2B1P3/8/PPPP1PPP/RNB1K2R w KQkq - 0 1", "h5f7", "scholars_mate"),
        Triple("r2qkb1r/pp2nppp/3p4/2pNN1B1/2BnP3/3P4/PPP2PPP/R2bK2R w KQkq - 0 1", "d5f6", "legal_classic"),
        // Back-rank (capped tightly at 6)
        Triple("3r2k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1", "d1d8", "back_rank_classic"),
        Triple("5rk1/5ppp/8/8/8/8/R4PPP/6K1 w - - 0 1", "a2a8", "back_rank_classic"),
        Triple("6k1/pp3ppp/8/8/8/8/PPP2PPP/3qR1K1 b - - 0 1", "d1e1", "back_rank_classic"),
        Triple("6k1/5ppp/8/8/8/8/5QPP/3r2K1 b - - 0 1", "d1f1", "back_rank_classic"),
        Triple("6k1/5ppp/8/4B3/8/8/5PPP/4q1K1 b - - 0 1", "e1f1", "back_rank_classic"),
        Triple("6k1/5ppp/8/8/8/8/5PPP/2R1r1K1 b - - 0 1", "e1c1", "back_rank_classic"),
        // Classic mates with distinct piece combos
        Triple("7k/6R1/5N2/8/8/8/8/6K1 w - - 0 1", "g7h7", "arabian_classic"),
        Triple("7k/6p1/5N1p/8/8/8/6PP/6R1 w - - 0 1", "g1g8", "arabian_classic"),
        Triple("5rk1/R4p1p/5Bp1/8/8/8/6PP/6K1 w - - 0 1", "a7a8", "opera_classic"),
        Triple("6k1/5p1p/5Bp1/8/8/8/5PPP/4R1K1 w - - 0 1", "e1e8", "opera_classic"),
        Triple("3rk3/R7/4B3/8/8/8/8/6K1 w - - 0 1", "e6f7", "bishop_rook_classic"),
        Triple("7k/6pp/7R/8/8/5B2/6PP/6K1 w - - 0 1", "h6h7", "bishop_rook_classic"),
        Triple("7k/5Qpp/8/8/2B5/8/5PPP/6K1 w - - 0 1", "f7g8", "bishop_queen_classic"),
        Triple("5r1k/5Qpp/8/8/8/2B5/5PPP/6K1 w - - 0 1", "f7g7", "bishop_queen_classic"),
        Triple("6k1/5p1p/5Bp1/8/8/8/5QPP/6K1 w - - 0 1", "f2a7", "bishop_queen_classic"),
        Triple("2kr4/1pp5/2N5/8/8/8/1Q6/6K1 w - - 0 1", "b2b8", "knight_queen_classic"),
        Triple("4k3/4p3/4N3/8/8/8/4Q3/6K1 w - - 0 1", "e2h5", "knight_queen_classic"),
        Triple("5rk1/4Nppp/8/8/8/8/5PPP/R5K1 w - - 0 1", "a1a8", "anastasia_classic"),
        Triple("6rk/6pp/5N2/8/8/8/6PP/5R1K w - - 0 1", "f1f8", "anastasia_classic"),
        Triple("1k6/1pp5/8/8/8/8/6Q1/1R4K1 w - - 0 1", "g2b7", "queen_rook_classic"),
        Triple("2k5/1pp5/8/8/8/8/2R5/1Q4K1 w - - 0 1", "b1b7", "queen_rook_classic"),
        Triple("r1b2rk1/ppp2ppp/2n5/4N3/2B5/8/PPPP1PPP/R1BQR1K1 w - - 0 1", "e5f7", "discovered_m1"),
        Triple("1k6/1p6/1P6/8/8/8/8/R5K1 w - - 0 1", "a1a8", "rook_pawn_m1"),
        Triple("4k3/4Q3/4K3/8/8/8/8/8 w - - 0 1", "e7d7", "queen_king_m1"),
        Triple("7k/5Q2/6K1/8/8/8/8/8 w - - 0 1", "f7g7", "queen_king_m1"),
        Triple("2k5/8/2Q5/2K5/8/8/8/8 w - - 0 1", "c6a8", "queen_king_m1"),
        Triple("k7/2Q5/1K6/8/8/8/8/8 w - - 0 1", "c7a7", "queen_king_m1"),
        Triple("5k2/R7/5K2/8/8/8/8/8 w - - 0 1", "a7a8", "rook_king_m1"),
        Triple("4k3/8/4K3/8/8/8/8/R7 w - - 0 1", "a1a8", "rook_king_m1"),
        Triple("8/8/8/8/8/2k5/3q4/K7 b - - 0 1", "d2a2", "queen_king_m1"),
        Triple("1k6/ppp5/8/8/8/8/8/Q5K1 w - - 0 1", "a1a8", "queen_corner_m1"),
        Triple("6k1/5Qpp/4p3/3p4/8/8/5PPP/6K1 w - - 0 1", "f7e8", "queen_back_m1"),
        Triple("4r1k1/5ppp/8/8/8/5B2/5PPP/4R1K1 w - - 0 1", "e1e8", "opera_classic"),
        Triple("r4k2/5p1p/5Pp1/8/8/8/5PPP/4R1K1 w - - 0 1", "e1e8", "pawn_rook_m1"),
        Triple("7k/5p1p/6p1/5N2/8/8/5PPP/3R2K1 w - - 0 1", "d1d8", "knight_rook_m1"),
        Triple("6k1/5p1p/6p1/6N1/8/8/5PPP/4R1K1 w - - 0 1", "e1e8", "knight_rook_m1"),
        Triple("7k/6p1/7p/5N2/8/8/6PP/4R1K1 w - - 0 1", "e1e8", "knight_rook_m1")
    )
    for ((fen, uci, theme) in mate1List) {
        tryAddCuratedMate1(out, fen, uci, PuzzleDifficulty.EASY, theme)
    }
    return out
}

internal fun PuzzleBuilder.buildCuratedMedium(): List<PuzzleItem> {
    val out = mutableListOf<PuzzleItem>()

    val mate2List = listOf(
        Triple("6k1/5ppp/8/8/8/5Q2/2B2PPP/6K1 w - - 0 1", "f3a8", "curated_m2_backrank"),
        Triple("r4rk1/5ppp/8/8/8/2B5/5PPP/R4RK1 w - - 0 1", "a1a8", "curated_m2_exchange"),
        Triple("2r3k1/5ppp/8/8/8/5Q2/5PPP/3R2K1 w - - 0 1", "f3b7", "curated_m2_deflect"),
        Triple("r5k1/5ppp/4p3/8/8/8/5PPP/R3Q1K1 w - - 0 1", "a1a8", "curated_m2_backrank"),
        Triple("5rk1/5ppp/8/8/8/8/4QPPP/2r3K1 b - - 0 1", "c1e1", "curated_m2_interpose"),
        Triple("2r2rk1/5ppp/8/8/8/5B2/5PPP/2R3K1 w - - 0 1", "c1c8", "curated_m2_deflect"),
        Triple("3r2k1/5ppp/8/4N3/8/8/5PPP/3Q2K1 w - - 0 1", "d1d8", "curated_m2_backrank"),
        Triple("3q2k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1", "d1d8", "curated_m2_pin"),
        Triple("4rk2/5ppp/8/8/8/2B5/5PPP/4R1K1 w - - 0 1", "e1e8", "curated_m2_battery"),
        Triple("r4k2/5ppp/8/8/8/8/3Q1PPP/R5K1 w - - 0 1", "a1a8", "curated_m2_battery"),
        Triple("1k6/1pp5/8/8/8/1Q6/1R6/6K1 w - - 0 1", "b3g8", "curated_m2_corner"),
        Triple("6k1/5ppp/4p3/8/8/5Q2/5PPP/2r3K1 b - - 0 1", "c1f1", "curated_m2_backrank"),
        Triple("5rk1/5ppp/8/8/8/5N2/5PPP/1q4K1 b - - 0 1", "b1f1", "curated_m2_backrank"),
        Triple("3r1rk1/5ppp/8/8/8/8/5PPP/1R2R1K1 w - - 0 1", "e1e8", "curated_m2_deflect"),
        Triple("6k1/5ppp/8/8/6B1/8/5PPP/4R1K1 w - - 0 1", "e1e8", "curated_m2_pin"),
        Triple("2kr4/ppp5/2N5/8/8/8/PPP5/3R2K1 w - - 0 1", "d1d8", "curated_m2_knight"),
        Triple("5rk1/4Nppp/8/8/8/5Q2/5PPP/6K1 w - - 0 1", "f3a8", "curated_m2_corner"),
        Triple("r1b3k1/pp3ppp/8/8/8/2B5/PP3PPP/3R2K1 w - - 0 1", "d1d8", "curated_m2_backrank"),
        Triple("3r2k1/pp3ppp/8/8/8/5B2/PP3PPP/3Q2K1 w - - 0 1", "d1d8", "curated_m2_pin"),
        Triple("r1b2rk1/pppp1ppp/8/8/8/2B2Q2/PPP2PPP/4R1K1 w - - 0 1", "f3f6", "curated_m2_g7")
    )
    for ((fen, uci, theme) in mate2List) {
        tryAddCuratedMate2(out, fen, uci, PuzzleDifficulty.MEDIUM, theme, isBrilliant = false)
    }

    val medMate1 = listOf(
        Triple("r2q1rk1/pp1nbppp/2p1pn2/3p2B1/3P4/2NBPN2/PP3PPP/R2Q1RK1 w - - 0 1", "d3h7", "middlegame_m1"),
        Triple("r4rk1/1pp2ppp/p1np4/4p3/2B1P1q1/2NP1N2/PPP2PPP/R2QR1K1 b - - 0 1", "g4g2", "middlegame_m1"),
        Triple("2k5/1pp1Q3/1p6/8/8/8/6PP/6K1 w - - 0 1", "e7e8", "queen_m1"),
        Triple("6k1/5p1p/5Bp1/8/8/8/4rPPP/4R1K1 w - - 0 1", "e1e8", "middlegame_m1"),
        Triple("r2qkb1r/ppp2ppp/2n5/4N3/2B5/8/PPPP1PPP/RNBQK2R w KQkq - 0 1", "c4f7", "opening_m1"),
        Triple("3q1rk1/5ppp/8/8/8/5N2/5PPP/R2R2K1 w - - 0 1", "d1d8", "middlegame_m1")
    )
    for ((fen, uci, theme) in medMate1) {
        tryAddCuratedMate1(out, fen, uci, PuzzleDifficulty.MEDIUM, theme)
    }
    return out
}

internal fun PuzzleBuilder.buildCuratedHard(): List<PuzzleItem> {
    val out = mutableListOf<PuzzleItem>()

    val hardMate2 = listOf(
        Triple("8/8/8/8/8/5K2/1Q6/7k w - - 0 1", "b2g2", "quiet_m2"),
        Triple("6k1/8/6K1/8/8/8/7Q/8 w - - 0 1", "h2b8", "quiet_m2"),
        Triple("k7/8/1K6/8/8/8/1Q6/8 w - - 0 1", "b2g7", "quiet_m2"),
        Triple("k7/8/2K5/8/8/8/Q7/8 w - - 0 1", "a2g8", "quiet_m2"),
        Triple("k7/8/1K6/8/8/8/R7/8 w - - 0 1", "a2a7", "zugzwang_m2"),
        Triple("7k/8/5K2/8/8/8/8/R7 w - - 0 1", "a1a8", "zugzwang_m2"),
        Triple("5k2/8/5K2/8/8/8/8/7Q w - - 0 1", "h1a8", "zugzwang_m2"),
        Triple("4k3/8/4K3/8/8/8/Q7/8 w - - 0 1", "a2a8", "zugzwang_m2"),
        Triple("3k4/8/3K4/8/8/8/8/R7 w - - 0 1", "a1a8", "zugzwang_m2"),
        Triple("2k5/8/2K5/8/8/8/8/7R w - - 0 1", "h1h8", "zugzwang_m2"),
        Triple("6k1/6p1/6K1/8/8/8/8/R7 w - - 0 1", "a1a8", "back_rank_zugzwang"),
        Triple("6k1/5ppp/4p3/8/8/2B5/5PPP/R5K1 w - - 0 1", "a1a8", "deflection_m2"),
        Triple("5rk1/5ppp/8/6N1/8/8/5PPP/3R2K1 w - - 0 1", "d1d8", "back_rank_sac_m2"),
        Triple("r4rk1/5ppp/8/3N4/8/8/5PPP/R2R2K1 w - - 0 1", "d5e7", "knight_sac_m2"),
        Triple("6k1/5ppp/6N1/8/8/8/5PPP/R5K1 w - - 0 1", "a1a8", "knight_net_m2"),
        Triple("5r1k/6pp/5N2/8/8/8/6PP/3R2K1 w - - 0 1", "d1d8", "arabian_m2"),
        Triple("2r3k1/5ppp/8/8/3Q4/8/5PPP/3R2K1 w - - 0 1", "d4d8", "queen_sac_m2"),
        Triple("r5rk/5Npp/8/8/8/8/6PP/R5K1 w - - 0 1", "a1a8", "smother_deflect_m2"),
        Triple("2k5/ppp5/8/8/8/1Q6/P7/1R4K1 w - - 0 1", "b3g8", "corner_m2"),
        Triple("7k/5ppp/8/8/2B5/8/1Q3PPP/6K1 w - - 0 1", "b2b8", "bishop_queen_m2"),
        Triple("6k1/5p1p/5Bp1/8/8/8/1Q3PPP/6K1 w - - 0 1", "b2b8", "bishop_queen_m2"),
        Triple("5rk1/5ppp/8/8/2B5/5Q2/5PPP/6K1 w - - 0 1", "f3f7", "sac_f7_m2"),
        Triple("r4k2/5ppp/8/4N3/8/8/5PPP/4R1K1 w - - 0 1", "e5d7", "knight_net_m2"),
        Triple("3r1k2/5ppp/8/8/8/2B5/5PPP/3R2K1 w - - 0 1", "d1d8", "pin_m2"),
        Triple("6k1/p4ppp/8/8/8/8/P4PPP/1R1r2K1 b - - 0 1", "d1b1", "black_backrank_m2"),
        Triple("6k1/5ppp/8/8/8/8/1q3PPP/4R1K1 b - - 0 1", "b2b1", "black_backrank_m2"),
        Triple("r5k1/5ppp/8/8/8/8/5PPP/3Q2K1 w - - 0 1", "d1d8", "queen_deflect_m2"),
        Triple("6k1/5ppp/8/8/3q4/8/5PPP/2R3K1 b - - 0 1", "d4d1", "black_backrank_m2"),
        Triple("5rk1/pp3ppp/8/8/8/8/PP3PPP/2R1Q1K1 w - - 0 1", "c1c8", "deflection_m2"),
        Triple("6k1/6pp/8/3B4/8/8/5QPP/6K1 w - - 0 1", "f2f7", "bishop_queen_m2"),
        Triple("7k/6p1/6P1/8/8/8/6Q1/6K1 w - - 0 1", "g2a8", "quiet_m2"),
        Triple("6k1/5p1p/6p1/8/8/8/6Q1/3r2K1 b - - 0 1", "d1f1", "black_m2"),
        Triple("7k/7p/6P1/8/8/8/5R2/6K1 w - - 0 1", "f2f8", "pawn_rook_m2"),
        Triple("k7/P7/1K6/8/8/8/8/7R w - - 0 1", "h1a1", "pawn_rook_m2"),
        Triple("8/8/8/8/8/5k2/4q3/7K b - - 0 1", "e2g2", "black_quiet_m2"),
        Triple("8/8/8/8/8/2k5/3r4/K7 b - - 0 1", "d2d1", "black_zugzwang_m2"),
        Triple("1k6/1pp5/8/8/8/8/1Q6/R5K1 w - - 0 1", "b2h8", "battery_m2"),
        Triple("k7/p7/8/1Q6/8/8/8/R5K1 w - - 0 1", "b5e8", "corner_m2"),
        Triple("7k/6pp/6B1/8/8/8/6PP/5R1K w - - 0 1", "f1f8", "bishop_rook_m2"),
        Triple("6k1/5p1p/5Pp1/8/8/8/5PPP/3Q2K1 w - - 0 1", "d1d8", "pawn_net_m2"),
        Triple("4k3/3p1p2/4P3/8/8/8/8/3Q2K1 w - - 0 1", "d1d7", "center_m2"),
        Triple("5rk1/4Qppp/8/8/8/8/5PPP/4R1K1 w - - 0 1", "e7f8", "deflection_m2"),
        Triple("3r2k1/4Qppp/8/8/8/8/5PPP/4R1K1 w - - 0 1", "e7e8", "deflection_m2"),
        Triple("2r3k1/4Qppp/8/8/8/8/5PPP/3R2K1 w - - 0 1", "e7d8", "deflection_m2"),
        Triple("6k1/5ppp/4N3/8/8/8/5PPP/2R3K1 w - - 0 1", "c1c8", "knight_net_m2"),
        Triple("k7/pp6/1P6/8/8/8/8/3R2K1 w - - 0 1", "d1d8", "pawn_net_m2"),
        Triple("6rk/5p1p/5Pp1/8/8/8/8/4R1K1 w - - 0 1", "e1e8", "pawn_net_m2"),
        Triple("r6k/6pp/5N2/8/8/8/6PP/4R1K1 w - - 0 1", "e1e8", "arabian_m2"),
        Triple("5rk1/5ppp/5N2/8/8/8/5PPP/R5K1 w - - 0 1", "a1a8", "knight_net_m2"),
        Triple("3rk3/5ppp/8/8/8/2B5/5PPP/3Q2K1 w - - 0 1", "d1d8", "pin_m2"),
        Triple("6k1/5p1p/6p1/8/8/2B5/4QPPP/6K1 w - - 0 1", "e2e8", "bishop_queen_m2")
    )
    for ((fen, uci, theme) in hardMate2) {
        tryAddCuratedMate2(out, fen, uci, PuzzleDifficulty.HARD, theme, isBrilliant = false)
    }
    return out
}

/**
 * Handcrafted deep BRILLIANT candidates verified strictly by ChessEngine:
 * Forced Mate-in-3 (5-ply!), double-sacrifice back-rank lines, quiet mating nets,
 * zugzwang M3s, and classic tactical combinations!
 */
internal fun PuzzleBuilder.buildCuratedBrilliant(): List<PuzzleItem> {
    val out = mutableListOf<PuzzleItem>()

    val mate3Candidates = listOf(
        // Verified corner & zugzwang M3s
        Triple("k7/8/1K6/8/8/8/8/1R6 w - - 0 1", "b1a1", "brilliant_m3_zugzwang"),
        Triple("7k/8/5K2/8/8/8/8/6R1 w - - 0 1", "g1g7", "brilliant_m3_zugzwang"),
        Triple("k7/p7/8/1Q6/8/8/8/R5K1 w - - 0 1", "b5e8", "brilliant_m3_corner"),
        Triple("1k6/1pp5/8/8/8/8/1Q6/R5K1 w - - 0 1", "b2h8", "brilliant_m3_battery"),
        // Classic Opera-style & Queen-sac M3s
        Triple("4kb1r/p2rqppp/5n2/1B2p1B1/4P3/1Q6/PPP2PPP/2KR4 w k - 0 1", "b3b8", "brilliant_m3_opera"),
        Triple("3r1rk1/pp3ppp/8/8/8/8/PP3PPP/3RR1K1 w - - 0 1", "d1d8", "brilliant_m3_backrank"),
        Triple("r3r1k1/pp3ppp/8/8/8/8/PP3PPP/R2QR1K1 w - - 0 1", "e1e8", "brilliant_m3_backrank"),
        Triple("r4rk1/5ppp/8/8/8/5Q2/5PPP/R3R1K1 w - - 0 1", "a1a8", "brilliant_m3_exchange"),
        Triple("2r1r1k1/5ppp/8/8/8/5Q2/5PPP/3RR1K1 w - - 0 1", "e1e8", "brilliant_m3_backrank"),
        Triple("r2q1rk1/5ppp/8/8/8/2B5/5PPP/R2QR1K1 w - - 0 1", "a1a8", "brilliant_m3_deflect"),
        Triple("6k1/5ppp/8/8/2B5/5Q2/5PPP/4R1K1 w - - 0 1", "f3f7", "brilliant_m3_sac"),
        Triple("r1b2rk1/5ppp/8/8/2B5/5Q2/5PPP/4R1K1 w - - 0 1", "f3f7", "brilliant_m3_sac"),
        Triple("6k1/pp3ppp/8/8/8/8/PP3PPP/2r1R1K1 b - - 0 1", "c1e1", "brilliant_m3_black"),
        Triple("r5k1/5ppp/8/8/8/8/4QPPP/3r2K1 b - - 0 1", "d1e1", "brilliant_m3_black"),
        Triple("5r1k/6pp/5N2/8/8/8/4QPPP/R5K1 w - - 0 1", "a1a8", "brilliant_m3_arabian"),
        Triple("6rk/5Npp/8/8/8/8/4QPPP/R5K1 w - - 0 1", "e2e8", "brilliant_m3_smother"),
        Triple("r4r1k/6pp/6N1/8/8/8/5PPP/R4RK1 w - - 0 1", "a1a8", "brilliant_m3_smother"),
        Triple("5r1k/6pp/8/5N2/8/8/4QPPP/3R2K1 w - - 0 1", "d1d8", "brilliant_m3_deflect"),
        Triple("6k1/5p1p/6p1/8/2B5/5Q2/5PPP/6K1 w - - 0 1", "f3f7", "brilliant_m3_quiet"),
        Triple("7k/6p1/6P1/8/8/8/5R2/4R1K1 w - - 0 1", "f2f8", "brilliant_m3_rook_pair"),
        Triple("k7/pp6/1K6/8/8/8/8/R7 w - - 0 1", "a1a7", "brilliant_m3_sac"),
        Triple("7k/pp4pp/8/8/8/8/6R1/5RK1 w - - 0 1", "g2g8", "brilliant_m3_sac"),
        Triple("6rk/5p1p/5Pp1/8/8/8/6R1/4R1K1 w - - 0 1", "e1e8", "brilliant_m3_sac"),
        Triple("5rk1/5p1p/5Pp1/8/8/8/6Q1/4R1K1 w - - 0 1", "e1e8", "brilliant_m3_sac"),
        Triple("r5k1/5ppp/8/8/8/2B5/5PPP/R5K1 w - - 0 1", "a1a8", "brilliant_m3_sac"),
        Triple("4rk2/5ppp/8/8/8/8/5PPP/R3R1K1 w - - 0 1", "e1e8", "brilliant_m3_sac"),
        Triple("3r1rk1/4Qppp/8/8/8/8/5PPP/3R2K1 w - - 0 1", "e7d8", "brilliant_m3_sac"),
        Triple("4r1k1/5ppp/8/8/2B5/5Q2/5PPP/4R1K1 w - - 0 1", "f3f7", "brilliant_m3_sac"),
        Triple("6rk/6pp/5N2/8/8/8/6PP/R5K1 w - - 0 1", "a1a8", "brilliant_m3_arabian"),
        Triple("r6k/6pp/5N2/8/8/8/6PP/3R2K1 w - - 0 1", "d1d8", "brilliant_m3_arabian"),
        Triple("2kr4/ppp5/2N5/8/8/8/1Q3PPP/6K1 w - - 0 1", "b2b7", "brilliant_m3_queen_sac"),
        Triple("1kr5/ppp5/2N5/8/8/8/1Q3PPP/6K1 w - - 0 1", "b2b7", "brilliant_m3_queen_sac"),
        Triple("r1k5/ppp5/2N5/8/8/8/1Q3PPP/6K1 w - - 0 1", "b2b7", "brilliant_m3_queen_sac"),
        Triple("6k1/5p1p/5Np1/8/8/8/5PPP/4R1K1 w - - 0 1", "e1e8", "brilliant_m3_knight"),
        Triple("7k/5p1p/5Np1/8/8/8/5PPP/4R1K1 w - - 0 1", "e1e8", "brilliant_m3_knight"),
        Triple("r4rk1/pp3p1p/5Bp1/8/8/8/PP3PPP/R2Q2K1 w - - 0 1", "d1h5", "brilliant_m3_quiet"),
        Triple("2r3k1/5ppp/8/8/8/8/1Q3PPP/4R1K1 w - - 0 1", "b2b8", "brilliant_m3_queen_sac"),
        Triple("1r4k1/5ppp/8/8/8/8/1Q3PPP/4R1K1 w - - 0 1", "b2b8", "brilliant_m3_queen_sac"),
        Triple("r5k1/5ppp/8/8/8/8/1Q3PPP/4R1K1 w - - 0 1", "b2b8", "brilliant_m3_queen_sac")
    )
    for ((fen, uci, theme) in mate3Candidates) {
        tryAddCuratedMate3(out, fen, uci, PuzzleDifficulty.BRILLIANT, theme, isBrilliant = true)
    }

    val deepSacM2 = listOf(
        Triple("r4rk1/5ppp/8/4N3/8/8/5PPP/3QR1K1 w - - 0 1", "d1d8", "brilliant_deflect_sac"),
        Triple("r2q1rk1/5ppp/8/8/2B5/5N2/5PPP/R2Q2K1 w - - 0 1", "a1a8", "brilliant_deflect_sac"),
        Triple("6k1/5ppp/8/8/8/5B2/1Q3PPP/3r2K1 b - - 0 1", "d1f1", "brilliant_black_sac"),
        Triple("r5rk/6pp/5N2/8/8/8/5QPP/6K1 w - - 0 1", "f2h4", "brilliant_quiet_net"),
        Triple("2k5/1pp5/8/8/8/1Q6/1R6/1R4K1 w - - 0 1", "b3g8", "brilliant_corner_sac"),
        Triple("k7/pp6/1N6/8/8/8/1Q6/6K1 w - - 0 1", "b2a3", "brilliant_smother_m2"),
        Triple("5rk1/5ppp/8/8/8/2B2Q2/5PPP/6K1 w - - 0 1", "f3f6", "brilliant_quiet_net"),
        Triple("6k1/5p1p/5Bp1/8/8/5Q2/5PPP/6K1 w - - 0 1", "f3a8", "brilliant_corner_sac")
    )
    for ((fen, uci, theme) in deepSacM2) {
        tryAddCuratedMate2(out, fen, uci, PuzzleDifficulty.BRILLIANT, theme, isBrilliant = true)
    }
    return out
}
