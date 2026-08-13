package com.hblab.crm.crm

import com.hblab.crm.shared.Origin
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

enum class EntryType { ACTIVITY, STAGE_CHANGE, NOTE, SYSTEM_SCAN }

@Entity
@Table(name = "timeline_entry")
class TimelineEntry(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "company_id", nullable = false)
    var companyId: UUID,

    @Column(name = "related_opportunity_id")
    var relatedOpportunityId: UUID? = null,

    @Column(name = "related_contact_id")
    var relatedContactId: UUID? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false)
    var entryType: EntryType,

    @Column(name = "occurred_at", nullable = false)
    var occurredAt: Instant,

    @Column(nullable = false)
    var description: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "added_by", nullable = false)
    var addedBy: Origin,
)

interface TimelineEntryRepository : JpaRepository<TimelineEntry, UUID> {
    fun findByCompanyIdOrderByOccurredAtDesc(companyId: UUID): List<TimelineEntry>
}
