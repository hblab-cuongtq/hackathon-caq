package com.hblab.crm.scan

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

/** FR-6.2: biên hợp lệ cho chu kỳ vòng quét — giải quyết câu hỏi #6 trong docs/requirements.analysis.md
 * (spec gốc không nêu min/max). 5s = đủ nhanh cho demo; 86400s (24h) = chặn giá trị phi thực tế. */
const val MIN_SCAN_INTERVAL_SECONDS = 5
const val MAX_SCAN_INTERVAL_SECONDS = 86_400

/**
 * FR-5.4, NFR-3: chu kỳ vòng quét đọc trực tiếp từ DB mỗi lần cần (không cache) để đổi qua
 * `scan_config` có hiệu lực ngay, không cần restart.
 */
@Service
class ScanConfigService(
    private val scanConfigRepository: ScanConfigRepository,
    @Value("\${app.scan.interval-seconds:60}") private val defaultIntervalSeconds: Int,
) {
    fun currentIntervalSeconds(): Int = currentConfig()?.intervalSeconds ?: defaultIntervalSeconds

    fun currentConfig(): ScanConfig? = scanConfigRepository.findAll().firstOrNull()

    /** FR-6.2: đổi chu kỳ vòng quét từ Bảng điều khiển Quản trị, có hiệu lực ngay. */
    fun update(intervalSeconds: Int, updatedBy: UUID): ScanConfig {
        require(intervalSeconds in MIN_SCAN_INTERVAL_SECONDS..MAX_SCAN_INTERVAL_SECONDS) {
            "Chu kỳ vòng quét phải trong khoảng $MIN_SCAN_INTERVAL_SECONDS–$MAX_SCAN_INTERVAL_SECONDS giây"
        }
        val config = currentConfig() ?: ScanConfig(updatedBy = updatedBy)
        config.intervalSeconds = intervalSeconds
        config.updatedBy = updatedBy
        config.updatedAt = Instant.now()
        return scanConfigRepository.save(config)
    }
}
