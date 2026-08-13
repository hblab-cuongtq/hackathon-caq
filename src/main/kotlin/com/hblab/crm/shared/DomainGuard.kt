package com.hblab.crm.shared

import java.util.UUID

/**
 * Ai đang gọi vào 1 service method. [User] = có 1 tài khoản người dùng thật đứng sau request
 * (luôn được controller dựng từ SecurityContext đã xác thực). [System] = mọi entrypoint không
 * mang danh 1 người dùng xác thực (job/scheduler/service nội bộ khác) — dùng khi Nhóm 4/5 gọi
 * sang các service này.
 */
sealed interface Actor {
    data class User(val accountId: UUID) : Actor
    data object System : Actor
}

/** Bị chặn bởi 1 trong 4 ranh giới an toàn ở §5 (FR-7.1 → FR-7.4) của spec gốc. */
class AutomationForbiddenException(action: String) :
    RuntimeException("Ranh giới an toàn: '$action' chỉ được thực hiện bởi người dùng, không được tự động hoá (§5, FR-7.x)")

/** Một cửa sổ thời gian giới hạn để hành động đã hết hạn (ví dụ T-7: hoàn tác sau 7 ngày). Map sang HTTP 410. */
class ActionWindowExpiredException(message: String) : RuntimeException(message)

/**
 * Chặn ở tầng service — dùng chung cho MỌI entrypoint (REST controller, job nền, script nội bộ)
 * — không chỉ chặn ở UI/controller, để pass được T-10. Mọi service method thực hiện 1 trong 4
 * hành vi bị cấm ở §5 phải gọi [requireHuman] trước khi đổi dữ liệu:
 *   FR-7.1: đổi giai đoạn cơ hội · FR-7.2: đánh Thắng/Thua, sửa giá trị tiền cơ hội
 *   FR-7.4: xoá dữ liệu do người tạo
 * FR-7.3 (không tự liên hệ khách) không có tính năng gửi thư/nhắn tin nào trong hệ thống này —
 * không có entrypoint nào để chặn, nên không cần guard runtime.
 */
object DomainGuard {
    fun requireHuman(actor: Actor, action: String) {
        if (actor !is Actor.User) {
            throw AutomationForbiddenException(action)
        }
    }
}
