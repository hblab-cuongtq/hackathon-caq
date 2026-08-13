package com.hblab.crm.suggestion

import com.hblab.crm.ingestion.FindingCreatedEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

/** FR-3.1: mỗi phát hiện mới → 1+ gợi ý vào hàng đợi chờ duyệt của người sở hữu. */
@Component
class SuggestionFindingListener(private val suggestionGenerationService: SuggestionGenerationService) {

    @EventListener
    fun onFindingCreated(event: FindingCreatedEvent) {
        suggestionGenerationService.generateFromFinding(event.company, event.finding)
    }
}
