package pk.edu.mnsuam.yaadflow.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pk.edu.mnsuam.yaadflow.model.AnalyticsSnapshot
import pk.edu.mnsuam.yaadflow.model.CardState
import pk.edu.mnsuam.yaadflow.model.Deck
import pk.edu.mnsuam.yaadflow.model.Flashcard
import pk.edu.mnsuam.yaadflow.model.ReviewRating
import pk.edu.mnsuam.yaadflow.model.SchedulerType
import pk.edu.mnsuam.yaadflow.model.SchedulingOutcome
import pk.edu.mnsuam.yaadflow.model.UserSettings
import pk.edu.mnsuam.yaadflow.scheduler.Fsrs5Scheduler
import pk.edu.mnsuam.yaadflow.scheduler.Sm2Scheduler
import pk.edu.mnsuam.yaadflow.scheduler.SpacedRepetitionScheduler
import kotlin.math.ceil

class FlashcardRepository(context: Context) {
    private val db = YaadFlowDatabase(context.applicationContext)
    private val prefs = PreferencesStore(context.applicationContext)

    val fsrs5 = Fsrs5Scheduler()
    val sm2 = Sm2Scheduler()

    fun schedulerFor(type: SchedulerType): SpacedRepetitionScheduler =
        when (type) {
            SchedulerType.FSRS5 -> fsrs5
            SchedulerType.SM2 -> sm2
        }

    fun loadSettings(): UserSettings = prefs.loadSettings()
    fun saveSettings(settings: UserSettings) = prefs.saveSettings(settings)

    suspend fun loadDashboardData(): Triple<List<Deck>, List<Flashcard>, AnalyticsSnapshot> =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val decks = db.getAllDecksWithStats(now)
            val cards = db.getAllCards()
            val logs = db.getAllReviewLogs()
            val heatmap = db.getHeatmap28Days(logs, now)
            val forecast = db.getForecast7Days(cards, now)

            val reviewedToday = heatmap.lastOrNull()?.count ?: 0
            val dueNow = cards.count { it.isDue(now) }
            val newCount = cards.count { it.state == CardState.NEW }
            val masteredCount = cards.count { it.isMastered() }
            val savedCount = cards.count { it.isSaved }
            val passedTotal = logs.count { it.rating != ReviewRating.AGAIN }
            val retention = if (logs.isEmpty()) 0 else ((passedTotal * 100f) / logs.size).toInt()
            val (currentStreak, longestStreak) = computeStreaks(heatmap.map { it.count })
            val estMinutes = if (dueNow == 0) 0 else ceil(dueNow * 0.22).toInt().coerceAtLeast(1)

            val snapshot = AnalyticsSnapshot(
                totalCards = cards.size,
                totalDueNow = dueNow,
                totalNew = newCount,
                totalMastered = masteredCount,
                totalSaved = savedCount,
                reviewedToday = reviewedToday,
                reviewedTotal = logs.size,
                retentionPercent = retention,
                currentStreak = currentStreak,
                longestStreak = longestStreak,
                totalXp = prefs.getTotalXp(),
                estimatedMinutes = estMinutes,
                pendingSyncCount = db.getPendingSyncCount(),
                heatmap28Days = heatmap,
                forecast7Days = forecast
            )
            Triple(decks, cards, snapshot)
        }

    suspend fun getStudyQueue(deckId: Long?, savedOnly: Boolean, maxCards: Int = 25): List<Flashcard> =
        withContext(Dispatchers.IO) {
            val due = db.getDueCards(deckId = deckId, savedOnly = savedOnly)
            if (due.isNotEmpty() || savedOnly) {
                due.take(maxCards)
            } else {
                // Allow cramming/previewing cards even when deck queue is caught up
                val fallback = if (deckId != null) db.getCardsByDeck(deckId) else db.getAllCards()
                fallback.take(maxCards)
            }
        }

    suspend fun recordReview(
        card: Flashcard,
        rating: ReviewRating,
        schedulerType: SchedulerType,
        desiredRetention: Double,
        durationMs: Long
    ): Pair<SchedulingOutcome, Long> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val outcome = schedulerFor(schedulerType).schedule(card, rating, now, desiredRetention)
        val logId = db.recordReviewTransaction(
            updatedCard = outcome.updatedCard,
            rating = rating,
            scheduler = schedulerType,
            elapsedDays = outcome.updatedCard.elapsedDays,
            scheduledDays = outcome.intervalDays,
            durationMs = durationMs.coerceAtLeast(250L),
            nowMs = now
        )
        val xp = when (rating) {
            ReviewRating.AGAIN -> 2
            ReviewRating.HARD -> 6
            ReviewRating.GOOD -> 10
            ReviewRating.EASY -> 14
        }
        prefs.addXp(xp)
        outcome to logId
    }

    suspend fun undoReview(previousCard: Flashcard, logId: Long) = withContext(Dispatchers.IO) {
        db.restoreUndoSnapshot(previousCard, logId)
    }

    suspend fun toggleSaved(cardId: Long, saved: Boolean) = withContext(Dispatchers.IO) {
        db.setCardSaved(cardId, saved)
    }

    suspend fun createDeck(title: String, titleUr: String, subtitle: String, accentHex: String): Long =
        withContext(Dispatchers.IO) {
            db.createDeck(title, titleUr, subtitle, accentHex)
        }

    suspend fun deleteDeck(deckId: Long) = withContext(Dispatchers.IO) {
        db.deleteDeck(deckId)
    }

    suspend fun addCard(card: Flashcard): Long = withContext(Dispatchers.IO) {
        db.insertCard(card)
    }

    suspend fun updateCard(card: Flashcard) = withContext(Dispatchers.IO) {
        db.updateCard(card)
    }

    suspend fun deleteCard(cardId: Long) = withContext(Dispatchers.IO) {
        db.deleteCard(cardId)
    }

    suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        db.exportToJson()
    }

    suspend fun resetDemoData() = withContext(Dispatchers.IO) {
        db.resetAndReseed()
        prefs.resetXp()
    }

    private fun computeStreaks(dailyCounts: List<Int>): Pair<Int, Int> {
        if (dailyCounts.isEmpty()) return 0 to 0
        var longest = 0
        var running = 0
        for (c in dailyCounts) {
            if (c > 0) {
                running++
                if (running > longest) longest = running
            } else {
                running = 0
            }
        }
        var current = 0
        var idx = dailyCounts.lastIndex
        // If today has 0 so far, allow yesterday's active streak to still display as ongoing
        if (idx >= 0 && dailyCounts[idx] == 0) idx--
        while (idx >= 0 && dailyCounts[idx] > 0) {
            current++
            idx--
        }
        return current to longest
    }
}
