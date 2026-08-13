package com.hblab.crm.crm

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.Optional
import java.util.UUID

/** US-02, FR-1.2: đúng 1 người/công ty được đánh dấu đầu mối chính. */
class ContactServiceTest {

    private val repository = mock<ContactRepository>()
    private val service = ContactService(repository)

    @Test
    fun `marking a new primary contact unmarks the previous one`() {
        val companyId = UUID.randomUUID()
        val existingPrimary = Contact(companyId = companyId, name = "Old PIC", isPrimaryContact = true)
        whenever(repository.findByCompanyIdAndIsPrimaryContactTrue(companyId)).thenReturn(Optional.of(existingPrimary))
        doAnswer { it.getArgument<Contact>(0) }.whenever(repository).save(any())

        val created = service.create(companyId, ContactRequest(name = "New PIC", isPrimaryContact = true))

        assertFalse(existingPrimary.isPrimaryContact)
        assertTrue(created.isPrimaryContact)
    }
}
