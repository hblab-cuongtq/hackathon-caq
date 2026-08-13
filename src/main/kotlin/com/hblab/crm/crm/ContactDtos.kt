package com.hblab.crm.crm

import jakarta.validation.constraints.NotBlank
import java.util.UUID

data class ContactRequest(
    @field:NotBlank val name: String,
    val title: String? = null,
    val email: String? = null,
    val isPrimaryContact: Boolean = false,
)

data class ContactResponse(
    val id: UUID,
    val companyId: UUID,
    val name: String,
    val title: String?,
    val email: String?,
    val isPrimaryContact: Boolean,
) {
    companion object {
        fun from(contact: Contact) = ContactResponse(
            id = contact.id,
            companyId = contact.companyId,
            name = contact.name,
            title = contact.title,
            email = contact.email,
            isPrimaryContact = contact.isPrimaryContact,
        )
    }
}
