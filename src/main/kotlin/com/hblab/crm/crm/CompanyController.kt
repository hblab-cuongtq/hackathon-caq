package com.hblab.crm.crm

import com.hblab.crm.shared.currentActor
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/companies")
class CompanyController(private val companyService: CompanyService) {

    @GetMapping
    fun search(
        @RequestParam(required = false) q: String?,
        @RequestParam(required = false) industry: String?,
        @RequestParam(required = false) companyType: CompanyType?,
        @RequestParam(required = false) country: String?,
        @RequestParam(required = false) isWatched: Boolean?,
    ): List<CompanyResponse> =
        companyService.search(q, industry, companyType, country, isWatched).map(CompanyResponse::from)

    @PostMapping
    fun create(@Valid @RequestBody request: CompanyRequest): ResponseEntity<CompanyResponse> {
        val company = companyService.create(request, currentActor().accountId)
        return ResponseEntity.status(HttpStatus.CREATED).body(CompanyResponse.from(company))
    }

    @GetMapping("/{companyId}")
    fun getOne(@PathVariable companyId: UUID): CompanyResponse =
        CompanyResponse.from(companyService.getById(companyId))

    @PutMapping("/{companyId}")
    fun update(@PathVariable companyId: UUID, @Valid @RequestBody request: CompanyRequest): CompanyResponse =
        CompanyResponse.from(companyService.update(companyId, request))

    @DeleteMapping("/{companyId}")
    fun delete(@PathVariable companyId: UUID): ResponseEntity<Void> {
        companyService.delete(companyId, currentActor())
        return ResponseEntity.noContent().build()
    }
}
