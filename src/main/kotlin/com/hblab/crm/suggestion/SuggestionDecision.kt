package com.hblab.crm.suggestion

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

/** FR-3.3, FR-3.5: DUYET và SUA (sửa rồi duyệt) phải tách bạch nhau, không cộng dồn. */
enum class DecisionType { DUYET, SUA, BO }

enum class DismissReason { SAI, DUNG_KHONG_LIEN_QUAN, DA_CU, HIEU_SAI_NGU_CANH, KHAC }

@Entity
@Table(name = "suggestion_decision")
class SuggestionDecision(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "suggestion_id", nullable = false)
    var suggestionId: UUID,

    @Column(name = "decided_by", nullable = false)
    var decidedBy: UUID,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var decision: DecisionType,

    @Enumerated(EnumType.STRING)
    @Column(name = "dismiss_reason")
    var dismissReason: DismissReason? = null,

    @Column(name = "edited_value")
    var editedValue: String? = null,

    @Column(name = "decided_at", nullable = false)
    var decidedAt: Instant = Instant.now(),

    @Column(name = "seconds_to_decide", nullable = false)
    var secondsToDecide: Int,
)

interface SuggestionDecisionRepository : JpaRepository<SuggestionDecision, UUID>
