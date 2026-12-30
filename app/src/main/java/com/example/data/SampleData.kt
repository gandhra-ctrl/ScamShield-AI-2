package com.example.data

data class SampleMessage(
    val id: String,
    val label: String,
    val categoryHint: String,
    val content: String
)

data class SampleUrl(
    val id: String,
    val label: String,
    val categoryHint: String,
    val url: String
)

object SampleData {

    val sampleMessages: List<SampleMessage> = listOf(
        SampleMessage(
            id = "msg_phishing_bank",
            label = "Account Blocked Link",
            categoryHint = "Phishing · Banking",
            content = "Your bank account will be blocked. Verify your details immediately using this link: https://bit.ly/kyc-demo-alert"
        ),
        SampleMessage(
            id = "msg_lottery",
            label = "Lottery Prize Fee",
            categoryHint = "Lottery · Financial",
            content = "Congratulations! You have won ₹50,000. Pay ₹500 processing fees to claim your prize."
        ),
        SampleMessage(
            id = "msg_otp_upi",
            label = "OTP for UPI Payment",
            categoryHint = "OTP Theft · UPI",
            content = "Share your OTP to complete your UPI payment."
        ),
        SampleMessage(
            id = "msg_job",
            label = "Paid Job Registration",
            categoryHint = "Fake Job · Financial",
            content = "We are hiring work-from-home employees. Pay ₹1,000 registration fees to receive your job offer."
        ),
        SampleMessage(
            id = "msg_legit",
            label = "Order Delivered",
            categoryHint = "Legitimate",
            content = "Your order has been delivered. Thank you for shopping with us."
        ),
        SampleMessage(
            id = "msg_invest",
            label = "Guaranteed Returns",
            categoryHint = "Investment Scam",
            content = "Join our VIP trading group! Double your money with 100% profit and guaranteed returns on our crypto mining pool. Act now!"
        )
    )

    /**
     * All URLs below are strictly illustrative test patterns using documentation
     * or fictional example domains — NOT verified real-world malicious websites.
     */
    val sampleUrls: List<SampleUrl> = listOf(
        SampleUrl(
            id = "url_clean",
            label = "Clean HTTPS Pattern",
            categoryHint = "Legitimate-looking",
            url = "https://www.example.org/docs/security-guide"
        ),
        SampleUrl(
            id = "url_bank_phish",
            label = "Bank KYC Subdomains",
            categoryHint = "Banking Phishing",
            url = "https://bank.login.verify-kyc.account-update.example.xyz/confirm?otp=1"
        ),
        SampleUrl(
            id = "url_ip_login",
            label = "IP Address Login",
            categoryHint = "Fake Login Page",
            url = "http://198.51.100.42/secure/login/verify-account"
        ),
        SampleUrl(
            id = "url_shortener",
            label = "Shortened Link",
            categoryHint = "URL Shortener",
            url = "https://bit.ly/claim-prize-demo"
        ),
        SampleUrl(
            id = "url_at_trick",
            label = "@ Masking & Lookalike",
            categoryHint = "Impersonation Site",
            url = "http://trusted-bank.com@paypa1-secure-update.top/signin/refund"
        ),
        SampleUrl(
            id = "url_redirect",
            label = "Encoded Redirect",
            categoryHint = "Suspicious Redirect",
            url = "http://portal-example.click/auth/session?next=%2F%2Faccount%20suspended%20update%20immediately&ref=sms_demo_99"
        )
    )
}
