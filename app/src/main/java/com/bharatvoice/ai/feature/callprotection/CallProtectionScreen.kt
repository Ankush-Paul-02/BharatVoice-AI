package com.bharatvoice.ai.feature.callprotection

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bharatvoice.ai.core.accessibility.assertiveLiveRegion
import com.bharatvoice.ai.core.accessibility.semanticHeading
import com.bharatvoice.ai.core.accessibility.seniorTouchTarget
import com.bharatvoice.ai.core.design.BharatVoiceDesign
import com.bharatvoice.ai.domain.model.CallAnalysisResult
import com.bharatvoice.ai.domain.model.CallDialoguePhase
import kotlinx.coroutines.delay

@Composable
fun CallProtectionScreen(
    callAnalysis: CallAnalysisResult?,
    dialoguePhase: CallDialoguePhase,
    spokenVerdictText: String,
    onReplayBothVoices: () -> Unit,
    onSwitchToFakeFraudCall: () -> Unit,
    onSwitchToSafeClinicCall: () -> Unit,
    onEndDemoCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    var elapsedSeconds by remember { mutableIntStateOf(1) }

    BackHandler(onBack = onEndDemoCall)

    LaunchedEffect(callAnalysis?.scenarioType) {
        elapsedSeconds = 1
        while (true) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "call_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "call_pulse_scale"
    )

    val isSafeCall = callAnalysis?.isSafe == true
    val verdictColor = if (isSafeCall) colors.success else colors.danger
    val verdictTint = if (isSafeCall) colors.successTint else colors.dangerTint
    val verdictBorder = if (isSafeCall) colors.successBorder else colors.dangerBorder

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("call_protection_screen"),
        containerColor = colors.canvasBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Surface(
                color = colors.cardSurface,
                border = BorderStroke(1.5.dp, colors.dangerBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = onEndDemoCall,
                        modifier = Modifier
                            .widthIn(max = 430.dp)
                            .fillMaxWidth()
                            .height(66.dp)
                            .seniorTouchTarget()
                            .testTag("end_demo_call_button")
                            .semantics {
                                contentDescription = "End Demo Call. Stops speech and vibration and returns home."
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.danger,
                            contentColor = colors.cardSurface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "End Demo Call • Call Kaatein",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 430.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header + Scenario Switcher (Test Fake Fraud Call vs Test Safe Call)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.accentTint,
                    border = BorderStroke(1.dp, colors.accentBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Prototype badge",
                                tint = colors.accent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Simulated Call-Analysis Prototype",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .semanticHeading()
                                        .testTag("call_screen_title")
                                )
                                Text(
                                    text = "Voice 1: Other Side Caller  →  Voice 2: BharatVoice Safe/Unsafe Verdict",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.secondaryText
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onSwitchToFakeFraudCall,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("switch_unsafe_call_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!isSafeCall) colors.danger else colors.cardSurface,
                                    contentColor = if (!isSafeCall) colors.cardSurface else colors.danger
                                )
                            ) {
                                Text(
                                    text = "🚨 Fake CBI Call",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = onSwitchToSafeClinicCall,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("switch_safe_call_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSafeCall) colors.success else colors.cardSurface,
                                    contentColor = if (isSafeCall) colors.cardSurface else colors.success
                                )
                            ) {
                                Text(
                                    text = "✅ Safe Clinic Call",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // STEP 1 CARD: FAKE CALLER VOICE FROM THE OTHER SIDE SPEAKING OUT LOUD
                val isCallerSpeaking = dialoguePhase == CallDialoguePhase.CALLER_SPEAKING
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCallerSpeaking) colors.warningTint else colors.cardSurface
                    ),
                    border = BorderStroke(
                        width = if (isCallerSpeaking) 2.5.dp else 1.5.dp,
                        color = if (isCallerSpeaking) colors.warning else colors.border
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .scale(if (isCallerSpeaking) pulseScale else 1.0f)
                                        .clip(CircleShape)
                                        .background(if (isSafeCall) colors.successTint else colors.dangerTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isCallerSpeaking) Icons.Default.RecordVoiceOver else Icons.Default.PhoneInTalk,
                                        contentDescription = "Caller voice",
                                        tint = if (isSafeCall) colors.success else colors.danger,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isCallerSpeaking) {
                                            "🎙 STEP 1 • CALLER SPEAKING NOW…"
                                        } else {
                                            "📞 STEP 1 • OTHER SIDE CALLER VOICE"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCallerSpeaking) colors.warning else colors.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = callAnalysis?.callerDisplay ?: "+91 140-882-0911",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.primaryText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            val mins = elapsedSeconds / 60
                            val secs = elapsedSeconds % 60
                            Text(
                                text = "%02d:%02d".format(mins, secs),
                                style = MaterialTheme.typography.labelMedium,
                                color = verdictColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = colors.subtleSurface
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Other Side Caller Voice Says Out Loud:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.secondaryText,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "\"${callAnalysis?.transcript.orEmpty()}\"",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.primaryText,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.testTag("call_transcript_text")
                                )
                            }
                        }
                    }
                }

                // STEP 2 CARD: BHARATVOICE AI SPOKEN VERDICT (SAFE vs UNSAFE) + INLINE END CALL BUTTON
                if (callAnalysis != null) {
                    val isAppSpeaking = dialoguePhase == CallDialoguePhase.APP_VERDICT_SPEAKING
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("call_fraud_warning_card")
                            .assertiveLiveRegion("${callAnalysis.headline}. $spokenVerdictText"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = verdictTint),
                        border = BorderStroke(2.5.dp, verdictColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // SAFE / UNSAFE Status Pill
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = verdictColor
                                ) {
                                    Text(
                                        text = callAnalysis.safetyBadgeText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.cardSurface,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }

                                if (isAppSpeaking) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.GraphicEq,
                                            contentDescription = null,
                                            tint = verdictColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "App Speaking…",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = verdictColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isSafeCall) Icons.Default.VerifiedUser else Icons.Default.GppBad,
                                    contentDescription = callAnalysis.headline,
                                    tint = verdictColor,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = callAnalysis.headline,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = verdictColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .semanticHeading()
                                        .testTag("call_warning_headline")
                                )
                            }

                            // What BharatVoice AI Speaks Out Loud after the Caller
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = colors.cardSurface,
                                border = BorderStroke(1.dp, verdictBorder)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "🔊 STEP 2 • BharatVoice AI Speaks Out Loud:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = verdictColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "\"$spokenVerdictText\"",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.primaryText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // PROMINENT INLINE END CALL BUTTON
                            Button(
                                onClick = onEndDemoCall,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .seniorTouchTarget()
                                    .testTag("inline_end_demo_call_button"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.danger,
                                    contentColor = colors.cardSurface
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CallEnd,
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "END DEMO CALL (Call Kaatein)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Replay Both Voices Button
                            OutlinedButton(
                                onClick = onReplayBothVoices,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .seniorTouchTarget()
                                    .testTag("call_speak_out_loud_button"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, verdictColor)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = verdictColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Replay: Caller Voice → App Verdict",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = verdictColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (callAnalysis.explanations.isNotEmpty()) {
                                Text(
                                    text = "Detected Fraud Reasons:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = verdictColor,
                                    fontWeight = FontWeight.Bold
                                )
                                callAnalysis.explanations.forEachIndexed { idx, reason ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.cardSurface,
                                        border = BorderStroke(1.dp, verdictBorder)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "${idx + 1}. ${reason.title}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = verdictColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = reason.explanation,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.primaryText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
