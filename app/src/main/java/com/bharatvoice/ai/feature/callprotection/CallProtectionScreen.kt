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
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bharatvoice.ai.core.accessibility.assertiveLiveRegion
import com.bharatvoice.ai.core.accessibility.semanticHeading
import com.bharatvoice.ai.core.accessibility.seniorTouchTarget
import com.bharatvoice.ai.core.design.BharatVoiceDesign
import com.bharatvoice.ai.domain.model.CallAnalysisResult
import kotlinx.coroutines.delay

@Composable
fun CallProtectionScreen(
    callAnalysis: CallAnalysisResult?,
    spokenWarningText: String,
    onSpeakWarningOutLoud: () -> Unit,
    onEndDemoCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    var elapsedSeconds by remember { mutableIntStateOf(12) }

    BackHandler(onBack = onEndDemoCall)

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "call_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "call_pulse_scale"
    )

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
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = onEndDemoCall,
                        modifier = Modifier
                            .widthIn(max = 430.dp)
                            .fillMaxWidth()
                            .height(68.dp)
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
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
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
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Header Bar with Title + Instant End Call Button
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.accentTint,
                    border = BorderStroke(1.dp, colors.accentBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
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
                                    text = "Demo only — no real phone call audio accessed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.secondaryText
                                )
                            }
                        }
                    }
                }

                // Prominent Red Fraud Warning Card AT THE VERY TOP + INLINE END CALL BUTTON
                if (callAnalysis != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("call_fraud_warning_card")
                            .assertiveLiveRegion("${callAnalysis.headline}. ${callAnalysis.advisory}"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.dangerTint),
                        border = BorderStroke(2.5.dp, colors.danger)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.GppBad,
                                    contentDescription = callAnalysis.headline,
                                    tint = colors.danger,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "🚨 ${callAnalysis.headline}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.danger,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .semanticHeading()
                                            .testTag("call_warning_headline")
                                    )
                                    Text(
                                        text = "Nakli CBI Digital Arrest Scam Call",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.dangerDark,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // INLINE PROMINENT END CALL BUTTON (impossible to miss even without scrolling)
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

                            Spacer(modifier = Modifier.height(10.dp))

                            // Speak Warning Out Loud Button
                            OutlinedButton(
                                onClick = onSpeakWarningOutLoud,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .seniorTouchTarget()
                                    .testTag("call_speak_out_loud_button"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, colors.danger)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = colors.danger,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Speak Warning Out Loud (Aawaz Sunein)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.danger,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Why this call is dangerous (3 Warning Signs):",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.dangerDark,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            callAnalysis.explanations.forEachIndexed { idx, reason ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.cardSurface,
                                    border = BorderStroke(1.dp, colors.dangerBorder)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "${idx + 1}. ${reason.title}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.dangerDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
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

                // Simulated Caller Transcript Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                    border = BorderStroke(1.5.dp, colors.border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .scale(pulseScale)
                                    .clip(CircleShape)
                                    .background(colors.dangerTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhoneInTalk,
                                    contentDescription = "Active simulated call",
                                    tint = colors.danger,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = callAnalysis?.callerDisplay ?: "+91 140-882-0911 (Simulated Caller)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.primaryText,
                                    fontWeight = FontWeight.Bold
                                )
                                val mins = elapsedSeconds / 60
                                val secs = elapsedSeconds % 60
                                Text(
                                    text = "Simulated Call • %02d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.danger,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.subtleSurface
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "What the Fake Caller Says (Demo Transcript):",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.secondaryText,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "\"${callAnalysis?.transcript.orEmpty()}\"",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.primaryText,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.testTag("call_transcript_text")
                                )
                            }
                        }

                        if (spokenWarningText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "🔊 Speaking out loud: \"$spokenWarningText\"",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.secondaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
