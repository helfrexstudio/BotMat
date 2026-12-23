package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.i18n.LocalizedStrings
import com.example.model.GameMode

@Composable
fun GameGearDialog(
    mode: GameMode,
    strings: LocalizedStrings,
    showSuggestions: Boolean,
    showThreats: Boolean,
    showMoveSymbols: Boolean,
    onToggleSuggestions: (Boolean) -> Unit,
    onToggleThreats: (Boolean) -> Unit,
    onToggleMoveSymbols: (Boolean) -> Unit,
    onResign: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.gameSettings, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("gear_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = strings.closeBtn, tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                when (mode) {
                    GameMode.BOT, GameMode.OFFLINE_BOT, GameMode.LEARN -> {
                        ToggleOptionRow(Icons.Outlined.TrendingUp, strings.suggestionArrows, showSuggestions, onToggleSuggestions, "toggle_suggestions")
                        ToggleOptionRow(Icons.Outlined.WarningAmber, strings.threatArrows, showThreats, onToggleThreats, "toggle_threats")
                        ToggleOptionRow(Icons.Outlined.AutoAwesome, strings.moveSymbols, showMoveSymbols, onToggleMoveSymbols, "toggle_move_symbols")
                    }
                    GameMode.PUZZLE -> ToggleOptionRow(Icons.Outlined.AutoAwesome, strings.moveSymbols, showMoveSymbols, onToggleMoveSymbols, "toggle_move_symbols")
                    GameMode.ONLINE -> Text(strings.onlineNoAssistsNote, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 6.dp))
                }
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = { onDismiss(); onResign() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C), contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("resign_game_button")
                ) {
                    Icon(Icons.Filled.Flag, contentDescription = null)
                    Text("  ${strings.resignGame}", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ToggleOptionRow(icon: ImageVector, label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, testTag: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
    }
}
