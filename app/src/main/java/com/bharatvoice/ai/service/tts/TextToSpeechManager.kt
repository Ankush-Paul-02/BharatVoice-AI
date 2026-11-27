package com.bharatvoice.ai.service.tts

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.bharatvoice.ai.core.audio.HapticAndAudioController
import com.bharatvoice.ai.core.common.SupportedLanguage
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

interface VoiceSpeaker {
    fun speak(text: String, language: SupportedLanguage)
    fun speakCallerThenAssistant(
        callerText: String,
        assistantVerdictText: String,
        language: SupportedLanguage,
        onCallerStarted: () -> Unit = {},
        onAssistantVerdictStarted: () -> Unit = {},
        onSequenceCompleted: () -> Unit = {}
    )
    fun stop()
    fun shutdown()
}

/**
 * Native Android TextToSpeech manager supporting two distinct voices:
 * 1. Simulated Caller Voice (from the other side of the phone) — deeper pitch (0.68f)
 * 2. BharatVoice AI Assistant Voice — clear, warm pitch (1.05f)
 */
class AndroidTextToSpeechManager(
    context: Context,
    private val audioController: HapticAndAudioController
) : VoiceSpeaker {

    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var pendingAction: (() -> Unit)? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val utteranceCallbacks = ConcurrentHashMap<String, () -> Unit>()

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isReady = true
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId != null) {
                                val callback = utteranceCallbacks.remove(utteranceId)
                                if (callback != null) {
                                    mainHandler.post { callback.invoke() }
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            if (utteranceId != null) {
                                val callback = utteranceCallbacks.remove(utteranceId)
                                if (callback != null) {
                                    mainHandler.post { callback.invoke() }
                                }
                            }
                        }
                    })
                    pendingAction?.let { action ->
                        pendingAction = null
                        action.invoke()
                    }
                }
            }
        }
    }

    private fun configureLocale(engine: TextToSpeech, language: SupportedLanguage) {
        val targetLocale = language.toLocale()
        val langResult = engine.setLanguage(targetLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA ||
            langResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            val fallback = engine.setLanguage(Locale.forLanguageTag("en-IN"))
            if (fallback == TextToSpeech.LANG_MISSING_DATA ||
                fallback == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                engine.setLanguage(Locale.US)
            }
        }
    }

    override fun speak(text: String, language: SupportedLanguage) {
        if (text.isBlank()) return
        if (!isReady) {
            pendingAction = { speak(text, language) }
            return
        }
        runCatching {
            mainHandler.removeCallbacksAndMessages(null)
            utteranceCallbacks.clear()
            audioController.requestVoiceAudioFocus()
            val engine = tts ?: return
            configureLocale(engine, language)
            engine.setPitch(1.05f)
            engine.setSpeechRate(0.90f)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bv_assistant_${UUID.randomUUID()}")
        }
    }

    override fun speakCallerThenAssistant(
        callerText: String,
        assistantVerdictText: String,
        language: SupportedLanguage,
        onCallerStarted: () -> Unit,
        onAssistantVerdictStarted: () -> Unit,
        onSequenceCompleted: () -> Unit
    ) {
        if (!isReady) {
            pendingAction = {
                speakCallerThenAssistant(
                    callerText = callerText,
                    assistantVerdictText = assistantVerdictText,
                    language = language,
                    onCallerStarted = onCallerStarted,
                    onAssistantVerdictStarted = onAssistantVerdictStarted,
                    onSequenceCompleted = onSequenceCompleted
                )
            }
            return
        }

        runCatching {
            mainHandler.removeCallbacksAndMessages(null)
            utteranceCallbacks.clear()
            audioController.requestVoiceAudioFocus()
            val engine = tts ?: return
            configureLocale(engine, language)

            val callerUtteranceId = "bv_caller_${UUID.randomUUID()}"
            val assistantUtteranceId = "bv_verdict_${UUID.randomUUID()}"
            var verdictTriggered = false

            val startAssistantVerdict = {
                if (!verdictTriggered) {
                    verdictTriggered = true
                    onAssistantVerdictStarted()
                    runCatching {
                        configureLocale(engine, language)
                        // Distinct BharatVoice AI assistant voice (clear, higher pitch)
                        engine.setPitch(1.08f)
                        engine.setSpeechRate(0.92f)
                        utteranceCallbacks[assistantUtteranceId] = {
                            onSequenceCompleted()
                        }
                        engine.speak(
                            assistantVerdictText,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            assistantUtteranceId
                        )
                    }
                }
            }

            utteranceCallbacks[callerUtteranceId] = {
                mainHandler.postDelayed({ startAssistantVerdict() }, 450L)
            }

            // Fallback timer in case device TTS engine doesn't fire UtteranceProgressListener
            val estimatedCallerDurationMs = (callerText.length * 75L).coerceIn(3800L, 7500L)
            mainHandler.postDelayed({ startAssistantVerdict() }, estimatedCallerDurationMs)

            // Distinct Fake Caller Voice from the other side of the phone (deeper pitch)
            onCallerStarted()
            engine.setPitch(0.68f)
            engine.setSpeechRate(0.88f)
            engine.speak(callerText, TextToSpeech.QUEUE_FLUSH, null, callerUtteranceId)
        }
    }

    override fun stop() {
        mainHandler.removeCallbacksAndMessages(null)
        utteranceCallbacks.clear()
        runCatching { tts?.stop() }
        audioController.abandonVoiceAudioFocus()
    }

    override fun shutdown() {
        mainHandler.removeCallbacksAndMessages(null)
        utteranceCallbacks.clear()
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

    override fun speakCallerThenAssistant(
        callerText: String,
        assistantVerdictText: String,
        language: SupportedLanguage,
        onCallerStarted: () -> Unit,
        onAssistantVerdictStarted: () -> Unit,
        onSequenceCompleted: () -> Unit
    ) {
        onCallerStarted()
        spokenHistory += callerText to language
        onAssistantVerdictStarted()
        spokenHistory += assistantVerdictText to language
        onSequenceCompleted()
    }

    override fun stop() {
        stopCount++
    }

    override fun shutdown() = Unit
}
