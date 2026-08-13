-- Sửa 2 lỗ hổng schema phát hiện khi code Nhóm 3 + 4 (xem docs/design/scaffold-notes.md):
-- 1) suggestion thiếu cột cho biết UPDATE_FIELD áp vào cột nào của company khi duyệt.
-- 2) next_step_auto_log thiếu cột đánh dấu "đã xem" để làm nền cho thông báo FR-4.5.
alter table suggestion add column target_field varchar(50);
alter table next_step_auto_log add column seen_at timestamp;
