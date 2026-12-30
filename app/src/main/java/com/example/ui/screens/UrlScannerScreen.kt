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
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SampleData
import com.example.domain.CheckStatus
import com.example.domain.UrlAnalysisResult
import com.example.domain.UrlFeatureCheck
import com.example.ui.ScamShieldUiState
import com.example.ui.components.CyberSurfaceCard
import com.example.ui.components.EmptyPlaceholderSpacer
import com.example.ui.components.EngineProvenanceBadge
import com.example.ui.components.RecommendationsListCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.ThreatCategoryBanner
import com.example.ui.components.ThreatIndicatorRow
import com.example.ui.components.accentColor
import com.example.ui.components.borderColor
import com.example.ui.components.containerColor
import com.example.ui.components.icon
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RiskHighCrimson
import com.example.ui.theme.RiskLowEmerald
import com.example.ui.theme.RiskMediumAmber
import com.example.ui.theme.RiskMediumBorder
import com.example.ui.theme.RiskMediumContainer
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun UrlScannerScreen(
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
                    text = "URL Threat Classifier",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Safely classify web links locally as banking phishing, fake login pages, impersonation sites, shorteners, redirects, or clean-looking URLs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                EngineProvenanceBadge(label = "Local URL Structure Classifier")
            }

            // Safety guarantee notice
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = RiskMediumContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, RiskMediumBorder.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = RiskMediumAmber,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(18.dp)
                    )
                    Text(
                        text = "Safe local check only: ScamShield never visits or opens submitted URLs. HTTPS alone does NOT prove a website is safe.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }

            // Illustrative Sample URLs
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoFixHigh,
                        contentDescription = null,
                        tint = CyberBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Illustrative test cases (not verified malicious sites):",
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
                    SampleData.sampleUrls.forEach { sample ->
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onLoadSample(sample.url) }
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
                                    color = CyberBlue
                                )
                            }
                        }
                    }
                }
            }

            // URL Input Card
            CyberSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Website URL",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val text = clipboard.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                if (text.isNotBlank()) {
                                    onInputChange(text.trim())
                                } else {
                                    Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.testTag("url_paste_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = stringResource(R.string.cd_paste_clipboard),
                                tint = CyberBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (uiState.urlInput.isNotEmpty()) {
                            IconButton(
                                onClick = onClear,
                                modifier = Modifier.testTag("url_clear_button")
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
                    value = uiState.urlInput,
                    onValueChange = onInputChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("url_input_field"),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "https://example.org/login",
                            color = TextTertiary,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = CyberBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    isError = uiState.urlError != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberBlue,
                        unfocusedBorderColor = CyberBorder,
                        focusedContainerColor = DeepNavySurface,
                        unfocusedContainerColor = DeepNavySurface,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        errorBorderColor = RiskHighCrimson
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = uiState.urlError ?: "Lexical inspection runs locally — zero network requests.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (uiState.urlError != null) RiskHighCrimson else TextTertiary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onAnalyze,
                    enabled = !uiState.isAnalyzingUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("analyze_url_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberBlue,
                        contentColor = TextPrimary
                    )
                ) {
                    if (uiState.isAnalyzingUrl) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Classifying URL...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Identify URL Threat", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Result Area
            AnimatedVisibility(
                visible = uiState.currentUrlResult != null,
                enter = fadeIn() + slideInVertically { it / 6 }
            ) {
                uiState.currentUrlResult?.let { result ->
                    UrlResultContent(
                        result = result,
                        onCopySummary = {
                            val summary = buildString {
                                appendLine("ScamShield URL Threat Report")
                                appendLine("URL: ${result.submittedUrl}")
                                appendLine("Host: ${result.normalizedHost}")
                                appendLine("Detected Threat Type: ${result.primaryCategory.label}")
                                if (result.secondaryCategories.isNotEmpty()) {
                                    appendLine("Additional Categories: ${result.secondaryCategories.joinToString { it.label }}")
                                }
                                appendLine("Method: ${result.detectionMethod} (never visited)")
                            }
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("ScamShield URL Report", summary))
                            Toast.makeText(context, "URL report summary copied", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            EmptyPlaceholderSpacer(height = 24.dp)
        }
    }
}

@Composable
private fun UrlResultContent(
    result: UrlAnalysisResult,
    onCopySummary: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ThreatCategoryBanner(
            primaryLabel = result.primaryCategory.label,
            primaryIcon = result.primaryCategory.icon(),
            primaryAccent = result.primaryCategory.accentColor(),
            secondaryCategories = result.secondaryCategories.map { it.label to it.icon() },
            detectionMethod = result.detectionMethod,
            explanation = result.explanation,
            modifier = Modifier.testTag("url_result_card"),
            trailingAction = {
                IconButton(
                    onClick = onCopySummary,
                    modifier = Modifier.testTag("url_copy_result_button")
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

        if (result.isHttps) {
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
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(15.dp)
                )
                Text(
                    text = "HTTPS encrypts data in transit, but attackers also use HTTPS certificates. Never assume a site is safe just from the padlock.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Structural Feature Checks Matrix
        CyberSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            SectionHeading(
                title = "Structural Check Matrix",
                subtitle = "Local lexical analysis without DNS or HTTP fetches"
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                result.featureChecks.forEach { check ->
                    FeatureCheckRow(check = check)
                }
            }
        }

        // Flagged Indicators
        CyberSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            SectionHeading(
                title = "Detected Indicators",
                subtitle = "URL traits supporting this threat classification"
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (result.indicators.isEmpty()) {
                Text(
                    text = "No suspicious URL structure traits were triggered locally. Still verify unexpected senders.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RiskLowEmerald
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    result.indicators.forEach { indicator ->
                        ThreatIndicatorRow(indicator = indicator)
                    }
                }
            }
        }

        RecommendationsListCard(
            recommendations = result.recommendations,
            isThreat = result.primaryCategory.isThreat
        )
    }
}

@Composable
private fun FeatureCheckRow(check: UrlFeatureCheck) {
    val accent = check.status.accentColor()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DeepNavySurface)
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = check.name,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Text(
                text = check.note,
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(check.status.containerColor())
                .border(1.dp, check.status.borderColor(), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (check.status != CheckStatus.CLEAR) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = check.value,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
