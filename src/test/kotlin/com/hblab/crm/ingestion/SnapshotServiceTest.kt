package com.hblab.crm.ingestion

import com.hblab.crm.crm.Company
import com.hblab.crm.crm.CompanyType
import com.hblab.crm.crm.SourceVersion
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.UUID

class SnapshotServiceTest {

    private val snapshotRepository = mock<SnapshotRepository>()
    private val sourceProvider = mock<CompanySourceProvider>()
    private val service = SnapshotService(snapshotRepository, sourceProvider)

    private val company = Company(
        name = "Acme",
        industry = "Tech",
        companyType = CompanyType.TECH_STARTUP,
        ownerAccountId = UUID.randomUUID(),
    )

    /** FR-2.1, FR-2.8: đọc được -> lưu bản lưu nguyên văn, mỗi lần đọc là 1 bản ghi mới. */
    @Test
    fun `readAndStore saves readable content verbatim`() {
        whenever(sourceProvider.fetch(company, SourceVersion.AFTER))
            .thenReturn(SourceFetchResult.Readable("nội dung mới", "acme.com (AFTER)"))
        doAnswer { it.getArgument<Snapshot>(0) }.whenever(snapshotRepository).save(any())

        val snapshot = service.readAndStore(company, SourceVersion.AFTER)

        assertTrue(snapshot.readable)
        assertEquals("nội dung mới", snapshot.rawContent)
    }

    /** FR-2.9: nguồn không đọc được -> ghi nhận rõ ràng, không đoán/bịa nội dung. */
    @Test
    fun `readAndStore records unreadable source instead of guessing`() {
        whenever(sourceProvider.fetch(company, SourceVersion.BEFORE))
            .thenReturn(SourceFetchResult.Unreadable("acme.com (BEFORE)", "không tìm thấy file"))
        doAnswer { it.getArgument<Snapshot>(0) }.whenever(snapshotRepository).save(any())

        val snapshot = service.readAndStore(company, SourceVersion.BEFORE)

        assertFalse(snapshot.readable)
        assertEquals("", snapshot.rawContent)
        assertEquals("không tìm thấy file", snapshot.errorMessage)
    }
}
