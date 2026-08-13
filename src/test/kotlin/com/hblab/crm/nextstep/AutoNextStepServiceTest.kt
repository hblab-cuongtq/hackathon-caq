package com.hblab.crm.nextstep

import com.hblab.crm.crm.Company
import com.hblab.crm.crm.CompanyType
import com.hblab.crm.crm.Opportunity
import com.hblab.crm.crm.OpportunityRepository
import com.hblab.crm.crm.Stage
import com.hblab.crm.ingestion.ConfidenceLevel
import com.hblab.crm.ingestion.Finding
import com.hblab.crm.ingestion.SignalType
import com.hblab.crm.shared.AiToggleState
import com.hblab.crm.shared.Origin
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class AutoNextStepServiceTest {

    private val opportunityRepository = mock<OpportunityRepository>()
    private val autoLogRepository = mock<NextStepAutoLogRepository>()

    private fun service(aiEnabled: Boolean = true) =
        AutoNextStepService(opportunityRepository, autoLogRepository, AiToggleState(aiEnabled))

    private val company = Company(
        name = "Acme", industry = "Tech", companyType = CompanyType.TECH_STARTUP, ownerAccountId = UUID.randomUUID(),
    )

    private fun notableFunding() = Finding(
        snapshotId = UUID.randomUUID(),
        companyId = company.id,
        statement = "Acme vừa gọi vốn",
        signalType = SignalType.FUNDING,
        quoteText = "gọi được 5 triệu đô",
        confidenceLevel = ConfidenceLevel.CHAC,
        extractedAt = Instant.now(),
    )

    private fun stubRepos() {
        doAnswer { it.getArgument<Opportunity>(0) }.whenever(opportunityRepository).save(any())
        doAnswer { it.getArgument<NextStepAutoLog>(0) }.whenever(autoLogRepository).save(any())
    }

    /** FR-4.1, FR-4.2, FR-4.3: đặt ngay Next Step + ngày hạn theo độ gấp loại tín hiệu (FUNDING = 2 ngày). */
    @Test
    fun `sets next step immediately for a notable finding on an open opportunity`() {
        stubRepos()
        val opportunity = Opportunity(companyId = company.id, name = "Deal", stage = Stage.TIEP_CAN)
        whenever(opportunityRepository.findByCompanyId(company.id)).thenReturn(listOf(opportunity))

        val logs = service().evaluateAndApply(company, notableFunding())

        assertEquals(1, logs.size)
        assertEquals(Origin.SYSTEM, opportunity.nextStepSetBy)
        assertEquals(LocalDate.now().plusDays(2), opportunity.nextStepDueDate)
        assertTrue(opportunity.nextStep!!.contains("gọi được 5 triệu đô"))
    }

    /** Không đủ ngưỡng "đáng chú ý" (không phải CHAC) -> không làm gì. */
    @Test
    fun `does nothing for a low-confidence finding`() {
        stubRepos()
        val opportunity = Opportunity(companyId = company.id, name = "Deal", stage = Stage.TIEP_CAN)
        whenever(opportunityRepository.findByCompanyId(company.id)).thenReturn(listOf(opportunity))
        val weakFinding = notableFunding().apply { confidenceLevel = ConfidenceLevel.CO_THE }

        val logs = service().evaluateAndApply(company, weakFinding)

        assertTrue(logs.isEmpty())
        assertNull(opportunity.nextStep)
        verify(opportunityRepository, never()).save(any())
    }

    /** FR-6.3: AI tắt -> không tự đặt gì. */
    @Test
    fun `does nothing when AI is disabled`() {
        stubRepos()
        val opportunity = Opportunity(companyId = company.id, name = "Deal", stage = Stage.TIEP_CAN)
        whenever(opportunityRepository.findByCompanyId(company.id)).thenReturn(listOf(opportunity))

        val logs = service(aiEnabled = false).evaluateAndApply(company, notableFunding())

        assertTrue(logs.isEmpty())
        verify(opportunityRepository, never()).save(any())
    }

    /** FR-4.9: không đè Next Step do người nhập tay và chưa tới hạn. */
    @Test
    fun `does not overwrite a user-set next step that is not yet due`() {
        stubRepos()
        val opportunity = Opportunity(companyId = company.id, name = "Deal", stage = Stage.TIEP_CAN).apply {
            nextStep = "Gọi khách hàng tuần sau"
            nextStepDueDate = LocalDate.now().plusDays(10)
            nextStepSetBy = Origin.USER
        }
        whenever(opportunityRepository.findByCompanyId(company.id)).thenReturn(listOf(opportunity))

        val logs = service().evaluateAndApply(company, notableFunding())

        assertTrue(logs.isEmpty())
        assertEquals("Gọi khách hàng tuần sau", opportunity.nextStep)
        assertEquals(Origin.USER, opportunity.nextStepSetBy)
    }

    /** Cơ hội đã đóng (Thắng/Thua) -> bỏ qua, không tự đặt. */
    @Test
    fun `ignores closed opportunities`() {
        stubRepos()
        val closed = Opportunity(companyId = company.id, name = "Deal", stage = Stage.THANG)
        whenever(opportunityRepository.findByCompanyId(company.id)).thenReturn(listOf(closed))

        val logs = service().evaluateAndApply(company, notableFunding())

        assertTrue(logs.isEmpty())
        assertNull(closed.nextStep)
    }
}
