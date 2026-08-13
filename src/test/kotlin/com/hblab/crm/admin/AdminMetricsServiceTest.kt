package com.hblab.crm.admin

import com.hblab.crm.ingestion.ConfidenceLevel
import com.hblab.crm.ingestion.Finding
import com.hblab.crm.ingestion.FindingRepository
import com.hblab.crm.ingestion.SignalType
import com.hblab.crm.nextstep.NextStepAutoLogRepository
import com.hblab.crm.nextstep.NextStepUndoLogRepository
import com.hblab.crm.suggestion.DecisionType
import com.hblab.crm.suggestion.DismissReason
import com.hblab.crm.suggestion.Suggestion
import com.hblab.crm.suggestion.SuggestionDecision
import com.hblab.crm.suggestion.SuggestionDecisionRepository
import com.hblab.crm.suggestion.SuggestionRepository
import com.hblab.crm.suggestion.SuggestionStatus
import com.hblab.crm.suggestion.SuggestionType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.UUID

class AdminMetricsServiceTest {

    private val findingRepository = mock<FindingRepository>()
    private val suggestionRepository = mock<SuggestionRepository>()
    private val suggestionDecisionRepository = mock<SuggestionDecisionRepository>()
    private val autoLogRepository = mock<NextStepAutoLogRepository>()
    private val undoLogRepository = mock<NextStepUndoLogRepository>()
    private val service = AdminMetricsService(
        findingRepository, suggestionRepository, suggestionDecisionRepository, autoLogRepository, undoLogRepository,
    )

    private fun finding(level: ConfidenceLevel) = Finding(
        snapshotId = UUID.randomUUID(), companyId = UUID.randomUUID(), statement = "s",
        signalType = SignalType.OTHER, quoteText = "q", confidenceLevel = level,
    )

    private fun suggestion(status: SuggestionStatus) = Suggestion(
        findingId = UUID.randomUUID(), companyId = UUID.randomUUID(), ownerAccountId = UUID.randomUUID(),
        suggestionType = SuggestionType.ADD_TIMELINE, proposedValue = "p", evidenceQuote = "q",
        confidenceLevel = ConfidenceLevel.CHAC, consequenceIfWrong = "c", status = status,
    )

    /** FR-6.1: số phát hiện theo mức chắc chắn + tỉ lệ duyệt/sửa/bỏ + thời gian quyết TB + tỉ lệ hoàn tác. */
    @Test
    fun `computes rates and averages from operational data`() {
        whenever(findingRepository.findAll()).thenReturn(
            listOf(finding(ConfidenceLevel.CHAC), finding(ConfidenceLevel.CHAC), finding(ConfidenceLevel.CO_THE)),
        )
        whenever(suggestionRepository.findAll()).thenReturn(
            listOf(
                suggestion(SuggestionStatus.PENDING),
                suggestion(SuggestionStatus.APPROVED),
                suggestion(SuggestionStatus.DISMISSED),
            ),
        )
        whenever(suggestionDecisionRepository.findAll()).thenReturn(
            listOf(
                SuggestionDecision(suggestionId = UUID.randomUUID(), decidedBy = UUID.randomUUID(), decision = DecisionType.DUYET, secondsToDecide = 10),
                SuggestionDecision(suggestionId = UUID.randomUUID(), decidedBy = UUID.randomUUID(), decision = DecisionType.BO, dismissReason = DismissReason.DA_CU, secondsToDecide = 20),
            ),
        )
        whenever(autoLogRepository.count()).thenReturn(4L)
        whenever(undoLogRepository.count()).thenReturn(1L)

        val metrics = service.computeMetrics()

        assertEquals(mapOf("CHAC" to 2, "CO_THE" to 1), metrics.findingsByConfidence)
        assertEquals(0.5, metrics.suggestionApprovalRate)
        assertEquals(0.0, metrics.suggestionEditApprovalRate)
        assertEquals(0.5, metrics.suggestionDismissRate)
        assertEquals(mapOf("DA_CU" to 1), metrics.dismissReasonBreakdown)
        assertEquals(15.0, metrics.averageDecisionSeconds)
        assertEquals(4, metrics.autoNextStepCount)
        assertEquals(0.25, metrics.autoNextStepUndoRate)
    }

    /** Không có dữ liệu vận hành -> mọi tỉ lệ về 0, không NaN/chia cho 0. */
    @Test
    fun `returns zero rates instead of NaN when there is no data yet`() {
        whenever(findingRepository.findAll()).thenReturn(emptyList())
        whenever(suggestionRepository.findAll()).thenReturn(emptyList())
        whenever(suggestionDecisionRepository.findAll()).thenReturn(emptyList())
        whenever(autoLogRepository.count()).thenReturn(0L)
        whenever(undoLogRepository.count()).thenReturn(0L)

        val metrics = service.computeMetrics()

        assertEquals(0.0, metrics.suggestionApprovalRate)
        assertEquals(0.0, metrics.suggestionDismissRate)
        assertEquals(0.0, metrics.averageDecisionSeconds)
        assertEquals(0.0, metrics.autoNextStepUndoRate)
    }
}
