package com.bharatvoice.ai.service.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.bharatvoice.ai.core.common.MicErrorReason
import com.bharatvoice.ai.core.common.SupportedLanguage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Native Android SpeechRecognizer provider configured with generous pause tolerances
 * for senior citizens and regional Indian language tags.
 */
class AndroidSpeechRecognitionProvider(
    private val context: Context
) : SpeechRecognitionProvider {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    private val _events = MutableSharedFlow<SpeechEvent>(extraBufferCapacity = 16)
    override val events: SharedFlow<SpeechEvent> = _events.asSharedFlow()

    override fun isAvailable(): Boolean {
        return runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)
    }

    override fun startListening(language: SupportedLanguage) {
        if (!isAvailable()) {
            _events.tryEmit(
                SpeechEvent.Error(
                    reason = MicErrorReason.SERVICE_UNAVAILABLE,
                    detail = "Speech recognition service is not available on this device."
                )
            )
            return
        }

        mainHandler.post {
            runCatching {
                ensureRecognizer()
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.bcp47Tag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.bcp47Tag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                    // Allow slow speech and longer pauses for senior users
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2600L)
                    putExtra(
                        RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,
                        2200L
                    )
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500L)
                }
                recognizer?.startListening(intent)
            }.onFailure {
                _events.tryEmit(
                    SpeechEvent.Error(
                        reason = MicErrorReason.SERVICE_UNAVAILABLE,
                        detail = "Could not start voice recognition."
                    )
                )
            }
        }
    }

    override fun stopListening() {
        mainHandler.post { runCatching { recognizer?.stopListening() } }
    }

    override fun cancel() {
        mainHandler.post { runCatching { recognizer?.cancel() } }
    }

    override fun destroy() {
        mainHandler.post {
            runCatching {
                recognizer?.destroy()
                recognizer = null
            }
        }
    }

    private fun ensureRecognizer() {
        if (recognizer != null) return
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _events.tryEmit(SpeechEvent.ReadyForSpeech)
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                    if (!partial.isNullOrEmpty()) {
                        _events.tryEmit(SpeechEvent.PartialResult(partial))
                    }
                }

                override fun onResults(results: Bundle?) {
                    val text = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()

                    if (text.isEmpty()) {
                        _events.tryEmit(
                            SpeechEvent.Error(
                                reason = MicErrorReason.EMPTY_TRANSCRIPT,
                                detail = "No speech was heard."
                            )
                        )
                        return
                    }

                    // Preserve real provider confidence if present; never fabricate a score.
                    val rawScores = results?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
                    val score = rawScores?.firstOrNull()?.takeIf { it in 0.0f..1.0f }

                    _events.tryEmit(SpeechEvent.FinalResult(text = text, confidence = score))
                }

                override fun onError(error: Int) {
                    val (reason, msg) = when (error) {
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            MicErrorReason.PERMISSION_DENIED to "Microphone permission is required."

                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                            MicErrorReason.TIMEOUT to "Listening timed out. Please tap the mic and speak again."

                        SpeechRecognizer.ERROR_NO_MATCH ->
                            MicErrorReason.EMPTY_TRANSCRIPT to "Could not recognize clear speech. Please try again."

                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            MicErrorReason.NETWORK_FAILURE to "Speech service had a network hiccup. You can type or tap a command below."

                        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                            MicErrorReason.UNSUPPORTED_LANGUAGE to "Selected voice language pack is unavailable on device."

                        else ->
                            MicErrorReason.UNKNOWN_ERROR to "Voice input paused. Please try again or use text input."
                    }
                    _events.tryEmit(SpeechEvent.Error(reason = reason, detail = msg))
                }
            })
        }
    }
}
