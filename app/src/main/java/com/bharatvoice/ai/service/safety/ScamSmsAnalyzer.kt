package com.bharatvoice.ai.service.safety

import com.bharatvoice.ai.domain.model.RiskIndicator
import com.bharatvoice.ai.domain.model.RiskLevel
import com.bharatvoice.ai.domain.model.ScamAnalysisResult
import com.bharatvoice.ai.domain.model.SmsPreview

/**
 * Deterministic local SMS scam risk analyzer.
 * Distinguishes risk indicators from verified facts and does not classify every bank SMS as fraud.
 * Never opens URLs, never collects OTPs, and never stores banking credentials.
 */
class ScamSmsAnalyzer {

    companion object {
        val DEMO_SCAM_SMS = SmsPreview(
            sender = "VM-SBIKYC",
            body = "URGENT: Your SBI account will be blocked today. Update PAN KYC at bit.ly/sbi-kyc99 and share OTP.",
            receivedTime = "Just now • Demo SMS",
            isSimulated = true
        )

        val DEMO_SAFE_BANK_SMS = SmsPreview(
            sender = "AD-SBIINB",
            body = "Your SBI A/c XX4821 is debited by INR 450.00 at Apollo Pharmacy on 27-Nov. Avl Bal: INR 18,420.50.",
            receivedTime = "Yesterday • Demo SMS",
            isSimulated = true
        )
    }

    private val urgencyPatterns = listOf(
        "urgent", "blocked today", "will be blocked", "account suspended",
        "suspended today", "immediately", "within 24 hours", "deactivate", "turant band"
    )

    private val shortenedUrlRegex = Regex(
        """\b(bit\.ly|tinyurl\.com|t\.co|goo\.gl|rb\.gy|cutt\.ly|is\.gd|shorturl\.at)/\S*""",
        RegexOption.IGNORE_CASE
    )

    private val genericUrlRegex = Regex(
        """(https?://\S+|www\.\S+)""",
        RegexOption.IGNORE_CASE
    )

    private val otpCredentialPatterns = listOf(
        "share otp", "send otp", "tell otp", "enter otp", "otp",
        "cvv", "atm pin", "mpin", "upi pin", "password"
    )

    private val kycPhishingPatterns = listOf(
        "update pan", "pan kyc", "update kyc", "kyc expired", "verify kyc"
    )

    fun analyze(sms: SmsPreview): ScamAnalysisResult {
        val text = sms.body.lowercase()
        val indicators = mutableListOf<RiskIndicator>()

        // Indicator 1: Urgent threat / account suspension pressure
        if (urgencyPatterns.any { text.contains(it) }) {
            indicators += RiskIndicator(
                title = "Urgent Threat",
                explanation = "Claims your bank account will be blocked today to create panic and rush you."
            )
        }

        // Indicator 2: Suspicious shortened or unfamiliar link
        val shortMatch = shortenedUrlRegex.find(sms.body)
        if (shortMatch != null) {
            indicators += RiskIndicator(
                title = "Suspicious Shortened Link",
                explanation = "Uses an unfamiliar shortened URL (${shortMatch.value}) instead of an official bank app."
            )
        } else if (genericUrlRegex.containsMatchIn(sms.body) && kycPhishingPatterns.any { text.contains(it) }) {
            indicators += RiskIndicator(
                title = "Suspicious KYC Link",
                explanation = "Asks you to open a link to update KYC or PAN details outside your bank branch."
            )
        }

        // Indicator 3: Request for OTP or sensitive credentials
        val asksSensitiveInfo = otpCredentialPatterns.any { text.contains(it) } &&
            !text.contains("do not share otp") &&
            !text.contains("never share otp")
        if (asksSensitiveInfo) {
            indicators += RiskIndicator(
                title = "OTP / Credential Request",
                explanation = "Requests sensitive authentication information (OTP/PIN), which real banks never ask you to share."
            )
        }

        return when {
            indicators.size >= 2 -> ScamAnalysisResult(
                sms = sms,
                riskLevel = RiskLevel.HIGH_RISK,
                headline = "Possible Scam Detected",
                summary = "Savdhan! Yeh possible bank scam hai. Is link par click mat karein aur apna OTP kisi ke saath share mat karein.",
                indicators = indicators,
                safetyNote = "Risk assessment based on local safety rules (not a verified bank confirmation). Call your bank's official number printed on your passbook if unsure."
            )

            indicators.size == 1 -> ScamAnalysisResult(
                sms = sms,
                riskLevel = RiskLevel.CAUTION,
                headline = "Use Caution With This Message",
                summary = "Is message mein ek savdhani ka sanket mila hai. Kisi bhi link par click karne se pehle bank se confirm karein.",
                indicators = indicators,
                safetyNote = "One risk indicator was noticed. Real banks never ask you to share an OTP or PIN."
            )

            else -> ScamAnalysisResult(
                sms = sms,
                riskLevel = RiskLevel.NO_IMMEDIATE_INDICATORS,
                headline = "No Scam Indicators Detected",
                summary = "Is bank message mein tatkal scam sanket nahi mile. Phir bhi apna OTP ya PIN kabhi share mat karein.",
                indicators = emptyList(),
                safetyNote = "No common phishing patterns (urgent block threats, shortened links, or OTP sharing requests) were found in this text."
            )
        }
    }
}
