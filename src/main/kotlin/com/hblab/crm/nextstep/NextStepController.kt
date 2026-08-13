package com.hblab.crm.nextstep

import com.hblab.crm.crm.OpportunityResponse
import com.hblab.crm.crm.OpportunityService
import com.hblab.crm.shared.currentAccount
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/opportunities")
class NextStepController(
    private val nextStepUndoService: NextStepUndoService,
    private val opportunityService: OpportunityService,
) {

    /** FR-4.6, T-7: hoàn tác 1 bấm lần tự đặt Next Step gần nhất, chỉ trong 7 ngày. */
    @PostMapping("/{opportunityId}/next-step/undo")
    fun undo(@PathVariable opportunityId: UUID): OpportunityResponse {
        nextStepUndoService.undoLatestForOpportunity(opportunityId, currentAccount().accountId)
        return OpportunityResponse.from(opportunityService.getById(opportunityId))
    }
}
