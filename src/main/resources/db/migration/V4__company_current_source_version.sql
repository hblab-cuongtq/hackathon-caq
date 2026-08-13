-- Gap phát hiện khi code Nhóm 5 (xem docs/design/scaffold-notes.md): vòng quét tự động chạy
-- không người giám sát nên phải tự biết đọc bản "trước" hay "sau" mỗi công ty — khác với Nhóm 2,
-- nơi người/CLI tự chỉ định version mỗi lần gọi POST /companies/{id}/version.
alter table company add column current_source_version varchar(10) not null default 'BEFORE';
