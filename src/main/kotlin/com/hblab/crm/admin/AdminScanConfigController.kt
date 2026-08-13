package com.hblab.crm.admin

import com.hblab.crm.scan.MAX_SCAN_INTERVAL_SECONDS
import com.hblab.crm.scan.MIN_SCAN_INTERVAL_SECONDS
import com.hblab.crm.scan.ScanConfigService
import com.hblab.crm.shared.currentAccount
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class ScanConfigUpdateRequest(
    @field:Min(MIN_SCAN_INTERVAL_SECONDS.toLong())
    @field:Max(MAX_SCAN_INTERVAL_SECONDS.toLong())
    val intervalSeconds: Int,
)

data class ScanConfigResponse(val intervalSeconds: Int, val updatedAt: Instant)

/** FR-6.2: xem/đổi chu kỳ vòng quét, có hiệu lực ngay không cần restart. */
@RestController
@RequestMapping("/api/v1/admin/scan-config")
class AdminScanConfigController(private val scanConfigService: ScanConfigService) {

    @GetMapping
    fun get(): ScanConfigResponse {
        val config = scanConfigService.currentConfig()
        return ScanConfigResponse(
            intervalSeconds = config?.intervalSeconds ?: scanConfigService.currentIntervalSeconds(),
            updatedAt = config?.updatedAt ?: Instant.now(),
        )
    }

    @PutMapping
    fun update(@Valid @RequestBody request: ScanConfigUpdateRequest): ScanConfigResponse {
        val config = scanConfigService.update(request.intervalSeconds, currentAccount().accountId)
        return ScanConfigResponse(config.intervalSeconds, config.updatedAt)
    }
}
