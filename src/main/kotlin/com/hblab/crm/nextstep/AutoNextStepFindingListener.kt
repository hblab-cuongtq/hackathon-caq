package com.hblab.crm.nextstep

import com.hblab.crm.ingestion.FindingCreatedEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

/** FR-4.1: phát hiện đáng chú ý + công ty có cơ hội mở → tự đặt Next Step ngay. */
@Component
class AutoNextStepFindingListener(private val autoNextStepService: AutoNextStepService) {

    @EventListener
    fun onFindingCreated(event: FindingCreatedEvent) {
        autoNextStepService.evaluateAndApply(event.company, event.finding)
    }
}
