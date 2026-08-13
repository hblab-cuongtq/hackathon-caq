package com.hblab.crm.crm

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.util.UUID

enum class CompanyType { TRADITIONAL, IT_SOLUTION, IT_PRODUCT, TECH_STARTUP, ITO_OTHER }

/** FR-8.3: 2 phiên bản bản chụp mỗi công ty — "trước" và "sau" khi có tin mới. */
enum class SourceVersion { BEFORE, AFTER }

@Entity
@Table(name = "company")
class Company(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var industry: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "company_type", nullable = false)
    var companyType: CompanyType,

    var country: String? = null,

    var size: String? = null,

    var website: String? = null,

    @Column(name = "is_watched", nullable = false)
    var isWatched: Boolean = false,

    @Enumerated(EnumType.STRING)
    @Column(name = "current_source_version", nullable = false)
    var currentSourceVersion: SourceVersion = SourceVersion.BEFORE,

    @Column(name = "owner_account_id", nullable = false)
    var ownerAccountId: UUID,
)

interface CompanyRepository : JpaRepository<Company, UUID>, JpaSpecificationExecutor<Company> {
    fun findByIsWatchedTrue(): List<Company>
}
