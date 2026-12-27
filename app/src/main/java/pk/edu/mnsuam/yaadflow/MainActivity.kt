package pk.edu.mnsuam.yaadflow

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import pk.edu.mnsuam.yaadflow.model.StudyMode
import pk.edu.mnsuam.yaadflow.ui.components.YaadIcons
import pk.edu.mnsuam.yaadflow.ui.screens.DecksScreen
import pk.edu.mnsuam.yaadflow.ui.screens.InsightsScreen
import pk.edu.mnsuam.yaadflow.ui.screens.SettingsScreen
import pk.edu.mnsuam.yaadflow.ui.screens.StudyScreen
import pk.edu.mnsuam.yaadflow.ui.screens.TodayScreen
import pk.edu.mnsuam.yaadflow.ui.theme.LocalYaadColors
import pk.edu.mnsuam.yaadflow.ui.theme.YaadFlowTheme
import pk.edu.mnsuam.yaadflow.ui.viewmodel.AppTab
import pk.edu.mnsuam.yaadflow.ui.viewmodel.YaadFlowViewModel
import pk.edu.mnsuam.yaadflow.util.TtsManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YaadFlowRoot()
        }
    }
}

@Composable
fun YaadFlowRoot(vm: YaadFlowViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val ttsManager = remember { TtsManager(context) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.updateReminders(true)
        else vm.showToast("Notification permission denied")
    }

    DisposableEffect(Unit) {
        onDispose { ttsManager.shutdown() }
    }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearToast()
    }

    val shareBackup: () -> Unit = {
        vm.exportBackupJson { json ->
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_SUBJECT, "YaadFlow Flashcard Backup")
                putExtra(Intent.EXTRA_TEXT, json)
            }
            context.startActivity(Intent.createChooser(send, "Export YaadFlow JSON Backup"))
        }
    }

    val layoutDir = if (state.settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    YaadFlowTheme(themeMode = state.settings.themeMode) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            // Back handling for fullscreen study mode and deck detail view
            BackHandler(enabled = state.study.active || state.selectedDeckDetailId != null) {
                if (state.study.active) vm.closeStudySession()
                else vm.openDeckDetail(null)
            }

            if (state.study.active) {
                Box(modifier = Modifier.fillMaxSize()) {
                    StudyScreen(
                        study = state.study,
                        isUrduUi = state.isUrduUi,
                        schedulerLabel = state.settings.scheduler.shortName,
                        onClose = vm::closeStudySession,
                        onModeChange = vm::setStudyMode,
                        onToggleFlip = vm::toggleFlip,
                        onSetFlipped = vm::setFlipped,
                        onRevealCloze = vm::revealCloze,
                        onToggleUrduSide = vm::toggleCardUrdu,
                        onSelectQuizOption = vm::selectQuizOption,
                        onGrade = vm::gradeCurrentCard,
                        onUndo = vm::undoLastGrade,
                        onBookmark = vm::toggleBookmark,
                        onSpeak = { text, isUrdu ->
                            val status = ttsManager.speak(text, isUrdu, state.settings.ttsRate)
                            vm.showToast(status)
                        },
                        onPracticeAgain = {
                            vm.startStudySession(
                                deckId = state.study.deckId,
                                deckTitle = state.study.deckTitle,
                                mode = state.study.mode
                            )
                        }
                    )
                }
            } else {
                val yaad = LocalYaadColors.current
                val ur = state.isUrduUi
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = yaad.cardElevated,
                            tonalElevation = 0.dp
                        ) {
                            val items = listOf(
                                Triple(AppTab.TODAY, if (ur) "آج" else "Today", YaadIcons.Home),
                                Triple(AppTab.DECKS, if (ur) "ڈیکس" else "Decks", YaadIcons.Decks),
                                Triple(AppTab.INSIGHTS, if (ur) "جائزہ" else "Insights", YaadIcons.Insights),
                                Triple(AppTab.SETTINGS, if (ur) "ترتیبات" else "Settings", YaadIcons.Settings)
                            )
                            items.forEach { (tab, label, icon) ->
                                NavigationBarItem(
                                    selected = state.currentTab == tab,
                                    onClick = { vm.selectTab(tab) },
                                    icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp)) },
                                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (state.currentTab) {
                            AppTab.TODAY -> TodayScreen(
                                state = state,
                                onStartStudy = { deckId, title, mode, savedOnly ->
                                    vm.startStudySession(deckId, title, mode, savedOnly)
                                },
                                onOpenDeck = { id ->
                                    vm.selectTab(AppTab.DECKS)
                                    vm.openDeckDetail(id)
                                },
                                onViewAllDecks = {
                                    vm.updateDeckFilter("All")
                                    vm.selectTab(AppTab.DECKS)
                                },
                                onOpenNsct = {
                                    vm.updateDeckFilter("NSCT")
                                    vm.selectTab(AppTab.DECKS)
                                }
                            )
                            AppTab.DECKS -> DecksScreen(
                                state = state,
                                onSearchChange = vm::updateSearch,
                                onFilterChange = vm::updateDeckFilter,
                                onOpenDeck = vm::openDeckDetail,
                                onStartStudy = { deckId, title, mode, savedOnly ->
                                    vm.startStudySession(deckId, title, mode, savedOnly)
                                },
                                onCreateDeck = vm::createDeck,
                                onDeleteDeck = vm::deleteDeck,
                                onAddCard = vm::addCard,
                                onDeleteCard = vm::deleteCard,
                                onToggleBookmark = vm::toggleBookmark,
                                onExportJson = shareBackup
                            )
                            AppTab.INSIGHTS -> InsightsScreen(
                                state = state,
                                onComparisonProvider = vm::fsrsVsSm2Comparison,
                                onCurveSamples = vm::forgettingCurveSamples
                            )
                            AppTab.SETTINGS -> SettingsScreen(
                                state = state,
                                onSchedulerChange = vm::updateScheduler,
                                onRetentionChange = vm::updateRetention,
                                onDailyGoalChange = vm::updateDailyGoal,
                                onThemeChange = vm::updateThemeMode,
                                onLanguageChange = vm::updateLanguage,
                                onShowUrduFrontChange = vm::updateShowUrduOnFront,
                                onTtsRateChange = vm::updateTtsRate,
                                onRemindersChange = { enabled ->
                                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        vm.updateReminders(enabled)
                                    }
                                },
                                onTestNotification = vm::triggerTestNotification,
                                onRunSecurityTest = vm::runSecuritySelfTest,
                                onExportJson = shareBackup,
                                onResetDemo = vm::resetDemoData
                            )
                        }
                    }
                }
            }
        }
    }
}
