package com.example

import com.example.engine.ChessEngine
import com.example.engine.PieceColor
import com.example.engine.PuzzleBank
import com.example.model.MoveBadge
import com.example.model.PuzzleDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleBankAndEngineTest {

    @Test
    fun verifyAll300PuzzlesAreUniqueStrictlyLegalAndMathematicallyForced() {
        val puzzles = PuzzleBank.allPuzzles
        val e = puzzles.count { it.difficulty == PuzzleDifficulty.EASY }
        val m = puzzles.count { it.difficulty == PuzzleDifficulty.MEDIUM }
        val h = puzzles.count { it.difficulty == PuzzleDifficulty.HARD }
        val b = puzzles.count { it.difficulty == PuzzleDifficulty.BRILLIANT }
        assertEquals("Puzzle count must be 300 (got E=$e M=$m H=$h B=$b)", 300, puzzles.size)

        val uniquePositions = puzzles.map { it.fen.split(" ").take(2).joinToString(" ") }.toSet()
        assertEquals("All 300 puzzles must have unique board positions", 300, uniquePositions.size)

        puzzles.forEachIndexed { idx, puzzle ->
            assertEquals(idx + 1, puzzle.id)
            var state = ChessEngine.parseFen(puzzle.fen)
            assertTrue("Puzzle ${puzzle.id} must have White king", ChessEngine.findKing(state.board, PieceColor.WHITE) != -1)
            assertTrue("Puzzle ${puzzle.id} must have Black king", ChessEngine.findKing(state.board, PieceColor.BLACK) != -1)
            assertTrue("Puzzle ${puzzle.id} opponent must not start in check", !ChessEngine.isInCheck(state, state.sideToMove.opposite()))

            when (puzzle.difficulty) {
                PuzzleDifficulty.EASY, PuzzleDifficulty.MEDIUM -> {
                    assertEquals("Easy/Medium puzzle ${puzzle.id} must be mate in 1", 1, puzzle.solutionUci.size)
                    val move = ChessEngine.parseUci(puzzle.solutionUci[0])!!
                    val applied = ChessEngine.applyMove(state, move)
                    assertNotNull("Puzzle ${puzzle.id} move must be legal", applied)
                    assertTrue(
                        "Puzzle ${puzzle.id} (${puzzle.themeTag}) MUST deliver real checkmate on move 1: ${puzzle.fen} -> ${puzzle.solutionUci}",
                        applied!!.isCheckmate
                    )
                }
                PuzzleDifficulty.HARD, PuzzleDifficulty.BRILLIANT -> {
                    assertEquals("Hard/Brilliant puzzle ${puzzle.id} must be mate in 2 sequence", 3, puzzle.solutionUci.size)
                    val m1 = ChessEngine.parseUci(puzzle.solutionUci[0])!!
                    val verifiedForced = ChessEngine.verifyForcedMateIn2(state, m1)
                    assertNotNull(
                        "Puzzle ${puzzle.id} (${puzzle.themeTag}) MUST force mate in 2 against ALL legal opponent defenses: ${puzzle.fen} -> ${puzzle.solutionUci}",
                        verifiedForced
                    )
                    for (uci in puzzle.solutionUci) {
                        val move = ChessEngine.parseUci(uci)!!
                        val applied = ChessEngine.applyMove(state, move)
                        assertNotNull("Puzzle ${puzzle.id} illegal move $uci on ${ChessEngine.toFen(state)}", applied)
                        state = applied!!.newState
                    }
                    assertTrue(
                        "Puzzle ${puzzle.id} final move MUST deliver real checkmate",
                        ChessEngine.isInCheck(state, state.sideToMove) && ChessEngine.generateLegalMoves(state).isEmpty()
                    )
                }
            }
        }

        assertEquals(90, puzzles.count { it.difficulty == PuzzleDifficulty.EASY })
        assertEquals(90, puzzles.count { it.difficulty == PuzzleDifficulty.MEDIUM })
        assertEquals(60, puzzles.count { it.difficulty == PuzzleDifficulty.HARD })
        assertEquals(60, puzzles.count { it.difficulty == PuzzleDifficulty.BRILLIANT })
    }

    @Test
    fun verifyEnPassantAndBookBadge() {
        val start = ChessEngine.initialState()
        val e4 = ChessEngine.parseUci("e2e4")!!
        val appliedE4 = ChessEngine.applyMove(start, e4)!!
        val badge = ChessEngine.classifyMove(start, appliedE4.move, appliedE4, appliedE4.move, 30)
        assertEquals(MoveBadge.BOOK, badge)

        val epState = ChessEngine.parseFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1")
        val epMove = ChessEngine.parseUci("e5d6")!!
        val appliedEp = ChessEngine.applyMove(epState, epMove)
        assertNotNull("En passant move must be legal", appliedEp)
        assertTrue("Move must be flagged as en passant", appliedEp!!.isEnPassant)
    }

    @Test
    fun verifyNormalMoveNotMisclassifiedAsGood() {
        // After 1.e4 e5 2.Nf3 Nc6 3.Bc4 Bc5 4.d3 (quiet normal move, no big gap over 2nd best)
        val state = ChessEngine.parseFen("r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4")
        val d3 = ChessEngine.parseUci("d2d3")!!
        val applied = ChessEngine.applyMove(state, d3)!!
        val (best, bestScore) = ChessEngine.findBestMove(state, 2)
        val badge = ChessEngine.classifyMove(state, applied.move, applied, best, bestScore)
        assertTrue("Quiet move d3 should be NORMAL or BOOK, never BRILLIANT", badge != MoveBadge.BRILLIANT)
    }

    @Test
    fun verifyCastlingWorks() {
        val state = ChessEngine.parseFen("4k3/8/8/8/8/8/8/4K2R w K - 0 1")
        val castle = ChessEngine.parseUci("e1g1")!!
        val applied = ChessEngine.applyMove(state, castle)
        assertNotNull("Kingside castling must be legal", applied)
        assertTrue("Must flag kingside castle", applied!!.isCastleKingSide)
        assertEquals(4, applied.newState.board[ChessEngine.parseSquare("f1")!!])
    }
}
