package com.bharatvoice.ai.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bharatvoice.ai.core.accessibility.politeLiveRegion
import com.bharatvoice.ai.core.accessibility.semanticHeading
import com.bharatvoice.ai.core.accessibility.seniorTouchTarget
import com.bharatvoice.ai.core.common.LocalizedPrompts
import com.bharatvoice.ai.core.common.VoiceInteractionState
import com.bharatvoice.ai.core.design.BharatVoiceDesign
import com.bharatvoice.ai.domain.model.Contact
import com.bharatvoice.ai.domain.model.ConversationEntry
import com.bharatvoice.ai.domain.model.SenderRole
import com.bharatvoice.ai.feature.scamshield.ScamShieldSection
import com.bharatvoice.ai.feature.settings.LanguageSelectorDialog
import com.bharatvoice.ai.feature.voice.BharatVoiceUiState
import com.bharatvoice.ai.feature.whatsapp.ContactSelectionCard
import com.bharatvoice.ai.feature.whatsapp.MessageCompositionCard
import com.bharatvoice.ai.feature.whatsapp.MessageConfirmationYellowCard
import com.bharatvoice.ai.feature.whatsapp.MessageSuccessGreenCard
import com.bharatvoice.ai.feature.whatsapp.MisheardConfirmationCard
import com.example.R

