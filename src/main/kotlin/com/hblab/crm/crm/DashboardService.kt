package com.hblab.crm.crm

import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate

@Service
class DashboardService(
    private val companyRepository: CompanyRepository,
    private val opportunityRepository: OpportunityRepository,
) {

    /** FR-1.15: số công ty theo ngành, số cơ hội & tổng giá trị theo giai đoạn, Next Step quá hạn. */
    fun overview(): DashboardOverviewResponse {
        val companies = companyRepository.findAll()
        val opportunities = opportunityRepository.findAll()

        val companiesByIndustry = companies.groupingBy { it.industry }.eachCount()

        val opportunitiesByStage = opportunities.groupBy { it.stage }.map { (stage, list) ->
            StageSummary(
                stage = stage,
                count = list.size,
                totalValue = list.fold(BigDecimal.ZERO) { acc, o -> acc + (o.expectedValue ?: BigDecimal.ZERO) },
            )
        }

        val today = LocalDate.now()
        val overdue = opportunities.filter {
            it.stage.isOpen() && it.nextStepDueDate != null && it.nextStepDueDate!!.isBefore(today)
        }

        return DashboardOverviewResponse(
            companiesByIndustry = companiesByIndustry,
            opportunitiesByStage = opportunitiesByStage,
            overdueNextSteps = overdue.map(OpportunityResponse::from),
        )
    }
}
