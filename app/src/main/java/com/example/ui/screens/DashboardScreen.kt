package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AnalysisType
import com.example.domain.SessionRecord
import com.example.ui.AppDestination
import com.example.ui.ScamShieldUiState
import com.example.ui.components.CategoryPillBadge
import com.example.ui.components.CyberSurfaceCard
import com.example.ui.components.EmptyPlaceholderSpacer
import com.example.ui.components.SectionHeading
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RiskHighCrimson
import com.example.ui.theme.RiskLowEmerald
import com.example.ui.theme.RiskMediumAmber
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val WarmOrange = Color(0xFFFB923C)
private val PinkMagenta = Color(0xFFF472B6)

@Composable
fun DashboardScreen(
    uiState: ScamShieldUiState,
    onOpenRecord: (SessionRecord) -> Unit,
    onClearSession: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalAnalyses = uiState.totalMessagesAnalyzed + uiState.totalUrlsAnalyzed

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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Threat Dashboard",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Real session counts by primary threat category (no double counting).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                if (totalAnalyses > 0) {
                    OutlinedButton(
                        onClick = onClearSession,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyberBorder),
                        modifier = Modifier.testTag("dashboard_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Primary Totals Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardMetricCard(
                    label = "Messages Analyzed",
                    value = "${uiState.totalMessagesAnalyzed}",
                    accent = ElectricCyan,
                    icon = Icons.Rounded.ChatBubbleOutline,
                    modifier = Modifier.weight(1f)
                )
                DashboardMetricCard(
                    label = "URLs Analyzed",
                    value = "${uiState.totalUrlsAnalyzed}",
                    accent = CyberBlue,
                    icon = Icons.Rounded.Link,
                    modifier = Modifier.weight(1f)
                )
            }

            // Threat Category Statistics Grid (6 core requested counters)
            SectionHeading(
                title = "Threat Category Detections",
                subtitle = "Counted strictly once per submission using its primary category"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryStatTile(
                    label = "Phishing",
                    count = uiState.phishingCount,
                    accent = RiskHighCrimson,
                    icon = Icons.Rounded.Warning,
                    modifier = Modifier.weight(1f)
                )
                CategoryStatTile(
                    label = "Financial Fraud",
                    count = uiState.financialFraudCount,
                    accent = WarmOrange,
                    icon = Icons.Rounded.CreditCard,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryStatTile(
                    label = "OTP Theft",
                    count = uiState.otpTheftCount,
                    accent = RiskHighCrimson,
                    icon = Icons.Rounded.Lock,
                    modifier = Modifier.weight(1f)
                )
                CategoryStatTile(
                    label = "UPI Scam",
                    count = uiState.upiScamCount,
                    accent = RiskMediumAmber,
                    icon = Icons.Rounded.QrCodeScanner,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryStatTile(
                    label = "Fake Job Scam",
                    count = uiState.fakeJobScamCount,
                    accent = PinkMagenta,
                    icon = Icons.Rounded.WorkOutline,
                    modifier = Modifier.weight(1f)
                )
                CategoryStatTile(
                    label = "Legitimate",
                    count = uiState.legitimateCount,
                    accent = RiskLowEmerald,
                    icon = Icons.Rounded.VerifiedUser,
                    modifier = Modifier.weight(1f)
                )
            }

            // Dynamic Breakdown Chart across ALL detected primary categories
            if (uiState.categoryBreakdown.isNotEmpty()) {
                CyberSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    SectionHeading(
                        title = "All Detected Categories",
                        subtitle = "Distribution across $totalAnalyses submission(s)"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val sortedEntries = uiState.categoryBreakdown.entries.sortedByDescending { it.value }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        sortedEntries.forEach { (categoryLabel, count) ->
                            val fraction = (count.toFloat() / totalAnalyses.toFloat()).coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = categoryLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "$count",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricCyan
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(
                                                if (categoryLabel.contains("Legit", ignoreCase = true)) RiskLowEmerald else ElectricCyan
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Analyses History
            SectionHeading(
                title = "Recent Analysis History",
                subtitle = "In-memory only — tap any item to reopen its full report"
            )

            if (uiState.recentRecords.isEmpty()) {
                CyberSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Analytics,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No analyses yet this session",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ScamShield starts all counters at zero. Scan a message or URL to populate live threat-category stats.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onNavigate(AppDestination.MESSAGE_SCANNER) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCyan,
                                    contentColor = TextOnAccent
                                ),
                                modifier = Modifier.testTag("dashboard_scan_message_button")
                            ) {
                                Text("Scan Message", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onNavigate(AppDestination.URL_SCANNER) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CyberBorder),
                                modifier = Modifier.testTag("dashboard_scan_url_button")
                            ) {
                                Text("Check URL", color = TextPrimary)
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.recentRecords.forEach { record ->
                        RecentRecordCard(
                            record = record,
                            onClick = { onOpenRecord(record) }
                        )
                    }
                }
            }

            EmptyPlaceholderSpacer(height = 24.dp)
        }
    }
}

@Composable
private fun DashboardMetricCard(
    label: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    CyberSurfaceCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "SESSION",
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun CategoryStatTile(
    label: String,
    count: Int,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = DeepNavySurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$count",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = accent
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentRecordCard(
    record: SessionRecord,
    onClick: () -> Unit
) {
    val timeText = remember(record.timestampMillis) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(record.timestampMillis))
    }
    val (badgeIcon, badgeAccent) = when (record) {
        is SessionRecord.MessageRecord -> record.result.primaryCategory.icon() to record.result.primaryCategory.accentColor()
        is SessionRecord.UrlRecord -> record.result.primaryCategory.icon() to record.result.primaryCategory.accentColor()
    }

    CyberSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recent_record_card"),
        cornerRadius = 16.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (record.type == AnalysisType.MESSAGE) Icons.Rounded.ChatBubbleOutline else Icons.Rounded.Link,
                    contentDescription = null,
                    tint = if (record.type == AnalysisType.MESSAGE) ElectricCyan else CyberBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${record.type.label} · $timeText",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            CategoryPillBadge(
                label = record.primaryCategoryShort,
                icon = badgeIcon,
                accent = badgeAccent
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = record.previewText,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (record.secondaryLabels.isNotEmpty()) {
                    "Also: ${record.secondaryLabels.joinToString(", ")}"
                } else {
                    "${record.indicatorCount} indicator(s)"
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Rule-based",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
        }
    }
}
