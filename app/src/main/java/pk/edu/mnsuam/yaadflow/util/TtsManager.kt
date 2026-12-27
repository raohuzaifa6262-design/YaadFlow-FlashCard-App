package pk.edu.mnsuam.yaadflow.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Offline-safe Text-to-Speech wrapper supporting English (en-US) and Urdu (ur-PK).
 * Checks voice-pack availability and reports graceful fallback status instead of crashing.
 */
class TtsManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    var statusMessage: String = "Initializing speech engine…"
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = status == TextToSpeech.SUCCESS
            statusMessage = if (isReady) {
                val urCheck = tts?.isLanguageAvailable(Locale.forLanguageTag("ur-PK")) ?: TextToSpeech.LANG_NOT_SUPPORTED
                if (urCheck >= TextToSpeech.LANG_AVAILABLE) {
                    "Offline EN + UR voices ready"
                } else {
                    "Offline EN ready (UR voice pack optional in system settings)"
                }
            } else {
                "TTS unavailable on this device"
            }
        }
    }

    fun speak(text: String, isUrdu: Boolean, rate: Float = 1.0f): String {
        val engine = tts ?: return "Speech engine not ready"
        if (!isReady) return statusMessage
        val locale = if (isUrdu) Locale.forLanguageTag("ur-PK") else Locale.US
        val langResult = engine.setLanguage(locale)
        return if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (isUrdu) {
                engine.setLanguage(Locale.US)
                "Urdu voice pack not installed on device"
            } else {
                "Language not supported on device"
            }
        } else {
            engine.setSpeechRate(rate.coerceIn(0.6f, 1.4f))
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "yaadflow_utt_${System.currentTimeMillis()}")
            if (isUrdu) "Speaking Urdu…" else "Speaking English…"
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
