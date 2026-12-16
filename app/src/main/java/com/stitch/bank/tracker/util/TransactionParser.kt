package com.stitch.bank.tracker.util

import java.util.Locale

object TransactionParser {

    private val dateTimeRegex = Regex(
        "(?:في|بتاريخ|on)\\s*:?\\s*\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}(?:\\s+\\d{1,2}:\\d{2})?",
        RegexOption.IGNORE_CASE
    )

    private val transactionDateRegex = Regex(
        "\\b\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}\\b"
    )

    private val currencyAmountRegex = Regex(
        "(?:(\\d+(?:[.,]\\d+)?)\\s*(?:SAR|AED|USD|EGP|KWD|QAR|BHD|ريال|ر\\.س|درهم|دينار)|(?:SAR|AED|USD|EGP|KWD|QAR|BHD|ريال|ر\\.س|درهم|دينار)\\s*(\\d+(?:[.,]\\d+)?))",
        RegexOption.IGNORE_CASE
    )
    // Only explicit transaction wording is accepted. Generic words such as "مبلغ",
    // "تحويل" or "سحب" are deliberately insufficient because they occur in advertisements.
    private val completedTransactionPatterns = listOf(
        Regex("حوال\\s*(?:ة|ه)\\s*(?:وارد(?:ة|ه)|صادر(?:ة|ه)|داخلية|داخليه|محلية|محليه|دولية|دوليه)", RegexOption.IGNORE_CASE),
        Regex("شراء(?:\\s*[-ـ]?\\s*(?:محلي|محلية|دولي|دولية|عبر|الكتروني|إلكتروني|pos))?", RegexOption.IGNORE_CASE),
        Regex("سحب\\s*(?:صراف\\s*آلي|نقدي)", RegexOption.IGNORE_CASE),
        Regex("إيداع\\s*(?:نقدي|راتب)?|ايداع\\s*(?:نقدي|راتب)?", RegexOption.IGNORE_CASE),
        Regex("(?:تم\\s*(?:تنفيذ|إتمام)|عملية)\\s*(?:ال)?(?:شراء|السحب|سحب|التحويل|تحويل)", RegexOption.IGNORE_CASE),
        Regex("(?:تم\\s*خصم|خصم\\s*من\\s*حساب)", RegexOption.IGNORE_CASE),
        Regex("\\b(?:purchase|withdrawal|cash withdrawal|deposit|incoming transfer|outgoing transfer|pos purchase|card purchase)\\b", RegexOption.IGNORE_CASE)
    )

    private val promotionalPatterns = listOf(
        Regex("ادخل\\s+(?:في\\s+)?السحب", RegexOption.IGNORE_CASE),
        Regex("(?:اربح|اربحوا|فرصة\\s+للفوز|شارك\\s+واربح)", RegexOption.IGNORE_CASE),
        Regex("(?:عرض\\s+خاص|خصم\\s+يصل\\s+إلى|لفترة\\s+محدودة)", RegexOption.IGNORE_CASE)
    )

    private val incomeKeywords = listOf(
        "واردة", "وارده", "إيداع", "ايداع", "استرداد", "ارتجاع",
        "راتب", "credit", "refund", "deposit", "incoming"
    )

    private val excludeKeywords = listOf(
        "رمز التفعيل", "رمز التحقق", "otp", "الرقم السري",
        "http", "invoice", ".xml", "zatca", "tax"
    )

    /** Known Saudi/Gulf bank sender IDs mapped to a friendly display name. Extend as needed. */
    private val knownBankSenders = mapOf(
        "alrajhibank" to "مصرف الراجحي",
        "alrajhi" to "مصرف الراجحي",
        "snb" to "البنك الأهلي",
        "ahli" to "البنك الأهلي",
        "riyadbank" to "بنك الرياض",
        "alinma" to "مصرف الإنماء",
        "anb" to "البنك العربي الوطني",
        "samba" to "بنك سامبا",
        "sabb" to "بنك ساب",
        "bsf" to "البنك السعودي الفرنسي",
        "stcpay" to "STC Pay"
    )

    fun isBankMessage(body: String): Boolean {
        val normalized = body.lowercase(Locale.ROOT)

        if (excludeKeywords.any { normalized.contains(it) }) return false
        if (promotionalPatterns.any { it.containsMatchIn(normalized) }) return false

        // A currency-denominated amount and a specific transaction phrase are both required.
        // A date alone, a generic amount, or an isolated word like "السحب" is not enough.
        val hasAmount = currencyAmountRegex.containsMatchIn(body)
        val hasDate = transactionDateRegex.containsMatchIn(body)
        val hasCompletedTransactionWording =
            completedTransactionPatterns.any { it.containsMatchIn(normalized) }

        return hasAmount && hasDate && hasCompletedTransactionWording
    }

