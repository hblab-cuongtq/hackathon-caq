package com.hblab.crm.scan

import com.hblab.crm.crm.CompanyResponse
import com.hblab.crm.crm.CompanyService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class WatchlistController(private val companyService: CompanyService) {

    /** FR-5.1: bật/tắt nhãn Đang theo dõi bằng 1 thao tác. */
    @PutMapping("/companies/{companyId}/watch")
    fun setWatched(@PathVariable companyId: UUID, @Valid @RequestBody request: WatchRequest): CompanyResponse =
        CompanyResponse.from(companyService.setWatched(companyId, request.watched))

    @GetMapping("/watchlist")
    fun listWatched(): List<CompanyResponse> = companyService.listWatched().map(CompanyResponse::from)
}
