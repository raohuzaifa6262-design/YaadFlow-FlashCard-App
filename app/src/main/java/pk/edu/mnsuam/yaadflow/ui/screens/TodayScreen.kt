package pk.edu.mnsuam.yaadflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pk.edu.mnsuam.yaadflow.model.Deck
import pk.edu.mnsuam.yaadflow.model.StudyMode
import pk.edu.mnsuam.yaadflow.ui.components.DailyGoalRing
import pk.edu.mnsuam.yaadflow.ui.components.YaadIcons
import pk.edu.mnsuam.yaadflow.ui.theme.LocalYaadColors
import pk.edu.mnsuam.yaadflow.ui.theme.parseHexColor
import pk.edu.mnsuam.yaadflow.ui.viewmodel.YaadFlowUiState

@Composable
fun TodayScreen(
    state: YaadFlowUiState,
    onStartStudy: (deckId: Long?, title: String?, mode: StudyMode, savedOnly: Boolean) -> Unit,
    onOpenDeck: (Long) -> Unit,
    onViewAllDecks: () -> Unit,
    onOpenNsct: () -> Unit = onViewAllDecks,
    modifier: Modifier = Modifier
) {
    val yaad = LocalYaadColors.current
    val ur = state.isUrduUi
    val stats = state.analytics

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(fromStart = 18.dp, top = 12.dp, end = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial top header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (ur) "یاد فلو • ${state.settings.scheduler.shortName}" else "YaadFlow • ${state.settings.scheduler.shortName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (ur) "آج کا مطالعہ" else "Ready to recall?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Surface(
                    color = yaad.streakAmberBg,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, yaad.streakAmber.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = YaadIcons.Flame,
                            contentDescription = null,
                            tint = yaad.streakAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (ur) "${stats.currentStreak} دن" else "${stats.currentStreak}d streak",
                            style = MaterialTheme.typography.labelLarge,
                            color = yaad.streakAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Hero Priority Queue Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(listOf(yaad.heroStart, yaad.heroEnd))
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (ur) "آج کی قطار" else "DUE TODAY QUEUE",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.78f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (ur) "${stats.totalDueNow} کارڈز باقی" else "${stats.totalDueNow} cards waiting",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (ur)
                                    "تقریباً ${stats.estimatedMinutes} منٹ • یادداشت ${stats.retentionPercent}%"
                                else
                                    "~${stats.estimatedMinutes} min session • ${stats.retentionPercent}% retention",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        DailyGoalRing(completed = stats.reviewedToday, goal = state.settings.dailyGoal)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onStartStudy(null, null, StudyMode.FLIP, false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF0A393A)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(YaadIcons.Play, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (ur) "مطالعہ شروع کریں" else "Start Reviewing",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.clickable { onStartStudy(null, if (ur) "محفوظ کارڈز" else "Bookmarked Cards", StudyMode.FLIP, true) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(YaadIcons.BookmarkFilled, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${stats.totalSaved}", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // HEC NSCT 23 Jan Exam Readiness Banner
        item {
            val nsctDecks = state.decks.filter { it.title.startsWith("NSCT") }
            if (nsctDecks.isNotEmpty()) {
                val nsctCards = nsctDecks.sumOf { it.totalCards }
                val nsctMastered = nsctDecks.sumOf { it.masteredCards }
                val daysLeft = nsctDaysRemaining()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onOpenNsct()
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = yaad.easyBg,
                    border = BorderStroke(1.dp, yaad.easyFg.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = yaad.easyFg,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$daysLeft",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (ur) "دن" else "days",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (ur) "ایچ ای سی NSCT (23 جنوری)" else "HEC NSCT Exam • 23 Jan",
                                style = MaterialTheme.typography.titleMedium,
                                color = yaad.easyFg,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (ur)
                                    "${nsctDecks.size} مضامین • $nsctMastered/$nsctCards تیار"
                                else
                                    "10 core subjects + Part B • $nsctMastered/$nsctCards mastered",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (ur) "کھولیں" else "Drill →",
                            style = MaterialTheme.typography.labelLarge,
                            color = yaad.easyFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Compact Metrics Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = if (ur) "مہارت" else "Mastered",
                    value = "${stats.totalMastered}/${stats.totalCards}",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = if (ur) "نئے کارڈز" else "New",
                    value = "${stats.totalNew}",
                    accent = yaad.easyFg,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "XP",
                    value = "${stats.totalXp}",
                    accent = yaad.streakAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Active Recall Quick Modes
        item {
            Text(
                text = if (ur) "مطالعے کے انداز" else "Study Modes",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModeCard(
                    title = if (ur) "تھری ڈی فلپ" else "3D Flip",
                    subtitle = if (ur) "فعال یادداشت" else "Active recall",
                    icon = YaadIcons.Flip,
                    tint = MaterialTheme.colorScheme.primary,
                    bg = yaad.goodBg,
                    modifier = Modifier.weight(1f)
                ) { onStartStudy(null, null, StudyMode.FLIP, false) }

                ModeCard(
                    title = if (ur) "خالی جگہ" else "Cloze Drill",
                    subtitle = if (ur) "سیاق و سباق" else "Fill-in context",
                    icon = YaadIcons.Spark,
                    tint = yaad.hardFg,
                    bg = yaad.hardBg,
                    modifier = Modifier.weight(1f)
                ) { onStartStudy(null, if (ur) "خالی جگہ مشق" else "Cloze Recall Drill", StudyMode.CLOZE, false) }

                ModeCard(
                    title = if (ur) "کوئز" else "Smart Quiz",
                    subtitle = if (ur) "چار آپشنز" else "4-choice MCQ",
                    icon = YaadIcons.Check,
                    tint = yaad.easyFg,
                    bg = yaad.easyBg,
                    modifier = Modifier.weight(1f)
                ) { onStartStudy(null, if (ur) "اسمارٹ کوئز" else "Smart Deck Quiz", StudyMode.QUIZ, false) }
            }
        }

        // Deck section header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (ur) "آپ کے ڈیکس" else "Your Decks",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (ur) "سب دیکھیں" else "Manage all",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onViewAllDecks() }
                )
            }
        }

        items(state.decks, key = { it.id }) { deck ->
            DeckSummaryRow(
                deck = deck,
                isUrdu = ur,
                onStudy = { onStartStudy(deck.id, if (ur && deck.titleUr.isNotBlank()) deck.titleUr else deck.title, StudyMode.FLIP, false) },
                onOpen = { onOpenDeck(deck.id) }
            )
        }
    }
}

private fun nsctDaysRemaining(): Long {
    val examCal = java.util.Calendar.getInstance().apply {
        set(2027, java.util.Calendar.JANUARY, 23, 9, 0, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    val diffMs = examCal.timeInMillis - System.currentTimeMillis()
    return (diffMs / 86_400_000L).coerceAtLeast(0L)
}

private fun PaddingValues(fromStart: androidx.compose.ui.unit.Dp, top: androidx.compose.ui.unit.Dp, end: androidx.compose.ui.unit.Dp, bottom: androidx.compose.ui.unit.Dp) =
    PaddingValues(start = fromStart, top = top, end = end, bottom = bottom)

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val yaad = LocalYaadColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = yaad.cardElevated,
        border = BorderStroke(1.dp, yaad.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = yaad.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val yaad = LocalYaadColors.current
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = yaad.cardElevated,
        border = BorderStroke(1.dp, yaad.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = yaad.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun DeckSummaryRow(
    deck: Deck,
    isUrdu: Boolean,
    onStudy: () -> Unit,
    onOpen: () -> Unit
) {
    val yaad = LocalYaadColors.current
    val accent = parseHexColor(deck.accentHex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        color = yaad.cardElevated,
        border = BorderStroke(1.dp, yaad.subtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isUrdu && deck.titleUr.isNotBlank()) deck.titleUr else deck.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (deck.dueCards > 0) {
                        Surface(
                            color = accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "${deck.dueCards} due",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = if (isUrdu) deck.title else deck.titleUr.ifBlank { deck.subtitle },
                    style = MaterialTheme.typography.bodyMedium,
                    color = yaad.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { deck.masteryRatio },
                        color = accent,
                        trackColor = accent.copy(alpha = 0.14f),
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "${deck.masteredCards}/${deck.totalCards}",
                        style = MaterialTheme.typography.labelMedium,
                        color = yaad.mutedText
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onStudy)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = YaadIcons.Play,
                        contentDescription = "Study deck",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
