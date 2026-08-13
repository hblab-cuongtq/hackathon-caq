---
description: Chạy tuần tự spec-requirement-analysis → architecture-solution-design → implementation, từ file specs gốc ra tới code thật
---

Bạn đang thực hiện pipeline 3 bước, cố định theo thứ tự sau. KHÔNG đảo thứ tự, KHÔNG bỏ bước dù
một bước đã có sẵn output từ trước — nếu file input mới hơn file output của bước đó, phải chạy lại
bước đó (và các bước sau nó).

## Tham số

`$ARGUMENTS` (tuỳ chọn) được đọc như sau:
- Token đầu tiên (nếu là một đường dẫn file tồn tại) = đường dẫn tới file specs/PRD gốc.
  Nếu không truyền, mặc định dùng `docs/requirements.md`.
- Phần còn lại của `$ARGUMENTS` (nếu có) = ràng buộc bổ sung/thu hẹp phạm vi, chuyển cho Bước 2
  (`architecture-solution-design`, ví dụ "chỉ làm ERD và API spec") và/hoặc Bước 3
  (`implementation`, ví dụ "chỉ code Nhóm 1", "code tiếp Nhóm 2") — đọc theo ngữ cảnh câu lệnh
  thu hẹp để biết áp cho bước nào.

## Bước 0 — Kiểm tra input

Xác nhận file specs gốc tồn tại (đường dẫn xác định ở trên). Nếu không tồn tại, dừng lại và báo
lỗi cho người dùng — không tự đoán nội dung specs.

## Bước 1 — Requirement Analysis

Gọi skill `spec-requirement-analysis` (đọc `.claude/skills/spec-requirement-analysis/SKILL.md` và
làm đúng theo prompt/quy tắc trong đó) với input là file specs xác định ở Bước 0.

Output bắt buộc theo đúng skill: file `<cùng-thư-mục>/<tên-file-specs-không-đuôi>.analysis.md`
(ví dụ input `docs/requirements.md` → output `docs/requirements.analysis.md`).

Nếu một file phân tích cho đúng input này đã tồn tại VÀ mới hơn file input, có thể hỏi người dùng
có muốn chạy lại hay dùng file cũ — mặc định là chạy lại để đảm bảo đồng bộ.

## Bước 2 — Architecture & Solution Design

Gọi skill `architecture-solution-design` (đọc `.claude/skills/architecture-solution-design/SKILL.md`
và làm đúng theo 4 giai đoạn trong đó) với input là **file `.analysis.md` vừa tạo/xác nhận ở Bước 1**
(không phải file specs gốc), cộng ràng buộc bổ sung (nếu có) lấy từ `$ARGUMENTS`.

Chạy đủ 4 giai đoạn theo mặc định của skill, trừ khi ràng buộc bổ sung yêu cầu chỉ chạy 1 giai
đoạn cụ thể.

Output theo đúng skill: các file trong `docs/design/` (`tech-tradeoff.md`, `architecture.puml`,
`dataflow-*.puml`, `erd.puml`, `openapi.yaml`) + mã nguồn scaffold ở gốc dự án +
`docs/design/scaffold-notes.md`.

## Bước 3 — Coding Implementation

Gọi skill `implementation` (đọc `.claude/skills/implementation/SKILL.md` và làm đúng theo quy
trình theo nhóm tính năng trong đó) với input là toàn bộ `docs/design/` vừa tạo/xác nhận ở Bước 2
+ file `.analysis.md` ở Bước 1, cộng phạm vi thu hẹp (nếu có) lấy từ `$ARGUMENTS`.

Mặc định đi theo đúng thứ tự Dependency Matrix (Nhóm 1 → Nhóm 2 → {3,4,5} → Nhóm 6), trừ khi
`$ARGUMENTS` chỉ định rõ chỉ code 1 nhóm/giai đoạn. Sau khi code xong phần được giao, build và
chạy test liên quan để xác nhận không vỡ (không chỉ viết code rồi dừng).

Output theo đúng skill: mã nguồn thật trong `src/`, migration Flyway, cập nhật
`docs/design/scaffold-notes.md`.

## Trả lời trong chat

Không in toàn văn nội dung các file đã tạo. Chỉ trả lời ngắn gọn, gộp cả 3 bước:
- Đường dẫn file `.analysis.md` (Bước 1) + 2-3 câu tóm tắt phạm vi + số câu hỏi cần làm rõ.
- Stack đã chọn (Bước 2) + lý do chính (1 câu).
- Nhóm/giai đoạn vừa code ở Bước 3 + kết quả build/test (pass/fail, số test).
- Danh sách toàn bộ file đã tạo/cập nhật ở cả 3 bước (đường dẫn tương đối, có thể gộp theo nhóm
  nếu quá dài).
- Danh sách `TODO(spec-gap)` mới phát sinh khi code (nếu có).
- Tổng số câu hỏi cần làm rõ còn tồn đọng (Bước 1) + nhóm/giai đoạn tiếp theo đề xuất (Bước 3),
  hỏi người dùng có muốn tiếp tục ngay không.
