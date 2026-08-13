package com.hblab.crm.crm

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

@Entity
@Table(name = "contact")
class Contact(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "company_id", nullable = false)
    var companyId: UUID,

    @Column(nullable = false)
    var name: String,

    var title: String? = null,

    var email: String? = null,

    @Column(name = "is_primary_contact", nullable = false)
    var isPrimaryContact: Boolean = false,
)

interface ContactRepository : JpaRepository<Contact, UUID> {
    fun findByCompanyId(companyId: UUID): List<Contact>
    fun findByCompanyIdAndIsPrimaryContactTrue(companyId: UUID): Optional<Contact>
}
