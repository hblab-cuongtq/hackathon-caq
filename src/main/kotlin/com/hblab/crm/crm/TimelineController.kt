package com.hblab.crm.crm

import com.hblab.crm.shared.currentActor
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class TimelineController(private val timelineService: TimelineService) {

    @PostMapping("/companies/{companyId}/activities")
    fun addActivity(@PathVariable companyId: UUID, @Valid @RequestBody request: ActivityRequest): ResponseEntity<TimelineEntryResponse> {
        val entry = timelineService.addActivity(companyId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(TimelineEntryResponse.from(entry))
    }

    @GetMapping("/companies/{companyId}/timeline")
    fun listByCompany(@PathVariable companyId: UUID): List<TimelineEntryResponse> =
        timelineService.listByCompany(companyId).map(TimelineEntryResponse::from)

    @DeleteMapping("/timeline-entries/{entryId}")
    fun delete(@PathVariable entryId: UUID): ResponseEntity<Void> {
        timelineService.delete(entryId, currentActor())
        return ResponseEntity.noContent().build()
    }
}
