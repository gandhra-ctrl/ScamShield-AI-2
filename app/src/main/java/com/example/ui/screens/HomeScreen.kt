package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.AppDestination
import com.example.ui.ScamShieldUiState
import com.example.ui.components.CyberSurfaceCard
import com.example.ui.components.EmptyPlaceholderSpacer
import com.example.ui.components.EngineProvenanceBadge
import com.example.ui.components.MiniStatChip
import com.example.ui.components.SectionHeading
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberBorderBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.RiskHighCrimson
import com.example.ui.theme.RiskLowEmerald
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun HomeScreen(
    uiState: ScamShieldUiState,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalScans = uiState.totalMessagesAnalyzed + uiState.totalUrlsAnalyzed
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_shield_1798614046854)
    } else null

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Hero Banner Card with generated holographic shield art
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, CyberBorderBright.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                    .background(MidnightCanvas)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_shield_1798614046854,
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                )

                // Dark scrim on left for sharp typography contrast
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to MidnightCanvas.copy(alpha = 0.94f),
                                0.58f to MidnightCanvas.copy(alpha = 0.72f),
                                1.0f to MidnightCanvas.copy(alpha = 0.16f)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    EngineProvenanceBadge(
                        label = stringResource(R.string.engine_badge_local)
                    )

                    Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                        Text(
                            text = stringResource(R.string.brand_tagline),
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Identify the exact type of scam or phishing threat inside messages and URLs — locally on your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Live Session Counters Strip (always starts at 0)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatChip(
                    label = "SCANNED",
                    value = "$totalScans",
                    accent = ElectricCyan,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(AppDestination.DASHBOARD) }
                )
                MiniStatChip(
                    label = "THREATS",
                    value = "${uiState.totalThreatsDetected}",
                    accent = RiskHighCrimson,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(AppDestination.DASHBOARD) }
                )
                MiniStatChip(
                    label = "LEGITIMATE",
                    value = "${uiState.legitimateCount}",
                    accent = RiskLowEmerald,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(AppDestination.DASHBOARD) }
                )
            }

            // Two Primary Action Cards
            SectionHeading(
                title = "Quick Scan",
                subtitle = "Choose what you want to inspect locally"
            )

            ActionScannerCard(
                title = "Analyze a Suspicious Message",
                description = "Paste SMS, WhatsApp, or email text to highlight OTP tricks, urgency, rewards, and payment scams.",
                icon = Icons.Rounded.ChatBubbleOutline,
                accentColor = ElectricCyan,
                ctaLabel = "Open Message Scanner",
                testTag = "home_message_scanner_card",
                onClick = { onNavigate(AppDestination.MESSAGE_SCANNER) }
            )

            ActionScannerCard(
                title = "Check a Suspicious URL",
                description = "Inspect links safely offline for IP hosts, shorteners, nested subdomains, and phishing keywords.",
                icon = Icons.Rounded.Link,
                accentColor = CyberBlue,
                ctaLabel = "Open URL Scanner",
                testTag = "home_url_scanner_card",
                onClick = { onNavigate(AppDestination.URL_SCANNER) }
            )

            // How ScamShield Works
            SectionHeading(
                title = "How ScamShield Works",
                subtitle = "Three transparent steps with zero cloud uploads"
            )

            CyberSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                StepRow(
                    number = "01",
                    title = "Paste Message or URL",
                    detail = "Drop in suspicious SMS, emails, or web links — or load built-in demo test cases."
                )
                Spacer(modifier = Modifier.height(14.dp))
                StepRow(
                    number = "02",
                    title = "Local Rule Inspection",
                    detail = "Weighted regex and URL structural checks run entirely on-device without visiting links."
                )
                Spacer(modifier = Modifier.height(14.dp))
                StepRow(
                    number = "03",
                    title = "Explainable Risk Verdict",
                    detail = "Get a 0–100 score, highlighted warning phrases, reasons, and clear safety actions."
                )
            }

            // Key Capabilities
            SectionHeading(title = "Key Capabilities")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureMiniCard(
                    icon = Icons.Rounded.PrivacyTip,
                    title = "Privacy First",
                    detail = "No permanent storage of messages or URLs.",
                    accent = RiskLowEmerald,
                    modifier = Modifier.weight(1f)
                )
                FeatureMiniCard(
                    icon = Icons.Rounded.Speed,
                    title = "Instant Results",
                    detail = "Sub-second offline analysis with clear scoring.",
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureMiniCard(
                    icon = Icons.Rounded.Analytics,
                    title = "Live Session Stats",
                    detail = "Counters start at 0 and update on real scans.",
                    accent = CyberBlue,
                    modifier = Modifier.weight(1f)
                )
                FeatureMiniCard(
                    icon = Icons.Rounded.Psychology,
                    title = "Honest Detection",
                    detail = "Clearly marks rule-based engine results.",
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            // Quick Links to Awareness & About
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryShortcutCard(
                    icon = Icons.Rounded.MenuBook,
                    title = "Scam Awareness",
                    subtitle = "8 threat guides",
                    testTag = "home_awareness_card",
                    onClick = { onNavigate(AppDestination.AWARENESS) },
                    modifier = Modifier.weight(1f)
                )
                SecondaryShortcutCard(
                    icon = Icons.Rounded.Info,
                    title = "About ScamShield",
                    subtitle = "Architecture & limits",
                    testTag = "home_about_card",
                    onClick = { onNavigate(AppDestination.ABOUT) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Footer Disclaimer
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SlateCardSurface.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = "ScamShield uses local explainable heuristics for educational and hackathon demonstration use. No tool detects 100% of scams — always verify suspicious requests independently.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary
                    )
                }
            }

            EmptyPlaceholderSpacer(height = 24.dp)
        }
    }
}

@Composable
private fun ActionScannerCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    ctaLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    CyberSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        borderColor = accentColor.copy(alpha = 0.42f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = ctaLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepRow(
    number: String,
    title: String,
    detail: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(ElectricCyan.copy(alpha = 0.14f))
                .border(1.dp, ElectricCyan.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan,
                fontWeight = FontWeight.Bold
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun FeatureMiniCard(
    icon: ImageVector,
    title: String,
    detail: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    CyberSurfaceCard(
        modifier = modifier,
        cornerRadius = 16.dp
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun SecondaryShortcutCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CyberSurfaceCard(
        modifier = modifier.testTag(testTag),
        cornerRadius = 16.dp,
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
