package com.hblab.crm.crm

import com.hblab.crm.shared.Origin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class OpportunityRequest(
    @field:NotBlank val name: String,
    val expectedValue: BigDecimal? = null,
    val expectedCloseMonth: String? = null,
    @field:NotNull val stage: Stage,
)

data class StageChangeRequest(@field:NotNull val targetStage: Stage)

data class QualificationRequest(
    val needSignal: String? = null,
    val needSignalSource: String? = null,
    val budgetSignal: String? = null,
    val budgetSignalSource: String? = null,
)

data class LossReasonRequest(val lossReason: String? = null)

data class NextStepRequest(val nextStep: String? = null, val dueDate: LocalDate? = null)

data class OpportunityResponse(
    val id: UUID,
    val companyId: UUID,
    val name: String,
    val expectedValue: BigDecimal?,
    val expectedCloseMonth: String?,
    val stage: Stage,
    val qualificationWarningFlag: Boolean,
    val lossReason: String?,
    val lossWarningFlag: Boolean,
    val nextStep: String?,
    val nextStepDueDate: LocalDate?,
    val nextStepSetBy: Origin,
    val nextStepWarningFlag: Boolean,
) {
    companion object {
        fun from(o: Opportunity) = OpportunityResponse(
            id = o.id,
            companyId = o.companyId,
            name = o.name,
            expectedValue = o.expectedValue,
            expectedCloseMonth = o.expectedCloseMonth,
            stage = o.stage,
            qualificationWarningFlag = o.qualificationWarningFlag,
            lossReason = o.lossReason,
            lossWarningFlag = o.lossWarningFlag,
            nextStep = o.nextStep,
            nextStepDueDate = o.nextStepDueDate,
            nextStepSetBy = o.nextStepSetBy,
            nextStepWarningFlag = o.nextStepWarningFlag,
        )
    }
}
