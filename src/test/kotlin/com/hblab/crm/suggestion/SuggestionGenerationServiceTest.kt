package com.hblab.crm.suggestion

import com.hblab.crm.crm.Company
import com.hblab.crm.crm.CompanyType
import com.hblab.crm.ingestion.ConfidenceLevel
import com.hblab.crm.ingestion.Finding
import com.hblab.crm.ingestion.SignalType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

class SuggestionGenerationServiceTest {

    private val suggestionRepository = mock<SuggestionRepository>()
    private val service = SuggestionGenerationService(suggestionRepository)

    private val company = Company(
        name = "Acme",
        industry = "Tech",
        companyType = CompanyType.TECH_STARTUP,
        ownerAccountId = UUID.randomUUID(),
    )

    private fun finding(signalType: SignalType) = Finding(
        snapshotId = UUID.randomUUID(),
        companyId = company.id,
        statement = "Acme sắp tăng tốc",
        signalType = signalType,
        quoteText = "trích dẫn",
        confidenceLevel = ConfidenceLevel.CHAC,
        extractedAt = Instant.now(),
    )

    private fun stubSave() {
        doAnswer { it.getArgument<Suggestion>(0) }.whenever(suggestionRepository).save(any())
    }

    /** FR-3.1: mọi phát hiện mới đều sinh ít nhất 1 gợi ý thêm tin timeline. */
    @Test
    fun `always generates an ADD_TIMELINE suggestion`() {
        stubSave()
        val suggestions = service.generateFromFinding(company, finding(SignalType.FUNDING))

        assertEquals(1, suggestions.size)
        assertEquals(SuggestionType.ADD_TIMELINE, suggestions[0].suggestionType)
    }

    /** Tín hiệu HIRING/EXPANSION thêm 1 gợi ý UPDATE_FIELD nhắm cột size. */
    @Test
    fun `generates an additional UPDATE_FIELD suggestion for HIRING`() {
        stubSave()
        val suggestions = service.generateFromFinding(company, finding(SignalType.HIRING))

        assertEquals(2, suggestions.size)
        val updateField = suggestions.first { it.suggestionType == SuggestionType.UPDATE_FIELD }
        assertEquals(SuggestibleCompanyField.SIZE, updateField.targetField)
        assertTrue(suggestions.any { it.suggestionType == SuggestionType.ADD_TIMELINE })
    }
}
