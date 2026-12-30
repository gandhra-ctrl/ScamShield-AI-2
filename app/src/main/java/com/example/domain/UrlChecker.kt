package com.example.domain

import java.net.URI
import java.util.Locale

/**
 * Purely local, safe URL threat classifier.
 *
 * Classifies submitted URLs into concrete threat categories using lexical
 * and structural checks ONLY. Never visits, fetches, or resolves URLs,
 * and never claims a URL is safe merely because it uses HTTPS.
 */
object UrlChecker {

    const val MAX_URL_LENGTH = 2048

    private val shortenerDomains = setOf(
        "bit.ly", "tinyurl.com", "t.co", "rb.gy", "is.gd", "goo.gl",
        "ow.ly", "buff.ly", "cutt.ly", "shorturl.at", "tiny.cc", "rebrand.ly",
        "s.id", "v.gd", "x.co", "adf.ly", "bl.ink", "lnkd.in"
    )

    private val suspiciousTlds = setOf(
        "xyz", "top", "tk", "ml", "cf", "gq", "ga", "zip", "click",
        "buzz", "rest", "work", "support", "help", "gift", "claim",
        "win", "free", "loan", "shop", "vip", "cfd", "sbs", "cyou"
    )

    private val bankingKeywords = listOf(
        "bank", "banking", "netbanking", "hdfc", "sbi", "icici", "axis",
        "kyc", "upi", "paytm", "phonepe", "gpay", "wallet", "card", "billing", "refund"
    )

    private val loginKeywords = listOf(
        "login", "log-in", "signin", "sign-in", "auth", "password",
        "passwd", "otp", "verify", "verification", "confirm", "unlock", "account"
    )

    private val lureKeywords = listOf(
        "reward", "prize", "lottery", "winner", "claim", "free", "gift",
        "suspended", "blocked", "invoice", "secure", "security", "update", "support"
    )

    private val redirectParams = listOf("redirect=", "url=", "next=", "return=", "dest=", "target=", "goto=", "continue=")

    private val ipv4Regex = Regex("""^(\d{1,3}\.){3}\d{1,3}$""")
    private val percentEncodingRegex = Regex("""%[0-9a-fA-F]{2}""")
    private val brandTyposquatTokens = listOf(
        "paypa1", "amaz0n", "g00gle", "faceb00k", "micros0ft", "netfl1x",
        "app1e", "hdfc-", "sbi-", "icici-", "axis-", "paytm-", "upi-",
        "support-", "verify-", "secure-", "trusted-"
    )

