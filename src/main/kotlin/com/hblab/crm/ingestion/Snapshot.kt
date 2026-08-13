package com.hblab.crm.ingestion

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "snapshot")
class Snapshot(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "company_id", nullable = false)
    var companyId: UUID,

    @Column(name = "source_label", nullable = false)
    var sourceLabel: String,

    @Column(name = "raw_content", nullable = false)
    var rawContent: String,

    @Column(name = "fetched_at", nullable = false)
    var fetchedAt: Instant,

    @Column(nullable = false)
    var readable: Boolean,

    @Column(name = "error_message")
    var errorMessage: String? = null,
)

interface SnapshotRepository : JpaRepository<Snapshot, UUID> {
    fun findByCompanyIdOrderByFetchedAtDesc(companyId: UUID): List<Snapshot>
}
