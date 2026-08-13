package com.hblab.crm.admin

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

enum class ToggleAction { TAT, MO }

@Entity
@Table(name = "ai_toggle_log")
class AiToggleLog(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "toggled_by", nullable = false)
    var toggledBy: UUID,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var action: ToggleAction,

    @Column(name = "toggled_at", nullable = false)
    var toggledAt: Instant = Instant.now(),
)

interface AiToggleLogRepository : JpaRepository<AiToggleLog, UUID>
