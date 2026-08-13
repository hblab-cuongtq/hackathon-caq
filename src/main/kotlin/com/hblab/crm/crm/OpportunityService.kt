package com.hblab.crm.crm

import com.hblab.crm.shared.Actor
import com.hblab.crm.shared.DomainGuard
import com.hblab.crm.shared.Origin
import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Service
class OpportunityService(
    private val opportunityRepository: OpportunityRepository,
    private val timelineEntryRepository: TimelineEntryRepository,
) {

    fun create(companyId: UUID, request: OpportunityRequest): Opportunity {
        val opportunity = Opportunity(
            companyId = companyId,
            name = request.name,
            expectedValue = request.expectedValue,
            expectedCloseMonth = request.expectedCloseMonth,
            stage = request.stage,
        )
        recomputeNextStepWarning(opportunity)
        return opportunityRepository.save(opportunity)
    }

    fun getById(id: UUID): Opportunity =
        opportunityRepository.findById(id).orElseThrow { NoSuchElementException("Không tìm thấy cơ hội $id") }

    fun listByCompany(companyId: UUID): List<Opportunity> = opportunityRepository.findByCompanyId(companyId)

    /** FR-1.14: lọc theo giai đoạn / tình trạng quá hạn Next Step. */
    fun filter(stage: Stage?, nextStepOverdue: Boolean?): List<Opportunity> {
        val spec = Specification<Opportunity> { root, _, cb ->
            val predicates = mutableListOf<Predicate>()
            if (stage != null) predicates += cb.equal(root.get<Stage>("stage"), stage)
            if (nextStepOverdue == true) {
                predicates += cb.isNotNull(root.get<LocalDate>("nextStepDueDate"))
                predicates += cb.lessThan(root.get("nextStepDueDate"), LocalDate.now())
            }
            cb.and(*predicates.toTypedArray())
        }
        return opportunityRepository.findAll(spec)
    }

    /**
     * FR-1.4, FR-1.6: kéo-thả đổi giai đoạn, không chặn đi lùi/nhảy cóc.
     * FR-7.1, FR-7.2: chỉ người dùng thật mới đổi được giai đoạn (kể cả sang Thắng/Thua).
     */
    @Transactional
    fun changeStage(id: UUID, targetStage: Stage, actor: Actor): Opportunity {
        DomainGuard.requireHuman(actor, "đổi giai đoạn cơ hội")
        val opportunity = getById(id)
        val previousStage = opportunity.stage
        opportunity.stage = targetStage

        // FR-1.7: vào Đủ điều kiện mà thiếu 1 trong 2 dấu hiệu -> cờ cảnh báo, không chặn.
        if (targetStage == Stage.DU_DIEU_KIEN) {
            opportunity.qualificationWarningFlag =
                opportunity.needSignal.isNullOrBlank() || opportunity.budgetSignal.isNullOrBlank()
        }
        // FR-1.11: chuyển sang Thua mà thiếu lý do -> cờ cảnh báo, không chặn.
        if (targetStage == Stage.THUA) {
            opportunity.lossWarningFlag = opportunity.lossReason.isNullOrBlank()
        }
        recomputeNextStepWarning(opportunity)
        val saved = opportunityRepository.save(opportunity)

        timelineEntryRepository.save(
            TimelineEntry(
                companyId = opportunity.companyId,
                relatedOpportunityId = opportunity.id,
                entryType = EntryType.STAGE_CHANGE,
                occurredAt = Instant.now(),
                description = "Cơ hội \"${opportunity.name}\" đổi giai đoạn: $previousStage → $targetStage",
                addedBy = Origin.USER,
            ),
        )
        return saved
    }

    /** FR-1.7: bổ sung dấu hiệu nhu cầu/ngân sách, optional, bỏ được. */
    fun updateQualificationSignals(id: UUID, request: QualificationRequest): Opportunity {
        val opportunity = getById(id)
        opportunity.needSignal = request.needSignal
        opportunity.needSignalSource = request.needSignalSource
        opportunity.budgetSignal = request.budgetSignal
        opportunity.budgetSignalSource = request.budgetSignalSource
        opportunity.qualificationWarningFlag =
            opportunity.needSignal.isNullOrBlank() || opportunity.budgetSignal.isNullOrBlank()
        return opportunityRepository.save(opportunity)
    }

    /** FR-1.11: bổ sung lý do thua, optional, bỏ được. */
    fun updateLossReason(id: UUID, request: LossReasonRequest): Opportunity {
        val opportunity = getById(id)
        opportunity.lossReason = request.lossReason
        opportunity.lossWarningFlag = opportunity.lossReason.isNullOrBlank()
        return opportunityRepository.save(opportunity)
    }

    /** FR-1.10: đặt/sửa tay Next Step + ngày hạn, lưu được dù thiếu 1 ô. */
    fun updateNextStep(id: UUID, request: NextStepRequest): Opportunity {
        val opportunity = getById(id)
        opportunity.nextStep = request.nextStep
        opportunity.nextStepDueDate = request.dueDate
        opportunity.nextStepSetBy = Origin.USER
        recomputeNextStepWarning(opportunity)
        return opportunityRepository.save(opportunity)
    }

    private fun recomputeNextStepWarning(opportunity: Opportunity) {
        opportunity.nextStepWarningFlag =
            opportunity.stage.isOpen() && (opportunity.nextStep.isNullOrBlank() || opportunity.nextStepDueDate == null)
    }
}
