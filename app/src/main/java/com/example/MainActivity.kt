package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bharatvoice.ai.core.audio.AndroidAudioFeedbackHelper
import com.bharatvoice.ai.core.design.BharatVoiceTheme
import com.bharatvoice.ai.core.navigation.BharatVoiceNavHost
import com.bharatvoice.ai.data.local.LanguagePreferencesStore
import com.bharatvoice.ai.data.repository.MockContactRepository
import com.bharatvoice.ai.data.repository.MockMessageRepository
import com.bharatvoice.ai.feature.voice.BharatVoiceViewModel
import com.bharatvoice.ai.service.speech.AndroidSpeechRecognitionProvider
import com.bharatvoice.ai.service.tts.AndroidTextToSpeechManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            )
        )
        val appContext = applicationContext
        setContent {
            BharatVoiceTheme {
                val factory = remember {
                    object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            val audioHelper = AndroidAudioFeedbackHelper(appContext)
                            return BharatVoiceViewModel(
                                contactRepository = MockContactRepository(),
                                messageRepository = MockMessageRepository(),
                                preferencesRepository = LanguagePreferencesStore(appContext),
                                speechProvider = AndroidSpeechRecognitionProvider(appContext),
                                voiceSpeaker = AndroidTextToSpeechManager(appContext, audioHelper),
                                audioController = audioHelper
                            ) as T
                        }
                    }
                }
                val viewModel: BharatVoiceViewModel = viewModel(factory = factory)
                BharatVoiceNavHost(viewModel = viewModel)
            }
        }
    }
}
