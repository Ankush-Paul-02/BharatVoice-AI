package com.bharatvoice.ai.data.repository

import com.bharatvoice.ai.domain.model.Contact
import com.bharatvoice.ai.domain.repository.ContactRepository

class MockContactRepository : ContactRepository {

    private val contacts = listOf(
        Contact(
            id = "contact_ramesh_sharma",
            name = "Ramesh Sharma",
            relation = "Family • Son",
            phoneMasked = "+91 98••• ••101",
            initials = "RS"
        ),
        Contact(
            id = "contact_ramesh_kumar",
            name = "Ramesh Kumar",
            relation = "Neighbor • Clinic Friend",
            phoneMasked = "+91 98••• ••204",
            initials = "RK"
        ),
        Contact(
            id = "contact_priya_verma",
            name = "Priya Verma",
            relation = "Family • Daughter",
            phoneMasked = "+91 97••• ••318",
            initials = "PV"
        ),
        Contact(
            id = "contact_dr_mehta",
            name = "Dr. Anil Mehta",
            relation = "Family Doctor",
            phoneMasked = "+91 99••• ••450",
            initials = "AM"
        )
    )

    override fun getAllContacts(): List<Contact> = contacts

    override fun findByName(query: String): List<Contact> {
        val cleaned = query.trim().lowercase()
        if (cleaned.isEmpty()) return emptyList()
        return contacts.filter { contact ->
            val lowerName = contact.name.lowercase()
            lowerName.contains(cleaned) ||
                lowerName.split(" ").any { part -> part.startsWith(cleaned) || cleaned.contains(part) }
        }
    }
}
