package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.i18n.LocalizedStrings
import com.example.model.PuzzleDifficulty
import com.example.model.PuzzleItem

@Composable
fun PuzzleScreen(
    puzzles: List<PuzzleItem>,
    solvedIds: Set<Int>,
    strings: LocalizedStrings,
    onSelectPuzzle: (PuzzleItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDiff by remember { mutableStateOf<PuzzleDifficulty?>(null) }
    val filtered = remember(puzzles, selectedDiff) {
        if (selectedDiff == null) puzzles else puzzles.filter { it.difficulty == selectedDiff }
    }
    val progress = if (puzzles.isEmpty()) 0f else solvedIds.size.toFloat() / puzzles.size.toFloat()

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp).padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(strings.puzzleTitle, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.puzzleProgress(solvedIds.size, puzzles.size), style = MaterialTheme.typography.titleSmall)
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = MaterialTheme.colorScheme.secondary)
                }
            }
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedDiff == null, onClick = { selectedDiff = null }, label = { Text("${strings.puzzleListAll} (${puzzles.size})") })
                PuzzleDifficulty.entries.forEach { diff ->
                    val count = puzzles.count { it.difficulty == diff }
                    FilterChip(
                        selected = selectedDiff == diff, onClick = { selectedDiff = diff },
                        label = { Text("${strings.difficultyName(diff)} ($count)") },
                        leadingIcon = if (diff == PuzzleDifficulty.BRILLIANT) ({ Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface) }) else null
                    )
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 68.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f).testTag("puzzle_grid")
            ) {
                items(filtered, key = { it.id }) { item ->
                    val isSolved = item.id in solvedIds
                    val accentColor = when (item.difficulty) {
                        PuzzleDifficulty.EASY -> MaterialTheme.colorScheme.tertiary
                        PuzzleDifficulty.MEDIUM -> MaterialTheme.colorScheme.secondary
                        PuzzleDifficulty.HARD -> MaterialTheme.colorScheme.onSurfaceVariant
                        PuzzleDifficulty.BRILLIANT -> MaterialTheme.colorScheme.primary
                    }
                    Surface(
                        modifier = Modifier.height(64.dp).clip(RoundedCornerShape(14.dp)).border(if (isSolved) 2.dp else 1.dp, if (isSolved) accentColor else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)).clickable { onSelectPuzzle(item) }.testTag("puzzle_item_${item.id}"),
                        color = if (isSolved) accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface, tonalElevation = 1.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${item.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                if (item.isBrilliant) Text("!!", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                else if (item.solutionUci.size >= 3) Text("${(item.solutionUci.size + 1) / 2}M", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isSolved) Icon(Icons.Filled.CheckCircle, null, tint = accentColor, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(14.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
