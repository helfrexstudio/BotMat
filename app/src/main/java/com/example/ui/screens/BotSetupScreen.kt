package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.PieceColor
import com.example.i18n.LocalizedStrings
import com.example.model.AvatarConfig
import com.example.model.BotMatSettings
import com.example.ui.components.AvatarEditorDialog
import com.example.ui.components.AvatarPortrait
import kotlin.math.roundToInt

@Composable
fun BotSetupScreen(
    settings: BotMatSettings,
    strings: LocalizedStrings,
    onAiBotEloChange: (Int) -> Unit,
    onOfflineBotEloChange: (Int) -> Unit,
    onAiBotAvatarSave: (AvatarConfig) -> Unit,
    onOfflineBotAvatarSave: (AvatarConfig) -> Unit,
    onStartAiBotMatch: (PieceColor?) -> Unit,
    onStartOfflineBotMatch: (PieceColor?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    // 0 = AI tab (online Gemini/OpenRouter), 1 = BOT tab (100% offline pre-trained engine)
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedSide by remember { mutableStateOf<PieceColor?>(PieceColor.WHITE) }
    var showAvatarEditor by remember { mutableStateOf(false) }

    val isAiTab = selectedTab == 0
    val currentAvatar = if (isAiTab) settings.botAvatar else settings.offlineBotAvatar
    val currentElo = if (isAiTab) settings.botElo else settings.offlineBotElo
    val eloTier = when (currentElo) {
        in 1..500 -> strings.eloBeginner
        in 501..1100 -> strings.eloIntermediate
        in 1101..1700 -> strings.eloAdvanced
        in 1701..2199 -> strings.eloMaster
        else -> strings.eloGrandmaster
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar with Back arrow
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("bot_setup_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backToMenu,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = strings.playWithBots,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
            }

            // Segmented Top Tabs: AI | BOT
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BotModeTabButton(
                        title = strings.botTabAi,
                        icon = Icons.Filled.AutoAwesome,
                        selected = isAiTab,
                        onClick = { selectedTab = 0 },
                        testTag = "bot_tab_ai",
                        modifier = Modifier.weight(1f)
                    )
                    BotModeTabButton(
                        title = strings.botTabOffline,
                        icon = Icons.Filled.SmartToy,
                        selected = !isAiTab,
                        onClick = { selectedTab = 1 },
                        testTag = "bot_tab_offline",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Main setup card for active tab
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Tab badge & description
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isAiTab) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isAiTab) Icons.Filled.AutoAwesome else Icons.Filled.OfflineBolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = if (isAiTab) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = if (isAiTab) settings.apiProvider.displayName else strings.offlineBadgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAiTab) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isAiTab) strings.aiBotTabDesc else strings.offlineBotTabDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Customizable Avatar
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showAvatarEditor = true }
                            .testTag("bot_setup_avatar"),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        AvatarPortrait(
                            config = currentAvatar,
                            size = 112.dp,
                            borderColor = MaterialTheme.colorScheme.tertiary
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = strings.editBotAvatarTitle,
                                tint = Color(0xFF1A1A1A),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showAvatarEditor = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bot_customize_avatar_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.customizeAvatarBtn, fontWeight = FontWeight.Medium)
                    }

                    // Elo slider 1..2500
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.botEloLabel, style = MaterialTheme.typography.titleSmall)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "$currentElo • $eloTier",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Slider(
                            value = currentElo.toFloat(),
                            onValueChange = { value ->
                                val clamped = value.roundToInt().coerceIn(1, 2500)
                                if (isAiTab) onAiBotEloChange(clamped) else onOfflineBotEloChange(clamped)
                            },
                            valueRange = 1f..2500f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bot_elo_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("1250", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("2500", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Side selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.chooseSide,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.weight(1f))
                        FilterChip(
                            selected = selectedSide == PieceColor.WHITE,
                            onClick = { selectedSide = PieceColor.WHITE },
                            label = { Text(strings.sideWhite) }
                        )
                        FilterChip(
                            selected = selectedSide == PieceColor.BLACK,
                            onClick = { selectedSide = PieceColor.BLACK },
                            label = { Text(strings.sideBlack) }
                        )
                        FilterChip(
                            selected = selectedSide == null,
                            onClick = { selectedSide = null },
                            label = { Text(strings.sideRandom) }
                        )
                    }

                    Button(
                        onClick = {
                            if (isAiTab) onStartAiBotMatch(selectedSide)
                            else onStartOfflineBotMatch(selectedSide)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("play_bot_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.startMatch, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }

    if (showAvatarEditor) {
        AvatarEditorDialog(
            title = strings.editBotAvatarTitle,
            initialAvatar = currentAvatar,
            strings = strings,
            onDismiss = { showAvatarEditor = false },
            onConfirm = { newAvatar ->
                if (isAiTab) onAiBotAvatarSave(newAvatar) else onOfflineBotAvatarSave(newAvatar)
                showAvatarEditor = false
            }
        )
    }
}

@Composable
private fun BotModeTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        tonalElevation = if (selected) 3.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
