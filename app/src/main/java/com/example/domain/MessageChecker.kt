package com.example.domain

import java.util.Locale

/**
 * Context-aware, local rule-based threat category classifier for messages.
 *
 * Identifies the primary threat type and optional secondary categories across
 * all 15 supported classifications without blindly flagging benign messages
 * that merely mention words like "OTP", "bank", "payment", or "urgent".
 * Never fabricates ML confidence percentages.
 */
object MessageChecker {

    const val MAX_INPUT_LENGTH = 5000

    private data class CategoryRule(
        val category: ThreatCategory,
        val indicatorLabel: String,
        val detail: String,
        val weight: Int,
        val status: CheckStatus = CheckStatus.FLAGGED,
        val regex: Regex
    )

    private val urlInTextRegex = Regex(
        """(https?://[^\s<>"{}|\\^`\[\]]+|www\.[^\s<>"{}|\\^`\[\]]+|\b(?:bit\.ly|tinyurl\.com|t\.co|rb\.gy|is\.gd|goo\.gl|cutt\.ly|shorturl\.at)/[^\s]+)""",
        RegexOption.IGNORE_CASE
    )

    // Contextual safety / benign transactional phrases that indicate the message
    // is warning the user or giving a normal notification rather than scamming them.
    private val safeOtpWarningRegex = Regex(
        """\b(?:do not|don't|never|please do not)\s+(?:share|disclose|forward|tell|give)\s+(?:your\s+|this\s+|the\s+)?(?:otp|pin|cvv|password|code|one[\s-]?time password)\b""",
        RegexOption.IGNORE_CASE
    )

    private val benignNotificationRegex = Regex(
        """\b(?:your order (?:has been|is) delivered|thank you for shopping|thanks for shopping|order confirmed|package delivered|appointment (?:is )?confirmed|meeting (?:at|around)|see you (?:at|soon|tomorrow)|happy birthday|good morning|invoice attached for your records|monthly statement is ready|credited to your account|payment of (?:₹|rs\.?|inr|\$)?\s?\d+.*received successfully|your otp (?:is|:)\s*\d{4,8})\b""",
        RegexOption.IGNORE_CASE
    )

