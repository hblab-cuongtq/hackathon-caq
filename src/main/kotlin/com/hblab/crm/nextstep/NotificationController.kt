package com.hblab.crm.nextstep

import com.hblab.crm.shared.currentAccount
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant
import java.util.UUID

/** FR-4.5: thông báo trong sản phẩm khi hệ thống tự đặt Next Step, không tự biến mất trước khi xem. */
@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController(private val autoLogRepository: NextStepAutoLogRepository) {

    @GetMapping
    fun listUnseen(): List<NotificationResponse> =
        autoLogRepository.findUnseenForOwner(currentAccount().accountId).map(NotificationResponse::from)

    @PostMapping("/{autoLogId}/seen")
    fun markSeen(@PathVariable autoLogId: UUID) {
        val log = autoLogRepository.findById(autoLogId)
            .orElseThrow { NoSuchElementException("Không tìm thấy thông báo $autoLogId") }
        log.seenAt = Instant.now()
        autoLogRepository.save(log)
    }
}
