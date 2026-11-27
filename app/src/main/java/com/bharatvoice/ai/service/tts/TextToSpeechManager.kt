package com.bharatvoice.ai.service.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import com.bharatvoice.ai.core.audio.HapticAndAudioController
import com.bharatvoice.ai.core.common.SupportedLanguage
import java.util.Locale
import java.util.UUID

interface VoiceSpeaker {
    fun speak(text: String, language: SupportedLanguage)
    fun stop()
    fun shutdown()
}

/**
 * Native Android TextToSpeech manager tuned for clear, calm senior-friendly speech cadence.
 */
class AndroidTextToSpeechManager(
    context: Context,
    private val audioController: HapticAndAudioController
) : VoiceSpeaker {

    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var pendingUtterance: Pair<String, SupportedLanguage>? = null

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isReady = true
                    tts?.setSpeechRate(0.90f)
                    tts?.setPitch(1.0f)
                    pendingUtterance?.let { (text, lang) ->
                        pendingUtterance = null
                        speak(text, lang)
                    }
                }
            }
        }
    }

    override fun speak(text: String, language: SupportedLanguage) {
        if (text.isBlank()) return
        if (!isReady) {
            pendingUtterance = text to language
            return
        }
        runCatching {
            audioController.requestVoiceAudioFocus()
            val engine = tts ?: return
            val targetLocale = language.toLocale()
            val langResult = engine.setLanguage(targetLocale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                langResult == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                // Gracefully fall back to Indian English or default locale when regional pack isn't installed
                val fallback = engine.setLanguage(Locale.forLanguageTag("en-IN"))
                if (fallback == TextToSpeech.LANG_MISSING_DATA ||
                    fallback == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    engine.setLanguage(Locale.US)
                }
            }
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bv_${UUID.randomUUID()}")
        }
    }

    override fun stop() {
        runCatching { tts?.stop() }
        audioController.abandonVoiceAudioFocus()
    }

    override fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isReady = false
        }
        audioController.abandonVoiceAudioFocus()
    }
}

class FakeVoiceSpeaker : VoiceSpeaker {
    val spokenHistory = mutableListOf<Pair<String, SupportedLanguage>>()
    var stopCount = 0
        private set

    override fun speak(text: String, language: SupportedLanguage) {
        spokenHistory += text to language
    }

    override fun stop() {
        stopCount++
    }

    override fun shutdown() = Unit
}
