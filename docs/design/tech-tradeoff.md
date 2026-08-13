# Trade-off Analysis — Chọn công nghệ backend (AI Native CRM)

Input: `docs/requirements.analysis.md`

## 1. NFR/ràng buộc trích xuất ảnh hưởng tới lựa chọn công nghệ

| Nguồn | Ràng buộc | Ảnh hưởng tới lựa chọn công nghệ |
|---|---|---|
| NFR-1 | Mọi quyết định người dùng + hành vi tự động AI phải ghi log truy vết được | Cần ORM/DB access mạnh, transaction rõ ràng, audit dễ implement |
| NFR-3, FR-5.4, FR-6.2 | Chu kỳ vòng quét cấu hình qua biến môi trường, đổi **runtime không cần restart** | Cần cơ chế scheduler cho phép **reschedule động**, không chỉ `@Scheduled(fixedRate)` tĩnh |
| NFR-4 | Config nhạy cảm (khoá dịch vụ ngoài, connection string DB, chu kỳ vòng quét) qua biến môi trường, không hard-code | Framework phải hỗ trợ external config tốt (profiles, `${ENV_VAR}`) |
| NFR-5 | Production build: không dev server, không hot reload, không debug mode | Framework phải có build production chuẩn (fat jar / native) và cờ tách biệt dev/prod rõ ràng |
| NFR-6 | Dữ liệu trong CSDL thật, còn nguyên sau khi khởi động lại tiến trình | Cần RDBMS + migration tool, không dùng in-memory store làm nguồn sự thật |
| NFR-7 | Log Claude Code (quá trình dev) chảy về Grafana | Không ảnh hưởng chọn backend framework — là tooling CI/dev riêng |
| NFR-8 | Log runtime sản phẩm phải xem được | Framework cần logging mặc định tốt (structured logging), dễ pipe ra Grafana/Loki |
| NFR-9, FR-8.4 | Bộ test tự động chạy 1 lệnh, in kết quả rõ | Cần test framework JVM trưởng thành (JUnit5) + build tool chạy test 1 lệnh |
| NFR-10, FR-8.1/8.2 | Nạp dữ liệu mẫu 1 lệnh, idempotent, reset về trạng thái ban đầu | Cần data seeding tool/migration tool hỗ trợ tốt (Flyway/Liquibase) |
| NFR-13 | Nguồn đọc lỗi phải ghi nhận rõ, không suy diễn | Cần HTTP client + xử lý lỗi rõ ràng khi gọi LLM/đọc bản chụp |
| NFR-14 | Ranh giới an toàn (không tự đổi giai đoạn/Thắng-Thua/xoá dữ liệu) phải chặn ở service layer, kể cả từ ngoài UI | Kiến trúc phải tách rõ Domain/Service layer dùng chung cho mọi entrypoint (REST + CLI/script nội bộ) |
| FR-2.2, FR-3.1, FR-4.1, FR-5.2 | Gọi LLM ngoài để rút phát hiện; chạy nhiều lần (đọc nguồn ban đầu + vòng quét lặp) | Cần HTTP client hiện đại, xử lý timeout/retry tốt |
| FR-5.2, FR-5.3 | Vòng lặp nền (background worker) tự chạy liên tục, không chờ duyệt | Cần scheduler/task-executor mạnh, chạy độc lập với request HTTP |
| FR-8.5, §7.3 | Khởi động sản phẩm bằng 1 lệnh; đăng nhập thật 2 vai trò (Sales/Quản trị) | Framework cần bootstrap đơn giản (1 lệnh) + security/role-based access có sẵn |
| §3, §7 (bối cảnh) | Thời gian hackathon ngắn, nộp bài có deadline cụ thể | Ưu tiên framework có tốc độ phát triển cao, ít boilerplate, ecosystem lớn để tránh tự viết lại hạ tầng |

## 2. Các phương án được xem xét

