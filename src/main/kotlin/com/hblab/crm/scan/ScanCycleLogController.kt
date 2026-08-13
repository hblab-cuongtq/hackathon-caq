package com.hblab.crm.scan

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/** FR-5.5: Nhật ký vòng quét — mỗi vòng + dòng tổng hợp mỗi 10 vòng. Chỉ ADMIN gọi được (xem SecurityConfig, mọi path con của /admin). */
@RestController
@RequestMapping("/api/v1/admin")
class ScanCycleLogController(private val scanCycleLogRepository: ScanCycleLogRepository) {

    @GetMapping("/scan-cycles")
    fun listCycles(): List<ScanCycleLogResponse> =
        scanCycleLogRepository.findAllByOrderByRunAtDesc().map(ScanCycleLogResponse::from)
}
