package com.bharatvoice.ai.core.common

import com.bharatvoice.ai.domain.model.Contact

enum class MicErrorReason {
    PERMISSION_DENIED,
    SERVICE_UNAVAILABLE,
    TIMEOUT,
    EMPTY_TRANSCRIPT,
    NETWORK_FAILURE,
    UNSUPPORTED_LANGUAGE,
    UNKNOWN_ERROR
}

sealed interface VoiceInteractionState {
    data object Idle : VoiceInteractionState

    data class Listening(
        val partialTranscript: String = ""
    ) : VoiceInteractionState

    data class Processing(
        val transcript: String
    ) : VoiceInteractionState

    sealed interface Clarification : VoiceInteractionState {
        data class ContactSelection(
            val prompt: String,
            val candidates: List<Contact>,
            val pendingMessage: String? = null
        ) : Clarification

        data class MessageComposition(
            val selectedContact: Contact,
            val prompt: String
        ) : Clarification

        data class MisheardConfirmation(
            val recognizedText: String,
            val normalizedText: String,
            val confidence: Float?
        ) : Clarification
    }

    data class Confirmation(
        val recipient: Contact,
        val messageBody: String,
        val spokenPrompt: String
    ) : VoiceInteractionState

    data class Executing(
        val recipient: Contact,
        val messageBody: String
    ) : VoiceInteractionState

    data class Completed(
        val headline: String,
        val detail: String,
        val recipientName: String? = null,
        val messageBody: String? = null
    ) : VoiceInteractionState

    data class LowConfidence(
        val heardTranscript: String,
        val confidence: Float,
        val warningMessage: String
    ) : VoiceInteractionState

    data class MicrophoneError(
        val reason: MicErrorReason,
        val message: String
    ) : VoiceInteractionState

    data class Cancelled(
        val message: String
    ) : VoiceInteractionState
}
