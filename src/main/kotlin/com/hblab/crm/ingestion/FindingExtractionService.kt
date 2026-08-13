package com.hblab.crm.ingestion

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.hblab.crm.crm.Company
import com.hblab.crm.crm.CompanyType
import com.hblab.crm.shared.AiToggleState
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service

data class LlmFindingCandidate(
    val statement: String,
    val signalType: SignalType,
    val quoteText: String,
    val confidenceLevel: ConfidenceLevel,
)

/**
 * FR-2.2, FR-2.3: rút phát hiện từ 1 bản lưu, câu nhận định phải thể hiện góc đọc theo loại
 * công ty. FR-2.4: chỉ tạo Finding, không đụng company/timeline/opportunity. FR-2.5, NFR-13:
 * từ chối phát hiện thiếu câu trích hoặc câu trích không khớp nguyên văn bản lưu (không suy diễn).
 */
@Service
class FindingExtractionService(
    private val findingRepository: FindingRepository,
    private val llmClient: LlmClient,
    private val aiToggleState: AiToggleState,
    private val objectMapper: ObjectMapper,
    private val eventPublisher: ApplicationEventPublisher,
) {

    fun extractAndSave(company: Company, snapshot: Snapshot): List<Finding> {
        if (!aiToggleState.isEnabled()) return emptyList()
        if (!snapshot.readable || snapshot.rawContent.isBlank()) return emptyList()

        val rawResponse = llmClient.complete(systemPrompt(company.companyType), snapshot.rawContent)
        val candidates = runCatching {
            objectMapper.readValue<List<LlmFindingCandidate>>(extractJsonArray(rawResponse))
        }.getOrElse { return emptyList() }

        return candidates.mapNotNull { candidate -> toFinding(candidate, snapshot) }
            .map { findingRepository.save(it) }
            .onEach { eventPublisher.publishEvent(FindingCreatedEvent(company, it)) }
    }

    private fun toFinding(candidate: LlmFindingCandidate, snapshot: Snapshot): Finding? {
        val quote = candidate.quoteText.trim()
        if (quote.isBlank()) return null // FR-2.5: không lưu phát hiện thiếu câu trích
        val start = snapshot.rawContent.indexOf(quote)
        if (start < 0) return null // NFR-13: câu trích phải khớp nguyên văn, không suy diễn/bịa
        return Finding(
            snapshotId = snapshot.id,
            companyId = snapshot.companyId,
            statement = candidate.statement,
            signalType = candidate.signalType,
            quoteText = quote,
            quotePosition = "$start:${start + quote.length}",
            confidenceLevel = candidate.confidenceLevel,
        )
    }

    private fun extractJsonArray(raw: String): String {
        val fenced = Regex("```(?:json)?\\s*([\\s\\S]*?)```").find(raw.trim())
        return fenced?.groupValues?.get(1)?.trim() ?: raw.trim()
    }

    private fun systemPrompt(companyType: CompanyType): String = """
        Bạn là trợ lý đọc tin tức doanh nghiệp cho đội sales B2B. Đọc bản lưu nguyên văn nội dung
        trang web 1 công ty (do người dùng gửi), rút ra các phát hiện đáng chú ý.

        Loại công ty đang xét: $companyType. Cùng 1 loại tin nhưng ý nghĩa khác nhau theo loại
        công ty — câu nhận định (statement) PHẢI thể hiện đúng góc đọc này:
        ${companyTypeAngle(companyType)}

        Mỗi phát hiện gồm:
        - statement: 1 câu tiếng Việt ngắn, nêu góc đọc theo loại công ty ở trên.
        - signalType: một trong FUNDING, EXEC_HIRE, EXPANSION, HIRING, NEW_BUSINESS, OTHER.
        - quoteText: câu trích NGUYÊN VĂN, COPY CHÍNH XÁC một đoạn liên tục từ bản lưu — không
          diễn giải, không rút gọn, không sửa dấu câu. Đây là bằng chứng bắt buộc.
        - confidenceLevel: CHAC nếu câu trích nói thẳng sự kiện không cần suy luận; CO_THE nếu
          phải suy 1 bước hợp lý từ 1 bằng chứng cụ thể trong bản lưu; DOAN nếu không có bằng
          chứng trực tiếp hay gián tiếp rõ ràng.

        Nếu bản lưu không có gì đáng chú ý, trả về mảng rỗng.
        CHỈ trả về đúng 1 mảng JSON hợp lệ, không markdown, không giải thích thêm, đúng dạng:
        [{"statement":"...","signalType":"...","quoteText":"...","confidenceLevel":"..."}]
    """.trimIndent()

    private fun companyTypeAngle(companyType: CompanyType): String = when (companyType) {
        CompanyType.TRADITIONAL ->
            "FUNDING = mở rộng vốn hoạt động truyền thống; EXEC_HIRE = có thể báo hiệu chuyển đổi số; " +
                "EXPANSION = mở rộng quy mô kinh doanh vật lý; HIRING = tăng trưởng nhân sự vận hành; " +
                "NEW_BUSINESS = đa dạng hoá ngành nghề."
        CompanyType.IT_SOLUTION ->
            "FUNDING = đầu tư mở rộng năng lực triển khai dự án; EXEC_HIRE = tăng năng lực lãnh đạo " +
                "kỹ thuật/bán hàng; EXPANSION = mở rộng thị trường dịch vụ; HIRING = tăng năng lực đội " +
                "ngũ triển khai; NEW_BUSINESS = mở rộng danh mục dịch vụ."
        CompanyType.IT_PRODUCT ->
            "FUNDING = tăng tốc roadmap sản phẩm; EXEC_HIRE = củng cố đội ngũ sản phẩm/kỹ thuật; " +
                "EXPANSION = mở rộng thị trường sản phẩm; HIRING = tăng tốc phát triển sản phẩm; " +
                "NEW_BUSINESS = mở rộng dòng sản phẩm."
        CompanyType.TECH_STARTUP ->
            "FUNDING = sắp xây MVP / tăng tốc go-to-market; EXEC_HIRE = chuẩn bị scale; EXPANSION = " +
                "mở rộng thị trường mới; HIRING = tăng tốc đội ngũ founding; NEW_BUSINESS = pivot/mở " +
                "rộng mô hình kinh doanh."
        CompanyType.ITO_OTHER ->
            "Không có góc đọc cố định — diễn giải theo đúng nội dung cụ thể của bản lưu, tránh suy " +
                "diễn xa hơn bằng chứng."
    }
}
