package pk.edu.mnsuam.yaadflow.scheduler

import pk.edu.mnsuam.yaadflow.model.CardState
import pk.edu.mnsuam.yaadflow.model.Flashcard
import pk.edu.mnsuam.yaadflow.model.ReviewRating
import pk.edu.mnsuam.yaadflow.model.SchedulerType
import pk.edu.mnsuam.yaadflow.model.SchedulingOutcome
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round

/**
 * Common contract so YaadFlow can switch and benchmark FSRS-5 against SM-2.
 */
interface SpacedRepetitionScheduler {
    val type: SchedulerType
    fun previewAll(card: Flashcard, nowMs: Long, desiredRetention: Double = 0.90): Map<ReviewRating, SchedulingOutcome>
    fun schedule(card: Flashcard, rating: ReviewRating, nowMs: Long, desiredRetention: Double = 0.90): SchedulingOutcome
}

object IntervalFormatter {
    const val MILLIS_PER_MINUTE = 60_000.0
    const val MILLIS_PER_DAY = 86_400_000.0

    fun format(intervalDays: Double): String {
        val minutes = intervalDays * 24.0 * 60.0
        return when {
            minutes < 1.5 -> "1m"
            minutes < 60.0 -> "${round(minutes).toInt().coerceAtLeast(1)}m"
            intervalDays < 1.0 -> "${round(intervalDays * 24.0).toInt().coerceAtLeast(1)}h"
            intervalDays < 14.0 -> "${round(intervalDays).toInt().coerceAtLeast(1)}d"
            intervalDays < 60.0 -> "${round(intervalDays / 7.0).toInt().coerceAtLeast(1)}w"
            intervalDays < 365.0 -> "${round(intervalDays / 30.0).toInt().coerceAtLeast(1)}mo"
            else -> {
                val years = intervalDays / 365.0
                if (years < 10.0) String.format("%.1fy", years) else "${round(years).toInt()}y"
            }
        }
    }
}

/**
 * FSRS-5 (Free Spaced Repetition Scheduler v5) pure Kotlin implementation.
 *
 * Uses the 19 official default parameters (w0..w18) from open-spaced-repetition:
 * - Forgetting curve: R(t, S) = (1 + (19/81) * (t / S)) ^ (-0.5)
 *   calibrated so R(S, S) == 0.90.
 * - Initial difficulty: D0(G) = clamp(w4 - exp(w5 * (G - 1)) + 1, 1, 10)
 * - Mean-reverting difficulty update with weight w7 toward D0(4)
 * - Long-term recall stability, lapse stability, and same-day short-term stability (w17, w18)
 */
