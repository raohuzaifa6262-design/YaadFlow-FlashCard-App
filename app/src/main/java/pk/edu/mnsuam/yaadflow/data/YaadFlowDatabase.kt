package pk.edu.mnsuam.yaadflow.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject
import pk.edu.mnsuam.yaadflow.model.CardState
import pk.edu.mnsuam.yaadflow.model.CardType
import pk.edu.mnsuam.yaadflow.model.DailyActivityPoint
import pk.edu.mnsuam.yaadflow.model.Deck
import pk.edu.mnsuam.yaadflow.model.Flashcard
import pk.edu.mnsuam.yaadflow.model.ForecastPoint
import pk.edu.mnsuam.yaadflow.model.ReviewLog
import pk.edu.mnsuam.yaadflow.model.ReviewRating
import pk.edu.mnsuam.yaadflow.model.SchedulerType
import pk.edu.mnsuam.yaadflow.scheduler.IntervalFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Offline-first relational SQLite schema (v1 -> v2 migration supported) with:
 * - decks
 * - cards (stores both FSRS-5 memory state and SM-2 baseline for side-by-side comparison)
 * - review_logs (immutable review telemetry powering heatmap & retention stats)
 * - sync_queue (outbox pattern for future cloud sync with conflict metadata)
 */
class YaadFlowDatabase(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE decks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                title_ur TEXT NOT NULL DEFAULT '',
                subtitle TEXT NOT NULL DEFAULT '',
                accent_hex TEXT NOT NULL DEFAULT '#0F6A6B',
                icon_key TEXT NOT NULL DEFAULT 'book',
                is_built_in INTEGER NOT NULL DEFAULT 0,
                created_at_ms INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE cards (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                deck_id INTEGER NOT NULL,
                front TEXT NOT NULL,
                front_ur TEXT NOT NULL DEFAULT '',
                back TEXT NOT NULL,
                back_ur TEXT NOT NULL DEFAULT '',
                example TEXT NOT NULL DEFAULT '',
                example_ur TEXT NOT NULL DEFAULT '',
                phonetic TEXT NOT NULL DEFAULT '',
                cloze_template TEXT NOT NULL DEFAULT '',
                card_type TEXT NOT NULL DEFAULT 'standard',
                tags TEXT NOT NULL DEFAULT '',
                is_saved INTEGER NOT NULL DEFAULT 0,
                state INTEGER NOT NULL DEFAULT 0,
                stability REAL NOT NULL DEFAULT 0.0,
                difficulty REAL NOT NULL DEFAULT 5.0,
                reps INTEGER NOT NULL DEFAULT 0,
                lapses INTEGER NOT NULL DEFAULT 0,
                scheduled_days REAL NOT NULL DEFAULT 0.0,
                elapsed_days REAL NOT NULL DEFAULT 0.0,
                last_review_ms INTEGER NOT NULL DEFAULT 0,
                due_at_ms INTEGER NOT NULL,
                created_at_ms INTEGER NOT NULL,
                sm2_ef REAL NOT NULL DEFAULT 2.5,
                sm2_interval INTEGER NOT NULL DEFAULT 0,
                sm2_reps INTEGER NOT NULL DEFAULT 0,
                updated_at_ms INTEGER NOT NULL,
                sync_state TEXT NOT NULL DEFAULT 'pending',
                FOREIGN KEY (deck_id) REFERENCES decks(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE review_logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                card_id INTEGER NOT NULL,
                deck_id INTEGER NOT NULL,
                rating INTEGER NOT NULL,
                scheduler_used TEXT NOT NULL,
                elapsed_days REAL NOT NULL,
                scheduled_days REAL NOT NULL,
                stability_after REAL NOT NULL,
                difficulty_after REAL NOT NULL,
                duration_ms INTEGER NOT NULL,
                reviewed_at_ms INTEGER NOT NULL,
                sync_state TEXT NOT NULL DEFAULT 'pending',
                FOREIGN KEY (card_id) REFERENCES cards(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE sync_queue (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                entity_type TEXT NOT NULL,
                entity_id INTEGER NOT NULL,
                operation TEXT NOT NULL,
                payload_json TEXT NOT NULL,
                retry_count INTEGER NOT NULL DEFAULT 0,
                created_at_ms INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_cards_deck_due ON cards(deck_id, due_at_ms)")
        db.execSQL("CREATE INDEX idx_logs_reviewed_at ON review_logs(reviewed_at_ms)")
        seedDatabase(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE cards ADD COLUMN sync_state TEXT NOT NULL DEFAULT 'pending'")
            db.execSQL("ALTER TABLE review_logs ADD COLUMN sync_state TEXT NOT NULL DEFAULT 'pending'")
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS sync_queue (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    entity_type TEXT NOT NULL,
                    entity_id INTEGER NOT NULL,
                    operation TEXT NOT NULL,
                    payload_json TEXT NOT NULL,
                    retry_count INTEGER NOT NULL DEFAULT 0,
                    created_at_ms INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }
        if (oldVersion < 3) {
            // Non-destructive v2 -> v3 migration: append all HEC NSCT 23 Jan decks without losing user progress
            insertMissingDecks(db, NsctCorpus.decks)
        }
    }

    fun resetAndReseed() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("DELETE FROM sync_queue")
            db.execSQL("DELETE FROM review_logs")
            db.execSQL("DELETE FROM cards")
            db.execSQL("DELETE FROM decks")
            seedDatabase(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun seedDatabase(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val dayMs = IntervalFormatter.MILLIS_PER_DAY.toLong()
        var seededCardOrdinal = 0
        val seededCardIds = mutableListOf<Triple<Long, Long, Int>>() // (cardId, deckId, ordinal)

        (SeedCorpus.decks + NsctCorpus.decks).forEach { deck ->
            val deckCv = ContentValues().apply {
                put("title", deck.title)
                put("title_ur", deck.titleUr)
                put("subtitle", deck.subtitle)
                put("accent_hex", deck.accentHex)
                put("icon_key", deck.iconKey)
                put("is_built_in", 1)
                put("created_at_ms", now - 18L * dayMs)
            }
            val deckId = db.insert("decks", null, deckCv)

            deck.cards.forEachIndexed { cardIdx, seed ->
                seededCardOrdinal++
                // Give a realistic initial mix of New, Due Review, Future Review, and Mastered cards
                val (state, stability, difficulty, reps, lapses, dueOffsetDays, saved, sm2Ef, sm2Int, sm2Reps) =
                    when {
                        cardIdx == 0 || cardIdx == 1 -> CardSeedState(CardState.NEW, 0.0, 5.0, 0, 0, 0.0, cardIdx == 0, 2.5, 0, 0)
                        cardIdx == 2 -> CardSeedState(CardState.REVIEW, 4.2, 4.8, 3, 0, -0.3, true, 2.5, 4, 2)
                        cardIdx == 3 -> CardSeedState(CardState.REVIEW, 16.5, 3.6, 5, 0, 3.0, false, 2.65, 16, 4)
                        cardIdx == 4 -> CardSeedState(CardState.REVIEW, 21.0, 3.2, 6, 0, 5.0, false, 2.7, 21, 5)
                        cardIdx == 5 -> CardSeedState(CardState.REVIEW, 6.8, 5.4, 3, 1, 1.0, false, 2.36, 7, 3)
                        cardIdx == 6 -> CardSeedState(CardState.REVIEW, 14.8, 4.1, 4, 0, 2.0, cardIdx % 2 == 0, 2.55, 14, 4)
                        else -> CardSeedState(CardState.NEW, 0.0, 5.0, 0, 0, 0.0, false, 2.5, 0, 0)
                    }

                val lastRev = if (reps > 0) now - (2L * dayMs) else 0L
                val dueAt = if (state == CardState.NEW) now else now + (dueOffsetDays * dayMs).toLong()
                val cv = ContentValues().apply {
                    put("deck_id", deckId)
                    put("front", seed.front)
                    put("front_ur", seed.frontUr)
                    put("back", seed.back)
                    put("back_ur", seed.backUr)
                    put("example", seed.example)
                    put("example_ur", seed.exampleUr)
                    put("phonetic", seed.phonetic)
                    put("cloze_template", seed.cloze)
                    put("card_type", seed.type.code)
                    put("tags", seed.tags)
                    put("is_saved", if (saved) 1 else 0)
                    put("state", state.code)
                    put("stability", stability)
                    put("difficulty", difficulty)
                    put("reps", reps)
                    put("lapses", lapses)
                    put("scheduled_days", stability)
                    put("elapsed_days", if (reps > 0) 2.0 else 0.0)
                    put("last_review_ms", lastRev)
                    put("due_at_ms", dueAt)
                    put("created_at_ms", now - (14L - (cardIdx % 7)) * dayMs)
                    put("sm2_ef", sm2Ef)
                    put("sm2_interval", sm2Int)
                    put("sm2_reps", sm2Reps)
                    put("updated_at_ms", now)
                    put("sync_state", "synced")
                }
                val cardId = db.insert("cards", null, cv)
                seededCardIds.add(Triple(cardId, deckId, seededCardOrdinal))
            }
        }

        // Seed 14 days of realistic sample review history so the heatmap and retention chart are immediately informative
        val sampleDays = listOf(
            12 to 6, 11 to 9, 10 to 4, 9 to 11, 8 to 0, 7 to 7,
            6 to 12, 5 to 8, 4 to 14, 3 to 6, 2 to 10, 1 to 13, 0 to 5
        )
        var cursorIdx = 0
        sampleDays.forEach { (daysAgo, count) ->
            repeat(count) { i ->
                val ref = seededCardIds[cursorIdx % seededCardIds.size]
                cursorIdx++
                val rating = when ((daysAgo + i) % 10) {
                    0 -> ReviewRating.AGAIN
                    1, 2 -> ReviewRating.HARD
                    8, 9 -> ReviewRating.EASY
                    else -> ReviewRating.GOOD
                }
                val ts = now - (daysAgo * dayMs) - ((i + 1) * 90_000L)
                val logCv = ContentValues().apply {
                    put("card_id", ref.first)
                    put("deck_id", ref.second)
                    put("rating", rating.grade)
                    put("scheduler_used", SchedulerType.FSRS5.code)
                    put("elapsed_days", (1 + (i % 5)).toDouble())
                    put("scheduled_days", (2 + (i % 10)).toDouble())
                    put("stability_after", (3.0 + (i % 12)))
                    put("difficulty_after", (3.5 + (i % 4) * 0.7))
                    put("duration_ms", 2800L + (i % 5) * 900L)
                    put("reviewed_at_ms", ts)
                    put("sync_state", "synced")
                }
                db.insert("review_logs", null, logCv)
            }
        }
    }

    private data class CardSeedState(
        val state: CardState,
        val stability: Double,
        val difficulty: Double,
        val reps: Int,
        val lapses: Int,
        val dueOffsetDays: Double,
        val saved: Boolean,
        val sm2Ef: Double,
        val sm2Interval: Int,
        val sm2Reps: Int
    )

    fun getAllDecksWithStats(nowMs: Long = System.currentTimeMillis()): List<Deck> {
        val db = readableDatabase
        val result = mutableListOf<Deck>()
        val sql = """
            SELECT d.*,
                   COUNT(c.id) AS total_cards,
                   SUM(CASE WHEN c.id IS NOT NULL AND (c.state = 0 OR c.due_at_ms <= ?) THEN 1 ELSE 0 END) AS due_cards,
                   SUM(CASE WHEN c.state = 0 THEN 1 ELSE 0 END) AS new_cards,
                   SUM(CASE WHEN c.state = 2 AND c.stability >= 14.0 THEN 1 ELSE 0 END) AS mastered_cards
            FROM decks d
            LEFT JOIN cards c ON c.deck_id = d.id
            GROUP BY d.id
            ORDER BY d.is_built_in DESC, d.id ASC
        """.trimIndent()
        db.rawQuery(sql, arrayOf(nowMs.toString())).use { cur ->
            while (cur.moveToNext()) {
                result.add(
                    Deck(
                        id = cur.getLong(cur.getColumnIndexOrThrow("id")),
                        title = cur.getString(cur.getColumnIndexOrThrow("title")),
                        titleUr = cur.getString(cur.getColumnIndexOrThrow("title_ur")),
                        subtitle = cur.getString(cur.getColumnIndexOrThrow("subtitle")),
                        accentHex = cur.getString(cur.getColumnIndexOrThrow("accent_hex")),
                        iconKey = cur.getString(cur.getColumnIndexOrThrow("icon_key")),
                        isBuiltIn = cur.getInt(cur.getColumnIndexOrThrow("is_built_in")) == 1,
                        createdAtMs = cur.getLong(cur.getColumnIndexOrThrow("created_at_ms")),
                        totalCards = cur.getInt(cur.getColumnIndexOrThrow("total_cards")),
                        dueCards = cur.getInt(cur.getColumnIndexOrThrow("due_cards")),
                        newCards = cur.getInt(cur.getColumnIndexOrThrow("new_cards")),
                        masteredCards = cur.getInt(cur.getColumnIndexOrThrow("mastered_cards"))
                    )
                )
            }
        }
        return result
    }

    fun getAllCards(): List<Flashcard> {
        val list = mutableListOf<Flashcard>()
        readableDatabase.rawQuery("SELECT * FROM cards ORDER BY deck_id ASC, id ASC", null).use { cur ->
            while (cur.moveToNext()) list.add(cur.toFlashcard())
        }
        return list
    }

    fun getCardsByDeck(deckId: Long): List<Flashcard> {
        val list = mutableListOf<Flashcard>()
        readableDatabase.rawQuery(
            "SELECT * FROM cards WHERE deck_id = ? ORDER BY due_at_ms ASC, id ASC",
            arrayOf(deckId.toString())
        ).use { cur ->
            while (cur.moveToNext()) list.add(cur.toFlashcard())
        }
        return list
    }

    fun getDueCards(deckId: Long? = null, nowMs: Long = System.currentTimeMillis(), savedOnly: Boolean = false): List<Flashcard> {
        val args = mutableListOf<String>()
        val clauses = mutableListOf<String>()
        if (deckId != null) {
            clauses.add("deck_id = ?")
            args.add(deckId.toString())
        }
        if (savedOnly) {
            clauses.add("is_saved = 1")
        } else {
            clauses.add("(state = 0 OR due_at_ms <= ?)")
            args.add(nowMs.toString())
        }
        val where = clauses.joinToString(" AND ")
        val list = mutableListOf<Flashcard>()
        readableDatabase.rawQuery(
            "SELECT * FROM cards WHERE $where ORDER BY CASE WHEN state IN (1,3) THEN 0 WHEN state = 2 THEN 1 ELSE 2 END, due_at_ms ASC",
            args.toTypedArray()
        ).use { cur ->
            while (cur.moveToNext()) list.add(cur.toFlashcard())
        }
        return list
    }

    fun createDeck(title: String, titleUr: String, subtitle: String, accentHex: String, iconKey: String = "book"): Long {
        val now = System.currentTimeMillis()
        val cv = ContentValues().apply {
            put("title", title.trim())
            put("title_ur", titleUr.trim())
            put("subtitle", subtitle.trim())
            put("accent_hex", accentHex)
            put("icon_key", iconKey)
            put("is_built_in", 0)
            put("created_at_ms", now)
        }
        val id = writableDatabase.insert("decks", null, cv)
        enqueueSync("deck", id, "INSERT", """{"title":"${title.replace("\"", "'")}"}""", now)
        return id
    }

    fun deleteDeck(deckId: Long) {
        writableDatabase.delete("decks", "id = ?", arrayOf(deckId.toString()))
    }

    fun insertCard(card: Flashcard): Long {
        val now = System.currentTimeMillis()
        val cv = card.toContentValues().apply {
            put("created_at_ms", now)
            put("updated_at_ms", now)
            put("sync_state", "pending")
        }
        val id = writableDatabase.insert("cards", null, cv)
        enqueueSync("card", id, "INSERT", """{"deckId":${card.deckId}}""", now)
        return id
    }

    fun updateCard(card: Flashcard) {
        val now = System.currentTimeMillis()
        val cv = card.toContentValues().apply {
            put("updated_at_ms", now)
            put("sync_state", "pending")
        }
        writableDatabase.update("cards", cv, "id = ?", arrayOf(card.id.toString()))
        enqueueSync("card", card.id, "UPDATE", """{"deckId":${card.deckId}}""", now)
    }

    fun deleteCard(cardId: Long) {
        writableDatabase.delete("cards", "id = ?", arrayOf(cardId.toString()))
    }

    fun setCardSaved(cardId: Long, saved: Boolean) {
        val cv = ContentValues().apply {
            put("is_saved", if (saved) 1 else 0)
            put("updated_at_ms", System.currentTimeMillis())
        }
        writableDatabase.update("cards", cv, "id = ?", arrayOf(cardId.toString()))
    }

    fun recordReviewTransaction(
        updatedCard: Flashcard,
        rating: ReviewRating,
        scheduler: SchedulerType,
        elapsedDays: Double,
        scheduledDays: Double,
        durationMs: Long,
        nowMs: Long
    ): Long {
        val db = writableDatabase
        var logId = -1L
        db.beginTransaction()
        try {
            db.update("cards", updatedCard.toContentValues(), "id = ?", arrayOf(updatedCard.id.toString()))
            val logCv = ContentValues().apply {
                put("card_id", updatedCard.id)
                put("deck_id", updatedCard.deckId)
                put("rating", rating.grade)
                put("scheduler_used", scheduler.code)
                put("elapsed_days", elapsedDays)
                put("scheduled_days", scheduledDays)
                put("stability_after", updatedCard.stability)
                put("difficulty_after", updatedCard.difficulty)
                put("duration_ms", durationMs)
                put("reviewed_at_ms", nowMs)
                put("sync_state", "pending")
            }
            logId = db.insert("review_logs", null, logCv)
            val syncCv = ContentValues().apply {
                put("entity_type", "review_log")
                put("entity_id", logId)
                put("operation", "INSERT")
                put("payload_json", """{"cardId":${updatedCard.id},"rating":${rating.grade},"scheduler":"${scheduler.code}"}""")
                put("retry_count", 0)
                put("created_at_ms", nowMs)
            }
            db.insert("sync_queue", null, syncCv)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return logId
    }

    fun restoreUndoSnapshot(previousCard: Flashcard, logId: Long) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.update("cards", previousCard.toContentValues(), "id = ?", arrayOf(previousCard.id.toString()))
            if (logId > 0L) {
                db.delete("review_logs", "id = ?", arrayOf(logId.toString()))
                db.delete("sync_queue", "entity_type = 'review_log' AND entity_id = ?", arrayOf(logId.toString()))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getAllReviewLogs(): List<ReviewLog> {
        val logs = mutableListOf<ReviewLog>()
        readableDatabase.rawQuery("SELECT * FROM review_logs ORDER BY reviewed_at_ms DESC", null).use { cur ->
            while (cur.moveToNext()) {
                val grade = cur.getInt(cur.getColumnIndexOrThrow("rating"))
                logs.add(
                    ReviewLog(
                        id = cur.getLong(cur.getColumnIndexOrThrow("id")),
                        cardId = cur.getLong(cur.getColumnIndexOrThrow("card_id")),
                        deckId = cur.getLong(cur.getColumnIndexOrThrow("deck_id")),
                        rating = ReviewRating.entries.firstOrNull { it.grade == grade } ?: ReviewRating.GOOD,
                        schedulerUsed = SchedulerType.fromCode(cur.getString(cur.getColumnIndexOrThrow("scheduler_used"))),
                        elapsedDays = cur.getDouble(cur.getColumnIndexOrThrow("elapsed_days")),
                        scheduledDays = cur.getDouble(cur.getColumnIndexOrThrow("scheduled_days")),
                        stabilityAfter = cur.getDouble(cur.getColumnIndexOrThrow("stability_after")),
                        difficultyAfter = cur.getDouble(cur.getColumnIndexOrThrow("difficulty_after")),
                        durationMs = cur.getLong(cur.getColumnIndexOrThrow("duration_ms")),
                        reviewedAtMs = cur.getLong(cur.getColumnIndexOrThrow("reviewed_at_ms")),
                        syncState = cur.getString(cur.getColumnIndexOrThrow("sync_state"))
                    )
                )
            }
        }
        return logs
    }

    fun getPendingSyncCount(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM sync_queue", null).use { cur ->
            return if (cur.moveToFirst()) cur.getInt(0) else 0
        }
    }

    fun getHeatmap28Days(logs: List<ReviewLog>, nowMs: Long = System.currentTimeMillis()): List<DailyActivityPoint> {
        val fmtKey = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val fmtLabel = SimpleDateFormat("MMM d", Locale.US)
        val byDay = logs.groupBy { fmtKey.format(Date(it.reviewedAtMs)) }
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val points = mutableListOf<DailyActivityPoint>()
        for (i in 27 downTo 0) {
            val dayCal = cal.clone() as Calendar
            dayCal.add(Calendar.DAY_OF_YEAR, -i)
            val key = fmtKey.format(dayCal.time)
            val dayLogs = byDay[key].orEmpty()
            points.add(
                DailyActivityPoint(
                    dayKey = key,
                    label = fmtLabel.format(dayCal.time),
                    count = dayLogs.size,
                    passedCount = dayLogs.count { it.rating != ReviewRating.AGAIN }
                )
            )
        }
        return points
    }

    fun getForecast7Days(cards: List<Flashcard>, nowMs: Long = System.currentTimeMillis()): List<ForecastPoint> {
        val fmtLabel = SimpleDateFormat("EEE", Locale.US)
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayMs = IntervalFormatter.MILLIS_PER_DAY.toLong()
        return (0..6).map { offset ->
            val start = cal.timeInMillis + offset * dayMs
            val end = start + dayMs
            val label = if (offset == 0) "Today" else fmtLabel.format(Date(start))
            val dueReview = if (offset == 0) {
                cards.count { it.state != CardState.NEW && it.dueAtMs < end }
            } else {
                cards.count { it.state != CardState.NEW && it.dueAtMs in start until end }
            }
            val newOrLearn = if (offset == 0) cards.count { it.state == CardState.NEW } else 0
            ForecastPoint(offset, label, dueReview, newOrLearn)
        }
    }

    fun exportToJson(): String {
        val root = JSONObject()
        root.put("app", "YaadFlow")
        root.put("schemaVersion", DB_VERSION)
        root.put("exportedAtMs", System.currentTimeMillis())

        val decksArr = JSONArray()
        getAllDecksWithStats().forEach { d ->
            decksArr.put(JSONObject().apply {
                put("id", d.id)
                put("title", d.title)
                put("titleUr", d.titleUr)
                put("subtitle", d.subtitle)
                put("accentHex", d.accentHex)
                put("iconKey", d.iconKey)
            })
        }
        val cardsArr = JSONArray()
        getAllCards().forEach { c ->
            cardsArr.put(JSONObject().apply {
                put("deckId", c.deckId)
                put("front", c.front)
                put("frontUr", c.frontUr)
                put("back", c.back)
                put("backUr", c.backUr)
                put("example", c.example)
                put("exampleUr", c.exampleUr)
                put("phonetic", c.phonetic)
                put("clozeTemplate", c.clozeTemplate)
                put("tags", c.tags)
                put("isSaved", c.isSaved)
                put("stability", c.stability)
                put("difficulty", c.difficulty)
                put("reps", c.reps)
                put("lapses", c.lapses)
            })
        }
        root.put("decks", decksArr)
        root.put("cards", cardsArr)
        return root.toString(2)
    }

    private fun enqueueSync(entityType: String, entityId: Long, op: String, payload: String, now: Long) {
        val cv = ContentValues().apply {
            put("entity_type", entityType)
            put("entity_id", entityId)
            put("operation", op)
            put("payload_json", payload)
            put("retry_count", 0)
            put("created_at_ms", now)
        }
        writableDatabase.insert("sync_queue", null, cv)
    }

    private fun Flashcard.toContentValues(): ContentValues = ContentValues().apply {
        put("deck_id", deckId)
        put("front", front)
        put("front_ur", frontUr)
        put("back", back)
        put("back_ur", backUr)
        put("example", example)
        put("example_ur", exampleUr)
        put("phonetic", phonetic)
        put("cloze_template", clozeTemplate)
        put("card_type", cardType.code)
        put("tags", tags)
        put("is_saved", if (isSaved) 1 else 0)
        put("state", state.code)
        put("stability", stability)
        put("difficulty", difficulty)
        put("reps", reps)
        put("lapses", lapses)
        put("scheduled_days", scheduledDays)
        put("elapsed_days", elapsedDays)
        put("last_review_ms", lastReviewMs)
        put("due_at_ms", dueAtMs)
        put("sm2_ef", sm2EaseFactor)
        put("sm2_interval", sm2IntervalDays)
        put("sm2_reps", sm2Reps)
        put("updated_at_ms", updatedAtMs)
        put("sync_state", syncState)
    }

    private fun Cursor.toFlashcard(): Flashcard = Flashcard(
        id = getLong(getColumnIndexOrThrow("id")),
        deckId = getLong(getColumnIndexOrThrow("deck_id")),
        front = getString(getColumnIndexOrThrow("front")),
        frontUr = getString(getColumnIndexOrThrow("front_ur")),
        back = getString(getColumnIndexOrThrow("back")),
        backUr = getString(getColumnIndexOrThrow("back_ur")),
        example = getString(getColumnIndexOrThrow("example")),
        exampleUr = getString(getColumnIndexOrThrow("example_ur")),
        phonetic = getString(getColumnIndexOrThrow("phonetic")),
        clozeTemplate = getString(getColumnIndexOrThrow("cloze_template")),
        cardType = CardType.fromCode(getString(getColumnIndexOrThrow("card_type"))),
        tags = getString(getColumnIndexOrThrow("tags")),
        isSaved = getInt(getColumnIndexOrThrow("is_saved")) == 1,
        state = CardState.fromCode(getInt(getColumnIndexOrThrow("state"))),
        stability = getDouble(getColumnIndexOrThrow("stability")),
        difficulty = getDouble(getColumnIndexOrThrow("difficulty")),
        reps = getInt(getColumnIndexOrThrow("reps")),
        lapses = getInt(getColumnIndexOrThrow("lapses")),
        scheduledDays = getDouble(getColumnIndexOrThrow("scheduled_days")),
        elapsedDays = getDouble(getColumnIndexOrThrow("elapsed_days")),
        lastReviewMs = getLong(getColumnIndexOrThrow("last_review_ms")),
        dueAtMs = getLong(getColumnIndexOrThrow("due_at_ms")),
        createdAtMs = getLong(getColumnIndexOrThrow("created_at_ms")),
        sm2EaseFactor = getDouble(getColumnIndexOrThrow("sm2_ef")),
        sm2IntervalDays = getInt(getColumnIndexOrThrow("sm2_interval")),
        sm2Reps = getInt(getColumnIndexOrThrow("sm2_reps")),
        updatedAtMs = getLong(getColumnIndexOrThrow("updated_at_ms")),
        syncState = getString(getColumnIndexOrThrow("sync_state"))
    )

    private fun insertMissingDecks(db: SQLiteDatabase, decks: List<SeedDeck>) {
        val now = System.currentTimeMillis()
        val existingTitles = mutableSetOf<String>()
        db.rawQuery("SELECT title FROM decks", null).use { cur ->
            while (cur.moveToNext()) existingTitles.add(cur.getString(0))
        }
        decks.forEach { deck ->
            if (deck.title in existingTitles) return@forEach
            val deckCv = ContentValues().apply {
                put("title", deck.title)
                put("title_ur", deck.titleUr)
                put("subtitle", deck.subtitle)
                put("accent_hex", deck.accentHex)
                put("icon_key", deck.iconKey)
                put("is_built_in", 1)
                put("created_at_ms", now)
            }
            val deckId = db.insert("decks", null, deckCv)
            deck.cards.forEach { seed ->
                val cv = ContentValues().apply {
                    put("deck_id", deckId)
                    put("front", seed.front)
                    put("front_ur", seed.frontUr)
                    put("back", seed.back)
                    put("back_ur", seed.backUr)
                    put("example", seed.example)
                    put("example_ur", seed.exampleUr)
                    put("phonetic", seed.phonetic)
                    put("cloze_template", seed.cloze)
                    put("card_type", seed.type.code)
                    put("tags", seed.tags)
                    put("is_saved", 0)
                    put("state", CardState.NEW.code)
                    put("stability", 0.0)
                    put("difficulty", 5.0)
                    put("reps", 0)
                    put("lapses", 0)
                    put("scheduled_days", 0.0)
                    put("elapsed_days", 0.0)
                    put("last_review_ms", 0L)
                    put("due_at_ms", now)
                    put("created_at_ms", now)
                    put("sm2_ef", 2.5)
                    put("sm2_interval", 0)
                    put("sm2_reps", 0)
                    put("updated_at_ms", now)
                    put("sync_state", "synced")
                }
                db.insert("cards", null, cv)
            }
        }
    }

    companion object {
        const val DB_NAME = "yaadflow_offline.db"
        const val DB_VERSION = 3
    }
}
