package pk.edu.mnsuam.yaadflow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pk.edu.mnsuam.yaadflow.model.CardState
import pk.edu.mnsuam.yaadflow.model.CardType
import pk.edu.mnsuam.yaadflow.model.Flashcard
import pk.edu.mnsuam.yaadflow.model.ReviewRating
import pk.edu.mnsuam.yaadflow.scheduler.Fsrs5Scheduler
import pk.edu.mnsuam.yaadflow.scheduler.IntervalFormatter

class FsrsSchedulerTest {
    private val fsrs = Fsrs5Scheduler()
    private val baseNow = 1_700_000_000_000L
    private val dayMs = IntervalFormatter.MILLIS_PER_DAY.toLong()

    private fun newCard() = Flashcard(
        id = 1L, deckId = 1L, front = "Algorithm", frontUr = "طریقۂ کار",
        back = "Steps to solve a problem", backUr = "مسئلہ حل کرنے کے مراحل",
        example = "", exampleUr = "", phonetic = "", clozeTemplate = "",
        cardType = CardType.STANDARD, tags = "cs", isSaved = false,
        state = CardState.NEW, stability = 0.0, difficulty = 5.0,
        reps = 0, lapses = 0, scheduledDays = 0.0, elapsedDays = 0.0,
        lastReviewMs = 0L, dueAtMs = baseNow, createdAtMs = baseNow,
        sm2EaseFactor = 2.5, sm2IntervalDays = 0, sm2Reps = 0, updatedAtMs = baseNow
    )

    @Test
    fun forgettingCurve_equalsNinetyPercentWhenElapsedEqualsStability() {
        val stability = 10.0
        val r = fsrs.retrievability(elapsedDays = stability, stability = stability)
        assertEquals(0.90, r, 1e-6)
    }

    @Test
    fun initialDifficulty_isClampedBetweenOneAndTen() {
        ReviewRating.entries.forEach { rating ->
            val d = fsrs.initialDifficulty(rating)
            assertTrue("Difficulty $d out of [1, 10] for $rating", d in 1.0..10.0)
        }
        assertTrue(fsrs.initialDifficulty(ReviewRating.AGAIN) > fsrs.initialDifficulty(ReviewRating.EASY))
    }

    @Test
    fun initialStability_matchesFsrs5DefaultParameters() {
        assertEquals(Fsrs5Scheduler.DEFAULT_WEIGHTS[0], fsrs.initialStability(ReviewRating.AGAIN), 1e-5)
        assertEquals(Fsrs5Scheduler.DEFAULT_WEIGHTS[1], fsrs.initialStability(ReviewRating.HARD), 1e-5)
        assertEquals(Fsrs5Scheduler.DEFAULT_WEIGHTS[2], fsrs.initialStability(ReviewRating.GOOD), 1e-5)
        assertEquals(Fsrs5Scheduler.DEFAULT_WEIGHTS[3], fsrs.initialStability(ReviewRating.EASY), 1e-5)
    }

    @Test
    fun recallOnReviewCard_increasesStabilityAndAdvancesDueDate() {
        val reviewed = newCard().copy(
            state = CardState.REVIEW,
            stability = 6.0,
            difficulty = 4.5,
            reps = 2,
            lastReviewMs = baseNow - (6L * dayMs)
        )
        val outcome = fsrs.schedule(reviewed, ReviewRating.GOOD, baseNow, desiredRetention = 0.90)
        assertTrue("Expected stability > 6.0, got ${outcome.updatedCard.stability}", outcome.updatedCard.stability > 6.0)
        assertTrue("Expected dueAtMs in future", outcome.updatedCard.dueAtMs > baseNow)
        assertEquals(CardState.REVIEW, outcome.updatedCard.state)
    }

    @Test
    fun lapseOnReviewCard_dropsStabilityAndIncrementsLapses() {
        val reviewed = newCard().copy(
            state = CardState.REVIEW,
            stability = 18.0,
            difficulty = 5.0,
            reps = 5,
            lapses = 0,
            lastReviewMs = baseNow - (18L * dayMs)
        )
        val outcome = fsrs.schedule(reviewed, ReviewRating.AGAIN, baseNow, desiredRetention = 0.90)
        assertTrue(outcome.updatedCard.stability < 18.0)
        assertEquals(1, outcome.updatedCard.lapses)
        assertEquals(CardState.RELEARNING, outcome.updatedCard.state)
    }

    @Test
    fun higherDesiredRetention_shortensNextInterval() {
        val low = fsrs.nextIntervalDays(stability = 10.0, desiredRetention = 0.85)
        val mid = fsrs.nextIntervalDays(stability = 10.0, desiredRetention = 0.90)
        val high = fsrs.nextIntervalDays(stability = 10.0, desiredRetention = 0.95)
        assertTrue(low > mid && mid > high)
    }

    @Test
    fun intervalFormatter_formatsMinutesHoursDaysWeeksMonthsYears() {
        assertEquals("1m", IntervalFormatter.format(1.0 / (24.0 * 60.0)))
        assertEquals("10m", IntervalFormatter.format(10.0 / (24.0 * 60.0)))
        assertEquals("3h", IntervalFormatter.format(3.0 / 24.0))
        assertEquals("6d", IntervalFormatter.format(6.0))
        assertEquals("3w", IntervalFormatter.format(21.0))
        assertEquals("3mo", IntervalFormatter.format(90.0))
        assertEquals("1.5y", IntervalFormatter.format(547.5))
    }
}
