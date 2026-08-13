package com.hblab.crm.suggestion

import com.hblab.crm.crm.Company
import com.hblab.crm.crm.CompanyRepository
import com.hblab.crm.crm.CompanyType
import com.hblab.crm.crm.EntryType
import com.hblab.crm.crm.TimelineEntry
import com.hblab.crm.crm.TimelineEntryRepository
import com.hblab.crm.ingestion.ConfidenceLevel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.Optional
import java.util.UUID

class SuggestionDecisionServiceTest {

    private val suggestionRepository = mock<SuggestionRepository>()
    private val suggestionDecisionRepository = mock<SuggestionDecisionRepository>()
    private val companyRepository = mock<CompanyRepository>()
    private val timelineEntryRepository = mock<TimelineEntryRepository>()
    private val service = SuggestionDecisionService(
        suggestionRepository,
        suggestionDecisionRepository,
        companyRepository,
        timelineEntryRepository,
    )

    private fun stubSuggestion(suggestion: Suggestion) {
        whenever(suggestionRepository.findById(suggestion.id)).thenReturn(Optional.of(suggestion))
        doAnswer { it.getArgument<Suggestion>(0) }.whenever(suggestionRepository).save(any())
        doAnswer { it.getArgument<SuggestionDecision>(0) }.whenever(suggestionDecisionRepository).save(any())
    }

    /** FR-3.3: Duyệt nguyên văn -> thêm đúng proposedValue vào timeline. */
    @Test
    fun `approve applies ADD_TIMELINE suggestion verbatim`() {
        val suggestion = Suggestion(
            findingId = UUID.randomUUID(),
            companyId = UUID.randomUUID(),
            ownerAccountId = UUID.randomUUID(),
            suggestionType = SuggestionType.ADD_TIMELINE,
            proposedValue = "Acme vừa gọi vốn Series A",
            evidenceQuote = "trích",
            confidenceLevel = ConfidenceLevel.CHAC,
            consequenceIfWrong = "hệ quả",
        )
        stubSuggestion(suggestion)
        doAnswer { it.getArgument<TimelineEntry>(0) }.whenever(timelineEntryRepository).save(any())

        val result = service.approve(suggestion.id, UUID.randomUUID())

        assertEquals(SuggestionStatus.APPROVED, result.status)
        val captor = argumentCaptor<TimelineEntry>()
        verify(timelineEntryRepository).save(captor.capture())
        assertEquals("Acme vừa gọi vốn Series A", captor.firstValue.description)
        assertEquals(EntryType.NOTE, captor.firstValue.entryType)
        val decisionCaptor = argumentCaptor<SuggestionDecision>()
        verify(suggestionDecisionRepository).save(decisionCaptor.capture())
        assertEquals(DecisionType.DUYET, decisionCaptor.firstValue.decision)
    }

    /** FR-3.3, FR-3.5: Sửa rồi duyệt -> áp dụng editedValue, đếm là SUA. */
    @Test
    fun `editApprove applies edited value to target company field and counts as SUA`() {
        val company = Company(
            name = "Acme",
            industry = "Tech",
            companyType = CompanyType.TECH_STARTUP,
            size = "10-50",
            ownerAccountId = UUID.randomUUID(),
        )
        val suggestion = Suggestion(
            findingId = UUID.randomUUID(),
            companyId = company.id,
            ownerAccountId = company.ownerAccountId,
            suggestionType = SuggestionType.UPDATE_FIELD,
            targetField = SuggestibleCompanyField.SIZE,
            currentValue = "10-50",
            proposedValue = "50-100",
            evidenceQuote = "trích",
            confidenceLevel = ConfidenceLevel.CO_THE,
            consequenceIfWrong = "hệ quả",
        )
        stubSuggestion(suggestion)
        whenever(companyRepository.findById(company.id)).thenReturn(Optional.of(company))
        doAnswer { it.getArgument<Company>(0) }.whenever(companyRepository).save(any())

        val result = service.editApprove(suggestion.id, UUID.randomUUID(), "80-120")

        assertEquals(SuggestionStatus.EDITED_APPROVED, result.status)
        assertEquals("80-120", company.size)
        val decisionCaptor = argumentCaptor<SuggestionDecision>()
        verify(suggestionDecisionRepository).save(decisionCaptor.capture())
        assertEquals(DecisionType.SUA, decisionCaptor.firstValue.decision)
        assertEquals("80-120", decisionCaptor.firstValue.editedValue)
    }

    /** FR-3.3, FR-3.4: Bỏ -> không có gì xảy ra với hồ sơ/timeline. */
    @Test
    fun `dismiss does not touch company or timeline`() {
        val suggestion = Suggestion(
            findingId = UUID.randomUUID(),
            companyId = UUID.randomUUID(),
            ownerAccountId = UUID.randomUUID(),
            suggestionType = SuggestionType.ADD_TIMELINE,
            proposedValue = "nội dung",
            evidenceQuote = "trích",
            confidenceLevel = ConfidenceLevel.DOAN,
            consequenceIfWrong = "hệ quả",
        )
        stubSuggestion(suggestion)

        val result = service.dismiss(suggestion.id, UUID.randomUUID(), DismissReason.DA_CU)

        assertEquals(SuggestionStatus.DISMISSED, result.status)
        verify(timelineEntryRepository, never()).save(any())
        verify(companyRepository, never()).save(any())
        val decisionCaptor = argumentCaptor<SuggestionDecision>()
        verify(suggestionDecisionRepository).save(decisionCaptor.capture())
        assertEquals(DecisionType.BO, decisionCaptor.firstValue.decision)
        assertEquals(DismissReason.DA_CU, decisionCaptor.firstValue.dismissReason)
        assertNull(decisionCaptor.firstValue.editedValue)
    }
}
