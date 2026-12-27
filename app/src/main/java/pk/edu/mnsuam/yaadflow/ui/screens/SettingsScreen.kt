package pk.edu.mnsuam.yaadflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pk.edu.mnsuam.yaadflow.model.AppLanguage
import pk.edu.mnsuam.yaadflow.model.SchedulerType
import pk.edu.mnsuam.yaadflow.model.ThemeMode
import pk.edu.mnsuam.yaadflow.ui.components.YaadIcons
import pk.edu.mnsuam.yaadflow.ui.theme.LocalYaadColors
import pk.edu.mnsuam.yaadflow.ui.viewmodel.YaadFlowUiState

@Composable
fun SettingsScreen(
    state: YaadFlowUiState,
    onSchedulerChange: (SchedulerType) -> Unit,
    onRetentionChange: (Float) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onShowUrduFrontChange: (Boolean) -> Unit,
    onTtsRateChange: (Float) -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onTestNotification: () -> Unit,
    onRunSecurityTest: () -> Unit,
    onExportJson: () -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val yaad = LocalYaadColors.current
    val settings = state.settings
    val ur = state.isUrduUi

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = if (ur) "ترتیبات اور سیکیورٹی" else "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Scheduler engine, OLED theme, Urdu RTL & Keystore backup",
                    style = MaterialTheme.typography.bodyMedium,
                    color = yaad.mutedText
                )
            }
        }

        // Spaced Repetition Engine
        item {
            SectionCard(title = if (ur) "میموری الگورتھم" else "Spaced Repetition Engine") {
                SegmentedChoices(
                    options = SchedulerType.entries.map { it.shortName },
                    selectedIndex = SchedulerType.entries.indexOf(settings.scheduler),
                    onSelect = { onSchedulerChange(SchedulerType.entries[it]) }
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (settings.scheduler == SchedulerType.FSRS5)
                        "FSRS-5 models Difficulty, Stability, and Retrievability with 19 weights."
                    else
                        "SM-2 uses a classic ease factor (minimum 1.3) for baseline comparison.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = yaad.mutedText
                )
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Desired Retention Target", style = MaterialTheme.typography.labelLarge)
                    Text("${(settings.desiredRetention * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = settings.desiredRetention,
                    onValueChange = onRetentionChange,
                    valueRange = 0.80f..0.97f
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily Review Goal", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(10, 20, 30, 50).forEach { goal ->
                            val sel = settings.dailyGoal == goal
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { onDailyGoalChange(goal) }
                            ) {
                                Text(
                                    "$goal",
                                    color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Appearance & Language
        item {
            SectionCard(title = if (ur) "ظاہری شکل اور زبان" else "Appearance & Bilingual RTL") {
                Text("Theme", style = MaterialTheme.typography.labelLarge)
                SegmentedChoices(
                    options = ThemeMode.entries.map { if (ur) it.labelUr else it.labelEn },
                    selectedIndex = ThemeMode.entries.indexOf(settings.themeMode),
                    onSelect = { onThemeChange(ThemeMode.entries[it]) }
                )
                Spacer(Modifier.height(6.dp))
                Text("App Language & Layout Direction", style = MaterialTheme.typography.labelLarge)
                SegmentedChoices(
                    options = AppLanguage.entries.map { it.label },
                    selectedIndex = AppLanguage.entries.indexOf(settings.language),
                    onSelect = { onLanguageChange(AppLanguage.entries[it]) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show Urdu script on flashcards", style = MaterialTheme.typography.labelLarge)
                        Text("Toggle bilingual prompts during study", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
                    }
                    Switch(checked = settings.showUrduOnFront, onCheckedChange = onShowUrduFrontChange)
                }
            }
        }

        // Audio & Notifications
        item {
            SectionCard(title = "Offline TTS & WorkManager Reminders") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Speech Rate", style = MaterialTheme.typography.labelLarge)
                    Text("${String.format("%.1f", settings.ttsRate)}×", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Slider(value = settings.ttsRate, onValueChange = onTtsRateChange, valueRange = 0.7f..1.3f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily reminder notification", style = MaterialTheme.typography.labelLarge)
                        Text("24h WorkManager • battery-not-low", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
                    }
                    Switch(checked = settings.remindersEnabled, onCheckedChange = onRemindersChange)
                }
                OutlinedButton(
                    onClick = onTestNotification,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Send Test Due Reminder")
                }
            }
        }

        // Offline Sync, Backup & OWASP MASVS Security
        item {
            SectionCard(title = "Backup & Keystore Security") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(YaadIcons.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        "MASVS: allowBackup=false • cleartext disabled • ${state.analytics.pendingSyncCount} outbox items",
                        style = MaterialTheme.typography.labelMedium,
                        color = yaad.mutedText
                    )
                }
                Text(
                    "Keystore Check: ${state.securityStatus}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onRunSecurityTest,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("Verify AES-256") }
                    OutlinedButton(
                        onClick = onExportJson,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("Export JSON") }
                }
                OutlinedButton(
                    onClick = onResetDemo,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reset Demo Corpus & Logs", color = yaad.againFg)
                }
            }
        }

        // Academic Project Metadata
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("YaadFlow v1.0.0 • IT-603 Semester Project", style = MaterialTheme.typography.titleMedium)
                    Text("MNS University of Agriculture, Multan • BS Data Science", style = MaterialTheme.typography.bodyMedium, color = yaad.mutedText)
                    Text("Roll No: 2023-uam-4635 • Kotlin + Jetpack Compose + SQLite + FSRS-5", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    val yaad = LocalYaadColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = yaad.cardElevated,
        border = BorderStroke(1.dp, yaad.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            content()
        }
    }
}

@Composable
private fun SegmentedChoices(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val yaad = LocalYaadColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(idx) },
                shape = RoundedCornerShape(9.dp),
                color = if (selected) yaad.cardElevated else Color.Transparent,
                shadowElevation = if (selected) 1.dp else 0.dp
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) MaterialTheme.colorScheme.primary else yaad.mutedText,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                )
            }
        }
    }
}
