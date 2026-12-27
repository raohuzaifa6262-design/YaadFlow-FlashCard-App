package pk.edu.mnsuam.yaadflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pk.edu.mnsuam.yaadflow.model.CardState
import pk.edu.mnsuam.yaadflow.model.ReviewRating
import pk.edu.mnsuam.yaadflow.ui.components.ForecastBarChart
import pk.edu.mnsuam.yaadflow.ui.components.ForgettingCurveChart
import pk.edu.mnsuam.yaadflow.ui.components.StudyHeatmap28
import pk.edu.mnsuam.yaadflow.ui.theme.LocalYaadColors
import pk.edu.mnsuam.yaadflow.ui.theme.parseHexColor
import pk.edu.mnsuam.yaadflow.ui.viewmodel.YaadFlowUiState

@Composable
fun InsightsScreen(
    state: YaadFlowUiState,
    onComparisonProvider: () -> Pair<Map<ReviewRating, pk.edu.mnsuam.yaadflow.model.SchedulingOutcome>, Map<ReviewRating, pk.edu.mnsuam.yaadflow.model.SchedulingOutcome>>?,
    onCurveSamples: (Double) -> List<Pair<Int, Double>>,
    modifier: Modifier = Modifier
) {
    val yaad = LocalYaadColors.current
    val ur = state.isUrduUi
    val stats = state.analytics
    val sampleCard = state.allCards.firstOrNull { it.state == CardState.REVIEW }
    val sampleStability = sampleCard?.stability?.coerceAtLeast(1.0) ?: 6.0
    val curve = onCurveSamples(sampleStability)
    val comparison = onComparisonProvider()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = if (ur) "سیکھنے کا تجزیہ" else "Learning Insights",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Cognitive telemetry powered by ${state.settings.scheduler.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = yaad.mutedText
                )
            }
        }

        // KPI Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InsightKpi("Retention", "${stats.retentionPercent}%", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                InsightKpi("Reviews", "${stats.reviewedTotal}", yaad.easyFg, Modifier.weight(1f))
                InsightKpi("Best Streak", "${stats.longestStreak}d", yaad.streakAmber, Modifier.weight(1f))
            }
        }

        // 28-Day Heatmap
        item {
            InsightCard(
                title = if (ur) "28 دن کا تسلسل" else "28-Day Study Heatmap",
                subtitle = "Daily review volume stored offline in review_logs"
            ) {
                StudyHeatmap28(points = stats.heatmap28Days)
            }
        }

        // 7-Day Review Forecast
        item {
            InsightCard(
                title = if (ur) "آئندہ 7 دن کا شیڈول" else "7-Day Review Forecast",
                subtitle = "Teal = scheduled reviews · Amber = new queue"
            ) {
                ForecastBarChart(points = stats.forecast7Days)
            }
        }

        // FSRS-5 Forgetting Curve
        item {
            InsightCard(
                title = "FSRS-5 Forgetting Curve",
                subtitle = "R(t, S) = (1 + (19/81)·t/S)⁻⁰·⁵  •  S = ${String.format("%.1f", sampleStability)}d  •  Target ${(state.settings.desiredRetention * 100).toInt()}%"
            ) {
                ForgettingCurveChart(samples = curve, targetRetention = state.settings.desiredRetention)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Day 0 (100%)", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
                    Text("Dashed: ${(state.settings.desiredRetention * 100).toInt()}% review trigger", style = MaterialTheme.typography.labelMedium, color = yaad.streakAmber)
                    Text("Day 30", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
                }
            }
        }

        // FSRS-5 vs SM-2 Trade-off Lab
        if (comparison != null) {
            val (fsrsMap, sm2Map) = comparison
            item {
                InsightCard(
                    title = "Algorithm Lab: FSRS-5 vs SM-2",
                    subtitle = "Live next-interval projection for the same review card (${sampleCard?.front ?: "Sample"})"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Rating", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText, modifier = Modifier.weight(1.2f))
                        Text("FSRS-5", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                        Text("SM-2", style = MaterialTheme.typography.labelMedium, color = yaad.easyFg, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = yaad.subtleBorder)
                    Spacer(Modifier.height(6.dp))
                    ReviewRating.entries.forEach { rating ->
                        val fLabel = fsrsMap[rating]?.intervalLabel ?: "-"
                        val sLabel = sm2Map[rating]?.intervalLabel ?: "-"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(rating.labelEn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.2f))
                            Text(fLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                            Text(sLabel, style = MaterialTheme.typography.bodyMedium, color = yaad.easyFg, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Deck Mastery Breakdown
        item {
            InsightCard(
                title = if (ur) "ڈیک مہارت" else "Deck Mastery Breakdown",
                subtitle = "Mastered = Review state with Stability ≥ 14 days"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.decks.forEach { deck ->
                        val accent = parseHexColor(deck.accentHex)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(deck.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${(deck.masteryRatio * 100).toInt()}% (${deck.masteredCards}/${deck.totalCards})", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
                            }
                            LinearProgressIndicator(
                                progress = { deck.masteryRatio },
                                color = accent,
                                trackColor = accent.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightKpi(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val yaad = LocalYaadColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = yaad.cardElevated,
        border = BorderStroke(1.dp, yaad.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = color, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
        }
    }
}

@Composable
private fun InsightCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    val yaad = LocalYaadColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = yaad.cardElevated,
        border = BorderStroke(1.dp, yaad.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
            }
            content()
        }
    }
}
