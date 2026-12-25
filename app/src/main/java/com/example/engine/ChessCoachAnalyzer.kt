package com.example.engine

import com.example.i18n.LocalizedStrings
import com.example.model.AppLanguage
import com.example.model.MoveBadge
import kotlin.math.abs

enum class TacticalEvent {
    CHECKMATE,
    EN_PASSANT,
    CASTLE,
    PROMOTION,
    MISSED_MATE,
    LEFT_HANGING,
    ALLOWED_FORK_OR_LOSS,
    MISSED_CAPTURE,
    DELIVERED_FORK,
    WON_MATERIAL,
    PASSED_PAWN_PUSH,
    CENTER_CONTROL,
    CHECK,
    OPENING_BOOK,
    BRILLIANT_SAC,
    NONE
}

data class LocalMoveAnalysis(
    val event: TacticalEvent,
    val pieceNameKey: String? = null,
    val targetPieceKey: String? = null,
    val bestSan: String? = null,
    val openingName: String? = null,
    val evalDeltaCp: Int = 0
)

object ChessCoachAnalyzer {

    val BOOK_OPENING_MOVES: Map<String, Set<String>> = mapOf(
        // Starting position
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -" to setOf("e2e4", "d2d4", "c2c4", "g1f3", "b1c3", "g2g3"),

        // After 1.e4
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq -" to setOf("e7e5", "c7c5", "e7e6", "c7c6", "d7d5", "g8f6", "d7d6", "g7g6"),
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3" to setOf("e7e5", "c7c5", "e7e6", "c7c6", "d7d5", "g8f6", "d7d6", "g7g6"),

        // After 1.d4
        "rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR b KQkq -" to setOf("d7d5", "g8f6", "e7e6", "f7f5", "c7c5", "g7g6"),
        "rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR b KQkq d3" to setOf("d7d5", "g8f6", "e7e6", "f7f5", "c7c5", "g7g6"),

        // After 1.c4 / 1.Nf3
        "rnbqkbnr/pppppppp/8/8/2P5/8/PP1PPPPP/RNBQKBNR b KQkq -" to setOf("e7e5", "c7c5", "g8f6", "e7e6", "g7g6"),
        "rnbqkbnr/pppppppp/8/8/2P5/8/PP1PPPPP/RNBQKBNR b KQkq c3" to setOf("e7e5", "c7c5", "g8f6", "e7e6", "g7g6"),
        "rnbqkbnr/pppppppp/8/8/8/5N2/PPPPPPPP/RNBQKB1R b KQkq -" to setOf("d7d5", "g8f6", "c7c5", "e7e6"),

        // 1.e4 e5
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to setOf("g1f3", "b1c3", "f2f4", "f1c4", "d2d4"),
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6" to setOf("g1f3", "b1c3", "f2f4", "f1c4", "d2d4"),
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq -" to setOf("b8c6", "g8f6", "d7d6"),
        "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq -" to setOf("f1b5", "f1c4", "d2d4", "b1c3", "c2c3"),

        // Italian / Ruy Lopez / Scotch
        "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R b KQkq -" to setOf("f8c5", "g8f6", "f8e7", "d7d6"),
        "r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq -" to setOf("c2c3", "d2d3", "b2b4", "e1g1", "b1c3"),
        "r1bqkbnr/pppp1ppp/2n5/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R b KQkq -" to setOf("a7a6", "g8f6", "f8c5", "d7d6", "f7f5"),
        "r1bqkbnr/1ppp1ppp/p1n5/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R w KQkq -" to setOf("b5a4", "b5c6"),
        "r1bqkbnr/1ppp1ppp/p1n5/4p3/B3P3/5N2/PPPP1PPP/RNBQK2R b KQkq -" to setOf("g8f6", "d7d6", "b7b5", "f8e7"),
        "r1bqkbnr/pppp1ppp/2n5/4p3/3PP3/5N2/PPP2PPP/RNBQKB1R b KQkq -" to setOf("e5d4", "d7d6"),
        "r1bqkbnr/pppp1ppp/2n5/8/3pP3/5N2/PPP2PPP/RNBQKB1R w KQkq -" to setOf("f3d4", "c2c3"),

        // Petrov Defense
        "rnbqkb1r/pppp1ppp/5n2/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq -" to setOf("f3e5", "d2d4", "b1c3"),

        // Sicilian Defense
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to setOf("g1f3", "b1c3", "c2c3", "d2d4"),
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq c6" to setOf("g1f3", "b1c3", "c2c3", "d2d4"),
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq -" to setOf("d7d6", "b8c6", "e7e6", "g7g6"),
        "rnbqkbnr/pp2pppp/3p4/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq -" to setOf("d2d4", "f1b5", "c2c3", "b1c3"),
        "rnbqkbnr/pp2pppp/3p4/2p5/3PP3/5N2/PPP2PPP/RNBQKB1R b KQkq -" to setOf("c5d4"),
        "rnbqkbnr/pp2pppp/3p4/8/3NP3/8/PPP2PPP/RNBQKB1R b KQkq -" to setOf("g8f6"),
        "rnbqkb1r/pp2pppp/3p1n2/8/3NP3/8/PPP2PPP/RNBQKB1R w KQkq -" to setOf("b1c3"),
        "r1bqkbnr/pp1ppppp/2n5/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq -" to setOf("d2d4", "f1b5", "b1c3"),

        // French & Caro-Kann & Scandinavian
        "rnbqkbnr/pppp1ppp/4p3/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to setOf("d2d4", "g1f3", "d2d3"),
        "rnbqkbnr/ppp2ppp/4p3/3p4/3PP3/8/PPP2PPP/RNBQKBNR w KQkq -" to setOf("b1c3", "b1d2", "e4e5", "e4d5"),
        "rnbqkbnr/pp1ppppp/2p5/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to setOf("d2d4", "b1c3", "g1f3"),
        "rnbqkbnr/pp2pppp/2p5/3p4/3PP3/8/PPP2PPP/RNBQKBNR w KQkq -" to setOf("b1c3", "b1d2", "e4e5", "e4d5"),
        "rnbqkbnr/ppp1pppp/8/3p4/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to setOf("e4d5", "b1c3"),
        "rnbqkbnr/ppp1pppp/8/3P4/8/8/PPPP1PPP/RNBQKBNR b KQkq -" to setOf("d8d5", "g8f6"),

        // Queen's Gambit / Slav / London / King's Indian / Nimzo-Indian
        "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w KQkq -" to setOf("c2c4", "g1f3", "c1f4", "b1c3"),
        "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w KQkq d6" to setOf("c2c4", "g1f3", "c1f4", "b1c3"),
        "rnbqkbnr/ppp1pppp/8/3p4/2PP4/8/PP2PPPP/RNBQKBNR b KQkq -" to setOf("e7e6", "c7c6", "d5c4", "g8f6"),
        "rnbqkbnr/ppp1pppp/8/3p4/2PP4/8/PP2PPPP/RNBQKBNR b KQkq c3" to setOf("e7e6", "c7c6", "d5c4", "g8f6"),
        "rnbqkbnr/ppp2ppp/4p3/3p4/2PP4/8/PP2PPPP/RNBQKBNR w KQkq -" to setOf("b1c3", "g1f3", "c4d5"),
        "rnbqkbnr/pp3ppp/2p1p3/3p4/2PP4/2N5/PP2PPPP/R1BQKBNR w KQkq -" to setOf("g1f3", "e2e3"),
        "rnbqkb1r/pppppppp/5n2/8/3P4/8/PPP1PPPP/RNBQKBNR w KQkq -" to setOf("c2c4", "g1f3", "c1f4"),
        "rnbqkb1r/pppppppp/5n2/8/2PP4/8/PP2PPPP/RNBQKBNR b KQkq -" to setOf("e7e6", "g7g6", "c7c5", "d7d5"),
        "rnbqkb1r/pppp1p1p/5np1/8/2PP4/8/PP2PPPP/RNBQKBNR w KQkq -" to setOf("b1c3", "g1f3"),
        "rnbqkb1r/ppp1pppp/5n2/8/3P1B2/8/PPP1PPPP/RN1QKBNR b KQkq -" to setOf("d7d5", "g7g6", "e7e6", "c7c5"),
        "rnbqkbnr/ppp1pppp/8/3p4/3P1B2/8/PPP1PPPP/RN1QKBNR b KQkq -" to setOf("g8f6", "c7c5", "e7e6", "c8f5"),
        "rnbqkb1r/pppp1ppp/4pn2/8/2PP4/8/PP2PPPP/RNBQKBNR w KQkq -" to setOf("b1c3", "g1f3", "g2g3"),
        "rnbqkb1r/pppp1ppp/4pn2/8/2PP4/2N5/PP2PPPP/R1BQKBNR b KQkq -" to setOf("f8b4", "d7d5", "c7c5"),
        "rnbqkb1r/pppppp1p/5np1/8/2PP4/2N5/PP2PPPP/R1BQKBNR b KQkq -" to setOf("f8g7", "d7d5"),
        "rnbqk2r/ppppppbp/5np1/8/2PP4/2N5/PP2PPPP/R1BQKBNR w KQkq -" to setOf("e2e4", "g1f3", "g2g3")
    )

