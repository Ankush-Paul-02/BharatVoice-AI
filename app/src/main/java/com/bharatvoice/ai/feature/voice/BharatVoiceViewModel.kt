package com.bharatvoice.ai.feature.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharatvoice.ai.core.audio.HapticAndAudioController
import com.bharatvoice.ai.core.common.LocalizedPrompts
import com.bharatvoice.ai.core.common.MicErrorReason
import com.bharatvoice.ai.core.common.SupportedLanguage
import com.bharatvoice.ai.core.common.VoiceInteractionState
import com.bharatvoice.ai.domain.model.CallAnalysisResult
import com.bharatvoice.ai.domain.model.CallDialoguePhase
import com.bharatvoice.ai.domain.model.CallScenarioType
import com.bharatvoice.ai.domain.model.Contact
import com.bharatvoice.ai.domain.model.ConversationEntry
import com.bharatvoice.ai.domain.model.ScamAnalysisResult
import com.bharatvoice.ai.domain.model.SenderRole
import com.bharatvoice.ai.domain.model.SimulatedMessage
import com.bharatvoice.ai.domain.model.SmsPreview
import com.bharatvoice.ai.domain.model.VoiceIntent
import com.bharatvoice.ai.domain.repository.ContactRepository
import com.bharatvoice.ai.domain.repository.MessageRepository
import com.bharatvoice.ai.domain.repository.PreferencesRepository
import com.bharatvoice.ai.service.intent.IntentRecognizer
import com.bharatvoice.ai.service.intent.RuleBasedIntentRecognizer
import com.bharatvoice.ai.service.intent.TranscriptNormalizer
import com.bharatvoice.ai.service.safety.CallFraudAnalyzer
import com.bharatvoice.ai.service.safety.ScamSmsAnalyzer
import com.bharatvoice.ai.service.speech.SpeechEvent
import com.bharatvoice.ai.service.speech.SpeechRecognitionProvider
import com.bharatvoice.ai.service.tts.VoiceSpeaker
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class BharatVoiceUiState(
    val selectedLanguage: SupportedLanguage = SupportedLanguage.HINDI,
    val interactionState: VoiceInteractionState = VoiceInteractionState.Idle,
    val liveUserTranscript: String = "",
    val latestAssistantResponse: String = "",
    val conversationHistory: List<ConversationEntry> = emptyList(),
    val activeSmsPreview: SmsPreview? = null,
    val scamAnalysisResult: ScamAnalysisResult? = null,
    val todaysSmsResults: List<ScamAnalysisResult> = emptyList(),
    val isTodaysSmsExpanded: Boolean = true,
    val activeCallAnalysis: CallAnalysisResult? = null,
    val callDialoguePhase: CallDialoguePhase = CallDialoguePhase.CALLER_SPEAKING,
    val callSpokenVerdict: String = "",
    val isSimulatedCallActive: Boolean = false,
    val allContacts: List<Contact> = emptyList(),
    val realContactsSyncedCount: Int = 0,
    val micPermissionGranted: Boolean = false,
    val showTextFallbackInput: Boolean = false,
    val textFallbackDraft: String = "",
    val isLanguageSheetOpen: Boolean = false,
    val sentMessages: List<SimulatedMessage> = emptyList(),
    val useDemoSpeechMode: Boolean = false
)

