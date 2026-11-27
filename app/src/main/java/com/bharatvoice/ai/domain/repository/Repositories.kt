package com.bharatvoice.ai.domain.repository

import com.bharatvoice.ai.core.common.SupportedLanguage
import com.bharatvoice.ai.domain.model.Contact
import com.bharatvoice.ai.domain.model.SimulatedMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ContactRepository {
    fun getAllContacts(): List<Contact>
    fun findByName(query: String): List<Contact>
    fun mergeDeviceContacts(deviceContacts: List<Contact>)
    fun addOrUpdateContact(name: String, phone: String, relation: String = "Real Contact"): Contact
}

interface MessageRepository {
    val sentMessages: StateFlow<List<SimulatedMessage>>
    suspend fun sendSimulatedMessage(recipient: Contact, body: String): SimulatedMessage
}

interface PreferencesRepository {
    val selectedLanguage: Flow<SupportedLanguage>
    suspend fun setSelectedLanguage(language: SupportedLanguage)
}