    fun detectOpeningName(sanHistory: List<String>): String? {
        if (sanHistory.isEmpty()) return null
        val joined = sanHistory.take(8).joinToString(" ")
        return when {
            joined.startsWith("e4 e5 Nf3 Nc6 Bb5") -> "Ruy Lopez"
            joined.startsWith("e4 e5 Nf3 Nc6 Bc4 Bc5 c3") -> "Giuoco Piano"
            joined.startsWith("e4 e5 Nf3 Nc6 Bc4") -> "Italian Game"
            joined.startsWith("e4 e5 Nf3 Nc6 d4") -> "Scotch Game"
            joined.startsWith("e4 e5 Nf3 Nc6 Nc3") -> "Four Knights"
            joined.startsWith("e4 e5 Nf3 Nf6") -> "Petrov Defense"
            joined.startsWith("e4 e5 Nf3 d6") -> "Philidor Defense"
            joined.startsWith("e4 e5 f4") -> "King's Gambit"
            joined.startsWith("e4 c5 Nf3 d6 d4 cxd4 Nxd4 Nf6 Nc3 a6") -> "Sicilian Najdorf"
            joined.startsWith("e4 c5 Nf3 d6 d4 cxd4 Nxd4 Nf6 Nc3 g6") -> "Sicilian Dragon"
            joined.startsWith("e4 c5") -> "Sicilian Defense"
            joined.startsWith("e4 e6") -> "French Defense"
            joined.startsWith("e4 c6") -> "Caro-Kann Defense"
            joined.startsWith("e4 d5") -> "Scandinavian Defense"
            joined.startsWith("e4 Nf6") -> "Alekhine Defense"
            joined.startsWith("e4 d6") -> "Pirc Defense"
            joined.startsWith("d4 d5 c4 dxc4") -> "Queen's Gambit Accepted"
            joined.startsWith("d4 d5 c4 e6") -> "Queen's Gambit Declined"
            joined.startsWith("d4 d5 c4 c6") -> "Slav Defense"
            joined.startsWith("d4 d5 c4") -> "Queen's Gambit"
            joined.startsWith("d4 d5 Bf4") || joined.startsWith("d4 Nf6 Bf4") -> "London System"
            joined.startsWith("d4 Nf6 c4 e6 Nc3 Bb4") -> "Nimzo-Indian"
            joined.startsWith("d4 Nf6 c4 g6 Nc3 d5") -> "Grünfeld Defense"
            joined.startsWith("d4 Nf6 c4 g6") -> "King's Indian"
            joined.startsWith("d4 f5") -> "Dutch Defense"
            joined.startsWith("c4") -> "English Opening"
            joined.startsWith("Nf3") -> "Réti Opening"
            joined.startsWith("e4") -> "King's Pawn"
            joined.startsWith("d4") -> "Queen's Pawn"
            else -> null
        }
    }

