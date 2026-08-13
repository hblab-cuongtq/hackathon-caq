# Coding Implementation

Skill này nhận **đầu ra của skill `architecture-solution-design`** (toàn bộ `docs/design/`:
`tech-tradeoff.md`, `architecture.puml`, `erd.puml`, `openapi.yaml`, `dataflow-*.puml`,
`scaffold-notes.md`) cộng file `*.analysis.md` (đầu ra của `spec-requirement-analysis`, có
User Stories + FR/NFR + Dependency Matrix) để viết **code nghiệp vụ thật** vào project scaffold
đã có — không còn là bộ khung rỗng, mà implement dần từng FR theo đúng thứ tự phụ thuộc.

---

## Input

- **Bắt buộc**: toàn bộ `docs/design/` (đặc biệt `tech-tradeoff.md` để biết stack, `erd.puml` để
  biết schema, `openapi.yaml` để biết endpoint) + file `*.analysis.md` tương ứng (để biết FR/NFR
  và Dependency Matrix).
- **Tuỳ chọn**: phạm vi thu hẹp do người dùng chỉ định (ví dụ "chỉ code Nhóm 1", "code tiếp Nhóm 2").

Nếu thiếu `docs/design/tech-tradeoff.md` hoặc scaffold ở Giai đoạn 4 của
`architecture-solution-design` chưa tồn tại, dừng lại và chạy skill đó trước — không tự bịa stack
để code.

---

## Nguyên tắc bắt buộc

1. **Bám đúng stack đã chốt** ở `tech-tradeoff.md` — không đổi ngôn ngữ/framework/CSDL/cách chạy
   job giữa đường.
2. **Migration Flyway phải khớp 100% `erd.puml`** trước khi viết entity đầu tiên — viết đủ toàn bộ
   ERD một lần (dù mới code nghiệp vụ 1 nhóm), để tránh sửa lại migration nhiều lần khi code tiếp
   các nhóm sau.
3. Mỗi endpoint code ra phải đúng **path/method/schema đã có trong `openapi.yaml`** — không tự
   thêm/đổi field ngoài spec. Giữ lại `x-fr-id` làm nguồn map: tên test hoặc comment ngắn nêu lại
   FR ID liên quan.
4. **Domain Guard** (ranh giới §5 / FR-7.x của spec gốc) đặt ở **service layer dùng chung**, chặn
   được cả khi gọi từ nội bộ (job/scheduler/API khác), không chỉ chặn ở controller — bắt đầu dựng
   guard này ngay từ khi code Nhóm 1 (nơi có entity Opportunity), không để dồn tới cuối.
5. Triển khai **theo đúng thứ tự Dependency Matrix** trong `*.analysis.md`
   (Nhóm 1 → Nhóm 2 → {3, 4, 5} → Nhóm 6), trừ khi người dùng chỉ định thu hẹp phạm vi.
6. Với mỗi câu hỏi còn "chưa làm rõ" ở mục 6 của `*.analysis.md` mà việc code đụng tới: chọn
   phương án **an toàn nhất** (không mở rộng ranh giới, không tự bịa số liệu), đánh dấu
   `// TODO(spec-gap): ...` ngay tại chỗ code, và nêu lại trong tóm tắt cuối — không im lặng đoán.
7. Viết **test cho tiêu chí nghiệm thu (T-1→T-10 ở specs gốc)** tương ứng với phần vừa code ngay
   trong lượt đó, không dồn hết việc viết test ra cuối dự án.
8. **Không in toàn văn code ra chat.** Code nằm trong file thật ở `src/`. Sau mỗi lượt, cập nhật
   mục "Việc còn thiếu" trong `docs/design/scaffold-notes.md` — đánh dấu gì đã xong, gì còn lại.

---

## Quy trình — theo từng nhóm tính năng

Mỗi nhóm gồm đủ 5 việc: (a) migration nếu còn thiếu cột/bảng, (b) entity + repository, (c) service
(business rule + domain guard nếu liên quan), (d) controller đúng theo `openapi.yaml`, (e) test.

1. **Nhóm 1 — CRM tay**: Company/Contact/Opportunity/TimelineEntry, máy trạng thái 7 giai đoạn
   (không chặn lùi/nhảy cóc), validate 3 trường bắt buộc, gate Đủ điều kiện + lý do Thua (optional,
   cờ cảnh báo), Next Step thủ công, search/filter, dashboard tổng quan. Nền độc lập AI (FR-1.16)
   — build/test được ngay không cần LLM/DB scan.
2. **Nhóm 2 — Ingestion**: Snapshot (đọc bản chụp tĩnh, không crawl thật) + Finding (gọi LLM
   ngoài, câu trích bắt buộc, góc đọc theo loại công ty, append-only).
3. **Nhóm 3 + 4 — song song** (đều phụ thuộc Nhóm 2): hàng đợi Suggestion (Duyệt/Sửa rồi
   duyệt/Bỏ, log quyết định); Auto Next-Step (đánh giá "đáng chú ý", set ngay, thông báo, Undo
   trong 7 ngày).
4. **Nhóm 5 — Scan loop**: tái dùng pipeline Nhóm 2, scheduler cấu hình runtime (đổi chu kỳ không
   restart), ScanCycleLog mỗi vòng + tổng hợp mỗi 10 vòng.
5. **Nhóm 6 — Admin**: số liệu tổng hợp, đổi chu kỳ, kill-switch AI xuyên suốt Nhóm 2/3/4/5, hoàn
   thiện đủ 4 ranh giới Domain Guard.
6. **Seed/reset + bộ test tổng hợp**: script nạp dữ liệu idempotent, gộp T-1→T-10 chạy 1 lệnh.

Người dùng có thể yêu cầu chỉ chạy 1 giai đoạn/nhóm cụ thể; khi đó chỉ code nhóm được chỉ định,
các nhóm sau giữ nguyên là stub cho tới lượt kế tiếp.

---

## Output

Mã nguồn thật trong `src/main/...` và `src/test/...`, migration Flyway trong
`src/main/resources/db/migration/`, cập nhật `docs/design/scaffold-notes.md`. Không tạo file mới
trong `docs/design/` ngoài việc cập nhật ghi chú đó.

---

## Cách dùng

1. Chạy sau khi đã có đủ output của `architecture-solution-design` ở `docs/design/`.
2. Là Bước 3 mặc định của command `/spec-to-design` (chạy tiếp ngay sau khi có `docs/design/`).
3. Gọi riêng khi chỉ muốn code tiếp 1 nhóm, ví dụ: "code tiếp Nhóm 2" — không cần chạy lại 2 skill
   trước nếu `docs/design/` đã có và chưa đổi.

---

## Đầu ra tổng hợp trong chat

- Nhóm/giai đoạn vừa code (1 dòng).
- Danh sách file đã tạo/sửa (đường dẫn tương đối).
- Lệnh build/test đã chạy + kết quả (pass/fail, số test).
- Danh sách `TODO(spec-gap)` mới phát sinh, nếu có.
- Nhóm/giai đoạn tiếp theo đề xuất làm, hỏi người dùng có muốn tiếp tục ngay không.