| # | Phương án | Nhóm |
|---|---|---|
| A | **Kotlin + Spring Boot 3** | JVM (ứng viên) |
| B | Java + Spring Boot 3 | JVM (ứng viên) |
| C | Kotlin + Ktor | JVM (ứng viên) |
| D | Kotlin/Java + Quarkus | JVM (ứng viên) |
| E | Kotlin + Micronaut | JVM (ứng viên) |
| F | Node.js + NestJS (TypeScript) | Ngoài JVM — chỉ đối chiếu, loại theo nguyên tắc bắt buộc #1 |

Phương án F bị loại ngay ở bước kết luận bất kể điểm số, vì nguyên tắc bắt buộc yêu cầu backend phải Java/Kotlin. Đưa vào bảng chỉ để có đường tham chiếu (baseline) khi đánh giá "hệ sinh thái/tốc độ phát triển" tương đối.

## 3. Bảng so sánh có trọng số

Thang điểm 1–5 (5 = tốt nhất). Điểm cuối = Σ(điểm tiêu chí × trọng số).

| Tiêu chí | Trọng số | A. Kotlin+Spring | B. Java+Spring | C. Kotlin+Ktor | D. Quarkus | E. Micronaut | F. Node+NestJS |
|---|---|---|---|---|---|---|---|
| Tốc độ phát triển trong khung hackathon (CRUD nhiều, ít boilerplate, nhiều ví dụ/tài liệu) | 0.30 | 5 | 4 | 3 | 3 | 3 | 5 |
| Scheduler hỗ trợ **đổi chu kỳ runtime không restart** (NFR-3) | 0.20 | 5 (`TaskScheduler`/`ThreadPoolTaskScheduler` reschedule động) | 5 (tương tự A) | 3 (tự viết coroutine loop + cancel/relaunch) | 3 (Quarkus Scheduler ít hỗ trợ đổi cron runtime, cần tự quản lý) | 3 (tương tự D) | 4 (dễ `setInterval`/clearInterval động) |
| Hệ sinh thái sẵn có cho nhu cầu cụ thể (Spring Data JPA, Spring Security, springdoc-openapi, Flyway) | 0.20 | 5 | 5 | 3 | 4 | 3 | 4 |
| Production build & vận hành (fat jar, external config, tách dev/prod, log ra Grafana/Loki dễ) | 0.15 | 5 | 5 | 4 | 4 (build native phức tạp hơn cho hackathon) | 4 | 4 |
| Độ ngắn gọn/an toàn khi code Domain/Service layer cho ranh giới an toàn (NFR-14) — null-safety, data class | 0.15 | 5 (Kotlin null-safety + data class) | 3 (Java thuần, nhiều boilerplate hơn) | 5 | 4 | 4 | 3 |
| **Tổng điểm có trọng số** | | **4.95** | **4.35** | **3.55** | **3.55** | **3.35** | **4.15 (loại — không phải JVM)** |

## 4. Kết luận — Stack được chọn

> **Kotlin + Spring Boot 3.x**, build bằng **Gradle (Kotlin DSL)**, CSDL **PostgreSQL**, migration **Flyway**,
> job định kỳ dùng **`ThreadPoolTaskScheduler` (Spring) với reschedule động**, gọi LLM ngoài qua
> **Spring `RestClient`** (blocking, đơn giản, đủ cho quy mô hackathon), auth bằng **Spring Security**
> (2 role: `SALES`, `ADMIN`), API doc bằng **springdoc-openapi**, log structured bằng **Logback JSON**
> để pipe ra Grafana/Loki.

**Vì sao chọn (bám theo NFR đã trích ở mục 1):**

