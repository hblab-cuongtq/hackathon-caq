package com.hblab.crm.ingestion

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

enum class SignalType { FUNDING, EXEC_HIRE, EXPANSION, HIRING, NEW_BUSINESS, OTHER }

/** FR-2: CHAC = trích thẳng, không suy luận · CO_THE = suy 1 bước từ nguồn cụ thể · DOAN = không có bằng chứng trực tiếp. */
enum class ConfidenceLevel { CHAC, CO_THE, DOAN }

@Entity
@Table(name = "finding")
class Finding(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "snapshot_id", nullable = false)
    var snapshotId: UUID,

    @Column(name = "company_id", nullable = false)
    var companyId: UUID,

    @Column(nullable = false)
    var statement: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "signal_type", nullable = false)
    var signalType: SignalType,

    @Column(name = "quote_text", nullable = false)
    var quoteText: String,

    @Column(name = "quote_position")
    var quotePosition: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "confidence_level", nullable = false)
    var confidenceLevel: ConfidenceLevel,

    @Column(name = "extracted_at", nullable = false)
    var extractedAt: Instant = Instant.now(),
)

interface FindingRepository : JpaRepository<Finding, UUID> {
    fun findByCompanyIdOrderByExtractedAtDesc(companyId: UUID): List<Finding>
}
