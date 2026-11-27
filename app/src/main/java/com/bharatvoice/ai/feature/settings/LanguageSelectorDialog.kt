package com.bharatvoice.ai.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bharatvoice.ai.core.accessibility.seniorTouchTarget
import com.bharatvoice.ai.core.common.SupportedLanguage
import com.bharatvoice.ai.core.design.BharatVoiceDesign

@Composable
fun LanguageSelectorDialog(
    selectedLanguage: SupportedLanguage,
    useDemoSpeechMode: Boolean,
    onSelectLanguage: (SupportedLanguage) -> Unit,
    onToggleDemoSpeechMode: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = BharatVoiceDesign.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("language_selector_dialog"),
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column {
                Text(
                    text = "Apni Bhasha Chunein",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select language or switch anytime by voice.",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SupportedLanguage.entries.forEach { lang ->
                    val isSelected = lang == selectedLanguage
                    Surface(
                        onClick = { onSelectLanguage(lang) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .seniorTouchTarget()
                            .testTag("language_option_${lang.code}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) colors.accentTint else colors.subtleSurface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) colors.accent else colors.border
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${lang.displayName} (${lang.nativeLabel})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) colors.accent else colors.primaryText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Voice: \"${lang.voiceSwitchCommand}\"",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.secondaryText
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = colors.accent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = colors.border)
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Guided Demo Speech Mode",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.primaryText
                        )
                        Text(
                            text = "Use local mock mic if device speech recognition is unavailable.",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText
                        )
                    }
                    Switch(
                        checked = useDemoSpeechMode,
                        onCheckedChange = onToggleDemoSpeechMode,
                        modifier = Modifier.testTag("demo_speech_mode_switch")
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .seniorTouchTarget()
                    .testTag("close_language_dialog_button")
            ) {
                Text(
                    text = "Band Karein / Close",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accent
                )
            }
        }
    )
}
