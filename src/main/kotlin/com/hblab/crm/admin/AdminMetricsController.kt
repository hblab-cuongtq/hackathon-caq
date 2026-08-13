package com.hblab.crm.admin

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/metrics")
class AdminMetricsController(private val adminMetricsService: AdminMetricsService) {

    @GetMapping
    fun metrics(): AdminMetricsResponse = adminMetricsService.computeMetrics()
}
