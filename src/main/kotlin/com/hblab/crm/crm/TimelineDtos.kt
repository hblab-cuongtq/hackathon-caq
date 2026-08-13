package com.hblab.crm.crm

import com.hblab.crm.shared.Origin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.util.UUID

data class ActivityRequest(
    @field:NotNull val occurredAt: Instant,
    @field:NotBlank val type: String,
    @field:NotBlank val description: String,
    val relatedContactId: UUID? = null,
)

data class TimelineEntryResponse(
    val id: UUID,
    val entryType: EntryType,
    val occurredAt: Instant,
    val description: String,
    val addedBy: Origin,
) {
    companion object {
        fun from(entry: TimelineEntry) = TimelineEntryResponse(
            id = entry.id,
            entryType = entry.entryType,
            occurredAt = entry.occurredAt,
            description = entry.description,
            addedBy = entry.addedBy,
        )
    }
}
