package com.bharatvoice.ai.service.speech

import com.bharatvoice.ai.core.common.MicErrorReason
import com.bharatvoice.ai.core.common.SupportedLanguage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Deterministic local speech provider for unit/UI testing and devices where Android
 * SpeechRecognizer is unavailable.
 */
class MockSpeechRecognitionProvider(
    private val available: Boolean = true
) : SpeechRecognitionProvider {

    private val _events = MutableSharedFlow<SpeechEvent>(extraBufferCapacity = 16)
    override val events: SharedFlow<SpeechEvent> = _events.asSharedFlow()

    var isListening: Boolean = false
        private set

    var lastLanguage: SupportedLanguage? = null
        private set

    override fun isAvailable(): Boolean = available

    override fun startListening(language: SupportedLanguage) {
        if (!available) {
            _events.tryEmit(
                SpeechEvent.Error(
                    reason = MicErrorReason.SERVICE_UNAVAILABLE,
                    detail = "Mock speech provider disabled."
                )
            )
            return
        }
        lastLanguage = language
        isListening = true
        _events.tryEmit(SpeechEvent.ReadyForSpeech)
    }

    override fun stopListening() {
        isListening = false
    }

    override fun cancel() {
        isListening = false
    }

    override fun destroy() {
        isListening = false
    }

    fun emitPartial(text: String) {
        _events.tryEmit(SpeechEvent.PartialResult(text))
    }

    fun emitFinal(text: String, confidence: Float? = null) {
        isListening = false
        _events.tryEmit(SpeechEvent.FinalResult(text = text, confidence = confidence))
    }

    fun emitError(reason: MicErrorReason, detail: String = "Simulated speech error") {
        isListening = false
        _events.tryEmit(SpeechEvent.Error(reason = reason, detail = detail))
    }
}
