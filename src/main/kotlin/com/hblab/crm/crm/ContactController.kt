package com.hblab.crm.crm

import com.hblab.crm.shared.currentActor
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class ContactController(private val contactService: ContactService) {

    @GetMapping("/companies/{companyId}/contacts")
    fun listByCompany(@PathVariable companyId: UUID): List<ContactResponse> =
        contactService.listByCompany(companyId).map(ContactResponse::from)

    @PostMapping("/companies/{companyId}/contacts")
    fun create(@PathVariable companyId: UUID, @Valid @RequestBody request: ContactRequest): ResponseEntity<ContactResponse> {
        val contact = contactService.create(companyId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ContactResponse.from(contact))
    }

    @PutMapping("/contacts/{contactId}")
    fun update(@PathVariable contactId: UUID, @Valid @RequestBody request: ContactRequest): ContactResponse =
        ContactResponse.from(contactService.update(contactId, request))

    @DeleteMapping("/contacts/{contactId}")
    fun delete(@PathVariable contactId: UUID): ResponseEntity<Void> {
        contactService.delete(contactId, currentActor())
        return ResponseEntity.noContent().build()
    }
}
