package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BotMatPreferences
import com.example.engine.AppliedMove
import com.example.engine.ChessCoachAnalyzer
import com.example.engine.ChessEngine
import com.example.engine.ChessMove
import com.example.engine.ChessState
import com.example.engine.PieceColor
import com.example.engine.PieceType
import com.example.engine.PuzzleBank
import com.example.i18n.LocalizedStrings
import com.example.i18n.Strings
import com.example.model.AppLanguage
import com.example.model.AvatarConfig
import com.example.model.BoardTheme
import com.example.model.BotMatSettings
import com.example.model.CoachType
import com.example.model.GameMode
import com.example.model.MainTab
import com.example.model.MoveArrow
import com.example.model.MoveBadge
import com.example.model.PuzzleItem
import com.example.net.CountryDetector
import com.example.net.P2pStatus
import com.example.net.PeerIdentity
import com.example.net.PeerMatchmakingManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

data class PendingPromotion(val from: Int, val to: Int, val color: PieceColor)

data class ActiveGameUiState(
    val mode: GameMode = GameMode.BOT,
    val chessState: ChessState = ChessEngine.initialState(),
    val playerColor: PieceColor = PieceColor.WHITE,
    val selectedSquare: Int? = null,
    val legalTargets: Set<Int> = emptySet(),
    val lastMove: Pair<Int, Int>? = null,
    val moveBadge: Pair<Int, MoveBadge>? = null,
    val arrows: List<MoveArrow> = emptyList(),
    val sanHistory: List<String> = emptyList(),
    val speechMessage: String = "",
    val speechSubtitle: String? = null,
    val isAiThinking: Boolean = false,
    val isGameOver: Boolean = false,
    val gameOverMessage: String? = null,
    val pendingPromotion: PendingPromotion? = null,
    val showGearDialog: Boolean = false,
    val puzzle: PuzzleItem? = null,
    val puzzleStepIndex: Int = 0,
    val puzzleSolved: Boolean = false,
    val puzzleFailed: Boolean = false,
    val myName: String = "",
    val myCountryCode: String = "UN",
    val opponentName: String = "",
    val opponentCountryCode: String = "UN",
    val isHost: Boolean = false
)

class BotMatViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = BotMatPreferences(application)
    val p2pManager = PeerMatchmakingManager(application)

    private val _settings = MutableStateFlow(prefs.load())
    val settings: StateFlow<BotMatSettings> = _settings.asStateFlow()

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _activeGame = MutableStateFlow<ActiveGameUiState?>(null)
    val activeGame: StateFlow<ActiveGameUiState?> = _activeGame.asStateFlow()

    private val _isOnlineScreenOpen = MutableStateFlow(false)
    val isOnlineScreenOpen: StateFlow<Boolean> = _isOnlineScreenOpen.asStateFlow()

    private val _isBotSetupOpen = MutableStateFlow(false)
    val isBotSetupOpen: StateFlow<Boolean> = _isBotSetupOpen.asStateFlow()

    private val _localCountryCode = MutableStateFlow(CountryDetector.detectCountryCode(application))
    val localCountryCode: StateFlow<String> = _localCountryCode.asStateFlow()

    val p2pStatus: StateFlow<P2pStatus> = p2pManager.status
    val puzzles: List<PuzzleItem> get() = PuzzleBank.allPuzzles

    private var botJob: Job? = null
    private var hintJob: Job? = null
    private var movesSinceLastBotComment = 0
    private var lastCommentText = ""

    init {
        p2pManager.onColorAssigned = { isHost, peer ->
            viewModelScope.launch {
                val color = if (isHost) PieceColor.WHITE else PieceColor.BLACK
                _isOnlineScreenOpen.value = false
                startOnlineGame(color, isHost, peer)
            }
        }
        p2pManager.onPeerIdentityUpdated = { peer ->
            viewModelScope.launch {
                _activeGame.update { g ->
                    if (g?.mode == GameMode.ONLINE) {
                        g.copy(opponentName = peer.name, opponentCountryCode = peer.countryCode)
                    } else g
                }
            }
        }
        p2pManager.onMoveReceived = { uci -> viewModelScope.launch { handleRemoteMove(uci) } }
        p2pManager.onResignReceived = {
            viewModelScope.launch {
                val s = Strings.of(_settings.value.language)
                _activeGame.update { g -> g?.copy(isGameOver = true, gameOverMessage = s.opponentResigned, speechMessage = s.opponentResigned) }
            }
        }
    }

    private fun saveSettings(updated: BotMatSettings) {
        _settings.value = updated
        prefs.save(updated)
    }

    fun selectTab(tab: MainTab) { _activeTab.value = tab }

    fun refreshCountryCode() {
        _localCountryCode.value = CountryDetector.detectCountryCode(getApplication())
    }

    fun setLanguage(lang: AppLanguage) { saveSettings(_settings.value.copy(language = lang)) }
    fun setBoardTheme(theme: BoardTheme) { saveSettings(_settings.value.copy(boardTheme = theme)) }
    fun setCoach(coach: CoachType) { saveSettings(_settings.value.copy(selectedCoach = coach)) }
    fun setBotElo(elo: Int) { saveSettings(_settings.value.copy(botElo = elo.coerceIn(1, 2500))) }
    fun updateBotAvatar(avatar: AvatarConfig) { saveSettings(_settings.value.copy(botAvatar = avatar)) }
    fun updateCoachAvatar(coach: CoachType, avatar: AvatarConfig) {
        val map = _settings.value.coachAvatars.toMutableMap()
        map[coach] = avatar
        saveSettings(_settings.value.copy(coachAvatars = map))
    }

    fun toggleSuggestions(enabled: Boolean) {
        saveSettings(_settings.value.copy(showSuggestions = enabled))
        refreshArrows()
    }

    fun toggleThreats(enabled: Boolean) {
        saveSettings(_settings.value.copy(showThreats = enabled))
        refreshArrows()
    }

    fun toggleMoveSymbols(enabled: Boolean) { saveSettings(_settings.value.copy(showMoveSymbols = enabled)) }
    fun setGearDialogVisible(visible: Boolean) { _activeGame.update { it?.copy(showGearDialog = visible) } }

    fun openBotSetup() { _isBotSetupOpen.value = true }
    fun closeBotSetup() { _isBotSetupOpen.value = false }

    fun openOnlineMatchmaking() {
        refreshCountryCode()
        _isOnlineScreenOpen.value = true
    }

    fun startOnlineSearch(playerName: String) {
        val s = Strings.of(_settings.value.language)
        val cleanName = playerName.replace(Regex("[\\r\\n\\t~]"), " ").trim().take(20).ifBlank { s.defaultPlayerName }
        saveSettings(_settings.value.copy(playerName = cleanName))
        refreshCountryCode()
        p2pManager.startAutoMatch(cleanName, _localCountryCode.value)
    }

    fun cancelOnlineMatchmaking() {
        p2pManager.stop()
        _isOnlineScreenOpen.value = false
    }

    private fun startOnlineGame(playerColor: PieceColor, isHost: Boolean, peer: PeerIdentity) {
        val cfg = _settings.value
        val s = Strings.of(cfg.language)
        val myName = cfg.playerName.trim().ifBlank { s.defaultPlayerName }
        _activeGame.value = ActiveGameUiState(
            mode = GameMode.ONLINE,
            chessState = ChessEngine.initialState(),
            playerColor = playerColor,
            speechMessage = if (playerColor == PieceColor.WHITE) s.youPlayWhite else s.youPlayBlack,
            myName = myName,
            myCountryCode = _localCountryCode.value,
            opponentName = peer.name.ifBlank { s.opponentLabel },
            opponentCountryCode = peer.countryCode.ifBlank { "UN" },
            isHost = isHost
        )
    }

    private fun handleRemoteMove(uci: String) {
        val game = _activeGame.value ?: return
        if (game.mode != GameMode.ONLINE || game.isGameOver) return
        val move = ChessEngine.parseUci(uci) ?: return
        val applied = ChessEngine.applyMove(game.chessState, move) ?: return
        val s = Strings.of(_settings.value.language)
        val overMsg = computeGameOverMessage(applied, game.playerColor, s)
        _activeGame.value = game.copy(
            chessState = applied.newState, selectedSquare = null, legalTargets = emptySet(),
            lastMove = move.from to move.to, sanHistory = game.sanHistory + applied.san,
            isGameOver = applied.isGameOver, gameOverMessage = overMsg,
            speechMessage = overMsg ?: if (applied.isCheck) s.checkLabel else s.yourTurn
        )
    }

    fun startBotGame(selectedSide: PieceColor?) {
        botJob?.cancel()
        _isBotSetupOpen.value = false
        movesSinceLastBotComment = 0
        lastCommentText = ""
        val cfg = _settings.value
        val s = Strings.of(cfg.language)
        val playerColor = selectedSide ?: if (Random.nextBoolean()) PieceColor.WHITE else PieceColor.BLACK
        _activeGame.value = ActiveGameUiState(
            mode = GameMode.BOT,
            chessState = ChessEngine.initialState(),
            playerColor = playerColor,
            speechMessage = s.botDefaultGreeting,
            speechSubtitle = "Elo ${cfg.botElo}"
        )
        refreshArrows()
        if (playerColor == PieceColor.BLACK) {
            triggerBotTurn(feedback = null, isNotableEvent = false)
        }
    }

    fun startLearnGame() {
        botJob?.cancel()
        lastCommentText = ""
        val cfg = _settings.value
        val s = Strings.of(cfg.language)
        _activeGame.value = ActiveGameUiState(
            mode = GameMode.LEARN,
            chessState = ChessEngine.initialState(),
            playerColor = PieceColor.WHITE,
            speechMessage = s.coachDefaultGreeting,
            speechSubtitle = "${s.coachName(cfg.selectedCoach)} • ${s.learnCoachBadge}"
        )
        refreshArrows()
    }

    fun startPuzzle(puzzle: PuzzleItem) {
        botJob?.cancel()
        val s = Strings.of(_settings.value.language)
        val state = ChessEngine.parseFen(puzzle.fen)
        _activeGame.value = ActiveGameUiState(
            mode = GameMode.PUZZLE,
            chessState = state,
            playerColor = state.sideToMove,
            puzzle = puzzle,
            speechMessage = if (state.sideToMove == PieceColor.WHITE) s.whiteToMove else s.blackToMove,
            speechSubtitle = "${s.puzzleNumber(puzzle.id)} • ${s.difficultyName(puzzle.difficulty)}"
        )
    }

    fun startNextPuzzle() {
        val currentId = _activeGame.value?.puzzle?.id ?: 0
        startPuzzle(puzzles.firstOrNull { it.id == currentId + 1 } ?: puzzles.first())
    }

    fun retryCurrentPuzzle() { _activeGame.value?.puzzle?.let { startPuzzle(it) } }

    fun showPuzzleHint() {
        val game = _activeGame.value ?: return
        val move = game.puzzle?.solutionUci?.getOrNull(game.puzzleStepIndex)?.let { ChessEngine.parseUci(it) } ?: return
        _activeGame.update { it?.copy(arrows = listOf(MoveArrow(move.from, move.to, false))) }
    }

    fun resignGame() {
        botJob?.cancel()
        val game = _activeGame.value ?: return
        val s = Strings.of(_settings.value.language)
        if (game.mode == GameMode.ONLINE) { p2pManager.sendResign(); p2pManager.stop() }
        _activeGame.value = game.copy(isGameOver = true, gameOverMessage = s.resignedLoss, speechMessage = s.resignedLoss)
    }

    fun closeGame() {
        botJob?.cancel()
        hintJob?.cancel()
        if (_activeGame.value?.mode == GameMode.ONLINE) p2pManager.stop()
        _activeGame.value = null
    }

    fun onSquareTapped(square: Int) {
        val game = _activeGame.value ?: return
        if (game.isGameOver || game.isAiThinking || game.pendingPromotion != null || game.puzzleSolved) return
        if (game.chessState.sideToMove != game.playerColor) return
        val currentSel = game.selectedSquare
        if (currentSel != null && square in game.legalTargets) {
            val isPromo = game.chessState.typeAt(currentSel) == PieceType.PAWN && ChessEngine.rowOf(square).let { it == 0 || it == 7 }
            if (isPromo) _activeGame.value = game.copy(pendingPromotion = PendingPromotion(currentSel, square, game.playerColor))
            else executePlayerMove(ChessMove(currentSel, square))
            return
        }
        if (game.chessState.board[square] != 0 && game.chessState.colorAt(square) == game.playerColor) {
            _activeGame.value = game.copy(selectedSquare = square, legalTargets = ChessEngine.legalMovesFrom(game.chessState, square).map { it.to }.toSet())
        } else {
            _activeGame.value = game.copy(selectedSquare = null, legalTargets = emptySet())
        }
    }

    fun onPieceDragged(from: Int, to: Int) {
        val game = _activeGame.value ?: return
        if (game.isGameOver || game.isAiThinking || game.pendingPromotion != null || game.puzzleSolved) return
        if (game.chessState.sideToMove != game.playerColor) return
        if (game.chessState.board[from] == 0 || game.chessState.colorAt(from) != game.playerColor) return
        val legalTargets = ChessEngine.legalMovesFrom(game.chessState, from).map { it.to }.toSet()
        if (to !in legalTargets) return
        val isPromo = game.chessState.typeAt(from) == PieceType.PAWN && ChessEngine.rowOf(to).let { it == 0 || it == 7 }
        if (isPromo) {
            _activeGame.value = game.copy(pendingPromotion = PendingPromotion(from, to, game.playerColor), selectedSquare = null, legalTargets = emptySet())
        } else {
            executePlayerMove(ChessMove(from, to))
        }
    }

    fun confirmPromotion(type: PieceType) {
        val game = _activeGame.value ?: return
        val pending = game.pendingPromotion ?: return
        _activeGame.value = game.copy(pendingPromotion = null)
        executePlayerMove(ChessMove(pending.from, pending.to, type))
    }

    private fun executePlayerMove(move: ChessMove) {
        val game = _activeGame.value ?: return
        val cfg = _settings.value
        val s = Strings.of(cfg.language)
        if (game.mode == GameMode.PUZZLE) { handlePuzzleMove(game, move); return }
        val stateBefore = game.chessState
        val applied = ChessEngine.applyMove(stateBefore, move) ?: return

        if (game.mode == GameMode.ONLINE) {
            p2pManager.sendMove(applied.move.toUci())
            val overMsg = computeGameOverMessage(applied, game.playerColor, s)
            _activeGame.value = game.copy(
                chessState = applied.newState, selectedSquare = null, legalTargets = emptySet(),
                lastMove = move.from to move.to, sanHistory = game.sanHistory + applied.san,
                isGameOver = applied.isGameOver, gameOverMessage = overMsg,
                speechMessage = overMsg ?: if (applied.isCheck) s.checkLabel else s.waitingForMove
            )
            return
        }

        val newHistory = game.sanHistory + applied.san
        val overMsg = computeGameOverMessage(applied, game.playerColor, s)

        val (bestBefore, bestScoreBefore) = ChessEngine.findBestMove(stateBefore, depth = 2, timeBudgetMs = 220L)
        val badge = ChessEngine.classifyMove(stateBefore, applied.move, applied, bestBefore, bestScoreBefore)
        val bestSan = bestBefore?.let { ChessEngine.applyMove(stateBefore, it)?.san }
        val evalBefore = ChessEngine.evaluate(stateBefore) * if (game.playerColor == PieceColor.WHITE) 1 else -1
        val evalAfter = ChessEngine.evaluate(applied.newState) * if (game.playerColor == PieceColor.WHITE) 1 else -1
        val openingName = ChessEngine.detectOpeningName(newHistory)
        val localAnalysis = ChessCoachAnalyzer.analyzeMoveLocally(
            stateBefore = stateBefore,
            applied = applied,
            badge = badge,
            bestMoveBefore = bestBefore,
            bestSan = bestSan,
            openingName = openingName,
            evalBeforeForPlayer = evalBefore,
            evalAfterForPlayer = evalAfter
        )
        val feedback = ChessCoachAnalyzer.formatFeedback(
            analysis = localAnalysis,
            badge = badge,
            lang = cfg.language,
            s = s,
            pickVaried = ::pickVaried
        )

        val isNotable = applied.isEnPassant ||
            applied.isCastleKingSide ||
            applied.isCastleQueenSide ||
            applied.isPromotion ||
            applied.isCheck ||
            badge == MoveBadge.BRILLIANT ||
            badge == MoveBadge.BLUNDER ||
            badge == MoveBadge.MISTAKE

        _activeGame.value = game.copy(
            chessState = applied.newState,
            selectedSquare = null,
            legalTargets = emptySet(),
            lastMove = move.from to move.to,
            moveBadge = applied.move.to to badge,
            arrows = emptyList(),
            sanHistory = newHistory,
            isGameOver = applied.isGameOver,
            gameOverMessage = overMsg,
            speechMessage = when {
                overMsg != null -> overMsg
                game.mode == GameMode.LEARN -> feedback
                else -> ""
            },
            isAiThinking = !applied.isGameOver
        )

        if (!applied.isGameOver) {
            when (game.mode) {
                GameMode.LEARN -> triggerLearnCoachTurn(newHistory)
                else -> triggerBotTurn(feedback = feedback, isNotableEvent = isNotable)
            }
        }
    }

    private fun handlePuzzleMove(game: ActiveGameUiState, move: ChessMove) {
        val cfg = _settings.value
        val s = Strings.of(cfg.language)
        val puzzle = game.puzzle ?: return
        val expectedUci = puzzle.solutionUci.getOrNull(game.puzzleStepIndex) ?: return
        val applied = ChessEngine.applyMove(game.chessState, move) ?: return
        val userUci = applied.move.toUci()
        val matches = userUci.equals(expectedUci, true) || userUci.take(4).equals(expectedUci.take(4), true) || applied.isCheckmate
        if (!matches) {
            _activeGame.value = game.copy(
                selectedSquare = null, legalTargets = emptySet(),
                moveBadge = move.to to MoveBadge.MISTAKE,
                puzzleFailed = true, speechMessage = s.puzzleWrongMove
            )
            return
        }
        val badge = if (puzzle.isBrilliant) MoveBadge.BRILLIANT else MoveBadge.GOOD
        val nextStep = game.puzzleStepIndex + 1
        if (nextStep >= puzzle.solutionUci.size || applied.isCheckmate) {
            saveSettings(cfg.copy(solvedPuzzleIds = cfg.solvedPuzzleIds + puzzle.id))
            _activeGame.value = game.copy(
                chessState = applied.newState, selectedSquare = null, legalTargets = emptySet(),
                lastMove = move.from to move.to, moveBadge = move.to to badge, arrows = emptyList(),
                puzzleSolved = true, puzzleFailed = false,
                speechMessage = if (puzzle.isBrilliant) s.puzzleBrilliantSolved else s.puzzleSolved
            )
        } else {
            _activeGame.value = game.copy(
                chessState = applied.newState, selectedSquare = null, legalTargets = emptySet(),
                lastMove = move.from to move.to, moveBadge = move.to to badge, arrows = emptyList(),
                puzzleStepIndex = nextStep, puzzleFailed = false, speechMessage = s.thinking, isAiThinking = true
            )
            botJob = viewModelScope.launch {
                delay(520)
                val gNow = _activeGame.value ?: return@launch
                val oppApplied = puzzle.solutionUci.getOrNull(nextStep)
                    ?.let { ChessEngine.parseUci(it) }
                    ?.let { ChessEngine.applyMove(gNow.chessState, it) }
                if (oppApplied != null) {
                    _activeGame.value = gNow.copy(
                        chessState = oppApplied.newState,
                        lastMove = oppApplied.move.from to oppApplied.move.to,
                        puzzleStepIndex = nextStep + 1,
                        isAiThinking = false,
                        speechMessage = s.puzzleOpponentReplied
                    )
                } else {
                    _activeGame.value = gNow.copy(isAiThinking = false, puzzleSolved = true, speechMessage = s.puzzleSolved)
                }
            }
        }
    }

    private fun triggerBotTurn(feedback: String?, isNotableEvent: Boolean) {
        botJob?.cancel()
        botJob = viewModelScope.launch {
            val game = _activeGame.value ?: return@launch
            val cfg = _settings.value
            val s = Strings.of(cfg.language)
            val chosenMove = withContext(Dispatchers.Default) {
                ChessEngine.pickOfflineTrainedMove(game.chessState, cfg.botElo)
            }
            if (chosenMove == null) {
                _activeGame.update { it?.copy(isAiThinking = false) }
                return@launch
            }
            delay(280)
            val latest = _activeGame.value ?: return@launch
            val applied = ChessEngine.applyMove(latest.chessState, chosenMove) ?: return@launch
            val overMsg = computeGameOverMessage(applied, latest.playerColor, s)

            val shouldComment = feedback != null && (isNotableEvent || movesSinceLastBotComment >= 2 || Random.nextFloat() < 0.28f)
            val botComment = when {
                overMsg != null -> overMsg
                !shouldComment -> {
                    movesSinceLastBotComment++
                    ""
                }
                else -> {
                    movesSinceLastBotComment = 0
                    feedback ?: ""
                }
            }
            _activeGame.value = latest.copy(
                chessState = applied.newState,
                lastMove = applied.move.from to applied.move.to,
                sanHistory = latest.sanHistory + applied.san,
                isAiThinking = false,
                isGameOver = applied.isGameOver,
                gameOverMessage = overMsg,
                speechMessage = botComment
            )
            refreshArrows()
        }
    }

    private fun triggerLearnCoachTurn(sanHistory: List<String>) {
        botJob?.cancel()
        botJob = viewModelScope.launch {
            val s = Strings.of(_settings.value.language)
            val gameBeforeReply = _activeGame.value ?: return@launch
            val coachMove = withContext(Dispatchers.Default) {
                ChessEngine.pickOfflineTrainedMove(gameBeforeReply.chessState, 2500)
            }
            delay(380)
            val latest = _activeGame.value ?: return@launch
            if (coachMove == null) {
                _activeGame.value = latest.copy(isAiThinking = false)
                return@launch
            }
            val coachApplied = ChessEngine.applyMove(latest.chessState, coachMove) ?: return@launch
            val overMsg = computeGameOverMessage(coachApplied, latest.playerColor, s)
            _activeGame.value = latest.copy(
                chessState = coachApplied.newState,
                lastMove = coachApplied.move.from to coachApplied.move.to,
                sanHistory = sanHistory + coachApplied.san,
                isAiThinking = false,
                isGameOver = coachApplied.isGameOver,
                gameOverMessage = overMsg,
                speechMessage = overMsg ?: latest.speechMessage
            )
            refreshArrows()
        }
    }

    private fun refreshArrows() {
        val game = _activeGame.value ?: return
        if (game.mode == GameMode.ONLINE || game.mode == GameMode.PUZZLE || game.isGameOver) {
            _activeGame.update { it?.copy(arrows = emptyList()) }
            return
        }
        val cfg = _settings.value
        if (!cfg.showSuggestions && !cfg.showThreats) {
            _activeGame.update { it?.copy(arrows = emptyList()) }
            return
        }
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            val arrows = withContext(Dispatchers.Default) {
                val list = mutableListOf<MoveArrow>()
                if (game.chessState.sideToMove == game.playerColor) {
                    if (cfg.showSuggestions) ChessEngine.findBestMove(game.chessState, depth = 3, timeBudgetMs = 260L).first?.let { list.add(MoveArrow(it.from, it.to, false)) }
                    if (cfg.showThreats) ChessEngine.findThreatMove(game.chessState)?.let { list.add(MoveArrow(it.from, it.to, true)) }
                }
                list
            }
            _activeGame.update { g -> if (g?.chessState == game.chessState) g.copy(arrows = arrows) else g }
        }
    }

    private fun pickVaried(pool: List<String>): String {
        val filtered = pool.filter { it != lastCommentText }
        val chosen = (filtered.ifEmpty { pool }).random()
        lastCommentText = chosen
        return chosen
    }

    private fun computeGameOverMessage(applied: AppliedMove, playerColor: PieceColor, s: LocalizedStrings): String? = when {
        applied.isCheckmate -> if (applied.newState.sideToMove != playerColor) s.checkmateWin else s.checkmateLose
        applied.isStalemate -> s.stalemateDraw
        applied.isInsufficientMaterial || applied.isHalfMoveDraw -> s.drawGame
        else -> null
    }

    override fun onCleared() {
        super.onCleared()
        p2pManager.stop()
    }
}
