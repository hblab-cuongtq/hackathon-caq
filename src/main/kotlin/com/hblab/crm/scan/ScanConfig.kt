package com.hblab.crm.scan

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

/** Singleton — 1 dòng duy nhất, seed sẵn ở `V2__seed_accounts.sql`. */
@Entity
@Table(name = "scan_config")
class ScanConfig(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "interval_seconds", nullable = false)
    var intervalSeconds: Int = 60,

    @Column(name = "updated_by", nullable = false)
    var updatedBy: UUID,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
)

interface ScanConfigRepository : JpaRepository<ScanConfig, UUID>
