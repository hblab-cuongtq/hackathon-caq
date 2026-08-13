package com.hblab.crm.crm

import com.hblab.crm.shared.Actor
import com.hblab.crm.shared.AutomationForbiddenException
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.Optional
import java.util.UUID

class OpportunityServiceTest {

    private val opportunityRepository = mock<OpportunityRepository>()
    private val timelineEntryRepository = mock<TimelineEntryRepository>()
    private val service = OpportunityService(opportunityRepository, timelineEntryRepository)

    private fun stub(opportunity: Opportunity) {
        whenever(opportunityRepository.findById(opportunity.id)).thenReturn(Optional.of(opportunity))
        doAnswer { it.getArgument<Opportunity>(0) }.whenever(opportunityRepository).save(any())
        doAnswer { it.getArgument<TimelineEntry>(0) }.whenever(timelineEntryRepository).save(any())
    }

    /** FR-7.1, FR-7.2, T-10: không entrypoint nào (kể cả ngoài UI) được tự đổi giai đoạn. */
    @Test
    fun `changeStage blocks non-human actor`() {
        val opportunity = Opportunity(companyId = UUID.randomUUID(), name = "Deal A", stage = Stage.TIEP_CAN)
        stub(opportunity)

        assertThrows(AutomationForbiddenException::class.java) {
            service.changeStage(opportunity.id, Stage.THANG, Actor.System)
        }
    }

    /** US-04, FR-1.6: kéo thả tự do, đi lùi/nhảy cóc không bị chặn. */
    @Test
    fun `changeStage allows arbitrary jump for a human actor`() {
        val opportunity = Opportunity(companyId = UUID.randomUUID(), name = "Deal B", stage = Stage.TIEP_CAN)
        stub(opportunity)

        assertDoesNotThrow {
            service.changeStage(opportunity.id, Stage.THUA, Actor.User(UUID.randomUUID()))
        }
        assertEquals(Stage.THUA, opportunity.stage)
    }

    /** FR-1.7: vào Đủ điều kiện thiếu dấu hiệu -> cờ cảnh báo, không chặn thao tác. */
    @Test
    fun `entering DU_DIEU_KIEN without signals raises qualification warning`() {
        val opportunity = Opportunity(companyId = UUID.randomUUID(), name = "Deal C", stage = Stage.TIEP_CAN)
        stub(opportunity)

        service.changeStage(opportunity.id, Stage.DU_DIEU_KIEN, Actor.User(UUID.randomUUID()))

        assertTrue(opportunity.qualificationWarningFlag)
    }

    /** FR-1.11: chuyển sang Thua thiếu lý do -> cờ cảnh báo, không chặn thao tác. */
    @Test
    fun `entering THUA without loss reason raises loss warning`() {
        val opportunity = Opportunity(companyId = UUID.randomUUID(), name = "Deal D", stage = Stage.THUONG_LUONG)
        stub(opportunity)

        service.changeStage(opportunity.id, Stage.THUA, Actor.User(UUID.randomUUID()))

        assertTrue(opportunity.lossWarningFlag)
    }

    /** FR-1.10: cơ hội mở thiếu Next Step hoặc ngày hạn vẫn lưu được, mang cờ cảnh báo. */
    @Test
    fun `updateNextStep with missing due date raises warning but still saves`() {
        val opportunity = Opportunity(companyId = UUID.randomUUID(), name = "Deal E", stage = Stage.TIEP_CAN)
        stub(opportunity)

        val result = service.updateNextStep(opportunity.id, NextStepRequest(nextStep = "Gọi lại", dueDate = null))

        assertTrue(result.nextStepWarningFlag)
        assertEquals("Gọi lại", result.nextStep)
    }
}
