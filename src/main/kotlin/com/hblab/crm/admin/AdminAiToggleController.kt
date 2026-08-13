package com.hblab.crm.admin

import com.hblab.crm.shared.currentAccount
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class AiToggleRequest(@field:NotNull val enabled: Boolean)
data class AiStatusResponse(val enabled: Boolean)

/**
 * FR-6.3, FR-6.4: nút tắt/mở toàn bộ AI + trạng thái hiện tại để FE hiển thị banner cho Sales.
 * GET được mọi role gọi (xem SecurityConfig — ngoại lệ riêng cho path này); POST chỉ ADMIN.
 */
@RestController
@RequestMapping("/api/v1/admin/ai-toggle")
class AdminAiToggleController(private val aiToggleService: AiToggleService) {

    @GetMapping
    fun status(): AiStatusResponse = AiStatusResponse(aiToggleService.currentStatus())

    @PostMapping
    fun toggle(@Valid @RequestBody request: AiToggleRequest): AiStatusResponse =
        AiStatusResponse(aiToggleService.setEnabled(request.enabled, currentAccount().accountId))
}
