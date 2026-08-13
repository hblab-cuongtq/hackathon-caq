package com.hblab.crm.nextstep

import com.hblab.crm.crm.Opportunity
import com.hblab.crm.crm.OpportunityRepository
import com.hblab.crm.crm.Stage
import com.hblab.crm.shared.ActionWindowExpiredException
import com.hblab.crm.shared.Origin
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.util.Optional
import java.util.UUID

class NextStepUndoServiceTest {

    private val autoLogRepository = mock<NextStepAutoLogRepository>()
    private val undoLogRepository = mock<NextStepUndoLogRepository>()
    private val opportunityRepository = mock<OpportunityRepository>()
    private val service = NextStepUndoService(autoLogRepository, undoLogRepository, opportunityRepository)

    private fun stubSaves() {
        doAnswer { it.getArgument<Opportunity>(0) }.whenever(opportunityRepository).save(any())
        doAnswer { it.getArgument<NextStepUndoLog>(0) }.whenever(undoLogRepository).save(any())
    }

    /** FR-4.6: hoàn tác 1 bấm trong 7 ngày -> khôi phục đúng giá trị cũ. */
    @Test
    fun `undo restores old value within 7 days`() {
        stubSaves()
        val opportunity = Opportunity(companyId = UUID.randomUUID(), name = "Deal", stage = Stage.TIEP_CAN).apply {
            nextStep = "Do hệ thống đặt"
            nextStepDueDate = LocalDate.now().plusDays(2)
            nextStepSetBy = Origin.SYSTEM
        }
        val autoLog = NextStepAutoLog(
            opportunityId = opportunity.id,
            findingId = UUID.randomUUID(),
            oldNextStep = "Giá trị cũ",
            oldDueDate = LocalDate.now().plusDays(20),
            newNextStep = "Do hệ thống đặt",
            newDueDate = LocalDate.now().plusDays(2),
            setAt = Instant.now().minus(Duration.ofDays(1)),
        )
        whenever(autoLogRepository.findFirstByOpportunityIdOrderBySetAtDesc(opportunity.id)).thenReturn(autoLog)
        whenever(undoLogRepository.findByAutoLogId(autoLog.id)).thenReturn(null)
        whenever(opportunityRepository.findById(opportunity.id)).thenReturn(Optional.of(opportunity))

        service.undoLatestForOpportunity(opportunity.id, UUID.randomUUID())

        assertEquals("Giá trị cũ", opportunity.nextStep)
        assertEquals(LocalDate.now().plusDays(20), opportunity.nextStepDueDate)
        assertEquals(Origin.USER, opportunity.nextStepSetBy)
    }

    /** T-7: hết cửa sổ 7 ngày -> không hoàn tác được nữa. */
    @Test
    fun `undo fails after the 7-day window`() {
        val opportunityId = UUID.randomUUID()
        val autoLog = NextStepAutoLog(
            opportunityId = opportunityId,
            findingId = UUID.randomUUID(),
            newNextStep = "Do hệ thống đặt",
            newDueDate = LocalDate.now().plusDays(2),
            setAt = Instant.now().minus(Duration.ofDays(8)),
        )
        whenever(autoLogRepository.findFirstByOpportunityIdOrderBySetAtDesc(opportunityId)).thenReturn(autoLog)
        whenever(undoLogRepository.findByAutoLogId(autoLog.id)).thenReturn(null)

        assertThrows(ActionWindowExpiredException::class.java) {
            service.undoLatestForOpportunity(opportunityId, UUID.randomUUID())
        }
    }

    /** Đã hoàn tác 1 lần rồi -> không hoàn tác lại được nữa. */
    @Test
    fun `undo fails if already undone`() {
        val opportunityId = UUID.randomUUID()
        val autoLog = NextStepAutoLog(
            opportunityId = opportunityId,
            findingId = UUID.randomUUID(),
            newNextStep = "Do hệ thống đặt",
            newDueDate = LocalDate.now().plusDays(2),
            setAt = Instant.now().minus(Duration.ofDays(1)),
        )
        whenever(autoLogRepository.findFirstByOpportunityIdOrderBySetAtDesc(opportunityId)).thenReturn(autoLog)
        whenever(undoLogRepository.findByAutoLogId(autoLog.id)).thenReturn(
            NextStepUndoLog(autoLogId = autoLog.id, undoneBy = UUID.randomUUID()),
        )

        assertThrows(ActionWindowExpiredException::class.java) {
            service.undoLatestForOpportunity(opportunityId, UUID.randomUUID())
        }
    }
}
