package pk.edu.mnsuam.yaadflow.model

enum class CardState(val code: Int, val labelEn: String, val labelUr: String) {
    NEW(0, "New", "نیا"),
    LEARNING(1, "Learning", "زیرِ تعلیم"),
    REVIEW(2, "Review", "دہرائی"),
    RELEARNING(3, "Relearning", "دوبارہ سیکھنا");

    companion object {
        fun fromCode(code: Int): CardState = entries.firstOrNull { it.code == code } ?: NEW
    }
}

enum class CardType(val code: String) {
    STANDARD("standard"),
    CLOZE("cloze");

    companion object {
        fun fromCode(code: String): CardType = entries.firstOrNull { it.code == code } ?: STANDARD
    }
}

enum class ReviewRating(val grade: Int, val labelEn: String, val labelUr: String) {
    AGAIN(1, "Again", "دوبارہ"),
    HARD(2, "Hard", "مشکل"),
    GOOD(3, "Good", "اچھا"),
    EASY(4, "Easy", "آسان")
}

enum class SchedulerType(val code: String, val title: String, val shortName: String) {
    FSRS5("fsrs5", "FSRS-5 (DSR Power-Law)", "FSRS-5"),
    SM2("sm2", "SM-2 (Classic Ease Factor)", "SM-2");

    companion object {
        fun fromCode(code: String): SchedulerType = entries.firstOrNull { it.code == code } ?: FSRS5
    }
}

enum class StudyMode(val labelEn: String, val labelUr: String) {
    FLIP("Flip", "پلٹیں"),
    CLOZE("Cloze", "خالی جگہ"),
    QUIZ("Quiz", "کوئز")
}

enum class ThemeMode(val code: String, val labelEn: String, val labelUr: String) {
    SYSTEM("system", "System", "سسٹم"),
    LIGHT("light", "Light", "روشن"),
    DARK("dark", "OLED Dark", "تاریک");

    companion object {
        fun fromCode(code: String): ThemeMode = entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

enum class AppLanguage(val code: String, val label: String, val isRtl: Boolean) {
    EN("en", "English (LTR)", false),
    UR("ur", "اردو (RTL)", true);

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: EN
    }
}

data class Deck(
    val id: Long,
    val title: String,
    val titleUr: String,
    val subtitle: String,
    val accentHex: String,
    val iconKey: String,
    val isBuiltIn: Boolean,
    val createdAtMs: Long,
    val totalCards: Int = 0,
    val dueCards: Int = 0,
    val newCards: Int = 0,
    val masteredCards: Int = 0
) {
    val masteryRatio: Float
        get() = if (totalCards == 0) 0f else (masteredCards.toFloat() / totalCards.toFloat()).coerceIn(0f, 1f)
}

data class Flashcard(
    val id: Long,
    val deckId: Long,
    val front: String,
    val frontUr: String,
    val back: String,
    val backUr: String,
    val example: String,
    val exampleUr: String,
    val phonetic: String,
    val clozeTemplate: String,
    val cardType: CardType,
    val tags: String,
    val isSaved: Boolean,
    // FSRS-5 memory state
    val state: CardState,
    val stability: Double,
    val difficulty: Double,
    val reps: Int,
    val lapses: Int,
    val scheduledDays: Double,
    val elapsedDays: Double,
    val lastReviewMs: Long,
    val dueAtMs: Long,
    val createdAtMs: Long,
    // SM-2 baseline state for side-by-side comparison & switching
    val sm2EaseFactor: Double,
    val sm2IntervalDays: Int,
    val sm2Reps: Int,
    val updatedAtMs: Long,
    val syncState: String = "pending"
) {
    fun isDue(nowMs: Long): Boolean = state == CardState.NEW || dueAtMs <= nowMs
    fun isMastered(): Boolean = state == CardState.REVIEW && stability >= 14.0
    fun hasCloze(): Boolean = clozeTemplate.contains("{{c1::") && clozeTemplate.contains("}}")
}

data class ReviewLog(
    val id: Long,
    val cardId: Long,
    val deckId: Long,
    val rating: ReviewRating,
    val schedulerUsed: SchedulerType,
    val elapsedDays: Double,
    val scheduledDays: Double,
    val stabilityAfter: Double,
    val difficultyAfter: Double,
    val durationMs: Long,
    val reviewedAtMs: Long,
    val syncState: String = "pending"
)

data class SchedulingOutcome(
    val updatedCard: Flashcard,
    val intervalDays: Double,
    val intervalLabel: String,
    val retrievabilityAtReview: Double,
    val scheduler: SchedulerType
)

data class ClozePrompt(
    val before: String,
    val hidden: String,
    val after: String
)

data class McqQuestion(
    val card: Flashcard,
    val prompt: String,
    val promptHint: String,
    val options: List<String>,
    val correctIndex: Int
)

data class DailyActivityPoint(
    val dayKey: String,
    val label: String,
    val count: Int,
    val passedCount: Int
)

data class ForecastPoint(
    val dayOffset: Int,
    val label: String,
    val dueCount: Int,
    val newOrLearningCount: Int
)

data class AnalyticsSnapshot(
    val totalCards: Int = 0,
    val totalDueNow: Int = 0,
    val totalNew: Int = 0,
    val totalMastered: Int = 0,
    val totalSaved: Int = 0,
    val reviewedToday: Int = 0,
    val reviewedTotal: Int = 0,
    val retentionPercent: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalXp: Int = 0,
    val estimatedMinutes: Int = 0,
    val pendingSyncCount: Int = 0,
    val heatmap28Days: List<DailyActivityPoint> = emptyList(),
    val forecast7Days: List<ForecastPoint> = emptyList()
)

data class UserSettings(
    val scheduler: SchedulerType = SchedulerType.FSRS5,
    val desiredRetention: Float = 0.90f,
    val dailyGoal: Int = 20,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.EN,
    val showUrduOnFront: Boolean = true,
    val ttsRate: Float = 1.0f,
    val remindersEnabled: Boolean = false
)

data class SessionSummary(
    val deckTitle: String,
    val totalReviewed: Int,
    val passedCount: Int,
    val lapsedCount: Int,
    val xpEarned: Int,
    val durationSec: Int
) {
    val accuracyPercent: Int
        get() = if (totalReviewed == 0) 0 else ((passedCount * 100f) / totalReviewed).toInt()
}
