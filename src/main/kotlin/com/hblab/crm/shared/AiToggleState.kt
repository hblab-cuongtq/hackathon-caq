package com.hblab.crm.shared

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Cờ bật/tắt AI toàn cục (FR-6.3) — mọi service AI (Nhóm 2/3/4/5) phải kiểm tra
 * [isEnabled] trước khi sinh phát hiện/gợi ý/tự đặt. Khởi tạo từ `app.ai.enabled`.
 * Nhóm 6 sẽ nối endpoint bật/tắt runtime + ghi `ai_toggle_log` vào đúng bean này —
 * [setEnabled] chưa có controller/log gọi tới, đó là phạm vi Nhóm 6.
 */
@Component
class AiToggleState(@Value("\${app.ai.enabled:true}") initiallyEnabled: Boolean) {
    private val enabled = AtomicBoolean(initiallyEnabled)

    fun isEnabled(): Boolean = enabled.get()

    fun setEnabled(value: Boolean) {
        enabled.set(value)
    }
}
