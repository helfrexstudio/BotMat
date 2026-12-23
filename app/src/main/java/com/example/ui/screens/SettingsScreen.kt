package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.LocalizedStrings
import com.example.model.ApiProvider
import com.example.model.AppLanguage
import com.example.model.AvatarConfig
import com.example.model.BoardTheme
import com.example.model.BotMatSettings
import com.example.model.CoachType
import com.example.ui.components.AvatarEditorDialog
import com.example.ui.components.AvatarPortrait
import com.example.ui.components.MiniBoardPreview
import com.example.viewmodel.ApiTestState

private enum class SettingsDialogType {
    LANGUAGE,
    BOARD_THEME,
    COACH,
    API
}

@Composable
fun SettingsScreen(
    settings: BotMatSettings,
    strings: LocalizedStrings,
    apiTestState: ApiTestState,
    onSaveApi: (ApiProvider, String, String) -> Unit,
    onTestApi: (ApiProvider, String, String) -> Unit,
    onBoardThemeChange: (BoardTheme) -> Unit,
    onCoachChange: (CoachType) -> Unit,
    onCoachAvatarSave: (CoachType, AvatarConfig) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    var openDialog by remember { mutableStateOf<SettingsDialogType?>(null) }
    var editingCoach by remember { mutableStateOf<CoachType?>(null) }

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
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            // 1. Language button
            SettingsMenuButton(
                icon = Icons.Filled.Language,
                title = strings.languageTitle,
                summary = settings.language.nativeName,
                testTag = "settings_btn_language",
                onClick = { openDialog = SettingsDialogType.LANGUAGE }
            )

            // 2. Board Theme button
            SettingsMenuButton(
                icon = Icons.Filled.Palette,
                title = strings.boardThemeTitle,
                summary = strings.themeName(settings.boardTheme),
                testTag = "settings_btn_board_theme",
                onClick = { openDialog = SettingsDialogType.BOARD_THEME }
            )

            // 3. Coach Selection button
            SettingsMenuButton(
                icon = Icons.Filled.Person,
                title = strings.coachSelectionTitle,
                summary = "${strings.coachName(settings.selectedCoach)} • ${strings.coachRole(settings.selectedCoach)}",
                testTag = "settings_btn_coach",
                onClick = { openDialog = SettingsDialogType.COACH }
            )

            // 4. API Connection button
            SettingsMenuButton(
                icon = Icons.Filled.Key,
                title = strings.apiSectionTitle,
                summary = settings.apiProvider.displayName,
                testTag = "settings_btn_api",
                onClick = { openDialog = SettingsDialogType.API }
            )

            Spacer(Modifier.height(6.dp))

            // 5. ABOUT / DEVELOPER — always directly visible on SettingsScreen
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(strings.aboutSectionTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("developer_attribution"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.developerLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = strings.developerName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${strings.appName} v1.0",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal dialogs for each grouped Settings button
    when (openDialog) {
        SettingsDialogType.LANGUAGE -> SettingsOptionDialog(
            title = strings.languageTitle,
            closeLabel = strings.closeBtn,
            onDismiss = { openDialog = null }
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = settings.language == lang
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .background(
                            if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                            else Color.Transparent
                        )
                        .clickable { onLanguageChange(lang) }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("lang_${lang.code}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lang.nativeName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Text(
                text = strings.themeModeNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        SettingsDialogType.BOARD_THEME -> SettingsOptionDialog(
            title = strings.boardThemeTitle,
            closeLabel = strings.closeBtn,
            onDismiss = { openDialog = null }
        ) {
            BoardTheme.entries.forEach { theme ->
                val selected = settings.boardTheme == theme
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .background(
                            if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                            else Color.Transparent
                        )
                        .clickable { onBoardThemeChange(theme) }
                        .padding(10.dp)
                        .testTag("theme_${theme.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniBoardPreview(theme = theme)
                    Text(
                        text = strings.themeName(theme),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        SettingsDialogType.COACH -> SettingsOptionDialog(
            title = strings.coachSelectionTitle,
            closeLabel = strings.closeBtn,
            onDismiss = { openDialog = null }
        ) {
            val rows = CoachType.entries.chunked(2)
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { coach ->
                        val selected = settings.selectedCoach == coach
                        val avatar = settings.coachAvatars[coach] ?: coach.defaultAvatar
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onCoachChange(coach) }
                                .testTag("coach_${coach.id}"),
                            color = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AvatarPortrait(
                                    config = avatar,
                                    size = 64.dp,
                                    borderColor = if (selected) MaterialTheme.colorScheme.tertiary else Color.Gray
                                )
                                Text(strings.coachName(coach), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(strings.coachRole(coach), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { editingCoach = settings.selectedCoach },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("customize_coach_avatar_button")
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.customizeCoachAvatar)
            }
        }

        SettingsDialogType.API -> ApiSettingsDialog(
            settings = settings,
            strings = strings,
            apiTestState = apiTestState,
            onSaveApi = onSaveApi,
            onTestApi = onTestApi,
            onDismiss = { openDialog = null }
        )

        null -> {}
    }

    editingCoach?.let { coach ->
        AvatarEditorDialog(
            title = "${strings.editCoachAvatarTitle} (${strings.coachName(coach)})",
            initialAvatar = settings.coachAvatars[coach] ?: coach.defaultAvatar,
            strings = strings,
            onDismiss = { editingCoach = null },
            onConfirm = { newAvatar ->
                onCoachAvatarSave(coach, newAvatar)
                editingCoach = null
            }
        )
    }
}

@Composable
private fun SettingsMenuButton(
    icon: ImageVector,
    title: String,
    summary: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsOptionDialog(
    title: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("settings_dialog_close")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = closeLabel,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun ApiSettingsDialog(
    settings: BotMatSettings,
    strings: LocalizedStrings,
    apiTestState: ApiTestState,
    onSaveApi: (ApiProvider, String, String) -> Unit,
    onTestApi: (ApiProvider, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var provider by remember(settings.apiProvider) { mutableStateOf(settings.apiProvider) }
    var apiKey by remember(settings.apiKey) { mutableStateOf(settings.apiKey) }
    var modelName by remember(settings.modelName) { mutableStateOf(settings.modelName) }
    var showKey by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }

    SettingsOptionDialog(
        title = strings.apiSectionTitle,
        closeLabel = strings.closeBtn,
        onDismiss = onDismiss
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ApiProvider.entries.forEach { p ->
                FilterChip(
                    selected = provider == p,
                    onClick = {
                        provider = p
                        modelName = p.defaultModel
                        savedBanner = false
                    },
                    label = { Text(p.displayName) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        OutlinedTextField(
            value = apiKey,
            onValueChange = {
                apiKey = it
                savedBanner = false
            },
            label = { Text(strings.changeApiKey) },
            trailingIcon = {
                IconButton(onClick = { showKey = !showKey }) {
                    Icon(
                        imageVector = if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = null
                    )
                }
            },
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = modelName,
            onValueChange = {
                modelName = it
                savedBanner = false
            },
            label = { Text(strings.modelLabel) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        when (apiTestState) {
            ApiTestState.Success -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF22C55E), modifier = Modifier.size(18.dp))
                Text(strings.connectionOk, color = Color(0xFF22C55E), style = MaterialTheme.typography.bodySmall)
            }
            is ApiTestState.Failed -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Text(strings.connectionFailed, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            else -> {}
        }

        if (savedBanner) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                Text(strings.savedToast, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodySmall)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { onTestApi(provider, apiKey, modelName) },
                enabled = apiKey.isNotBlank() && apiTestState !is ApiTestState.Testing,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                if (apiTestState is ApiTestState.Testing) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(strings.testConnection)
                }
            }
            Button(
                onClick = {
                    onSaveApi(provider, apiKey, modelName)
                    savedBanner = true
                },
                enabled = apiKey.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("settings_save_api_button")
            ) {
                Text(strings.saveBtn)
            }
        }
    }
}
