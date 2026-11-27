package com.bharatvoice.ai.service.safety

import com.bharatvoice.ai.domain.model.CallAnalysisResult
import com.bharatvoice.ai.domain.model.CallScenarioType
import com.bharatvoice.ai.domain.model.RiskIndicator
import com.bharatvoice.ai.domain.model.RiskLevel

/**
 * Contextual local analyzer for the Simulated Call-Analysis Prototype.
 * Supports both UNSAFE (Fake CBI Digital Arrest Scam) and SAFE (Doctor Clinic Reminder) call demos.
 */
class CallFraudAnalyzer {

    companion object {
        const val DEMO_CALLER_DISPLAY = "+91 140-882-0911 (Unknown Caller)"
        const val DEMO_FRAUD_TRANSCRIPT =
            "Main CBI officer bol raha hoon... Aap digital arrest mein hain... Apna OTP batayein."

        const val DEMO_SAFE_CALLER_DISPLAY = "+91 99450 44450 (Apollo Clinic Desk)"
        const val DEMO_SAFE_TRANSCRIPT =
            "Namaste ji, main Apollo Clinic se bol raha hoon. Kal subah 10 baje Dr. Anil Mehta ke saath aapka routine checkup hai. Dhanyavaad."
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
        callerDisplay: String = DEMO_CALLER_DISPLAY,
        scenarioType: CallScenarioType = CallScenarioType.FAKE_CBI_SCAM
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

        return when {
            explanations.size >= 2 -> CallAnalysisResult(
                scenarioType = scenarioType,
                callerDisplay = callerDisplay,
                transcript = transcript,
                riskLevel = RiskLevel.HIGH_RISK,
                headline = "Potential Fraudulent Call",
                explanations = explanations,
                advisory = "UNSAFE CALL: Do not share OTP, Aadhaar, or bank details. End this call immediately."
            )

            explanations.size == 1 -> CallAnalysisResult(
                scenarioType = scenarioType,
                callerDisplay = callerDisplay,
                transcript = transcript,
                riskLevel = RiskLevel.CAUTION,
                headline = "Stay Alert on This Call",
                explanations = explanations,
                advisory = "CAUTION: One warning sign appeared. Never share OTP or PIN over a phone call."
            )

            else -> CallAnalysisResult(
                scenarioType = scenarioType,
                callerDisplay = callerDisplay,
                transcript = transcript,
                riskLevel = RiskLevel.NO_IMMEDIATE_INDICATORS,
                headline = "Safe Call (Surakshit Call)",
                explanations = emptyList(),
                advisory = "SAFE CALL: No authority impersonation, digital arrest threat, or OTP request was detected."
            )
        }
    }
}
