package pk.edu.mnsuam.yaadflow.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import pk.edu.mnsuam.yaadflow.model.DailyActivityPoint
import pk.edu.mnsuam.yaadflow.model.ForecastPoint
import pk.edu.mnsuam.yaadflow.ui.theme.LocalYaadColors

@Composable
fun DailyGoalRing(
    completed: Int,
    goal: Int,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
    trackColor: Color = Color.White.copy(alpha = 0.22f),
    progressColor: Color = Color(0xFFFCD34D)
) {
    val ratio = if (goal <= 0) 0f else (completed.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 7.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = ratio * 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$completed/$goal",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${(ratio * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.80f)
            )
        }
    }
}

@Composable
fun StudyHeatmap28(
    points: List<DailyActivityPoint>,
    modifier: Modifier = Modifier
) {
    val yaad = LocalYaadColors.current
    val rows = points.chunked(7)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                week.forEach { pt ->
                    val color = when {
                        pt.count == 0 -> yaad.heatLevel0
                        pt.count <= 4 -> yaad.heatLevel1
                        pt.count <= 8 -> yaad.heatLevel2
                        pt.count <= 12 -> yaad.heatLevel3
                        else -> yaad.heatLevel4
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(26.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(color),
                        contentAlignment = Alignment.Center
                    ) {
                        if (pt.count > 0) {
                            Text(
                                text = "${pt.count}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (pt.count >= 9) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Less", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
            Spacer(Modifier.width(6.dp))
            listOf(yaad.heatLevel0, yaad.heatLevel1, yaad.heatLevel2, yaad.heatLevel3, yaad.heatLevel4).forEach { c ->
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(c)
                )
                Spacer(Modifier.width(3.dp))
            }
            Spacer(Modifier.width(3.dp))
            Text("More", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
        }
    }
}

@Composable
fun ForecastBarChart(
    points: List<ForecastPoint>,
    modifier: Modifier = Modifier
) {
    val yaad = LocalYaadColors.current
    val primary = MaterialTheme.colorScheme.primary
    val accent = yaad.streakAmber
    val maxVal = points.maxOfOrNull { it.dueCount + it.newOrLearningCount }?.coerceAtLeast(1) ?: 1

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
        ) {
            if (points.isEmpty()) return@Canvas
            val barCount = points.size
            val slotW = size.width / barCount
            val barW = slotW * 0.56f
            val baseY = size.height - 6.dp.toPx()
            val maxH = size.height - 20.dp.toPx()

            // Subtle baseline
            drawLine(
                color = yaad.subtleBorder,
                start = Offset(0f, baseY),
                end = Offset(size.width, baseY),
                strokeWidth = 1.dp.toPx()
            )

            points.forEachIndexed { idx, pt ->
                val x = idx * slotW + (slotW - barW) / 2f
                val reviewH = (pt.dueCount.toFloat() / maxVal) * maxH
                val newH = (pt.newOrLearningCount.toFloat() / maxVal) * maxH
                if (reviewH > 0f) {
                    drawRoundRect(
                        color = primary,
                        topLeft = Offset(x, baseY - reviewH),
                        size = Size(barW, reviewH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
                if (newH > 0f) {
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(x, baseY - reviewH - newH - if (reviewH > 0f) 2.dp.toPx() else 0f),
                        size = Size(barW, newH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                val total = pt.dueCount + pt.newOrLearningCount
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$total",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = yaad.mutedText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun ForgettingCurveChart(
    samples: List<Pair<Int, Double>>,
    targetRetention: Float,
    modifier: Modifier = Modifier
) {
    val yaad = LocalYaadColors.current
    val primary = MaterialTheme.colorScheme.primary
    val amber = yaad.streakAmber

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        if (samples.size < 2) return@Canvas
        val padL = 8.dp.toPx()
        val padR = 8.dp.toPx()
        val padT = 10.dp.toPx()
        val padB = 18.dp.toPx()
        val chartW = size.width - padL - padR
        val chartH = size.height - padT - padB

        val maxDay = samples.last().first.coerceAtLeast(1).toFloat()

        // Horizontal guide lines at 50% and target retention
        val yTarget = padT + (1f - targetRetention) * chartH
        drawLine(
            color = amber,
            start = Offset(padL, yTarget),
            end = Offset(size.width - padR, yTarget),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
        drawLine(
            color = yaad.subtleBorder,
            start = Offset(padL, padT + chartH),
            end = Offset(size.width - padR, padT + chartH),
            strokeWidth = 1.dp.toPx()
        )

        val linePath = Path()
        val fillPath = Path()
        samples.forEachIndexed { idx, (day, ret) ->
            val x = padL + (day / maxDay) * chartW
            val y = padT + (1f - ret.toFloat().coerceIn(0f, 1f)) * chartH
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, padT + chartH)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(padL + chartW, padT + chartH)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(primary.copy(alpha = 0.28f), primary.copy(alpha = 0.02f)),
                startY = padT,
                endY = padT + chartH
            )
        )
        drawPath(
            path = linePath,
            color = primary,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
