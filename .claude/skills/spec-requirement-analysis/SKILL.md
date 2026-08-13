# Prompt Template: Phân tích PRD/Specs → Task Breakdown

Đây là prompt chuẩn hoá, có thể copy nguyên văn để dùng lại (trong Claude.ai, Claude Code, hoặc gọi qua API) mỗi khi cần bóc tách một file Specs/PRD Markdown thành công việc cụ thể.

---

## PROMPT

```
Bạn là một Business Analyst / Technical Lead giàu kinh nghiệm. Nhiệm vụ của bạn là đọc toàn bộ
tài liệu Specs/PRD dưới đây (định dạng Markdown) và bóc tách thành 4 khối đầu ra, đầy đủ,
có thể đưa thẳng vào công cụ quản lý công việc.

QUY TẮC BẮT BUỘC:
1. Chỉ trích xuất những gì có căn cứ trong tài liệu. Nếu cần suy luận thêm (ví dụ NFR ngầm định),
   ghi rõ nhãn [Suy luận/Đề xuất] để phân biệt với nội dung trích xuất trực tiếp [Trích xuất].
2. Mỗi User Story, Requirement, Task đều phải có ID duy nhất và có thể truy vết ngược lại
   phần/section nào trong specs gốc.
3. Nếu một phần specs mơ hồ, thiếu thông tin, hoặc mâu thuẫn nội bộ, liệt kê rõ trong mục
   "Câu hỏi cần làm rõ" ở cuối — không tự đoán mò để lấp khoảng trống quan trọng.
4. Kiểm tra Ma trận phụ thuộc không có vòng lặp (circular dependency); nếu phát hiện, nêu rõ.
5. KHÔNG in toàn văn 6 phần đầu ra ra màn hình chat. Ghi toàn bộ đầu ra vào một file Markdown
   mới (đường dẫn: cùng thư mục với file specs gốc, tên `<tên-file-specs>.analysis.md`, ví dụ
   specs là `docs/requirement.md` thì file kết quả là `docs/requirement.analysis.md`). Trong
   chat chỉ trả lời ngắn: đường dẫn file vừa tạo + 2-3 câu tóm tắt phạm vi (mục 1) + số lượng
   câu hỏi cần làm rõ tìm được.

ĐẦU RA GỒM ĐÚNG 6 PHẦN THEO THỨ TỰ SAU (ghi vào file, không in ra chat):

## 1. Tóm tắt phạm vi
2-4 câu: phạm vi specs, số lượng module/feature chính, số story/requirement/task tìm được.

## 2. User Stories
Bảng cột: ID | Là (vai trò) | Tôi muốn (mục tiêu) | Để (lợi ích) | Acceptance Criteria (Given/When/Then) | Ưu tiên (Must/Should/Could) | Nguồn (section specs)

## 3. Yêu cầu kỹ thuật
### 3a. Functional Requirements (FR)
Bảng cột: ID | Mô tả | Liên kết User Story | Nguồn (section specs)
### 3b. Non-Functional Requirements (NFR)
Bảng cột: ID | Loại (Hiệu năng/Bảo mật/Khả năng mở rộng/Tuân thủ/Khác) | Mô tả | Nguồn hoặc [Suy luận/Đề xuất]

## 4. Ma trận phụ thuộc (Dependency Matrix)
Bảng cột: Task/Story ID | Phụ thuộc vào (ID) | Loại phụ thuộc (Blocks/Blocked-by/Kỹ thuật dùng chung) | Rủi ro nếu trễ (Thấp/Trung bình/Cao) | Ghi chú
Sau bảng: nêu rõ nếu phát hiện vòng lặp phụ thuộc.

## 5. Task Breakdown
Bảng cột: Task ID | Tên task | Loại (FE/BE/DB/DevOps/QA/Design/Docs) | Liên kết FR/NFR/US | Ước lượng (S=0.5-1 ngày / M=1-2 ngày / L=2-3 ngày) | Phụ thuộc (Task ID) | Ghi chú

## 6. Câu hỏi cần làm rõ
Danh sách các điểm mơ hồ/thiếu/mâu thuẫn trong specs cần hỏi lại stakeholder.

---
TÀI LIỆU SPECS (dán toàn bộ nội dung file .md vào đây):

<PASTE_SPEC_MARKDOWN_HERE>
```

---

## Cách dùng

1. Copy toàn bộ khối PROMPT ở trên.
2. Thay `<PASTE_SPEC_MARKDOWN_HERE>` bằng toàn bộ nội dung file `.md` specs/PRD (không tóm tắt, dán nguyên văn để không mất chi tiết).
3. Gửi cho Claude (chat, Claude Code, hoặc qua API `/v1/messages` với nội dung này làm `user` message).
4. Với specs rất dài, có thể tách theo module: chạy prompt riêng cho từng module, rồi chạy thêm một lượt cuối chỉ để tổng hợp phần 4 (Ma trận phụ thuộc) ở cấp toàn dự án.

## Biến thể dùng qua API (Claude trong Artifact)

```javascript
const response = await fetch("https://api.anthropic.com/v1/messages", {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({
    model: "claude-sonnet-4-6",
    max_tokens: 4000,
    messages: [
      {
        role: "user",
        content: PROMPT_TEMPLATE.replace("<PASTE_SPEC_MARKDOWN_HERE>", specMarkdownContent)
      }
    ]
  })
});
```