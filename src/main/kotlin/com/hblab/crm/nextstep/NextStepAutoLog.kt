package com.hblab.crm.nextstep

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "next_step_auto_log")
class NextStepAutoLog(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "opportunity_id", nullable = false)
    var opportunityId: UUID,

    @Column(name = "finding_id", nullable = false)
    var findingId: UUID,

    @Column(name = "old_next_step")
    var oldNextStep: String? = null,

    @Column(name = "old_due_date")
    var oldDueDate: LocalDate? = null,

    @Column(name = "new_next_step", nullable = false)
    var newNextStep: String,

    @Column(name = "new_due_date", nullable = false)
    var newDueDate: LocalDate,

    @Column(name = "set_at", nullable = false)
    var setAt: Instant = Instant.now(),

    /** FR-4.5: null = thông báo trong sản phẩm chưa được xem. */
    @Column(name = "seen_at")
    var seenAt: Instant? = null,
)

interface NextStepAutoLogRepository : JpaRepository<NextStepAutoLog, UUID> {

    fun findFirstByOpportunityIdOrderBySetAtDesc(opportunityId: UUID): NextStepAutoLog?

    @Query(
        """
        select l from NextStepAutoLog l
        where l.seenAt is null
          and l.opportunityId in (
            select o.id from Opportunity o
            where o.companyId in (select c.id from Company c where c.ownerAccountId = :ownerAccountId)
          )
        order by l.setAt desc
        """,
    )
    fun findUnseenForOwner(@Param("ownerAccountId") ownerAccountId: UUID): List<NextStepAutoLog>
}
