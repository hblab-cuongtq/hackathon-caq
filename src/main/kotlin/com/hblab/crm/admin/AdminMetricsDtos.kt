package com.hblab.crm.admin

data class AdminMetricsResponse(
    val findingsByConfidence: Map<String, Int>,
    val suggestionApprovalRate: Double,
    val suggestionEditApprovalRate: Double,
    val suggestionDismissRate: Double,
    val dismissReasonBreakdown: Map<String, Int>,
    val averageDecisionSeconds: Double,
    val autoNextStepCount: Int,
    val autoNextStepUndoRate: Double,
)
