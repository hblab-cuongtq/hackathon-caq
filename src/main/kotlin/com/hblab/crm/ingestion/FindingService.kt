package com.hblab.crm.ingestion

import org.springframework.stereotype.Service
import java.util.UUID

@Service
class FindingService(
    private val findingRepository: FindingRepository,
    private val snapshotRepository: SnapshotRepository,
) {

    fun listByCompany(companyId: UUID): List<Finding> = findingRepository.findByCompanyIdOrderByExtractedAtDesc(companyId)

    fun getById(id: UUID): Finding =
        findingRepository.findById(id).orElseThrow { NoSuchElementException("Không tìm thấy phát hiện $id") }

    /** FR-2.6: bấm vào phát hiện mở đúng đoạn trích gốc trong bản lưu, có đánh dấu vị trí. */
    fun sourceExcerpt(findingId: UUID): SourceExcerptResponse {
        val finding = getById(findingId)
        val snapshot = snapshotRepository.findById(finding.snapshotId)
            .orElseThrow { NoSuchElementException("Không tìm thấy bản lưu ${finding.snapshotId}") }
        val (start, end) = parsePosition(finding.quotePosition, snapshot.rawContent.length)
        return SourceExcerptResponse(
            snapshotId = snapshot.id,
            excerpt = snapshot.rawContent,
            highlightStart = start,
            highlightEnd = end,
        )
    }

    private fun parsePosition(position: String?, contentLength: Int): Pair<Int, Int> {
        val parts = position?.split(":")
        val start = parts?.getOrNull(0)?.toIntOrNull() ?: 0
        val end = parts?.getOrNull(1)?.toIntOrNull() ?: contentLength
        return start to end
    }
}
