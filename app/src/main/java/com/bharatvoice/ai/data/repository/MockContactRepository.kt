package com.bharatvoice.ai.data.repository

import com.bharatvoice.ai.data.local.AndroidDeviceDataReader
import com.bharatvoice.ai.domain.model.Contact
import com.bharatvoice.ai.domain.repository.ContactRepository
import java.util.UUID

class MockContactRepository : ContactRepository {

    private val defaultContacts = listOf(
        Contact(
            id = "contact_ramesh_sharma",
            name = "Ramesh Sharma",
            relation = "Family • Son",
            phoneMasked = "+91 98101 11101",
            initials = "RS",
            rawPhoneNumber = "+919810111101",
            isRealDeviceContact = false
        ),
        Contact(
            id = "contact_ramesh_kumar",
            name = "Ramesh Kumar",
            relation = "Neighbor • Clinic Friend",
            phoneMasked = "+91 98204 22204",
            initials = "RK",
            rawPhoneNumber = "+919820422204",
            isRealDeviceContact = false
        ),
        Contact(
            id = "contact_priya_verma",
            name = "Priya Verma",
            relation = "Family • Daughter",
            phoneMasked = "+91 97318 33318",
            initials = "PV",
            rawPhoneNumber = "+919731833318",
            isRealDeviceContact = false
        ),
        Contact(
            id = "contact_dr_mehta",
            name = "Dr. Anil Mehta",
            relation = "Family Doctor",
            phoneMasked = "+91 99450 44450",
            initials = "AM",
            rawPhoneNumber = "+919945044450",
            isRealDeviceContact = false
        )
    )

    private val dynamicContacts = mutableListOf<Contact>()

    override fun getAllContacts(): List<Contact> {
        return dynamicContacts + defaultContacts
    }

    override fun findByName(query: String): List<Contact> {
        val cleaned = query.trim().lowercase()
        if (cleaned.isEmpty()) return emptyList()
        return getAllContacts().filter { contact ->
            val lowerName = contact.name.lowercase()
            lowerName.contains(cleaned) ||
                lowerName.split(" ").any { part -> part.startsWith(cleaned) || cleaned.contains(part) }
        }
    }

    override fun mergeDeviceContacts(deviceContacts: List<Contact>) {
        deviceContacts.forEach { contact ->
            val exists = (dynamicContacts + defaultContacts).any {
                it.name.equals(contact.name, ignoreCase = true)
            }
            if (!exists) {
                dynamicContacts.add(contact)
            }
        }
    }

    override fun addOrUpdateContact(name: String, phone: String, relation: String): Contact {
        val cleanName = name.trim().ifBlank { "New Contact" }
        val cleanPhone = phone.trim().ifBlank { "+91 98000 00000" }
        val contact = Contact(
            id = "custom_contact_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            relation = relation,
            phoneMasked = cleanPhone,
            initials = AndroidDeviceDataReader.buildInitials(cleanName),
            rawPhoneNumber = cleanPhone,
            isRealDeviceContact = true
        )
        dynamicContacts.removeAll { it.name.equals(cleanName, ignoreCase = true) }
        dynamicContacts.add(0, contact)
        return contact
    }
}
