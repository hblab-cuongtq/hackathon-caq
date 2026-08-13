package com.hblab.crm.crm

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/dashboard")
class DashboardController(private val dashboardService: DashboardService) {

    @GetMapping("/overview")
    fun overview(): DashboardOverviewResponse = dashboardService.overview()
}
