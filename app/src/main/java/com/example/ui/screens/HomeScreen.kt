package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
fun HomeScreen(
    settings: BotMatSettings,
    strings: LocalizedStrings,
    onBotEloChange: (Int) -> Unit,
    onBotAvatarSave: (AvatarConfig) -> Unit,
    onStartBotMatch: (PieceColor?) -> Unit,
    onStartOnlineMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAvatarEditor by remember { mutableStateOf(false) }
    var selectedSide by remember { mutableStateOf<PieceColor?>(PieceColor.WHITE) }
    val eloTier = when (settings.botElo) {
        in 1..500 -> strings.eloBeginner; in 501..1100 -> strings.eloIntermediate
        in 1101..1700 -> strings.eloAdvanced; in 1701..2199 -> strings.eloMaster; else -> strings.eloGrandmaster
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.appName, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                    Text(strings.homeGreeting, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(settings.apiProvider.displayName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }

            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.SmartToy, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.playWithBots, style = MaterialTheme.typography.titleLarge)
                            Text(strings.playWithBotsDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Box(modifier = Modifier.clip(CircleShape).clickable { showAvatarEditor = true }.testTag("home_bot_avatar"), contentAlignment = Alignment.BottomEnd) {
                        AvatarPortrait(settings.botAvatar, size = 104.dp, borderColor = MaterialTheme.colorScheme.tertiary)
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Edit, contentDescription = strings.editBotAvatarTitle, tint = Color(0xFF1A1A1A), modifier = Modifier.size(16.dp))
                        }
                    }
                    androidx.compose.material3.OutlinedButton(
                        onClick = { showAvatarEditor = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp).testTag("home_customize_avatar_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.customizeAvatarBtn, fontWeight = FontWeight.Medium)
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(strings.botEloLabel, style = MaterialTheme.typography.titleSmall)
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                                Text("${settings.botElo} • $eloTier", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Slider(value = settings.botElo.toFloat(), onValueChange = { onBotEloChange(it.roundToInt().coerceIn(1, 2500)) }, valueRange = 1f..2500f, modifier = Modifier.fillMaxWidth().testTag("bot_elo_slider"))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("1250", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("2500", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.chooseSide, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.weight(1f))
                        FilterChip(selected = selectedSide == PieceColor.WHITE, onClick = { selectedSide = PieceColor.WHITE }, label = { Text(strings.sideWhite) })
                        FilterChip(selected = selectedSide == PieceColor.BLACK, onClick = { selectedSide = PieceColor.BLACK }, label = { Text(strings.sideBlack) })
                        FilterChip(selected = selectedSide == null, onClick = { selectedSide = null }, label = { Text(strings.sideRandom) })
                    }

                    Button(onClick = { onStartBotMatch(selectedSide) }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(52.dp).testTag("play_bot_button")) {
                        Icon(Icons.Filled.PlayArrow, null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.startMatch, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable(onClick = onStartOnlineMatch).testTag("play_online_card"),
                shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp
            ) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Public, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(26.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(strings.playOnline, style = MaterialTheme.typography.titleLarge)
                        Text(strings.playOnlineDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Filled.PlayArrow, contentDescription = strings.playOnline, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showAvatarEditor) {
        AvatarEditorDialog(strings.editBotAvatarTitle, settings.botAvatar, strings, { showAvatarEditor = false }) { newAvatar ->
            onBotAvatarSave(newAvatar); showAvatarEditor = false
        }
    }
}