@Composable
fun HomeScreen(
    uiState: BharatVoiceUiState,
    onMicPressed: () -> Unit,
    onOpenLanguageSelector: () -> Unit,
    onCloseLanguageSelector: () -> Unit,
    onSelectLanguage: (com.bharatvoice.ai.core.common.SupportedLanguage) -> Unit,
    onToggleDemoSpeechMode: (Boolean) -> Unit,
    onReplayWelcome: () -> Unit,
    onSimulateScamSms: () -> Unit,
    onSimulateSafeSms: () -> Unit,
    onAnalyzeSms: () -> Unit,
    onDismissScamPanel: () -> Unit,
    onSimulateFakeCall: () -> Unit,
    onSimulateNoise: () -> Unit,
    onSelectContact: (Contact) -> Unit,
    onPresetCommand: (String) -> Unit,
    onConfirmSend: () -> Unit,
    onCancelAction: () -> Unit,
    onClearCompleted: () -> Unit,
    onConfirmMisheard: () -> Unit,
    onRetryMisheard: () -> Unit,
    onEditMisheard: () -> Unit,
    onTextFallbackChanged: (String) -> Unit,
    onSubmitTextFallback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    val strings = LocalizedPrompts.forLanguage(uiState.selectedLanguage)

    if (uiState.isLanguageSheetOpen) {
        LanguageSelectorDialog(
            selectedLanguage = uiState.selectedLanguage,
            useDemoSpeechMode = uiState.useDemoSpeechMode,
            onSelectLanguage = onSelectLanguage,
            onToggleDemoSpeechMode = onToggleDemoSpeechMode,
            onDismiss = onCloseLanguageSelector
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        containerColor = colors.canvasBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            VoiceBottomDock(
                interactionState = uiState.interactionState,
                micPrompt = strings.micPrompt,
                micListening = strings.micListening,
                textDraft = uiState.textFallbackDraft,
                onMicPressed = onMicPressed,
                onPresetCommand = onPresetCommand,
                onTextChanged = onTextFallbackChanged,
                onSubmitText = onSubmitTextFallback
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            // Centered 390x844-inspired frame while staying fluid on larger Android devices
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 430.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Minimal Apple-inspired Header
                item(key = "header") {
                    HomeHeader(
                        languageLabel = uiState.selectedLanguage.displayName,
                        onOpenLanguageSelector = onOpenLanguageSelector
                    )
                }

                // 2. Three Demo Controls
                item(key = "demo_controls") {
                    DemoControlsSection(
                        onSimulateScamSms = onSimulateScamSms,
                        onSimulateFakeCall = onSimulateFakeCall,
                        onSimulateNoise = onSimulateNoise
                    )
                }

                // 3. Calm Welcome Card
                item(key = "welcome_card") {
                    WelcomeCard(
                        heading = strings.welcomeHeading,
                        supporting = strings.welcomeSupporting,
                        onReplayWelcome = onReplayWelcome
                    )
                }

                // 4. Current Assistant State & Live Transcript Banner
                item(key = "state_banner") {
                    AssistantStateBanner(
                        interactionState = uiState.interactionState,
                        liveTranscript = uiState.liveUserTranscript,
                        latestResponse = uiState.latestAssistantResponse
                    )
                }

                // 5. Contextual Workflow Cards (WhatsApp / Confirmation / Success / Misheard)
                item(key = "workflow_stage") {
                    when (val state = uiState.interactionState) {
                        is VoiceInteractionState.Clarification.ContactSelection -> {
                            ContactSelectionCard(
                                prompt = state.prompt,
                                candidates = state.candidates,
                                onSelectContact = onSelectContact,
                                onCancel = onCancelAction
                            )
                        }

                        is VoiceInteractionState.Clarification.MessageComposition -> {
                            MessageCompositionCard(
                                selectedContact = state.selectedContact,
                                prompt = state.prompt,
                                onQuickSampleMessage = onPresetCommand,
                                onCancel = onCancelAction
                            )
                        }

                        is VoiceInteractionState.Clarification.MisheardConfirmation -> {
                            MisheardConfirmationCard(
                                recognizedText = state.recognizedText,
                                onConfirmYes = onConfirmMisheard,
                                onTryAgain = onRetryMisheard,
                                onEditText = onEditMisheard
                            )
                        }

                        is VoiceInteractionState.Confirmation -> {
                            MessageConfirmationYellowCard(
                                recipient = state.recipient,
                                messageBody = state.messageBody,
                                spokenPrompt = state.spokenPrompt,
                                onConfirmSend = onConfirmSend,
                                onCancelSend = onCancelAction
                            )
                        }

                        is VoiceInteractionState.Completed -> {
                            MessageSuccessGreenCard(
                                headline = state.headline,
                                detail = state.detail,
                                recipientName = state.recipientName,
                                messageBody = state.messageBody,
                                onDone = onClearCompleted
                            )
                        }

                        else -> Unit
                    }
                }

                // 6. Scam Shield SMS Preview & Analysis Section (when active)
                if (uiState.activeSmsPreview != null) {
                    item(key = "scam_shield") {
                        ScamShieldSection(
                            smsPreview = uiState.activeSmsPreview,
                            analysisResult = uiState.scamAnalysisResult,
                            onAnalyzeSms = onAnalyzeSms,
                            onTrySafeSms = onSimulateSafeSms,
                            onDismiss = onDismissScamPanel
                        )
                    }
                }

                // 7. Quick Feature Shortcut Card (guided WhatsApp demo sentence)
                item(key = "feature_shortcut") {
                    WhatsAppShortcutBanner(
                        onRunFullDemoCommand = {
                            onPresetCommand("WhatsApp kholo aur Ramesh ko message bhejo.")
                        }
                    )
                }

                // 8. Conversation History
                if (uiState.conversationHistory.isNotEmpty()) {
                    item(key = "history_header") {
                        Text(
                            text = "Conversation",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.secondaryText,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .semanticHeading()
                        )
                    }

                    items(
                        items = uiState.conversationHistory.takeLast(8),
                        key = { it.id }
                    ) { entry ->
                        ConversationBubble(entry = entry)
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    languageLabel: String,
    onOpenLanguageSelector: () -> Unit
) {
    val colors = BharatVoiceDesign.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_bharatvoice_logo_1795787288010),
                contentDescription = "BharatVoice AI logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .testTag("app_logo")
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "BharatVoice AI",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primaryText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semanticHeading()
                )
                Text(
                    text = "Your Voice, Your Access.",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            onClick = onOpenLanguageSelector,
            modifier = Modifier
                .seniorTouchTarget()
                .testTag("language_selector_button")
                .semantics { contentDescription = "Change language. Current language is $languageLabel." },
            shape = RoundedCornerShape(18.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.5.dp, colors.border)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = languageLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun DemoControlsSection(
    onSimulateScamSms: () -> Unit,
    onSimulateFakeCall: () -> Unit,
    onSimulateNoise: () -> Unit
) {
    val colors = BharatVoiceDesign.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Safety & Demo Controls",
            style = MaterialTheme.typography.labelMedium,
            color = colors.secondaryText,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DemoControlPill(
                label = "Simulate Scam SMS",
                icon = Icons.Default.Shield,
                accentColor = colors.danger,
                bgColor = colors.dangerTint,
                borderColor = colors.dangerBorder,
                testTag = "demo_scam_sms_button",
                onClick = onSimulateScamSms,
                modifier = Modifier.weight(1f)
            )
            DemoControlPill(
                label = "Simulate Fake Call",
                icon = Icons.Default.PhoneInTalk,
                accentColor = colors.accent,
                bgColor = colors.accentTint,
                borderColor = colors.accentBorder,
                testTag = "demo_fake_call_button",
                onClick = onSimulateFakeCall,
                modifier = Modifier.weight(1f)
            )
            DemoControlPill(
                label = "Simulate Noise",
                icon = Icons.Default.GraphicEq,
                accentColor = colors.warning,
                bgColor = colors.warningTint,
                borderColor = colors.warningBorder,
                testTag = "demo_noise_button",
                onClick = onSimulateNoise,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DemoControlPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: androidx.compose.ui.graphics.Color,
    bgColor: androidx.compose.ui.graphics.Color,
    borderColor: androidx.compose.ui.graphics.Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .seniorTouchTarget()
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WelcomeCard(
    heading: String,
    supporting: String,
    onReplayWelcome: () -> Unit
) {
    val colors = BharatVoiceDesign.colors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("welcome_card"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.primaryText,
                    modifier = Modifier
                        .weight(1f)
                        .semanticHeading()
                        .testTag("welcome_heading")
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onReplayWelcome,
                    modifier = Modifier
                        .seniorTouchTarget()
                        .clip(CircleShape)
                        .background(colors.accentTint)
                        .testTag("replay_welcome_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Listen to welcome greeting again",
                        tint = colors.accent,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = supporting,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.secondaryText,
                modifier = Modifier.testTag("welcome_supporting")
            )
        }
    }
}

@Composable
private fun AssistantStateBanner(
    interactionState: VoiceInteractionState,
    liveTranscript: String,
    latestResponse: String
) {
    val colors = BharatVoiceDesign.colors

    val (stateLabel, bgColor, borderColor, textColor) = when (interactionState) {
        is VoiceInteractionState.Idle ->
            Quad("Ready to listen", colors.cardSurface, colors.border, colors.secondaryText)

        is VoiceInteractionState.Listening ->
            Quad("Listening… Speak calmly", colors.accentTint, colors.accent, colors.accent)

        is VoiceInteractionState.Processing ->
            Quad("Understanding your request…", colors.accentTint, colors.accentBorder, colors.accent)

        is VoiceInteractionState.Clarification ->
            Quad("Need quick confirmation", colors.accentTint, colors.accent, colors.accent)

        is VoiceInteractionState.Confirmation ->
            Quad("Waiting for your confirmation", colors.confirmationBg, colors.confirmationBorder, colors.confirmationText)

        is VoiceInteractionState.Executing ->
            Quad("Completing simulated action…", colors.accentTint, colors.accent, colors.accent)

        is VoiceInteractionState.Completed ->
            Quad("Completed", colors.successTint, colors.success, colors.success)

        is VoiceInteractionState.LowConfidence ->
            Quad("Low audio clarity — Action paused", colors.warningTint, colors.warning, colors.warning)

        is VoiceInteractionState.MicrophoneError ->
            Quad("Microphone notice — Text input ready", colors.warningTint, colors.warning, colors.warning)

        is VoiceInteractionState.Cancelled ->
            Quad("Action cancelled", colors.subtleSurface, colors.border, colors.secondaryText)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("assistant_state_card")
            .politeLiveRegion("$stateLabel. $latestResponse"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (interactionState) {
                    is VoiceInteractionState.Processing, is VoiceInteractionState.Executing -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 3.dp,
                            color = colors.accent
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    is VoiceInteractionState.LowConfidence -> {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = "Low confidence warning",
                            tint = colors.warning,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    is VoiceInteractionState.MicrophoneError -> {
                        Icon(
                            imageVector = Icons.Default.MicOff,
                            contentDescription = "Microphone fallback notice",
                            tint = colors.warning,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    else -> Unit
                }
                Text(
                    text = stateLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("assistant_state_label")
                )
            }

            if (liveTranscript.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "You said: \"$liveTranscript\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText,
                    modifier = Modifier.testTag("live_user_transcript")
                )
            }

            if (latestResponse.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = latestResponse,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.primaryText,
                    modifier = Modifier.testTag("latest_assistant_response")
                )
            }
        }
    }
}

@Composable
private fun WhatsAppShortcutBanner(
    onRunFullDemoCommand: () -> Unit
) {
    val colors = BharatVoiceDesign.colors
    Surface(
        onClick = onRunFullDemoCommand,
        modifier = Modifier
            .fillMaxWidth()
            .seniorTouchTarget()
            .testTag("whatsapp_guided_shortcut"),
        shape = RoundedCornerShape(20.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Try Guided WhatsApp Demo",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "\"WhatsApp kholo aur Ramesh ko message bhejo.\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.primaryText
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Run WhatsApp Ramesh message demo",
                tint = colors.accent,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun ConversationBubble(entry: ConversationEntry) {
    val colors = BharatVoiceDesign.colors
    val isUser = entry.role == SenderRole.USER
    val bgColor = when (entry.role) {
        SenderRole.USER -> colors.accent
        SenderRole.ASSISTANT -> colors.cardSurface
        SenderRole.SYSTEM -> colors.subtleSurface
    }
    val textColor = if (isUser) colors.cardSurface else colors.primaryText
    val label = when (entry.role) {
        SenderRole.USER -> "You • ${entry.timestampLabel}"
        SenderRole.ASSISTANT -> "BharatVoice AI • ${entry.timestampLabel}"
        SenderRole.SYSTEM -> "Demo Event • ${entry.timestampLabel}"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(20.dp),
            color = bgColor,
            border = if (isUser) null else BorderStroke(1.dp, colors.border)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUser) colors.cardSurface.copy(alpha = 0.85f) else colors.secondaryText,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceBottomDock(
    interactionState: VoiceInteractionState,
    micPrompt: String,
    micListening: String,
    textDraft: String,
    onMicPressed: () -> Unit,
    onPresetCommand: (String) -> Unit,
    onTextChanged: (String) -> Unit,
    onSubmitText: () -> Unit
) {
    val colors = BharatVoiceDesign.colors
    val isListening = interactionState is VoiceInteractionState.Listening

    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val outerScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isListening) 1.18f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_outer_scale"
    )

    Surface(
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 430.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Preset command chips
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chips = listOf(
                        "WhatsApp kholo" to "chip_whatsapp_kholo",
                        "Message bhejo" to "chip_message_bhejo",
                        "Bank message check karo" to "chip_bank_check",
                        "Madad chahiye" to "chip_madad"
                    )
                    chips.forEach { (label, tag) ->
                        Surface(
                            onClick = { onPresetCommand(label) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag(tag),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.subtleSurface,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primaryText,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Prominent 96dp circular Microphone button with subtle pulsing ring
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(112.dp)
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isListening,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .scale(outerScale)
                                .clip(CircleShape)
                                .background(colors.accent.copy(alpha = 0.22f))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(if (isListening) colors.danger else colors.accent)
                            .clickable(onClick = onMicPressed)
                            .testTag("mic_button")
                            .semantics {
                                contentDescription = if (isListening) {
                                    "Stop listening"
                                } else {
                                    "$micPrompt. Microphone button."
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = null,
                            tint = colors.cardSurface,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Text(
                    text = if (isListening) micListening else micPrompt,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isListening) colors.danger else colors.primaryText,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(top = 4.dp, bottom = 10.dp)
                        .testTag("mic_button_label")
                )

                // Large-font text input fallback (always accessible if mic is denied or noisy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = textDraft,
                        onValueChange = onTextChanged,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("text_fallback_input"),
                        placeholder = {
                            Text(
                                text = "Type command in large font…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.primaryText),
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSubmitText() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.border,
                            focusedContainerColor = colors.canvasBackground,
                            unfocusedContainerColor = colors.canvasBackground
                        )
                    )
                    Button(
                        onClick = onSubmitText,
                        modifier = Modifier
                            .seniorTouchTarget()
                            .testTag("text_fallback_send_button")
                            .semantics { contentDescription = "Send typed command" },
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.cardSurface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
