package com.hblab.crm.suggestion

import com.hblab.crm.crm.CompanyRepository
import com.hblab.crm.crm.EntryType
import com.hblab.crm.crm.TimelineEntry
import com.hblab.crm.crm.TimelineEntryRepository
import com.hblab.crm.shared.Origin
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Service
class SuggestionDecisionService(
    private val suggestionRepository: SuggestionRepository,
    private val suggestionDecisionRepository: SuggestionDecisionRepository,
    private val companyRepository: CompanyRepository,
    private val timelineEntryRepository: TimelineEntryRepository,
) {

    fun listPendingForOwner(ownerAccountId: UUID): List<Suggestion> =
        suggestionRepository.findByOwnerAccountIdAndStatus(ownerAccountId, SuggestionStatus.PENDING)

    fun getById(id: UUID): Suggestion =
        suggestionRepository.findById(id).orElseThrow { NoSuchElementException("Không tìm thấy gợi ý $id") }

    /** FR-3.3: Duyệt nguyên văn — áp dụng đúng proposedValue. */
    @Transactional
    fun approve(id: UUID, decidedBy: UUID): Suggestion {
        val suggestion = getById(id)
        apply(suggestion, suggestion.proposedValue)
        suggestion.status = SuggestionStatus.APPROVED
        recordDecision(suggestion, decidedBy, DecisionType.DUYET)
        return suggestionRepository.save(suggestion)
    }

    /** FR-3.3, FR-3.5: Sửa rồi duyệt — đếm là SUA, tách bạch khỏi DUYET. */
    @Transactional
    fun editApprove(id: UUID, decidedBy: UUID, editedValue: String): Suggestion {
        val suggestion = getById(id)
        apply(suggestion, editedValue)
        suggestion.status = SuggestionStatus.EDITED_APPROVED
        recordDecision(suggestion, decidedBy, DecisionType.SUA, editedValue = editedValue)
        return suggestionRepository.save(suggestion)
    }

    /** FR-3.3, FR-3.4: Bỏ — không có gì xảy ra với hồ sơ, chỉ ghi quyết định + lý do. */
    @Transactional
    fun dismiss(id: UUID, decidedBy: UUID, reason: DismissReason): Suggestion {
        val suggestion = getById(id)
        suggestion.status = SuggestionStatus.DISMISSED
        recordDecision(suggestion, decidedBy, DecisionType.BO, dismissReason = reason)
        return suggestionRepository.save(suggestion)
    }

    private fun apply(suggestion: Suggestion, value: String) {
        when (suggestion.suggestionType) {
            SuggestionType.ADD_TIMELINE -> timelineEntryRepository.save(
                TimelineEntry(
                    companyId = suggestion.companyId,
                    entryType = EntryType.NOTE,
                    occurredAt = Instant.now(),
                    description = value,
                    addedBy = Origin.USER,
                ),
            )
            SuggestionType.UPDATE_FIELD -> {
                val company = companyRepository.findById(suggestion.companyId)
                    .orElseThrow { NoSuchElementException("Không tìm thấy công ty ${suggestion.companyId}") }
                when (suggestion.targetField) {
                    SuggestibleCompanyField.COUNTRY -> company.country = value
                    SuggestibleCompanyField.SIZE -> company.size = value
                    SuggestibleCompanyField.WEBSITE -> company.website = value
                    null -> error("Gợi ý UPDATE_FIELD thiếu targetField — dữ liệu không hợp lệ")
                }
                companyRepository.save(company)
            }
        }
    }

    private fun recordDecision(
        suggestion: Suggestion,
        decidedBy: UUID,
        decision: DecisionType,
        dismissReason: DismissReason? = null,
        editedValue: String? = null,
    ) {
        val now = Instant.now()
        suggestionDecisionRepository.save(
            SuggestionDecision(
                suggestionId = suggestion.id,
                decidedBy = decidedBy,
                decision = decision,
                dismissReason = dismissReason,
                editedValue = editedValue,
                decidedAt = now,
                secondsToDecide = Duration.between(suggestion.createdAt, now).seconds.toInt().coerceAtLeast(0),
            ),
        )
    }
}
