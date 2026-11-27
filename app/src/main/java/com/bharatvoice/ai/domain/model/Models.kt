package com.bharatvoice.ai.domain.model

import com.bharatvoice.ai.core.common.SupportedLanguage

data class Contact(
    val id: String,
    val name: String,
    val relation: String,
    val phoneMasked: String,
    val initials: String,
    val rawPhoneNumber: String = "",
    val isRealDeviceContact: Boolean = false
)

data class SimulatedMessage(
    val id: String,
    val recipient: Contact,
    val body: String,
    val timestampMillis: Long,
    val isSimulated: Boolean = true
)

enum class SenderRole {
    USER,
    ASSISTANT,
    SYSTEM
}

data class ConversationEntry(
    val id: String,
    val role: SenderRole,
    val text: String,
    val normalizedText: String? = null,
    val timestampLabel: String
)

enum class VoiceIntent {
    OPEN_APP,
    SEND_MESSAGE,
    SELECT_CONTACT,
    COMPOSE_MESSAGE,
    CONFIRM_ACTION,
    CANCEL_ACTION,
    CHECK_SMS,
    ANALYSE_CALL,
    CHANGE_LANGUAGE,
    HELP,
    UNKNOWN
}

data class IntentEntities(
    val application: String? = null,
    val contactQuery: String? = null,
    val contactIndex: Int? = null,
    val messageText: String? = null,
    val targetLanguage: SupportedLanguage? = null
)

data class IntentResult(
    val intent: VoiceIntent,
    val normalizedTranscript: String,
    val entities: IntentEntities = IntentEntities()
)

enum class RiskLevel {
    HIGH_RISK,
    CAUTION,
    NO_IMMEDIATE_INDICATORS
}

data class RiskIndicator(
    val title: String,
    val explanation: String
)

data class SmsPreview(
    val id: String = "",
    val sender: String,
    val body: String,
    val receivedTime: String,
    val isSimulated: Boolean = true
)

data class ScamAnalysisResult(
    val sms: SmsPreview,
    val riskLevel: RiskLevel,
    val headline: String,
    val summary: String,
    val indicators: List<RiskIndicator>,
    val safetyNote: String
) {
    val isSafe: Boolean
        get() = riskLevel == RiskLevel.NO_IMMEDIATE_INDICATORS

    val safetyBadgeText: String
        get() = when (riskLevel) {
            RiskLevel.HIGH_RISK -> "UNSAFE • SCAM"
            RiskLevel.CAUTION -> "UNSAFE • CAUTION"
            RiskLevel.NO_IMMEDIATE_INDICATORS -> "SAFE"
        }
}

enum class CallScenarioType {
    FAKE_CBI_SCAM,
    SAFE_CLINIC_REMINDER
}

enum class CallDialoguePhase {
    CALLER_SPEAKING,
    APP_VERDICT_SPEAKING,
    VERDICT_READY
}

data class CallAnalysisResult(
    val scenarioType: CallScenarioType = CallScenarioType.FAKE_CBI_SCAM,
    val callerDisplay: String,
    val transcript: String,
    val riskLevel: RiskLevel,
    val headline: String,
    val explanations: List<RiskIndicator>,
    val advisory: String
) {
    val isSafe: Boolean
        get() = riskLevel == RiskLevel.NO_IMMEDIATE_INDICATORS

    val safetyBadgeText: String
        get() = if (isSafe) "SAFE CALL ✅" else "UNSAFE • FRAUD CALL 🚨"
}
