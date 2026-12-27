package pk.edu.mnsuam.yaadflow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pk.edu.mnsuam.yaadflow.model.CardState
import pk.edu.mnsuam.yaadflow.model.CardType
import pk.edu.mnsuam.yaadflow.model.Flashcard
import pk.edu.mnsuam.yaadflow.scheduler.ClozeEngine
import pk.edu.mnsuam.yaadflow.scheduler.QuizGenerator

class ClozeAndQuizTest {
    private fun card(id: Long, deckId: Long, front: String, back: String, backUr: String) = Flashcard(
        id = id, deckId = deckId, front = front, frontUr = "",
        back = back, backUr = backUr, example = "", exampleUr = "",
        phonetic = "", clozeTemplate = "", cardType = CardType.STANDARD,
        tags = "test", isSaved = false, state = CardState.NEW,
        stability = 0.0, difficulty = 5.0, reps = 0, lapses = 0,
        scheduledDays = 0.0, elapsedDays = 0.0, lastReviewMs = 0L,
        dueAtMs = 0L, createdAtMs = 0L, sm2EaseFactor = 2.5,
        sm2IntervalDays = 0, sm2Reps = 0, updatedAtMs = 0L
    )

    @Test
    fun clozeEngine_extractsMarkupCorrectly() {
        val result = ClozeEngine.parse(
            template = "In UDF, {{c1::state flows down}} and events flow up.",
            fallbackFront = "UDF",
            fallbackBack = "Unidirectional"
        )
        assertEquals("In UDF, ", result.before)
        assertEquals("state flows down", result.hidden)
        assertEquals(" and events flow up.", result.after)
    }

    @Test
    fun quizGenerator_alwaysContainsTargetAnswerAndUniqueOptions() {
        val corpus = listOf(
            card(1, 1, "Good morning", "Morning greeting", "صبح بخیر"),
            card(2, 1, "Thank you", "Gratitude", "شکریہ"),
            card(3, 1, "Excuse me", "Polite apology", "معاف کیجیے"),
            card(4, 1, "Keep going", "Encouragement", "جاری رکھیں"),
            card(5, 2, "Algorithm", "Steps", "طریقۂ کار")
        )
        corpus.forEach { target ->
            val q = QuizGenerator.buildQuestion(target, corpus, preferUrduAnswer = true)
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
            assertEquals(target.backUr, q.options[q.correctIndex])
        }
    }

    @Test
    fun quizGenerator_prefersSameDeckDistractors() {
        val corpus = listOf(
            card(1, 10, "A", "A-def", "الف"),
            card(2, 10, "B", "B-def", "ب"),
            card(3, 10, "C", "C-def", "پ"),
            card(4, 10, "D", "D-def", "ت"),
            card(5, 99, "Other", "Other-def", "غیر")
        )
        val q = QuizGenerator.buildQuestion(corpus.first(), corpus, preferUrduAnswer = true)
        assertTrue("غیر" !in q.options)
    }
}
