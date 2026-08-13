package com.hblab.crm.suggestion

import com.hblab.crm.ingestion.ConfidenceLevel
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

enum class SuggestionType { ADD_TIMELINE, UPDATE_FIELD }
enum class SuggestionStatus { PENDING, APPROVED, EDITED_APPROVED, DISMISSED }

/** Cột Company mà 1 gợi ý UPDATE_FIELD nhắm tới khi được duyệt — xem `V3__suggestion_and_notification_gaps.sql`. */
enum class SuggestibleCompanyField { COUNTRY, SIZE, WEBSITE }

@Entity
@Table(name = "suggestion")
class Suggestion(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "finding_id", nullable = false)
    var findingId: UUID,

    @Column(name = "company_id", nullable = false)
    var companyId: UUID,

    @Column(name = "owner_account_id", nullable = false)
    var ownerAccountId: UUID,

    @Enumerated(EnumType.STRING)
    @Column(name = "suggestion_type", nullable = false)
    var suggestionType: SuggestionType,

    @Enumerated(EnumType.STRING)
    @Column(name = "target_field")
    var targetField: SuggestibleCompanyField? = null,

    @Column(name = "current_value")
    var currentValue: String? = null,

    @Column(name = "proposed_value", nullable = false)
    var proposedValue: String,

    @Column(name = "evidence_quote", nullable = false)
    var evidenceQuote: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "confidence_level", nullable = false)
    var confidenceLevel: ConfidenceLevel,

    @Column(name = "consequence_if_wrong", nullable = false)
    var consequenceIfWrong: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: SuggestionStatus = SuggestionStatus.PENDING,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
)

interface SuggestionRepository : JpaRepository<Suggestion, UUID> {
    fun findByOwnerAccountIdAndStatus(ownerAccountId: UUID, status: SuggestionStatus): List<Suggestion>
}
