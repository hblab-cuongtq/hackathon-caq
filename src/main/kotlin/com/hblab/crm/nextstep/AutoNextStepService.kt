package com.hblab.crm.nextstep

import com.hblab.crm.crm.Company
import com.hblab.crm.crm.Opportunity
import com.hblab.crm.crm.OpportunityRepository
import com.hblab.crm.crm.isOpen
import com.hblab.crm.ingestion.ConfidenceLevel
import com.hblab.crm.ingestion.Finding
import com.hblab.crm.ingestion.SignalType
import com.hblab.crm.shared.AiToggleState
import com.hblab.crm.shared.Origin
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

/**
 * FR-4.1 → FR-4.9.
 *
 * Tiêu chí "phát hiện đáng chú ý" (giải quyết câu hỏi #1 trong `docs/requirements.analysis.md`):
 * `confidenceLevel == CHAC` và `signalType != OTHER` — chỉ tín hiệu chắc chắn, có phân loại rõ
 * ràng mới đủ ngưỡng tự đặt Next Step ngay. Mọi phát hiện (kể cả phát hiện đủ ngưỡng này) vẫn đi
 * qua hàng đợi gợi ý ở Nhóm 3 song song — chấp nhận trùng thông báo cho tình huống hiếm/quan
 * trọng thay vì có nguy cơ bỏ sót.
 */
@Service
class AutoNextStepService(
    private val opportunityRepository: OpportunityRepository,
    private val autoLogRepository: NextStepAutoLogRepository,
    private val aiToggleState: AiToggleState,
) {

    @Transactional
    fun evaluateAndApply(company: Company, finding: Finding): List<NextStepAutoLog> {
        if (!aiToggleState.isEnabled()) return emptyList()
        if (!isNotable(finding)) return emptyList()

        val openOpportunities = opportunityRepository.findByCompanyId(company.id).filter { it.stage.isOpen() }
        return openOpportunities.mapNotNull { applyTo(it, finding) }
    }

    private fun isNotable(finding: Finding): Boolean =
        finding.confidenceLevel == ConfidenceLevel.CHAC && finding.signalType != SignalType.OTHER

    private fun applyTo(opportunity: Opportunity, finding: Finding): NextStepAutoLog? {
        // FR-4.9: không đè Next Step do người nhập tay và chưa tới hạn.
        val userSetAndStillDue = opportunity.nextStepSetBy == Origin.USER &&
            !opportunity.nextStep.isNullOrBlank() &&
            opportunity.nextStepDueDate?.isBefore(LocalDate.now()) == false
        if (userSetAndStillDue) return null

        val oldNextStep = opportunity.nextStep
        val oldDueDate = opportunity.nextStepDueDate
        val dueDate = LocalDate.now().plusDays(urgencyDays(finding.signalType).toLong())
        val newNextStep = "Liên hệ ngay: ${describeSignal(finding.signalType)} — trích: \"${finding.quoteText}\""

        opportunity.nextStep = newNextStep
        opportunity.nextStepDueDate = dueDate
        opportunity.nextStepSetBy = Origin.SYSTEM
        opportunity.nextStepWarningFlag = false
        opportunityRepository.save(opportunity)

        return autoLogRepository.save(
            NextStepAutoLog(
                opportunityId = opportunity.id,
                findingId = finding.id,
                oldNextStep = oldNextStep,
                oldDueDate = oldDueDate,
                newNextStep = newNextStep,
                newDueDate = dueDate,
            ),
        )
    }

    /**
     * FR-4.3: ngày hạn theo độ gấp loại tín hiệu (giải quyết câu hỏi #2 trong
     * `docs/requirements.analysis.md` — spec gốc chỉ nói định tính, không cho số ngày cụ thể).
     */
    private fun urgencyDays(signalType: SignalType): Int = when (signalType) {
        SignalType.FUNDING -> 2
        SignalType.EXEC_HIRE -> 5
        SignalType.NEW_BUSINESS -> 10
        SignalType.EXPANSION -> 14
        SignalType.HIRING -> 14
        SignalType.OTHER -> 7
    }

    private fun describeSignal(signalType: SignalType): String = when (signalType) {
        SignalType.FUNDING -> "công ty vừa gọi được vốn"
        SignalType.EXEC_HIRE -> "công ty vừa có thay đổi lãnh đạo"
        SignalType.EXPANSION -> "công ty vừa mở rộng quy mô"
        SignalType.HIRING -> "công ty vừa tuyển dụng quy mô lớn"
        SignalType.NEW_BUSINESS -> "công ty vừa mở mảng kinh doanh mới"
        SignalType.OTHER -> "có tín hiệu mới đáng chú ý"
    }
}
