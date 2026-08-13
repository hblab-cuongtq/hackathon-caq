package com.hblab.crm.suggestion

import com.hblab.crm.ingestion.ConfidenceLevel
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.util.UUID

data class EditApproveRequest(@field:NotBlank val editedValue: String)

data class DismissRequest(@field:NotNull val reason: DismissReason)

data class SuggestionResponse(
    val id: UUID,
    val companyId: UUID,
    val suggestionType: SuggestionType,
    val currentValue: String?,
    val proposedValue: String,
    val evidenceQuote: String,
    val confidenceLevel: ConfidenceLevel,
    val consequenceIfWrong: String,
    val status: SuggestionStatus,
) {
    companion object {
        fun from(s: Suggestion) = SuggestionResponse(
            id = s.id,
            companyId = s.companyId,
            suggestionType = s.suggestionType,
            currentValue = s.currentValue,
            proposedValue = s.proposedValue,
            evidenceQuote = s.evidenceQuote,
            confidenceLevel = s.confidenceLevel,
            consequenceIfWrong = s.consequenceIfWrong,
            status = s.status,
        )
    }
}
