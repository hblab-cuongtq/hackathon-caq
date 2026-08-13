package com.hblab.crm.crm

import com.hblab.crm.shared.Actor
import com.hblab.crm.shared.DomainGuard
import com.hblab.crm.shared.Origin
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TimelineService(private val timelineEntryRepository: TimelineEntryRepository) {

    /**
     * FR-1.8: ghi hoạt động gắn vào công ty.
     * TODO(spec-gap): erd.puml không có cột riêng cho "loại hoạt động" trên TimelineEntry — ghép
     * [ActivityRequest.type] vào đầu description để không lệch schema đã chốt ở Giai đoạn 3.
     */
    fun addActivity(companyId: UUID, request: ActivityRequest): TimelineEntry {
        val entry = TimelineEntry(
            companyId = companyId,
            relatedContactId = request.relatedContactId,
            entryType = EntryType.ACTIVITY,
            occurredAt = request.occurredAt,
            description = "[${request.type}] ${request.description}",
            addedBy = Origin.USER,
        )
        return timelineEntryRepository.save(entry)
    }

    /** FR-1.9: dòng thời gian hợp nhất (hoạt động + đổi giai đoạn + ghi chú), mới nhất trên đầu. */
    fun listByCompany(companyId: UUID): List<TimelineEntry> =
        timelineEntryRepository.findByCompanyIdOrderByOccurredAtDesc(companyId)

    /** FR-5.6: Sales xoá được cả mục do hệ thống thêm, như mọi mục khác — vẫn phải là người dùng thật. */
    fun delete(id: UUID, actor: Actor) {
        DomainGuard.requireHuman(actor, "xoá mục dòng thời gian")
        timelineEntryRepository.deleteById(id)
    }
}
