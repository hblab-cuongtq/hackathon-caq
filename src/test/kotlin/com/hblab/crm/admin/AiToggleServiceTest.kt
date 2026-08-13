package com.hblab.crm.admin

import com.hblab.crm.shared.AiToggleState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.UUID

class AiToggleServiceTest {

    private val aiToggleLogRepository = mock<AiToggleLogRepository>()

    /** FR-6.3: tắt AI có hiệu lực ngay trên cờ runtime dùng chung. */
    @Test
    fun `disabling flips the shared runtime flag immediately`() {
        val aiToggleState = AiToggleState(true)
        val service = AiToggleService(aiToggleState, aiToggleLogRepository)
        doAnswer { it.getArgument<AiToggleLog>(0) }.whenever(aiToggleLogRepository).save(any())

        service.setEnabled(false, UUID.randomUUID())

        assertFalse(aiToggleState.isEnabled())
        assertFalse(service.currentStatus())
    }

    /** FR-6.5: mỗi lần bật/tắt đều ghi log kèm ai, hành động gì. */
    @Test
    fun `logs the toggle action with who did it`() {
        val service = AiToggleService(AiToggleState(true), aiToggleLogRepository)
        doAnswer { it.getArgument<AiToggleLog>(0) }.whenever(aiToggleLogRepository).save(any())
        val actor = UUID.randomUUID()

        service.setEnabled(false, actor)

        val captor = argumentCaptor<AiToggleLog>()
        verify(aiToggleLogRepository).save(captor.capture())
        assertEquals(ToggleAction.TAT, captor.firstValue.action)
        assertEquals(actor, captor.firstValue.toggledBy)
    }

    @Test
    fun `re-enabling logs MO`() {
        val service = AiToggleService(AiToggleState(false), aiToggleLogRepository)
        doAnswer { it.getArgument<AiToggleLog>(0) }.whenever(aiToggleLogRepository).save(any())

        val result = service.setEnabled(true, UUID.randomUUID())

        assertTrue(result)
        val captor = argumentCaptor<AiToggleLog>()
        verify(aiToggleLogRepository).save(captor.capture())
        assertEquals(ToggleAction.MO, captor.firstValue.action)
    }
}
