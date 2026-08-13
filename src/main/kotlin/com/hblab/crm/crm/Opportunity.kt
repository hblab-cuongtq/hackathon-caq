package com.hblab.crm.crm

import com.hblab.crm.shared.Origin
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

/** FR-1.4: 7 giai đoạn cố định, thứ tự cố định, tên không đổi được. */
enum class Stage { TIEP_CAN, DU_DIEU_KIEN, SOAN_DE_XUAT, THUONG_LUONG, THANG, THUA, TAM_DUNG }

/** FR-1.5: 4 giai đoạn đầu + Tạm dừng = đang mở; Thắng/Thua = đã đóng. */
val OPEN_STAGES = setOf(Stage.TIEP_CAN, Stage.DU_DIEU_KIEN, Stage.SOAN_DE_XUAT, Stage.THUONG_LUONG, Stage.TAM_DUNG)
fun Stage.isOpen() = this in OPEN_STAGES

@Entity
@Table(name = "opportunity")
class Opportunity(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "company_id", nullable = false)
    var companyId: UUID,

    @Column(nullable = false)
    var name: String,

    @Column(name = "expected_value")
    var expectedValue: BigDecimal? = null,

    @Column(name = "expected_close_month")
    var expectedCloseMonth: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var stage: Stage,

    @Column(name = "need_signal")
    var needSignal: String? = null,

    @Column(name = "need_signal_source")
    var needSignalSource: String? = null,

    @Column(name = "budget_signal")
    var budgetSignal: String? = null,

    @Column(name = "budget_signal_source")
    var budgetSignalSource: String? = null,

    @Column(name = "qualification_warning_flag", nullable = false)
    var qualificationWarningFlag: Boolean = false,

    @Column(name = "loss_reason")
    var lossReason: String? = null,

    @Column(name = "loss_warning_flag", nullable = false)
    var lossWarningFlag: Boolean = false,

    @Column(name = "next_step")
    var nextStep: String? = null,

    @Column(name = "next_step_due_date")
    var nextStepDueDate: LocalDate? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "next_step_set_by", nullable = false)
    var nextStepSetBy: Origin = Origin.USER,

    @Column(name = "next_step_warning_flag", nullable = false)
    var nextStepWarningFlag: Boolean = false,
)

interface OpportunityRepository : JpaRepository<Opportunity, UUID>, JpaSpecificationExecutor<Opportunity> {
    fun findByCompanyId(companyId: UUID): List<Opportunity>
}
