-- Full schema theo docs/design/erd.puml. Viết đủ 1 lần cho toàn bộ ERD (kể cả bảng của
-- Nhóm 2-6 chưa có entity/service tương ứng) để tránh sửa lại migration nhiều lần khi
-- code tiếp các nhóm sau (xem .claude/skills/implementation/SKILL.md, nguyên tắc #2).

create table account (
    id uuid primary key,
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    role varchar(20) not null check (role in ('SALES', 'ADMIN')),
    full_name varchar(255) not null
);

create table company (
    id uuid primary key,
    name varchar(255) not null,
    industry varchar(255) not null,
    company_type varchar(30) not null
        check (company_type in ('TRADITIONAL', 'IT_SOLUTION', 'IT_PRODUCT', 'TECH_STARTUP', 'ITO_OTHER')),
    country varchar(255),
    size varchar(100),
    website varchar(500),
    is_watched boolean not null default false,
    owner_account_id uuid not null references account (id)
);
create index idx_company_owner on company (owner_account_id);
create index idx_company_name on company (name);

create table contact (
    id uuid primary key,
    company_id uuid not null references company (id) on delete cascade,
    name varchar(255) not null,
    title varchar(255),
    email varchar(255),
    is_primary_contact boolean not null default false
);
create index idx_contact_company on contact (company_id);

create table opportunity (
    id uuid primary key,
    company_id uuid not null references company (id) on delete cascade,
    name varchar(255) not null,
    expected_value numeric(18, 2),
    expected_close_month varchar(20),
    stage varchar(20) not null
        check (stage in ('TIEP_CAN', 'DU_DIEU_KIEN', 'SOAN_DE_XUAT', 'THUONG_LUONG', 'THANG', 'THUA', 'TAM_DUNG')),
    need_signal text,
    need_signal_source text,
    budget_signal text,
    budget_signal_source text,
    qualification_warning_flag boolean not null default false,
    loss_reason varchar(255),
    loss_warning_flag boolean not null default false,
    next_step text,
    next_step_due_date date,
    next_step_set_by varchar(10) not null default 'USER' check (next_step_set_by in ('USER', 'SYSTEM')),
    next_step_warning_flag boolean not null default false
);
create index idx_opportunity_company on opportunity (company_id);
create index idx_opportunity_stage on opportunity (stage);

create table timeline_entry (
    id uuid primary key,
    company_id uuid not null references company (id) on delete cascade,
    related_opportunity_id uuid references opportunity (id) on delete set null,
    related_contact_id uuid references contact (id) on delete set null,
    entry_type varchar(20) not null check (entry_type in ('ACTIVITY', 'STAGE_CHANGE', 'NOTE', 'SYSTEM_SCAN')),
    occurred_at timestamp not null,
    description text not null,
    added_by varchar(10) not null check (added_by in ('USER', 'SYSTEM'))
);
create index idx_timeline_company_occurred on timeline_entry (company_id, occurred_at desc);

create table snapshot (
    id uuid primary key,
    company_id uuid not null references company (id) on delete cascade,
    source_label varchar(255) not null,
    raw_content text not null,
    fetched_at timestamp not null,
    readable boolean not null default true,
    error_message text
);
create index idx_snapshot_company_fetched on snapshot (company_id, fetched_at desc);

create table finding (
    id uuid primary key,
    snapshot_id uuid not null references snapshot (id) on delete cascade,
    company_id uuid not null references company (id) on delete cascade,
    statement text not null,
    signal_type varchar(20) not null
        check (signal_type in ('FUNDING', 'EXEC_HIRE', 'EXPANSION', 'HIRING', 'NEW_BUSINESS', 'OTHER')),
    quote_text text not null,
    quote_position varchar(50),
    confidence_level varchar(10) not null check (confidence_level in ('CHAC', 'CO_THE', 'DOAN')),
    extracted_at timestamp not null default now()
);
create index idx_finding_company on finding (company_id);

create table suggestion (
    id uuid primary key,
    finding_id uuid not null references finding (id) on delete cascade,
    company_id uuid not null references company (id) on delete cascade,
    owner_account_id uuid not null references account (id),
    suggestion_type varchar(20) not null check (suggestion_type in ('ADD_TIMELINE', 'UPDATE_FIELD')),
    current_value text,
    proposed_value text not null,
    evidence_quote text not null,
    confidence_level varchar(10) not null check (confidence_level in ('CHAC', 'CO_THE', 'DOAN')),
    consequence_if_wrong text not null,
    status varchar(20) not null default 'PENDING'
        check (status in ('PENDING', 'APPROVED', 'EDITED_APPROVED', 'DISMISSED')),
    created_at timestamp not null default now()
);
create index idx_suggestion_owner_status on suggestion (owner_account_id, status);

create table suggestion_decision (
    id uuid primary key,
    suggestion_id uuid not null references suggestion (id) on delete cascade,
    decided_by uuid not null references account (id),
    decision varchar(10) not null check (decision in ('DUYET', 'SUA', 'BO')),
    dismiss_reason varchar(50),
    edited_value text,
    decided_at timestamp not null default now(),
    seconds_to_decide int not null
);

create table next_step_auto_log (
    id uuid primary key,
    opportunity_id uuid not null references opportunity (id) on delete cascade,
    finding_id uuid not null references finding (id),
    old_next_step text,
    old_due_date date,
    new_next_step text not null,
    new_due_date date not null,
    set_at timestamp not null default now()
);

create table next_step_undo_log (
    id uuid primary key,
    auto_log_id uuid not null unique references next_step_auto_log (id) on delete cascade,
    undone_by uuid not null references account (id),
    restored_next_step text,
    restored_due_date date,
    undone_at timestamp not null default now()
);

create table scan_cycle_log (
    id uuid primary key,
    run_at timestamp not null default now(),
    companies_scanned int not null default 0,
    new_findings_count int not null default 0,
    timeline_entries_added int not null default 0,
    duration_ms int not null default 0,
    error_message text,
    is_aggregate boolean not null default false
);

create table ai_toggle_log (
    id uuid primary key,
    toggled_by uuid not null references account (id),
    action varchar(10) not null check (action in ('TAT', 'MO')),
    toggled_at timestamp not null default now()
);

create table scan_config (
    id uuid primary key,
    interval_seconds int not null default 60,
    updated_by uuid not null references account (id),
    updated_at timestamp not null default now()
);
