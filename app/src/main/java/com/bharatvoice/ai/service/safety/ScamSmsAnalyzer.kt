package com.bharatvoice.ai.service.safety

import com.bharatvoice.ai.domain.model.RiskIndicator
import com.bharatvoice.ai.domain.model.RiskLevel
import com.bharatvoice.ai.domain.model.ScamAnalysisResult
import com.bharatvoice.ai.domain.model.SmsPreview

/**
 * Deterministic local SMS scam risk analyzer.
 * Analyzes single SMS messages and Today's full SMS inbox, marking each message as SAFE or UNSAFE.
 */
class ScamSmsAnalyzer {

    companion object {
        val DEMO_SCAM_SMS = SmsPreview(
            id = "sms_sbi_kyc_scam",
            sender = "VM-SBIKYC",
            body = "URGENT: Your SBI account will be blocked today. Update PAN KYC at bit.ly/sbi-kyc99 and share OTP.",
            receivedTime = "Today, 10:15 AM",
            isSimulated = true
        )

        val DEMO_SAFE_BANK_SMS = SmsPreview(
            id = "sms_sbi_debit_safe",
            sender = "AD-SBIINB",
            body = "Your SBI A/c XX4821 is debited by INR 450.00 at Apollo Pharmacy on 27-Nov. Avl Bal: INR 18,420.50.",
            receivedTime = "Today, 09:40 AM",
            isSimulated = true
        )

        val DEMO_LOTTERY_SCAM_SMS = SmsPreview(
            id = "sms_lottery_scam",
            sender = "JD-PRIZE9",
            body = "URGENT: You won INR 25,00,000 Lottery! Click tinyurl.com/claim-25lakh immediately and share OTP & UPI PIN.",
            receivedTime = "Today, 08:55 AM",
            isSimulated = true
        )

        val DEMO_SAFE_UTILITY_SMS = SmsPreview(
            id = "sms_electricity_safe",
            sender = "VM-BESCOM",
            body = "Thank you! Electricity Bill of INR 1,120 for Account 882104 has been received. Receipt No. B99412.",
            receivedTime = "Today, 08:10 AM",
            isSimulated = true
        )

        val DEMO_SAFE_CLINIC_SMS = SmsPreview(
            id = "sms_clinic_safe",
            sender = "AX-APCLIN",
            body = "Reminder: Your routine health checkup with Dr. Anil Mehta is confirmed for tomorrow at 10:30 AM.",
            receivedTime = "Today, 07:30 AM",
            isSimulated = true
        )

        val TODAYS_DEFAULT_SMS_LIST: List<SmsPreview> = listOf(
            DEMO_SCAM_SMS,
            DEMO_SAFE_BANK_SMS,
            DEMO_LOTTERY_SCAM_SMS,
            DEMO_SAFE_UTILITY_SMS,
            DEMO_SAFE_CLINIC_SMS
        )
    }

    private val urgencyPatterns = listOf(
        "urgent", "blocked today", "will be blocked", "account suspended",
        "suspended today", "immediately", "within 24 hours", "deactivate", "turant band", "you won"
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
        "update pan", "pan kyc", "update kyc", "kyc expired", "verify kyc", "lottery"
    )

    fun analyzeAll(messages: List<SmsPreview>): List<ScamAnalysisResult> =
        messages.map { analyze(it) }

    fun analyze(sms: SmsPreview): ScamAnalysisResult {
        val text = sms.body.lowercase()
        val indicators = mutableListOf<RiskIndicator>()

        // Indicator 1: Urgent threat / account suspension pressure
        if (urgencyPatterns.any { text.contains(it) }) {
            indicators += RiskIndicator(
                title = "Urgent Threat / Pressure",
                explanation = "Claims your account will be blocked today or creates urgency to make you panic."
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
                title = "Suspicious External Link",
                explanation = "Asks you to open a link to update KYC or claim money outside your bank."
            )
        }

        // Indicator 3: Request for OTP or sensitive credentials
        val asksSensitiveInfo = otpCredentialPatterns.any { text.contains(it) } &&
            !text.contains("do not share otp") &&
            !text.contains("never share otp")
        if (asksSensitiveInfo) {
            indicators += RiskIndicator(
                title = "OTP / PIN Request",
                explanation = "Requests sensitive authentication information (OTP/PIN), which real banks never ask you to share."
            )
        }

        return when {
            indicators.size >= 2 -> ScamAnalysisResult(
                sms = sms,
                riskLevel = RiskLevel.HIGH_RISK,
                headline = "Possible Scam Detected",
                summary = "Savdhan! Yeh SMS UNSAFE hai (Possible Bank Scam). Is link par click mat karein aur apna OTP kisi ke saath share mat karein.",
                indicators = indicators,
                safetyNote = "UNSAFE: Multiple phishing indicators detected. Do not click the link or share any OTP."
            )

            indicators.size == 1 -> ScamAnalysisResult(
                sms = sms,
                riskLevel = RiskLevel.CAUTION,
                headline = "Use Caution With This Message",
                summary = "Savdhan! Is SMS mein ek khatre ka sanket mila hai. Bina bank se puche kisi link par click na karein.",
                indicators = indicators,
                safetyNote = "CAUTION: One risk indicator was noticed. Real banks never ask you to share an OTP or PIN."
            )

            else -> ScamAnalysisResult(
                sms = sms,
                riskLevel = RiskLevel.NO_IMMEDIATE_INDICATORS,
                headline = "Safe Message (Surakshit)",
                summary = "Yeh SMS SAFE hai. Ismein koi nakli link, dhamki, ya OTP ki maang nahi hai.",
                indicators = emptyList(),
                safetyNote = "SAFE: No phishing links, urgent account-block threats, or OTP requests were found."
            )
        }
    }
}
