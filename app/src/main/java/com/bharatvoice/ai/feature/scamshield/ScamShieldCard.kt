package com.bharatvoice.ai.feature.scamshield

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.PhonelinkSetup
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
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = borderColor
                        ) {
                            Text(
                                text = analysisResult?.safetyBadgeText ?: "SMS CHECK",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cardSurface,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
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
                        contentDescription = "Close Scam Shield detail",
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
                            text = "SMS from ${smsPreview.sender} • ${smsPreview.receivedTime}",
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
                            text = "🔊 What BharatVoice Speaks Out Loud:",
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
                                text = "Why this SMS is UNSAFE (${analysisResult.indicators.size} Red Flags):",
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
                    text = "Speak Result Out Loud (Aawaz Sunein)",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

/**
 * Today's SMS Inbox Card listing all of Today's SMS messages and clearly marking each one as
 * SAFE (green badge) or UNSAFE (red badge), with one-tap spoken voice explanation and real device SMS scan.
 */
@Composable
fun TodaysSmsInboxCard(
    todaysSmsResults: List<ScamAnalysisResult>,
    selectedSmsId: String?,
    onSelectSmsItem: (ScamAnalysisResult) -> Unit,
    onSpeakSummaryOutLoud: () -> Unit,
    onScanRealDeviceSms: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    val safeCount = todaysSmsResults.count { it.isSafe }
    val unsafeCount = todaysSmsResults.size - safeCount

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("todays_sms_inbox_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        border = BorderStroke(1.dp, colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SCAM SHIELD • TODAY'S INBOX",
                style = MaterialTheme.typography.labelSmall,
                color = androidx.compose.ui.graphics.Color(0xFFF56300),
                fontWeight = FontWeight.Bold
            )

            // Apple Store Two-Tone Title
            Text(
                text = androidx.compose.ui.text.buildAnnotatedString {
                    pushStyle(
                        androidx.compose.ui.text.SpanStyle(
                            color = colors.primaryText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    append("Today's SMS. ")
                    pop()
                    pushStyle(
                        androidx.compose.ui.text.SpanStyle(
                            color = colors.secondaryText,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    append("Marked Safe or Unsafe.")
                    pop()
                },
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semanticHeading()
            )

            Text(
                text = "Tap any SMS below to hear BharatVoice AI announce whether it is safe or a scam out loud.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryText
            )

            // SAFE vs UNSAFE Count Summary Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.dangerTint
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GppBad,
                            contentDescription = null,
                            tint = colors.danger,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$unsafeCount UNSAFE 🚨",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.danger,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.successTint
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = colors.success,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$safeCount SAFE ✅",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.success,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Action Buttons: Speak Summary Out Loud + Scan Real Phone SMS (Apple Pill Style)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSpeakSummaryOutLoud,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("speak_todays_sms_summary_button"),
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.cardSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Speak All",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onScanRealDeviceSms,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("scan_real_device_sms_button"),
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhonelinkSetup,
                        contentDescription = null,
                        tint = colors.primaryText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Scan Phone SMS",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Individual Today's SMS Rows Marked SAFE or UNSAFE
            todaysSmsResults.forEachIndexed { index, item ->
                val isSafe = item.isSafe
                val badgeBg = if (isSafe) colors.success else colors.danger
                val cardBg = if (isSafe) colors.successTint else colors.dangerTint
                val cardBorder = if (isSafe) colors.successBorder else colors.dangerBorder
                val isSelected = item.sms.id == selectedSmsId

                Surface(
                    onClick = { onSelectSmsItem(item) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .seniorTouchTarget()
                        .testTag("todays_sms_row_$index"),
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(
                        width = if (isSelected) 2.5.dp else 1.5.dp,
                        color = if (isSelected) badgeBg else cardBorder
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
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
                                    imageVector = if (isSafe) Icons.Default.VerifiedUser else Icons.Default.GppBad,
                                    contentDescription = item.safetyBadgeText,
                                    tint = badgeBg,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = item.sms.sender,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.primaryText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.sms.receivedTime,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.secondaryText
                                    )
                                }
                            }

                            // SAFE / UNSAFE Badge + Speaker Icon
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = badgeBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isSafe) "SAFE ✅" else "UNSAFE 🚨",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.cardSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = item.sms.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.primaryText
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isSafe) {
                                    "✓ No phishing link or OTP request"
                                } else {
                                    "⚠ ${item.indicators.joinToString(" • ") { it.title }}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeBg,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Tap to hear out loud",
                                tint = badgeBg,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
