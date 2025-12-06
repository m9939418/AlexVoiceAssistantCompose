package com.alex.yang.alexvoiceassistantcompose.core.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/6.
 *
 *
 */
class TextToSpeechManager @Inject constructor(
    private val context: Context
) {
    private var tts: TextToSpeech? = null
    private var initialized = false

    fun init(onReady: (() -> Unit)? = null) {
        if (tts != null) {
            onReady?.invoke()
            return
        }

        tts = TextToSpeech(context) { status ->
            initialized = status == TextToSpeech.SUCCESS
            if (initialized) {
                val result = tts?.setLanguage(Locale.TAIWAN)
                if (result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    Log.e("DEBUG", "Language not supported")
                }
            } else {
                Log.e("DEBUG", "TTS init failed: $status")
            }
            onReady?.invoke()
        }
    }

    fun speak(text: String) {
        if (!initialized || text.isBlank()) return

        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utteranceId")
    }

    fun stop() {
        tts?.stop()
    }

    fun destroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        initialized = false
    }
}