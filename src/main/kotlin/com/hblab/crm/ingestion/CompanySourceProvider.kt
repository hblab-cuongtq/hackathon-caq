package com.hblab.crm.ingestion

import com.hblab.crm.crm.Company
import com.hblab.crm.crm.SourceVersion
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.file.Files
import java.nio.file.Path

sealed interface SourceFetchResult {
    data class Readable(val content: String, val sourceLabel: String) : SourceFetchResult
    data class Unreadable(val sourceLabel: String, val errorMessage: String) : SourceFetchResult
}

/**
 * Nguồn = bản chụp tĩnh trong bộ dữ liệu (§3 spec gốc), không phải trang web thật — đội tự chọn
 * cách cung cấp. Đây là điểm cắm duy nhất khi seed script (TSK-DEVOPS-01, ngoài phạm vi Nhóm 2)
 * nạp bộ dữ liệu thật của ban tổ chức.
 */
interface CompanySourceProvider {
    fun fetch(company: Company, version: SourceVersion): SourceFetchResult
}

/**
 * Đọc bản chụp từ file tĩnh tại `{sourcesDir}/{companyId}/{before|after}.txt`.
 * TODO(spec-gap): chưa có seed script nạp bộ dữ liệu ban tổ chức (TSK-DEVOPS-01) — cho tới lúc
 * đó, thư mục này trống với mọi công ty thật và fetch() luôn trả về Unreadable, đúng theo FR-2.9
 * (không đoán/bịa nội dung khi thiếu nguồn) chứ không lỗi ngầm.
 */
@Component
class FileSystemCompanySourceProvider(
    @Value("\${app.ingestion.sources-dir:./data/company-sources}") private val sourcesDir: String,
) : CompanySourceProvider {

    override fun fetch(company: Company, version: SourceVersion): SourceFetchResult {
        val label = "${company.website ?: company.name} (${version.name})"
        val file = Path.of(sourcesDir, company.id.toString(), "${version.name.lowercase()}.txt")
        if (!Files.isReadable(file)) {
            return SourceFetchResult.Unreadable(label, "Không đọc được nguồn: không tìm thấy $file")
        }
        return runCatching { Files.readString(file) }
            .fold(
                onSuccess = { SourceFetchResult.Readable(it, label) },
                onFailure = { SourceFetchResult.Unreadable(label, "Không đọc được nguồn: ${it.message}") },
            )
    }
}
