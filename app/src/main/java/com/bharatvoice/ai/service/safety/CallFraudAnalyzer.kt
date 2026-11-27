package com.bharatvoice.ai.service.safety

import com.bharatvoice.ai.domain.model.CallAnalysisResult
import com.bharatvoice.ai.domain.model.RiskIndicator
import com.bharatvoice.ai.domain.model.RiskLevel

/**
 * Contextual local analyzer for the Simulated Call-Analysis Prototype.
 * Evaluates multiple corroborating risk dimensions rather than flagging a single isolated keyword.
 */
class CallFraudAnalyzer {

    companion object {
        const val DEMO_CALLER_DISPLAY = "+91 140-882-0911 (Simulated Caller)"
        const val DEMO_FRAUD_TRANSCRIPT =
            "Main CBI officer bol raha hoon... Aap digital arrest mein hain... Apna OTP batayein."
    }

    private val authorityPatterns = listOf(
        "cbi officer", "cbi se", "police officer", "cyber crime", "enforcement directorate",
        "customs officer", "trai officer", "supreme court", "rbi officer", "income tax officer"
    )

    private val digitalArrestPatterns = listOf(
        "digital arrest", "warrant", "arrest warrant", "jail", "case darj",
        "fir registered", "money laundering", "drugs parcel", "aadhaar blocked"
    )

    private val coercionPatterns = listOf(
        "kisi ko mat batana", "don't tell anyone", "do not disconnect", "call mat kaatna",
        "stay on video", "immediately transfer", "turant bhejo", "freeze your account"
    )

    private val otpPatterns = listOf(
        "otp", "o t p", "verification code", "one time password"
    )

    private val bankingCredentialPatterns = listOf(
        "account number", "cvv", "atm pin", "upi pin", "bank password",
        "transfer money", "safe account", "rbi verification account"
    )

    fun analyze(
        transcript: String,
        callerDisplay: String = DEMO_CALLER_DISPLAY
    ): CallAnalysisResult {
        val text = transcript.lowercase()
        val explanations = mutableListOf<RiskIndicator>()

        val hasAuthority = authorityPatterns.any { text.contains(it) }
        val hasDigitalArrest = digitalArrestPatterns.any { text.contains(it) }
        val hasCoercion = coercionPatterns.any { text.contains(it) }
        val hasOtp = otpPatterns.any { text.contains(it) }
        val hasBankingRequest = bankingCredentialPatterns.any { text.contains(it) }

        if (hasAuthority) {
            explanations += RiskIndicator(
                title = "Possible Government Official Impersonation",
                explanation = "Caller claims to be a CBI, police, or government officer to demand compliance."
            )
        }

        if (hasDigitalArrest || hasCoercion) {
            explanations += RiskIndicator(
                title = "Digital Arrest Intimidation",
                explanation = "Uses fear tactics like 'digital arrest' or legal threats. Indian law has no such thing as a phone or video digital arrest."
            )
        }

        if (hasOtp || hasBankingRequest) {
            explanations += RiskIndicator(
                title = "Sensitive OTP Request",
                explanation = "Asks for your OTP or banking details during the call. Genuine officials never ask for OTPs or money transfers."
            )
        }

        // Context rule: Do NOT flag a call as high-risk fraud from a single isolated keyword alone.
        // Require at least 2 distinct corroborating fraud dimensions.
        return when {
            explanations.size >= 2 -> CallAnalysisResult(
                callerDisplay = callerDisplay,
                transcript = transcript,
                riskLevel = RiskLevel.HIGH_RISK,
                headline = "Potential Fraudulent Call",
                explanations = explanations,
                advisory = "Do not share OTP, Aadhaar, or bank details. End this demo call immediately and consult a family member."
            )

            explanations.size == 1 -> CallAnalysisResult(
                callerDisplay = callerDisplay,
                transcript = transcript,
                riskLevel = RiskLevel.CAUTION,
                headline = "Stay Alert on This Call",
                explanations = explanations,
                advisory = "One possible warning cue appeared, without multiple corroborating fraud signals. Never share OTP or PIN over a phone call."
            )

            else -> CallAnalysisResult(
                callerDisplay = callerDisplay,
                transcript = transcript,
                riskLevel = RiskLevel.NO_IMMEDIATE_INDICATORS,
                headline = "No Fraud Context Detected",
                explanations = emptyList(),
                advisory = "No impersonation, digital arrest coercion, or OTP request pattern was found in this simulated transcript."
            )
        }
    }
}
