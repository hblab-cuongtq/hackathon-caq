package com.hblab.crm.crm

import java.math.BigDecimal

data class StageSummary(val stage: Stage, val count: Int, val totalValue: BigDecimal)

data class DashboardOverviewResponse(
    val companiesByIndustry: Map<String, Int>,
    val opportunitiesByStage: List<StageSummary>,
    val overdueNextSteps: List<OpportunityResponse>,
)
