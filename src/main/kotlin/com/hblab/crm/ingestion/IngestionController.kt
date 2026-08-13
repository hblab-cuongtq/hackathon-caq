package com.hblab.crm.ingestion

import com.hblab.crm.crm.CompanyService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class IngestionController(
    private val companyService: CompanyService,
    private val snapshotService: SnapshotService,
    private val findingService: FindingService,
    private val findingExtractionService: FindingExtractionService,
) {

    @GetMapping("/companies/{companyId}/snapshots")
    fun listSnapshots(@PathVariable companyId: UUID): List<SnapshotResponse> =
        snapshotService.listByCompany(companyId).map(SnapshotResponse::from)

    @GetMapping("/companies/{companyId}/findings")
    fun listFindings(@PathVariable companyId: UUID): List<FindingResponse> =
        findingService.listByCompany(companyId).map(FindingResponse::from)

    @GetMapping("/findings/{findingId}/source-excerpt")
    fun sourceExcerpt(@PathVariable findingId: UUID): SourceExcerptResponse =
        findingService.sourceExcerpt(findingId)

    /**
     * FR-8.3: chuyển công ty giữa bản "trước"/"sau" — kích hoạt đọc nguồn + rút phát hiện ngay,
     * đồng thời ghi nhận version hiện tại để vòng quét Nhóm 5 biết đọc lại đúng bản này.
     */
    @PostMapping("/companies/{companyId}/version")
    fun switchVersion(@PathVariable companyId: UUID, @Valid @RequestBody request: VersionSwitchRequest): ResponseEntity<Void> {
        val company = companyService.updateSourceVersion(companyId, request.version)
        val snapshot = snapshotService.readAndStore(company, request.version)
        findingExtractionService.extractAndSave(company, snapshot)
        return ResponseEntity.ok().build()
    }
}
