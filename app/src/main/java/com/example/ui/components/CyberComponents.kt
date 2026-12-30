package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ShareLocation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Shortcut
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CheckStatus
import com.example.domain.HighlightSpan
import com.example.domain.ThreatCategory
import com.example.domain.ThreatIndicator
import com.example.domain.UrlThreatCategory
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberIndigo
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RiskHighBorder
import com.example.ui.theme.RiskHighContainer
import com.example.ui.theme.RiskHighCrimson
import com.example.ui.theme.RiskLowBorder
import com.example.ui.theme.RiskLowContainer
import com.example.ui.theme.RiskLowEmerald
import com.example.ui.theme.RiskMediumAmber
import com.example.ui.theme.RiskMediumBorder
import com.example.ui.theme.RiskMediumContainer
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

// Additional distinct threat-category accent tones
private val PurpleViolet = Color(0xFFA78BFA)
private val PinkMagenta = Color(0xFFF472B6)
private val WarmOrange = Color(0xFFFB923C)
private val TealAccent = Color(0xFF2DD4BF)

fun ThreatCategory.accentColor(): Color = when (this) {
    ThreatCategory.PHISHING -> RiskHighCrimson
    ThreatCategory.FINANCIAL_FRAUD -> WarmOrange
    ThreatCategory.UPI_PAYMENT_SCAM -> RiskMediumAmber
    ThreatCategory.BANKING_SCAM -> CyberBlue
    ThreatCategory.OTP_THEFT -> RiskHighCrimson
    ThreatCategory.IDENTITY_THEFT -> PurpleViolet
    ThreatCategory.FAKE_JOB_SCAM -> PinkMagenta
    ThreatCategory.LOTTERY_PRIZE_SCAM -> WarmOrange
    ThreatCategory.INVESTMENT_SCAM -> TealAccent
    ThreatCategory.IMPERSONATION_SCAM -> PurpleViolet
    ThreatCategory.MALICIOUS_LINK -> RiskHighCrimson
    ThreatCategory.SOCIAL_ENGINEERING -> RiskMediumAmber
    ThreatCategory.FAKE_CUSTOMER_SUPPORT -> CyberIndigo
    ThreatCategory.LEGITIMATE -> RiskLowEmerald
    ThreatCategory.UNKNOWN -> TextSecondary
}

fun ThreatCategory.icon(): ImageVector = when (this) {
    ThreatCategory.PHISHING -> Icons.Rounded.Warning
    ThreatCategory.FINANCIAL_FRAUD -> Icons.Rounded.CreditCard
    ThreatCategory.UPI_PAYMENT_SCAM -> Icons.Rounded.QrCodeScanner
    ThreatCategory.BANKING_SCAM -> Icons.Rounded.AccountBalance
    ThreatCategory.OTP_THEFT -> Icons.Rounded.Lock
    ThreatCategory.IDENTITY_THEFT -> Icons.Rounded.Fingerprint
    ThreatCategory.FAKE_JOB_SCAM -> Icons.Rounded.WorkOutline
    ThreatCategory.LOTTERY_PRIZE_SCAM -> Icons.Rounded.CardGiftcard
    ThreatCategory.INVESTMENT_SCAM -> Icons.Rounded.TrendingUp
    ThreatCategory.IMPERSONATION_SCAM -> Icons.Rounded.Badge
    ThreatCategory.MALICIOUS_LINK -> Icons.Rounded.LinkOff
    ThreatCategory.SOCIAL_ENGINEERING -> Icons.Rounded.Psychology
    ThreatCategory.FAKE_CUSTOMER_SUPPORT -> Icons.Rounded.SupportAgent
    ThreatCategory.LEGITIMATE -> Icons.Rounded.VerifiedUser
    ThreatCategory.UNKNOWN -> Icons.Rounded.HelpOutline
}

fun UrlThreatCategory.accentColor(): Color = when (this) {
    UrlThreatCategory.PHISHING_WEBSITE -> RiskHighCrimson
    UrlThreatCategory.BANKING_PHISHING -> RiskHighCrimson
    UrlThreatCategory.FAKE_LOGIN_PAGE -> WarmOrange
    UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK -> RiskHighCrimson
    UrlThreatCategory.IMPERSONATION_WEBSITE -> PurpleViolet
    UrlThreatCategory.SUSPICIOUS_REDIRECT -> RiskMediumAmber
    UrlThreatCategory.URL_SHORTENER -> CyberBlue
    UrlThreatCategory.LEGITIMATE_LOOKING -> RiskLowEmerald
    UrlThreatCategory.UNKNOWN -> TextSecondary
}

