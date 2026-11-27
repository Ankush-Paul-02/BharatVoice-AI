package com.bharatvoice.ai.feature.scamshield

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bharatvoice.ai.core.accessibility.assertiveLiveRegion
import com.bharatvoice.ai.core.accessibility.semanticHeading
import com.bharatvoice.ai.core.accessibility.seniorTouchTarget
import com.bharatvoice.ai.core.design.BharatVoiceDesign
import com.bharatvoice.ai.domain.model.RiskLevel
import com.bharatvoice.ai.domain.model.ScamAnalysisResult
import com.bharatvoice.ai.domain.model.SmsPreview

@Composable
fun ScamShieldSection(
    smsPreview: SmsPreview,
    analysisResult: ScamAnalysisResult?,
    onAnalyzeSms: () -> Unit,
    onTrySafeSms: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("scam_shield_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Realistic SMS Preview Card (links are strictly non-clickable for senior safety)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sms_preview_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
            border = BorderStroke(1.5.dp, colors.border)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Sms,
                            contentDescription = "Simulated SMS preview",
                            tint = colors.accent,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = smsPreview.sender,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = smsPreview.receivedTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryText
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .seniorTouchTarget()
                            .testTag("dismiss_scam_panel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close SMS preview",
                            tint = colors.secondaryText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.subtleSurface
                ) {
                    Text(
                        text = smsPreview.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.primaryText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .testTag("sms_preview_body")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onAnalyzeSms,
                    modifier = Modifier
                        .fillMaxWidth()
                        .seniorTouchTarget()
                        .testTag("analyze_sms_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.cardSurface
                    )
                ) {
                    Text(
                        text = "Yeh bank message asli hai kya?",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onTrySafeSms,
                    modifier = Modifier
                        .fillMaxWidth()
                        .seniorTouchTarget()
                        .testTag("load_safe_bank_sms_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Text(
                        text = "Compare with Normal Bank SMS",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondaryText
                    )
                }
            }
        }

        // Analysis Result Card
        if (analysisResult != null) {
            val isDanger = analysisResult.riskLevel == RiskLevel.HIGH_RISK
            val isCaution = analysisResult.riskLevel == RiskLevel.CAUTION

            val containerColor = when {
                isDanger -> colors.dangerTint
                isCaution -> colors.warningTint
                else -> colors.successTint
            }
            val borderColor = when {
                isDanger -> colors.danger
                isCaution -> colors.warning
                else -> colors.success
            }
            val headlineColor = borderColor
            val icon = when {
                isDanger -> Icons.Default.GppBad
                isCaution -> Icons.Default.Warning
                else -> Icons.Default.VerifiedUser
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scam_analysis_result_card")
                    .assertiveLiveRegion("${analysisResult.headline}. ${analysisResult.summary}"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = containerColor),
                border = BorderStroke(2.dp, borderColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = icon,
                            contentDescription = analysisResult.headline,
                            tint = headlineColor,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = analysisResult.headline,
                            style = MaterialTheme.typography.titleLarge,
                            color = headlineColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .semanticHeading()
                                .testTag("scam_result_headline")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = analysisResult.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.primaryText
                    )

                    if (analysisResult.indicators.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        analysisResult.indicators.forEachIndexed { idx, indicator ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = colors.cardSurface,
                                border = BorderStroke(1.dp, borderColor.copy(alpha = 0.35f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "${idx + 1}. ${indicator.title}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = headlineColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = indicator.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.primaryText
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = analysisResult.safetyNote,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondaryText
                    )
                }
            }
        }
    }
}
