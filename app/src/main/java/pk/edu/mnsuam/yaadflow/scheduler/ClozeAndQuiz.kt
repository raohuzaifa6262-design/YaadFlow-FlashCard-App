package pk.edu.mnsuam.yaadflow.scheduler

import pk.edu.mnsuam.yaadflow.model.ClozePrompt
import pk.edu.mnsuam.yaadflow.model.Flashcard
import pk.edu.mnsuam.yaadflow.model.McqQuestion
import kotlin.random.Random

/**
 * Parses inline cloze templates of the form "Prefix {{c1::answer}} suffix".
 * Falls back gracefully when a card has no explicit cloze markup.
 */
object ClozeEngine {
    private val CLOZE_REGEX = Regex("""\{\{c\d+::([^}]+)}}""")

    fun parse(template: String, fallbackFront: String, fallbackBack: String): ClozePrompt {
        val match = CLOZE_REGEX.find(template)
        if (match != null) {
            return ClozePrompt(
                before = template.substring(0, match.range.first),
                hidden = match.groupValues[1],
                after = template.substring(match.range.last + 1)
            )
        }
        return ClozePrompt(
            before = "$fallbackFront — ",
            hidden = fallbackBack.take(36),
            after = if (fallbackBack.length > 36) "…" else ""
        )
    }
}

/**
 * Dynamic MCQ generator using distractors drawn from the same deck first,
 * then the wider corpus, guaranteeing exactly one correct answer and unique options.
 */
object QuizGenerator {
    fun buildQuestion(
        target: Flashcard,
        allCards: List<Flashcard>,
        preferUrduAnswer: Boolean,
        random: Random = Random(target.id.toInt() + 31)
    ): McqQuestion {
        val answerText = answerFor(target, preferUrduAnswer)
        val sameDeckPool = allCards
            .filter { it.id != target.id && it.deckId == target.deckId }
            .map { answerFor(it, preferUrduAnswer) }
            .filter { it.isNotBlank() && it != answerText }
            .distinct()

        val otherPool = allCards
            .filter { it.id != target.id && it.deckId != target.deckId }
            .map { answerFor(it, preferUrduAnswer) }
            .filter { it.isNotBlank() && it != answerText && it !in sameDeckPool }
            .distinct()

        val distractors = (sameDeckPool.shuffled(random) + otherPool.shuffled(random)).take(3)
        val options = (listOf(answerText) + distractors).shuffled(random)
        val correctIndex = options.indexOf(answerText).coerceAtLeast(0)

        return McqQuestion(
            card = target,
            prompt = target.front,
            promptHint = if (preferUrduAnswer && target.phonetic.isNotBlank()) target.phonetic else target.tags,
            options = options,
            correctIndex = correctIndex
        )
    }

    private fun answerFor(card: Flashcard, preferUrdu: Boolean): String {
        return if (preferUrdu && card.backUr.isNotBlank()) card.backUr else card.back
    }
}
