package com.hblab.crm.scan

import com.hblab.crm.crm.CompanyRepository
import com.hblab.crm.crm.EntryType
import com.hblab.crm.crm.TimelineEntry
import com.hblab.crm.crm.TimelineEntryRepository
import com.hblab.crm.ingestion.FindingExtractionService
import com.hblab.crm.ingestion.SnapshotService
import com.hblab.crm.shared.AiToggleState
import com.hblab.crm.shared.Origin
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.Instant

/**
 * FR-5.2, FR-5.3: 1 vòng quét = với mỗi công ty Đang theo dõi, đọc lại nguồn → so với bản lưu gần
 * nhất → nếu nội dung mới thì rút phát hiện → tự thêm mục timeline "do hệ thống thêm" cho mỗi
 * phát hiện, kèm câu trích. Không dừng chờ duyệt ở bước nào — tái sử dụng nguyên vẹn
 * `SnapshotService`/`FindingExtractionService` của Nhóm 2 (không có logic đọc/rút phát hiện riêng).
 */
@Component
class ScanCycleRunner(
    private val companyRepository: CompanyRepository,
    private val snapshotService: SnapshotService,
    private val findingExtractionService: FindingExtractionService,
    private val timelineEntryRepository: TimelineEntryRepository,
    private val scanCycleLogRepository: ScanCycleLogRepository,
    private val aiToggleState: AiToggleState,
) {

    /** FR-6.3: khi AI tắt, vòng quét dừng hẳn — không quét, không sinh log, không sinh nội dung mới. */
    fun runOnce() {
        if (!aiToggleState.isEnabled()) return

        val start = Instant.now()
        val watchedCompanies = companyRepository.findByIsWatchedTrue()
        var newFindingsCount = 0
        var timelineEntriesAdded = 0
        var errorMessage: String? = null

        try {
            for (company in watchedCompanies) {
                val previousLatest = snapshotService.listByCompany(company.id).firstOrNull()
                val newSnapshot = snapshotService.readAndStore(company, company.currentSourceVersion)
                val hasNewContent = newSnapshot.readable && newSnapshot.rawContent != (previousLatest?.rawContent ?: "")
                if (!hasNewContent) continue

                val findings = findingExtractionService.extractAndSave(company, newSnapshot)
                findings.forEach { finding ->
                    timelineEntryRepository.save(
                        TimelineEntry(
                            companyId = company.id,
                            entryType = EntryType.SYSTEM_SCAN,
                            occurredAt = Instant.now(),
                            description = "${finding.statement} — trích: \"${finding.quoteText}\"",
                            addedBy = Origin.SYSTEM,
                        ),
                    )
                    timelineEntriesAdded++
                }
                newFindingsCount += findings.size
            }
        } catch (ex: Exception) {
            errorMessage = ex.message ?: ex.javaClass.simpleName
        }

        val durationMs = Duration.between(start, Instant.now()).toMillis().toInt()
        scanCycleLogRepository.save(
            ScanCycleLog(
                runAt = start,
                companiesScanned = watchedCompanies.size,
                newFindingsCount = newFindingsCount,
                timelineEntriesAdded = timelineEntriesAdded,
                durationMs = durationMs,
                errorMessage = errorMessage,
                isAggregate = false,
            ),
        )
        writeAggregateIfDue()
    }

    /** FR-5.5: cứ mỗi 10 vòng, thêm 1 dòng tổng hợp cộng dồn từ đầu tới giờ. */
    private fun writeAggregateIfDue() {
        val cycleCount = scanCycleLogRepository.countByIsAggregateFalse()
        if (cycleCount == 0L || cycleCount % 10 != 0L) return

        val allCycles = scanCycleLogRepository.findAllByIsAggregateFalse()
        scanCycleLogRepository.save(
            ScanCycleLog(
                runAt = Instant.now(),
                companiesScanned = allCycles.sumOf { it.companiesScanned },
                newFindingsCount = allCycles.sumOf { it.newFindingsCount },
                timelineEntriesAdded = allCycles.sumOf { it.timelineEntriesAdded },
                durationMs = allCycles.sumOf { it.durationMs },
                errorMessage = null,
                isAggregate = true,
            ),
        )
    }
}
