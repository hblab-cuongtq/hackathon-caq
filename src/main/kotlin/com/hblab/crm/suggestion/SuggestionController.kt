package com.hblab.crm.suggestion

import com.hblab.crm.shared.currentAccount
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/suggestions")
class SuggestionController(private val suggestionDecisionService: SuggestionDecisionService) {

    @GetMapping
    fun listPending(): List<SuggestionResponse> =
        suggestionDecisionService.listPendingForOwner(currentAccount().accountId).map(SuggestionResponse::from)

    @PostMapping("/{suggestionId}/approve")
    fun approve(@PathVariable suggestionId: UUID): SuggestionResponse =
        SuggestionResponse.from(suggestionDecisionService.approve(suggestionId, currentAccount().accountId))

    @PostMapping("/{suggestionId}/edit-approve")
    fun editApprove(@PathVariable suggestionId: UUID, @Valid @RequestBody request: EditApproveRequest): SuggestionResponse =
        SuggestionResponse.from(
            suggestionDecisionService.editApprove(suggestionId, currentAccount().accountId, request.editedValue),
        )

    @PostMapping("/{suggestionId}/dismiss")
    fun dismiss(@PathVariable suggestionId: UUID, @Valid @RequestBody request: DismissRequest): SuggestionResponse =
        SuggestionResponse.from(
            suggestionDecisionService.dismiss(suggestionId, currentAccount().accountId, request.reason),
        )
}
