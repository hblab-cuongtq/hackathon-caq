package com.hblab.crm.ingestion

import com.hblab.crm.crm.SourceVersion
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.util.UUID

data class VersionSwitchRequest(@field:NotNull val version: SourceVersion)

data class SnapshotResponse(
    val id: UUID,
    val companyId: UUID,
    val fetchedAt: Instant,
    val readable: Boolean,
    val errorMessage: String?,
) {
    companion object {
        fun from(snapshot: Snapshot) = SnapshotResponse(
            id = snapshot.id,
            companyId = snapshot.companyId,
            fetchedAt = snapshot.fetchedAt,
            readable = snapshot.readable,
            errorMessage = snapshot.errorMessage,
        )
    }
}

data class FindingResponse(
    val id: UUID,
    val snapshotId: UUID,
    val companyId: UUID,
    val statement: String,
    val signalType: SignalType,
    val quoteText: String,
    val confidenceLevel: ConfidenceLevel,
    val extractedAt: Instant,
) {
    companion object {
        fun from(finding: Finding) = FindingResponse(
            id = finding.id,
            snapshotId = finding.snapshotId,
            companyId = finding.companyId,
            statement = finding.statement,
            signalType = finding.signalType,
            quoteText = finding.quoteText,
            confidenceLevel = finding.confidenceLevel,
            extractedAt = finding.extractedAt,
        )
    }
}

data class SourceExcerptResponse(
    val snapshotId: UUID,
    val excerpt: String,
    val highlightStart: Int,
    val highlightEnd: Int,
)