    fun extractAmount(body: String): Double {
        val amountLabelRegex = Regex(
            "مبلغ\\s*:?\\s*(?:SAR|ريال)?\\s*(\\d+(?:[.,]\\d+)?)\\s*(?:SAR|ريال)?",
            RegexOption.IGNORE_CASE
        )
        amountLabelRegex.find(body)?.let {
            it.groupValues[1].replace(",", "").toDoubleOrNull()?.let { v -> return v }
        }

        val baaRegex = Regex("بـ\\s*(\\d+(?:[.,]\\d+)?)\\s*(?:SAR|ريال)", RegexOption.IGNORE_CASE)
        baaRegex.find(body)?.let {
            it.groupValues[1].replace(",", "").toDoubleOrNull()?.let { v -> return v }
        }

        currencyAmountRegex.find(body)?.let { match ->
            match.groupValues.drop(1).firstOrNull { it.isNotBlank() }
                ?.replace(",", "")?.toDoubleOrNull()?.let { v -> return v }
        }

        return 0.0
    }

    fun isIncome(body: String): Boolean {
        val normalized = body.lowercase(Locale.ROOT)

        // Outgoing card purchases, ATM withdrawals and outgoing transfers take precedence.
        val outgoingPatterns = listOf(
            "حوالة صادرة", "حواله صادره", "شراء", "سحب صراف", "سحب نقدي",
            "خصم من حساب", "outgoing transfer", "withdrawal", "purchase"
        )
        if (outgoingPatterns.any { normalized.contains(it) }) return false

        val incomingPatterns = listOf(
            "حوالة واردة", "حواله وارده", "إيداع", "ايداع",
            "راتب", "استرداد", "ارتجاع", "incoming transfer", "refund", "deposit", "credit"
        )
        return incomingPatterns.any { normalized.contains(it) }
    }

    /** Best-effort extraction of the merchant/counterparty name from common bank SMS templates. */
    fun extractMerchant(body: String): String? {
        val patterns = listOf(
            Regex("لدى\\s+([^\\n,.;]{2,40})"),
            Regex("في\\s+متجر\\s+([^\\n,.;]{2,40})"),
            Regex("at\\s+([^\\n,.;]{2,40})", RegexOption.IGNORE_CASE),
            Regex("من\\s+([^\\n,.;]{2,40})")
        )
        for (pattern in patterns) {
            pattern.find(body)?.let { match ->
                val candidate = match.groupValues[1].trim()
                if (candidate.isNotEmpty()) return candidate.take(40)
            }
        }
        return null
    }

    /** Best-effort extraction of the post-transaction available balance, if present. */
    fun extractBalanceAfter(body: String): Double? {
        val patterns = listOf(
            Regex("الرصيد\\s*(?:المتبقي|الحالي|المتاح)?\\s*:?\\s*(\\d+(?:[.,]\\d+)?)", RegexOption.IGNORE_CASE),
            Regex("available\\s*balance\\s*:?\\s*(\\d+(?:[.,]\\d+)?)", RegexOption.IGNORE_CASE)
        )
        for (pattern in patterns) {
            pattern.find(body)?.let {
                it.groupValues[1].replace(",", "").toDoubleOrNull()?.let { v -> return v }
            }
        }
        return null
    }

    /** Maps a raw SMS sender id to a friendly bank name when recognized, else returns it unchanged. */
    fun resolveBankName(sender: String): String {
        val key = sender.lowercase(Locale.ROOT).replace(Regex("[^a-z]"), "")
        return knownBankSenders.entries.firstOrNull { key.contains(it.key) }?.value ?: sender
    }

    /** Suggests a default category name (matching [DefaultCategories]) based on message content. */
    fun suggestCategoryName(body: String, isIncome: Boolean): String {
        if (isIncome) {
            val normalized = body.lowercase(Locale.ROOT)
            if (normalized.contains("راتب")) return "راتب ودخل"
            if (normalized.contains("حوال") || normalized.contains("تحويل")) return "تحويلات"
            return "راتب ودخل"
        }

        val normalized = body.lowercase(Locale.ROOT)
        return when {
            listOf("سوبر", "بقال", "ماركت", "تموينات").any { normalized.contains(it) } -> "بقالة وسوبر ماركت"
            listOf("مطعم", "كافي", "قهوة", "restaurant", "cafe").any { normalized.contains(it) } -> "مطاعم وكافيهات"
            listOf("فاتورة", "كهرباء", "اتصالات", "stc", "مياه", "اشتراك").any { normalized.contains(it) } -> "فواتير وخدمات"
            listOf("بنزين", "وقود", "محطة", "نقل", "اوبر", "كريم", "uber", "careem").any { normalized.contains(it) } -> "نقل ووقود"
            listOf("صيدلية", "مستشفى", "عيادة", "طبي").any { normalized.contains(it) } -> "صحة وصيدلية"
            listOf("حوال", "تحويل").any { normalized.contains(it) } -> "تحويلات"
            else -> "أخرى"
        }
    }
}
