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
import androidx.compose.ui.graphics.Color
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
    val verdictBorder = if (isSafeCall) colors.successBorder else colors.dangerBorder

    val appleDarkBg = Color(0xFF1D1D1F)
    val appleDarkInner = Color(0xFF2C2C2E)
    val appleOrangeEyebrow = Color(0xFFF56300)
    val appleWhite = Color(0xFFF5F5F7)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("call_protection_screen"),
        containerColor = colors.canvasBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.border),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(14.dp)) {
                        Button(
                            onClick = onEndDemoCall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .seniorTouchTarget()
                                .testTag("end_demo_call_button")
                                .semantics {
                                    contentDescription = "End Demo Call. Stops speech and vibration and returns home."
                                },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.danger,
                                contentColor = colors.cardSurface
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallEnd,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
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
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Apple Store Two-Tone Hero Header + Scenario Switcher
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = androidx.compose.ui.text.buildAnnotatedString {
                            pushStyle(
                                androidx.compose.ui.text.SpanStyle(
                                    color = colors.primaryText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            append("Call Guard. ")
                            pop()
                            pushStyle(
                                androidx.compose.ui.text.SpanStyle(
                                    color = colors.secondaryText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            append("Real-time two-voice scam call protection.")
                            pop()
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier
                            .semanticHeading()
                            .testTag("call_screen_title")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSwitchToFakeFraudCall,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("switch_unsafe_call_button"),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isSafeCall) colors.danger else colors.cardSurface,
                                contentColor = if (!isSafeCall) colors.cardSurface else colors.primaryText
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
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSafeCall) colors.success else colors.cardSurface,
                                contentColor = if (isSafeCall) colors.cardSurface else colors.primaryText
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

                // STEP 1 CARD: APPLE PRO DARK BENTO CARD FOR OTHER SIDE CALLER VOICE
                val isCallerSpeaking = dialoguePhase == CallDialoguePhase.CALLER_SPEAKING
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = appleDarkBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                        .size(46.dp)
                                        .scale(if (isCallerSpeaking) pulseScale else 1.0f)
                                        .clip(CircleShape)
                                        .background(appleDarkInner),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isCallerSpeaking) Icons.Default.RecordVoiceOver else Icons.Default.PhoneInTalk,
                                        contentDescription = "Caller voice",
                                        tint = appleOrangeEyebrow,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isCallerSpeaking) {
                                            "STEP 1 • CALLER SPEAKING NOW"
                                        } else {
                                            "STEP 1 • OTHER SIDE CALLER VOICE"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = appleOrangeEyebrow,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = callAnalysis?.callerDisplay ?: "+91 140-882-0911",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = appleWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            val mins = elapsedSeconds / 60
                            val secs = elapsedSeconds % 60
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = appleDarkInner
                            ) {
                                Text(
                                    text = "%02d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFF6961),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = appleDarkInner
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Other Side Caller Voice Says Out Loud:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA1A1A6),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "“${callAnalysis?.transcript.orEmpty()}”",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = appleWhite,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.testTag("call_transcript_text")
                                )
                            }
                        }
                    }
                }

                // STEP 2 CARD: APPLE PURE WHITE BENTO CARD FOR BHARATVOICE AI SPOKEN VERDICT + INLINE END CALL
                if (callAnalysis != null) {
                    val isAppSpeaking = dialoguePhase == CallDialoguePhase.APP_VERDICT_SPEAKING
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("call_fraud_warning_card")
                            .assertiveLiveRegion("${callAnalysis.headline}. $spokenVerdictText"),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                        border = BorderStroke(2.dp, verdictBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // SAFE / UNSAFE Status Pill
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = verdictColor
                                ) {
                                    Text(
                                        text = callAnalysis.safetyBadgeText,
                                        style = MaterialTheme.typography.labelSmall,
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
                                    modifier = Modifier.size(32.dp)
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
                                shape = RoundedCornerShape(18.dp),
                                color = colors.subtleSurface
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "STEP 2 • BHARATVOICE AI SPEAKS OUT LOUD",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "“$spokenVerdictText”",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.primaryText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // PROMINENT INLINE END CALL PILL BUTTON
                            Button(
                                onClick = onEndDemoCall,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .seniorTouchTarget()
                                    .testTag("inline_end_demo_call_button"),
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.danger,
                                    contentColor = colors.cardSurface
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CallEnd,
                                    contentDescription = null,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "END DEMO CALL (Call Kaatein)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Replay Both Voices Pill Button
                            OutlinedButton(
                                onClick = onReplayBothVoices,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .seniorTouchTarget()
                                    .testTag("call_speak_out_loud_button"),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, colors.border)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = colors.primaryText,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Replay: Caller Voice → App Verdict",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primaryText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (callAnalysis.explanations.isNotEmpty()) {
                                callAnalysis.explanations.forEachIndexed { idx, reason ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = colors.subtleSurface
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = "${idx + 1}. ${reason.title}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.primaryText,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = reason.explanation,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.secondaryText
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
