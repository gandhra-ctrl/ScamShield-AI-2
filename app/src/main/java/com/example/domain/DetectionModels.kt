package com.example.domain

import java.util.UUID

enum class ThreatCategory(
    val label: String,
    val shortLabel: String,
    val isThreat: Boolean = true
) {
    PHISHING("Phishing", "Phishing"),
    FINANCIAL_FRAUD("Financial Fraud", "Financial Fraud"),
    UPI_PAYMENT_SCAM("UPI Payment Scam", "UPI Scam"),
    BANKING_SCAM("Banking Scam", "Banking Scam"),
    OTP_THEFT("OTP Theft", "OTP Theft"),
    IDENTITY_THEFT("Identity Theft", "Identity Theft"),
    FAKE_JOB_SCAM("Fake Job Scam", "Fake Job"),
    LOTTERY_PRIZE_SCAM("Lottery and Prize Scam", "Lottery / Prize"),
    INVESTMENT_SCAM("Investment Scam", "Investment"),
    IMPERSONATION_SCAM("Impersonation Scam", "Impersonation"),
    MALICIOUS_LINK("Malicious or Suspicious Link", "Suspicious Link"),
    SOCIAL_ENGINEERING("Social Engineering", "Social Eng."),
    FAKE_CUSTOMER_SUPPORT("Fake Customer Support Scam", "Fake Support"),
    LEGITIMATE("Legitimate / No Obvious Threat", "Legitimate", isThreat = false),
    UNKNOWN("Unknown / Unable to Classify", "Unknown", isThreat = false)
}

enum class UrlThreatCategory(
    val label: String,
    val shortLabel: String,
    val isThreat: Boolean = true
) {
    PHISHING_WEBSITE("Phishing Website", "Phishing Site"),
    BANKING_PHISHING("Banking Phishing", "Banking Phish"),
    FAKE_LOGIN_PAGE("Fake Login Page", "Fake Login"),
    MALICIOUS_SUSPICIOUS_LINK("Malicious or Suspicious Link", "Suspicious Link"),
    IMPERSONATION_WEBSITE("Impersonation Website", "Impersonation"),
    SUSPICIOUS_REDIRECT("Suspicious Redirect", "Redirect"),
    URL_SHORTENER("URL Shortener / Destination Unknown", "Shortener"),
    LEGITIMATE_LOOKING("Legitimate-looking URL / No Obvious Threat", "Legitimate URL", isThreat = false),
    UNKNOWN("Unknown / Unable to Classify", "Unknown", isThreat = false)
}

enum class AnalysisType(val label: String) {
    MESSAGE("Message"),
    URL("URL")
}

enum class CheckStatus {
    FLAGGED,
    CAUTION,
    CLEAR
}

data class ThreatIndicator(
    val label: String,
    val category: String,
    val detail: String,
    val status: CheckStatus = CheckStatus.FLAGGED
)

data class HighlightSpan(
    val start: Int,
    val end: Int,
    val category: ThreatCategory
)

data class UrlFeatureCheck(
    val name: String,
    val value: String,
    val status: CheckStatus,
    val note: String
)

data class MessageAnalysisResult(
    val id: String = UUID.randomUUID().toString(),
    val timestampMillis: Long = System.currentTimeMillis(),
    val originalText: String,
    val primaryCategory: ThreatCategory,
    val secondaryCategories: List<ThreatCategory> = emptyList(),
    val explanation: String,
    val indicators: List<ThreatIndicator>,
    val highlights: List<HighlightSpan>,
    val recommendations: List<String>,
    val detectionMethod: String = "Rule-based",
    val methodNote: String = "Classified locally using context-aware keyword and phrase rules. No trained ML model or fabricated confidence percentage is used, and nothing leaves your device."
)

data class UrlAnalysisResult(
    val id: String = UUID.randomUUID().toString(),
    val timestampMillis: Long = System.currentTimeMillis(),
    val submittedUrl: String,
    val normalizedHost: String,
    val scheme: String,
    val isHttps: Boolean,
    val urlLength: Int,
    val primaryCategory: UrlThreatCategory,
    val secondaryCategories: List<UrlThreatCategory> = emptyList(),
    val explanation: String,
    val indicators: List<ThreatIndicator>,
    val featureChecks: List<UrlFeatureCheck>,
    val recommendations: List<String>,
    val detectionMethod: String = "Rule-based",
    val methodNote: String = "Inspected purely locally using lexical and structural URL rules. ScamShield never visits, fetches, or opens submitted URLs."
)

sealed class SessionRecord(
    open val id: String,
    open val timestampMillis: Long,
    open val type: AnalysisType,
    open val previewText: String,
    open val primaryCategoryLabel: String,
    open val primaryCategoryShort: String,
    open val secondaryLabels: List<String>,
    open val isThreat: Boolean,
    open val isUnknown: Boolean,
    open val indicatorCount: Int
) {
    data class MessageRecord(
        val result: MessageAnalysisResult
    ) : SessionRecord(
        id = result.id,
        timestampMillis = result.timestampMillis,
        type = AnalysisType.MESSAGE,
        previewText = result.originalText.replace('\n', ' ').trim().take(90),
        primaryCategoryLabel = result.primaryCategory.label,
        primaryCategoryShort = result.primaryCategory.shortLabel,
        secondaryLabels = result.secondaryCategories.map { it.shortLabel },
        isThreat = result.primaryCategory.isThreat,
        isUnknown = result.primaryCategory == ThreatCategory.UNKNOWN,
        indicatorCount = result.indicators.size
    )

    data class UrlRecord(
        val result: UrlAnalysisResult
    ) : SessionRecord(
        id = result.id,
        timestampMillis = result.timestampMillis,
        type = AnalysisType.URL,
        previewText = result.submittedUrl.trim().take(90),
        primaryCategoryLabel = result.primaryCategory.label,
        primaryCategoryShort = result.primaryCategory.shortLabel,
        secondaryLabels = result.secondaryCategories.map { it.shortLabel },
        isThreat = result.primaryCategory.isThreat,
        isUnknown = result.primaryCategory == UrlThreatCategory.UNKNOWN,
        indicatorCount = result.indicators.size
    )
}