class Fsrs5Scheduler(
    private val w: DoubleArray = DEFAULT_WEIGHTS,
    private val maxIntervalDays: Double = 36500.0
) : SpacedRepetitionScheduler {

    override val type: SchedulerType = SchedulerType.FSRS5

    init {
        require(w.size == 19) { "FSRS-5 requires exactly 19 parameters (w0..w18)" }
    }

    /** Power-law forgetting curve: recall probability after [elapsedDays] given [stability]. */
    fun retrievability(elapsedDays: Double, stability: Double): Double {
        if (stability <= 0.0) return 0.0
        val t = max(0.0, elapsedDays)
        return (1.0 + FACTOR * (t / stability)).pow(DECAY).coerceIn(0.0, 1.0)
    }

    /** Inverse forgetting curve: optimal interval (in days) for a target retention ratio. */
    fun nextIntervalDays(stability: Double, desiredRetention: Double): Double {
        val r = desiredRetention.coerceIn(0.70, 0.99)
        val raw = (stability / FACTOR) * (r.pow(1.0 / DECAY) - 1.0)
        return raw.coerceIn(1.0, maxIntervalDays)
    }

    fun initialDifficulty(rating: ReviewRating): Double {
        val g = rating.grade.toDouble()
        return (w[4] - exp(w[5] * (g - 1.0)) + 1.0).coerceIn(1.0, 10.0)
    }

    fun initialStability(rating: ReviewRating): Double {
        return max(0.1, w[rating.grade - 1])
    }

    fun nextDifficulty(currentD: Double, rating: ReviewRating): Double {
        val g = rating.grade.toDouble()
        val deltaD = -w[6] * (g - 3.0)
        val linearD = currentD + deltaD * (10.0 - currentD) / 9.0
        val reverted = w[7] * initialDifficulty(ReviewRating.EASY) + (1.0 - w[7]) * linearD
        return reverted.coerceIn(1.0, 10.0)
    }

    fun nextRecallStability(d: Double, s: Double, r: Double, rating: ReviewRating): Double {
        val hardPenalty = if (rating == ReviewRating.HARD) w[15] else 1.0
        val easyBonus = if (rating == ReviewRating.EASY) w[16] else 1.0
        val growth = exp(w[8]) *
            (11.0 - d) *
            s.pow(-w[9]) *
            (exp((1.0 - r) * w[10]) - 1.0) *
            hardPenalty *
            easyBonus
        return max(0.1, s * (1.0 + growth))
    }

    fun nextForgetStability(d: Double, s: Double, r: Double): Double {
        val lapseS = w[11] *
            d.pow(-w[12]) *
            ((s + 1.0).pow(w[13]) - 1.0) *
            exp((1.0 - r) * w[14])
        return max(0.1, min(lapseS, s))
    }

    fun shortTermStability(s: Double, rating: ReviewRating): Double {
        val factor = exp(w[17] * (rating.grade - 3.0 + w[18]))
        val updated = s * factor
        return if (rating.grade >= ReviewRating.GOOD.grade) max(s, updated) else max(0.1, updated)
    }

    override fun previewAll(
        card: Flashcard,
        nowMs: Long,
        desiredRetention: Double
    ): Map<ReviewRating, SchedulingOutcome> {
        return ReviewRating.entries.associateWith { rating ->
            schedule(card, rating, nowMs, desiredRetention)
        }
    }

    override fun schedule(
        card: Flashcard,
        rating: ReviewRating,
        nowMs: Long,
        desiredRetention: Double
    ): SchedulingOutcome {
        val elapsedDays = if (card.lastReviewMs > 0L && card.state != CardState.NEW) {
            max(0.0, (nowMs - card.lastReviewMs) / IntervalFormatter.MILLIS_PER_DAY)
        } else {
            0.0
        }

        val currentR = if (card.state == CardState.NEW) 1.0 else retrievability(elapsedDays, card.stability)
        val isSameDayReview = card.state != CardState.NEW && elapsedDays < 1.0

        val newD: Double
        val newS: Double
        val newState: CardState
        val newLapses: Int
        val intervalDays: Double

        when (card.state) {
            CardState.NEW -> {
                newD = initialDifficulty(rating)
                newS = initialStability(rating)
                newLapses = card.lapses
                when (rating) {
                    ReviewRating.AGAIN -> {
                        newState = CardState.LEARNING
                        intervalDays = 1.0 / (24.0 * 60.0) // 1 minute
                    }
                    ReviewRating.HARD -> {
                        newState = CardState.LEARNING
                        intervalDays = 6.0 / (24.0 * 60.0) // 6 minutes
                    }
                    ReviewRating.GOOD -> {
                        newState = CardState.LEARNING
                        intervalDays = 10.0 / (24.0 * 60.0) // 10 minutes
                    }
                    ReviewRating.EASY -> {
                        newState = CardState.REVIEW
                        intervalDays = round(nextIntervalDays(newS, desiredRetention)).coerceAtLeast(1.0)
                    }
                }
            }
            CardState.LEARNING, CardState.RELEARNING -> {
                newD = nextDifficulty(card.difficulty.coerceIn(1.0, 10.0), rating)
                newS = shortTermStability(max(0.1, card.stability), rating)
                newLapses = if (rating == ReviewRating.AGAIN && card.state == CardState.RELEARNING) card.lapses + 1 else card.lapses
                when (rating) {
                    ReviewRating.AGAIN -> {
                        newState = if (card.state == CardState.LEARNING) CardState.LEARNING else CardState.RELEARNING
                        intervalDays = 5.0 / (24.0 * 60.0) // 5 minutes
                    }
                    ReviewRating.HARD -> {
                        newState = if (card.state == CardState.LEARNING) CardState.LEARNING else CardState.RELEARNING
                        intervalDays = 15.0 / (24.0 * 60.0) // 15 minutes
                    }
                    ReviewRating.GOOD -> {
                        newState = CardState.REVIEW
                        intervalDays = round(nextIntervalDays(newS, desiredRetention)).coerceAtLeast(1.0)
                    }
                    ReviewRating.EASY -> {
                        newState = CardState.REVIEW
                        intervalDays = round(nextIntervalDays(newS, desiredRetention) * 1.15).coerceAtLeast(2.0)
                    }
                }
            }
            CardState.REVIEW -> {
                newD = nextDifficulty(card.difficulty.coerceIn(1.0, 10.0), rating)
                if (rating == ReviewRating.AGAIN) {
                    newS = nextForgetStability(newD, max(0.1, card.stability), currentR)
                    newState = CardState.RELEARNING
                    newLapses = card.lapses + 1
                    intervalDays = 10.0 / (24.0 * 60.0) // 10 minutes relearning step
                } else {
                    newS = if (isSameDayReview) {
                        shortTermStability(max(0.1, card.stability), rating)
                    } else {
                        nextRecallStability(newD, max(0.1, card.stability), currentR, rating)
                    }
                    newState = CardState.REVIEW
                    newLapses = card.lapses
                    val hardInterval = round(nextIntervalDays(nextRecallStability(newD, max(0.1, card.stability), currentR, ReviewRating.HARD), desiredRetention)).coerceAtLeast(1.0)
                    val goodInterval = max(hardInterval + if (rating != ReviewRating.HARD && isSameDayReview.not()) 1.0 else 0.0, round(nextIntervalDays(newS, desiredRetention)))
                    intervalDays = when (rating) {
                        ReviewRating.HARD -> hardInterval
                        ReviewRating.GOOD -> goodInterval
                        ReviewRating.EASY -> max(goodInterval + 1.0, round(nextIntervalDays(newS, desiredRetention)))
                        ReviewRating.AGAIN -> 10.0 / (24.0 * 60.0)
                    }.coerceAtMost(maxIntervalDays)
                }
            }
        }

        val dueAtMs = nowMs + (intervalDays * IntervalFormatter.MILLIS_PER_DAY).toLong()
        val updated = card.copy(
            state = newState,
            stability = newS,
            difficulty = newD,
            reps = card.reps + 1,
            lapses = newLapses,
            scheduledDays = intervalDays,
            elapsedDays = elapsedDays,
            lastReviewMs = nowMs,
            dueAtMs = dueAtMs,
            updatedAtMs = nowMs,
            syncState = "pending"
        )
        return SchedulingOutcome(
            updatedCard = updated,
            intervalDays = intervalDays,
            intervalLabel = IntervalFormatter.format(intervalDays),
            retrievabilityAtReview = currentR,
            scheduler = SchedulerType.FSRS5
        )
    }

    /** Sample 31 points (days 0..30) for Compose Canvas forgetting curve visualization. */
    fun curveSamples(stability: Double, maxDays: Int = 30): List<Pair<Int, Double>> {
        val safeS = max(0.5, stability)
        return (0..maxDays).map { day -> day to retrievability(day.toDouble(), safeS) }
    }

    companion object {
        const val DECAY = -0.5
        const val FACTOR = 19.0 / 81.0

        val DEFAULT_WEIGHTS = doubleArrayOf(
            0.40255, 1.18385, 3.17300, 15.69105, // w0..w3: initial stability
            7.19490, 0.53450,                    // w4..w5: initial difficulty
            1.46040, 0.00460,                    // w6..w7: difficulty delta & mean reversion
            1.54575, 0.11920, 1.01925,           // w8..w10: recall stability growth
            1.93950, 0.11000, 0.29605, 2.26980,  // w11..w14: lapse stability
            0.23150, 2.98980,                    // w15..w16: hard penalty, easy bonus
            0.51655, 0.66210                     // w17..w18: same-day short-term stability
        )
    }
}