- **Tốc độ phát triển (0.30, cao nhất)**: Spring Boot có Spring Data JPA giảm mạnh boilerplate CRUD cho Nhóm 1 (công ty/liên hệ/cơ hội/hoạt động), Spring Security có sẵn role-based access cho 2 tài khoản Sales/Quản trị (FR-8.6), springdoc-openapi tự sinh Swagger UI khớp yêu cầu API Spec ở Giai đoạn 3 — quan trọng nhất trong khung thời gian hackathon.
- **Scheduler đổi runtime (0.20, NFR-3/FR-6.2)**: `ThreadPoolTaskScheduler.schedule(task, trigger)` trả về `ScheduledFuture` có thể `cancel()` và `schedule()` lại với chu kỳ mới ngay khi Quản trị đổi cấu hình — không cần restart. Ktor/Quarkus/Micronaut đều làm được nhưng phải tự viết cơ chế quản lý vòng đời job thủ công hơn.
- **Production/vận hành (0.15, NFR-4/5/6/8)**: Spring Boot's `application.yml` với `${ENV_VAR:default}` đáp ứng đúng yêu cầu config qua biến môi trường; `bootJar`/`bootRun` phân biệt rõ dev/prod; Actuator (tuỳ chọn) + Logback JSON encoder pipe thẳng vào Loki/Grafana.
- **An toàn ranh giới (0.15, NFR-14)**: Kotlin (null-safety, `sealed class`, `data class`) giúp code Domain/Service layer chặn 4 ranh giới ở §5 (không tự đổi giai đoạn, không tự Thắng/Thua, không tự xoá dữ liệu) ít lỗi hơn Java thuần, và Spring Boot hỗ trợ Kotlin native từ bản 2.x/3.x trở đi (không cần tuỳ biến gì thêm).
- **Loại Node/NestJS**: điểm hệ sinh thái/tốc độ cao nhưng bị loại tuyệt đối theo nguyên tắc bắt buộc #1 (backend phải Java/Kotlin) — không tính vào lựa chọn cuối, chỉ giữ làm mốc so sánh.
- **Loại Ktor/Quarkus/Micronaut**: đều là JVM hợp lệ, nhưng nhẹ hơn Spring ở ecosystem CRUD sẵn có và ở khả năng reschedule job runtime không cần tự viết — đánh đổi không xứng với lợi ích (Ktor/Micronaut khởi động nhanh hơn, Quarkus native build tốt hơn) trong ngữ cảnh một hackathon ngắn hạn, không có yêu cầu về cold-start hay native image.

**CSDL — PostgreSQL:** hỗ trợ tốt kiểu `JSONB` (lưu vị trí câu trích trong bản lưu — FR-2.2), transaction ACID cho các ràng buộc "đúng 1 đầu mối chính", "đúng 1 phát hiện thuộc 1 công ty", và có driver/Flyway integration chuẩn với Spring Data JPA.

**Gọi LLM ngoài — Spring `RestClient`:** đơn giản, đồng bộ (blocking), đủ cho quy mô demo (8 cơ hội, 12–15 công ty); không cần reactive stack (`WebClient`/WebFlux) vì không có yêu cầu throughput cao hay streaming response bắt buộc trong spec.

## 5. Câu hỏi cần làm rõ

1. **Quy mô đội & mức độ quen Kotlin:** Spec gốc không nêu số lượng thành viên hay mức độ thành thục Kotlin/Java của đội thi. Lựa chọn Kotlin giả định đội đủ quen JVM; nếu đội chỉ quen Java thuần, nên hỏi lại trước khi scaffold ở Giai đoạn 4 — chuyển sang phương án B (Java + Spring Boot) vẫn hợp lệ và không đổi các quyết định kiến trúc/DB/API khác.
2. **Cơ chế đẩy thông báo tới Sales (FR-4.5, US-19):** spec chỉ nói "một thông báo trong sản phẩm", không yêu cầu rõ real-time (WebSocket/SSE) hay chỉ cần polling khi tải lại trang. Quyết định ở đây chọn polling đơn giản (REST) — nếu ban giám khảo kỳ vọng real-time, cần bổ sung WebSocket/SSE, ảnh hưởng đến kiến trúc ở Giai đoạn 2.
3. Toàn bộ câu hỏi ở mục 6 của `docs/requirements.analysis.md` (đặc biệt #1 "phát hiện đáng chú ý" và #2 "số ngày hạn cụ thể") vẫn chưa được trả lời — ảnh hưởng trực tiếp tới thiết kế API/ERD ở Giai đoạn 3 (ví dụ trường lưu "độ gấp"/"mức đáng chú ý" trên entity Finding) nên cần chốt trước khi implement thật (ngoài phạm vi scaffold ở Giai đoạn 4).