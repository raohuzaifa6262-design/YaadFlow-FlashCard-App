package pk.edu.mnsuam.yaadflow.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import pk.edu.mnsuam.yaadflow.model.CardState
import pk.edu.mnsuam.yaadflow.model.Flashcard
import pk.edu.mnsuam.yaadflow.model.McqQuestion
import pk.edu.mnsuam.yaadflow.model.ReviewRating
import pk.edu.mnsuam.yaadflow.model.SchedulingOutcome
import pk.edu.mnsuam.yaadflow.model.SessionSummary
import pk.edu.mnsuam.yaadflow.model.StudyMode
import pk.edu.mnsuam.yaadflow.scheduler.ClozeEngine
import pk.edu.mnsuam.yaadflow.ui.components.YaadIcons
import pk.edu.mnsuam.yaadflow.ui.theme.LocalYaadColors
import pk.edu.mnsuam.yaadflow.ui.viewmodel.StudySessionState
import kotlin.math.abs

@Composable
fun StudyScreen(
    study: StudySessionState,
    isUrduUi: Boolean,
    schedulerLabel: String,
    onClose: () -> Unit,
    onModeChange: (StudyMode) -> Unit,
    onToggleFlip: () -> Unit,
    onSetFlipped: (Boolean) -> Unit,
    onRevealCloze: () -> Unit,
    onToggleUrduSide: () -> Unit,
    onSelectQuizOption: (Int) -> Unit,
    onGrade: (ReviewRating) -> Unit,
    onUndo: () -> Unit,
    onBookmark: (Flashcard) -> Unit,
    onSpeak: (text: String, isUrdu: Boolean) -> Unit,
    onPracticeAgain: () -> Unit
) {
    val yaad = LocalYaadColors.current
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        // Focus Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onClose) {
                Icon(YaadIcons.Close, contentDescription = "Close study session")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = study.deckTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    text = "$schedulerLabel • ${study.currentIndex + 1} / ${study.queue.size.coerceAtLeast(1)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = yaad.mutedText
                )
            }
            if (study.undoStack.isNotEmpty()) {
                IconButton(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onUndo()
                }) {
                    Icon(YaadIcons.Undo, contentDescription = "Undo rating")
                }
            }
            study.currentCard?.let { card ->
                IconButton(onClick = {
                    val speakUrdu = (study.isFlipped && study.showUrduSide && card.backUr.isNotBlank())
                    val text = when {
                        study.isFlipped && speakUrdu -> card.backUr
                        study.isFlipped -> card.back
                        else -> card.front
                    }
                    onSpeak(text, speakUrdu)
                }) {
                    Icon(YaadIcons.Speaker, contentDescription = "Pronounce card")
                }
                IconButton(onClick = { onBookmark(card) }) {
                    Icon(
                        imageVector = if (card.isSaved) YaadIcons.BookmarkFilled else YaadIcons.BookmarkOutline,
                        contentDescription = "Save card",
                        tint = if (card.isSaved) yaad.streakAmber else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        val progress = if (study.queue.isEmpty()) 0f else
            ((study.currentIndex + if (study.summary != null) 1 else 0).toFloat() / study.queue.size.toFloat()).coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        )

        Spacer(Modifier.height(12.dp))

        if (study.summary != null) {
            SessionSummaryCard(
                summary = study.summary,
                isUrdu = isUrduUi,
                onDone = onClose,
                onPracticeAgain = onPracticeAgain,
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        // Segmented Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StudyMode.entries.forEach { mode ->
                val selected = study.mode == mode
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onModeChange(mode) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) yaad.cardElevated else Color.Transparent,
                    shadowElevation = if (selected) 1.dp else 0.dp
                ) {
                    Text(
                        text = if (isUrduUi) mode.labelUr else mode.labelEn,
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.primary else yaad.mutedText
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        val card = study.currentCard ?: return@Column

        // Center Active Recall Stage
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (study.mode) {
                StudyMode.FLIP -> FlipCardStage(
                    card = card,
                    isFlipped = study.isFlipped,
                    showUrdu = study.showUrduSide,
                    onToggleFlip = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleFlip()
                    },
                    onSetFlipped = { next ->
                        if (next != study.isFlipped) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetFlipped(next)
                        }
                    },
                    onToggleUrdu = onToggleUrduSide
                )
                StudyMode.CLOZE -> ClozeCardStage(
                    card = card,
                    revealed = study.clozeRevealed,
                    showUrdu = study.showUrduSide,
                    onReveal = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRevealCloze()
                    }
                )
                StudyMode.QUIZ -> {
                    study.quizQuestion?.let { q ->
                        QuizCardStage(
                            question = q,
                            selectedIndex = study.selectedQuizOption,
                            showUrduHint = study.showUrduSide,
                            onSelect = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectQuizOption(it)
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Ergonomic Thumb-Zone Action / Rating Bar
        val readyToGrade = when (study.mode) {
            StudyMode.FLIP -> study.isFlipped
            StudyMode.CLOZE -> study.clozeRevealed
            StudyMode.QUIZ -> study.selectedQuizOption != null
        }

        if (!readyToGrade) {
            val ctaLabel = when (study.mode) {
                StudyMode.FLIP -> if (isUrduUi) "جواب دیکھیں" else "Show Answer"
                StudyMode.CLOZE -> if (isUrduUi) "خالی جگہ ظاہر کریں" else "Reveal Blank"
                StudyMode.QUIZ -> if (isUrduUi) "ایک آپشن منتخب کریں" else "Select an Answer"
            }
            Button(
                onClick = {
                    when (study.mode) {
                        StudyMode.FLIP -> {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleFlip()
                        }
                        StudyMode.CLOZE -> {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRevealCloze()
                        }
                        StudyMode.QUIZ -> Unit
                    }
                },
                enabled = study.mode != StudyMode.QUIZ,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(ctaLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        } else {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 3 }
            ) {
                FsrsRatingBar(
                    previews = study.previews,
                    isUrdu = isUrduUi,
                    onGrade = { rating ->
                        haptic.performHapticFeedback(
                            if (rating == ReviewRating.AGAIN) HapticFeedbackType.LongPress
                            else HapticFeedbackType.TextHandleMove
                        )
                        onGrade(rating)
                    }
                )
            }
        }
    }
}

@Composable
private fun FlipCardStage(
    card: Flashcard,
    isFlipped: Boolean,
    showUrdu: Boolean,
    onToggleFlip: () -> Unit,
    onSetFlipped: (Boolean) -> Unit,
    onToggleUrdu: () -> Unit
) {
    val yaad = LocalYaadColors.current
    val scope = rememberCoroutineScope()
    val rotation = remember(card.id) { Animatable(if (isFlipped) 180f else 0f) }

    LaunchedEffect(isFlipped, card.id) {
        rotation.animateTo(
            targetValue = if (isFlipped) 180f else 0f,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 280f)
        )
    }

    val normalized = ((rotation.value % 360f) + 360f) % 360f
    val showingBack = normalized in 90f..270f

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationY = rotation.value
                cameraDistance = 14f * density
            }
            .pointerInput(card.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val angle = ((rotation.value % 360f) + 360f) % 360f
                        val targetBack = angle in 90f..270f
                        onSetFlipped(targetBack)
                        scope.launch {
                            rotation.animateTo(
                                targetValue = if (targetBack) 180f else 0f,
                                animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f)
                            )
                        }
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        scope.launch {
                            val next = (rotation.value + dragAmount * 0.48f).coerceIn(0f, 180f)
                            rotation.snapTo(next)
                        }
                    }
                )
            }
            .clickable { onToggleFlip() },
        shape = RoundedCornerShape(28.dp),
        color = yaad.cardElevated,
        border = BorderStroke(1.dp, if (showingBack) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else yaad.subtleBorder),
        shadowElevation = 4.dp
    ) {
        if (!showingBack) {
            // FRONT FACE
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = card.state.labelEn.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.clickable { onToggleUrdu() }
                    ) {
                        Text(
                            text = if (showUrdu) "EN + اردو" else "EN Only",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = card.front,
                        style = MaterialTheme.typography.displaySmall.copy(textDirection = TextDirection.Content),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (card.phonetic.isNotBlank()) {
                        Text(
                            text = card.phonetic,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontStyle = FontStyle.Italic
                        )
                    }
                    if (showUrdu && card.frontUr.isNotBlank()) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = card.frontUr,
                                style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Content),
                                textAlign = TextAlign.Center,
                                color = yaad.mutedText
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = card.tags.split(",").filter { it.isNotBlank() }.joinToString(" · ") { "#$it" },
                        style = MaterialTheme.typography.labelMedium,
                        color = yaad.mutedText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tap or swipe horizontally to flip",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
                    )
                }
            }
        } else {
            // BACK FACE (counter-rotated 180 degrees so text is NEVER mirrored)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ANSWER",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (card.state == CardState.NEW) "New memory" else "S:${String.format("%.1f", card.stability)}d · D:${String.format("%.1f", card.difficulty)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = yaad.mutedText
                    )
                }

                Text(
                    text = card.front,
                    style = MaterialTheme.typography.titleMedium,
                    color = yaad.mutedText
                )

                Text(
                    text = card.back,
                    style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Content),
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (card.backUr.isNotBlank() && showUrdu) {
                    HorizontalDivider(color = yaad.subtleBorder)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = card.backUr,
                            style = TextStyle(
                                fontSize = 20.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                textDirection = TextDirection.Content
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }
                }

                if (card.example.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("EXAMPLE", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText, fontWeight = FontWeight.Bold)
                            Text(card.example, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            if (card.exampleUr.isNotBlank() && showUrdu) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = card.exampleUr,
                                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content),
                                        color = yaad.mutedText,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f, fill = true))
                Text(
                    text = "Rate how easily you recalled this card below",
                    style = MaterialTheme.typography.labelMedium,
                    color = yaad.mutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ClozeCardStage(
    card: Flashcard,
    revealed: Boolean,
    showUrdu: Boolean,
    onReveal: () -> Unit
) {
    val yaad = LocalYaadColors.current
    val cloze = ClozeEngine.parse(card.clozeTemplate, card.front, card.back)
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onReveal() },
        shape = RoundedCornerShape(28.dp),
        color = yaad.cardElevated,
        border = BorderStroke(1.dp, yaad.subtleBorder),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(color = yaad.hardBg, shape = RoundedCornerShape(999.dp)) {
                Text(
                    text = "CLOZE DELETION",
                    style = MaterialTheme.typography.labelMedium,
                    color = yaad.hardFg,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val annotated = buildAnnotatedString {
                    append(cloze.before)
                    if (revealed) {
                        withStyle(SpanStyle(color = primary, fontWeight = FontWeight.Bold, background = primary.copy(alpha = 0.14f))) {
                            append(" ${cloze.hidden} ")
                        }
                    } else {
                        withStyle(SpanStyle(color = yaad.hardFg, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)) {
                            append(" [ . . . . . ] ")
                        }
                    }
                    append(cloze.after)
                }
                Text(
                    text = annotated,
                    style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 32.sp, textDirection = TextDirection.Content),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (revealed && showUrdu && card.backUr.isNotBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = card.backUr,
                            style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Content),
                            color = yaad.mutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Text(
                text = if (revealed) "Tap to hide again • grade below" else "Tap the card to reveal the missing phrase",
                style = MaterialTheme.typography.labelMedium,
                color = yaad.mutedText
            )
        }
    }
}