    fun analyze(rawInput: String): UrlAnalysisResult {
        val trimmed = rawInput.trim().take(MAX_URL_LENGTH)
        val hasExplicitScheme = trimmed.contains("://")
        val candidate = if (hasExplicitScheme) trimmed else "http://$trimmed"

        val indicators = mutableListOf<ThreatIndicator>()
        val featureChecks = mutableListOf<UrlFeatureCheck>()
        val categoryScores = mutableMapOf<UrlThreatCategory, Int>()

        val parsedUri = try {
            URI(candidate.replace(" ", "%20"))
        } catch (_: Exception) {
            null
        }

        val scheme = if (hasExplicitScheme) {
            parsedUri?.scheme?.lowercase(Locale.ROOT)
                ?: trimmed.substringBefore("://").lowercase(Locale.ROOT)
        } else {
            "none (assumed http)"
        }

        val isHttps = hasExplicitScheme && scheme == "https"
        val rawHost = parsedUri?.host?.lowercase(Locale.ROOT)
            ?: extractFallbackHost(trimmed)
        val host = rawHost.removePrefix("www.")
        val path = parsedUri?.rawPath.orEmpty()
        val query = parsedUri?.rawQuery.orEmpty()
        val port = parsedUri?.port ?: -1
        val userInfo = parsedUri?.userInfo.orEmpty()
        val hasAtSymbol = trimmed.contains("@") || userInfo.isNotEmpty()
        val urlLength = trimmed.length

        val isIpAddress = ipv4Regex.matches(rawHost) || rawHost.startsWith("[") || rawHost.contains(":")
        val isMalformed = host.isBlank() || (!isIpAddress && !host.contains(".")) || (parsedUri == null && !host.contains("."))

        // Malformed / Unclassifiable check
        if (isMalformed) {
            featureChecks.add(
                UrlFeatureCheck(
                    name = "URL Syntax",
                    value = "Malformed / Incomplete",
                    status = CheckStatus.FLAGGED,
                    note = "Does not match a recognizable domain name or IP address."
                )
            )
            indicators.add(
                ThreatIndicator(
                    label = "Malformed or incomplete URL format",
                    category = UrlThreatCategory.UNKNOWN.shortLabel,
                    detail = "Could not parse a valid domain structure locally. Double-check the URL without opening it.",
                    status = CheckStatus.CAUTION
                )
            )
            return UrlAnalysisResult(
                submittedUrl = trimmed,
                normalizedHost = "Invalid / Unparsed",
                scheme = scheme,
                isHttps = false,
                urlLength = urlLength,
                primaryCategory = UrlThreatCategory.UNKNOWN,
                secondaryCategories = emptyList(),
                explanation = "The input could not be parsed as a valid web address, so ScamShield cannot reliably classify it.",
                indicators = indicators,
                featureChecks = featureChecks,
                recommendations = listOf(
                    "Check for typos or missing characters before re-inspecting.",
                    "Avoid opening malformed or obfuscated links received from unknown senders.",
                    "ScamShield never visits or fetches submitted URLs automatically."
                )
            )
        }

        featureChecks.add(
            UrlFeatureCheck(
                name = "Parsed Host",
                value = host,
                status = CheckStatus.CLEAR,
                note = "Local lexical parsing only (no DNS lookup)."
            )
        )

        // 1. HTTPS / Scheme Check (never declares a URL safe just for HTTPS!)
        when {
            isHttps -> featureChecks.add(
                UrlFeatureCheck(
                    name = "Protocol",
                    value = "HTTPS",
                    status = CheckStatus.CLEAR,
                    note = "Encrypted transport only — phishing sites also use HTTPS."
                )
            )
            hasExplicitScheme && scheme != "http" && scheme != "https" -> {
                categoryScores[UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK] =
                    (categoryScores[UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK] ?: 0) + 32
                indicators.add(
                    ThreatIndicator(
                        label = "Unusual URI scheme ($scheme://)",
                        category = UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK.shortLabel,
                        detail = "Non-standard schemes can trigger unexpected apps or hide destinations.",
                        status = CheckStatus.FLAGGED
                    )
                )
                featureChecks.add(
                    UrlFeatureCheck("Protocol", scheme.uppercase(Locale.ROOT), CheckStatus.FLAGGED, "Non-HTTP/HTTPS scheme.")
                )
            }
            else -> {
                indicators.add(
                    ThreatIndicator(
                        label = "Missing HTTPS encryption",
                        category = "Transport",
                        detail = "Traffic sent over unencrypted HTTP can be intercepted or modified.",
                        status = CheckStatus.CAUTION
                    )
                )
                featureChecks.add(
                    UrlFeatureCheck(
                        name = "Protocol",
                        value = if (hasExplicitScheme) "HTTP" else "No Scheme",
                        status = CheckStatus.CAUTION,
                        note = "Unencrypted or omitted scheme."
                    )
                )
            }
        }

        // 2. URL Shortener Check
        val isShortener = shortenerDomains.any { host == it || host.endsWith(".$it") }
        if (isShortener) {
            categoryScores[UrlThreatCategory.URL_SHORTENER] =
                (categoryScores[UrlThreatCategory.URL_SHORTENER] ?: 0) + 45
            indicators.add(
                ThreatIndicator(
                    label = "Shortened link masks final destination",
                    category = UrlThreatCategory.URL_SHORTENER.shortLabel,
                    detail = "Shortener domains like $host hide where the link actually redirects.",
                    status = CheckStatus.FLAGGED
                )
            )
        }
        featureChecks.add(
            UrlFeatureCheck(
                name = "URL Shortener",
                value = if (isShortener) host else "None",
                status = if (isShortener) CheckStatus.FLAGGED else CheckStatus.CLEAR,
                note = if (isShortener) "Destination cannot be known locally." else "Direct domain shown."
            )
        )

        // 3. IP Address Host Check
        if (isIpAddress) {
            categoryScores[UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK] =
                (categoryScores[UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK] ?: 0) + 34
            indicators.add(
                ThreatIndicator(
                    label = "Raw IP address used instead of domain name",
                    category = UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK.shortLabel,
                    detail = "Legitimate consumer services rarely host login or payment pages on raw numeric IPs ($rawHost).",
                    status = CheckStatus.FLAGGED
                )
            )
        }
        featureChecks.add(
            UrlFeatureCheck(
                name = "IP Address Host",
                value = if (isIpAddress) rawHost else "No",
                status = if (isIpAddress) CheckStatus.FLAGGED else CheckStatus.CLEAR,
                note = if (isIpAddress) "Common phishing hosting tactic." else "Standard domain name."
            )
        )

        // 4. '@' Symbol Authority Masking & Lookalike / Impersonation
        val hasPunycode = host.contains("xn--")
        val hasTyposquat = brandTyposquatTokens.any { host.contains(it) } ||
            (hasAtSymbol && trimmed.substringBefore("@").contains("."))
        val hyphenCount = host.count { it == '-' }
        val digitCount = host.count { it.isDigit() }

        if (hasAtSymbol) {
            categoryScores[UrlThreatCategory.IMPERSONATION_WEBSITE] =
                (categoryScores[UrlThreatCategory.IMPERSONATION_WEBSITE] ?: 0) + 42
            categoryScores[UrlThreatCategory.PHISHING_WEBSITE] =
                (categoryScores[UrlThreatCategory.PHISHING_WEBSITE] ?: 0) + 20
            indicators.add(
                ThreatIndicator(
                    label = "'@' symbol disguises true destination host",
                    category = UrlThreatCategory.IMPERSONATION_WEBSITE.shortLabel,
                    detail = "Browsers ignore text before '@', making a fake trusted domain appear at the start.",
                    status = CheckStatus.FLAGGED
                )
            )
        }
        featureChecks.add(
            UrlFeatureCheck(
                name = "@ Masking Check",
                value = if (hasAtSymbol) "Found" else "Clear",
                status = if (hasAtSymbol) CheckStatus.FLAGGED else CheckStatus.CLEAR,
                note = if (hasAtSymbol) "Authority spoofing symbol detected." else "No masking symbol."
            )
        )

        if (hasPunycode || hasTyposquat) {
            categoryScores[UrlThreatCategory.IMPERSONATION_WEBSITE] =
                (categoryScores[UrlThreatCategory.IMPERSONATION_WEBSITE] ?: 0) + 34
            indicators.add(
                ThreatIndicator(
                    label = if (hasPunycode) "Punycode / homograph domain (xn--)" else "Brand lookalike or hyphenated spoof pattern",
                    category = UrlThreatCategory.IMPERSONATION_WEBSITE.shortLabel,
                    detail = "Substituted characters or hyphenated brand tokens imitate well-known organizations.",
                    status = CheckStatus.FLAGGED
                )
            )
        } else if (!isIpAddress && (hyphenCount >= 2 || digitCount >= 4)) {
            categoryScores[UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK] =
                (categoryScores[UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK] ?: 0) + 14
            indicators.add(
                ThreatIndicator(
                    label = "Unusual hyphens or digits in domain",
                    category = UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK.shortLabel,
                    detail = "Found $hyphenCount hyphen(s) and $digitCount digit(s) inside '$host'.",
                    status = CheckStatus.CAUTION
                )
            )
        }

        // 5. Subdomain Depth
        val hostParts = host.split('.').filter { it.isNotBlank() }
        val subdomainCount = if (!isIpAddress && hostParts.size > 2) hostParts.size - 2 else 0
        if (subdomainCount >= 3) {
            categoryScores[UrlThreatCategory.IMPERSONATION_WEBSITE] =
                (categoryScores[UrlThreatCategory.IMPERSONATION_WEBSITE] ?: 0) + 26
            categoryScores[UrlThreatCategory.PHISHING_WEBSITE] =
                (categoryScores[UrlThreatCategory.PHISHING_WEBSITE] ?: 0) + 22
            indicators.add(
                ThreatIndicator(
                    label = "Deeply nested subdomains ($subdomainCount levels)",
                    category = UrlThreatCategory.IMPERSONATION_WEBSITE.shortLabel,
                    detail = "Extra subdomains can push the real root domain out of sight on mobile screens.",
                    status = CheckStatus.FLAGGED
                )
            )
        } else if (subdomainCount == 2) {
            indicators.add(
                ThreatIndicator(
                    label = "Multiple subdomains ($subdomainCount levels)",
                    category = "Domain Structure",
                    detail = "Check the root domain just before the first single slash (/).",
                    status = CheckStatus.CAUTION
                )
            )
        }
        featureChecks.add(
            UrlFeatureCheck(
                name = "Subdomain Depth",
                value = if (isIpAddress) "N/A" else "$subdomainCount",
                status = when {
                    subdomainCount >= 3 -> CheckStatus.FLAGGED
                    subdomainCount == 2 -> CheckStatus.CAUTION
                    else -> CheckStatus.CLEAR
                },
                note = if (subdomainCount >= 2) "Inspect true root domain carefully." else "Normal depth."
            )
        )

        // 6. Suspicious TLD
        val tld = if (!isIpAddress && hostParts.size >= 2) hostParts.last() else ""
        val isSuspiciousTld = tld.isNotEmpty() && tld in suspiciousTlds
        if (isSuspiciousTld) {
            categoryScores[UrlThreatCategory.PHISHING_WEBSITE] =
                (categoryScores[UrlThreatCategory.PHISHING_WEBSITE] ?: 0) + 18
            categoryScores[UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK] =
                (categoryScores[UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK] ?: 0) + 14
            indicators.add(
                ThreatIndicator(
                    label = "Frequently abused top-level domain (.$tld)",
                    category = UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK.shortLabel,
                    detail = "Low-cost TLDs such as .$tld are commonly used for disposable scam pages.",
                    status = CheckStatus.CAUTION
                )
            )
        }
        featureChecks.add(
            UrlFeatureCheck(
                name = "Top-Level Domain",
                value = if (tld.isNotEmpty()) ".$tld" else "None",
                status = if (isSuspiciousTld) CheckStatus.CAUTION else CheckStatus.CLEAR,
                note = if (isSuspiciousTld) "Commonly seen on throwaway domains." else "Standard TLD."
            )
        )

        // 7. Redirect & Encoding Obfuscation
        val combinedLower = "$host/$path?$query".lowercase(Locale.ROOT)
        val encodedCount = percentEncodingRegex.findAll(trimmed).count()
        val hasRedirectParam = redirectParams.any { query.lowercase(Locale.ROOT).contains(it) }
        val hasDoubleSlashPath = path.contains("//") || query.lowercase(Locale.ROOT).contains("%2f%2f")

        if (hasRedirectParam || hasDoubleSlashPath || encodedCount >= 3) {
            categoryScores[UrlThreatCategory.SUSPICIOUS_REDIRECT] =
                (categoryScores[UrlThreatCategory.SUSPICIOUS_REDIRECT] ?: 0) +
                (if (hasDoubleSlashPath) 28 else 0) +
                (if (hasRedirectParam) 22 else 0) +
                (if (encodedCount >= 3) 20 else 0)
            indicators.add(
                ThreatIndicator(
                    label = "Redirect or percent-encoding obfuscation",
                    category = UrlThreatCategory.SUSPICIOUS_REDIRECT.shortLabel,
                    detail = "Contains redirect query parameters, extra slashes, or heavy %xx encoding ($encodedCount token(s)).",
                    status = CheckStatus.FLAGGED
                )
            )
        }

        // 8. URL Length
        if (urlLength > 100) {
            categoryScores[UrlThreatCategory.SUSPICIOUS_REDIRECT] =
                (categoryScores[UrlThreatCategory.SUSPICIOUS_REDIRECT] ?: 0) + 12
            indicators.add(
                ThreatIndicator(
                    label = "Excessively long URL ($urlLength characters)",
                    category = "Obfuscation",
                    detail = "Long URLs often hide redirect targets or phishing parameters on small screens.",
                    status = CheckStatus.CAUTION
                )
            )
        }
        featureChecks.add(
            UrlFeatureCheck(
                name = "URL Length",
                value = "$urlLength chars",
                status = if (urlLength > 100) CheckStatus.CAUTION else CheckStatus.CLEAR,
                note = if (urlLength > 100) "Longer than typical direct links." else "Normal length."
            )
        )

        // 9. Keyword Classification (Banking Phishing vs Fake Login vs Phishing Website)
        val bankHits = bankingKeywords.filter { combinedLower.contains(it) }
        val loginHits = loginKeywords.filter { combinedLower.contains(it) }
        val lureHits = lureKeywords.filter { combinedLower.contains(it) }
        val nonStandardPort = port != -1 && port != 80 && port != 443

        if (nonStandardPort) {
            categoryScores[UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK] =
                (categoryScores[UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK] ?: 0) + 20
            indicators.add(
                ThreatIndicator(
                    label = "Non-standard network port (:$port)",
                    category = UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK.shortLabel,
                    detail = "Public consumer websites rarely require explicit ports other than 80 or 443.",
                    status = CheckStatus.CAUTION
                )
            )
        }

        val hasStructuralRedFlag = isIpAddress || isSuspiciousTld || subdomainCount >= 2 ||
            hasAtSymbol || hasTyposquat || hasPunycode || !isHttps || urlLength > 100 ||
            hasRedirectParam || hasDoubleSlashPath || encodedCount >= 3

        if (bankHits.isNotEmpty() && (loginHits.isNotEmpty() || hasStructuralRedFlag)) {
            val bankBonus = if (!hasAtSymbol && loginHits.isNotEmpty()) 26 else 0
            categoryScores[UrlThreatCategory.BANKING_PHISHING] =
                (categoryScores[UrlThreatCategory.BANKING_PHISHING] ?: 0) + 40 + bankHits.size * 5 + bankBonus
            indicators.add(
                ThreatIndicator(
                    label = "Banking/payment keywords with suspicious host structure",
                    category = UrlThreatCategory.BANKING_PHISHING.shortLabel,
                    detail = "Matched terms: ${(bankHits + loginHits).distinct().take(5).joinToString(", ") { "\"$it\"" }}.",
                    status = CheckStatus.FLAGGED
                )
            )
        } else if (loginHits.isNotEmpty() && hasStructuralRedFlag) {
            categoryScores[UrlThreatCategory.FAKE_LOGIN_PAGE] =
                (categoryScores[UrlThreatCategory.FAKE_LOGIN_PAGE] ?: 0) + 38 + loginHits.size * 4
            indicators.add(
                ThreatIndicator(
                    label = "Credential or login keywords on suspicious host",
                    category = UrlThreatCategory.FAKE_LOGIN_PAGE.shortLabel,
                    detail = "Matched terms: ${loginHits.take(5).joinToString(", ") { "\"$it\"" }}.",
                    status = CheckStatus.FLAGGED
                )
            )
        } else if (lureHits.isNotEmpty() && hasStructuralRedFlag) {
            categoryScores[UrlThreatCategory.PHISHING_WEBSITE] =
                (categoryScores[UrlThreatCategory.PHISHING_WEBSITE] ?: 0) + 28 + lureHits.size * 4
            indicators.add(
                ThreatIndicator(
                    label = "Suspicious phishing lure terms in URL",
                    category = UrlThreatCategory.PHISHING_WEBSITE.shortLabel,
                    detail = "Matched terms: ${lureHits.take(4).joinToString(", ") { "\"$it\"" }}.",
                    status = CheckStatus.FLAGGED
                )
            )
        }

        // Determine primary and secondary URL threat categories
        val (primary, secondaries) = if (categoryScores.isEmpty()) {
            UrlThreatCategory.LEGITIMATE_LOOKING to emptyList()
        } else {
            val ranked = categoryScores.entries
                .sortedByDescending { it.value }
                .map { it.key }
            val main = ranked.first()
            val extras = ranked.drop(1)
                .filter { (categoryScores[it] ?: 0) >= 18 }
                .take(2)
            main to extras
        }

        val explanation = buildExplanation(primary, secondaries, host, isHttps)
        val recommendations = buildRecommendations(primary, isHttps, isShortener)

        return UrlAnalysisResult(
            submittedUrl = trimmed,
            normalizedHost = host,
            scheme = scheme,
            isHttps = isHttps,
            urlLength = urlLength,
            primaryCategory = primary,
            secondaryCategories = secondaries,
            explanation = explanation,
            indicators = indicators,
            featureChecks = featureChecks,
            recommendations = recommendations
        )
    }

    private fun extractFallbackHost(raw: String): String {
        val noScheme = raw.substringAfter("://", raw)
        val noAuth = noScheme.substringAfterLast("@", noScheme)
        val beforePath = noAuth.substringBefore("/").substringBefore("?").substringBefore("#")
        return beforePath.substringBefore(":").lowercase(Locale.ROOT)
    }

    private fun buildExplanation(
        primary: UrlThreatCategory,
        secondaries: List<UrlThreatCategory>,
        host: String,
        isHttps: Boolean
    ): String {
        val extra = if (secondaries.isNotEmpty()) {
            " Secondary signals suggest: ${secondaries.joinToString(", ") { it.label }}."
        } else ""

        return when (primary) {
            UrlThreatCategory.BANKING_PHISHING ->
                "The URL combines banking, KYC, or payment terms with suspicious domain structure typical of banking phishing pages.$extra"
            UrlThreatCategory.FAKE_LOGIN_PAGE ->
                "The URL points to a login/verification path hosted on an unusual or unencrypted structure resembling a fake sign-in page.$extra"
            UrlThreatCategory.IMPERSONATION_WEBSITE ->
                "The URL uses '@' masking, deep subdomains, punycode, or lookalike tokens that can impersonate a trusted brand.$extra"
            UrlThreatCategory.URL_SHORTENER ->
                "The link uses a URL shortener ($host), so its real destination cannot be verified locally without opening it.$extra"
            UrlThreatCategory.SUSPICIOUS_REDIRECT ->
                "The URL contains redirect parameters, heavy encoding, or double-slash patterns commonly used to hide the true landing page.$extra"
            UrlThreatCategory.PHISHING_WEBSITE ->
                "Multiple phishing lure patterns and suspicious domain characteristics were found locally.$extra"
            UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK ->
                "The link displays unusual technical traits (such as a raw IP host, odd port, or disposable TLD) that warrant caution.$extra"
            UrlThreatCategory.LEGITIMATE_LOOKING ->
                if (isHttps) {
                    "No obvious phishing structure was spotted locally. However, HTTPS only encrypts traffic and does not guarantee the website is trustworthy."
                } else {
                    "No major phishing structure was detected, though the URL does not specify HTTPS encryption."
                }
            UrlThreatCategory.UNKNOWN ->
                "Insufficient valid URL structure to classify reliably."
        }
    }

    private fun buildRecommendations(
        primary: UrlThreatCategory,
        isHttps: Boolean,
        isShortener: Boolean
    ): List<String> {
        val tips = mutableListOf<String>()
        if (primary.isThreat) {
            tips.add("Do not open this link or enter passwords, bank details, or OTPs on it.")
            tips.add("Navigate manually to the official website or app instead of trusting this URL.")
        } else {
            tips.add("Even legitimate-looking URLs should be verified if they arrive unexpectedly from unknown senders.")
        }
        if (isShortener) {
            tips.add("Treat shortened URLs from strangers carefully because the final domain is hidden.")
        }
        if (isHttps) {
            tips.add("Do not rely on the HTTPS padlock alone — attackers frequently use HTTPS certificates on phishing domains.")
        }
        tips.add("ScamShield never visits or probes submitted URLs automatically.")
        return tips.distinct().take(5)
    }
}
