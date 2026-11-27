package com.bharatvoice.ai.service.intent

/**
 * Normalizes regional Indian pronunciations, Bengali-influenced Hindi, Indian English
 * spellings, slow-speech repetitions, and common phonetic variations before intent recognition.
 */
class TranscriptNormalizer {

    private val phraseReplacements = listOf(
        Regex("\\bwhats\\s*app\\b", RegexOption.IGNORE_CASE) to "whatsapp",
        Regex("\\bwats\\s*ap\\b", RegexOption.IGNORE_CASE) to "whatsapp",
        Regex("\\bwhatsap\\b", RegexOption.IGNORE_CASE) to "whatsapp",
        Regex("\\bwatsap\\b", RegexOption.IGNORE_CASE) to "whatsapp",
        Regex("\\bbhatsap\\b", RegexOption.IGNORE_CASE) to "whatsapp",
        Regex("\\bvatsap\\b", RegexOption.IGNORE_CASE) to "whatsapp",
        Regex("\\bwhatsup\\b", RegexOption.IGNORE_CASE) to "whatsapp",
        Regex("\\bव्हाट्सएप\\b") to "whatsapp",
        Regex("\\bव्हाट्सऐप\\b") to "whatsapp",
        Regex("\\bmesaj\\b", RegexOption.IGNORE_CASE) to "message",
        Regex("\\bmesej\\b", RegexOption.IGNORE_CASE) to "message",
        Regex("\\bmassege\\b", RegexOption.IGNORE_CASE) to "message",
        Regex("\\bmassage\\b", RegexOption.IGNORE_CASE) to "message",
        Regex("\\bsandesh\\b", RegexOption.IGNORE_CASE) to "message",
        Regex("\\bमैसेज\\b") to "message",
        Regex("\\bसंदेश\\b") to "message",
        Regex("\\bbaink\\b", RegexOption.IGNORE_CASE) to "bank",
        Regex("\\bbyank\\b", RegexOption.IGNORE_CASE) to "bank",
        Regex("\\bबैंक\\b") to "bank",
        Regex("\\bdawa\\b", RegexOption.IGNORE_CASE) to "dawai",
        Regex("\\bdava\\b", RegexOption.IGNORE_CASE) to "dawai",
        Regex("\\bdavai\\b", RegexOption.IGNORE_CASE) to "dawai",
        Regex("\\bदवा\\b") to "dawai",
        Regex("\\bदवाई\\b") to "dawai",
        Regex("\\brames\\b", RegexOption.IGNORE_CASE) to "ramesh",
        Regex("\\bरमेश\\b") to "ramesh",
        Regex("\\bbengali\\b", RegexOption.IGNORE_CASE) to "bangla",
        Regex("\\bबांग्ला\\b") to "bangla",
        Regex("\\bबंगाली\\b") to "bangla",
        Regex("\\bहिंदी\\b") to "hindi",
        Regex("\\bहिन्दी\\b") to "hindi",
        Regex("\\bतमिल\\b") to "tamil",
        Regex("\\bमराठी\\b") to "marathi",
        Regex("\\bo\\s*t\\s*p\\b", RegexOption.IGNORE_CASE) to "otp",
        Regex("\\bओटीपी\\b") to "otp",
        Regex("\\bखोलो\\b") to "kholo",
        Regex("\\bभेजो\\b") to "bhejo",
        Regex("\\bरुको\\b") to "ruko",
        Regex("\\bबंद\\s+करो\\b") to "band karo",
        Regex("\\bमत\\s+करो\\b") to "mat karo",
        Regex("\\bमदद\\b") to "madad",
        Regex("\\bहाँ\\b") to "haan",
        Regex("\\bनहीं\\b") to "nahi",
        Regex("\\bपहले\\s+वाले\\b") to "pehle wale",
        Regex("\\bदूसरे\\s+वाले\\b") to "doosre wale"
    )

    fun normalize(rawTranscript: String): String {
        var result = rawTranscript
            .trim()
            .replace(Regex("[।,!?.;:]+"), " ")
            .replace(Regex("\\s+"), " ")
            .lowercase()

        // Collapse accidental stuttered/repeated consecutive words from slow speech
        result = result.replace(Regex("\\b(\\w+)(\\s+\\1)+\\b"), "$1")

        for ((pattern, replacement) in phraseReplacements) {
            result = pattern.replace(result, replacement)
        }

        return result.replace(Regex("\\s+"), " ").trim()
    }
}