@Composable
private fun QuizCardStage(
    question: McqQuestion,
    selectedIndex: Int?,
    showUrduHint: Boolean,
    onSelect: (Int) -> Unit
) {
    val yaad = LocalYaadColors.current
    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(28.dp),
        color = yaad.cardElevated,
        border = BorderStroke(1.dp, yaad.subtleBorder),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = yaad.easyBg, shape = RoundedCornerShape(999.dp)) {
                Text(
                    text = "SMART MULTIPLE CHOICE",
                    style = MaterialTheme.typography.labelMedium,
                    color = yaad.easyFg,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Text(
                text = question.prompt,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (showUrduHint && question.card.frontUr.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = question.card.frontUr,
                        style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Content),
                        color = yaad.mutedText
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            question.options.forEachIndexed { idx, opt ->
                val isSelected = selectedIndex == idx
                val isCorrect = idx == question.correctIndex
                val revealed = selectedIndex != null

                val bg = when {
                    revealed && isCorrect -> yaad.goodBg
                    revealed && isSelected && !isCorrect -> yaad.againBg
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                }
                val border = when {
                    revealed && isCorrect -> yaad.goodFg
                    revealed && isSelected && !isCorrect -> yaad.againFg
                    else -> yaad.subtleBorder
                }
                val textColor = when {
                    revealed && isCorrect -> yaad.goodFg
                    revealed && isSelected && !isCorrect -> yaad.againFg
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !revealed) { onSelect(idx) },
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(if (revealed && (isCorrect || isSelected)) 1.5.dp else 1.dp, border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = ('A' + idx).toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = border.takeIf { revealed && (isCorrect || isSelected) } ?: yaad.mutedText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Content),
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FsrsRatingBar(
    previews: Map<ReviewRating, SchedulingOutcome>,
    isUrdu: Boolean,
    onGrade: (ReviewRating) -> Unit
) {
    val yaad = LocalYaadColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ReviewRating.entries.forEach { rating ->
            val (fg, bg) = when (rating) {
                ReviewRating.AGAIN -> yaad.againFg to yaad.againBg
                ReviewRating.HARD -> yaad.hardFg to yaad.hardBg
                ReviewRating.GOOD -> yaad.goodFg to yaad.goodBg
                ReviewRating.EASY -> yaad.easyFg to yaad.easyBg
            }
            val interval = previews[rating]?.intervalLabel ?: "-"
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clickable { onGrade(rating) },
                shape = RoundedCornerShape(16.dp),
                color = bg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.30f))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isUrdu) rating.labelUr else rating.labelEn,
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = interval,
                        style = MaterialTheme.typography.labelMedium,
                        color = fg.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionSummaryCard(
    summary: SessionSummary,
    isUrdu: Boolean,
    onDone: () -> Unit,
    onPracticeAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val yaad = LocalYaadColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = yaad.cardElevated,
            border = BorderStroke(1.dp, yaad.subtleBorder)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(yaad.goodBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(YaadIcons.Check, contentDescription = null, tint = yaad.goodFg, modifier = Modifier.size(32.dp))
                }
                Text(
                    text = if (isUrdu) "شاندار! سیشن مکمل" else "Session Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = summary.deckTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = yaad.mutedText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SummaryStat("Reviewed", "${summary.totalReviewed}", MaterialTheme.colorScheme.primary)
                    SummaryStat("Accuracy", "${summary.accuracyPercent}%", yaad.goodFg)
                    SummaryStat("XP", "+${summary.xpEarned}", yaad.streakAmber)
                }

                Text(
                    text = "Completed in ${summary.durationSec}s • ${summary.lapsedCount} lapsed for re-learning",
                    style = MaterialTheme.typography.labelMedium,
                    color = yaad.mutedText
                )

                Button(
                    onClick = onDone,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(if (isUrdu) "ڈیش بورڈ پر واپس" else "Back to Today", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onPracticeAgain,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(if (isUrdu) "دوبارہ مشق کریں" else "Practice Another Round")
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, color: Color) {
    val yaad = LocalYaadColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
    }
}
