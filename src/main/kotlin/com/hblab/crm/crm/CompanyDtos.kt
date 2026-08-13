package com.hblab.crm.crm

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.util.UUID

/** FR-1.1: tên/ngành/loại công ty bắt buộc, các trường khác optional. */
data class CompanyRequest(
    @field:NotBlank val name: String,
    @field:NotBlank val industry: String,
    @field:NotNull val companyType: CompanyType,
    val country: String? = null,
    val size: String? = null,
    val website: String? = null,
)

data class CompanyResponse(
    val id: UUID,
    val name: String,
    val industry: String,
    val companyType: CompanyType,
    val country: String?,
    val size: String?,
    val website: String?,
    val isWatched: Boolean,
) {
    companion object {
        fun from(company: Company) = CompanyResponse(
            id = company.id,
            name = company.name,
            industry = company.industry,
            companyType = company.companyType,
            country = company.country,
            size = company.size,
            website = company.website,
            isWatched = company.isWatched,
        )
    }
}
