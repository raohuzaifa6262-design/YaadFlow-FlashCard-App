package pk.edu.mnsuam.yaadflow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pk.edu.mnsuam.yaadflow.model.CardState
import pk.edu.mnsuam.yaadflow.model.CardType
import pk.edu.mnsuam.yaadflow.model.Flashcard
import pk.edu.mnsuam.yaadflow.model.ReviewRating
import pk.edu.mnsuam.yaadflow.scheduler.Sm2Scheduler

class Sm2SchedulerTest {
    private val sm2 = Sm2Scheduler()
    private val now = 1_700_000_000_000L

    private fun baseCard() = Flashcard(
        id = 2L, deckId = 1L, front = "Database", frontUr = "ڈیٹا بیس",
        back = "Organized data", backUr = "منظم ڈیٹا",
        example = "", exampleUr = "", phonetic = "", clozeTemplate = "",
        cardType = CardType.STANDARD, tags = "db", isSaved = false,
        state = CardState.NEW, stability = 0.0, difficulty = 5.0,
        reps = 0, lapses = 0, scheduledDays = 0.0, elapsedDays = 0.0,
        lastReviewMs = 0L, dueAtMs = now, createdAtMs = now,
        sm2EaseFactor = 2.5, sm2IntervalDays = 0, sm2Reps = 0, updatedAtMs = now
    )

    @Test
    fun sm2Progression_follows1Then6ThenScaledByEf() {
        val step1 = sm2.schedule(baseCard(), ReviewRating.GOOD, now).updatedCard
        assertEquals(1, step1.sm2IntervalDays)
        assertEquals(1, step1.sm2Reps)

        val step2 = sm2.schedule(step1, ReviewRating.GOOD, now + 86_400_000L).updatedCard
        assertEquals(6, step2.sm2IntervalDays)
        assertEquals(2, step2.sm2Reps)

        val step3 = sm2.schedule(step2, ReviewRating.GOOD, now + 7L * 86_400_000L).updatedCard
        assertTrue("Expected step3 >= 14, got ${step3.sm2IntervalDays}", step3.sm2IntervalDays >= 14)
    }

    @Test
    fun sm2RepeatedFailures_neverDropEaseFactorBelowMinimum() {
        var card = baseCard().copy(state = CardState.REVIEW, sm2Reps = 3, sm2IntervalDays = 12)
        repeat(10) {
            card = sm2.schedule(card, ReviewRating.AGAIN, now).updatedCard
        }
        assertTrue(card.sm2EaseFactor >= 1.3)
        assertEquals(0, card.sm2Reps)
        assertEquals(CardState.RELEARNING, card.state)
    }
}
