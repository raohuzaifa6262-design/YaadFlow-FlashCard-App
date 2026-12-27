package pk.edu.mnsuam.yaadflow.data

import android.content.Context
import pk.edu.mnsuam.yaadflow.model.AppLanguage
import pk.edu.mnsuam.yaadflow.model.SchedulerType
import pk.edu.mnsuam.yaadflow.model.ThemeMode
import pk.edu.mnsuam.yaadflow.model.UserSettings

class PreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences("yaadflow_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): UserSettings = UserSettings(
        scheduler = SchedulerType.fromCode(prefs.getString(KEY_SCHEDULER, SchedulerType.FSRS5.code) ?: SchedulerType.FSRS5.code),
        desiredRetention = prefs.getFloat(KEY_RETENTION, 0.90f).coerceIn(0.80f, 0.97f),
        dailyGoal = prefs.getInt(KEY_DAILY_GOAL, 20).coerceIn(5, 100),
        themeMode = ThemeMode.fromCode(prefs.getString(KEY_THEME, ThemeMode.SYSTEM.code) ?: ThemeMode.SYSTEM.code),
        language = AppLanguage.fromCode(prefs.getString(KEY_LANG, AppLanguage.EN.code) ?: AppLanguage.EN.code),
        showUrduOnFront = prefs.getBoolean(KEY_URDU_FRONT, true),
        ttsRate = prefs.getFloat(KEY_TTS_RATE, 1.0f).coerceIn(0.6f, 1.4f),
        remindersEnabled = prefs.getBoolean(KEY_REMINDERS, false)
    )

    fun saveSettings(settings: UserSettings) {
        prefs.edit()
            .putString(KEY_SCHEDULER, settings.scheduler.code)
            .putFloat(KEY_RETENTION, settings.desiredRetention)
            .putInt(KEY_DAILY_GOAL, settings.dailyGoal)
            .putString(KEY_THEME, settings.themeMode.code)
            .putString(KEY_LANG, settings.language.code)
            .putBoolean(KEY_URDU_FRONT, settings.showUrduOnFront)
            .putFloat(KEY_TTS_RATE, settings.ttsRate)
            .putBoolean(KEY_REMINDERS, settings.remindersEnabled)
            .apply()
    }

    fun getTotalXp(): Int = prefs.getInt(KEY_XP, 420)

    fun addXp(delta: Int): Int {
        val next = (getTotalXp() + delta).coerceAtLeast(0)
        prefs.edit().putInt(KEY_XP, next).apply()
        return next
    }

    fun resetXp() {
        prefs.edit().putInt(KEY_XP, 420).apply()
    }

    companion object {
        private const val KEY_SCHEDULER = "scheduler"
        private const val KEY_RETENTION = "desired_retention"
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_LANG = "language"
        private const val KEY_URDU_FRONT = "show_urdu_front"
        private const val KEY_TTS_RATE = "tts_rate"
        private const val KEY_REMINDERS = "reminders_enabled"
        private const val KEY_XP = "total_xp"
    }
}
