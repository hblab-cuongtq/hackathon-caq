package com.hblab.crm.scan

import com.hblab.crm.crm.Company
import com.hblab.crm.crm.CompanyRepository
import com.hblab.crm.crm.CompanyType
import com.hblab.crm.crm.EntryType
import com.hblab.crm.crm.TimelineEntry
import com.hblab.crm.crm.TimelineEntryRepository
import com.hblab.crm.ingestion.ConfidenceLevel
import com.hblab.crm.ingestion.Finding
import com.hblab.crm.ingestion.FindingExtractionService
import com.hblab.crm.ingestion.SignalType
import com.hblab.crm.ingestion.Snapshot
import com.hblab.crm.ingestion.SnapshotService
import com.hblab.crm.shared.AiToggleState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.mockito.kotlin.any
import org.junit.jupiter.api.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

class ScanCycleRunnerTest {

    private val companyRepository = mock<CompanyRepository>()
    private val snapshotService = mock<SnapshotService>()
    private val findingExtractionService = mock<FindingExtractionService>()
    private val timelineEntryRepository = mock<TimelineEntryRepository>()
    private val scanCycleLogRepository = mock<ScanCycleLogRepository>()

    private fun runner(aiEnabled: Boolean = true) = ScanCycleRunner(
        companyRepository,
        snapshotService,
        findingExtractionService,
        timelineEntryRepository,
        scanCycleLogRepository,
        AiToggleState(aiEnabled),
    )

    private val company = Company(
        name = "Acme", industry = "Tech", companyType = CompanyType.TECH_STARTUP, ownerAccountId = UUID.randomUUID(),
    )

    private fun stubLogSave() {
        doAnswer { it.getArgument<ScanCycleLog>(0) }.whenever(scanCycleLogRepository).save(any())
    }

    /** FR-6.3: AI tắt -> vòng quét dừng hẳn, không đụng gì. */
    @Test
    fun `does nothing when AI is disabled`() {
        runner(aiEnabled = false).runOnce()

        verifyNoInteractions(companyRepository, snapshotService, findingExtractionService, scanCycleLogRepository)
    }

    /** FR-5.3: nội dung không đổi so với bản lưu gần nhất -> không rút phát hiện, không thêm timeline. */
    @Test
    fun `skips extraction when content is unchanged since the last snapshot`() {
        stubLogSave()
        whenever(companyRepository.findByIsWatchedTrue()).thenReturn(listOf(company))
        val previous = Snapshot(companyId = company.id, sourceLabel = "acme", rawContent = "nội dung cũ", fetchedAt = Instant.now(), readable = true)
        val newSnapshot = Snapshot(companyId = company.id, sourceLabel = "acme", rawContent = "nội dung cũ", fetchedAt = Instant.now(), readable = true)
        whenever(snapshotService.listByCompany(company.id)).thenReturn(listOf(previous))
        whenever(snapshotService.readAndStore(company, company.currentSourceVersion)).thenReturn(newSnapshot)

        runner().runOnce()

        verify(findingExtractionService, never()).extractAndSave(any(), any())
        verify(timelineEntryRepository, never()).save(any())
        val logCaptor = argumentCaptor<ScanCycleLog>()
        verify(scanCycleLogRepository).save(logCaptor.capture())
        assertEquals(1, logCaptor.firstValue.companiesScanned)
        assertEquals(0, logCaptor.firstValue.newFindingsCount)
        assertEquals(0, logCaptor.firstValue.timelineEntriesAdded)
    }

    /** FR-5.2: nội dung mới -> rút phát hiện + tự thêm timeline "do hệ thống thêm" kèm câu trích. */
    @Test
    fun `adds a SYSTEM_SCAN timeline entry per new finding when content changed`() {
        stubLogSave()
        whenever(companyRepository.findByIsWatchedTrue()).thenReturn(listOf(company))
        val newSnapshot = Snapshot(companyId = company.id, sourceLabel = "acme", rawContent = "nội dung mới", fetchedAt = Instant.now(), readable = true)
        whenever(snapshotService.listByCompany(company.id)).thenReturn(emptyList())
        whenever(snapshotService.readAndStore(company, company.currentSourceVersion)).thenReturn(newSnapshot)
        val finding = Finding(
            snapshotId = newSnapshot.id, companyId = company.id, statement = "Acme vừa gọi vốn",
            signalType = SignalType.FUNDING, quoteText = "gọi vốn 5 triệu đô", confidenceLevel = ConfidenceLevel.CHAC,
        )
        whenever(findingExtractionService.extractAndSave(company, newSnapshot)).thenReturn(listOf(finding))
        doAnswer { it.getArgument<TimelineEntry>(0) }.whenever(timelineEntryRepository).save(any())

        runner().runOnce()

        val entryCaptor = argumentCaptor<TimelineEntry>()
        verify(timelineEntryRepository).save(entryCaptor.capture())
        assertEquals(EntryType.SYSTEM_SCAN, entryCaptor.firstValue.entryType)
        assertTrue(entryCaptor.firstValue.description.contains("gọi vốn 5 triệu đô"))
        val logCaptor = argumentCaptor<ScanCycleLog>()
        verify(scanCycleLogRepository).save(logCaptor.capture())
        assertEquals(1, logCaptor.firstValue.newFindingsCount)
        assertEquals(1, logCaptor.firstValue.timelineEntriesAdded)
    }

    /** FR-5.5: cứ mỗi 10 vòng, ghi thêm 1 dòng tổng hợp cộng dồn. */
    @Test
    fun `writes an aggregate row every 10th cycle`() {
        stubLogSave()
        whenever(companyRepository.findByIsWatchedTrue()).thenReturn(emptyList())
        whenever(scanCycleLogRepository.countByIsAggregateFalse()).thenReturn(10L)
        val priorCycles = List(10) {
            ScanCycleLog(companiesScanned = 1, newFindingsCount = 1, timelineEntriesAdded = 1, durationMs = 5)
        }
        whenever(scanCycleLogRepository.findAllByIsAggregateFalse()).thenReturn(priorCycles)

        runner().runOnce()

        val logCaptor = argumentCaptor<ScanCycleLog>()
        verify(scanCycleLogRepository, org.mockito.kotlin.times(2)).save(logCaptor.capture())
        val aggregate = logCaptor.allValues.first { it.isAggregate }
        assertEquals(10, aggregate.companiesScanned)
        assertEquals(10, aggregate.newFindingsCount)
        assertEquals(10, aggregate.timelineEntriesAdded)
    }
}
