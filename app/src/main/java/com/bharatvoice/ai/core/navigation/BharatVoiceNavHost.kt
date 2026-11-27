package com.bharatvoice.ai.core.navigation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bharatvoice.ai.core.permissions.PermissionHelper
import com.bharatvoice.ai.feature.callprotection.CallProtectionScreen
import com.bharatvoice.ai.feature.home.HomeScreen
import com.bharatvoice.ai.feature.voice.BharatVoiceViewModel

object BharatVoiceRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_CALL_PROTECTION = "call_protection"
}

@Composable
fun BharatVoiceNavHost(
    viewModel: BharatVoiceViewModel,
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onMicrophonePermissionResult(granted)
        if (granted) {
            viewModel.onMicButtonPressed(hasPermission = true)
        }
    }

    // Automatically route to the dedicated Call Protection screen when a simulated call starts
    LaunchedEffect(uiState.isSimulatedCallActive) {
        val currentRoute = navController.currentDestination?.route
        if (uiState.isSimulatedCallActive && currentRoute != BharatVoiceRoutes.ROUTE_CALL_PROTECTION) {
            navController.navigate(BharatVoiceRoutes.ROUTE_CALL_PROTECTION) {
                launchSingleTop = true
            }
        } else if (!uiState.isSimulatedCallActive && currentRoute == BharatVoiceRoutes.ROUTE_CALL_PROTECTION) {
            navController.popBackStack(BharatVoiceRoutes.ROUTE_HOME, inclusive = false)
        }
    }

    NavHost(
        navController = navController,
        startDestination = BharatVoiceRoutes.ROUTE_HOME
    ) {
        composable(route = BharatVoiceRoutes.ROUTE_HOME) {
            HomeScreen(
                uiState = uiState,
                onMicPressed = {
                    val hasPermission = PermissionHelper.hasMicrophonePermission(context)
                    if (hasPermission || uiState.useDemoSpeechMode) {
                        viewModel.onMicButtonPressed(hasPermission = hasPermission)
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onOpenLanguageSelector = viewModel::openLanguageSelector,
                onCloseLanguageSelector = viewModel::closeLanguageSelector,
                onSelectLanguage = viewModel::selectLanguage,
                onToggleDemoSpeechMode = viewModel::toggleDemoSpeechMode,
                onReplayWelcome = viewModel::speakWelcomeGreeting,
                onRepeatLatestOutLoud = viewModel::repeatLatestResponseOutLoud,
                onSimulateScamSms = viewModel::simulateScamSms,
                onSimulateSafeSms = viewModel::simulateSafeBankSms,
                onAnalyzeSms = viewModel::analyzeActiveSms,
                onDismissScamPanel = viewModel::dismissScamPanel,
                onSimulateFakeCall = viewModel::startSimulatedFakeCall,
                onSimulateNoise = viewModel::simulateNoiseScenario,
                onSelectContact = viewModel::selectContact,
                onPresetCommand = viewModel::submitPresetCommand,
                onConfirmSend = viewModel::confirmAndExecuteSimulatedMessage,
                onCancelAction = viewModel::cancelPendingAction,
                onClearCompleted = viewModel::clearCompletedCard,
                onConfirmMisheard = viewModel::confirmMisheardTranscript,
                onRetryMisheard = viewModel::retryAfterMisheard,
                onEditMisheard = viewModel::editMisheardTranscript,
                onToggleTextFallback = viewModel::toggleTextFallbackInput,
                onTextFallbackChanged = viewModel::onTextFallbackChanged,
                onSubmitTextFallback = viewModel::submitTextFallback
            )
        }

        composable(route = BharatVoiceRoutes.ROUTE_CALL_PROTECTION) {
            CallProtectionScreen(
                callAnalysis = uiState.activeCallAnalysis,
                spokenWarningText = uiState.latestAssistantResponse,
                onSpeakWarningOutLoud = viewModel::repeatLatestResponseOutLoud,
                onEndDemoCall = {
                    viewModel.endDemoCall()
                    navController.popBackStack(BharatVoiceRoutes.ROUTE_HOME, inclusive = false)
                }
            )
        }
    }
}