    private val rules: List<CategoryRule> = listOf(
        // 1. OTP Theft (requires solicitation/capture intent, handled with benign guard!)
        CategoryRule(
            category = ThreatCategory.OTP_THEFT,
            indicatorLabel = "Request to share or enter confidential OTP",
            detail = "The message asks for a one-time password, PIN, CVV, or verification code. Legitimate providers never ask you to share these.",
            weight = 38,
            regex = Regex(
                """\b(?:share|send|tell|give|forward|provide|read(?: out)?|enter|verify(?:\s+\w+){0,3}\s+using|submit)\s+(?:your\s+|the\s+|this\s+)?(?:otp|one[\s-]?time password|upi[\s-]?pin|atm[\s-]?pin|mpin|cvv|verification code|security code|secret code)\b|\b(?:otp|verification code)\s+(?:to complete|required to|for verification|to cancel|to unlock|to receive)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 2. UPI Payment Scam
        CategoryRule(
            category = ThreatCategory.UPI_PAYMENT_SCAM,
            indicatorLabel = "Suspicious UPI or QR payment request",
            detail = "References UPI payment, collect requests, QR scans, or entering a PIN to receive money or refunds.",
            weight = 32,
            regex = Regex(
                """\b(?:upi\s*(?:pin|payment|id|request|refund|transfer)?|collect request|scan (?:the |this )?qr|qr code to receive|approve (?:the )?(?:payment|collect|upi) request|enter (?:your )?pin to receive|gpay|phonepe|paytm)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 3. Banking Scam
        CategoryRule(
            category = ThreatCategory.BANKING_SCAM,
            indicatorLabel = "Bank account threat or KYC warning",
            detail = "Warns of a blocked/suspended bank account or pushes for urgent bank/KYC verification.",
            weight = 28,
            regex = Regex(
                """\b(?:bank account|net[\s-]?banking|account (?:will be |is |has been )?(?:blocked|suspended|deactivated|frozen|locked|closed|on hold)|kyc (?:pending|expired|verification|update|suspended)|update (?:your )?kyc|debit card|credit card|card blocked|bank details|verify your (?:bank|account))\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 4. Lottery and Prize Scam
        CategoryRule(
            category = ThreatCategory.LOTTERY_PRIZE_SCAM,
            indicatorLabel = "Unexpected lottery, reward, or cash prize lure",
            detail = "Claims you won money, a lottery, or a prize to entice immediate clicks or advance fee payments.",
            weight = 36,
            regex = Regex(
                """\b(?:congratulations|congrats|you(?:'ve| have)? won|lucky winner|winner|lottery|jackpot|cash prize|lucky draw|free gift|gift card|claim (?:your |the )?(?:prize|reward|bonus|cash)|bumper prize|selected for a prize)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 5. Fake Job Scam
        CategoryRule(
            category = ThreatCategory.FAKE_JOB_SCAM,
            indicatorLabel = "Suspicious work-from-home or paid job offer",
            detail = "Advertises easy remote income, instant hiring, or requests fees for job offers/tasks.",
            weight = 36,
            regex = Regex(
                """\b(?:hiring|work[\s-]?from[\s-]?home|part[\s-]?time job|job offer|earn daily|daily income|no experience required|no interview|guaranteed income|simple online tasks?|like and earn|rate videos|review hotels|instant hiring|task scam)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 6. Financial Fraud (advance fees, deposits, processing charges)
        CategoryRule(
            category = ThreatCategory.FINANCIAL_FRAUD,
            indicatorLabel = "Advance payment or suspicious fee demand",
            detail = "Requests upfront processing fees, registration fees, deposits, or transfers before delivering a promised benefit.",
            weight = 30,
            regex = Regex(
                """\b(?:pay\s+(?:₹|rs\.?|inr|\$|£)?\s?\d[\d,]*|processing fees?|registration fees?|advance fees?|security deposit|gst fee|release fee|unlock fee|transfer (?:₹|rs\.?|inr|\$)?\s?\d[\d,]*|send money|wire transfer|claim refund|refund link)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 7. Investment Scam
        CategoryRule(
            category = ThreatCategory.INVESTMENT_SCAM,
            indicatorLabel = "Unrealistic or guaranteed investment return claim",
            detail = "Promises doubled money, daily profits, or risk-free returns — typical markers of investment and crypto scams.",
            weight = 35,
            regex = Regex(
                """\b(?:guaranteed returns?|double your money|risk[\s-]?free (?:profit|investment|returns?)|100%\s?profit|daily profit|vip trading|crypto giveaway|mining pool|insider tip|quick profit|invest\s+(?:₹|rs\.?|inr|\$)?\s?\d+)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 8. Identity Theft
        CategoryRule(
            category = ThreatCategory.IDENTITY_THEFT,
            indicatorLabel = "Request for sensitive identity documents",
            detail = "Solicits government IDs such as Aadhaar, PAN, passport, SSN, or personal birth/address details.",
            weight = 32,
            regex = Regex(
                """\b(?:aadhaar|pan card|pan number|ssn|social security number|passport (?:number|copy)|driver'?s? license|national id|confirm your identity|verify your identity|upload (?:your )?(?:id|document|selfie))\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 9. Fake Customer Support Scam
        CategoryRule(
            category = ThreatCategory.FAKE_CUSTOMER_SUPPORT,
            indicatorLabel = "Suspicious customer care or remote-access prompt",
            detail = "Imitates a helpdesk or urges installing remote-control apps like AnyDesk/TeamViewer or calling an unverified helpline.",
            weight = 32,
            regex = Regex(
                """\b(?:customer care|customer support|helpdesk|toll[\s-]?free|call (?:this |our )?(?:helpline|number) immediately|anydesk|teamviewer|quicksupport|rustdesk|screen[\s-]?shar(?:e|ing)|remote access|technical support)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 10. Impersonation Scam
        CategoryRule(
            category = ThreatCategory.IMPERSONATION_SCAM,
            indicatorLabel = "Generic authority or brand impersonation cue",
            detail = "Uses generic salutations or invokes police, tax, courier, or government entities to gain false trust.",
            weight = 22,
            status = CheckStatus.CAUTION,
            regex = Regex(
                """\b(?:dear customer|dear user|dear valued|official notice|customs department|fedex|dhl parcel|income tax|cyber police|arrest warrant|court notice|government subsidy|electricity department|power disconnected|sim (?:will be )?blocked)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 11. Phishing (verification via link / click here)
        CategoryRule(
            category = ThreatCategory.PHISHING,
            indicatorLabel = "Link-based verification or click bait",
            detail = "Directs the recipient to click a link or open a form to verify details, confirm an account, or claim access.",
            weight = 24,
            regex = Regex(
                """\b(?:click (?:this |the )?link|click here|tap here|open (?:this |the )?link|visit (?:this )?link|using this link|verify (?:your |the )?(?:details|account|bank|email|identity|card)|login here|sign in here|reset your password|download apk)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        // 12. Social Engineering (urgency & emotional manipulation)
        CategoryRule(
            category = ThreatCategory.SOCIAL_ENGINEERING,
            indicatorLabel = "Urgent pressure or fear-based language",
            detail = "Creates panic, tight deadlines, or secrecy to push the recipient to act before thinking carefully.",
            weight = 14,
            status = CheckStatus.CAUTION,
            regex = Regex(
                """\b(?:immediately|urgent|urgently|act now|right now|hurry|last chance|final notice|last warning|within \d+\s*(?:min|mins|minute|minutes|hr|hrs|hour|hours)|expires? today|limited time|don't delay|before midnight|keep this confidential|do not tell anyone)\b""",
                RegexOption.IGNORE_CASE
            )
        )
    )

    private val conversationalOrBriefTokens = Regex("""^[a-zA-Z0-9\s.,!?'"()-]{1,22}$""")

    fun analyze(rawMessage: String): MessageAnalysisResult {
        val cleaned = rawMessage.trim().take(MAX_INPUT_LENGTH)
        val hasSafeOtpWarning = safeOtpWarningRegex.containsMatchIn(cleaned)
        val hasBenignNotification = benignNotificationRegex.containsMatchIn(cleaned)

        val categoryScores = mutableMapOf<ThreatCategory, Int>()
        val indicators = mutableListOf<ThreatIndicator>()
        val highlights = mutableListOf<HighlightSpan>()

        val embeddedUrls = urlInTextRegex.findAll(cleaned).toList()
        val hasSuspiciousLink = embeddedUrls.isNotEmpty()
        var anyHighRiskUrl = false

        // Inspect embedded URLs locally (never visits them!)
        if (embeddedUrls.isNotEmpty()) {
            for (match in embeddedUrls) {
                val urlAnalysis = UrlChecker.analyze(match.value)
                if (urlAnalysis.primaryCategory.isThreat) {
                    anyHighRiskUrl = true
                }
                highlights.add(
                    HighlightSpan(
                        start = match.range.first,
                        end = match.range.last + 1,
                        category = ThreatCategory.MALICIOUS_LINK
                    )
                )
            }
            val linkWeight = if (anyHighRiskUrl) 30 else 16
            categoryScores[ThreatCategory.MALICIOUS_LINK] =
                (categoryScores[ThreatCategory.MALICIOUS_LINK] ?: 0) + linkWeight
            indicators.add(
                ThreatIndicator(
                    label = if (anyHighRiskUrl) "Suspicious embedded URL detected" else "Message contains an embedded link",
                    category = ThreatCategory.MALICIOUS_LINK.shortLabel,
                    detail = if (anyHighRiskUrl) {
                        "Local structural inspection flagged suspicious characteristics inside the embedded link."
                    } else {
                        "Contains a clickable link. Always verify the domain before opening unexpected links."
                    },
                    status = if (anyHighRiskUrl) CheckStatus.FLAGGED else CheckStatus.CAUTION
                )
            )
        }

        // Apply category rules with contextual awareness
        for (rule in rules) {
            val matches = rule.regex.findAll(cleaned).toList()
            if (matches.isEmpty()) continue

            // Guard against falsely flagging real security warnings like "Do not share your OTP"
            if (rule.category == ThreatCategory.OTP_THEFT && hasSafeOtpWarning) {
                continue
            }
            // Guard against falsely flagging benign transactional alerts (e.g., "Payment received", "Your order has been delivered")
            if (rule.category == ThreatCategory.UPI_PAYMENT_SCAM && hasBenignNotification && !cleaned.contains("share", true) && !cleaned.contains("pin", true) && !cleaned.contains("qr", true) && !cleaned.contains("collect", true)) {
                continue
            }

            // Avoid tagging legitimate isolated urgency ("Urgent: team meeting at 4 PM") as Social Engineering scam
            if (rule.category == ThreatCategory.SOCIAL_ENGINEERING && hasBenignNotification && embeddedUrls.isEmpty()) {
                continue
            }

            val uniquePhrases = matches.map { it.value.lowercase(Locale.ROOT) }.toSet()
            val bonus = (uniquePhrases.size - 1).coerceIn(0, 2) * 4
            categoryScores[rule.category] = (categoryScores[rule.category] ?: 0) + rule.weight + bonus

            val matchedSample = uniquePhrases.take(3).joinToString(", ") { "\"$it\"" }
            indicators.add(
                ThreatIndicator(
                    label = rule.indicatorLabel,
                    category = rule.category.shortLabel,
                    detail = "${rule.detail} Matched: $matchedSample.",
                    status = rule.status
                )
            )

            for (match in matches) {
                highlights.add(
                    HighlightSpan(
                        start = match.range.first,
                        end = match.range.last + 1,
                        category = rule.category
                    )
                )
            }
        }

        // Check for off-platform redirection (Telegram/WhatsApp) paired with job/investment cues
        if (Regex("""\b(telegram|whatsapp)\b""", RegexOption.IGNORE_CASE).containsMatchIn(cleaned) &&
            (categoryScores.containsKey(ThreatCategory.FAKE_JOB_SCAM) ||
                categoryScores.containsKey(ThreatCategory.INVESTMENT_SCAM))
        ) {
            categoryScores[ThreatCategory.SOCIAL_ENGINEERING] =
                (categoryScores[ThreatCategory.SOCIAL_ENGINEERING] ?: 0) + 12
            indicators.add(
                ThreatIndicator(
                    label = "Redirect to off-platform chat app",
                    category = ThreatCategory.SOCIAL_ENGINEERING.shortLabel,
                    detail = "Moving conversations to Telegram or WhatsApp helps scammers bypass official reporting and moderation.",
                    status = CheckStatus.CAUTION
                )
            )
        }

        // CONTEXTUAL PROMOTION LOGIC for accurate primary category selection!
        val hasPhishingCue = categoryScores.containsKey(ThreatCategory.PHISHING)
        val hasBanking = categoryScores.containsKey(ThreatCategory.BANKING_SCAM)
        val hasOtp = categoryScores.containsKey(ThreatCategory.OTP_THEFT)
        val hasUpi = categoryScores.containsKey(ThreatCategory.UPI_PAYMENT_SCAM)
        val hasLottery = categoryScores.containsKey(ThreatCategory.LOTTERY_PRIZE_SCAM)
        val hasJob = categoryScores.containsKey(ThreatCategory.FAKE_JOB_SCAM)
        val hasFinance = categoryScores.containsKey(ThreatCategory.FINANCIAL_FRAUD)
        val hasInvestment = categoryScores.containsKey(ThreatCategory.INVESTMENT_SCAM)
        val hasIdentity = categoryScores.containsKey(ThreatCategory.IDENTITY_THEFT)
        val hasSupport = categoryScores.containsKey(ThreatCategory.FAKE_CUSTOMER_SUPPORT)
        val hasUrgency = categoryScores.containsKey(ThreatCategory.SOCIAL_ENGINEERING)

        // Example 1: Urgency + bank verification + link => Primary = Phishing, Secondary = Banking Scam
        if (hasBanking && (hasPhishingCue || hasSuspiciousLink)) {
            categoryScores[ThreatCategory.PHISHING] =
                (categoryScores[ThreatCategory.PHISHING] ?: 0) + 22
        }
        // Identity verification + link => Phishing + Identity Theft
        if (hasIdentity && (hasPhishingCue || hasSuspiciousLink)) {
            categoryScores[ThreatCategory.PHISHING] =
                (categoryScores[ThreatCategory.PHISHING] ?: 0) + 16
        }
        // Example 2: Lottery/prize + advance fee => Primary = Lottery and Prize Scam, Secondary = Financial Fraud
        if (hasLottery && hasFinance) {
            categoryScores[ThreatCategory.LOTTERY_PRIZE_SCAM] =
                (categoryScores[ThreatCategory.LOTTERY_PRIZE_SCAM] ?: 0) + 12
        }
        // Example 3: Share OTP + UPI => Primary = OTP Theft, Secondary = UPI Payment Scam
        if (hasOtp && hasUpi) {
            categoryScores[ThreatCategory.OTP_THEFT] =
                (categoryScores[ThreatCategory.OTP_THEFT] ?: 0) + 12
        }
        // Example 4: Job offer + registration fee => Primary = Fake Job Scam, Secondary = Financial Fraud
        if (hasJob && hasFinance) {
            categoryScores[ThreatCategory.FAKE_JOB_SCAM] =
                (categoryScores[ThreatCategory.FAKE_JOB_SCAM] ?: 0) + 12
        }
        // Investment + advance fee => Primary = Investment Scam
        if (hasInvestment && hasFinance) {
            categoryScores[ThreatCategory.INVESTMENT_SCAM] =
                (categoryScores[ThreatCategory.INVESTMENT_SCAM] ?: 0) + 10
        }
        // Customer support + urgency/bank => Primary = Fake Customer Support Scam
        if (hasSupport && (hasUrgency || hasBanking)) {
            categoryScores[ThreatCategory.FAKE_CUSTOMER_SUPPORT] =
                (categoryScores[ThreatCategory.FAKE_CUSTOMER_SUPPORT] ?: 0) + 10
        }

        // Remove isolated low-evidence "Social Engineering" or "Impersonation" if it's the only weak word
        val onlyWeakUrgency = categoryScores.keys == setOf(ThreatCategory.SOCIAL_ENGINEERING) &&
            (categoryScores[ThreatCategory.SOCIAL_ENGINEERING] ?: 0) <= 14

        val (primary, secondaries) = when {
            categoryScores.isEmpty() || onlyWeakUrgency -> {
                val wordCount = cleaned.split(Regex("\\s+")).count { it.isNotBlank() }
                if (hasBenignNotification || hasSafeOtpWarning) {
                    ThreatCategory.LEGITIMATE to emptyList()
                } else if (wordCount < 4 || (wordCount <= 5 && conversationalOrBriefTokens.matches(cleaned) && !cleaned.contains("."))) {
                    ThreatCategory.UNKNOWN to emptyList()
                } else if (onlyWeakUrgency) {
                    ThreatCategory.LEGITIMATE to emptyList()
                } else {
                    ThreatCategory.LEGITIMATE to emptyList()
                }
            }
            // If only a benign-looking link with no scam keywords and very short text
            categoryScores.keys == setOf(ThreatCategory.MALICIOUS_LINK) && !anyHighRiskUrl &&
                cleaned.split(Regex("\\s+")).size <= 3 -> {
                ThreatCategory.MALICIOUS_LINK to emptyList()
            }
            else -> {
                val ranked = categoryScores.entries
                    .sortedByDescending { it.value }
                    .map { it.key }
                val main = ranked.first()
                // Exclude generic secondary noise when a strong specific scam explains it better
                val extras = ranked.drop(1).filter { cat ->
                    val score = categoryScores[cat] ?: 0
                    score >= 14 && !(cat == ThreatCategory.MALICIOUS_LINK && main == ThreatCategory.PHISHING && !anyHighRiskUrl)
                }.take(2)
                main to extras
            }
        }

        val finalHighlights = if (primary.isThreat) mergeHighlights(highlights) else emptyList()
        val finalIndicators = if (primary.isThreat) {
            indicators
        } else if (hasSafeOtpWarning) {
            listOf(
                ThreatIndicator(
                    label = "Defensive security reminder detected",
                    category = "Safe Context",
                    detail = "This message advises you NOT to share your OTP or PIN, which is typical of genuine security notices.",
                    status = CheckStatus.CLEAR
                )
            )
        } else if (hasBenignNotification) {
            listOf(
                ThreatIndicator(
                    label = "Routine informational phrasing",
                    category = "Safe Context",
                    detail = "Looks like an ordinary delivery, confirmation, or personal message with no scam demand patterns.",
                    status = CheckStatus.CLEAR
                )
            )
        } else {
            emptyList()
        }

        val explanation = buildExplanation(primary, secondaries, hasSafeOtpWarning, hasBenignNotification, hasSuspiciousLink)
        val recommendations = buildRecommendations(primary, secondaries, hasSuspiciousLink)

        return MessageAnalysisResult(
            originalText = cleaned,
            primaryCategory = primary,
            secondaryCategories = secondaries,
            explanation = explanation,
            indicators = finalIndicators,
            highlights = finalHighlights,
            recommendations = recommendations
        )
    }

    private fun mergeHighlights(spans: List<HighlightSpan>): List<HighlightSpan> {
        if (spans.isEmpty()) return emptyList()
        val sorted = spans.sortedBy { it.start }
        val merged = mutableListOf<HighlightSpan>()
        for (span in sorted) {
            val last = merged.lastOrNull()
            if (last == null || span.start >= last.end) {
                merged.add(span)
            } else {
                merged[merged.lastIndex] = last.copy(end = maxOf(last.end, span.end))
            }
        }
        return merged
    }

    private fun buildExplanation(
        primary: ThreatCategory,
        secondaries: List<ThreatCategory>,
        hasSafeOtpWarning: Boolean,
        hasBenignNotification: Boolean,
        hasLink: Boolean
    ): String {
        val secondaryNote = if (secondaries.isNotEmpty()) {
            " It also shows signs of ${secondaries.joinToString(" and ") { it.label }}."
        } else ""

        return when (primary) {
            ThreatCategory.PHISHING ->
                "The message creates pressure and directs you to verify account details or sign in through a link.$secondaryNote"
            ThreatCategory.BANKING_SCAM ->
                "The message threatens a bank account block or urges immediate KYC/card verification.$secondaryNote"
            ThreatCategory.OTP_THEFT ->
                "The message asks you to share, send, or enter a confidential OTP, PIN, or verification code.$secondaryNote"
            ThreatCategory.UPI_PAYMENT_SCAM ->
                "The message pushes a suspicious UPI payment, QR scan, or collect request pattern.$secondaryNote"
            ThreatCategory.LOTTERY_PRIZE_SCAM ->
                "The message promises an unexpected cash prize, lottery win, or reward to bait action or payment.$secondaryNote"
            ThreatCategory.FAKE_JOB_SCAM ->
                "The message advertises an unverified work-from-home/task job offer, often paired with upfront fee pressure.$secondaryNote"
            ThreatCategory.FINANCIAL_FRAUD ->
                "The message requests an advance payment, processing fee, deposit, or money transfer under dubious pretenses.$secondaryNote"
            ThreatCategory.INVESTMENT_SCAM ->
                "The message promises guaranteed, doubled, or unrealistic investment/crypto returns.$secondaryNote"
            ThreatCategory.IDENTITY_THEFT ->
                "The message requests sensitive government ID numbers or personal verification documents.$secondaryNote"
            ThreatCategory.FAKE_CUSTOMER_SUPPORT ->
                "The message imitates a helpdesk or pressures you to call an unverified number or install remote-access tools.$secondaryNote"
            ThreatCategory.IMPERSONATION_SCAM ->
                "The message mimics an official authority, courier, bank, or tax body using pressure cues.$secondaryNote"
            ThreatCategory.MALICIOUS_LINK ->
                if (hasLink) {
                    "The message centers around an embedded link whose structure raised local inspection warnings.$secondaryNote"
                } else {
                    "The message urges clicking an unverified link or downloading an external app.$secondaryNote"
                }
            ThreatCategory.SOCIAL_ENGINEERING ->
                "The message uses psychological pressure, urgency, or secrecy to bypass careful verification.$secondaryNote"
            ThreatCategory.LEGITIMATE ->
                when {
                    hasSafeOtpWarning -> "Although the message mentions an OTP, its context warns you NOT to share it — consistent with a genuine security notice."
                    hasBenignNotification -> "The message reads like a routine notification or everyday conversation with no obvious scam indicators."
                    else -> "No obvious scam, phishing, or fraudulent request patterns were detected by our local rules."
                }
            ThreatCategory.UNKNOWN ->
                "The message is too short or ambiguous to classify reliably with local pattern rules. Provide more context if available."
        }
    }

    private fun buildRecommendations(
        primary: ThreatCategory,
        secondaries: List<ThreatCategory>,
        hasLink: Boolean
    ): List<String> {
        val all = setOf(primary) + secondaries
        val tips = mutableListOf<String>()

        if (primary == ThreatCategory.LEGITIMATE) {
            tips.add("No action is required if you recognize the sender, though always stay alert for unexpected follow-ups.")
            tips.add("Remember: local rule-based checks cannot detect 100% of novel or subtle scams.")
            return tips
        }
        if (primary == ThreatCategory.UNKNOWN) {
            tips.add("Paste the full message (without sharing your own passwords or OTPs) for a better local inspection.")
            tips.add("If the sender is unknown, verify who they are before replying or opening any links.")
            return tips
        }

        if (hasLink || ThreatCategory.PHISHING in all || ThreatCategory.MALICIOUS_LINK in all) {
            tips.add("Do not click any link or download attachments from this message.")
        }
        if (ThreatCategory.OTP_THEFT in all) {
            tips.add("Never share an OTP, PIN, CVV, or password — real banks and apps never request them via chat or phone.")
        }
        if (ThreatCategory.UPI_PAYMENT_SCAM in all) {
            tips.add("Never scan a QR code or enter your UPI PIN to receive money or a refund.")
        }
        if (ThreatCategory.BANKING_SCAM in all) {
            tips.add("Verify your account status only inside your bank's official app or by calling the number on your card.")
        }
        if (ThreatCategory.LOTTERY_PRIZE_SCAM in all || ThreatCategory.FINANCIAL_FRAUD in all) {
            tips.add("Do not pay processing, registration, or advance fees to claim prizes, refunds, or jobs.")
        }
        if (ThreatCategory.FAKE_JOB_SCAM in all) {
            tips.add("Confirm the opening on the employer's official website and ignore recruiters moving chats to Telegram.")
        }
        if (ThreatCategory.INVESTMENT_SCAM in all) {
            tips.add("Be skeptical of guaranteed profits and verify any trading platform with official financial regulators.")
        }
        if (ThreatCategory.IDENTITY_THEFT in all) {
            tips.add("Do not upload Aadhaar, PAN, passport, or ID photos through links in unsolicited messages.")
        }
        if (ThreatCategory.FAKE_CUSTOMER_SUPPORT in all) {
            tips.add("Never install remote-access apps (such as AnyDesk or TeamViewer) at a stranger's request.")
        }
        tips.add("Block and report the sender if the message was unsolicited.")
        return tips.distinct().take(5)
    }
}
