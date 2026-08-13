# Architecture & Solution Design

Skill này nhận **input là file requirement analysis** (đầu ra của skill `spec-requirement-analysis`,
dạng `*.analysis.md` với User Stories, FR/NFR, Dependency Matrix, Task Breakdown) và dùng AI để
đi từ "yêu cầu" tới "giải pháp có thể code": chọn công nghệ, vẽ kiến trúc, thiết kế CSDL/API,
rồi scaffold luôn project theo công nghệ đã chọn.

---

## Input

- **Bắt buộc**: đường dẫn tới file `*.analysis.md` (hoặc bất kỳ file requirement/spec đã bóc tách
  User Stories + FR/NFR).
- **Tuỳ chọn**: ràng buộc bổ sung do người dùng gõ kèm (ví dụ "ưu tiên monolith", "phải chạy
  on-premise không cloud", "chỉ làm phần ERD").

Nếu không tìm thấy input hoặc file không có mục FR/NFR, dừng lại và hỏi lại người dùng — không tự
suy diễn yêu cầu từ đầu.

---

## Nguyên tắc bắt buộc

1. **Backend phải là Java hoặc Kotlin.** Có thể liệt kê framework/ngôn ngữ khác trong bảng so sánh
   để đối chiếu, nhưng phương án cuối cùng được chọn luôn phải chạy trên JVM (Java hoặc Kotlin).
2. Mọi quyết định kiến trúc/công nghệ phải bám vào **NFR và ràng buộc cụ thể** đọc được từ file
   input (ví dụ: "log ra Grafana", "production build không dev server", "cấu hình qua biến môi
   trường", "chu kỳ vòng quét đổi runtime không cần restart") — không chọn theo sở thích chung.
3. Trade-off phải là **bảng so sánh có tiêu chí + trọng số/điểm**, không phải văn xuôi liệt kê ưu
   nhược điểm. Kết luận phải nêu rõ vì sao chọn phương án này và vì sao loại các phương án khác.
4. Mọi sơ đồ (kiến trúc, luồng dữ liệu, ERD) **phải là mã PlantUML hợp lệ** (`@startuml ... @enduml`).
   Không dùng ASCII art hay diễn giải bằng lời thay cho sơ đồ.
5. API Spec phải là **OpenAPI 3.x hợp lệ** (YAML), mỗi path/operation phải map ngược được về ID
   của Functional Requirement tương ứng trong file input (ghi trong `description` hoặc extension
   field, ví dụ `x-fr-id: FR-1.3`).
6. **Không in toàn văn kết quả ra chat.** Ghi từng phần vào file trong `docs/design/` (cùng gốc
   dự án với file input). Trong chat chỉ trả lời ngắn theo mục "Đầu ra tổng hợp trong chat" ở cuối.
7. Nếu input thiếu thông tin cần để ra quyết định kiến trúc quan trọng (quy mô team, ràng buộc hạ
   tầng, SLA...), liệt kê rõ trong mục "Câu hỏi cần làm rõ" của `tech-tradeoff.md` — không tự đoán
   ở những quyết định ảnh hưởng lớn và khó đổi sau này (ví dụ monolith vs microservices).

---

## Quy trình — 4 giai đoạn

Chạy tuần tự cả 4 giai đoạn theo mặc định. Người dùng có thể yêu cầu chỉ chạy 1 giai đoạn cụ thể
(ví dụ "chỉ làm ERD", "chỉ chọn stack") — khi đó chỉ thực hiện giai đoạn được nêu, các giai đoạn
sau cần input từ giai đoạn trước thì đọc từ file đã có ở `docs/design/`.

### Giai đoạn 1 — Trade-off Analysis (chọn công nghệ)

1. Trích từ input mọi NFR/ràng buộc ảnh hưởng tới lựa chọn công nghệ: hiệu năng, khả năng mở rộng,
   deadline (hackathon), quy mô đội, yêu cầu production/on-premise, observability, khả năng cấu
   hình runtime, nhu cầu background job (vòng quét định kỳ), nhu cầu gọi LLM/dịch vụ ngoài.
2. Liệt kê **tối thiểu 3 phương án backend Java/Kotlin phù hợp** (ví dụ: Kotlin + Spring Boot,
   Java + Spring Boot, Kotlin + Ktor, Java/Kotlin + Quarkus, Kotlin + Micronaut). Có thể thêm 1-2
   phương án ngoài JVM chỉ để đối chiếu rồi loại ngay ở bước kết luận, kèm lý do loại.
3. Dựng bảng so sánh theo tiêu chí có trọng số, tối thiểu gồm: tốc độ phát triển trong khung thời
   gian hackathon, hệ sinh thái có sẵn cho nhu cầu cụ thể của spec (scheduler cho vòng quét,
   OpenAPI codegen, WebSocket/SSE nếu cần thông báo realtime), độ khó cấu hình production
   (build jar/native, biến môi trường, logging), độ phù hợp với đội ngũ nếu spec có nêu.
4. Tự chọn **một** phương án cụ thể (ngôn ngữ + framework + CSDL + cách chạy job định kỳ + cách
   gọi LLM ngoài) và giải trình bám theo từng NFR đã trích ở bước 1.

**Output:** `docs/design/tech-tradeoff.md` — gồm bảng NFR trích xuất, bảng so sánh có điểm số,
kết luận chọn stack, và mục "Câu hỏi cần làm rõ" nếu có.

### Giai đoạn 2 — Kiến trúc hệ thống & Luồng dữ liệu

1. Vẽ **sơ đồ kiến trúc tổng thể** (component/deployment diagram, PlantUML) thể hiện rõ: ranh giới
   giữa các nhóm tính năng/module đã nêu trong input, điểm gọi ra dịch vụ/LLM ngoài, vị trí
   background worker/scheduler, điểm đặt cơ chế tắt-mở tính năng AI toàn cục nếu spec có yêu cầu.
2. Vẽ **luồng dữ liệu** (sequence/activity diagram, PlantUML) cho từng luồng nghiệp vụ chính đã
   xác định được từ FR/User Stories trong input — tối thiểu: 1 luồng "input mới → xử lý AI → cập
   nhật/gợi ý vào hệ thống chính", 1 luồng có sự tham gia quyết định của người dùng (duyệt/từ
   chối), 1 luồng tác vụ định kỳ chạy nền (nếu có), 1 luồng ràng buộc an toàn/kill-switch (nếu có).

**Output:** `docs/design/architecture.puml`, `docs/design/dataflow-<ten-luong>.puml` (một file mỗi
luồng).

### Giai đoạn 3 — CSDL (ERD) & API Spec

1. Liệt kê toàn bộ entity xuất hiện trong input (từ FR, User Stories, Task Breakdown) và quan hệ
   giữa chúng (1-n, n-n, sở hữu, kế thừa...) đúng như ràng buộc đã nêu trong spec gốc — không tự
   thêm quan hệ spec không nói tới.
2. Vẽ **ERD bằng PlantUML** (entity-relationship notation) cho toàn bộ entity trên.
3. Sinh **OpenAPI 3.x spec (YAML)** cho toàn bộ endpoint suy ra được từ các FR — mỗi
   path/operation phải có ghi chú/`x-fr-id` map ngược về FR ID tương ứng trong input.

**Output:** `docs/design/erd.puml`, `docs/design/openapi.yaml`.

### Giai đoạn 4 — Triển khai scaffold theo stack đã chọn

Chạy sau khi Giai đoạn 1 đã có `docs/design/tech-tradeoff.md`. Mục tiêu: tạo bộ khung project
chạy được, KHÔNG code business logic đầy đủ.

1. Khởi tạo project theo đúng ngôn ngữ/framework đã chọn ở Giai đoạn 1 (Gradle Kotlin DSL hoặc
   Maven — chọn theo framework khuyến nghị, ví dụ Spring Boot → Maven hoặc Gradle, Ktor → Gradle
   Kotlin DSL).
2. Tạo cấu trúc package/module phản ánh đúng ranh giới đã vẽ ở `architecture.puml` (ví dụ tách
   module CRM tay khỏi module AI/pipeline nếu kiến trúc đã tách).
3. Thêm cấu hình theo các NFR về vận hành: đọc config nhạy cảm qua biến môi trường (file
   `.env.example` hoặc `application.yml` dùng `${VAR}`), cấu hình logging xem được, entrypoint kết
   nối CSDL đã chọn.
4. Thêm 1 endpoint healthcheck để xác nhận project chạy được bằng lệnh build/run chuẩn của
   framework đã chọn (`./gradlew bootRun`, `mvn spring-boot:run`,...).
5. Không cần viết test, không cần implement từng FR — đó là công việc lập trình tiếp theo, ngoài
   phạm vi skill này.

**Output:** mã nguồn thật tại gốc dự án (không nằm trong `docs/design/`), cộng một file
`docs/design/scaffold-notes.md` ghi ngắn: lệnh build, lệnh run, cấu trúc thư mục vừa tạo.

---

## Cách dùng

1. Chạy skill `spec-requirement-analysis` trước để có file `*.analysis.md`.
2. Gọi skill này với tham số là đường dẫn tới file đó, ví dụ:
   `/architecture-solution-design docs/requirement.analysis.md`
3. Muốn chạy riêng 1 giai đoạn, nói rõ trong lời gọi, ví dụ:
   `/architecture-solution-design docs/requirement.analysis.md — chỉ làm ERD và API spec`
4. Không truyền yêu cầu thu hẹp nào thì chạy đủ 4 giai đoạn tuần tự.

---

## Đầu ra tổng hợp trong chat

Chỉ trả lời ngắn, không nhắc lại nội dung file:
- Stack đã chọn (1 dòng) + lý do chính (1 câu).
- Danh sách file đã tạo/cập nhật (đường dẫn tương đối).
- Số câu hỏi cần làm rõ còn tồn đọng, nếu có.