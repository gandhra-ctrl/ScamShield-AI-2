package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.components.CyberSurfaceCard
import com.example.ui.components.EmptyPlaceholderSpacer
import com.example.ui.components.EngineProvenanceBadge
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RiskLowEmerald
import com.example.ui.theme.RiskMediumAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "About ScamShield",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = "A transparent, privacy-respecting cybersecurity companion designed for clear explanations and rapid hackathon demonstration.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                EngineProvenanceBadge(label = "On-Device Rule Engine · v1.0")
            }

            InfoSectionCard(
                icon = Icons.Rounded.Psychology,
                title = "Detection Engine Transparency",
                accent = ElectricCyan,
                body = "This build currently runs an explainable, local rule-based detection engine with weighted regular-expression rules and lexical URL structure checks. No trained cloud ML model or fabricated accuracy metrics are claimed. The detection layer is modular so a future TF-IDF + Logistic Regression model can plug in cleanly."
            )

            InfoSectionCard(
                icon = Icons.Rounded.Lock,
                title = "Security & Privacy Guarantees",
                accent = RiskLowEmerald,
                bullets = listOf(
                    "Zero permanent storage: messages, URLs, and dashboard counters live strictly in memory for the current session.",
                    "No automatic link fetching: ScamShield never opens, resolves, or visits submitted URLs.",
                    "Never requests OTPs, passwords, PINs, CVVs, or banking credentials.",
                    "Enforces strict input length limits and safe URI parsing for malformed links."
                )
            )

            InfoSectionCard(
                icon = Icons.Rounded.Code,
                title = "Modular App Architecture",
                accent = CyberBlue,
                bullets = listOf(
                    "domain/MessageChecker.kt — Preprocessing, weighted scam category scoring, synergy logic, and phrase-span highlighting.",
                    "domain/UrlChecker.kt — Safe local lexical checks for protocol, IP hosts, shorteners, nested subdomains, @ masking, TLDs, and lookalikes.",
                    "data/SampleData.kt — 6 realistic demo messages and 6 illustrative URL test patterns.",
                    "data/AwarenessData.kt — Structured guides across 8 major fraud categories.",
                    "ui/ScamShieldViewModel.kt — Reactive StateFlow state with real zero-initialized session counters."
                )
            )

            InfoSectionCard(
                icon = Icons.Rounded.Info,
                title = "Limitations & Honest Expectations",
                accent = RiskMediumAmber,
                bullets = listOf(
                    "No scam detector guarantees 100% accuracy; brand-new phrasing or benign-looking social engineering can still evade rules.",
                    "Legitimate urgent messages (such as real bank alerts) may occasionally receive elevated scores — always double-check through official apps.",
                    "HTTPS only verifies encryption in transit, not whether the site owner is trustworthy.",
                    "All demo URLs in the URL Scanner are illustrative patterns, not verified real-world malicious domains."
                )
            )

            CyberSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "How Threat Categories Work",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThresholdRow("PRIMARY", "Main Threat Type", "Selects the strongest matching fraud or phishing category (or Legitimate / Unknown).", ElectricCyan)
                    ThresholdRow("SECONDARY", "Additional Signals", "Lists overlapping categories (e.g., Lottery + Financial Fraud) without double-counting stats.", CyberBlue)
                    ThresholdRow("CONTEXT", "Benign Guards", "Prevents blind flags on warnings like 'Do not share your OTP' or routine order alerts.", RiskLowEmerald)
                }
            }

            EmptyPlaceholderSpacer(height = 24.dp)
        }
    }
}

@Composable
private fun InfoSectionCard(
    icon: ImageVector,
    title: String,
    accent: androidx.compose.ui.graphics.Color,
    body: String? = null,
    bullets: List<String> = emptyList()
) {
    CyberSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.3f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }
        if (body != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        if (bullets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                bullets.forEach { bullet ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(accent)
                        )
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThresholdRow(
    range: String,
    label: String,
    description: String,
    accent: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DeepNavySurface)
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = range,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelMedium,
            color = accent
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
