package com.hblab.crm.scan

import java.time.Instant

data class ScanCycleLogResponse(
    val runAt: Instant,
    val companiesScanned: Int,
    val newFindingsCount: Int,
    val timelineEntriesAdded: Int,
    val durationMs: Int,
    val errorMessage: String?,
    val isAggregate: Boolean,
) {
    companion object {
        fun from(log: ScanCycleLog) = ScanCycleLogResponse(
            runAt = log.runAt,
            companiesScanned = log.companiesScanned,
            newFindingsCount = log.newFindingsCount,
            timelineEntriesAdded = log.timelineEntriesAdded,
            durationMs = log.durationMs,
            errorMessage = log.errorMessage,
            isAggregate = log.isAggregate,
        )
    }
}