/**
 * Classic SuperMemo-2 (SM-2) scheduler kept as a baseline for trade-off analysis.
 * Maps 4 ratings to SM-2 quality scale: Again=1, Hard=3, Good=4, Easy=5.
 */
class Sm2Scheduler : SpacedRepetitionScheduler {

    override val type: SchedulerType = SchedulerType.SM2

    override fun previewAll(
        card: Flashcard,
        nowMs: Long,
        desiredRetention: Double
    ): Map<ReviewRating, SchedulingOutcome> {
        return ReviewRating.entries.associateWith { rating ->
            schedule(card, rating, nowMs, desiredRetention)
        }
    }

    override fun schedule(
        card: Flashcard,
        rating: ReviewRating,
        nowMs: Long,
        desiredRetention: Double
    ): SchedulingOutcome {
        val quality = when (rating) {
            ReviewRating.AGAIN -> 1
            ReviewRating.HARD -> 3
            ReviewRating.GOOD -> 4
            ReviewRating.EASY -> 5
        }

        var ef = card.sm2EaseFactor.coerceAtLeast(1.3)
        var reps = card.sm2Reps
        val prevInterval = card.sm2IntervalDays
        var lapses = card.lapses

        ef = (ef + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceAtLeast(1.3)

        val intervalDays: Double
        val newIntervalInt: Int
        val newState: CardState

        if (quality < 3) {
            reps = 0
            newIntervalInt = 1
            lapses += if (card.state == CardState.REVIEW) 1 else 0
            newState = CardState.RELEARNING
            intervalDays = 10.0 / (24.0 * 60.0) // re-show in 10 minutes
        } else {
            newIntervalInt = when (reps) {
                0 -> if (rating == ReviewRating.EASY) 4 else 1
                1 -> if (rating == ReviewRating.HARD) 4 else 6
                else -> {
                    val multiplier = when (rating) {
                        ReviewRating.HARD -> 1.2
                        ReviewRating.GOOD -> ef
                        ReviewRating.EASY -> ef * 1.3
                        ReviewRating.AGAIN -> 1.0
                    }
                    round(prevInterval * multiplier).toInt().coerceAtLeast(prevInterval + 1)
                }
            }
            reps += 1
            newState = CardState.REVIEW
            intervalDays = newIntervalInt.toDouble()
        }

        val elapsedDays = if (card.lastReviewMs > 0L) {
            max(0.0, (nowMs - card.lastReviewMs) / IntervalFormatter.MILLIS_PER_DAY)
        } else {
            0.0
        }
        val dueAtMs = nowMs + (intervalDays * IntervalFormatter.MILLIS_PER_DAY).toLong()
        val updated = card.copy(
            state = newState,
            reps = card.reps + 1,
            lapses = lapses,
            scheduledDays = intervalDays,
            elapsedDays = elapsedDays,
            lastReviewMs = nowMs,
            dueAtMs = dueAtMs,
            sm2EaseFactor = ef,
            sm2IntervalDays = newIntervalInt,
            sm2Reps = reps,
            stability = if (card.stability <= 0.0) intervalDays.coerceAtLeast(0.5) else intervalDays.coerceAtLeast(card.stability * 0.5),
            updatedAtMs = nowMs,
            syncState = "pending"
        )
        return SchedulingOutcome(
            updatedCard = updated,
            intervalDays = intervalDays,
            intervalLabel = IntervalFormatter.format(intervalDays),
            retrievabilityAtReview = if (card.state == CardState.NEW) 1.0 else (1.0 / (1.0 + elapsedDays / max(1.0, prevInterval.toDouble()))).coerceIn(0.0, 1.0),
            scheduler = SchedulerType.SM2
        )
    }
}
