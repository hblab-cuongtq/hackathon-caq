package com.hblab.crm.nextstep

import java.time.Instant
import java.util.UUID

data class NotificationResponse(
    val autoLogId: UUID,
    val opportunityId: UUID,
    val message: String,
    val setAt: Instant,
) {
    companion object {
        fun from(log: NextStepAutoLog) = NotificationResponse(
            autoLogId = log.id,
            opportunityId = log.opportunityId,
            message = log.newNextStep,
            setAt = log.setAt,
        )
    }
}
