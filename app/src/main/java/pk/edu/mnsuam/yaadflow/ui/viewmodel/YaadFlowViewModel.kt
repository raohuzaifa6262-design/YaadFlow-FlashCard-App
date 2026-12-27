package pk.edu.mnsuam.yaadflow.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pk.edu.mnsuam.yaadflow.data.FlashcardRepository
import pk.edu.mnsuam.yaadflow.model.AnalyticsSnapshot
import pk.edu.mnsuam.yaadflow.model.AppLanguage
import pk.edu.mnsuam.yaadflow.model.CardState
import pk.edu.mnsuam.yaadflow.model.CardType
import pk.edu.mnsuam.yaadflow.model.Deck
import pk.edu.mnsuam.yaadflow.model.Flashcard
import pk.edu.mnsuam.yaadflow.model.McqQuestion
import pk.edu.mnsuam.yaadflow.model.ReviewRating
import pk.edu.mnsuam.yaadflow.model.SchedulerType
import pk.edu.mnsuam.yaadflow.model.SchedulingOutcome
import pk.edu.mnsuam.yaadflow.model.SessionSummary
import pk.edu.mnsuam.yaadflow.model.StudyMode
import pk.edu.mnsuam.yaadflow.model.ThemeMode
import pk.edu.mnsuam.yaadflow.model.UserSettings
import pk.edu.mnsuam.yaadflow.scheduler.QuizGenerator
import pk.edu.mnsuam.yaadflow.util.BackupCipher
import pk.edu.mnsuam.yaadflow.util.ReminderHelper

enum class AppTab { TODAY, DECKS, INSIGHTS, SETTINGS }

data class UndoRecord(
    val previousCard: Flashcard,
    val logId: Long,
    val wasPass: Boolean,
    val xpDelta: Int,
    val indexBefore: Int
)

data class StudySessionState(
    val active: Boolean = false,
    val deckTitle: String = "All Due Cards",
    val deckId: Long? = null,
    val mode: StudyMode = StudyMode.FLIP,
    val queue: List<Flashcard> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val clozeRevealed: Boolean = false,
    val showUrduSide: Boolean = true,
    val quizQuestion: McqQuestion? = null,
    val selectedQuizOption: Int? = null,
    val previews: Map<ReviewRating, SchedulingOutcome> = emptyMap(),
    val reviewedCount: Int = 0,
    val passedCount: Int = 0,
    val lapsedCount: Int = 0,
    val xpEarned: Int = 0,
    val startedAtMs: Long = 0L,
    val cardShownAtMs: Long = 0L,
    val undoStack: List<UndoRecord> = emptyList(),
    val summary: SessionSummary? = null
) {
    val currentCard: Flashcard?
        get() = queue.getOrNull(currentIndex)
}

data class YaadFlowUiState(
    val isLoading: Boolean = true,
    val currentTab: AppTab = AppTab.TODAY,
    val decks: List<Deck> = emptyList(),
    val allCards: List<Flashcard> = emptyList(),
    val analytics: AnalyticsSnapshot = AnalyticsSnapshot(),
    val settings: UserSettings = UserSettings(),
    val study: StudySessionState = StudySessionState(),
    val selectedDeckDetailId: Long? = null,
    val searchQuery: String = "",
    val deckFilter: String = "All",
    val securityStatus: String = "Not tested yet",
    val toastMessage: String? = null
) {
    val isUrduUi: Boolean
        get() = settings.language == AppLanguage.UR
}

class YaadFlowViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = FlashcardRepository(application)

    private val _uiState = MutableStateFlow(
        YaadFlowUiState(settings = repo.loadSettings())
    )
    val uiState: StateFlow<YaadFlowUiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            val (decks, cards, analytics) = repo.loadDashboardData()
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    decks = decks,
                    allCards = cards,
                    analytics = analytics
                )
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, selectedDeckDetailId = null) }
    }

    fun openDeckDetail(deckId: Long?) {
        _uiState.update { it.copy(selectedDeckDetailId = deckId) }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateDeckFilter(filter: String) {
        _uiState.update { it.copy(deckFilter = filter) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun startStudySession(
        deckId: Long? = null,
        deckTitle: String? = null,
        mode: StudyMode = StudyMode.FLIP,
        savedOnly: Boolean = false
    ) {
        viewModelScope.launch {
            val queue = repo.getStudyQueue(deckId = deckId, savedOnly = savedOnly, maxCards = 25)
            if (queue.isEmpty()) {
                _uiState.update {
                    it.copy(toastMessage = if (savedOnly) "No bookmarked cards yet — star a card first!" else "No cards available in this deck.")
                }
                return@launch
            }
            val now = System.currentTimeMillis()
            val settings = _uiState.value.settings
            val resolvedTitle = deckTitle
                ?: if (savedOnly) "Bookmarked Cards"
                else _uiState.value.decks.firstOrNull { it.id == deckId }?.title ?: "Today's Due Queue"
            val firstCard = queue.first()
            val previews = repo.schedulerFor(settings.scheduler)
                .previewAll(firstCard, now, settings.desiredRetention.toDouble())
            val question = QuizGenerator.buildQuestion(
                target = firstCard,
                allCards = _uiState.value.allCards,
                preferUrduAnswer = settings.showUrduOnFront
            )

            _uiState.update {
                it.copy(
                    study = StudySessionState(
                        active = true,
                        deckTitle = resolvedTitle,
                        deckId = deckId,
                        mode = mode,
                        queue = queue,
                        currentIndex = 0,
                        isFlipped = false,
                        clozeRevealed = false,
                        showUrduSide = settings.showUrduOnFront,
                        quizQuestion = question,
                        selectedQuizOption = null,
                        previews = previews,
                        startedAtMs = now,
                        cardShownAtMs = now
                    )
                )
            }
        }
    }

    fun closeStudySession() {
        _uiState.update { it.copy(study = StudySessionState(active = false)) }
        refreshAll()
    }

    fun setStudyMode(mode: StudyMode) {
        _uiState.update { state ->
            val card = state.study.currentCard
            val question = if (card != null && mode == StudyMode.QUIZ) {
                QuizGenerator.buildQuestion(card, state.allCards, state.settings.showUrduOnFront)
            } else {
                state.study.quizQuestion
            }
            state.copy(
                study = state.study.copy(
                    mode = mode,
                    isFlipped = false,
                    clozeRevealed = false,
                    selectedQuizOption = null,
                    quizQuestion = question
                )
            )
        }
    }

    fun toggleFlip() {
        _uiState.update { state ->
            state.copy(study = state.study.copy(isFlipped = !state.study.isFlipped))
        }
    }

    fun setFlipped(flipped: Boolean) {
        _uiState.update { state ->
            state.copy(study = state.study.copy(isFlipped = flipped))
        }
    }

    fun revealCloze() {
        _uiState.update { state ->
            state.copy(study = state.study.copy(clozeRevealed = !state.study.clozeRevealed))
        }
    }

    fun toggleCardUrdu() {
        _uiState.update { state ->
            state.copy(study = state.study.copy(showUrduSide = !state.study.showUrduSide))
        }
    }

    fun selectQuizOption(index: Int) {
        _uiState.update { state ->
            if (state.study.selectedQuizOption != null) return@update state
            state.copy(study = state.study.copy(selectedQuizOption = index))
        }
    }

    fun toggleBookmark(card: Flashcard) {
        val next = !card.isSaved
        viewModelScope.launch {
            repo.toggleSaved(card.id, next)
            _uiState.update { state ->
                val updatedQueue = state.study.queue.map {
                    if (it.id == card.id) it.copy(isSaved = next) else it
                }
                val updatedAll = state.allCards.map {
                    if (it.id == card.id) it.copy(isSaved = next) else it
                }
                state.copy(
                    allCards = updatedAll,
                    study = state.study.copy(queue = updatedQueue),
                    toastMessage = if (next) "Card saved to bookmarks" else "Removed from bookmarks"
                )
            }
            refreshAll()
        }
    }

    fun gradeCurrentCard(rating: ReviewRating) {
        val state = _uiState.value
        val study = state.study
        val card = study.currentCard ?: return
        val now = System.currentTimeMillis()
        val durationMs = (now - study.cardShownAtMs).coerceAtLeast(300L)
        val settings = state.settings

        viewModelScope.launch {
            val (outcome, logId) = repo.recordReview(
                card = card,
                rating = rating,
                schedulerType = settings.scheduler,
                desiredRetention = settings.desiredRetention.toDouble(),
                durationMs = durationMs
            )
            val xpDelta = when (rating) {
                ReviewRating.AGAIN -> 2
                ReviewRating.HARD -> 6
                ReviewRating.GOOD -> 10
                ReviewRating.EASY -> 14
            }
            val passed = rating != ReviewRating.AGAIN
            val updatedQueue = study.queue.toMutableList()
            updatedQueue[study.currentIndex] = outcome.updatedCard
            // Re-queue lapsed cards 2 spots later inside the session (Anki-style short relearning!)
            if (rating == ReviewRating.AGAIN && updatedQueue.size - study.currentIndex > 1) {
                val reinsertAt = (study.currentIndex + 3).coerceAtMost(updatedQueue.size)
                updatedQueue.add(reinsertAt, outcome.updatedCard)
            }
            val nextIdx = study.currentIndex + 1
            val undoItem = UndoRecord(
                previousCard = card,
                logId = logId,
                wasPass = passed,
                xpDelta = xpDelta,
                indexBefore = study.currentIndex
            )
            val nextUndoStack = (study.undoStack + undoItem).takeLast(10)

            if (nextIdx >= updatedQueue.size) {
                val totalSec = ((now - study.startedAtMs) / 1000L).toInt().coerceAtLeast(1)
                _uiState.update {
                    it.copy(
                        study = study.copy(
                            queue = updatedQueue,
                            reviewedCount = study.reviewedCount + 1,
                            passedCount = study.passedCount + if (passed) 1 else 0,
                            lapsedCount = study.lapsedCount + if (passed) 0 else 1,
                            xpEarned = study.xpEarned + xpDelta,
                            undoStack = nextUndoStack,
                            summary = SessionSummary(
                                deckTitle = study.deckTitle,
                                totalReviewed = study.reviewedCount + 1,
                                passedCount = study.passedCount + if (passed) 1 else 0,
                                lapsedCount = study.lapsedCount + if (passed) 0 else 1,
                                xpEarned = study.xpEarned + xpDelta,
                                durationSec = totalSec
                            )
                        )
                    )
                }
                refreshAll()
            } else {
                val nextCard = updatedQueue[nextIdx]
                val nextPreviews = repo.schedulerFor(settings.scheduler)
                    .previewAll(nextCard, now, settings.desiredRetention.toDouble())
                val nextQuiz = QuizGenerator.buildQuestion(nextCard, state.allCards, settings.showUrduOnFront)
                _uiState.update {
                    it.copy(
                        study = study.copy(
                            queue = updatedQueue,
                            currentIndex = nextIdx,
                            isFlipped = false,
                            clozeRevealed = false,
                            selectedQuizOption = null,
                            previews = nextPreviews,
                            quizQuestion = nextQuiz,
                            reviewedCount = study.reviewedCount + 1,
                            passedCount = study.passedCount + if (passed) 1 else 0,
                            lapsedCount = study.lapsedCount + if (passed) 0 else 1,
                            xpEarned = study.xpEarned + xpDelta,
                            cardShownAtMs = now,
                            undoStack = nextUndoStack
                        )
                    )
                }
            }
        }
    }

    fun undoLastGrade() {
        val state = _uiState.value
        val last = state.study.undoStack.lastOrNull() ?: return
        viewModelScope.launch {
            repo.undoReview(last.previousCard, last.logId)
            val now = System.currentTimeMillis()
            val settings = state.settings
            val restoredQueue = state.study.queue.toMutableList()
            if (last.indexBefore in restoredQueue.indices) {
                restoredQueue[last.indexBefore] = last.previousCard
            }
            val previews = repo.schedulerFor(settings.scheduler)
                .previewAll(last.previousCard, now, settings.desiredRetention.toDouble())
            _uiState.update {
                it.copy(
                    study = it.study.copy(
                        queue = restoredQueue,
                        currentIndex = last.indexBefore,
                        isFlipped = true,
                        clozeRevealed = true,
                        selectedQuizOption = null,
                        previews = previews,
                        reviewedCount = (it.study.reviewedCount - 1).coerceAtLeast(0),
                        passedCount = (it.study.passedCount - if (last.wasPass) 1 else 0).coerceAtLeast(0),
                        lapsedCount = (it.study.lapsedCount - if (last.wasPass) 0 else 1).coerceAtLeast(0),
                        xpEarned = (it.study.xpEarned - last.xpDelta).coerceAtLeast(0),
                        undoStack = it.study.undoStack.dropLast(1),
                        summary = null
                    ),
                    toastMessage = "Undid last rating"
                )
            }
        }
    }

    fun createDeck(title: String, titleUr: String, subtitle: String, accentHex: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repo.createDeck(title, titleUr, subtitle, accentHex)
            _uiState.update { it.copy(toastMessage = "Deck \"$title\" created") }
            refreshAll()
        }
    }

    fun deleteDeck(deckId: Long) {
        viewModelScope.launch {
            repo.deleteDeck(deckId)
            _uiState.update { it.copy(selectedDeckDetailId = null, toastMessage = "Deck deleted") }
            refreshAll()
        }
    }

    fun addCard(
        deckId: Long,
        front: String,
        frontUr: String,
        back: String,
        backUr: String,
        example: String,
        phonetic: String,
        cloze: String,
        tags: String
    ) {
        if (front.isBlank() || back.isBlank()) return
        val now = System.currentTimeMillis()
        val card = Flashcard(
            id = 0L,
            deckId = deckId,
            front = front.trim(),
            frontUr = frontUr.trim(),
            back = back.trim(),
            backUr = backUr.trim(),
            example = example.trim(),
            exampleUr = "",
            phonetic = phonetic.trim(),
            clozeTemplate = cloze.trim(),
            cardType = if (cloze.contains("{{c1::")) CardType.CLOZE else CardType.STANDARD,
            tags = tags.trim().ifBlank { "custom" },
            isSaved = false,
            state = CardState.NEW,
            stability = 0.0,
            difficulty = 5.0,
            reps = 0,
            lapses = 0,
            scheduledDays = 0.0,
            elapsedDays = 0.0,
            lastReviewMs = 0L,
            dueAtMs = now,
            createdAtMs = now,
            sm2EaseFactor = 2.5,
            sm2IntervalDays = 0,
            sm2Reps = 0,
            updatedAtMs = now
        )
        viewModelScope.launch {
            repo.addCard(card)
            _uiState.update { it.copy(toastMessage = "Card added to deck") }
            refreshAll()
        }
    }

    fun deleteCard(cardId: Long) {
        viewModelScope.launch {
            repo.deleteCard(cardId)
            _uiState.update { it.copy(toastMessage = "Card deleted") }
            refreshAll()
        }
    }

    fun updateScheduler(scheduler: SchedulerType) = updateSettings { it.copy(scheduler = scheduler) }
    fun updateRetention(retention: Float) = updateSettings { it.copy(desiredRetention = retention.coerceIn(0.80f, 0.97f)) }
    fun updateDailyGoal(goal: Int) = updateSettings { it.copy(dailyGoal = goal.coerceIn(5, 100)) }
    fun updateThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode) }
    fun updateLanguage(lang: AppLanguage) = updateSettings { it.copy(language = lang) }
    fun updateShowUrduOnFront(show: Boolean) = updateSettings { it.copy(showUrduOnFront = show) }
    fun updateTtsRate(rate: Float) = updateSettings { it.copy(ttsRate = rate.coerceIn(0.6f, 1.4f)) }

    fun updateReminders(enabled: Boolean) {
        updateSettings { it.copy(remindersEnabled = enabled) }
        ReminderHelper.scheduleDaily(getApplication(), enabled)
        showToast(if (enabled) "Daily WorkManager reminder scheduled" else "Daily reminders paused")
    }

    fun triggerTestNotification() {
        val due = _uiState.value.analytics.totalDueNow.coerceAtLeast(1)
        ReminderHelper.postNotification(getApplication(), due)
        showToast("Test reminder sent ($due due cards)")
    }

    fun runSecuritySelfTest() {
        val result = BackupCipher.runSelfTest("YaadFlow::IT603::backup_check")
        val msg = result.getOrElse { "Self-test error: ${it.message}" }
        _uiState.update { it.copy(securityStatus = msg, toastMessage = msg) }
    }

    fun exportBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repo.exportJson()
            onReady(json)
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repo.resetDemoData()
            _uiState.update { it.copy(toastMessage = "Demo corpus & study logs reset") }
            refreshAll()
        }
    }

    fun fsrsVsSm2Comparison(): Pair<Map<ReviewRating, SchedulingOutcome>, Map<ReviewRating, SchedulingOutcome>>? {
        val sample = _uiState.value.allCards.firstOrNull { it.state == CardState.REVIEW }
            ?: _uiState.value.allCards.firstOrNull()
            ?: return null
        val now = System.currentTimeMillis()
        val targetR = _uiState.value.settings.desiredRetention.toDouble()
        return repo.fsrs5.previewAll(sample, now, targetR) to repo.sm2.previewAll(sample, now, targetR)
    }

    fun forgettingCurveSamples(stability: Double): List<Pair<Int, Double>> =
        repo.fsrs5.curveSamples(stability, maxDays = 30)

    private fun updateSettings(transform: (UserSettings) -> UserSettings) {
        val next = transform(_uiState.value.settings)
        repo.saveSettings(next)
        _uiState.update { state ->
            val currentCard = state.study.currentCard
            val nextPreviews = if (currentCard != null && state.study.active) {
                repo.schedulerFor(next.scheduler)
                    .previewAll(currentCard, System.currentTimeMillis(), next.desiredRetention.toDouble())
            } else {
                state.study.previews
            }
            state.copy(settings = next, study = state.study.copy(previews = nextPreviews))
        }
    }
}
