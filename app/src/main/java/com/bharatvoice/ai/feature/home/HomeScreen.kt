package com.bharatvoice.ai.feature.home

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
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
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
import com.bharatvoice.ai.domain.model.ScamAnalysisResult
import com.bharatvoice.ai.domain.model.SenderRole
import com.bharatvoice.ai.feature.scamshield.ScamShieldSection
import com.bharatvoice.ai.feature.scamshield.TodaysSmsInboxCard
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
    onRepeatLatestOutLoud: () -> Unit,
    onSimulateScamSms: () -> Unit,
    onSimulateSafeSms: () -> Unit,
    onAnalyzeSms: () -> Unit,
    onDismissScamPanel: () -> Unit,
    onSelectSmsFromTodayList: (ScamAnalysisResult) -> Unit,
    onSpeakTodaysSmsSummary: () -> Unit,
    onScanRealDeviceSms: () -> Unit,
    onSimulateFakeCall: () -> Unit,
    onSimulateNoise: () -> Unit,
    onSelectContact: (Contact) -> Unit,
    onPickRealDeviceContact: () -> Unit,
    onSyncAllRealDeviceContacts: () -> Unit,
    onAddCustomRealContact: (String, String) -> Unit,
    onOpenRealWhatsAppOrSms: (Contact, String) -> Unit,
    onPresetCommand: (String) -> Unit,
    onConfirmSend: () -> Unit,
    onCancelAction: () -> Unit,
    onClearCompleted: () -> Unit,
    onConfirmMisheard: () -> Unit,
    onRetryMisheard: () -> Unit,
    onEditMisheard: () -> Unit,
    onToggleTextFallback: () -> Unit,
    onTextFallbackChanged: (String) -> Unit,
    onSubmitTextFallback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    val strings = LocalizedPrompts.forLanguage(uiState.selectedLanguage)
    val (showJudgeDialog, setShowJudgeDialog) = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(false)
    }

    if (showJudgeDialog) {
        JudgeRealDevicePopupDialog(
            onDismiss = { setShowJudgeDialog(false) }
        )
    }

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
            CleanVoiceBottomBar(
                interactionState = uiState.interactionState,
                micPrompt = strings.micPrompt,
                micListening = strings.micListening,
                showKeyboardInput = uiState.showTextFallbackInput,
                textDraft = uiState.textFallbackDraft,
                onMicPressed = onMicPressed,
                onRepeatOutLoud = onRepeatLatestOutLoud,
                onToggleKeyboard = onToggleTextFallback,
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Apple Store Top Header + Ribbon Banner + Editorial Split Hero
                item(key = "header") {
                    HomeHeader(
                        languageLabel = uiState.selectedLanguage.displayName,
                        onOpenLanguageSelector = onOpenLanguageSelector,
                        onReplayWelcome = onReplayWelcome,
                        onOpenJudgeDialog = { setShowJudgeDialog(true) }
                    )
                }

                // 2. Apple Store Category Icon Dock (One-Tap Prototype Demos)
                item(key = "demo_controls") {
                    DemoControlsSection(
                        onSimulateScamSms = onSimulateScamSms,
                        onSimulateFakeCall = onSimulateFakeCall,
                        onSimulateNoise = onSimulateNoise
                    )
                }

                // 3. ACTIVE SCAM SHIELD DETAIL CARD
                if (uiState.activeSmsPreview != null) {
                    item(key = "scam_shield") {
                        ScamShieldSection(
                            smsPreview = uiState.activeSmsPreview,
                            analysisResult = uiState.scamAnalysisResult,
                            onAnalyzeSms = onAnalyzeSms,
                            onSpeakWarningOutLoud = onRepeatLatestOutLoud,
                            onTrySafeSms = onSimulateSafeSms,
                            onTryScamSms = onSimulateScamSms,
                            onDismiss = onDismissScamPanel
                        )
                    }
                }

                // 4. ACTIVE WHATSAPP / REAL CONTACTS WORKFLOW STAGE
                item(key = "workflow_stage") {
                    when (val state = uiState.interactionState) {
                        is VoiceInteractionState.Clarification.ContactSelection -> {
                            ContactSelectionCard(
                                prompt = state.prompt,
                                candidates = state.candidates,
                                onSelectContact = onSelectContact,
                                onPickRealDeviceContact = onPickRealDeviceContact,
                                onSyncAllRealDeviceContacts = onSyncAllRealDeviceContacts,
                                onAddCustomRealContact = onAddCustomRealContact,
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
                                onOpenInRealWhatsAppOrSms = onOpenRealWhatsAppOrSms,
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

                // Apple Store Two-Tone Section Heading ("The latest. Take a look at what's new.")
                item(key = "latest_section_heading") {
                    Text(
                        text = androidx.compose.ui.text.buildAnnotatedString {
                            pushStyle(
                                androidx.compose.ui.text.SpanStyle(
                                    color = colors.primaryText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            append("Live Assistant. ")
                            pop()
                            pushStyle(
                                androidx.compose.ui.text.SpanStyle(
                                    color = colors.secondaryText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            append("Every response spoken out loud.")
                            pop()
                        },
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // 5. Apple Pro Dark Bento Card: Current Assistant State & Live Spoken Output
                item(key = "state_banner") {
                    AssistantStateBanner(
                        interactionState = uiState.interactionState,
                        welcomeHeading = strings.welcomeHeading,
                        liveTranscript = uiState.liveUserTranscript,
                        latestResponse = uiState.latestAssistantResponse,
                        onSpeakOutLoud = onRepeatLatestOutLoud,
                        onPresetCommand = onPresetCommand
                    )
                }

                // 6. TODAY'S SMS INBOX BENTO CARD (Lists Today's SMS and marks each as SAFE ✅ or UNSAFE 🚨)
                item(key = "todays_sms_inbox") {
                    TodaysSmsInboxCard(
                        todaysSmsResults = uiState.todaysSmsResults,
                        selectedSmsId = uiState.activeSmsPreview?.id,
                        onSelectSmsItem = onSelectSmsFromTodayList,
                        onSpeakSummaryOutLoud = onSpeakTodaysSmsSummary,
                        onScanRealDeviceSms = onScanRealDeviceSms
                    )
                }

                // 7. Quick Voice Command Chips & Real Contacts Messaging Bento Card
                item(key = "quick_commands") {
                    QuickCommandsCard(
                        onPresetCommand = onPresetCommand,
                        onPickRealDeviceContact = onPickRealDeviceContact
                    )
                }

                // 8. Calm Welcome Bento Card
                item(key = "welcome_card") {
                    WelcomeCard(
                        heading = strings.welcomeHeading,
                        supporting = strings.welcomeSupporting,
                        onReplayWelcome = onReplayWelcome
                    )
                }

                // 9. Recent Conversation History
                if (uiState.conversationHistory.isNotEmpty()) {
                    item(key = "history_header") {
                        Text(
                            text = "Recent Voice Log",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.secondaryText,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .semanticHeading()
                        )
                    }

                    items(
                        items = uiState.conversationHistory.takeLast(6),
                        key = { it.id }
                    ) { entry ->
                        ConversationBubble(entry = entry)
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    languageLabel: String,
    onOpenLanguageSelector: () -> Unit,
    onReplayWelcome: () -> Unit,
    onOpenJudgeDialog: () -> Unit
) {
    val colors = BharatVoiceDesign.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Apple Global Nav Bar Row
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("app_logo")
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "BharatVoice AI",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semanticHeading()
                    )
                    Text(
                        text = "Your Voice, Your Access.",
                        style = MaterialTheme.typography.labelSmall,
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
                shape = RoundedCornerShape(999.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = languageLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Apple Store White Announcement Ribbon Banner
        Surface(
            onClick = onOpenJudgeDialog,
            shape = RoundedCornerShape(16.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = androidx.compose.ui.text.buildAnnotatedString {
                    append("Built for Indian seniors 60–75 • Speaks out loud in your language. ")
                    pushStyle(
                        androidx.compose.ui.text.SpanStyle(
                            color = colors.accent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    append("See Judge Note ⊕")
                    pop()
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.primaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }

        // Apple Store Two-Tone Editorial Headline ("Store. The best way to buy the products you love.")
        Text(
            text = androidx.compose.ui.text.buildAnnotatedString {
                pushStyle(
                    androidx.compose.ui.text.SpanStyle(
                        color = colors.primaryText,
                        fontWeight = FontWeight.Bold
                    )
                )
                append("BharatVoice. ")
                pop()
                pushStyle(
                    androidx.compose.ui.text.SpanStyle(
                        color = colors.secondaryText,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                append("The simplest way to use your smartphone with your voice.")
                pop()
            },
            style = MaterialTheme.typography.headlineMedium
        )

        // Apple Store Specialist Links Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onReplayWelcome,
                shape = RoundedCornerShape(999.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "🔊 Hear Welcome ↗",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.accent,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
            Surface(
                onClick = onOpenJudgeDialog,
                shape = RoundedCornerShape(999.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier
                    .weight(1f)
                    .testTag("judge_device_info_button")
            ) {
                Text(
                    text = "⚖️ For Judges ↗",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.accent,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DemoControlPill(
                label = "Scam SMS",
                icon = Icons.Default.Shield,
                accentColor = colors.danger,
                bgColor = colors.dangerTint,
                borderColor = colors.border,
                testTag = "demo_scam_sms_button",
                onClick = onSimulateScamSms,
                modifier = Modifier.weight(1f)
            )
            DemoControlPill(
                label = "Fake Call",
                icon = Icons.Default.PhoneInTalk,
                accentColor = colors.accent,
                bgColor = colors.accentTint,
                borderColor = colors.border,
                testTag = "demo_fake_call_button",
                onClick = onSimulateFakeCall,
                modifier = Modifier.weight(1f)
            )
            DemoControlPill(
                label = "Noise Test",
                icon = Icons.Default.GraphicEq,
                accentColor = colors.warning,
                bgColor = colors.warningTint,
                borderColor = colors.border,
                testTag = "demo_noise_button",
                onClick = onSimulateNoise,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun JudgeRealDevicePopupDialog(
    onDismiss: () -> Unit
) {
    val colors = BharatVoiceDesign.colors
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("judge_real_device_dialog"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
            border = BorderStroke(1.5.dp, colors.border)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "FOR HACKATHON JUDGES",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.accent,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Real Android Device vs. Prototype Sandbox.",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primaryText,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.subtleSurface
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "1. 💬 WhatsApp & Real Contacts: Needs a real Android device with Contacts & WhatsApp installed (READ_CONTACTS + Intent).",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primaryText
                        )
                        Text(
                            text = "2. 📩 Real Today's SMS Inbox: Reading live SIM card SMS messages (Telephony.Sms.Inbox / READ_SMS) requires a physical Android phone. Prototype mode preloads 5 Today's SMS (3 SAFE ✅, 2 UNSAFE 🚨).",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primaryText
                        )
                        Text(
                            text = "3. 📞 Real Call Simulation: Live call audio & hardware haptic alerts require a real Android device; prototype mode runs our 2-Voice Call Simulation (Caller Voice → App Verdict).",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primaryText
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .seniorTouchTarget()
                        .testTag("judge_dialog_got_it_button"),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.cardSurface
                    )
                ) {
                    Text(
                        text = "Got It — Continue Demo",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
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
    val colors = BharatVoiceDesign.colors
    Surface(
        onClick = onClick,
        modifier = modifier
            .seniorTouchTarget()
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.primaryText,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Apple Store Pro Dark Bento Card (inspired by the black iPhone 18 Pro / MacBook Pro cards on apple.com/in/store)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssistantStateBanner(
    interactionState: VoiceInteractionState,
    welcomeHeading: String,
    liveTranscript: String,
    latestResponse: String,
    onSpeakOutLoud: () -> Unit,
    onPresetCommand: (String) -> Unit
) {
    val appleDarkBg = androidx.compose.ui.graphics.Color(0xFF1D1D1F)
    val appleDarkInner = androidx.compose.ui.graphics.Color(0xFF2C2C2E)
    val appleOrangeEyebrow = androidx.compose.ui.graphics.Color(0xFFF56300)
    val appleWhite = androidx.compose.ui.graphics.Color(0xFFF5F5F7)
    val appleSky = androidx.compose.ui.graphics.Color(0xFF64D2FF)

    val stateLabel = when (interactionState) {
        is VoiceInteractionState.Idle -> "BHARATVOICE AI • READY"
        is VoiceInteractionState.Listening -> "BHARATVOICE AI • LISTENING NOW"
        is VoiceInteractionState.Processing -> "BHARATVOICE AI • UNDERSTANDING"
        is VoiceInteractionState.Clarification -> "BHARATVOICE AI • WAITING FOR CHOICE"
        is VoiceInteractionState.Confirmation -> "BHARATVOICE AI • CONFIRM BEFORE SENDING"
        is VoiceInteractionState.Executing -> "BHARATVOICE AI • SENDING"
        is VoiceInteractionState.Completed -> "BHARATVOICE AI • COMPLETED"
        is VoiceInteractionState.LowConfidence -> "BHARATVOICE AI • LOW AUDIO CLARITY"
        is VoiceInteractionState.MicrophoneError -> "BHARATVOICE AI • USE BUTTONS OR TYPE"
        is VoiceInteractionState.Cancelled -> "BHARATVOICE AI • CANCELLED SAFELY"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("assistant_state_card")
            .politeLiveRegion("$stateLabel. $latestResponse"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = appleDarkBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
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
                    if (interactionState is VoiceInteractionState.Processing ||
                        interactionState is VoiceInteractionState.Executing
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = appleOrangeEyebrow
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = stateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = appleOrangeEyebrow,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("assistant_state_label")
                    )
                }

                Surface(
                    onClick = onSpeakOutLoud,
                    shape = RoundedCornerShape(999.dp),
                    color = appleDarkInner,
                    modifier = Modifier.testTag("speak_response_out_loud_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak out loud",
                            tint = appleWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sunein",
                            style = MaterialTheme.typography.labelSmall,
                            color = appleWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = welcomeHeading,
                style = MaterialTheme.typography.titleLarge,
                color = appleWhite,
                fontWeight = FontWeight.Bold
            )

            if (liveTranscript.isNotBlank()) {
                Text(
                    text = "You said: \"$liveTranscript\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = appleSky,
                    modifier = Modifier.testTag("live_user_transcript")
                )
            }

            if (latestResponse.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = appleDarkInner,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "“$latestResponse”",
                        style = MaterialTheme.typography.bodyLarge,
                        color = appleWhite,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .padding(16.dp)
                            .testTag("latest_assistant_response")
                    )
                }
            }

            // Dark Apple Chips inside the Pro Dark Bento Card
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                            .height(42.dp)
                            .testTag(tag),
                        shape = RoundedCornerShape(999.dp),
                        color = appleDarkInner
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = appleWhite,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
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
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        border = BorderStroke(1.dp, colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Text(
                text = "VOICE ACCESSIBILITY • BHARATVOICE AI",
                style = MaterialTheme.typography.labelSmall,
                color = colors.accent,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primaryText,
                    fontWeight = FontWeight.Bold,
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
                        .background(colors.subtleSurface)
                        .testTag("replay_welcome_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Listen to welcome greeting out loud",
                        tint = colors.accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = supporting,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText,
                modifier = Modifier.testTag("welcome_supporting")
            )
        }
    }
}

@Composable
private fun QuickCommandsCard(
    onPresetCommand: (String) -> Unit,
    onPickRealDeviceContact: () -> Unit
) {
    val colors = BharatVoiceDesign.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                text = "WHATSAPP & REAL CONTACTS",
                style = MaterialTheme.typography.labelSmall,
                color = colors.accent,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = androidx.compose.ui.text.buildAnnotatedString {
                    pushStyle(
                        androidx.compose.ui.text.SpanStyle(
                            color = colors.primaryText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    append("Guided Voice Messaging. ")
                    pop()
                    pushStyle(
                        androidx.compose.ui.text.SpanStyle(
                            color = colors.secondaryText,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    append("Always confirms before sending.")
                    pop()
                },
                style = MaterialTheme.typography.titleLarge
            )

            // Featured Guided WhatsApp Demo Pill Button (Apple Blue)
            Button(
                onClick = { onPresetCommand("WhatsApp kholo aur Ramesh ko message bhejo.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .seniorTouchTarget()
                    .testTag("whatsapp_guided_shortcut"),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.cardSurface
                )
            ) {
                Text(
                    text = "💬 “WhatsApp kholo aur Ramesh ko message bhejo.”",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Pick a Real Contact from the Android Phone directly
            Surface(
                onClick = onPickRealDeviceContact,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("home_pick_real_contact_button"),
                shape = RoundedCornerShape(999.dp),
                color = colors.subtleSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ContactPhone,
                        contentDescription = null,
                        tint = colors.primaryText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pick Real Phone Contact (App Contacts)",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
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
            Column(modifier = Modifier.padding(14.dp)) {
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

@Composable
private fun CleanVoiceBottomBar(
    interactionState: VoiceInteractionState,
    micPrompt: String,
    micListening: String,
    showKeyboardInput: Boolean,
    textDraft: String,
    onMicPressed: () -> Unit,
    onRepeatOutLoud: () -> Unit,
    onToggleKeyboard: () -> Unit,
    onTextChanged: (String) -> Unit,
    onSubmitText: () -> Unit
) {
    val colors = BharatVoiceDesign.colors
    val isListening = interactionState is VoiceInteractionState.Listening

    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val outerScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isListening) 1.15f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_outer_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = colors.cardSurface,
            shape = RoundedCornerShape(32.dp),
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 10.dp,
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = showKeyboardInput,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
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
                                    text = "Yahan bade aksharon mein likhein…",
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
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.cardSurface
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = onRepeatOutLoud,
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("bottom_speak_out_loud_button"),
                        shape = RoundedCornerShape(999.dp),
                        color = colors.subtleSurface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Speak out loud",
                                tint = colors.primaryText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Aawaz",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(84.dp)
                    ) {
                        if (isListening) {
                            Box(
                                modifier = Modifier
                                    .size(78.dp)
                                    .scale(outerScale)
                                    .clip(CircleShape)
                                    .background(colors.danger.copy(alpha = 0.20f))
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(78.dp)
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
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleKeyboard,
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("toggle_keyboard_button"),
                        shape = RoundedCornerShape(999.dp),
                        color = if (showKeyboardInput) colors.accentTint else colors.subtleSurface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Keyboard,
                                contentDescription = "Toggle text input",
                                tint = if (showKeyboardInput) colors.accent else colors.primaryText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Likhein",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (showKeyboardInput) colors.accent else colors.primaryText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Text(
                    text = if (isListening) micListening else micPrompt,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isListening) colors.danger else colors.primaryText,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .testTag("mic_button_label")
                )
            }
        }
    }
}
