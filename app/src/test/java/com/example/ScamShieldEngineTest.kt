package com.example

import com.example.data.SampleData
import com.example.domain.MessageChecker
import com.example.domain.ThreatCategory
import com.example.domain.UrlChecker
import com.example.domain.UrlThreatCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScamShieldEngineTest {

    @Test
    fun example1_bankBlockedLink_classifiesAsPhishingAndBankingScam() {
        val msg = "Your bank account will be blocked. Verify your details immediately using this link."
        val result = MessageChecker.analyze(msg)
        assertEquals(ThreatCategory.PHISHING, result.primaryCategory)
        assertTrue(result.secondaryCategories.contains(ThreatCategory.BANKING_SCAM))
    }

    @Test
    fun example2_lotteryPrizeFee_classifiesAsLotteryAndFinancialFraud() {
        val msg = "Congratulations! You have won ₹50,000. Pay ₹500 processing fees to claim your prize."
        val result = MessageChecker.analyze(msg)
        assertEquals(ThreatCategory.LOTTERY_PRIZE_SCAM, result.primaryCategory)
        assertTrue(result.secondaryCategories.contains(ThreatCategory.FINANCIAL_FRAUD))
    }

    @Test
    fun example3_shareOtpForUpi_classifiesAsOtpTheftAndUpiScam() {
        val msg = "Share your OTP to complete your UPI payment."
        val result = MessageChecker.analyze(msg)
        assertEquals(ThreatCategory.OTP_THEFT, result.primaryCategory)
        assertTrue(result.secondaryCategories.contains(ThreatCategory.UPI_PAYMENT_SCAM))
    }

    @Test
    fun example4_paidJobOffer_classifiesAsFakeJobAndFinancialFraud() {
        val msg = "We are hiring work-from-home employees. Pay ₹1,000 registration fees to receive your job offer."
        val result = MessageChecker.analyze(msg)
        assertEquals(ThreatCategory.FAKE_JOB_SCAM, result.primaryCategory)
        assertTrue(result.secondaryCategories.contains(ThreatCategory.FINANCIAL_FRAUD))
    }

    @Test
    fun example5_orderDelivered_classifiesAsLegitimate() {
        val msg = "Your order has been delivered. Thank you for shopping with us."
        val result = MessageChecker.analyze(msg)
        assertEquals(ThreatCategory.LEGITIMATE, result.primaryCategory)
        assertFalse(result.primaryCategory.isThreat)
    }

    @Test
    fun defensiveOtpWarning_isNotFlaggedAsOtpTheft() {
        val msg = "Your OTP is 482910. Do not share your OTP with anyone."
        val result = MessageChecker.analyze(msg)
        assertEquals(ThreatCategory.LEGITIMATE, result.primaryCategory)
    }

    @Test
    fun ambiguousShortMessage_classifiesAsUnknown() {
        val result = MessageChecker.analyze("hello check")
        assertEquals(ThreatCategory.UNKNOWN, result.primaryCategory)
    }

    @Test
    fun url_bankKycSubdomains_classifiesAsBankingPhishing() {
        val url = SampleData.sampleUrls.first { it.id == "url_bank_phish" }.url
        val result = UrlChecker.analyze(url)
        assertEquals(UrlThreatCategory.BANKING_PHISHING, result.primaryCategory)
    }

    @Test
    fun url_shortener_classifiesAsUrlShortener() {
        val url = SampleData.sampleUrls.first { it.id == "url_shortener" }.url
        val result = UrlChecker.analyze(url)
        assertEquals(UrlThreatCategory.URL_SHORTENER, result.primaryCategory)
    }

    @Test
    fun url_atMaskingLookalike_classifiesAsImpersonation() {
        val url = SampleData.sampleUrls.first { it.id == "url_at_trick" }.url
        val result = UrlChecker.analyze(url)
        assertEquals(UrlThreatCategory.IMPERSONATION_WEBSITE, result.primaryCategory)
    }

    @Test
    fun url_cleanHttps_classifiesAsLegitimateLookingWithHttpsNote() {
        val url = SampleData.sampleUrls.first { it.id == "url_clean" }.url
        val result = UrlChecker.analyze(url)
        assertEquals(UrlThreatCategory.LEGITIMATE_LOOKING, result.primaryCategory)
        assertTrue(result.explanation.contains("HTTPS", ignoreCase = true))
    }

    @Test
    fun url_malformed_classifiesAsUnknownWithoutCrash() {
        val result = UrlChecker.analyze("http://[::1 invalid url with %%%")
        assertEquals(UrlThreatCategory.UNKNOWN, result.primaryCategory)
    }
}
