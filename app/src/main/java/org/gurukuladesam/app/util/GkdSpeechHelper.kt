package org.gurukuladesam.app.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class GkdSpeechHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
        }
    }

    fun speak(text: String, languageTag: String = "ta-IN", rate: Float = 0.85f) {
        val engine = tts ?: return
        if (!ready || text.isBlank()) return
        val locale = Locale.forLanguageTag(languageTag)
        val res = engine.setLanguage(locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale("en", "IN"))
        }
        engine.setSpeechRate(rate.coerceIn(0.6f, 1.4f))
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "gkd_tts_${System.currentTimeMillis()}")
    }

    fun stop() {
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
    }
}