    private fun pieceKey(code: Int): String = when (abs(code)) {
        1 -> "pawn"
        2 -> "knight"
        3 -> "bishop"
        4 -> "rook"
        5 -> "queen"
        6 -> "king"
        else -> "piece"
    }

    private fun pieceVal(code: Int): Int = when (abs(code)) {
        1 -> 100; 2 -> 320; 3 -> 335; 4 -> 500; 5 -> 900; else -> 0
    }

    /**
     * Checks whether the piece that just landed on [sq] now simultaneously attacks
     * 2+ valuable enemy targets (King or pieces worth >= 300cp that are undefended or higher value).
     */
    private fun isForkDelivered(state: ChessState, moverSq: Int, moverColor: PieceColor): Boolean {
        val moverCode = state.board[moverSq]
        val moverVal = pieceVal(moverCode)
        val moves = ChessEngine.legalMovesFrom(
            state.copy(sideToMove = moverColor),
            moverSq
        )
        var valuableTargets = 0
        for (m in moves) {
            val target = state.board[m.to]
            if (target == 0 || (target > 0) == (moverColor == PieceColor.WHITE)) continue
            val tVal = pieceVal(target)
            if (abs(target) == PieceType.KING.value) {
                valuableTargets++
            } else if (tVal >= 300) {
                val defended = ChessEngine.isSquareAttacked(state.board, m.to, moverColor.opposite())
                if (!defended || tVal > moverVal + 50) valuableTargets++
            }
        }
        return valuableTargets >= 2
    }

