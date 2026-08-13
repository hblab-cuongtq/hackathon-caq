package com.hblab.crm.ingestion

import com.hblab.crm.crm.Company

/**
 * Sinh ra ngay sau khi 1 Finding được lưu — Nhóm 2 không biết (và không cần biết) ai lắng nghe.
 * Nhóm 3 (hàng đợi gợi ý) và Nhóm 4 (tự đặt Next Step) đăng ký lắng nghe sự kiện này thay vì
 * Nhóm 2 gọi thẳng sang service của họ — giữ đúng chiều phụ thuộc trong Dependency Matrix
 * (NHÓM 3/4 phụ thuộc NHÓM 2, không phải chiều ngược lại).
 */
data class FindingCreatedEvent(val company: Company, val finding: Finding)
