package com.hblab.crm.shared

/** Ai/cái gì vừa tạo ra 1 giá trị: người dùng gõ tay, hay hệ thống tự đặt. Dùng cho
 * `Opportunity.nextStepSetBy` (FR-4.4) và `TimelineEntry.addedBy` (FR-5.2). */
enum class Origin { USER, SYSTEM }
