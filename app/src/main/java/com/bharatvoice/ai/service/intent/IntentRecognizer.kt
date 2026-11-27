package com.bharatvoice.ai.service.intent

import com.bharatvoice.ai.core.common.SupportedLanguage
import com.bharatvoice.ai.core.common.VoiceInteractionState
import com.bharatvoice.ai.domain.model.IntentEntities
import com.bharatvoice.ai.domain.model.IntentResult
import com.bharatvoice.ai.domain.model.VoiceIntent

/**
 * Modular intent recognition contract.
 * Currently backed by local deterministic rules; can be swapped with a future classifier.
 */
interface IntentRecognizer {
    fun recognize(
        rawTranscript: String,
        currentState: VoiceInteractionState = VoiceInteractionState.Idle
    ): IntentResult
}

class RuleBasedIntentRecognizer(
    private val normalizer: TranscriptNormalizer = TranscriptNormalizer()
) : IntentRecognizer {

    private val cancelPatterns = listOf(
        "cancel", "ruko", "band karo", "mat karo", "radd", "nahi bhejna", "nahi radd",
        "batil", "rathu", "band kara", "stop", "abort", "chhodo", "rehne do"
    )

    private val confirmPatterns = listOf(
        "haan", "han", "ha bhej", "bhej do", "bhejein", "yes", "confirm", "theek hai bhejo",
        "pathao", "pathva", "anuppu", "send it", "ok send", "okay send", "kar do"
    )

    override fun recognize(
        rawTranscript: String,
        currentState: VoiceInteractionState
    ): IntentResult {
        val normalized = normalizer.normalize(rawTranscript)
        if (normalized.isEmpty()) {
            return IntentResult(VoiceIntent.UNKNOWN, normalized)
        }

        // 1. Cancellation always takes highest priority for safety
        if (matchesAny(normalized, cancelPatterns) ||
            (currentState is VoiceInteractionState.Confirmation &&
                (normalized == "no" || normalized == "nahi" || normalized == "na"))
        ) {
            return IntentResult(VoiceIntent.CANCEL_ACTION, normalized)
        }

        // 2. Language switching works from any state
        detectLanguageSwitch(normalized)?.let { lang ->
            return IntentResult(
                intent = VoiceIntent.CHANGE_LANGUAGE,
                normalizedTranscript = normalized,
                entities = IntentEntities(targetLanguage = lang)
            )
        }

        // 3. Context-sensitive workflow states
        when (currentState) {
            is VoiceInteractionState.Confirmation -> {
                if (matchesAny(normalized, confirmPatterns)) {
                    return IntentResult(VoiceIntent.CONFIRM_ACTION, normalized)
                }
            }

            is VoiceInteractionState.Clarification.ContactSelection -> {
                extractContactSelection(normalized)?.let { entities ->
                    return IntentResult(
                        intent = VoiceIntent.SELECT_CONTACT,
                        normalizedTranscript = normalized,
                        entities = entities
                    )
                }
            }

            is VoiceInteractionState.Clarification.MessageComposition -> {
                // Treat any non-cancel, non-scam, non-call utterance as the message body
                if (!isScamCheckQuery(normalized) && !isCallAnalysisQuery(normalized)) {
                    return IntentResult(
                        intent = VoiceIntent.COMPOSE_MESSAGE,
                        normalizedTranscript = normalized,
                        entities = IntentEntities(messageText = rawTranscript.trim())
                    )
                }
            }

            else -> Unit
        }

        // 4. Call fraud analysis intent
        if (isCallAnalysisQuery(normalized)) {
            return IntentResult(VoiceIntent.ANALYSE_CALL, normalized)
        }

        // 5. SMS Scam Shield intent
        if (isScamCheckQuery(normalized)) {
            return IntentResult(VoiceIntent.CHECK_SMS, normalized)
        }

        // 6. Send message / WhatsApp messaging intent
        if (isSendMessageQuery(normalized)) {
            val contact = extractContactQuery(normalized)
            val app = if (normalized.contains("whatsapp")) "WhatsApp" else "WhatsApp"
            return IntentResult(
                intent = VoiceIntent.SEND_MESSAGE,
                normalizedTranscript = normalized,
                entities = IntentEntities(
                    application = app,
                    contactQuery = contact
                )
            )
        }

        // 7. Open app intent
        if (normalized.contains("whatsapp") &&
            (normalized.contains("kholo") || normalized.contains("open") ||
                normalized.contains("chalu") || normalized.contains("ughada") ||
                normalized.contains("thira") || normalized == "whatsapp")
        ) {
            return IntentResult(
                intent = VoiceIntent.OPEN_APP,
                normalizedTranscript = normalized,
                entities = IntentEntities(application = "WhatsApp")
            )
        }

        // 8. Standalone contact selection (e.g. "pehle wale ko", "ramesh sharma")
        extractContactSelection(normalized)?.let { entities ->
            if (entities.contactIndex != null) {
                return IntentResult(
                    intent = VoiceIntent.SELECT_CONTACT,
                    normalizedTranscript = normalized,
                    entities = entities
                )
            }
        }

        // 9. Help intent
        if (normalized.contains("madad") || normalized.contains("help") ||
            normalized.contains("shahajjo") || normalized.contains("udhavi")
        ) {
            return IntentResult(VoiceIntent.HELP, normalized)
        }

        // 10. Standalone confirm
        if (matchesAny(normalized, confirmPatterns)) {
            return IntentResult(VoiceIntent.CONFIRM_ACTION, normalized)
        }

        return IntentResult(VoiceIntent.UNKNOWN, normalized)
    }

    private fun detectLanguageSwitch(normalized: String): SupportedLanguage? {
        val mentionsLanguageChange = normalized.contains("baat karo") ||
            normalized.contains("bol") ||
            normalized.contains("speak") ||
            normalized.contains("bhasha") ||
            normalized.contains("language") ||
            normalized.contains("change to") ||
            normalized.contains("mein") ||
            normalized.contains("madhye") ||
            normalized.contains("kotha")

        if (!mentionsLanguageChange) return null

        return when {
            normalized.contains("hinglish") -> SupportedLanguage.HINGLISH
            normalized.contains("hindi") -> SupportedLanguage.HINDI
            normalized.contains("bangla") -> SupportedLanguage.BENGALI
            normalized.contains("tamil") -> SupportedLanguage.TAMIL
            normalized.contains("marathi") -> SupportedLanguage.MARATHI
            else -> null
        }
    }

    private fun isScamCheckQuery(normalized: String): Boolean {
        val hasBankOrSms = normalized.contains("bank") ||
            normalized.contains("sms") ||
            normalized.contains("scam") ||
            normalized.contains("fraud") ||
            normalized.contains("kyc") ||
            normalized.contains("sbi") ||
            normalized.contains("link")
        val hasVerifyCue = normalized.contains("asli") ||
            normalized.contains("nakli") ||
            normalized.contains("fake") ||
            normalized.contains("real") ||
            normalized.contains("check") ||
            normalized.contains("jaanch") ||
            normalized.contains("safe") ||
            normalized.contains("scam") ||
            normalized.contains("fraud") ||
            normalized.contains("tapas")
        return hasBankOrSms && hasVerifyCue
    }

    private fun isCallAnalysisQuery(normalized: String): Boolean {
        return (normalized.contains("call") &&
            (normalized.contains("fake") || normalized.contains("fraud") ||
                normalized.contains("check") || normalized.contains("scam") ||
                normalized.contains("analyse") || normalized.contains("analyze") ||
                normalized.contains("cbi") || normalized.contains("police"))) ||
            normalized.contains("digital arrest")
    }

    private fun isSendMessageQuery(normalized: String): Boolean {
        val hasMessageWord = normalized.contains("message") ||
            normalized.contains("bhejo") ||
            normalized.contains("bhejna") ||
            normalized.contains("send") ||
            normalized.contains("pathao") ||
            normalized.contains("pathav") ||
            normalized.contains("anuppu")
        val hasTarget = normalized.contains("ramesh") ||
            normalized.contains("priya") ||
            normalized.contains("mehta") ||
            normalized.contains("whatsapp") ||
            normalized.contains(" ko ")
        return hasMessageWord && (hasTarget || normalized.contains("message"))
    }

    private fun extractContactQuery(normalized: String): String? {
        return when {
            normalized.contains("ramesh sharma") -> "ramesh sharma"
            normalized.contains("ramesh kumar") -> "ramesh kumar"
            normalized.contains("ramesh") -> "ramesh"
            normalized.contains("priya") -> "priya"
            normalized.contains("mehta") || normalized.contains("doctor") -> "mehta"
            else -> {
                val koMatch = Regex("(?:aur|to|ko)?\\s*([a-z]+)\\s+ko\\s+message").find(normalized)
                koMatch?.groupValues?.getOrNull(1)
            }
        }
    }

    private fun extractContactSelection(normalized: String): IntentEntities? {
        return when {
            normalized.contains("pehle") || normalized.contains("pehla") ||
                normalized.contains("first") || normalized.contains("prothom") ||
                normalized.contains("mudhal") || normalized.contains("pahila") ||
                normalized.contains("number 1") || normalized == "1" || normalized == "ek" ->
                IntentEntities(contactIndex = 0)

            normalized.contains("doosre") || normalized.contains("dusre") ||
                normalized.contains("doosra") || normalized.contains("second") ||
                normalized.contains("dwitiyo") || normalized.contains("irandam") ||
                normalized.contains("number 2") || normalized == "2" || normalized == "do" ->
                IntentEntities(contactIndex = 1)

            normalized.contains("sharma") -> IntentEntities(contactQuery = "ramesh sharma", contactIndex = 0)
            normalized.contains("kumar") -> IntentEntities(contactQuery = "ramesh kumar", contactIndex = 1)
            normalized.contains("priya") -> IntentEntities(contactQuery = "priya")
            normalized.contains("mehta") -> IntentEntities(contactQuery = "mehta")
            else -> null
        }
    }

    private fun matchesAny(text: String, keywords: List<String>): Boolean {
        return keywords.any { keyword ->
            Regex("(^|\\s)${Regex.escape(keyword)}(\\s|$)").containsMatchIn(text)
        }
    }
}
