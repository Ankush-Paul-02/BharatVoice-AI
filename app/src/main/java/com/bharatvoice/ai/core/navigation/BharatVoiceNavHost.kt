package com.bharatvoice.ai.core.navigation

import android.Manifest
import android.content.Intent
import android.net.Uri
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
import com.bharatvoice.ai.data.local.AndroidDeviceDataReader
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

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val loaded = AndroidDeviceDataReader.loadDeviceContacts(context)
            viewModel.onRealContactsSynced(loaded)
        } else {
            viewModel.openContactsPickerCard()
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri ->
        if (uri != null) {
            val resolved = AndroidDeviceDataReader.resolvePickedContactUri(context, uri)
            if (resolved != null) {
                viewModel.onSingleRealContactPicked(resolved)
            }
        }
    }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val todaysRealSms = AndroidDeviceDataReader.loadTodaysDeviceSms(context)
            viewModel.onRealTodaysSmsLoaded(todaysRealSms)
        } else {
            viewModel.speakTodaysSmsSummaryOutLoud()
        }
    }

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
                onSelectSmsFromTodayList = viewModel::selectSmsFromTodayList,
                onSpeakTodaysSmsSummary = viewModel::speakTodaysSmsSummaryOutLoud,
                onScanRealDeviceSms = {
                    if (PermissionHelper.hasSmsPermission(context)) {
                        val todaysRealSms = AndroidDeviceDataReader.loadTodaysDeviceSms(context)
                        viewModel.onRealTodaysSmsLoaded(todaysRealSms)
                    } else {
                        smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
                    }
                },
                onSimulateFakeCall = viewModel::startSimulatedFakeCall,
                onSimulateNoise = viewModel::simulateNoiseScenario,
                onSelectContact = viewModel::selectContact,
                onPickRealDeviceContact = {
                    runCatching {
                        contactPickerLauncher.launch(null)
                    }.onFailure {
                        viewModel.openContactsPickerCard()
                    }
                },
                onSyncAllRealDeviceContacts = {
                    if (PermissionHelper.hasContactsPermission(context)) {
                        val loaded = AndroidDeviceDataReader.loadDeviceContacts(context)
                        viewModel.onRealContactsSynced(loaded)
                    } else {
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    }
                },
                onAddCustomRealContact = viewModel::addCustomRealContactAndSelect,
                onOpenRealWhatsAppOrSms = { contact, messageBody ->
                    val digits = contact.rawPhoneNumber.filter { it.isDigit() }
                    val encodedMsg = Uri.encode(messageBody)
                    runCatching {
                        val waUri = if (digits.isNotBlank()) {
                            Uri.parse("https://wa.me/$digits?text=$encodedMsg")
                        } else {
                            Uri.parse("https://wa.me/?text=$encodedMsg")
                        }
                        val waIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(waIntent)
                    }.onFailure {
                        runCatching {
                            val smsUri = Uri.parse("smsto:${contact.rawPhoneNumber}")
                            val smsIntent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
                                putExtra("sms_body", messageBody)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(smsIntent)
                        }
                    }
                    viewModel.confirmAndExecuteSimulatedMessage()
                },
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
                dialoguePhase = uiState.callDialoguePhase,
                spokenVerdictText = uiState.callSpokenVerdict,
                onReplayBothVoices = viewModel::replayCurrentCallDialogue,
                onSwitchToFakeFraudCall = viewModel::startSimulatedFakeCall,
                onSwitchToSafeClinicCall = viewModel::startSimulatedSafeCall,
                onEndDemoCall = {
                    viewModel.endDemoCall()
                    navController.popBackStack(BharatVoiceRoutes.ROUTE_HOME, inclusive = false)
                }
            )
        }
    }
}
