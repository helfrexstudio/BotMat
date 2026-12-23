package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.border
import androidx.compose.ui.unit.dp
import com.example.engine.ChessEngine
import com.example.engine.PieceColor
import com.example.engine.PieceType
import com.example.i18n.LocalizedStrings
import com.example.model.BotMatSettings
import com.example.model.GameMode
import com.example.ui.components.AvatarPortrait
import com.example.ui.components.AvatarSpeechBubble
import com.example.ui.components.FlatCountryFlag
import com.example.ui.components.GameGearDialog
import com.example.ui.components.InteractiveChessBoard
import com.example.ui.components.PromotionPickerDialog
import com.example.viewmodel.ActiveGameUiState

@Composable
fun GameScreen(
    game: ActiveGameUiState,
    settings: BotMatSettings,
    strings: LocalizedStrings,
    onSquareTap: (Int) -> Unit,
    onPieceDragMove: (Int, Int) -> Unit,
    onConfirmPromotion: (PieceType) -> Unit,
    onOpenGear: () -> Unit,
    onCloseGear: () -> Unit,
    onToggleSuggestions: (Boolean) -> Unit,
    onToggleThreats: (Boolean) -> Unit,
    onToggleMoveSymbols: (Boolean) -> Unit,
    onResign: () -> Unit,
    onBack: () -> Unit,
    onPlayAgain: () -> Unit,
    onNextPuzzle: () -> Unit,
    onRetryPuzzle: () -> Unit,
    onHintPuzzle: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        if (game.showGearDialog) onCloseGear() else onBack()
    }

    // Avatar stays in its TRUE chosen colors; background stays neutral GRAY in dark mode!
    val opponentAvatar = when (game.mode) {
        GameMode.BOT -> settings.botAvatar
        GameMode.OFFLINE_BOT -> settings.offlineBotAvatar
        GameMode.LEARN, GameMode.PUZZLE -> settings.coachAvatars[settings.selectedCoach] ?: settings.selectedCoach.defaultAvatar
        GameMode.ONLINE -> settings.botAvatar
    }

    val flipped = game.playerColor == PieceColor.BLACK
    val materialDiff = ChessEngine.countMaterialDiff(game.chessState.board)
    val playerMaterialLead = if (game.playerColor == PieceColor.WHITE) materialDiff else -materialDiff

    val turnText = when {
        game.isGameOver -> game.gameOverMessage ?: strings.drawGame
        game.puzzleSolved -> if (game.puzzle?.isBrilliant == true) strings.puzzleBrilliantSolved else strings.puzzleSolved
        game.isAiThinking -> strings.thinking
        game.chessState.sideToMove == game.playerColor -> strings.yourTurn
        else -> strings.waitingForMove
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // TOP BAR:
            // - Online: Opponent Name + Country Flag on its right + Gear icon
            // - Bot/Learn/Puzzle: Avatar (true color) + WHITE rectangular speech bubble (black text) + Gear icon
            if (game.mode == GameMode.ONLINE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OnlinePlayerBar(
                        name = game.opponentName.ifBlank { strings.opponentLabel },
                        countryCode = game.opponentCountryCode,
                        isActiveTurn = game.chessState.sideToMove != game.playerColor && !game.isGameOver,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("online_opponent_bar")
                    )
                    IconButton(
                        onClick = onOpenGear,
                        modifier = Modifier.testTag("game_gear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = strings.gameSettings,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AvatarPortrait(
                        config = opponentAvatar,
                        size = 58.dp,
                        borderColor = MaterialTheme.colorScheme.tertiary
                    )

                    if (game.speechMessage.isNotBlank()) {
                        AvatarSpeechBubble(
                            message = game.speechMessage,
                            subtitle = game.speechSubtitle,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    IconButton(
                        onClick = onOpenGear,
                        modifier = Modifier.testTag("game_gear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = strings.gameSettings,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Status & material strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (game.isAiThinking) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        }
                        Text(
                            text = turnText,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (game.mode != GameMode.PUZZLE && playerMaterialLead != 0) {
                        Text(
                            text = if (playerMaterialLead > 0) "+$playerMaterialLead" else "$playerMaterialLead",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (playerMaterialLead > 0) Color(0xFF4F8A46) else Color(0xFFDC2626)
                        )
                    } else if (game.moveBadge != null && settings.showMoveSymbols && game.mode != GameMode.ONLINE) {
                        val badge = game.moveBadge.second
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(badge.badgeColorHex)
                        ) {
                            Text(
                                text = strings.badgeName(badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // MAIN INTERACTIVE CHESS BOARD
            InteractiveChessBoard(
                state = game.chessState,
                boardTheme = settings.boardTheme,
                flipped = flipped,
                selectedSquare = game.selectedSquare,
                legalTargets = game.legalTargets,
                lastMove = game.lastMove,
                moveBadge = if (game.mode == GameMode.ONLINE) null else game.moveBadge,
                showMoveBadge = settings.showMoveSymbols && game.mode != GameMode.ONLINE,
                arrows = if (game.mode == GameMode.ONLINE) emptyList() else game.arrows,
                onSquareTap = onSquareTap,
                onPieceDragMove = onPieceDragMove,
                playerColor = game.playerColor,
                canInteract = !game.isGameOver && !game.isAiThinking && game.pendingPromotion == null && !game.puzzleSolved,
                modifier = Modifier.fillMaxWidth()
            )

            // Online mode bottom player bar (YOUR name + country flag on right)
            if (game.mode == GameMode.ONLINE) {
                OnlinePlayerBar(
                    name = game.myName.ifBlank { strings.defaultPlayerName },
                    countryCode = game.myCountryCode,
                    isActiveTurn = game.chessState.sideToMove == game.playerColor && !game.isGameOver,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("online_my_bar")
                )
            }

            // Puzzle Action Bar
            if (game.mode == GameMode.PUZZLE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRetryPuzzle,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("puzzle_retry_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.puzzleRetry)
                    }
                    if (!game.puzzleSolved) {
                        OutlinedButton(
                            onClick = onHintPuzzle,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("puzzle_hint_button")
                        ) {
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.puzzleHint)
                        }
                    }
                    if (game.puzzleSolved) {
                        Button(
                            onClick = onNextPuzzle,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("puzzle_next_button")
                        ) {
                            Text(strings.puzzleNext)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Filled.NavigateNext, contentDescription = null)
                        }
                    }
                }
            } else {
                // Move History strip
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (game.sanHistory.isEmpty()) {
                            Text(
                                strings.moveHistoryEmpty,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            game.sanHistory.chunked(2).forEachIndexed { idx, pair ->
                                Text(
                                    text = "${idx + 1}. ${pair.joinToString(" ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Game Over Action Bar
            if (game.isGameOver) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    tonalElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("gameover_back_button")
                        ) {
                            Text(strings.backToMenu)
                        }
                        if (game.mode != GameMode.ONLINE) {
                            Button(
                                onClick = onPlayAgain,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("gameover_play_again_button")
                            ) {
                                Text(strings.playAgain)
                            }
                        }
                    }
                }
            }
        }
    }

    // Gear dialog (mode-specific controls + close X)
    if (game.showGearDialog) {
        GameGearDialog(
            mode = game.mode,
            strings = strings,
            showSuggestions = settings.showSuggestions,
            showThreats = settings.showThreats,
            showMoveSymbols = settings.showMoveSymbols,
            onToggleSuggestions = onToggleSuggestions,
            onToggleThreats = onToggleThreats,
            onToggleMoveSymbols = onToggleMoveSymbols,
            onResign = if (game.mode == GameMode.PUZZLE) onBack else onResign,
            onDismiss = onCloseGear
        )
    }

    // Pawn promotion dialog
    game.pendingPromotion?.let { pending ->
        PromotionPickerDialog(
            color = pending.color,
            strings = strings,
            onSelect = onConfirmPromotion
        )
    }
}

@Composable
private fun OnlinePlayerBar(
    name: String,
    countryCode: String,
    isActiveTurn: Boolean,
    modifier: Modifier = Modifier
) {
    val cleanName = name.replace("~", " ").trim()
    val borderColor = if (isActiveTurn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    Surface(
        modifier = modifier.border(if (isActiveTurn) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isActiveTurn) 3.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = cleanName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isActiveTurn) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Spacer(Modifier.width(8.dp))
            FlatCountryFlag(
                countryCode = countryCode,
                width = 28.dp,
                height = 19.dp
            )
        }
    }
}
