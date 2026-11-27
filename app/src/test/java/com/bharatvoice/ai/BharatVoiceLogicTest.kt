package com.bharatvoice.ai

import com.bharatvoice.ai.core.audio.NoOpAudioFeedbackHelper
import com.bharatvoice.ai.core.common.SupportedLanguage
import com.bharatvoice.ai.core.common.VoiceInteractionState
import com.bharatvoice.ai.data.repository.MockContactRepository
import com.bharatvoice.ai.data.repository.MockMessageRepository
import com.bharatvoice.ai.domain.model.RiskLevel
import com.bharatvoice.ai.domain.model.SmsPreview
import com.bharatvoice.ai.domain.model.VoiceIntent
import com.bharatvoice.ai.feature.voice.BharatVoiceViewModel
import com.bharatvoice.ai.service.intent.RuleBasedIntentRecognizer
import com.bharatvoice.ai.service.intent.TranscriptNormalizer
import com.bharatvoice.ai.service.safety.CallFraudAnalyzer
import com.bharatvoice.ai.service.safety.ScamSmsAnalyzer
import com.bharatvoice.ai.service.speech.MockSpeechRecognitionProvider
import com.bharatvoice.ai.service.tts.FakeVoiceSpeaker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BharatVoiceLogicTest {

    private val testDispatcher = StandardTestDispatcher()
    private val normalizer = TranscriptNormalizer()
    private val recognizer = RuleBasedIntentRecognizer(normalizer)
    private val scamAnalyzer = ScamSmsAnalyzer()
    private val callAnalyzer = CallFraudAnalyzer()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        messageRepo: MockMessageRepository = MockMessageRepository(simulatedDelayMillis = 0L),
        speaker: FakeVoiceSpeaker = FakeVoiceSpeaker(),
        audio: NoOpAudioFeedbackHelper = NoOpAudioFeedbackHelper(),
        speech: MockSpeechRecognitionProvider = MockSpeechRecognitionProvider()
    ): BharatVoiceViewModel {
        return BharatVoiceViewModel(
            contactRepository = MockContactRepository(),
            messageRepository = messageRepo,
            preferencesRepository = null,
            speechProvider = speech,
            voiceSpeaker = speaker,
            audioController = audio,
            autoSpeakWelcome = false,
            lowConfidenceRecoveryDelayMs = 0L
        )
    }

    @Test
    fun `transcript normalizer handles Indian accent and spelling variations`() {
        assertEquals("whatsapp", normalizer.normalize("Bhatsap"))
        assertEquals("whatsapp", normalizer.normalize("Watsap"))
        assertEquals("message", normalizer.normalize("Mesaj"))
        assertEquals("bank", normalizer.normalize("Baink"))
        assertEquals("dawai", normalizer.normalize("Dawa"))
        assertEquals(
            "whatsapp kholo aur ramesh ko message bhejo",
            normalizer.normalize("Bhatsap kholo aur Rames ko mesaj bhejo.")
        )
    }

    @Test
    fun `intent recognizer extracts SEND_MESSAGE WhatsApp and Ramesh entities`() {
        val result = recognizer.recognize("WhatsApp kholo aur Ramesh ko message bhejo.")
        assertEquals(VoiceIntent.SEND_MESSAGE, result.intent)
        assertEquals("WhatsApp", result.entities.application)
        assertEquals("ramesh", result.entities.contactQuery)
    }

    @Test
    fun `intent recognizer supports voice language switching for all 5 languages`() {
        assertEquals(
            SupportedLanguage.HINDI,
            recognizer.recognize("Hindi mein baat karo.").entities.targetLanguage
        )
        assertEquals(
            SupportedLanguage.BENGALI,
            recognizer.recognize("Bangla mein baat karo.").entities.targetLanguage
        )
        assertEquals(
            SupportedLanguage.TAMIL,
            recognizer.recognize("Tamil mein baat karo.").entities.targetLanguage
        )
        assertEquals(
            SupportedLanguage.MARATHI,
            recognizer.recognize("Marathi mein baat karo.").entities.targetLanguage
        )
        assertEquals(
            SupportedLanguage.HINGLISH,
            recognizer.recognize("Hinglish mein baat karo.").entities.targetLanguage
        )
    }

    @Test
    fun `scam SMS analyzer detects all three warning indicators on demo scam SMS`() {
        val result = scamAnalyzer.analyze(ScamSmsAnalyzer.DEMO_SCAM_SMS)
        assertEquals(RiskLevel.HIGH_RISK, result.riskLevel)
        assertEquals("Possible Scam Detected", result.headline)
        assertEquals(3, result.indicators.size)
        assertTrue(result.indicators.any { it.title.contains("Urgent", ignoreCase = true) })
        assertTrue(result.indicators.any { it.title.contains("Link", ignoreCase = true) })
        assertTrue(result.indicators.any { it.title.contains("OTP", ignoreCase = true) })
    }

    @Test
    fun `scam SMS analyzer does not falsely classify normal bank debit SMS as scam`() {
        val safeResult = scamAnalyzer.analyze(ScamSmsAnalyzer.DEMO_SAFE_BANK_SMS)
        assertEquals(RiskLevel.NO_IMMEDIATE_INDICATORS, safeResult.riskLevel)
        assertTrue(safeResult.indicators.isEmpty())

        val otpReminderSms = SmsPreview(
            sender = "AX-HDFCBK",
            body = "Your statement is ready. Remember: never share OTP with anyone.",
            receivedTime = "Today"
        )
        val safeReminder = scamAnalyzer.analyze(otpReminderSms)
        assertEquals(RiskLevel.NO_IMMEDIATE_INDICATORS, safeReminder.riskLevel)
    }

    @Test
    fun `call fraud analyzer detects CBI digital arrest fraud context with three explanations`() {
        val result = callAnalyzer.analyze(CallFraudAnalyzer.DEMO_FRAUD_TRANSCRIPT)
        assertEquals(RiskLevel.HIGH_RISK, result.riskLevel)
        assertEquals("Potential Fraudulent Call", result.headline)
        assertEquals(3, result.explanations.size)
    }

    @Test
    fun `call fraud analyzer does not flag call as high risk from one isolated keyword`() {
        val benignResult = callAnalyzer.analyze("Hello beta, main kal police station ke paas clinic jaunga.")
        assertFalse(benignResult.riskLevel == RiskLevel.HIGH_RISK)

        val singleOtpMention = callAnalyzer.analyze("Aaj mujhe delivery ka OTP aaya tha.")
        assertFalse(singleOtpMention.riskLevel == RiskLevel.HIGH_RISK)
    }

    @Test
    fun `end to end WhatsApp workflow resolves ambiguity and requires explicit confirmation`() = runTest {
        val messageRepo = MockMessageRepository(simulatedDelayMillis = 0L)
        val vm = createViewModel(messageRepo = messageRepo)

        // Step 1: Initial voice command -> Contact ambiguity
        vm.processTranscript("WhatsApp kholo aur Ramesh ko message bhejo.", bypassMisheardCheck = true)
        val clarifyState = vm.uiState.value.interactionState
        assertTrue(clarifyState is VoiceInteractionState.Clarification.ContactSelection)
        val candidates = (clarifyState as VoiceInteractionState.Clarification.ContactSelection).candidates
        assertEquals(2, candidates.size)
        assertEquals("Ramesh Sharma", candidates[0].name)
        assertEquals("Ramesh Kumar", candidates[1].name)

        // Step 2: Select first Ramesh via voice
        vm.processTranscript("Pehle wale ko.", bypassMisheardCheck = true)
        val composeState = vm.uiState.value.interactionState
        assertTrue(composeState is VoiceInteractionState.Clarification.MessageComposition)
        assertEquals(
            "Ramesh Sharma",
            (composeState as VoiceInteractionState.Clarification.MessageComposition).selectedContact.name
        )

        // Step 3: Compose message -> Yellow confirmation card (nothing sent yet!)
        vm.processTranscript("Maine subah ki dawai le li hai.", bypassMisheardCheck = true)
        val confirmState = vm.uiState.value.interactionState
        assertTrue(confirmState is VoiceInteractionState.Confirmation)
        assertEquals(0, messageRepo.sentMessages.value.size)

        // Step 4: Explicit confirmation -> Executing -> Completed
        vm.confirmAndExecuteSimulatedMessage()
        advanceUntilIdle()

        val completedState = vm.uiState.value.interactionState
        assertTrue(completedState is VoiceInteractionState.Completed)
        assertEquals(1, messageRepo.sentMessages.value.size)
        assertEquals("Ramesh Sharma", messageRepo.sentMessages.value.first().recipient.name)
        assertEquals("Maine subah ki dawai le li hai.", messageRepo.sentMessages.value.first().body)
        assertTrue(messageRepo.sentMessages.value.first().isSimulated)
    }

    @Test
    fun `cancellation voice command discards pending message and returns to IDLE`() = runTest {
        val messageRepo = MockMessageRepository(simulatedDelayMillis = 0L)
        val vm = createViewModel(messageRepo = messageRepo)

        vm.processTranscript("WhatsApp kholo aur Ramesh ko message bhejo.", bypassMisheardCheck = true)
        vm.processTranscript("Pehle wale ko.", bypassMisheardCheck = true)
        vm.processTranscript("Maine subah ki dawai le li hai.", bypassMisheardCheck = true)
        assertTrue(vm.uiState.value.interactionState is VoiceInteractionState.Confirmation)

        // Cancel using "Ruko"
        vm.processTranscript("Ruko", bypassMisheardCheck = true)
        advanceUntilIdle()

        assertEquals(VoiceInteractionState.Idle, vm.uiState.value.interactionState)
        assertEquals(0, messageRepo.sentMessages.value.size)
    }

    @Test
    fun `low confidence below 0_60 blocks execution and speaks recovery message`() = runTest {
        val messageRepo = MockMessageRepository(simulatedDelayMillis = 0L)
        val speaker = FakeVoiceSpeaker()
        val vm = createViewModel(messageRepo = messageRepo, speaker = speaker)

        // Move to confirmation first, then feed noisy low-confidence "Haan bhejo"
        vm.processTranscript("WhatsApp kholo aur Ramesh ko message bhejo.", bypassMisheardCheck = true)
        vm.processTranscript("Pehle wale ko.", bypassMisheardCheck = true)
        vm.processTranscript("Maine subah ki dawai le li hai.", bypassMisheardCheck = true)

        vm.processTranscript("Haan bhejo", confidence = 0.42f, bypassMisheardCheck = false)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.interactionState is VoiceInteractionState.LowConfidence)
        assertEquals(0, messageRepo.sentMessages.value.size)
        assertTrue(
            speaker.spokenHistory.any { (msg, _) ->
                msg.contains("Aawaz saaf nahi aayi", ignoreCase = true)
            }
        )
    }

    @Test
    fun `borderline confidence triggers misheard Did you say this clarification`() = runTest {
        val vm = createViewModel()
        vm.processTranscript("WhatsApp kholo", confidence = 0.65f, bypassMisheardCheck = false)
        assertTrue(vm.uiState.value.interactionState is VoiceInteractionState.Clarification.MisheardConfirmation)
    }

    @Test
    fun `ending simulated fake call stops speech and vibration and clears active call`() = runTest {
        val speaker = FakeVoiceSpeaker()
        val audio = NoOpAudioFeedbackHelper()
        val vm = createViewModel(speaker = speaker, audio = audio)

        vm.startSimulatedFakeCall()
        assertTrue(vm.uiState.value.isSimulatedCallActive)
        // FakeVoiceSpeaker records both Voices: 1) Caller voice, 2) BharatVoice AI Unsafe verdict
        assertEquals(2, speaker.spokenHistory.size)
        assertTrue(speaker.spokenHistory[0].first.contains("CBI officer", ignoreCase = true))
        assertTrue(speaker.spokenHistory[1].first.contains("UNSAFE", ignoreCase = true))
        assertEquals(1, audio.fraudAlertTriggeredCount)

        vm.endDemoCall()
        assertFalse(vm.uiState.value.isSimulatedCallActive)
        assertTrue(speaker.stopCount >= 1)
        assertTrue(audio.stopVibrationCount >= 1)
    }

    @Test
    fun `todays SMS inbox classifies messages as SAFE and UNSAFE and speaks summary`() = runTest {
        val speaker = FakeVoiceSpeaker()
        val vm = createViewModel(speaker = speaker)

        val todaysList = vm.uiState.value.todaysSmsResults
        assertEquals(5, todaysList.size)
        assertEquals(3, todaysList.count { it.isSafe })
        assertEquals(2, todaysList.count { !it.isSafe })

        vm.speakTodaysSmsSummaryOutLoud()
        assertTrue(speaker.spokenHistory.last().first.contains("SAFE", ignoreCase = true))
    }

    @Test
    fun `real contacts can be added and selected for messaging in Android app`() = runTest {
        val speaker = FakeVoiceSpeaker()
        val vm = createViewModel(speaker = speaker)

        vm.addCustomRealContactAndSelect("Suresh Ji", "+91 9811122233")
        val state = vm.uiState.value.interactionState
        assertTrue(state is VoiceInteractionState.Clarification.MessageComposition)
        val selected = (state as VoiceInteractionState.Clarification.MessageComposition).selectedContact
        assertEquals("Suresh Ji", selected.name)
        assertTrue(selected.isRealDeviceContact)
    }
}
