package com.hblab.crm.crm

import com.hblab.crm.shared.currentActor
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class OpportunityController(private val opportunityService: OpportunityService) {

    @GetMapping("/companies/{companyId}/opportunities")
    fun listByCompany(@PathVariable companyId: UUID): List<OpportunityResponse> =
        opportunityService.listByCompany(companyId).map(OpportunityResponse::from)

    @PostMapping("/companies/{companyId}/opportunities")
    fun create(@PathVariable companyId: UUID, @Valid @RequestBody request: OpportunityRequest): ResponseEntity<OpportunityResponse> {
        val opportunity = opportunityService.create(companyId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(OpportunityResponse.from(opportunity))
    }

    @GetMapping("/opportunities")
    fun filter(
        @RequestParam(required = false) stage: Stage?,
        @RequestParam(required = false) nextStepOverdue: Boolean?,
    ): List<OpportunityResponse> =
        opportunityService.filter(stage, nextStepOverdue).map(OpportunityResponse::from)

    @PatchMapping("/opportunities/{opportunityId}/stage")
    fun changeStage(@PathVariable opportunityId: UUID, @Valid @RequestBody request: StageChangeRequest): OpportunityResponse =
        OpportunityResponse.from(opportunityService.changeStage(opportunityId, request.targetStage, currentActor()))

    @PutMapping("/opportunities/{opportunityId}/qualification")
    fun updateQualification(@PathVariable opportunityId: UUID, @RequestBody request: QualificationRequest): OpportunityResponse =
        OpportunityResponse.from(opportunityService.updateQualificationSignals(opportunityId, request))

    @PutMapping("/opportunities/{opportunityId}/loss-reason")
    fun updateLossReason(@PathVariable opportunityId: UUID, @RequestBody request: LossReasonRequest): OpportunityResponse =
        OpportunityResponse.from(opportunityService.updateLossReason(opportunityId, request))

    @PutMapping("/opportunities/{opportunityId}/next-step")
    fun updateNextStep(@PathVariable opportunityId: UUID, @RequestBody request: NextStepRequest): OpportunityResponse =
        OpportunityResponse.from(opportunityService.updateNextStep(opportunityId, request))
}
