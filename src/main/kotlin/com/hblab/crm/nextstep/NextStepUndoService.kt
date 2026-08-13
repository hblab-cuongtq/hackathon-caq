package com.hblab.crm.nextstep

import com.hblab.crm.crm.OpportunityRepository
import com.hblab.crm.crm.isOpen
import com.hblab.crm.shared.ActionWindowExpiredException
import com.hblab.crm.shared.Origin
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Service
class NextStepUndoService(
    private val autoLogRepository: NextStepAutoLogRepository,
    private val undoLogRepository: NextStepUndoLogRepository,
    private val opportunityRepository: OpportunityRepository,
) {

    /** FR-4.6: Hoàn tác 1 bấm, chỉ hiệu lực trong 7 ngày kể từ lúc hệ thống tự đặt gần nhất. */
    @Transactional
    fun undoLatestForOpportunity(opportunityId: UUID, undoneBy: UUID): NextStepUndoLog {
        val autoLog = autoLogRepository.findFirstByOpportunityIdOrderBySetAtDesc(opportunityId)
            ?: throw NoSuchElementException("Không có lần tự đặt Next Step nào cho cơ hội $opportunityId")

        if (undoLogRepository.findByAutoLogId(autoLog.id) != null) {
            throw ActionWindowExpiredException("Lần tự đặt này đã được hoàn tác trước đó")
        }
        if (Duration.between(autoLog.setAt, Instant.now()).toDays() >= 7) {
            throw ActionWindowExpiredException("Đã quá 7 ngày kể từ lúc hệ thống tự đặt, không hoàn tác được nữa")
        }

        val opportunity = opportunityRepository.findById(opportunityId)
            .orElseThrow { NoSuchElementException("Không tìm thấy cơ hội $opportunityId") }
        opportunity.nextStep = autoLog.oldNextStep
        opportunity.nextStepDueDate = autoLog.oldDueDate
        opportunity.nextStepSetBy = Origin.USER
        opportunity.nextStepWarningFlag = opportunity.stage.isOpen() &&
            (opportunity.nextStep.isNullOrBlank() || opportunity.nextStepDueDate == null)
        opportunityRepository.save(opportunity)

        return undoLogRepository.save(
            NextStepUndoLog(
                autoLogId = autoLog.id,
                undoneBy = undoneBy,
                restoredNextStep = autoLog.oldNextStep,
                restoredDueDate = autoLog.oldDueDate,
            ),
        )
    }
}
