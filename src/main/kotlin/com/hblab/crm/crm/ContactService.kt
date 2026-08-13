package com.hblab.crm.crm

import com.hblab.crm.shared.Actor
import com.hblab.crm.shared.DomainGuard
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ContactService(private val contactRepository: ContactRepository) {

    fun listByCompany(companyId: UUID): List<Contact> = contactRepository.findByCompanyId(companyId)

    fun getById(id: UUID): Contact =
        contactRepository.findById(id).orElseThrow { NoSuchElementException("Không tìm thấy người liên hệ $id") }

    /** FR-1.2: đúng 1 người/công ty được đánh dấu đầu mối chính — người cũ tự bỏ đánh dấu. */
    @Transactional
    fun create(companyId: UUID, request: ContactRequest): Contact {
        if (request.isPrimaryContact) unmarkExistingPrimary(companyId)
        val contact = Contact(
            companyId = companyId,
            name = request.name,
            title = request.title,
            email = request.email,
            isPrimaryContact = request.isPrimaryContact,
        )
        return contactRepository.save(contact)
    }

    @Transactional
    fun update(id: UUID, request: ContactRequest): Contact {
        val contact = getById(id)
        if (request.isPrimaryContact && !contact.isPrimaryContact) unmarkExistingPrimary(contact.companyId)
        contact.name = request.name
        contact.title = request.title
        contact.email = request.email
        contact.isPrimaryContact = request.isPrimaryContact
        return contactRepository.save(contact)
    }

    fun delete(id: UUID, actor: Actor) {
        DomainGuard.requireHuman(actor, "xoá người liên hệ")
        contactRepository.deleteById(id)
    }

    private fun unmarkExistingPrimary(companyId: UUID) {
        contactRepository.findByCompanyIdAndIsPrimaryContactTrue(companyId).ifPresent {
            it.isPrimaryContact = false
            contactRepository.save(it)
        }
    }
}
