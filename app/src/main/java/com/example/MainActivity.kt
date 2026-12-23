package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.i18n.Strings
import com.example.model.MainTab
import com.example.ui.screens.BotSetupScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OnlineMatchScreen
import com.example.ui.screens.PuzzleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BotMatTheme
import com.example.viewmodel.BotMatViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BotMatTheme {
                BotMatApp()
            }
        }
    }
}

@Composable
fun BotMatApp(vm: BotMatViewModel = viewModel()) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val activeGame by vm.activeGame.collectAsStateWithLifecycle()
    val isOnlineOpen by vm.isOnlineScreenOpen.collectAsStateWithLifecycle()
    val isBotSetupOpen by vm.isBotSetupOpen.collectAsStateWithLifecycle()
    val p2pStatus by vm.p2pStatus.collectAsStateWithLifecycle()
    val apiTestState by vm.apiTestState.collectAsStateWithLifecycle()
    val strings = Strings.of(settings.language)

    val showBottomBar = settings.isOnboarded && activeGame == null && !isOnlineOpen && !isBotSetupOpen

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    val items = listOf(
                        Triple(MainTab.HOME, strings.tabHome, Icons.Filled.Home to Icons.Outlined.Home),
                        Triple(MainTab.PUZZLE, strings.tabPuzzle, Icons.Filled.Extension to Icons.Outlined.Extension),
                        Triple(MainTab.LEARN, strings.tabLearn, Icons.Filled.MenuBook to Icons.Outlined.MenuBook),
                        Triple(MainTab.SETTINGS, strings.tabSettings, Icons.Filled.Settings to Icons.Outlined.Settings)
                    )
                    items.forEach { (tab, label, icons) ->
                        val selected = activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { vm.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) icons.first else icons.second,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                !settings.isOnboarded -> {
                    OnboardingScreen(
                        strings = strings,
                        apiTestState = apiTestState,
                        onTestKey = { p, k, m -> vm.testApiKey(p, k, m) },
                        onConfirm = { p, k, m -> vm.completeOnboarding(p, k, m) }
                    )
                }
                activeGame != null -> {
                    val g = activeGame!!
                    GameScreen(
                        game = g,
                        settings = settings,
                        strings = strings,
                        onSquareTap = vm::onSquareTapped,
                        onPieceDragMove = vm::onPieceDragged,
                        onConfirmPromotion = vm::confirmPromotion,
                        onOpenGear = { vm.setGearDialogVisible(true) },
                        onCloseGear = { vm.setGearDialogVisible(false) },
                        onToggleSuggestions = vm::toggleSuggestions,
                        onToggleThreats = vm::toggleThreats,
                        onToggleMoveSymbols = vm::toggleMoveSymbols,
                        onResign = vm::resignGame,
                        onBack = vm::closeGame,
                        onPlayAgain = {
                            when (g.mode) {
                                com.example.model.GameMode.BOT -> vm.startBotGame(g.playerColor)
                                com.example.model.GameMode.OFFLINE_BOT -> vm.startOfflineBotGame(g.playerColor)
                                com.example.model.GameMode.LEARN -> vm.startLearnGame()
                                com.example.model.GameMode.PUZZLE -> vm.retryCurrentPuzzle()
                                com.example.model.GameMode.ONLINE -> vm.closeGame()
                            }
                        },
                        onNextPuzzle = vm::startNextPuzzle,
                        onRetryPuzzle = vm::retryCurrentPuzzle,
                        onHintPuzzle = vm::showPuzzleHint
                    )
                }
                isBotSetupOpen -> {
                    BotSetupScreen(
                        settings = settings,
                        strings = strings,
                        onAiBotEloChange = vm::setBotElo,
                        onOfflineBotEloChange = vm::setOfflineBotElo,
                        onAiBotAvatarSave = vm::updateBotAvatar,
                        onOfflineBotAvatarSave = vm::updateOfflineBotAvatar,
                        onStartAiBotMatch = vm::startBotGame,
                        onStartOfflineBotMatch = vm::startOfflineBotGame,
                        onBack = vm::closeBotSetup
                    )
                }
                isOnlineOpen -> {
                    val countryCode by vm.localCountryCode.collectAsStateWithLifecycle()
                    OnlineMatchScreen(
                        status = p2pStatus,
                        initialPlayerName = settings.playerName,
                        countryCode = countryCode,
                        strings = strings,
                        onRefreshCountry = vm::refreshCountryCode,
                        onStartSearch = vm::startOnlineSearch,
                        onCancel = vm::cancelOnlineMatchmaking
                    )
                }
                else -> {
                    when (activeTab) {
                        MainTab.HOME -> HomeScreen(
                            settings = settings,
                            strings = strings,
                            onOpenBotSetup = vm::openBotSetup,
                            onStartOnlineMatch = vm::openOnlineMatchmaking
                        )
                        MainTab.PUZZLE -> PuzzleScreen(
                            puzzles = vm.puzzles,
                            solvedIds = settings.solvedPuzzleIds,
                            strings = strings,
                            onSelectPuzzle = vm::startPuzzle
                        )
                        MainTab.LEARN -> LearnScreen(
                            settings = settings,
                            strings = strings,
                            onStartLearnMatch = vm::startLearnGame
                        )
                        MainTab.SETTINGS -> SettingsScreen(
                            settings = settings,
                            strings = strings,
                            apiTestState = apiTestState,
                            onSaveApi = vm::updateApiSettings,
                            onTestApi = vm::testApiKey,
                            onBoardThemeChange = vm::setBoardTheme,
                            onCoachChange = vm::setCoach,
                            onCoachAvatarSave = vm::updateCoachAvatar,
                            onLanguageChange = vm::setLanguage
                        )
                    }
                }
            }
        }
    }
}