    /**
     * Performs a 100% local, zero-API tactical & positional analysis of the player's move.
     */
    fun analyzeMoveLocally(
        stateBefore: ChessState,
        applied: AppliedMove,
        badge: MoveBadge,
        bestMoveBefore: ChessMove?,
        bestSan: String?,
        openingName: String?,
        evalBeforeForPlayer: Int,
        evalAfterForPlayer: Int
    ): LocalMoveAnalysis {
        val moverColor = stateBefore.sideToMove
        val movedPiece = stateBefore.board[applied.move.from]
        val capturedPiece = applied.capturedPiece
        val delta = evalAfterForPlayer - evalBeforeForPlayer

        if (applied.isCheckmate) return LocalMoveAnalysis(TacticalEvent.CHECKMATE, bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)
        if (applied.isEnPassant) return LocalMoveAnalysis(TacticalEvent.EN_PASSANT, bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)
        if (applied.isCastleKingSide || applied.isCastleQueenSide) return LocalMoveAnalysis(TacticalEvent.CASTLE, bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)
        if (applied.isPromotion) return LocalMoveAnalysis(TacticalEvent.PROMOTION, bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)

        // Blunder / Mistake concrete reasons
        if (badge == MoveBadge.BLUNDER || badge == MoveBadge.MISTAKE) {
            // Did player miss an immediate checkmate?
            if (bestMoveBefore != null && ChessEngine.findMateIn1(stateBefore) != null) {
                return LocalMoveAnalysis(TacticalEvent.MISSED_MATE, bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)
            }
            // Did player leave the moved piece hanging/attacked by a weaker piece or undefended?
            val isMovedAttacked = ChessEngine.isSquareAttacked(applied.newState.board, applied.move.to, moverColor.opposite())
            val isMovedDefended = ChessEngine.isSquareAttacked(applied.newState.board, applied.move.to, moverColor)
            if (isMovedAttacked && !isMovedDefended && pieceVal(movedPiece) >= 300) {
                return LocalMoveAnalysis(TacticalEvent.LEFT_HANGING, pieceNameKey = pieceKey(movedPiece), bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)
            }
            // Did player miss capturing a high-value piece?
            if (bestMoveBefore != null && stateBefore.board[bestMoveBefore.to] != 0 &&
                pieceVal(stateBefore.board[bestMoveBefore.to]) >= 300
            ) {
                return LocalMoveAnalysis(
                    TacticalEvent.MISSED_CAPTURE,
                    targetPieceKey = pieceKey(stateBefore.board[bestMoveBefore.to]),
                    bestSan = bestSan,
                    openingName = openingName,
                    evalDeltaCp = delta
                )
            }
            return LocalMoveAnalysis(TacticalEvent.ALLOWED_FORK_OR_LOSS, bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)
        }

        if (badge == MoveBadge.BOOK) {
            return LocalMoveAnalysis(TacticalEvent.OPENING_BOOK, openingName = openingName, evalDeltaCp = delta)
        }

        if (badge == MoveBadge.BRILLIANT) {
            return LocalMoveAnalysis(TacticalEvent.BRILLIANT_SAC, bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)
        }

        // Did player deliver a fork?
        if (isForkDelivered(applied.newState, applied.move.to, moverColor)) {
            return LocalMoveAnalysis(TacticalEvent.DELIVERED_FORK, pieceNameKey = pieceKey(movedPiece), bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)
        }

        // Clean capture of a valuable piece
        if (capturedPiece != 0 && pieceVal(capturedPiece) >= 300 && pieceVal(capturedPiece) >= pieceVal(movedPiece) - 50) {
            return LocalMoveAnalysis(TacticalEvent.WON_MATERIAL, targetPieceKey = pieceKey(capturedPiece), bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)
        }

        // Passed pawn push in late middle/endgame
        if (abs(movedPiece) == PieceType.PAWN.value) {
            val r = ChessEngine.rowOf(applied.move.to)
            val c = ChessEngine.colOf(applied.move.to)
            if ((moverColor == PieceColor.WHITE && r <= 2) || (moverColor == PieceColor.BLACK && r >= 5)) {
                return LocalMoveAnalysis(TacticalEvent.PASSED_PAWN_PUSH, openingName = openingName, evalDeltaCp = delta)
            }
            if (r in 3..4 && c in 3..4) {
                return LocalMoveAnalysis(TacticalEvent.CENTER_CONTROL, openingName = openingName, evalDeltaCp = delta)
            }
        }

        if (applied.isCheck) {
            return LocalMoveAnalysis(TacticalEvent.CHECK, openingName = openingName, evalDeltaCp = delta)
        }

        return LocalMoveAnalysis(TacticalEvent.NONE, bestSan = bestSan, openingName = openingName, evalDeltaCp = delta)
    }

