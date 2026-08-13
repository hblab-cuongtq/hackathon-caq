package com.hblab.crm.scan

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.scheduling.TriggerContext
import java.time.Instant

class ScanIntervalTriggerTest {

    /** FR-5.4: chu kỳ đọc động mỗi lần tính thời điểm chạy kế tiếp. */
    @Test
    fun `schedules next run relative to last completion using the current interval`() {
        val lastCompletion = Instant.parse("2026-01-01T00:00:00Z")
        val context = mock<TriggerContext>()
        whenever(context.lastCompletion()).thenReturn(lastCompletion)
        val trigger = ScanIntervalTrigger { 30 }

        val next = trigger.nextExecution(context)

        assertEquals(lastCompletion.plusSeconds(30), next)
    }

    /** Đổi chu kỳ ở lần gọi sau phải có hiệu lực ngay — không cache giá trị cũ. */
    @Test
    fun `reflects an interval change on the very next call`() {
        val lastCompletion = Instant.parse("2026-01-01T00:00:00Z")
        val context = mock<TriggerContext>()
        whenever(context.lastCompletion()).thenReturn(lastCompletion)
        var interval = 60
        val trigger = ScanIntervalTrigger { interval }

        assertEquals(lastCompletion.plusSeconds(60), trigger.nextExecution(context))
        interval = 5
        assertEquals(lastCompletion.plusSeconds(5), trigger.nextExecution(context))
    }

    @Test
    fun `falls back to now when there is no previous completion`() {
        val context = mock<TriggerContext>()
        whenever(context.lastCompletion()).thenReturn(null)
        val before = Instant.now()

        val next = ScanIntervalTrigger { 10 }.nextExecution(context)

        assertTrue(!next.isBefore(before.plusSeconds(10)))
    }
}
