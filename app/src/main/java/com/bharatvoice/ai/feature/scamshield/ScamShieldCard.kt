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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
    onSpeakWarningOutLoud: () -> Unit,
    onTrySafeSms: () -> Unit,
    onTryScamSms: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    val isScam = analysisResult?.riskLevel == RiskLevel.HIGH_RISK
    val isCaution = analysisResult?.riskLevel == RiskLevel.CAUTION

    val containerColor = when {
        isScam -> colors.dangerTint
        isCaution -> colors.warningTint
        analysisResult != null -> colors.successTint
        else -> colors.cardSurface
    }
    val borderColor = when {
        isScam -> colors.danger
        isCaution -> colors.warning
        analysisResult != null -> colors.success
        else -> colors.border
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("scam_shield_section")
            .assertiveLiveRegion(
                "${analysisResult?.headline.orEmpty()}. ${analysisResult?.summary.orEmpty()}"
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(2.5.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar: Prototype Feature Label + Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = when {
                            isScam -> Icons.Default.GppBad
                            isCaution -> Icons.Default.Warning
                            else -> Icons.Default.VerifiedUser
                        },
                        contentDescription = null,
                        tint = borderColor,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "SCAM SHIELD • SMS DEMO",
                            style = MaterialTheme.typography.labelSmall,
                            color = borderColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = analysisResult?.headline ?: "Bank SMS Check",
                            style = MaterialTheme.typography.titleLarge,
                            color = borderColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .semanticHeading()
                                .testTag("scam_result_headline")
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
                        contentDescription = "Close Scam Shield demo",
                        tint = colors.secondaryText
                    )
                }
            }

            // STEP 1: The Received SMS Preview Box
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sms_preview_card"),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Sms,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Step 1 • SMS Received from ${smsPreview.sender}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "\"${smsPreview.body}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.primaryText,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.testTag("sms_preview_body")
                    )
                }
            }

            // STEP 2: Spoken Warning & Simple 3-Point Explanation
            if (analysisResult != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scam_analysis_result_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.5.dp, borderColor.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Step 2 • What BharatVoice Speaks Out Loud:",
                            style = MaterialTheme.typography.labelMedium,
                            color = borderColor,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"${analysisResult.summary}\"",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.primaryText,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (analysisResult.indicators.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "3 Red Flags Found in This SMS:",
                                style = MaterialTheme.typography.labelMedium,
                                color = borderColor,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            analysisResult.indicators.forEachIndexed { idx, indicator ->
                                Text(
                                    text = "• ${idx + 1}. ${indicator.title}: ${indicator.explanation}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.primaryText,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Big "Speak Out Loud" Button so evaluator hears it anytime
            Button(
                onClick = onSpeakWarningOutLoud,
                modifier = Modifier
                    .fillMaxWidth()
                    .seniorTouchTarget()
                    .testTag("analyze_sms_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = borderColor,
                    contentColor = colors.cardSurface
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Speak Result Out Loud (Aawaz Mein Sunein)",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Toggle between Scam SMS & Normal Safe Bank SMS for easy evaluator comparison
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isScam) {
                    OutlinedButton(
                        onClick = onTrySafeSms,
                        modifier = Modifier
                            .fillMaxWidth()
                            .seniorTouchTarget()
                            .testTag("load_safe_bank_sms_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, colors.success)
                    ) {
                        Text(
                            text = "✅ Test Safe Bank SMS (Compare)",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.success,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onTryScamSms,
                        modifier = Modifier
                            .fillMaxWidth()
                            .seniorTouchTarget()
                            .testTag("load_scam_bank_sms_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, colors.danger)
                    ) {
                        Text(
                            text = "🚨 Test Fake KYC Scam SMS",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.danger,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
