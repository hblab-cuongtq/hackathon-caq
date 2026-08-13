package com.hblab.crm.nextstep

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "next_step_undo_log")
class NextStepUndoLog(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "auto_log_id", nullable = false, unique = true)
    var autoLogId: UUID,

    @Column(name = "undone_by", nullable = false)
    var undoneBy: UUID,

    @Column(name = "restored_next_step")
    var restoredNextStep: String? = null,

    @Column(name = "restored_due_date")
    var restoredDueDate: LocalDate? = null,

    @Column(name = "undone_at", nullable = false)
    var undoneAt: Instant = Instant.now(),
)

interface NextStepUndoLogRepository : JpaRepository<NextStepUndoLog, UUID> {
    fun findByAutoLogId(autoLogId: UUID): NextStepUndoLog?
}