    fun formatFeedback(
        analysis: LocalMoveAnalysis,
        badge: MoveBadge,
        lang: AppLanguage,
        s: LocalizedStrings,
        pickVaried: (List<String>) -> String
    ): String {
        val pieceLabel = analysis.pieceNameKey?.let { localizePiece(it, lang) } ?: ""
        val targetLabel = analysis.targetPieceKey?.let { localizePiece(it, lang) } ?: ""
        val best = analysis.bestSan

        return when (analysis.event) {
            TacticalEvent.CHECKMATE -> s.checkmateWin
            TacticalEvent.EN_PASSANT -> s.enPassantLesson
            TacticalEvent.CASTLE -> s.castleLesson
            TacticalEvent.PROMOTION -> s.promoLesson
            TacticalEvent.MISSED_MATE -> when (lang) {
                AppLanguage.TURKISH -> "Şah mat fırsatını kaçırdın! ${best ?: ""} ile hemen mat vardı."
                AppLanguage.RUSSIAN -> "Вы упустили мат! Ход ${best ?: ""} сразу ставил мат."
                AppLanguage.ENGLISH -> "You missed a forced mate! ${best ?: ""} finished the game right away."
            }
            TacticalEvent.LEFT_HANGING -> when (lang) {
                AppLanguage.TURKISH -> "$pieceLabel korumasız kaldı! ${if (best != null) "$best daha güvenliydi." else "Tehditlere dikkat et."}"
                AppLanguage.RUSSIAN -> "Фигура ($pieceLabel) осталась без защиты! ${if (best != null) "$best было надёжнее." else "Следите за угрозами."}"
                AppLanguage.ENGLISH -> "Your $pieceLabel is left hanging! ${if (best != null) "$best kept everything safe." else "Watch undefended pieces."}"
            }
            TacticalEvent.MISSED_CAPTURE -> when (lang) {
                AppLanguage.TURKISH -> "Ücretsiz $targetLabel alma şansını kaçırdın! ${if (best != null) "$best kazançlıydı." else ""}".trim()
                AppLanguage.RUSSIAN -> "Вы упустили шанс забрать $targetLabel! ${if (best != null) "$best выигрывал материал." else ""}".trim()
                AppLanguage.ENGLISH -> "You missed winning the $targetLabel! ${if (best != null) "$best grabbed the advantage." else ""}".trim()
            }
            TacticalEvent.ALLOWED_FORK_OR_LOSS -> {
                if (badge == MoveBadge.BLUNDER) s.fallbackBlunder(best) else s.fallbackMistake(best)
            }
            TacticalEvent.DELIVERED_FORK -> when (lang) {
                AppLanguage.TURKISH -> "Harika çatal! $pieceLabel aynı anda iki hedefi birden tehdit ediyor."
                AppLanguage.RUSSIAN -> "Отличная вилка! Фигура ($pieceLabel) атакует сразу две цели."
                AppLanguage.ENGLISH -> "Great fork! Your $pieceLabel attacks two targets at once."
            }
            TacticalEvent.WON_MATERIAL -> when (lang) {
                AppLanguage.TURKISH -> "Keskin taktik! $targetLabel kazanarak öne geçtin."
                AppLanguage.RUSSIAN -> "Точная тактика! Вы выиграли $targetLabel."
                AppLanguage.ENGLISH -> "Sharp tactic! Winning the $targetLabel boosts your advantage."
            }
            TacticalEvent.PASSED_PAWN_PUSH -> when (lang) {
                AppLanguage.TURKISH -> "Tehlikeli geçer piyon! Terfiye çok yaklaştı."
                AppLanguage.RUSSIAN -> "Опасная проходная пешка! Она близка к превращению."
                AppLanguage.ENGLISH -> "Strong passed pawn! It's marching dangerously close to promotion."
            }
            TacticalEvent.CENTER_CONTROL -> when (lang) {
                AppLanguage.TURKISH -> "Merkezi kontrol etmek taşlarına alan ve güç kazandırır."
                AppLanguage.RUSSIAN -> "Контроль центра даёт фигурам пространство и активность."
                AppLanguage.ENGLISH -> "Strong center control gives your pieces room to maneuver."
            }
            TacticalEvent.OPENING_BOOK -> {
                if (analysis.openingName != null) {
                    when (lang) {
                        AppLanguage.TURKISH -> "${analysis.openingName}: ${pickVaried(s.fallbackBookPool)}"
                        AppLanguage.RUSSIAN -> "${analysis.openingName}: ${pickVaried(s.fallbackBookPool)}"
                        AppLanguage.ENGLISH -> "${analysis.openingName}: ${pickVaried(s.fallbackBookPool)}"
                    }
                } else pickVaried(s.fallbackBookPool)
            }
            TacticalEvent.BRILLIANT_SAC -> s.fallbackBrilliant
            TacticalEvent.CHECK -> pickVaried(s.fallbackCheckPool)
            TacticalEvent.NONE -> when (badge) {
                MoveBadge.GOOD -> pickVaried(s.fallbackGoodPool)
                MoveBadge.MISTAKE -> s.fallbackMistake(best)
                MoveBadge.BLUNDER -> s.fallbackBlunder(best)
                else -> pickVaried(s.fallbackNormalPool)
            }
        }
    }

    private fun localizePiece(key: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.TURKISH -> when (key) {
            "pawn" -> "piyon"; "knight" -> "at"; "bishop" -> "fil"
            "rook" -> "kale"; "queen" -> "vezir"; "king" -> "şah"; else -> "taş"
        }
        AppLanguage.RUSSIAN -> when (key) {
            "pawn" -> "пешка"; "knight" -> "конь"; "bishop" -> "слон"
            "rook" -> "ладья"; "queen" -> "ферзь"; "king" -> "король"; else -> "фигура"
        }
        AppLanguage.ENGLISH -> key
    }
}
