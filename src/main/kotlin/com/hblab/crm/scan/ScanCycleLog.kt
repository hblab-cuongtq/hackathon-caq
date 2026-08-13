package com.hblab.crm.scan

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "scan_cycle_log")
class ScanCycleLog(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "run_at", nullable = false)
    var runAt: Instant = Instant.now(),

    @Column(name = "companies_scanned", nullable = false)
    var companiesScanned: Int = 0,

    @Column(name = "new_findings_count", nullable = false)
    var newFindingsCount: Int = 0,

    @Column(name = "timeline_entries_added", nullable = false)
    var timelineEntriesAdded: Int = 0,

    @Column(name = "duration_ms", nullable = false)
    var durationMs: Int = 0,

    @Column(name = "error_message")
    var errorMessage: String? = null,

    @Column(name = "is_aggregate", nullable = false)
    var isAggregate: Boolean = false,
)

interface ScanCycleLogRepository : JpaRepository<ScanCycleLog, UUID> {
    fun findAllByOrderByRunAtDesc(): List<ScanCycleLog>
    fun findAllByIsAggregateFalse(): List<ScanCycleLog>
    fun countByIsAggregateFalse(): Long
}