class BharatVoiceViewModel(
    private val contactRepository: ContactRepository,
    private val messageRepository: MessageRepository,
    private val preferencesRepository: PreferencesRepository?,
    private val speechProvider: SpeechRecognitionProvider,
    private val voiceSpeaker: VoiceSpeaker,
    private val audioController: HapticAndAudioController,
    private val intentRecognizer: IntentRecognizer = RuleBasedIntentRecognizer(),
    private val transcriptNormalizer: TranscriptNormalizer = TranscriptNormalizer(),
    private val scamSmsAnalyzer: ScamSmsAnalyzer = ScamSmsAnalyzer(),
    private val callFraudAnalyzer: CallFraudAnalyzer = CallFraudAnalyzer(),
    private val autoSpeakWelcome: Boolean = true,
    private val lowConfidenceRecoveryDelayMs: Long = 1600L
) : ViewModel() {

    companion object {
        const val LOW_CONFIDENCE_THRESHOLD = 0.60f
        const val MISHEARD_VERIFY_THRESHOLD = 0.72f
    }

    private val initialTodaysSms = scamSmsAnalyzer.analyzeAll(ScamSmsAnalyzer.TODAYS_DEFAULT_SMS_LIST)

    private val _uiState = MutableStateFlow(
        BharatVoiceUiState(
            todaysSmsResults = initialTodaysSms,
            allContacts = contactRepository.getAllContacts()
        )
    )
    val uiState: StateFlow<BharatVoiceUiState> = _uiState.asStateFlow()

    private var lowConfidenceJob: Job? = null
    private var welcomeSpoken = false
    private var lastContextState: VoiceInteractionState? = null

    init {
        viewModelScope.launch {
            preferencesRepository?.selectedLanguage?.firstOrNull()?.let { saved ->
                _uiState.update { it.copy(selectedLanguage = saved) }
            }
            if (autoSpeakWelcome && !welcomeSpoken) {
                welcomeSpoken = true
                speakWelcomeGreeting()
            }
        }

        viewModelScope.launch {
            messageRepository.sentMessages.collect { messages ->
                _uiState.update { it.copy(sentMessages = messages) }
            }
        }

        viewModelScope.launch {
            speechProvider.events.collect { event ->
                handleSpeechEvent(event)
            }
        }
    }

    fun speakOutLoud(text: String) {
        if (text.isBlank()) return
        val lang = _uiState.value.selectedLanguage
        voiceSpeaker.speak(text, lang)
    }

    fun repeatLatestResponseOutLoud() {
        val lang = _uiState.value.selectedLanguage
        val text = _uiState.value.latestAssistantResponse.ifBlank {
            LocalizedPrompts.forLanguage(lang).welcomeSpeech
        }
        voiceSpeaker.speak(text, lang)
    }

    fun speakWelcomeGreeting() {
        val lang = _uiState.value.selectedLanguage
        val strings = LocalizedPrompts.forLanguage(lang)
        _uiState.update { state ->
            state.copy(latestAssistantResponse = strings.welcomeSpeech)
        }
        voiceSpeaker.speak(strings.welcomeSpeech, lang)
    }

    fun toggleTextFallbackInput() {
        _uiState.update { it.copy(showTextFallbackInput = !it.showTextFallbackInput) }
    }

    // --- REAL DEVICE CONTACTS INTEGRATION ---

    fun onRealContactsSynced(deviceContacts: List<Contact>) {
        val lang = _uiState.value.selectedLanguage
        if (deviceContacts.isEmpty()) {
            val msg = "Phone mein koi naye contacts nahi mile. Aap 'Pick Contact' ya '+ Add Real Contact' button use kar sakte hain."
            _uiState.update { it.copy(latestAssistantResponse = msg) }
            voiceSpeaker.speak(msg, lang)
            return
        }
        contactRepository.mergeDeviceContacts(deviceContacts)
        val updated = contactRepository.getAllContacts()
        val msg = "Aapke phone se ${deviceContacts.size} real contacts load ho gaye hain. Kisko message bhejna hai?"
        val nextState = VoiceInteractionState.Clarification.ContactSelection(
            prompt = msg,
            candidates = updated
        )
        lastContextState = nextState
        _uiState.update {
            it.copy(
                allContacts = updated,
                realContactsSyncedCount = deviceContacts.size,
                interactionState = nextState,
                latestAssistantResponse = msg
            )
        }
        addConversation(SenderRole.ASSISTANT, msg)
        voiceSpeaker.speak(msg, lang)
    }

    fun onSingleRealContactPicked(contact: Contact) {
        contactRepository.mergeDeviceContacts(listOf(contact))
        _uiState.update { it.copy(allContacts = contactRepository.getAllContacts()) }
        selectContact(contact)
    }

    fun addCustomRealContactAndSelect(name: String, phone: String) {
        val contact = contactRepository.addOrUpdateContact(
            name = name,
            phone = phone,
            relation = "Real Contact"
        )
        _uiState.update { it.copy(allContacts = contactRepository.getAllContacts()) }
        selectContact(contact)
    }

    fun openContactsPickerCard() {
        val lang = _uiState.value.selectedLanguage
        val all = contactRepository.getAllContacts()
        val prompt = "Apne contacts mein se chunein, ya phone se real contact select karein:"
        val nextState = VoiceInteractionState.Clarification.ContactSelection(
            prompt = prompt,
            candidates = all
        )
        lastContextState = nextState
        _uiState.update {
            it.copy(
                allContacts = all,
                interactionState = nextState,
                latestAssistantResponse = prompt
            )
        }
        voiceSpeaker.speak(prompt, lang)
    }

    // --- MICROPHONE & SPEECH ---

    fun onMicrophonePermissionResult(granted: Boolean) {
        _uiState.update { it.copy(micPermissionGranted = granted) }
        if (!granted) {
            val lang = _uiState.value.selectedLanguage
            val msg = LocalizedPrompts.forLanguage(lang).micPermissionDeniedMessage
            _uiState.update {
                it.copy(
                    interactionState = VoiceInteractionState.MicrophoneError(
                        reason = MicErrorReason.PERMISSION_DENIED,
                        message = msg
                    ),
                    latestAssistantResponse = msg,
                    showTextFallbackInput = true
                )
            }
            addConversation(SenderRole.ASSISTANT, msg)
            voiceSpeaker.speak(msg, lang)
        }
    }

    fun onMicButtonPressed(hasPermission: Boolean) {
        lowConfidenceJob?.cancel()
        val currentState = _uiState.value.interactionState
        if (currentState is VoiceInteractionState.Listening) {
            speechProvider.stopListening()
            _uiState.update { it.copy(interactionState = VoiceInteractionState.Idle) }
            return
        }

        voiceSpeaker.stop()

        if (!hasPermission && !_uiState.value.useDemoSpeechMode) {
            onMicrophonePermissionResult(false)
            return
        }

        if (!speechProvider.isAvailable() || _uiState.value.useDemoSpeechMode) {
            _uiState.update {
                it.copy(
                    interactionState = VoiceInteractionState.Listening(partialTranscript = ""),
                    liveUserTranscript = ""
                )
            }
            if (speechProvider.isAvailable()) {
                speechProvider.startListening(_uiState.value.selectedLanguage)
            } else {
                val lang = _uiState.value.selectedLanguage
                val msg = "Device microphone service unavailable. Tap any command button or type below."
                _uiState.update {
                    it.copy(
                        interactionState = VoiceInteractionState.MicrophoneError(
                            reason = MicErrorReason.SERVICE_UNAVAILABLE,
                            message = msg
                        ),
                        latestAssistantResponse = msg,
                        showTextFallbackInput = true
                    )
                }
                addConversation(SenderRole.ASSISTANT, msg)
                voiceSpeaker.speak(msg, lang)
            }
            return
        }

        audioController.vibrateGentleConfirm()
        _uiState.update {
            it.copy(
                interactionState = VoiceInteractionState.Listening(),
                liveUserTranscript = ""
            )
        }
        speechProvider.startListening(_uiState.value.selectedLanguage)
    }

    private fun handleSpeechEvent(event: SpeechEvent) {
        when (event) {
            is SpeechEvent.ReadyForSpeech -> {
                _uiState.update {
                    it.copy(interactionState = VoiceInteractionState.Listening())
                }
            }

            is SpeechEvent.PartialResult -> {
                _uiState.update {
                    it.copy(
                        liveUserTranscript = event.text,
                        interactionState = VoiceInteractionState.Listening(partialTranscript = event.text)
                    )
                }
            }

            is SpeechEvent.FinalResult -> {
                processTranscript(
                    rawTranscript = event.text,
                    confidence = event.confidence,
                    bypassMisheardCheck = false
                )
            }

            is SpeechEvent.Error -> {
                val lang = _uiState.value.selectedLanguage
                _uiState.update {
                    it.copy(
                        interactionState = VoiceInteractionState.MicrophoneError(
                            reason = event.reason,
                            message = event.detail
                        ),
                        latestAssistantResponse = event.detail,
                        showTextFallbackInput = true
                    )
                }
                addConversation(SenderRole.ASSISTANT, event.detail)
                voiceSpeaker.speak(event.detail, lang)
            }
        }
    }

    fun onTextFallbackChanged(newText: String) {
        _uiState.update { it.copy(textFallbackDraft = newText) }
    }

    fun submitTextFallback() {
        val draft = _uiState.value.textFallbackDraft.trim()
        if (draft.isEmpty()) return
        _uiState.update { it.copy(textFallbackDraft = "") }
        processTranscript(rawTranscript = draft, confidence = null, bypassMisheardCheck = true)
    }

    fun submitPresetCommand(command: String) {
        lowConfidenceJob?.cancel()
        audioController.vibrateGentleConfirm()
        processTranscript(rawTranscript = command, confidence = null, bypassMisheardCheck = true)
    }

    fun processTranscript(
        rawTranscript: String,
        confidence: Float? = null,
        bypassMisheardCheck: Boolean = false
    ) {
        lowConfidenceJob?.cancel()
        val cleanedRaw = rawTranscript.trim()
        val lang = _uiState.value.selectedLanguage
        val strings = LocalizedPrompts.forLanguage(lang)

        if (cleanedRaw.isEmpty()) {
            _uiState.update {
                it.copy(
                    interactionState = VoiceInteractionState.MicrophoneError(
                        reason = MicErrorReason.EMPTY_TRANSCRIPT,
                        message = strings.lowConfidenceMessage
                    ),
                    latestAssistantResponse = strings.lowConfidenceMessage
                )
            }
            voiceSpeaker.speak(strings.lowConfidenceMessage, lang)
            return
        }

        // Strict low-confidence safety gate: block execution below 0.60
        if (confidence != null && confidence < LOW_CONFIDENCE_THRESHOLD) {
            triggerLowConfidenceRecovery(heardTranscript = cleanedRaw, confidence = confidence)
            return
        }

        val normalized = transcriptNormalizer.normalize(cleanedRaw)
        _uiState.update {
            it.copy(
                liveUserTranscript = cleanedRaw,
                interactionState = VoiceInteractionState.Processing(cleanedRaw)
            )
        }

        // Borderline confidence triggers "Did you say this?" confirmation
        if (!bypassMisheardCheck && confidence != null && confidence < MISHEARD_VERIFY_THRESHOLD) {
            val verifyPrompt = "Did you say this? \"$cleanedRaw\""
            _uiState.update {
                it.copy(
                    interactionState = VoiceInteractionState.Clarification.MisheardConfirmation(
                        recognizedText = cleanedRaw,
                        normalizedText = normalized,
                        confidence = confidence
                    ),
                    latestAssistantResponse = verifyPrompt
                )
            }
            addConversation(SenderRole.USER, cleanedRaw, normalized)
            addConversation(SenderRole.ASSISTANT, verifyPrompt)
            voiceSpeaker.speak(verifyPrompt, lang)
            return
        }

        addConversation(SenderRole.USER, cleanedRaw, normalized)

        val previousState = _uiState.value.interactionState
        val effectiveContextState = lastContextState ?: previousState
        val intentResult = intentRecognizer.recognize(cleanedRaw, effectiveContextState)

        handleRecognizedIntent(
            intent = intentResult.intent,
            rawTranscript = cleanedRaw,
            normalizedTranscript = intentResult.normalizedTranscript,
            contactQuery = intentResult.entities.contactQuery,
            contactIndex = intentResult.entities.contactIndex,
            messageText = intentResult.entities.messageText,
            targetLanguage = intentResult.entities.targetLanguage
        )
    }

    fun confirmMisheardTranscript() {
        val state = _uiState.value.interactionState
        if (state is VoiceInteractionState.Clarification.MisheardConfirmation) {
            processTranscript(
                rawTranscript = state.recognizedText,
                confidence = null,
                bypassMisheardCheck = true
            )
        }
    }

    fun retryAfterMisheard() {
        val lang = _uiState.value.selectedLanguage
        val prompt = LocalizedPrompts.forLanguage(lang).micListening
        _uiState.update {
            it.copy(
                interactionState = VoiceInteractionState.Listening(),
                liveUserTranscript = "",
                latestAssistantResponse = prompt
            )
        }
        voiceSpeaker.speak(prompt, lang)
        if (speechProvider.isAvailable() && _uiState.value.micPermissionGranted) {
            speechProvider.startListening(lang)
        }
    }

    fun editMisheardTranscript() {
        val state = _uiState.value.interactionState
        val textToEdit = if (state is VoiceInteractionState.Clarification.MisheardConfirmation) {
            state.recognizedText
        } else {
            _uiState.value.liveUserTranscript
        }
        _uiState.update {
            it.copy(
                interactionState = VoiceInteractionState.Idle,
                showTextFallbackInput = true,
                textFallbackDraft = textToEdit
            )
        }
    }

    private fun handleRecognizedIntent(
        intent: VoiceIntent,
        rawTranscript: String,
        normalizedTranscript: String,
        contactQuery: String?,
        contactIndex: Int?,
        messageText: String?,
        targetLanguage: SupportedLanguage?
    ) {
        val lang = _uiState.value.selectedLanguage
        val strings = LocalizedPrompts.forLanguage(lang)

        when (intent) {
            VoiceIntent.CANCEL_ACTION -> {
                cancelPendingAction()
            }

            VoiceIntent.CHANGE_LANGUAGE -> {
                if (targetLanguage != null) {
                    selectLanguage(targetLanguage)
                }
            }

            VoiceIntent.OPEN_APP -> {
                val contacts = contactRepository.getAllContacts()
                val reply = strings.whatsappOpenedMessage
                val nextState = VoiceInteractionState.Clarification.ContactSelection(
                    prompt = reply,
                    candidates = contacts
                )
                lastContextState = nextState
                _uiState.update {
                    it.copy(
                        allContacts = contacts,
                        interactionState = nextState,
                        latestAssistantResponse = reply
                    )
                }
                addConversation(SenderRole.ASSISTANT, reply)
                voiceSpeaker.speak(reply, lang)
            }

            VoiceIntent.SEND_MESSAGE -> {
                handleSendMessageIntent(contactQuery)
            }

            VoiceIntent.SELECT_CONTACT -> {
                handleContactSelectionIntent(contactQuery, contactIndex)
            }

            VoiceIntent.COMPOSE_MESSAGE -> {
                val composeContext = lastContextState as? VoiceInteractionState.Clarification.MessageComposition
                if (composeContext != null) {
                    val body = (messageText ?: rawTranscript).trim()
                    showConfirmationCard(composeContext.selectedContact, body)
                } else {
                    handleSendMessageIntent(contactQuery)
                }
            }

            VoiceIntent.CONFIRM_ACTION -> {
                val confirmContext = lastContextState as? VoiceInteractionState.Confirmation
                if (confirmContext != null) {
                    confirmAndExecuteSimulatedMessage()
                } else {
                    val reply = strings.helpMessage
                    lastContextState = null
                    _uiState.update {
                        it.copy(
                            interactionState = VoiceInteractionState.Idle,
                            latestAssistantResponse = reply
                        )
                    }
                    addConversation(SenderRole.ASSISTANT, reply)
                    voiceSpeaker.speak(reply, lang)
                }
            }

            VoiceIntent.CHECK_SMS -> {
                analyzeActiveSms()
            }

            VoiceIntent.ANALYSE_CALL -> {
                startSimulatedFakeCall()
            }

            VoiceIntent.HELP -> {
                lastContextState = null
                _uiState.update {
                    it.copy(
                        interactionState = VoiceInteractionState.Idle,
                        latestAssistantResponse = strings.helpMessage
                    )
                }
                addConversation(SenderRole.ASSISTANT, strings.helpMessage)
                voiceSpeaker.speak(strings.helpMessage, lang)
            }

            VoiceIntent.UNKNOWN -> {
                val composeContext = lastContextState as? VoiceInteractionState.Clarification.MessageComposition
                if (composeContext != null) {
                    showConfirmationCard(composeContext.selectedContact, rawTranscript.trim())
                } else {
                    val reply = strings.unknownCommandMessage
                    _uiState.update {
                        it.copy(
                            interactionState = VoiceInteractionState.Idle,
                            latestAssistantResponse = reply
                        )
                    }
                    addConversation(SenderRole.ASSISTANT, reply)
                    voiceSpeaker.speak(reply, lang)
                }
            }
        }
    }

    private fun handleSendMessageIntent(contactQuery: String?) {
        val lang = _uiState.value.selectedLanguage
        val strings = LocalizedPrompts.forLanguage(lang)

        val matches = if (contactQuery.isNullOrBlank()) {
            contactRepository.getAllContacts()
        } else {
            contactRepository.findByName(contactQuery)
        }

        when {
            matches.size > 1 -> {
                val question = if (matches.all { it.name.startsWith("Ramesh", ignoreCase = true) }) {
                    strings.duplicateRameshQuestion
                } else {
                    "Aapke contacts mein se kisko message bhejna hai? Neeche naam chunein ya boliye."
                }
                val nextState = VoiceInteractionState.Clarification.ContactSelection(
                    prompt = question,
                    candidates = matches
                )
                lastContextState = nextState
                _uiState.update {
                    it.copy(
                        interactionState = nextState,
                        latestAssistantResponse = question
                    )
                }
                addConversation(SenderRole.ASSISTANT, question)
                voiceSpeaker.speak(question, lang)
            }

            matches.size == 1 -> {
                selectContact(matches.first())
            }

            else -> {
                val all = contactRepository.getAllContacts()
                val prompt = "Yeh contact nahi mila. Kripya neeche se sahi contact chunein ya naya contact jodein."
                val nextState = VoiceInteractionState.Clarification.ContactSelection(
                    prompt = prompt,
                    candidates = all
                )
                lastContextState = nextState
                _uiState.update {
                    it.copy(
                        interactionState = nextState,
                        latestAssistantResponse = prompt
                    )
                }
                addConversation(SenderRole.ASSISTANT, prompt)
                voiceSpeaker.speak(prompt, lang)
            }
        }
    }

    private fun handleContactSelectionIntent(contactQuery: String?, contactIndex: Int?) {
        val candidates =
            (lastContextState as? VoiceInteractionState.Clarification.ContactSelection)?.candidates
                ?: contactRepository.findByName("ramesh")

        val chosen = when {
            contactIndex != null && contactIndex in candidates.indices -> candidates[contactIndex]
            !contactQuery.isNullOrBlank() -> contactRepository.findByName(contactQuery).firstOrNull()
            else -> null
        }

        if (chosen != null) {
            selectContact(chosen)
        } else {
            handleSendMessageIntent(contactQuery)
        }
    }

    fun selectContact(contact: Contact) {
        val lang = _uiState.value.selectedLanguage
        val strings = LocalizedPrompts.forLanguage(lang)
        val prompt = strings.contactFoundAskMessage(contact.name)
        val nextState = VoiceInteractionState.Clarification.MessageComposition(
            selectedContact = contact,
            prompt = prompt
        )
        lastContextState = nextState
        audioController.vibrateGentleConfirm()
        _uiState.update {
            it.copy(
                interactionState = nextState,
                latestAssistantResponse = prompt
            )
        }
        addConversation(SenderRole.ASSISTANT, prompt)
        voiceSpeaker.speak(prompt, lang)
    }

    private fun showConfirmationCard(recipient: Contact, messageBody: String) {
        val lang = _uiState.value.selectedLanguage
        val strings = LocalizedPrompts.forLanguage(lang)
        val prompt = strings.confirmMessagePrompt(recipient.name, messageBody)
        val nextState = VoiceInteractionState.Confirmation(
            recipient = recipient,
            messageBody = messageBody,
            spokenPrompt = prompt
        )
        lastContextState = nextState
        _uiState.update {
            it.copy(
                interactionState = nextState,
                latestAssistantResponse = prompt
            )
        }
        addConversation(SenderRole.ASSISTANT, prompt)
        voiceSpeaker.speak(prompt, lang)
    }

    fun confirmAndExecuteSimulatedMessage() {
        val confirmState = (_uiState.value.interactionState as? VoiceInteractionState.Confirmation)
            ?: (lastContextState as? VoiceInteractionState.Confirmation)
            ?: return

        val lang = _uiState.value.selectedLanguage
        val strings = LocalizedPrompts.forLanguage(lang)
        lastContextState = null

        _uiState.update {
            it.copy(
                interactionState = VoiceInteractionState.Executing(
                    recipient = confirmState.recipient,
                    messageBody = confirmState.messageBody
                )
            )
        }

        viewModelScope.launch {
            messageRepository.sendSimulatedMessage(
                recipient = confirmState.recipient,
                body = confirmState.messageBody
            )
            audioController.vibrateGentleConfirm()
            val successMsg = strings.messageSentSuccess
            _uiState.update {
                it.copy(
                    interactionState = VoiceInteractionState.Completed(
                        headline = successMsg,
                        detail = "Message confirmed for ${confirmState.recipient.name} (${confirmState.recipient.phoneMasked}).",
                        recipientName = confirmState.recipient.name,
                        messageBody = confirmState.messageBody
                    ),
                    latestAssistantResponse = successMsg
                )
            }
            addConversation(SenderRole.ASSISTANT, successMsg)
            voiceSpeaker.speak(successMsg, lang)
        }
    }

    fun cancelPendingAction() {
        lowConfidenceJob?.cancel()
        speechProvider.cancel()
        voiceSpeaker.stop()
        lastContextState = null
        val lang = _uiState.value.selectedLanguage
        val msg = LocalizedPrompts.forLanguage(lang).cancelledMessage
        _uiState.update {
            it.copy(
                interactionState = VoiceInteractionState.Cancelled(msg),
                latestAssistantResponse = msg
            )
        }
        addConversation(SenderRole.ASSISTANT, msg)
        voiceSpeaker.speak(msg, lang)
        _uiState.update { it.copy(interactionState = VoiceInteractionState.Idle) }
    }

    // --- FEATURE B: TODAY'S SMS INBOX (SAFE vs UNSAFE) & SCAM SHIELD ---

    fun simulateScamSms() {
        lowConfidenceJob?.cancel()
        val demoSms = ScamSmsAnalyzer.DEMO_SCAM_SMS
        val result = scamSmsAnalyzer.analyze(demoSms)
        val lang = _uiState.value.selectedLanguage
        val spoken = LocalizedPrompts.forLanguage(lang).scamWarningSpeech

        audioController.vibrateFraudAlert()

        _uiState.update {
            it.copy(
                activeSmsPreview = demoSms,
                scamAnalysisResult = result,
                isTodaysSmsExpanded = true,
                interactionState = VoiceInteractionState.Idle,
                latestAssistantResponse = spoken
            )
        }
        addConversation(
            SenderRole.SYSTEM,
            "Scam SMS checked from ${demoSms.sender}: ${demoSms.body}"
        )
        addConversation(SenderRole.ASSISTANT, spoken)
        voiceSpeaker.speak(spoken, lang)
    }

    fun simulateSafeBankSms() {
        lowConfidenceJob?.cancel()
        val safeSms = ScamSmsAnalyzer.DEMO_SAFE_BANK_SMS
        val result = scamSmsAnalyzer.analyze(safeSms)
        val lang = _uiState.value.selectedLanguage
        val spoken = LocalizedPrompts.forLanguage(lang).safeSmsSpeech

        audioController.vibrateGentleConfirm()

        _uiState.update {
            it.copy(
                activeSmsPreview = safeSms,
                scamAnalysisResult = result,
                isTodaysSmsExpanded = true,
                interactionState = VoiceInteractionState.Idle,
                latestAssistantResponse = spoken
            )
        }
        addConversation(
            SenderRole.SYSTEM,
            "Safe Bank SMS checked from ${safeSms.sender}: ${safeSms.body}"
        )
        addConversation(SenderRole.ASSISTANT, spoken)
        voiceSpeaker.speak(spoken, lang)
    }

    fun selectSmsFromTodayList(result: ScamAnalysisResult) {
        lowConfidenceJob?.cancel()
        val lang = _uiState.value.selectedLanguage
        val strings = LocalizedPrompts.forLanguage(lang)

        val spoken = if (result.isSafe) {
            "Sender ${result.sms.sender} ka yeh SMS SAFE hai. ${strings.safeSmsSpeech}"
        } else {
            "Savdhan! Sender ${result.sms.sender} ka yeh SMS UNSAFE scam hai! ${strings.scamWarningSpeech}"
        }

        if (!result.isSafe) {
            audioController.vibrateFraudAlert()
        } else {
            audioController.vibrateGentleConfirm()
        }

        _uiState.update {
            it.copy(
                activeSmsPreview = result.sms,
                scamAnalysisResult = result,
                interactionState = VoiceInteractionState.Idle,
                latestAssistantResponse = spoken
            )
        }
        addConversation(SenderRole.ASSISTANT, spoken)
        voiceSpeaker.speak(spoken, lang)
    }

    fun speakTodaysSmsSummaryOutLoud() {
        val list = _uiState.value.todaysSmsResults
        val safeCount = list.count { it.isSafe }
        val unsafeCount = list.size - safeCount
        val lang = _uiState.value.selectedLanguage
        val summarySpeech =
            "Aaj aapke inbox mein kul ${list.size} SMS hain. Inmein se $safeCount SMS bilkul SAFE hain, aur $unsafeCount SMS UNSAFE scam hain. Lal rang wale UNSAFE SMS ke kisi bhi link par click mat karein."
        _uiState.update {
            it.copy(
                isTodaysSmsExpanded = true,
                latestAssistantResponse = summarySpeech
            )
        }
        addConversation(SenderRole.ASSISTANT, summarySpeech)
        voiceSpeaker.speak(summarySpeech, lang)
    }

    fun onRealTodaysSmsLoaded(deviceSms: List<SmsPreview>) {
        val lang = _uiState.value.selectedLanguage
        if (deviceSms.isEmpty()) {
            val msg =
                "Aaj phone inbox mein koi naya device SMS nahi mila. Neeche aaj ke 5 sample SMS SAFE aur UNSAFE mark karke dikhaye gaye hain."
            _uiState.update { it.copy(latestAssistantResponse = msg, isTodaysSmsExpanded = true) }
            voiceSpeaker.speak(msg, lang)
            return
        }
        val analyzedDevice = scamSmsAnalyzer.analyzeAll(deviceSms)
        val combined = analyzedDevice + initialTodaysSms
        val safeCount = analyzedDevice.count { it.isSafe }
        val unsafeCount = analyzedDevice.size - safeCount
        val msg =
            "Phone se aaj ke ${analyzedDevice.size} real SMS scan kiye gaye: $safeCount SAFE aur $unsafeCount UNSAFE."
        val firstResult = analyzedDevice.first()
        _uiState.update {
            it.copy(
                todaysSmsResults = combined,
                activeSmsPreview = firstResult.sms,
                scamAnalysisResult = firstResult,
                isTodaysSmsExpanded = true,
                latestAssistantResponse = msg
            )
        }
        addConversation(SenderRole.ASSISTANT, msg)
        voiceSpeaker.speak(msg, lang)
    }

    fun analyzeActiveSms() {
        val sms = _uiState.value.activeSmsPreview ?: ScamSmsAnalyzer.DEMO_SCAM_SMS
        val result = scamSmsAnalyzer.analyze(sms)
        val lang = _uiState.value.selectedLanguage
        val strings = LocalizedPrompts.forLanguage(lang)
        val spoken = if (result.indicators.size >= 2) {
            strings.scamWarningSpeech
        } else {
            strings.safeSmsSpeech
        }

        if (result.indicators.size >= 2) {
            audioController.vibrateFraudAlert()
        }

        _uiState.update {
            it.copy(
                activeSmsPreview = sms,
                scamAnalysisResult = result,
                interactionState = VoiceInteractionState.Idle,
                latestAssistantResponse = spoken
            )
        }
        addConversation(SenderRole.ASSISTANT, spoken)
        voiceSpeaker.speak(spoken, lang)
    }

    fun dismissScamPanel() {
        _uiState.update { it.copy(activeSmsPreview = null, scamAnalysisResult = null) }
    }

    // --- FEATURE C: SIMULATED CALL FRAUD PROTECTION (2-VOICE CALLER -> APP VERDICT) ---

    fun startSimulatedFakeCall() {
        startTwoVoiceCallSimulation(CallScenarioType.FAKE_CBI_SCAM)
    }

    fun startSimulatedSafeCall() {
        startTwoVoiceCallSimulation(CallScenarioType.SAFE_CLINIC_REMINDER)
    }

    fun replayCurrentCallDialogue() {
        val currentScenario =
            _uiState.value.activeCallAnalysis?.scenarioType ?: CallScenarioType.FAKE_CBI_SCAM
        startTwoVoiceCallSimulation(currentScenario)
    }

    private fun startTwoVoiceCallSimulation(scenarioType: CallScenarioType) {
        lowConfidenceJob?.cancel()
        val lang = _uiState.value.selectedLanguage

        val (callerDisplay, callerSpeechText, appVerdictText) = when (scenarioType) {
            CallScenarioType.FAKE_CBI_SCAM -> Triple(
                CallFraudAnalyzer.DEMO_CALLER_DISPLAY,
                CallFraudAnalyzer.DEMO_FRAUD_TRANSCRIPT,
                "Savdhan! Yeh call UNSAFE hai! Yeh nakli CBI officer ki scam call hai. Koi bhi sarkari officer digital arrest ya OTP nahi maangta. Kripya turant End Call button dabayein!"
            )

            CallScenarioType.SAFE_CLINIC_REMINDER -> Triple(
                CallFraudAnalyzer.DEMO_SAFE_CALLER_DISPLAY,
                CallFraudAnalyzer.DEMO_SAFE_TRANSCRIPT,
                "BharatVoice Janch: Yeh call SAFE hai. Is call mein koi OTP, paise, ya digital arrest ki dhamki nahi di gayi hai. Yeh ek surakshit clinic reminder call hai."
            )
        }

        val analysis = callFraudAnalyzer.analyze(
            transcript = callerSpeechText,
            callerDisplay = callerDisplay,
            scenarioType = scenarioType
        )

        _uiState.update {
            it.copy(
                activeCallAnalysis = analysis,
                isSimulatedCallActive = true,
                callDialoguePhase = CallDialoguePhase.CALLER_SPEAKING,
                callSpokenVerdict = appVerdictText,
                latestAssistantResponse = "Step 1 (Caller Speaking): \"$callerSpeechText\""
            )
        }

        addConversation(SenderRole.SYSTEM, "Call started ($callerDisplay): \"$callerSpeechText\"")

        // First: Fake caller speaks from the other side (deep pitch),
        // Then: BharatVoice AI speaks whether the call is SAFE or UNSAFE!
        voiceSpeaker.speakCallerThenAssistant(
            callerText = callerSpeechText,
            assistantVerdictText = appVerdictText,
            language = lang,
            onCallerStarted = {
                _uiState.update {
                    it.copy(
                        callDialoguePhase = CallDialoguePhase.CALLER_SPEAKING,
                        latestAssistantResponse = "📞 Other Side Caller Speaking: \"$callerSpeechText\""
                    )
                }
            },
            onAssistantVerdictStarted = {
                if (!analysis.isSafe) {
                    audioController.vibrateFraudAlert()
                } else {
                    audioController.vibrateGentleConfirm()
                }
                _uiState.update {
                    it.copy(
                        callDialoguePhase = CallDialoguePhase.APP_VERDICT_SPEAKING,
                        latestAssistantResponse = appVerdictText
                    )
                }
                addConversation(SenderRole.ASSISTANT, appVerdictText)
            },
            onSequenceCompleted = {
                _uiState.update {
                    it.copy(callDialoguePhase = CallDialoguePhase.VERDICT_READY)
                }
            }
        )
    }

    fun endDemoCall() {
        voiceSpeaker.stop()
        audioController.stopVibration()
        lastContextState = null
        val lang = _uiState.value.selectedLanguage
        val endMessage = when (lang) {
            SupportedLanguage.HINDI -> "Call band kar di gayi hai. Aap surakshit hain."
            SupportedLanguage.BENGALI -> "Call kete dewa hoyeche. Apni ekhon nirapod."
            SupportedLanguage.TAMIL -> "Call thundikkappattadhu. Neengal paadhugaappaga irukkireergal."
            SupportedLanguage.MARATHI -> "Call band kela aahe. Tumhi surakshit aahat."
            SupportedLanguage.HINGLISH -> "Call ended safely. You are protected."
        }
        _uiState.update {
            it.copy(
                isSimulatedCallActive = false,
                activeCallAnalysis = null,
                interactionState = VoiceInteractionState.Idle,
                latestAssistantResponse = endMessage
            )
        }
        addConversation(SenderRole.ASSISTANT, endMessage)
        voiceSpeaker.speak(endMessage, lang)
    }

    // --- FEATURE D: NOISE AND ERROR RECOVERY ---

    fun simulateNoiseScenario() {
        triggerLowConfidenceRecovery(
            heardTranscript = "hmm... bhat... [background noise]",
            confidence = 0.42f
        )
    }

    private fun triggerLowConfidenceRecovery(heardTranscript: String, confidence: Float) {
        lowConfidenceJob?.cancel()
        val lang = _uiState.value.selectedLanguage
        val warningMsg = LocalizedPrompts.forLanguage(lang).lowConfidenceMessage
        _uiState.update {
            it.copy(
                liveUserTranscript = heardTranscript,
                interactionState = VoiceInteractionState.LowConfidence(
                    heardTranscript = heardTranscript,
                    confidence = confidence,
                    warningMessage = warningMsg
                ),
                latestAssistantResponse = warningMsg
            )
        }
        addConversation(SenderRole.ASSISTANT, warningMsg)
        voiceSpeaker.speak(warningMsg, lang)

        if (lowConfidenceRecoveryDelayMs > 0L) {
            lowConfidenceJob = viewModelScope.launch {
                delay(lowConfidenceRecoveryDelayMs)
                if (_uiState.value.interactionState is VoiceInteractionState.LowConfidence) {
                    _uiState.update {
                        it.copy(interactionState = VoiceInteractionState.Listening())
                    }
                }
            }
        }
    }

    // --- LANGUAGE & SETTINGS ---

    fun openLanguageSelector() {
        _uiState.update { it.copy(isLanguageSheetOpen = true) }
    }

    fun closeLanguageSelector() {
        _uiState.update { it.copy(isLanguageSheetOpen = false) }
    }

    fun selectLanguage(language: SupportedLanguage) {
        val strings = LocalizedPrompts.forLanguage(language)
        _uiState.update {
            it.copy(
                selectedLanguage = language,
                isLanguageSheetOpen = false,
                latestAssistantResponse = strings.languageChangedMessage
            )
        }
        viewModelScope.launch {
            preferencesRepository?.setSelectedLanguage(language)
        }
        addConversation(SenderRole.ASSISTANT, strings.languageChangedMessage)
        voiceSpeaker.speak(strings.languageChangedMessage, language)
    }

    fun toggleDemoSpeechMode(enabled: Boolean) {
        _uiState.update { it.copy(useDemoSpeechMode = enabled) }
    }

    fun clearCompletedCard() {
        _uiState.update { it.copy(interactionState = VoiceInteractionState.Idle) }
    }

    private fun addConversation(
        role: SenderRole,
        text: String,
        normalized: String? = null
    ) {
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val entry = ConversationEntry(
            id = UUID.randomUUID().toString(),
            role = role,
            text = text,
            normalizedText = normalized,
            timestampLabel = time
        )
        _uiState.update { state ->
            state.copy(conversationHistory = (state.conversationHistory + entry).takeLast(20))
        }
    }

    override fun onCleared() {
        super.onCleared()
        lowConfidenceJob?.cancel()
        speechProvider.destroy()
        voiceSpeaker.shutdown()
        audioController.stopVibration()
    }
}
