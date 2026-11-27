package com.bharatvoice.ai.service.speech

import com.bharatvoice.ai.core.common.MicErrorReason
import com.bharatvoice.ai.core.common.SupportedLanguage
import kotlinx.coroutines.flow.SharedFlow

/**
 * Interchangeable speech-to-text contract.
 * Implementations can wrap Android SpeechRecognizer, a local mock engine, or a future SDK.
 */
sealed interface SpeechEvent {
    data object ReadyForSpeech : SpeechEvent
    data class PartialResult(val text: String) : SpeechEvent

    /**
     * [confidence] is nullable: providers MUST pass null when confidence scores are not exposed
     * instead of fabricating synthetic numbers.
     */
    data class FinalResult(
        val text: String,
        val confidence: Float?
    ) : SpeechEvent

    data class Error(
        val reason: MicErrorReason,
        val detail: String
    ) : SpeechEvent
}

interface SpeechRecognitionProvider {
    val events: SharedFlow<SpeechEvent>
    fun isAvailable(): Boolean
    fun startListening(language: SupportedLanguage)
    fun stopListening()
    fun cancel()
    fun destroy()
}