fun UrlThreatCategory.icon(): ImageVector = when (this) {
    UrlThreatCategory.PHISHING_WEBSITE -> Icons.Rounded.Warning
    UrlThreatCategory.BANKING_PHISHING -> Icons.Rounded.AccountBalance
    UrlThreatCategory.FAKE_LOGIN_PAGE -> Icons.Rounded.Login
    UrlThreatCategory.MALICIOUS_SUSPICIOUS_LINK -> Icons.Rounded.LinkOff
    UrlThreatCategory.IMPERSONATION_WEBSITE -> Icons.Rounded.Badge
    UrlThreatCategory.SUSPICIOUS_REDIRECT -> Icons.Rounded.ShareLocation
    UrlThreatCategory.URL_SHORTENER -> Icons.Rounded.Shortcut
    UrlThreatCategory.LEGITIMATE_LOOKING -> Icons.Rounded.VerifiedUser
    UrlThreatCategory.UNKNOWN -> Icons.Rounded.HelpOutline
}

fun CheckStatus.accentColor(): Color = when (this) {
    CheckStatus.FLAGGED -> RiskHighCrimson
    CheckStatus.CAUTION -> RiskMediumAmber
    CheckStatus.CLEAR -> RiskLowEmerald
}

fun CheckStatus.containerColor(): Color = when (this) {
    CheckStatus.FLAGGED -> RiskHighContainer
    CheckStatus.CAUTION -> RiskMediumContainer
    CheckStatus.CLEAR -> RiskLowContainer
}

fun CheckStatus.borderColor(): Color = when (this) {
    CheckStatus.FLAGGED -> RiskHighBorder
    CheckStatus.CAUTION -> RiskMediumBorder
    CheckStatus.CLEAR -> RiskLowBorder
}

@Composable
fun CyberSurfaceCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CyberBorder,
    containerColor: Color = SlateCardSurface,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = if (onClick != null) {
        modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = baseModifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun EngineProvenanceBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(ElectricCyanContainer.copy(alpha = 0.72f))
            .border(1.dp, ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(ElectricCyan)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ElectricCyan,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThreatCategoryBanner(
    primaryLabel: String,
    primaryIcon: ImageVector,
    primaryAccent: Color,
    secondaryCategories: List<Pair<String, ImageVector>>,
    detectionMethod: String,
    explanation: String,
    modifier: Modifier = Modifier,
    trailingAction: @Composable (() -> Unit)? = null
) {
    CyberSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = primaryAccent.copy(alpha = 0.55f),
        containerColor = SlateCardSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DETECTED THREAT TYPE",
                style = MaterialTheme.typography.labelMedium,
                color = primaryAccent,
                fontWeight = FontWeight.Bold
            )
            trailingAction?.invoke()
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(primaryAccent.copy(alpha = 0.16f))
                    .border(1.5.dp, primaryAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = primaryIcon,
                    contentDescription = primaryLabel,
                    tint = primaryAccent,
                    modifier = Modifier.size(30.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = primaryLabel,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                EngineProvenanceBadge(label = "Method: $detectionMethod")
            }
        }

        if (secondaryCategories.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "ADDITIONAL CATEGORIES",
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                secondaryCategories.forEach { (secLabel, secIcon) ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(ElectricCyanContainer.copy(alpha = 0.45f))
                            .border(1.dp, ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = secIcon,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = secLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = explanation,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
fun CategoryPillBadge(
    label: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = accent
        )
    }
}

@Composable
fun HighlightedMessagePreview(
    text: String,
    highlights: List<HighlightSpan>,
    modifier: Modifier = Modifier
) {
    val annotated = remember(text, highlights) {
        buildAnnotatedString {
            append(text)
            for (span in highlights) {
                val safeStart = span.start.coerceIn(0, text.length)
                val safeEnd = span.end.coerceIn(safeStart, text.length)
                if (safeStart < safeEnd) {
                    val accent = span.category.accentColor()
                    addStyle(
                        style = SpanStyle(
                            background = accent.copy(alpha = 0.24f),
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        ),
                        start = safeStart,
                        end = safeEnd
                    )
                }
            }
        }
    }

    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
        color = TextPrimary,
        modifier = modifier
    )
}

@Composable
fun ThreatIndicatorRow(
    indicator: ThreatIndicator,
    modifier: Modifier = Modifier
) {
    val accent = indicator.status.accentColor()
    val icon = when (indicator.status) {
        CheckStatus.FLAGGED -> Icons.Rounded.Warning
        CheckStatus.CAUTION -> Icons.Rounded.Info
        CheckStatus.CLEAR -> Icons.Rounded.CheckCircle
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(indicator.status.containerColor().copy(alpha = 0.48f))
            .border(1.dp, indicator.status.borderColor().copy(alpha = 0.68f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(17.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = indicator.category.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = indicator.label,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = indicator.detail,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun RecommendationsListCard(
    recommendations: List<String>,
    isThreat: Boolean,
    modifier: Modifier = Modifier
) {
    CyberSurfaceCard(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Recommended Safety Actions",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            recommendations.forEach { tip ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (!isThreat) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                        contentDescription = null,
                        tint = if (!isThreat) RiskLowEmerald else ElectricCyan,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeading(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun MiniStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SlateCardSurface)
            .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = accent
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun EmptyPlaceholderSpacer(height: Dp = 88.dp) {
    Spacer(modifier = Modifier.height(height))
}
