package com.bharatvoice.ai.feature.whatsapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    onPickRealDeviceContact: () -> Unit,
    onSyncAllRealDeviceContacts: () -> Unit,
    onAddCustomRealContact: (String, String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BharatVoiceDesign.colors
    var showAddRealContactForm by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var customPhone by remember { mutableStateOf("") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("contact_selection_card")
            .politeLiveRegion(prompt),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        border = BorderStroke(1.5.dp, colors.accentBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "WhatsApp & SMS • Choose Real or Saved Contact",
                style = MaterialTheme.typography.labelMedium,
                color = colors.accent,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = prompt,
                style = MaterialTheme.typography.titleMedium,
                color = colors.primaryText,
                modifier = Modifier.semanticHeading()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Real Device Contact Picker & Add Real Contact Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPickRealDeviceContact,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("pick_real_contact_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.cardSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ContactPhone,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Phone Contacts",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = { showAddRealContactForm = !showAddRealContactForm },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("toggle_add_real_contact_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    border = BorderStroke(1.5.dp, colors.accent)
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Enter Number",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (showAddRealContactForm) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.subtleSurface,
                    border = BorderStroke(1.dp, colors.accentBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Add Real Contact (Name & Mobile Number)",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accent,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Contact Name (e.g. Suresh Ji)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = customPhone,
                            onValueChange = { customPhone = it },
                            label = { Text("Mobile Number (e.g. +91 9876543210)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (customName.isNotBlank() || customPhone.isNotBlank()) {
                                    onAddCustomRealContact(customName, customPhone)
                                    showAddRealContactForm = false
                                    customName = ""
                                    customPhone = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.success,
                                contentColor = colors.cardSurface
                            )
                        ) {
                            Text(
                                text = "Use This Contact",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            candidates.forEachIndexed { index, contact ->
                Surface(
                    onClick = { onSelectContact(contact) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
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
                                .size(50.dp)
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
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${index + 1}. ${contact.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.primaryText,
                                    fontWeight = FontWeight.Bold
                                )
                                if (contact.isRealDeviceContact) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = colors.success
                                    ) {
                                        Text(
                                            text = "REAL",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.cardSurface,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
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
            OutlinedButton(
                onClick = onSyncAllRealDeviceContacts,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sync_device_contacts_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.accentBorder)
            ) {
                Text(
                    text = "📲 Sync All Phone Contacts Into List",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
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
    var customDraft by remember { mutableStateOf("") }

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
                        text = "Selected Contact • ${selectedContact.phoneMasked}",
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
                    text = "Tap / Speak: \"Maine subah ki dawai le li hai.\"",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customDraft,
                    onValueChange = { customDraft = it },
                    placeholder = { Text("Or write your own message…") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (customDraft.isNotBlank()) {
                            onQuickSampleMessage(customDraft)
                            customDraft = ""
                        }
                    },
                    modifier = Modifier.height(54.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Next")
                }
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
    onOpenInRealWhatsAppOrSms: (Contact, String) -> Unit,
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
                    text = "Confirm Before Sending",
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
                        text = "Recipient (${recipient.phoneMasked})",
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

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onConfirmSend,
                modifier = Modifier
                    .fillMaxWidth()
                    .seniorTouchTarget()
                    .testTag("confirm_send_button")
                    .semantics { contentDescription = "Haan, Bhejein. Confirm sending message." },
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

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onOpenInRealWhatsAppOrSms(recipient, messageBody) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("open_real_whatsapp_sms_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, colors.accent)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Open in Real WhatsApp / SMS App",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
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
                    contentDescription = "Message sent",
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
