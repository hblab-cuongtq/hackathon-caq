package com.hblab.crm.crm

import com.hblab.crm.shared.Actor
import com.hblab.crm.shared.DomainGuard
import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class CompanyService(private val companyRepository: CompanyRepository) {

    fun create(request: CompanyRequest, ownerAccountId: UUID): Company {
        val company = Company(
            name = request.name,
            industry = request.industry,
            companyType = request.companyType,
            country = request.country,
            size = request.size,
            website = request.website,
            ownerAccountId = ownerAccountId,
        )
        return companyRepository.save(company)
    }

    fun getById(id: UUID): Company =
        companyRepository.findById(id).orElseThrow { NoSuchElementException("Không tìm thấy công ty $id") }

    fun update(id: UUID, request: CompanyRequest): Company {
        val company = getById(id)
        company.name = request.name
        company.industry = request.industry
        company.companyType = request.companyType
        company.country = request.country
        company.size = request.size
        company.website = request.website
        return companyRepository.save(company)
    }

    /** FR-7.4: chỉ người dùng thật mới xoá được — [actor] phải là [Actor.User]. */
    fun delete(id: UUID, actor: Actor) {
        DomainGuard.requireHuman(actor, "xoá công ty")
        companyRepository.deleteById(id)
    }

    /** FR-1.12, FR-1.13: tìm theo tên + lọc ngành/loại/quốc gia/Đang theo dõi. */
    fun search(q: String?, industry: String?, companyType: CompanyType?, country: String?, isWatched: Boolean?): List<Company> {
        val spec = Specification<Company> { root, _, cb ->
            val predicates = mutableListOf<Predicate>()
            if (!q.isNullOrBlank()) predicates += cb.like(cb.lower(root.get("name")), "%${q.lowercase()}%")
            if (!industry.isNullOrBlank()) predicates += cb.equal(root.get<String>("industry"), industry)
            if (companyType != null) predicates += cb.equal(root.get<CompanyType>("companyType"), companyType)
            if (!country.isNullOrBlank()) predicates += cb.equal(root.get<String>("country"), country)
            if (isWatched != null) predicates += cb.equal(root.get<Boolean>("isWatched"), isWatched)
            cb.and(*predicates.toTypedArray())
        }
        return companyRepository.findAll(spec)
    }

    /** FR-5.1: bật/tắt nhãn Đang theo dõi bằng 1 thao tác. */
    fun setWatched(id: UUID, watched: Boolean): Company {
        val company = getById(id)
        company.isWatched = watched
        return companyRepository.save(company)
    }

    fun listWatched(): List<Company> = companyRepository.findByIsWatchedTrue()

    /** FR-8.3: ghi nhận công ty đang ở bản "trước" hay "sau" — vòng quét Nhóm 5 đọc lại giá trị này. */
    fun updateSourceVersion(id: UUID, version: SourceVersion): Company {
        val company = getById(id)
        company.currentSourceVersion = version
        return companyRepository.save(company)
    }
}
