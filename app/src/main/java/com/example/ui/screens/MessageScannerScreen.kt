package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SampleData
import com.example.domain.MessageAnalysisResult
import com.example.domain.MessageChecker
import com.example.ui.ScamShieldUiState
import com.example.ui.components.CyberSurfaceCard
import com.example.ui.components.EmptyPlaceholderSpacer
import com.example.ui.components.EngineProvenanceBadge
import com.example.ui.components.HighlightedMessagePreview
import com.example.ui.components.RecommendationsListCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.ThreatCategoryBanner
import com.example.ui.components.ThreatIndicatorRow
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.RiskHighCrimson
import com.example.ui.theme.RiskLowEmerald
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun MessageScannerScreen(
    uiState: ScamShieldUiState,
    onInputChange: (String) -> Unit,
    onClear: () -> Unit,
    onLoadSample: (String) -> Unit,
    onAnalyze: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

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
                    text = "Scam Message Scanner",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Paste SMS, WhatsApp, email, or chat text to identify the exact type of threat — phishing, OTP theft, UPI fraud, fake jobs, and more.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                EngineProvenanceBadge(label = stringResource(R.string.engine_badge_local))
            }

            // Sample Test Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoFixHigh,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Try a sample message:",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SampleData.sampleMessages.forEach { sample ->
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onLoadSample(sample.content) }
                                .testTag("sample_${sample.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = SlateCardSurface,
                            border = BorderStroke(1.dp, CyberBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = sample.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = sample.categoryHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                            }
                        }
                    }
                }
            }

            // Input Card
            CyberSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Message Text",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val text = clipboard.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                if (text.isNotBlank()) {
                                    onInputChange(text)
                                } else {
                                    Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.testTag("message_paste_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = stringResource(R.string.cd_paste_clipboard),
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (uiState.messageInput.isNotEmpty()) {
                            IconButton(
                                onClick = onClear,
                                modifier = Modifier.testTag("message_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_input),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = uiState.messageInput,
                    onValueChange = onInputChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .testTag("message_input_field"),
                    placeholder = {
                        Text(
                            text = "Paste a suspicious SMS, WhatsApp message, or email here...",
                            color = TextTertiary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    isError = uiState.messageError != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedContainerColor = DeepNavySurface,
                        unfocusedContainerColor = DeepNavySurface,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        errorBorderColor = RiskHighCrimson
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.messageError ?: "Analyzed strictly on-device",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (uiState.messageError != null) RiskHighCrimson else TextTertiary
                    )
                    Text(
                        text = "${uiState.messageInput.length}/${MessageChecker.MAX_INPUT_LENGTH}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onAnalyze,
                        enabled = !uiState.isAnalyzingMessage,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("analyze_message_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = TextOnAccent
                        )
                    ) {
                        if (uiState.isAnalyzingMessage) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = TextOnAccent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Classifying...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Identify Threat", fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = { onLoadSample(SampleData.sampleMessages.first().content) },
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("message_demo_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CyberBorder)
                    ) {
                        Text("Demo", color = TextPrimary)
                    }
                }
            }

            // Threat Category Results Section
            AnimatedVisibility(
                visible = uiState.currentMessageResult != null,
                enter = fadeIn() + slideInVertically { it / 6 }
            ) {
                uiState.currentMessageResult?.let { result ->
                    MessageResultContent(
                        result = result,
                        onCopySummary = {
                            val summary = buildString {
                                appendLine("ScamShield Threat Identification Report")
                                appendLine("Detected Threat Type: ${result.primaryCategory.label}")
                                if (result.secondaryCategories.isNotEmpty()) {
                                    appendLine("Additional Categories: ${result.secondaryCategories.joinToString { it.label }}")
                                }
                                appendLine("Explanation: ${result.explanation}")
                                appendLine("Detection Method: ${result.detectionMethod}")
                            }
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("ScamShield Report", summary))
                            Toast.makeText(context, "Report summary copied", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            EmptyPlaceholderSpacer(height = 24.dp)
        }
    }
}

@Composable
private fun MessageResultContent(
    result: MessageAnalysisResult,
    onCopySummary: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Prominent DETECTED THREAT TYPE banner (no risk score / no HIGH/MEDIUM/LOW)
        ThreatCategoryBanner(
            primaryLabel = result.primaryCategory.label,
            primaryIcon = result.primaryCategory.icon(),
            primaryAccent = result.primaryCategory.accentColor(),
            secondaryCategories = result.secondaryCategories.map { it.label to it.icon() },
            detectionMethod = result.detectionMethod,
            explanation = result.explanation,
            modifier = Modifier.testTag("message_result_card"),
            trailingAction = {
                IconButton(
                    onClick = onCopySummary,
                    modifier = Modifier.testTag("message_copy_result_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_result),
                        tint = TextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        )

        // Detection method transparency card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DeepNavySurface)
                .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.PrivacyTip,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(15.dp)
            )
            Text(
                text = result.methodNote,
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary
            )
        }

        // Highlighted Message Preview (shown when phrases are flagged)
        if (result.highlights.isNotEmpty()) {
            CyberSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                SectionHeading(
                    title = "Highlighted Phrases",
                    subtitle = "Words and links that matched threat rules"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DeepNavySurface)
                        .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    HighlightedMessagePreview(
                        text = result.originalText,
                        highlights = result.highlights
                    )
                }
            }
        }

        // Detected Indicators List
        CyberSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            SectionHeading(
                title = "Detected Indicators",
                subtitle = "Specific signals supporting this classification"
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (result.indicators.isEmpty()) {
                Text(
                    text = if (result.primaryCategory.isThreat) {
                        "Suspicious intent detected across message phrasing."
                    } else {
                        "No obvious scam, OTP theft, phishing, or payment fraud patterns matched."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (result.primaryCategory.isThreat) TextSecondary else RiskLowEmerald
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    result.indicators.forEach { indicator ->
                        ThreatIndicatorRow(indicator = indicator)
                    }
                }
            }
        }

        // Recommendations
        RecommendationsListCard(
            recommendations = result.recommendations,
            isThreat = result.primaryCategory.isThreat
        )
    }
}
