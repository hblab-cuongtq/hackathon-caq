package com.hblab.crm.scan

import org.springframework.scheduling.Trigger
import org.springframework.scheduling.TriggerContext
import java.time.Instant

/**
 * FR-5.4, NFR-3: đọc chu kỳ MỚI NHẤT mỗi lần tính thời điểm chạy kế tiếp — đổi `scan_config` có
 * hiệu lực ngay từ vòng kế tiếp, không cần restart (xem docs/design/tech-tradeoff.md, mục chọn
 * `ThreadPoolTaskScheduler` với reschedule động thay vì `@Scheduled(fixedRate=...)` tĩnh).
 */
class ScanIntervalTrigger(private val currentIntervalSeconds: () -> Int) : Trigger {

    override fun nextExecution(triggerContext: TriggerContext): Instant {
        val lastCompletion = triggerContext.lastCompletion() ?: Instant.now()
        return lastCompletion.plusSeconds(currentIntervalSeconds().toLong())
    }
}
