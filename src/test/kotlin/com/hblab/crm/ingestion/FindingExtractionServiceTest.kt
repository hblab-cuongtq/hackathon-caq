package com.hblab.crm.ingestion

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.hblab.crm.crm.Company
import com.hblab.crm.crm.CompanyType
import com.hblab.crm.shared.AiToggleState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import org.springframework.context.ApplicationEventPublisher
import java.time.Instant
import java.util.UUID

class FindingExtractionServiceTest {

    private val findingRepository = mock<FindingRepository>()
    private val llmClient = mock<LlmClient>()
    private val objectMapper = jacksonObjectMapper()
    private val eventPublisher = mock<ApplicationEventPublisher>()

    private val company = Company(
        name = "Acme",
        industry = "Tech",
        companyType = CompanyType.TECH_STARTUP,
        ownerAccountId = UUID.randomUUID(),
    )

    private val snapshot = Snapshot(
        companyId = company.id,
        sourceLabel = "acme.com (AFTER)",
        rawContent = "Acme vừa gọi được vòng vốn Series A 5 triệu đô. CEO cũ đã nghỉ hưu.",
        fetchedAt = Instant.now(),
        readable = true,
    )

    private fun service(aiEnabled: Boolean) =
        FindingExtractionService(findingRepository, llmClient, AiToggleState(aiEnabled), objectMapper, eventPublisher)

    /** FR-2.5, NFR-13: giữ phát hiện có câu trích khớp nguyên văn, bỏ phát hiện trích sai/bịa. */
    @Test
    fun `keeps only findings whose quote appears verbatim in the snapshot`() {
        whenever(llmClient.complete(any(), any())).thenReturn(
            """
            [
              {"statement":"Acme sắp tăng tốc go-to-market","signalType":"FUNDING","quoteText":"vừa gọi được vòng vốn Series A 5 triệu đô","confidenceLevel":"CHAC"},
              {"statement":"Một nhận định bịa","signalType":"OTHER","quoteText":"câu này không có trong bản lưu","confidenceLevel":"DOAN"}
            ]
            """.trimIndent(),
        )
        doAnswer { it.getArgument<Finding>(0) }.whenever(findingRepository).save(any())

        val findings = service(aiEnabled = true).extractAndSave(company, snapshot)

        assertEquals(1, findings.size)
        val finding = findings.first()
        assertEquals("vừa gọi được vòng vốn Series A 5 triệu đô", finding.quoteText)
        val expectedStart = snapshot.rawContent.indexOf(finding.quoteText)
        assertEquals("$expectedStart:${expectedStart + finding.quoteText.length}", finding.quotePosition)
    }

    /** FR-6.3: khi AI tắt, không sinh phát hiện mới — không được gọi LLM. */
    @Test
    fun `does nothing when AI is disabled`() {
        val findings = service(aiEnabled = false).extractAndSave(company, snapshot)

        assertTrue(findings.isEmpty())
        verifyNoInteractions(llmClient)
    }
}
