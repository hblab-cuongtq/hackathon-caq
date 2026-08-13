package com.hblab.crm.ingestion

import com.hblab.crm.crm.Company
import com.hblab.crm.crm.SourceVersion
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class SnapshotService(
    private val snapshotRepository: SnapshotRepository,
    private val sourceProvider: CompanySourceProvider,
) {

    /**
     * FR-2.1: đọc nội dung → lưu bản lưu nguyên văn + nguồn + thời điểm.
     * FR-2.8: append-only — đọc lại không xoá bản lưu cũ, mỗi lần đọc là 1 bản lưu mới.
     * FR-2.9: nguồn không đọc được → ghi nhận rõ ràng, không đoán/bịa nội dung thay.
     */
    fun readAndStore(company: Company, version: SourceVersion): Snapshot {
        val snapshot = when (val result = sourceProvider.fetch(company, version)) {
            is SourceFetchResult.Readable -> Snapshot(
                companyId = company.id,
                sourceLabel = result.sourceLabel,
                rawContent = result.content,
                fetchedAt = Instant.now(),
                readable = true,
            )
            is SourceFetchResult.Unreadable -> Snapshot(
                companyId = company.id,
                sourceLabel = result.sourceLabel,
                rawContent = "",
                fetchedAt = Instant.now(),
                readable = false,
                errorMessage = result.errorMessage,
            )
        }
        return snapshotRepository.save(snapshot)
    }

    fun listByCompany(companyId: UUID): List<Snapshot> = snapshotRepository.findByCompanyIdOrderByFetchedAtDesc(companyId)

    fun getById(id: UUID): Snapshot =
        snapshotRepository.findById(id).orElseThrow { NoSuchElementException("Không tìm thấy bản lưu $id") }
}
