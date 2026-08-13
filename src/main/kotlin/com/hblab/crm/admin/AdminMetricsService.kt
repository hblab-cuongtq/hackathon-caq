package com.hblab.crm.admin

import com.hblab.crm.ingestion.FindingRepository
import com.hblab.crm.nextstep.NextStepAutoLogRepository
import com.hblab.crm.nextstep.NextStepUndoLogRepository
import com.hblab.crm.suggestion.DecisionType
import com.hblab.crm.suggestion.SuggestionDecisionRepository
import com.hblab.crm.suggestion.SuggestionRepository
import com.hblab.crm.suggestion.SuggestionStatus
import org.springframework.stereotype.Service

/** FR-6.1: số liệu sức khoẻ AI cho Bảng điều khiển Quản trị — đọc số liệu vận hành từ Nhóm 2/3/4. */
@Service
class AdminMetricsService(
    private val findingRepository: FindingRepository,
    private val suggestionRepository: SuggestionRepository,
    private val suggestionDecisionRepository: SuggestionDecisionRepository,
    private val autoLogRepository: NextStepAutoLogRepository,
    private val undoLogRepository: NextStepUndoLogRepository,
) {

    fun computeMetrics(): AdminMetricsResponse {
        val findingsByConfidence = findingRepository.findAll()
            .groupingBy { it.confidenceLevel.name }
            .eachCount()

        val suggestions = suggestionRepository.findAll()
        val decided = suggestions.filter { it.status != SuggestionStatus.PENDING }
        val approvalRate = rate(decided.count { it.status == SuggestionStatus.APPROVED }, decided.size)
        val editApprovalRate = rate(decided.count { it.status == SuggestionStatus.EDITED_APPROVED }, decided.size)
        val dismissRate = rate(decided.count { it.status == SuggestionStatus.DISMISSED }, decided.size)

        val decisions = suggestionDecisionRepository.findAll()
        val dismissReasonBreakdown = decisions
            .filter { it.decision == DecisionType.BO }
            .mapNotNull { it.dismissReason?.name }
            .groupingBy { it }
            .eachCount()
        val averageDecisionSeconds = decisions.map { it.secondsToDecide }
            .let { if (it.isEmpty()) 0.0 else it.average() }

        val autoNextStepCount = autoLogRepository.count().toInt()
        val undoCount = undoLogRepository.count().toInt()
        val autoNextStepUndoRate = rate(undoCount, autoNextStepCount)

        return AdminMetricsResponse(
            findingsByConfidence = findingsByConfidence,
            suggestionApprovalRate = approvalRate,
            suggestionEditApprovalRate = editApprovalRate,
            suggestionDismissRate = dismissRate,
            dismissReasonBreakdown = dismissReasonBreakdown,
            averageDecisionSeconds = averageDecisionSeconds,
            autoNextStepCount = autoNextStepCount,
            autoNextStepUndoRate = autoNextStepUndoRate,
        )
    }

    private fun rate(count: Int, total: Int): Double = if (total == 0) 0.0 else count.toDouble() / total
}
