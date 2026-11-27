package com.bharatvoice.ai

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.bharatvoice.ai.core.audio.NoOpAudioFeedbackHelper
import com.bharatvoice.ai.core.design.BharatVoiceTheme
import com.bharatvoice.ai.core.navigation.BharatVoiceNavHost
import com.bharatvoice.ai.data.repository.MockContactRepository
import com.bharatvoice.ai.data.repository.MockMessageRepository
import com.bharatvoice.ai.feature.voice.BharatVoiceViewModel
import com.bharatvoice.ai.service.speech.MockSpeechRecognitionProvider
import com.bharatvoice.ai.service.tts.FakeVoiceSpeaker
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BharatVoiceComposeUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun launchApp(): BharatVoiceViewModel {
        val vm = BharatVoiceViewModel(
            contactRepository = MockContactRepository(),
            messageRepository = MockMessageRepository(simulatedDelayMillis = 0L),
            preferencesRepository = null,
            speechProvider = MockSpeechRecognitionProvider(),
            voiceSpeaker = FakeVoiceSpeaker(),
            audioController = NoOpAudioFeedbackHelper(),
            autoSpeakWelcome = false,
            lowConfidenceRecoveryDelayMs = 0L
        )
        composeTestRule.setContent {
            BharatVoiceTheme {
                BharatVoiceNavHost(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()
        return vm
    }

    @Test
    fun `launches directly into HomeScreen with no login gate and renders accessible controls`() {
        launchApp()

        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("welcome_heading").assertIsDisplayed()
        composeTestRule.onNodeWithText("Namaste! Aapka BharatVoice AI mein swagat hai.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mic_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bolne ke liye dabayein").assertIsDisplayed()
        composeTestRule.onNodeWithTag("demo_scam_sms_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("demo_fake_call_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("demo_noise_button").assertIsDisplayed()
    }

    @Test
    fun `WhatsApp simulated workflow works end to end through ambiguity and confirmation`() {
        val vm = launchApp()

        // Trigger full WhatsApp command
        vm.submitPresetCommand("WhatsApp kholo aur Ramesh ko message bhejo.")
        composeTestRule.waitForIdle()

        // Both Ramesh contacts shown
        composeTestRule.onNodeWithTag("contact_selection_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("contact_option_0_contact_ramesh_sharma").performClick()
        composeTestRule.waitForIdle()

        // Compose screen -> quick medicine message
        composeTestRule.onNodeWithTag("quick_medicine_message_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Yellow confirmation card appears with recipient & buttons
        composeTestRule.onNodeWithTag("message_confirmation_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_send_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Green success card appears
        composeTestRule.onNodeWithTag("message_success_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Message bhej diya gaya hai.").assertIsDisplayed()
    }

    @Test
    fun `Scam Shield simulates SMS and detects Possible Scam Detected`() {
        launchApp()

        composeTestRule.onNodeWithTag("demo_scam_sms_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("analyze_sms_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("scam_result_headline").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Possible Scam Detected").assertIsDisplayed()
    }

    @Test
    fun `Fake Call navigates to CallProtectionScreen and End Demo Call returns home`() {
        launchApp()

        composeTestRule.onNodeWithTag("demo_fake_call_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("call_protection_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Simulated Call-Analysis Prototype").assertIsDisplayed()
        composeTestRule.onNodeWithText("Potential Fraudulent Call").assertIsDisplayed()

        composeTestRule.onNodeWithTag("end_demo_call_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
    }

    @Test
    fun `Simulate Noise displays low confidence warning message`() {
        launchApp()

        composeTestRule.onNodeWithTag("demo_noise_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("assistant_state_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Aawaz saaf nahi aayi. Kripya dobara boliye.").assertIsDisplayed()
    }
}
