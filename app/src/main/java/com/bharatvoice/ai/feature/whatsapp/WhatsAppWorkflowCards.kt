package com.bharatvoice.ai.feature.whatsapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bharatvoice.ai.core.accessibility.politeLiveRegion
import com.bharatvoice.ai.core.accessibility.semanticHeading
import com.bharatvoice.ai.core.accessibility.seniorTouchTarget
import com.bharatvoice.ai.core.design.BharatVoiceDesign
import com.bharatvoice.ai.domain.model.Contact

@Composable
fun ContactSelectionCard(
    prompt: String,
    candidates: List<Contact>,
    onSelectContact: (Contact) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("contact_selection_card")
            .politeLiveRegion(prompt),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        border = BorderStroke(1.5.dp, colors.accentBorder)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Simulated WhatsApp • Choose Contact",
                style = MaterialTheme.typography.labelMedium,
                color = colors.accent,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = prompt,
                style = MaterialTheme.typography.titleMedium,
                color = colors.primaryText,
                modifier = Modifier.semanticHeading()
            )
            Spacer(modifier = Modifier.height(14.dp))

            candidates.forEachIndexed { index, contact ->
                Surface(
                    onClick = { onSelectContact(contact) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .seniorTouchTarget()
                        .testTag("contact_option_${index}_${contact.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.accentTint,
                    border = BorderStroke(1.5.dp, colors.accentBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(colors.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contact.initials,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.cardSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${index + 1}. ${contact.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${contact.relation} • ${contact.phoneMasked}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.secondaryText
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Select ${contact.name}",
                            tint = colors.accent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tip: Say \"Pehle wale ko\" for #1 or tap a card above.",
                style = MaterialTheme.typography.labelMedium,
                color = colors.secondaryText
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .seniorTouchTarget()
                    .testTag("contact_selection_cancel_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, colors.border)
            ) {
                Text(
                    text = "Cancel / Radd Karein",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.secondaryText
                )
            }
        }
    }
}

@Composable
fun MessageCompositionCard(
    selectedContact: Contact,
    prompt: String,
    onQuickSampleMessage: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("message_composition_card")
            .politeLiveRegion(prompt),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        border = BorderStroke(2.dp, colors.accent)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = selectedContact.initials,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.cardSurface
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Selected Contact",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = selectedContact.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.primaryText
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = prompt,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.primaryText
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = { onQuickSampleMessage("Maine subah ki dawai le li hai.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .seniorTouchTarget()
                    .testTag("quick_medicine_message_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentTint,
                    contentColor = colors.accent
                )
            ) {
                Text(
                    text = "Say / Tap: \"Maine subah ki dawai le li hai.\"",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .seniorTouchTarget()
                    .testTag("compose_cancel_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.secondaryText
                )
            }
        }
    }
}

@Composable
fun MessageConfirmationYellowCard(
    recipient: Contact,
    messageBody: String,
    spokenPrompt: String,
    onConfirmSend: () -> Unit,
    onCancelSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("message_confirmation_card")
            .politeLiveRegion(spokenPrompt),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.confirmationBg),
        border = BorderStroke(2.dp, colors.confirmationBorder)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = "Confirmation required",
                    tint = colors.confirmationText,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Confirm Before Sending (Demo)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.confirmationText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semanticHeading()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.confirmationBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Text(
                        text = "Recipient",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondaryText
                    )
                    Text(
                        text = recipient.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.primaryText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("confirm_recipient_name")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Message",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondaryText
                    )
                    Text(
                        text = messageBody,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.primaryText,
                        modifier = Modifier.testTag("confirm_message_body")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Local simulation only — no real WhatsApp message will be sent.",
                style = MaterialTheme.typography.labelMedium,
                color = colors.confirmationText
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onConfirmSend,
                modifier = Modifier
                    .fillMaxWidth()
                    .seniorTouchTarget()
                    .testTag("confirm_send_button")
                    .semantics { contentDescription = "Haan, Bhejein. Confirm sending simulated message." },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.success,
                    contentColor = colors.cardSurface
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Haan, Bhejein",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onCancelSend,
                modifier = Modifier
                    .fillMaxWidth()
                    .seniorTouchTarget()
                    .testTag("cancel_send_button")
                    .semantics { contentDescription = "Nahi, Radd Karein. Cancel and discard draft." },
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, colors.danger)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = colors.danger,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Nahi, Radd Karein",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.danger
                )
            }
        }
    }
}

@Composable
fun MessageSuccessGreenCard(
    headline: String,
    detail: String,
    recipientName: String?,
    messageBody: String?,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("message_success_card")
            .politeLiveRegion(headline),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.successTint),
        border = BorderStroke(2.dp, colors.success)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Simulated message sent",
                    tint = colors.success,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.success,
                    fontWeight = FontWeight.Bold
                )
            }
            if (!recipientName.isNullOrBlank() && !messageBody.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "To: $recipientName",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
                Text(
                    text = "\"$messageBody\"",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.primaryText
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.labelMedium,
                color = colors.secondaryText
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .seniorTouchTarget()
                    .testTag("success_done_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.success,
                    contentColor = colors.cardSurface
                )
            ) {
                Text(
                    text = "Theek Hai / Done",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun MisheardConfirmationCard(
    recognizedText: String,
    onConfirmYes: () -> Unit,
    onTryAgain: () -> Unit,
    onEditText: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("misheard_confirmation_card")
            .politeLiveRegion("Did you say this? $recognizedText"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.warningTint),
        border = BorderStroke(2.dp, colors.warningBorder)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Did you say this?",
                style = MaterialTheme.typography.titleLarge,
                color = colors.warning,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.warningBorder)
            ) {
                Text(
                    text = "\"$recognizedText\"",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.primaryText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onConfirmYes,
                modifier = Modifier
                    .fillMaxWidth()
                    .seniorTouchTarget()
                    .testTag("misheard_yes_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.cardSurface
                )
            ) {
                Text(text = "Yes, continue", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onTryAgain,
                    modifier = Modifier
                        .weight(1f)
                        .seniorTouchTarget()
                        .testTag("misheard_retry_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Try again", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onEditText,
                    modifier = Modifier
                        .weight(1f)
                        .seniorTouchTarget()
                        .testTag("misheard_edit_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Edit text", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
