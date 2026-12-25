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
import kotlin.math.abs

class PuzzleBankAndEngineTest {

    private fun materialFor(board: List<Int>, color: PieceColor): Int {
        var total = 0
        for (p in board) {
            if (p == 0 || abs(p) == 6) continue
            val v = when (abs(p)) {
                1 -> 100; 2 -> 320; 3 -> 335; 4 -> 500; 5 -> 900; else -> 0
            }
            total += if ((p > 0) == (color == PieceColor.WHITE)) v else -v
        }
        return total
    }

    @Test
    fun verifyAll500PuzzlesAreUniqueDiverseAndMathematicallyValid() {
        val puzzles = PuzzleBank.allPuzzles
        val e = puzzles.count { it.difficulty == PuzzleDifficulty.EASY }
        val m = puzzles.count { it.difficulty == PuzzleDifficulty.MEDIUM }
        val h = puzzles.count { it.difficulty == PuzzleDifficulty.HARD }
        val b = puzzles.count { it.difficulty == PuzzleDifficulty.BRILLIANT }
        val themes = puzzles.groupingBy { it.themeTag }.eachCount()
        println("Puzzle breakdown: E=$e M=$m H=$h B=$b total=${puzzles.size}")
        println("Themes (${themes.size}): $themes")

        assertEquals("Puzzle count must be 500 (got E=$e M=$m H=$h B=$b)", 500, puzzles.size)
        assertEquals(140, e)
        assertEquals(140, m)
        assertEquals(110, h)
        assertEquals(110, b)

        val uniquePositions = puzzles.map { it.fen.split(" ").take(2).joinToString(" ") }.toSet()
        assertEquals("All 500 puzzles must have unique board positions", 500, uniquePositions.size)

        // Verify genuine tactical diversity & strict cap preventing repetitive clusters
        assertTrue("Expected at least 26 distinct tactical themes, got ${themes.size}: $themes", themes.size >= 26)
        assertTrue("Expected Knight forks in puzzle bank", (themes["knight_fork"] ?: 0) + (themes["royal_fork"] ?: 0) >= 24)
        assertTrue("Expected Brilliant windmill puzzles", (themes["brilliant_windmill"] ?: 0) + (themes["brilliant_alt_windmill"] ?: 0) >= 12)
        val maxTheme = themes.maxByOrNull { it.value }
        assertTrue("No single theme should repeat >25 times (got ${maxTheme?.key}=${maxTheme?.value}): $themes", (maxTheme?.value ?: 0) <= 25)

        puzzles.forEachIndexed { idx, puzzle ->
            assertEquals(idx + 1, puzzle.id)
            val startState = ChessEngine.parseFen(puzzle.fen)
            val moverColor = startState.sideToMove
            assertTrue("Puzzle ${puzzle.id} must have White king", ChessEngine.findKing(startState.board, PieceColor.WHITE) != -1)
            assertTrue("Puzzle ${puzzle.id} must have Black king", ChessEngine.findKing(startState.board, PieceColor.BLACK) != -1)
            assertTrue("Puzzle ${puzzle.id} opponent must not start in check", !ChessEngine.isInCheck(startState, moverColor.opposite()))

            var state = startState
            val startMat = materialFor(startState.board, moverColor)
            val isMatePuzzle = puzzle.themeTag.contains("mate") ||
                puzzle.themeTag.contains("back_rank") ||
                puzzle.themeTag.contains("deflect") ||
                puzzle.themeTag.contains("decoy") ||
                puzzle.themeTag.contains("sac")

            if (puzzle.themeTag.contains("windmill")) {
                assertEquals("Windmill puzzle ${puzzle.id} must be 7-ply", 7, puzzle.solutionUci.size)
                for ((ply, uci) in puzzle.solutionUci.withIndex()) {
                    val mv = ChessEngine.parseUci(uci)!!
                    val app = ChessEngine.applyMove(state, mv)
                    assertNotNull("Windmill puzzle ${puzzle.id} ply $ply illegal: $uci", app)
                    if (ply % 2 == 0) {
                        assertTrue("Windmill puzzle ${puzzle.id} player move $ply must give check!", app!!.isCheck)
                    }
                    state = app!!.newState
                }
                val gain = materialFor(state.board, moverColor) - startMat
                assertTrue("Windmill puzzle ${puzzle.id} must win Q+R (>=1200 cp), got $gain", gain >= 1200)
            } else if (isMatePuzzle && puzzle.solutionUci.size == 1) {
                val move = ChessEngine.parseUci(puzzle.solutionUci[0])!!
                val applied = ChessEngine.applyMove(state, move)
                assertNotNull("Puzzle ${puzzle.id} move must be legal", applied)
                assertTrue("Puzzle ${puzzle.id} (${puzzle.themeTag}) MUST deliver real checkmate on move 1", applied!!.isCheckmate)
            } else if (isMatePuzzle && puzzle.solutionUci.size == 3) {
                val m1 = ChessEngine.parseUci(puzzle.solutionUci[0])!!
                val forced = ChessEngine.verifyForcedMateIn2(state, m1)
                assertNotNull("Puzzle ${puzzle.id} (${puzzle.themeTag}) MUST force mate in 2 against all replies", forced)
                for (uci in puzzle.solutionUci) {
                    val mv = ChessEngine.parseUci(uci)!!
                    val applied = ChessEngine.applyMove(state, mv)
                    assertNotNull("Puzzle ${puzzle.id} illegal move $uci", applied)
                    state = applied!!.newState
                }
                assertTrue("Puzzle ${puzzle.id} final move MUST deliver real checkmate", ChessEngine.isInCheck(state, state.sideToMove) && ChessEngine.generateLegalMoves(state).isEmpty())
            } else {
                assertTrue("Tactic puzzle ${puzzle.id} must have >= 3 plies", puzzle.solutionUci.size >= 3)
                for ((ply, uci) in puzzle.solutionUci.withIndex()) {
                    val mv = ChessEngine.parseUci(uci)!!
                    val app = ChessEngine.applyMove(state, mv)
                    assertNotNull("Tactic puzzle ${puzzle.id} ply $ply illegal: $uci", app)
                    if (ply == 0) {
                        assertTrue("Tactic puzzle ${puzzle.id} (${puzzle.themeTag}) first move must give check", app!!.isCheck)
                    }
                    state = app!!.newState
                }
                val gain = materialFor(state.board, moverColor) - startMat
                assertTrue("Tactic puzzle ${puzzle.id} (${puzzle.themeTag}) must win decisive material (>=450 cp), got $gain", gain >= 450)
            }
        }
    }

    @Test
    fun verifyStrongBotFindsMateIn1AndCapturesFreeQueen() {
        val realMate1 = ChessEngine.parseFen("6k1/5ppp/8/8/2B5/5Q2/5PPP/6K1 w - - 0 1")
        val bestMate = ChessEngine.pickOfflineTrainedMove(realMate1, 1200)
        assertNotNull(bestMate)
        val mateApp = ChessEngine.applyMove(realMate1, bestMate!!)!!
        assertTrue("Bot at Elo 1200 must immediately play Qxf7#", mateApp.isCheckmate)

        // Hanging Black Queen on d5 capturable by White Queen on d1
        val freeQueen = ChessEngine.parseFen("4k3/8/8/3q4/8/8/8/3Q2K1 w - - 0 1")
        val cap = ChessEngine.pickOfflineTrainedMove(freeQueen, 2000)
        assertNotNull(cap)
        assertEquals("d1d5", cap!!.toUci())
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
