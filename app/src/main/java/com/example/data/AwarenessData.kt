package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector

data class AwarenessCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val howItWorks: String,
    val warningSigns: List<String>,
    val safetyTips: List<String>
)

object AwarenessData {

    val categories: List<AwarenessCategory> = listOf(
        AwarenessCategory(
            id = "phishing",
            title = "Phishing Attacks",
            subtitle = "Fake emails, texts, and lookalike login pages",
            icon = Icons.Rounded.AlternateEmail,
            howItWorks = "Attackers impersonate trusted banks, couriers, or tech platforms using urgent messages and spoofed links to steal passwords, card numbers, or identity documents.",
            warningSigns = listOf(
                "Generic greetings like 'Dear Customer' paired with urgent deadlines",
                "Lookalike domains swapping letters/digits or adding extra subdomains",
                "Unexpected login prompts sent via SMS, WhatsApp, or email"
            ),
            safetyTips = listOf(
                "Always navigate to official apps or bookmarked URLs manually",
                "Check the true root domain right before the first single slash (/)",
                "Never trust a site purely because it shows an HTTPS padlock"
            )
        ),
        AwarenessCategory(
            id = "otp",
            title = "OTP Scams",
            subtitle = "One-Time Password interception & pretext calls",
            icon = Icons.Rounded.Lock,
            howItWorks = "Scammers trigger a real banking or account login and trick you into reading back the OTP under the guise of verification, refunds, or stopping a fake charge.",
            warningSigns = listOf(
                "Caller claims you must read an OTP to 'cancel' an unauthorized order",
                "Messages asking you to forward a 4–6 digit verification code",
                "Refusal to let you hang up and call the official helpline"
            ),
            safetyTips = listOf(
                "Treat every OTP like your ATM PIN — never read or forward it",
                "Read the full OTP SMS carefully to see what action it authorizes",
                "Turn on multi-factor authenticator apps where available"
            )
        ),
        AwarenessCategory(
            id = "upi",
            title = "UPI Fraud",
            subtitle = "Fake collect requests, QR codes & refund tricks",
            icon = Icons.Rounded.QrCodeScanner,
            howItWorks = "Fraudsters send a 'collect' request or malicious QR code claiming it will credit a refund, marketplace payment, or cashback — entering your PIN actually debits your account.",
            warningSigns = listOf(
                "Buyer sends a QR code asking you to scan it to 'receive' payment",
                "Urgent message asking you to approve a collect request for cashback",
                "Instructions to enter your UPI PIN before money is credited"
            ),
            safetyTips = listOf(
                "You NEVER need a UPI PIN or QR scan to receive money",
                "Decline unexpected collect requests and report the sender handle",
                "Verify incoming credits directly inside your official bank statement"
            )
        ),
        AwarenessCategory(
            id = "job",
            title = "Fake Job Offers",
            subtitle = "Task scams, upfront fees & instant hiring lures",
            icon = Icons.Rounded.WorkOutline,
            howItWorks = "Targets are offered high daily income for simple tasks (liking videos, rating hotels) via Telegram/WhatsApp, then pressured to deposit money to 'unlock' bigger payouts.",
            warningSigns = listOf(
                "High daily pay promised with zero experience or interview",
                "Recruiters using personal emails or moving chats to Telegram",
                "Requests for registration fees, equipment deposits, or prepaid tasks"
            ),
            safetyTips = listOf(
                "Legitimate employers never ask candidates to pay to start working",
                "Verify job postings on the company's official careers page",
                "Be wary of small initial 'bonus' payouts designed to build fake trust"
            )
        ),
        AwarenessCategory(
            id = "investment",
            title = "Fake Investment Schemes",
            subtitle = "Guaranteed returns, Ponzi & crypto pump traps",
            icon = Icons.Rounded.TrendingUp,
            howItWorks = "Scammers use fabricated profit screenshots, VIP chat groups, and fake trading apps to lure victims into transferring funds with promises of doubled or risk-free returns.",
            warningSigns = listOf(
                "Claims of 'guaranteed', '100% safe', or 'double your money' profits",
                "Pressure to add funds quickly before a 'VIP window' closes",
                "Inability to withdraw without paying extra taxes or unlock fees"
            ),
            safetyTips = listOf(
                "Remember: higher promised returns always carry higher real risk",
                "Check regulator registrations before investing on any platform",
                "Avoid sideloading APK trading apps shared in group chats"
            )
        ),
        AwarenessCategory(
            id = "lottery",
            title = "Lottery & Reward Scams",
            subtitle = "Unsolicited cash prizes, giveaways & lucky draws",
            icon = Icons.Rounded.CardGiftcard,
            howItWorks = "Messages announce you won a large cash prize or gift card you never entered, then steal credentials or demand 'taxes/courier fees' to release the fake reward.",
            warningSigns = listOf(
                "Winning a lottery, giveaway, or lucky draw you never entered",
                "Upfront processing fee, GST, or customs charge to claim a prize",
                "Shortened links paired with countdown pressure and excitement"
            ),
            safetyTips = listOf(
                "If you didn't enter a contest, you didn't win it",
                "Never pay money upfront to receive a prize or grant",
                "Ignore and block unsolicited reward messages immediately"
            )
        ),
        AwarenessCategory(
            id = "banking",
            title = "Banking Fraud",
            subtitle = "KYC expiry alerts, fake customer care & card theft",
            icon = Icons.Rounded.AccountBalance,
            howItWorks = "Threatening notices claim your bank account, SIM card, or debit card will be blocked today unless you complete KYC or confirm credentials via a link or helpline.",
            warningSigns = listOf(
                "Countdown warnings of immediate account freeze or legal action",
                "Phone numbers found via ads rather than the official bank website",
                "Requests to install remote-access screen-sharing apps"
            ),
            safetyTips = listOf(
                "Use only the official phone number printed on the back of your card",
                "Complete KYC strictly inside your bank branch or verified app",
                "Report suspected fraud immediately to your bank and national helpline"
            )
        ),
        AwarenessCategory(
            id = "social_engineering",
            title = "Social Engineering",
            subtitle = "Psychological manipulation & urgency framing",
            icon = Icons.Rounded.Psychology,
            howItWorks = "Rather than hacking software, attackers exploit human trust, fear, curiosity, and authority to rush people into bypassing common-sense security checks.",
            warningSigns = listOf(
                "Strong emotional triggers: panic, greed, sympathy, or secrecy",
                "Requests to keep the conversation confidential from family or staff",
                "Spoofed authority figures demanding instant compliance"
            ),
            safetyTips = listOf(
                "Slow down — urgency is almost always a manipulation tactic",
                "Verify unusual requests through a separate, trusted channel",
                "Talk to a friend, IT team, or bank representative when unsure"
            )
        )
    )
}
