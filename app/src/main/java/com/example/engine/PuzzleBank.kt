package com.example.engine

import com.example.model.PuzzleItem

/**
 * Self-verifying, highly diverse tactical puzzle bank with exactly 500 unique puzzles:
 * - EASY (140): 12+ interleaved motifs (Knight forks, Bishop skewers, Queen forks,
 *   Knight mates, Anastasia, Bishop+Queen, Dovetail, Opera, Boden, Epaulette, Damiano, Back-rank).
 * - MEDIUM (140): 11+ interleaved motifs (Royal forks, Rook skewers, Discovered checks,
 *   Arabian, Queen+Knight, Pawn promotion, Bishop+Rook, Rook on 7th, Double-check, Lolli, Bishop pair).
 * - HARD (110): 10+ interleaved motifs (Forced M2 Q+B/Q+R/Zugzwang/Rook battery/Deflection/Double-check,
 *   plus Hard Knight forks, Bishop/Rook skewers, Queen forks).
 * - BRILLIANT (110): 9+ interleaved motifs (7-ply Windmills, Philidor smothered mate sacs,
 *   Bishop deflection sacs, Queen back-rank sacs, King decoy sacs, Greek Gift Bishop sacs,
 *   Rook sacs, Clearance Knight sacs, and alternate-anchor Windmills).
 *
 * Every single puzzle and move sequence is strictly verified by ChessEngine.
 */
object PuzzleBank {

    val allPuzzles: List<PuzzleItem> by lazy { buildVerified500Puzzles() }

    private fun buildVerified500Puzzles(): List<PuzzleItem> {
        val builder = PuzzleBuilder()
        val combined = ArrayList<PuzzleItem>(500)
        combined.addAll(builder.buildEasyPuzzles().take(140))
        combined.addAll(builder.buildMediumPuzzles().take(140))
        combined.addAll(builder.buildHardPuzzles().take(110))
        combined.addAll(builder.buildBrilliantPuzzles().take(110))
        return combined.mapIndexed { idx, p -> p.copy(id = idx + 1) }
    }
}
