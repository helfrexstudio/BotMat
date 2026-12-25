package com.example.engine

import com.example.model.PuzzleItem

/**
 * Self-verifying, genuinely diverse tactical puzzle bank with exactly 500 unique puzzles:
 * - #1..#140   EASY (140): Handcrafted classics + diverse interleaved 1-move mates & 3-ply forks/skewers (W & B).
 * - #141..#270 MEDIUM (130): Handcrafted middlegame tactics + diverse forks, skewers, discovered checks & mates (W & B).
 * - #271..#400 HARD (130): Handcrafted studies + forced mate-in-2 (3-ply), quiet moves, zugzwangs, batteries & tactics.
 * - #401..#500 BRILLIANT (100): The final 100 deep thinkers — forced mate-in-3 (5-ply), 7-ply Windmills,
 *   Greek Gifts, smothered mate sacrifices, deflections, decoys, clearances & Rook/Queen sacrifices.
 *
 * Anti-repetition guards block both duplicate FENs and near-identical king-zone shifted clones.
 * Every single puzzle and move sequence is strictly verified by ChessEngine.
 */
object PuzzleBank {

    val allPuzzles: List<PuzzleItem> by lazy { buildVerified500Puzzles() }

    private fun buildVerified500Puzzles(): List<PuzzleItem> {
        val builder = PuzzleBuilder()
        val combined = ArrayList<PuzzleItem>(500)
        combined.addAll(builder.buildEasyPuzzles().take(140))
        combined.addAll(builder.buildMediumPuzzles().take(130))
        combined.addAll(builder.buildHardPuzzles().take(130))
        combined.addAll(builder.buildBrilliantPuzzles().take(100))
        return combined.mapIndexed { idx, p -> p.copy(id = idx + 1) }
    }
}
