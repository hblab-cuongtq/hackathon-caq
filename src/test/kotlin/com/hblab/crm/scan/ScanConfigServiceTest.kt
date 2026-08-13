package com.hblab.crm.scan

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.UUID

class ScanConfigServiceTest {

    private val scanConfigRepository = mock<ScanConfigRepository>()
    private val service = ScanConfigService(scanConfigRepository, 60)

    /** FR-6.2: giải quyết câu hỏi #6 — chặn giá trị phi thực tế ngoài biên hợp lệ. */
    @Test
    fun `rejects an interval below the minimum`() {
        assertThrows(IllegalArgumentException::class.java) {
            service.update(0, UUID.randomUUID())
        }
    }

    @Test
    fun `rejects an interval above the maximum`() {
        assertThrows(IllegalArgumentException::class.java) {
            service.update(999_999, UUID.randomUUID())
        }
    }

    /** FR-6.2: đổi chu kỳ có hiệu lực ngay — đọc lại thấy giá trị mới ngay sau khi update. */
    @Test
    fun `update persists the new interval and current reads reflect it immediately`() {
        val existing = ScanConfig(intervalSeconds = 60, updatedBy = UUID.randomUUID())
        whenever(scanConfigRepository.findAll()).thenReturn(listOf(existing))
        doAnswer { it.getArgument<ScanConfig>(0) }.whenever(scanConfigRepository).save(any())

        val updated = service.update(30, UUID.randomUUID())

        assertEquals(30, updated.intervalSeconds)
        assertEquals(30, existing.intervalSeconds)
    }

    @Test
    fun `falls back to the configured default when no row exists yet`() {
        whenever(scanConfigRepository.findAll()).thenReturn(emptyList())

        assertEquals(60, service.currentIntervalSeconds())
    }
}
