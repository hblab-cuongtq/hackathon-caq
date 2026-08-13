package com.hblab.crm.admin

import com.hblab.crm.shared.AiToggleState
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AiToggleService(
    private val aiToggleState: AiToggleState,
    private val aiToggleLogRepository: AiToggleLogRepository,
) {

    fun currentStatus(): Boolean = aiToggleState.isEnabled()

    /**
     * FR-6.3: hiệu lực ngay, không cần restart, không xoá dữ liệu đã sinh (chỉ lật cờ runtime).
     * FR-6.5: ghi log mỗi lần bấm tắt/mở kèm ai, lúc nào.
     */
    fun setEnabled(enabled: Boolean, toggledBy: UUID): Boolean {
        aiToggleState.setEnabled(enabled)
        aiToggleLogRepository.save(
            AiToggleLog(toggledBy = toggledBy, action = if (enabled) ToggleAction.MO else ToggleAction.TAT),
        )
        return enabled
    }
}
