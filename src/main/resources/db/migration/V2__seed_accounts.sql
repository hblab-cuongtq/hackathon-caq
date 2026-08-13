-- 2 tài khoản demo bắt buộc theo FR-8.6 (mật khẩu: password123).
-- Mục 2 (Từ vựng) của spec gốc: dữ liệu mẫu chỉ có 1 tài khoản Sales — mọi company sẽ
-- gắn owner_account_id vào tài khoản Sales này (xem TODO(spec-gap) ở CompanyService).
insert into account (id, email, password_hash, role, full_name) values
    ('11111111-1111-1111-1111-111111111111', 'sales@hblab.vn',
     '$2b$10$SzrixKg9AgH.pgJJ7JDt.uMtXaf8bOhaN9phIdU4Aylldhwa/2tiK', 'SALES', 'HBLAB Sales'),
    ('22222222-2222-2222-2222-222222222222', 'admin@hblab.vn',
     '$2b$10$SzrixKg9AgH.pgJJ7JDt.uMtXaf8bOhaN9phIdU4Aylldhwa/2tiK', 'ADMIN', 'HBLAB Quản trị');

insert into scan_config (id, interval_seconds, updated_by, updated_at) values
    ('33333333-3333-3333-3333-333333333333', 60, '22222222-2222-2222-2222-222222222222', now());
