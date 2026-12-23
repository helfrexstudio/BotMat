package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ChessAiService
import com.example.data.BotMatPreferences
import com.example.engine.AppliedMove
import com.example.engine.ChessEngine
import com.example.engine.ChessMove
import com.example.engine.ChessState
import com.example.engine.PieceColor
import com.example.engine.PieceType
import com.example.engine.PuzzleBank
import com.example.i18n.LocalizedStrings
import com.example.i18n.Strings
import com.example.model.ApiProvider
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

sealed class ApiTestState {
    data object Idle : ApiTestState()
    data object Testing : ApiTestState()
    data object Success : ApiTestState()
    data class Failed(val message: String) : ApiTestState()
}

class BotMatViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = BotMatPreferences(application)
    private val aiService = ChessAiService()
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

    private val _apiTestState = MutableStateFlow<ApiTestState>(ApiTestState.Idle)
    val apiTestState: StateFlow<ApiTestState> = _apiTestState.asStateFlow()

    val p2pStatus: StateFlow<P2pStatus> = p2pManager.status
    val puzzles: List<PuzzleItem> get() = PuzzleBank.allPuzzles

    private var aiJob: Job? = null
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

    private fun saveSettings(updated: BotMatSettings) { _settings.value = updated; prefs.save(updated) }
    fun selectTab(tab: MainTab) { _activeTab.value = tab }

    fun refreshCountryCode() {
        _localCountryCode.value = CountryDetector.detectCountryCode(getApplication())
    }

    fun completeOnboarding(provider: ApiProvider, apiKey: String, modelName: String) {
        saveSettings(_settings.value.copy(isOnboarded = true, apiProvider = provider, apiKey = apiKey.trim(), modelName = modelName.trim().ifBlank { provider.defaultModel }))
        _apiTestState.value = ApiTestState.Idle
    }

    fun updateApiSettings(provider: ApiProvider, apiKey: String, modelName: String) {
        saveSettings(_settings.value.copy(apiProvider = provider, apiKey = apiKey.trim(), modelName = modelName.trim().ifBlank { provider.defaultModel }))
    }

    fun testApiKey(provider: ApiProvider, apiKey: String, modelName: String) {
        viewModelScope.launch {
            _apiTestState.value = ApiTestState.Testing
            val res = aiService.testConnection(provider, apiKey, modelName)
            _apiTestState.value = if (res.isSuccess) ApiTestState.Success else ApiTestState.Failed(res.exceptionOrNull()?.message ?: "Error")
        }
    }

    fun setLanguage(lang: AppLanguage) { saveSettings(_settings.value.copy(language = lang)) }
    fun setBoardTheme(theme: BoardTheme) { saveSettings(_settings.value.copy(boardTheme = theme)) }
    fun setCoach(coach: CoachType) { saveSettings(_settings.value.copy(selectedCoach = coach)) }
    fun setBotElo(elo: Int) { saveSettings(_settings.value.copy(botElo = elo.coerceIn(1, 2500))) }
    fun setOfflineBotElo(elo: Int) { saveSettings(_settings.value.copy(offlineBotElo = elo.coerceIn(1, 2500))) }
    fun updateBotAvatar(avatar: AvatarConfig) { saveSettings(_settings.value.copy(botAvatar = avatar)) }
    fun updateOfflineBotAvatar(avatar: AvatarConfig) { saveSettings(_settings.value.copy(offlineBotAvatar = avatar)) }
    fun updateCoachAvatar(coach: CoachType, avatar: AvatarConfig) {
        val map = _settings.value.coachAvatars.toMutableMap(); map[coach] = avatar; saveSettings(_settings.value.copy(coachAvatars = map))
    }
    fun toggleSuggestions(enabled: Boolean) { saveSettings(_settings.value.copy(showSuggestions = enabled)); refreshArrows() }
    fun toggleThreats(enabled: Boolean) { saveSettings(_settings.value.copy(showThreats = enabled)); refreshArrows() }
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
        aiJob?.cancel()
        _isBotSetupOpen.value = false
        movesSinceLastBotComment = 0
        lastCommentText = ""
        val cfg = _settings.value; val s = Strings.of(cfg.language)
        val playerColor = selectedSide ?: if (Random.nextBoolean()) PieceColor.WHITE else PieceColor.BLACK
        _activeGame.value = ActiveGameUiState(
            mode = GameMode.BOT, chessState = ChessEngine.initialState(), playerColor = playerColor,
            speechMessage = s.botDefaultGreeting, speechSubtitle = "Elo ${cfg.botElo}"
        )
        refreshArrows()
        if (playerColor == PieceColor.BLACK) triggerAiTurn(null, null, false, false, false, false)
    }

    fun startOfflineBotGame(selectedSide: PieceColor?) {
        aiJob?.cancel()
        _isBotSetupOpen.value = false
        movesSinceLastBotComment = 0
        lastCommentText = ""
        val cfg = _settings.value; val s = Strings.of(cfg.language)
        val playerColor = selectedSide ?: if (Random.nextBoolean()) PieceColor.WHITE else PieceColor.BLACK
        _activeGame.value = ActiveGameUiState(
            mode = GameMode.OFFLINE_BOT, chessState = ChessEngine.initialState(), playerColor = playerColor,
            speechMessage = s.botDefaultGreeting, speechSubtitle = "${s.offlineBadgeLabel} • Elo ${cfg.offlineBotElo}"
        )
        refreshArrows()
        if (playerColor == PieceColor.BLACK) triggerOfflineBotTurn(null, false, false, false, false)
    }

    fun startLearnGame() {
        aiJob?.cancel()
        lastCommentText = ""
        val cfg = _settings.value; val s = Strings.of(cfg.language)
        _activeGame.value = ActiveGameUiState(
            mode = GameMode.LEARN, chessState = ChessEngine.initialState(), playerColor = PieceColor.WHITE,
            speechMessage = s.coachDefaultGreeting, speechSubtitle = "${s.coachName(cfg.selectedCoach)} • ${s.learnCoachBadge}"
        )
        refreshArrows()
    }

    fun startPuzzle(puzzle: PuzzleItem) {
        aiJob?.cancel()
        val cfg = _settings.value; val s = Strings.of(cfg.language)
        val state = ChessEngine.parseFen(puzzle.fen)
        _activeGame.value = ActiveGameUiState(
            mode = GameMode.PUZZLE, chessState = state, playerColor = state.sideToMove, puzzle = puzzle,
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
        aiJob?.cancel()
        val game = _activeGame.value ?: return
        val s = Strings.of(_settings.value.language)
        if (game.mode == GameMode.ONLINE) { p2pManager.sendResign(); p2pManager.stop() }
        _activeGame.value = game.copy(isGameOver = true, gameOverMessage = s.resignedLoss, speechMessage = s.resignedLoss)
    }

    fun closeGame() {
        aiJob?.cancel(); hintJob?.cancel()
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
        if (to !in legalTargets) {
            // Illegal drop: piece snaps back visually, player keeps their turn!
            return
        }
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
        val cfg = _settings.value; val s = Strings.of(cfg.language)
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
        val (bestBefore, bestScoreBefore) = ChessEngine.findBestMove(stateBefore, 2)
        val badge = ChessEngine.classifyMove(stateBefore, applied.move, applied, bestBefore, bestScoreBefore)
        val bestSan = bestBefore?.let { ChessEngine.applyMove(stateBefore, it)?.san }
        val newHistory = game.sanHistory + applied.san
        val overMsg = computeGameOverMessage(applied, game.playerColor, s)
        val instantText = buildFallbackFeedback(s, badge, bestSan, applied.isEnPassant, applied.isCastleKingSide || applied.isCastleQueenSide, applied.isPromotion, applied.isCheck)
        _activeGame.value = game.copy(
            chessState = applied.newState, selectedSquare = null, legalTargets = emptySet(),
            lastMove = move.from to move.to, moveBadge = applied.move.to to badge, arrows = emptyList(),
            sanHistory = newHistory, isGameOver = applied.isGameOver, gameOverMessage = overMsg,
            speechMessage = when { overMsg != null -> overMsg; game.mode == GameMode.LEARN -> instantText; else -> "" },
            isAiThinking = !applied.isGameOver
        )
        if (!applied.isGameOver) {
            when (game.mode) {
                GameMode.LEARN -> triggerLearnCoachTurn(applied, badge, bestSan, ChessEngine.detectOpeningName(newHistory), newHistory)
                GameMode.OFFLINE_BOT -> triggerOfflineBotTurn(badge, applied.isEnPassant, applied.isCastleKingSide || applied.isCastleQueenSide, applied.isPromotion, applied.isCheck)
                else -> triggerAiTurn(applied.san, badge, applied.isEnPassant, applied.isCastleKingSide || applied.isCastleQueenSide, applied.isPromotion, applied.isCheck)
            }
        }
    }

    private fun handlePuzzleMove(game: ActiveGameUiState, move: ChessMove) {
        val cfg = _settings.value; val s = Strings.of(cfg.language)
        val puzzle = game.puzzle ?: return
        val expectedUci = puzzle.solutionUci.getOrNull(game.puzzleStepIndex) ?: return
        val applied = ChessEngine.applyMove(game.chessState, move) ?: return
        val userUci = applied.move.toUci()
        val matches = userUci.equals(expectedUci, true) || userUci.take(4).equals(expectedUci.take(4), true) || applied.isCheckmate
        if (!matches) {
            _activeGame.value = game.copy(selectedSquare = null, legalTargets = emptySet(), moveBadge = move.to to MoveBadge.MISTAKE, puzzleFailed = true, speechMessage = s.puzzleWrongMove)
            if (cfg.apiKey.isNotBlank()) viewModelScope.launch {
                val aiMsg = aiService.requestPuzzleCoachComment(cfg.apiProvider, cfg.apiKey, cfg.modelName, cfg.language, cfg.selectedCoach, false, puzzle.themeTag, puzzle.isBrilliant)
                if (!aiMsg.isNullOrBlank()) _activeGame.update { g -> if (g?.puzzleFailed == true) g.copy(speechMessage = aiMsg) else g }
            }
            return
        }
        val badge = if (puzzle.isBrilliant) MoveBadge.BRILLIANT else MoveBadge.GOOD
        val nextStep = game.puzzleStepIndex + 1
        if (nextStep >= puzzle.solutionUci.size || applied.isCheckmate) {
            saveSettings(cfg.copy(solvedPuzzleIds = cfg.solvedPuzzleIds + puzzle.id))
            _activeGame.value = game.copy(
                chessState = applied.newState, selectedSquare = null, legalTargets = emptySet(),
                lastMove = move.from to move.to, moveBadge = move.to to badge, arrows = emptyList(),
                puzzleSolved = true, puzzleFailed = false, speechMessage = if (puzzle.isBrilliant) s.puzzleBrilliantSolved else s.puzzleSolved
            )
            if (cfg.apiKey.isNotBlank()) viewModelScope.launch {
                val aiMsg = aiService.requestPuzzleCoachComment(cfg.apiProvider, cfg.apiKey, cfg.modelName, cfg.language, cfg.selectedCoach, true, puzzle.themeTag, puzzle.isBrilliant)
                if (!aiMsg.isNullOrBlank()) _activeGame.update { g -> if (g?.puzzleSolved == true) g.copy(speechMessage = aiMsg) else g }
            }
        } else {
            _activeGame.value = game.copy(
                chessState = applied.newState, selectedSquare = null, legalTargets = emptySet(),
                lastMove = move.from to move.to, moveBadge = move.to to badge, arrows = emptyList(),
                puzzleStepIndex = nextStep, puzzleFailed = false, speechMessage = s.thinking, isAiThinking = true
            )
            aiJob = viewModelScope.launch {
                delay(550)
                val gNow = _activeGame.value ?: return@launch
                val oppApplied = puzzle.solutionUci.getOrNull(nextStep)?.let { ChessEngine.parseUci(it) }?.let { ChessEngine.applyMove(gNow.chessState, it) }
                if (oppApplied != null) {
                    _activeGame.value = gNow.copy(chessState = oppApplied.newState, lastMove = oppApplied.move.from to oppApplied.move.to, puzzleStepIndex = nextStep + 1, isAiThinking = false, speechMessage = s.puzzleOpponentReplied)
                } else {
                    _activeGame.value = gNow.copy(isAiThinking = false, puzzleSolved = true, speechMessage = s.puzzleSolved)
                }
            }
        }
    }

    private fun triggerAiTurn(
        lastPlayerSan: String?,
        lastBadge: MoveBadge?,
        isEnPassant: Boolean,
        isCastle: Boolean,
        isPromo: Boolean,
        isCheck: Boolean
    ) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            val game = _activeGame.value ?: return@launch
            val cfg = _settings.value; val s = Strings.of(cfg.language)
            val legalMoves = ChessEngine.generateLegalMoves(game.chessState)
            if (legalMoves.isEmpty()) { _activeGame.update { it?.copy(isAiThinking = false) }; return@launch }

            // Bot only speaks OCCASIONALLY — not every single move!
            val isNotableEvent = isEnPassant || isCastle || isPromo || isCheck ||
                lastBadge == MoveBadge.BRILLIANT || lastBadge == MoveBadge.BLUNDER
            val shouldComment = isNotableEvent || movesSinceLastBotComment >= 2 || Random.nextFloat() < 0.30f

            val aiResp = aiService.requestBotMoveAndComment(
                cfg.apiProvider, cfg.apiKey, cfg.modelName, cfg.language, cfg.botElo,
                game.chessState, lastPlayerSan, lastBadge, isEnPassant, isCastle,
                legalMoves.map { it.toUci() }, shouldComment = shouldComment
            )
            val chosenMove = aiResp.moveUci?.let { ChessEngine.parseUci(it) }?.takeIf { c -> legalMoves.any { it.from == c.from && it.to == c.to } }
                ?: withContext(Dispatchers.Default) { ChessEngine.pickEloMove(game.chessState, cfg.botElo) } ?: return@launch
            delay(300)
            val latest = _activeGame.value ?: return@launch
            val applied = ChessEngine.applyMove(latest.chessState, chosenMove) ?: return@launch
            val overMsg = computeGameOverMessage(applied, latest.playerColor, s)

            val botComment = when {
                overMsg != null -> overMsg
                !shouldComment -> {
                    movesSinceLastBotComment++
                    ""
                }
                else -> {
                    movesSinceLastBotComment = 0
                    val chosen = aiResp.comment?.takeIf { it.isNotBlank() && it != lastCommentText }
                        ?: when {
                            isEnPassant -> s.enPassantLesson
                            isCastle -> s.castleLesson
                            isPromo -> s.promoLesson
                            lastBadge != null -> buildFallbackFeedback(s, lastBadge, null, false, false, false, isCheck)
                            else -> ""
                        }
                    lastCommentText = chosen
                    chosen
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

    private fun triggerOfflineBotTurn(
        lastBadge: MoveBadge?,
        isEnPassant: Boolean,
        isCastle: Boolean,
        isPromo: Boolean,
        isCheck: Boolean
    ) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            val game = _activeGame.value ?: return@launch
            val cfg = _settings.value; val s = Strings.of(cfg.language)
            val chosenMove = withContext(Dispatchers.Default) {
                ChessEngine.pickOfflineTrainedMove(game.chessState, cfg.offlineBotElo)
            }
            if (chosenMove == null) {
                _activeGame.update { it?.copy(isAiThinking = false) }
                return@launch
            }
            delay(320)
            val latest = _activeGame.value ?: return@launch
            val applied = ChessEngine.applyMove(latest.chessState, chosenMove) ?: return@launch
            val overMsg = computeGameOverMessage(applied, latest.playerColor, s)

            val isNotableEvent = isEnPassant || isCastle || isPromo || isCheck ||
                lastBadge == MoveBadge.BRILLIANT || lastBadge == MoveBadge.BLUNDER
            val shouldComment = isNotableEvent || movesSinceLastBotComment >= 2 || Random.nextFloat() < 0.28f

            val botComment = when {
                overMsg != null -> overMsg
                !shouldComment -> {
                    movesSinceLastBotComment++
                    ""
                }
                else -> {
                    movesSinceLastBotComment = 0
                    if (lastBadge != null || isNotableEvent) {
                        buildFallbackFeedback(
                            s = s,
                            badge = lastBadge ?: MoveBadge.NORMAL,
                            bestSan = null,
                            isEnPassant = isEnPassant,
                            isCastle = isCastle,
                            isPromo = isPromo,
                            isCheck = isCheck
                        )
                    } else ""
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

    private fun triggerLearnCoachTurn(playerApplied: AppliedMove, playerBadge: MoveBadge, bestSan: String?, openingName: String?, sanHistory: List<String>) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            val cfg = _settings.value; val s = Strings.of(cfg.language)
            val gameBeforeReply = _activeGame.value ?: return@launch
            val aiDeferred = launch {
                val aiText = aiService.requestCoachFeedback(cfg.apiProvider, cfg.apiKey, cfg.modelName, cfg.language, cfg.selectedCoach, playerApplied.san, bestSan, playerBadge, playerApplied.isEnPassant, playerApplied.isCastleKingSide || playerApplied.isCastleQueenSide, playerApplied.isPromotion, playerApplied.isCheck, openingName, ChessEngine.toFen(playerApplied.newState))
                if (!aiText.isNullOrBlank()) _activeGame.update { g -> g?.copy(speechMessage = aiText) }
            }
            val coachMove = withContext(Dispatchers.Default) { ChessEngine.findBestMove(gameBeforeReply.chessState, 3).first ?: ChessEngine.pickEloMove(gameBeforeReply.chessState, 2500) }
            delay(450); aiDeferred.join()
            val latest = _activeGame.value ?: return@launch
            if (coachMove == null) { _activeGame.value = latest.copy(isAiThinking = false); return@launch }
            val coachApplied = ChessEngine.applyMove(latest.chessState, coachMove) ?: return@launch
            val overMsg = computeGameOverMessage(coachApplied, latest.playerColor, s)
            _activeGame.value = latest.copy(chessState = coachApplied.newState, lastMove = coachApplied.move.from to coachApplied.move.to, sanHistory = sanHistory + coachApplied.san, isAiThinking = false, isGameOver = coachApplied.isGameOver, gameOverMessage = overMsg, speechMessage = overMsg ?: latest.speechMessage)
            refreshArrows()
        }
    }

    private fun refreshArrows() {
        val game = _activeGame.value ?: return
        if (game.mode == GameMode.ONLINE || game.mode == GameMode.PUZZLE || game.isGameOver) { _activeGame.update { it?.copy(arrows = emptyList()) }; return }
        val cfg = _settings.value
        if (!cfg.showSuggestions && !cfg.showThreats) { _activeGame.update { it?.copy(arrows = emptyList()) }; return }
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            val arrows = withContext(Dispatchers.Default) {
                val list = mutableListOf<MoveArrow>()
                if (game.chessState.sideToMove == game.playerColor) {
                    if (cfg.showSuggestions) ChessEngine.findBestMove(game.chessState, 2).first?.let { list.add(MoveArrow(it.from, it.to, false)) }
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

    private fun buildFallbackFeedback(
        s: LocalizedStrings,
        badge: MoveBadge,
        bestSan: String?,
        isEnPassant: Boolean,
        isCastle: Boolean,
        isPromo: Boolean,
        isCheck: Boolean
    ): String = when {
        isEnPassant -> s.enPassantLesson
        isCastle -> s.castleLesson
        isPromo -> s.promoLesson
        isCheck && badge != MoveBadge.BLUNDER && badge != MoveBadge.MISTAKE -> pickVaried(s.fallbackCheckPool)
        badge == MoveBadge.BOOK -> pickVaried(s.fallbackBookPool)
        badge == MoveBadge.BRILLIANT -> s.fallbackBrilliant
        badge == MoveBadge.GOOD -> pickVaried(s.fallbackGoodPool)
        badge == MoveBadge.NORMAL -> pickVaried(s.fallbackNormalPool)
        badge == MoveBadge.MISTAKE -> s.fallbackMistake(bestSan)
        else -> s.fallbackBlunder(bestSan)
    }

    private fun computeGameOverMessage(applied: AppliedMove, playerColor: PieceColor, s: LocalizedStrings): String? = when {
        applied.isCheckmate -> if (applied.newState.sideToMove != playerColor) s.checkmateWin else s.checkmateLose
        applied.isStalemate -> s.stalemateDraw
        applied.isInsufficientMaterial || applied.isHalfMoveDraw -> s.drawGame
        else -> null
    }

    override fun onCleared() { super.onCleared(); p2pManager.stop() }
}
