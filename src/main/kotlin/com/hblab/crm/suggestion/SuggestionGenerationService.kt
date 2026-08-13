package com.hblab.crm.suggestion

import com.hblab.crm.crm.Company
import com.hblab.crm.ingestion.Finding
import com.hblab.crm.ingestion.SignalType
import org.springframework.stereotype.Service

/**
 * FR-3.1: mỗi phát hiện mới sinh gợi ý vào hàng đợi chờ duyệt của người sở hữu công ty.
 * Được gọi đúng 1 lần cho mỗi Finding (từ `FindingExtractionService` ngay sau khi lưu) — nhờ vậy
 * FR-3.7 (gợi ý bị bỏ không tự sinh lại cùng nội dung) đúng theo cấu trúc: không có vòng lặp nào
 * quét lại Finding cũ để sinh trùng, mỗi Finding chỉ đi qua đây đúng 1 lần trong đời.
 */
@Service
class SuggestionGenerationService(private val suggestionRepository: SuggestionRepository) {

    fun generateFromFinding(company: Company, finding: Finding): List<Suggestion> {
        val candidates = listOfNotNull(
            buildAddTimelineSuggestion(company, finding),
            buildUpdateFieldSuggestion(company, finding),
        )
        return candidates.map { suggestionRepository.save(it) }
    }

    private fun buildAddTimelineSuggestion(company: Company, finding: Finding): Suggestion = Suggestion(
        findingId = finding.id,
        companyId = company.id,
        ownerAccountId = company.ownerAccountId,
        suggestionType = SuggestionType.ADD_TIMELINE,
        currentValue = null,
        proposedValue = finding.statement,
        evidenceQuote = finding.quoteText,
        confidenceLevel = finding.confidenceLevel,
        consequenceIfWrong = "Nếu sai: dòng thời gian công ty sẽ có 1 mục không chính xác, cần xoá tay.",
    )

    /**
     * TODO(spec-gap): erd.puml Company không có trường cấu trúc nào khác (số vốn gọi được, tên
     * lãnh đạo mới, số nhân sự...) để map trực tiếp UPDATE_FIELD theo từng loại tín hiệu — chỉ
     * `size` đủ tổng quát để đề xuất an toàn. Giới hạn phạm vi: chỉ sinh khi tín hiệu HIRING hoặc
     * EXPANSION (cả hai đều nói về quy mô công ty).
     */
    private fun buildUpdateFieldSuggestion(company: Company, finding: Finding): Suggestion? {
        if (finding.signalType != SignalType.HIRING && finding.signalType != SignalType.EXPANSION) return null
        return Suggestion(
            findingId = finding.id,
            companyId = company.id,
            ownerAccountId = company.ownerAccountId,
            suggestionType = SuggestionType.UPDATE_FIELD,
            targetField = SuggestibleCompanyField.SIZE,
            currentValue = company.size,
            proposedValue = finding.statement,
            evidenceQuote = finding.quoteText,
            confidenceLevel = finding.confidenceLevel,
            consequenceIfWrong = "Nếu sai: trường quy mô công ty trong hồ sơ sẽ hiển thị thông tin không chính xác.",
        )
    }
}
