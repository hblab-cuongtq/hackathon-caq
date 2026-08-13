# Scaffold notes — AI Native CRM (Kotlin + Spring Boot)

Stack: xem `docs/design/tech-tradeoff.md`. **Cả 6 nhóm tính năng đã có business logic thật** — xem
`.claude/skills/implementation/SKILL.md` cho quy trình đã dùng. Phần còn lại để chạy demo thật là
seed data, FE, và tích hợp quan sát (Grafana) — xem "Việc còn thiếu" cuối file.

## Cấu trúc thư mục hiện tại

```
build.gradle.kts                                # + kotlin-jpa plugin, jjwt, mockito-kotlin
settings.gradle.kts
.env.example                                     # + JWT_*, LLM_MODEL, COMPANY_SOURCES_DIR
gradle/wrapper/gradle-wrapper.properties         # Gradle 8.8 (đã hạ từ 9.6.0 — xem mục "Đã sửa")
src/main/resources/application.yml               # + app.jwt.*, app.llm.model, app.ingestion.sources-dir
src/main/resources/db/migration/
  V1__init.sql                                    # ĐỦ toàn bộ 14 bảng theo erd.puml
  V2__seed_accounts.sql                           # 2 tài khoản demo (FR-8.6) + scan_config mặc định
  V3__suggestion_and_notification_gaps.sql        # + suggestion.target_field, next_step_auto_log.seen_at
  V4__company_current_source_version.sql          # + company.current_source_version
data/company-sources/                             # (chưa tồn tại) nơi seed script sẽ đặt bản chụp
src/main/kotlin/com/hblab/crm/
  CrmApplication.kt
  common/HealthController.kt                     # GET /api/v1/health
  shared/                                         # Domain Guard + Auth + AI toggle — XONG
    Account.kt, Origin.kt, DomainGuard.kt, AiToggleState.kt
    JwtService.kt, JwtAuthFilter.kt, SecurityConfig.kt, AuthController.kt, CurrentActor.kt
    ApiExceptionHandler.kt
  crm/                                            # Nhóm 1 — CRM tay — XONG
    Company.kt/CompanyDtos.kt/CompanyService.kt/CompanyController.kt
    Contact.kt/ContactDtos.kt/ContactService.kt/ContactController.kt
    Opportunity.kt/OpportunityDtos.kt/OpportunityService.kt/OpportunityController.kt
    TimelineEntry.kt/TimelineDtos.kt/TimelineService.kt/TimelineController.kt
    DashboardDtos.kt/DashboardService.kt/DashboardController.kt
  ingestion/                                      # Nhóm 2 — Ingestion — XONG
    Snapshot.kt, CompanySourceProvider.kt, SnapshotService.kt
    Finding.kt, LlmClient.kt, FindingExtractionService.kt, FindingService.kt
    FindingCreatedEvent.kt, IngestionDtos.kt, IngestionController.kt
  suggestion/                                     # Nhóm 3 — Hàng đợi gợi ý — XONG
    Suggestion.kt, SuggestionDecision.kt, SuggestionGenerationService.kt
    SuggestionDecisionService.kt, SuggestionFindingListener.kt
    SuggestionDtos.kt, SuggestionController.kt
  nextstep/                                       # Nhóm 4 — Tự đặt Next Step — XONG
    NextStepAutoLog.kt, NextStepUndoLog.kt, AutoNextStepService.kt, NextStepUndoService.kt
    AutoNextStepFindingListener.kt, NextStepController.kt
    NotificationDtos.kt, NotificationController.kt
  scan/                                            # Nhóm 5 — Vòng quét — XONG
    WatchlistDtos.kt, WatchlistController.kt
    ScanCycleLog.kt, ScanConfig.kt, ScanConfigService.kt
    ScanCycleRunner.kt, ScanIntervalTrigger.kt, ScanScheduler.kt
    ScanCycleLogDtos.kt, ScanCycleLogController.kt
  admin/                                          # Nhóm 6 — Bảng điều khiển Quản trị — XONG
    AiToggleLog.kt, AiToggleService.kt, AdminAiToggleController.kt
    AdminScanConfigController.kt, AdminMetricsService.kt, AdminMetricsDtos.kt, AdminMetricsController.kt
src/test/kotlin/com/hblab/crm/
  HealthControllerTest.kt
  shared/DomainGuardTest.kt
  crm/CompanyServiceTest.kt, ContactServiceTest.kt, OpportunityServiceTest.kt
  ingestion/SnapshotServiceTest.kt, FindingExtractionServiceTest.kt
  suggestion/SuggestionGenerationServiceTest.kt, SuggestionDecisionServiceTest.kt
  nextstep/AutoNextStepServiceTest.kt, NextStepUndoServiceTest.kt
  scan/ScanCycleRunnerTest.kt, ScanIntervalTriggerTest.kt, ScanConfigServiceTest.kt
  admin/AiToggleServiceTest.kt, AdminMetricsServiceTest.kt
```

## Đã code xong (Nhóm 1 + Shared Kernel)

- **Auth thật** (FR-8.6): `POST /api/v1/auth/login` cấp JWT (HS256), 2 role SALES/ADMIN,
  `/api/v1/admin/**` chỉ ADMIN gọi được (NFR-2). 2 tài khoản demo trong `V2__seed_accounts.sql`
  (`sales@hblab.vn` / `admin@hblab.vn`, mật khẩu `password123`).
- **Domain Guard** (FR-7.1, FR-7.2, FR-7.4, T-10): `DomainGuard.requireHuman(actor, ...)` ở
  service layer, chặn được bất kỳ caller nào không phải `Actor.User` (kể cả gọi thẳng service từ
  code nội bộ, không chỉ chặn ở controller) — áp dụng cho `OpportunityService.changeStage`,
  `CompanyService.delete`, `ContactService.delete`, `TimelineService.delete`.
- **Company/Contact/Opportunity/Timeline/Dashboard**: đầy đủ CRUD, validate 3 trường bắt buộc,
  đúng 1 đầu mối chính, máy trạng thái 7 giai đoạn không chặn lùi/nhảy cóc, gate Đủ điều kiện +
  lý do Thua (optional + cờ cảnh báo), Next Step optional + cờ cảnh báo, search/filter, dashboard
  tổng quan.
- 11 unit test (mock repository, không cần DB) — `./gradlew test` pass 100%.

## Đã code xong (Nhóm 2 — Ingestion)

- **CompanySourceProvider** (FR-2.1, FR-8.3): interface + `FileSystemCompanySourceProvider` đọc
  bản chụp tĩnh tại `{sources-dir}/{companyId}/{before|after}.txt`. Không có file → `Unreadable`,
  không suy diễn nội dung (FR-2.9).
- **SnapshotService**: append-only (FR-2.8) — mỗi lần đọc luôn tạo 1 `Snapshot` mới, kể cả khi
  không đọc được (ghi rõ `readable=false` + `errorMessage`).
- **LlmClient / AnthropicLlmClient**: gọi Anthropic Messages API qua `RestClient`, model cấu hình
  qua `LLM_MODEL` (mặc định `claude-haiku-4-5-20251001`).
- **FindingExtractionService** (FR-2.2, FR-2.3, FR-2.4, FR-2.5, NFR-13): prompt phân biệt góc đọc
  theo 5 loại công ty + định nghĩa cụ thể 3 mức chắc chắn (giải quyết câu hỏi #3 trong
  `docs/requirements.analysis.md`); **tự tính `quote_position` bằng `indexOf` trên nội dung thật**
  (không tin vị trí LLM tự báo) và **loại bỏ mọi phát hiện có câu trích không khớp nguyên văn**
  bản lưu — chặn bịa đặt ở tầng code, không chỉ dựa vào prompt. Chỉ tạo bản ghi `Finding`, không
  đụng company/timeline/opportunity nào (FR-2.4).
- **AiToggleState** (shared): cờ bật/tắt AI runtime tối thiểu — `FindingExtractionService` kiểm
  tra trước khi gọi LLM (FR-6.3); Nhóm 6 sẽ nối endpoint + `ai_toggle_log` vào đúng bean này.
- Endpoint: `GET snapshots`, `GET findings`, `GET source-excerpt` (FR-2.6, trả về toàn bộ
  `raw_content` + `highlightStart/End` để FE tự đánh dấu), `POST version` (FR-8.3 — đọc nguồn rồi
  rút phát hiện ngay trong 1 lần gọi).
- 4 unit test mới (SnapshotService, FindingExtractionService) — tổng 15 test, `./gradlew test`
  pass 100%. `AnthropicLlmClient` không được test bằng network thật (mock `LlmClient` trong test).
- **`FindingCreatedEvent`**: Nhóm 2 phát sự kiện Spring (`ApplicationEventPublisher`) sau khi lưu
  mỗi Finding, KHÔNG gọi thẳng sang Nhóm 3/4 — giữ đúng chiều phụ thuộc trong Dependency Matrix
  (Nhóm 3/4 phụ thuộc Nhóm 2, Nhóm 2 không biết Nhóm 3/4 tồn tại).

## Đã code xong (Nhóm 3 — Hàng đợi gợi ý)

- **SuggestionGenerationService** (FR-3.1, FR-3.7): lắng nghe `FindingCreatedEvent`, luôn sinh 1
  gợi ý ADD_TIMELINE; sinh thêm 1 gợi ý UPDATE_FIELD (nhắm cột `size`) khi tín hiệu HIRING/EXPANSION
  (xem TODO(spec-gap) bên dưới). Vì chỉ chạy đúng 1 lần/Finding (không có vòng quét lại), FR-3.7
  (gợi ý bị bỏ không tự sinh lại) đúng theo cấu trúc chứ không cần dedup logic riêng.
- **SuggestionDecisionService** (FR-3.3, FR-3.4, FR-3.5, FR-3.6): Duyệt/Sửa rồi duyệt áp dụng thật
  vào `TimelineEntry` (ADD_TIMELINE) hoặc cột Company tương ứng (UPDATE_FIELD); Bỏ không đổi gì.
  Log `SuggestionDecision` tách bạch DUYET/SUA/BO kèm `secondsToDecide` tính từ lúc gợi ý được tạo.
- Endpoint: `GET /suggestions` (hàng đợi PENDING của chủ tài khoản hiện tại), `POST approve`,
  `POST edit-approve`, `POST dismiss` — đúng theo `openapi.yaml`.
- 5 unit test mới (generation + decision) — tổng 28 test, `./gradlew test` pass 100%.

## Đã code xong (Nhóm 4 — Tự đặt Next Step)

- **AutoNextStepService** (FR-4.1→4.4, FR-4.7, FR-4.9): lắng nghe `FindingCreatedEvent`, áp dụng
  cho mọi cơ hội đang mở của công ty. Tiêu chí "đáng chú ý" và bảng ngày hạn theo loại tín hiệu là
  quyết định thiết kế mới — xem TODO(spec-gap) bên dưới. Tôn trọng FR-4.9 (không đè Next Step
  người nhập tay chưa tới hạn).
- **NextStepUndoService** (FR-4.6, T-7): hoàn tác 1 bấm, chặn bằng `ActionWindowExpiredException`
  (→ HTTP 410) nếu đã hoàn tác trước đó hoặc quá 7 ngày kể từ `set_at`.
- **NotificationController** (FR-4.5): endpoint mới bổ sung vào `openapi.yaml` — xem TODO(spec-gap).
- Endpoint: `POST /opportunities/{id}/next-step/undo`, `GET /notifications`,
  `POST /notifications/{autoLogId}/seen`.
- 8 unit test mới (AutoNextStepService, NextStepUndoService) — tổng 28 test, `./gradlew test`
  pass 100%.

## Đã code xong (Nhóm 5 — Vòng quét công ty Đang theo dõi)

- **Watchlist** (FR-5.1): `CompanyService.setWatched/listWatched`, endpoint
  `PUT /companies/{id}/watch`, `GET /watchlist`.
- **`Company.currentSourceVersion`** (mới — xem TODO(spec-gap) #13): vòng quét tự động không có
  người chỉ định version mỗi lần chạy như Nhóm 2; cột này ghi nhớ công ty đang ở bản "trước" hay
  "sau". `POST /companies/{id}/version` (Nhóm 2) giờ cập nhật cả cột này.
- **`ScanCycleRunner`** (FR-5.2, FR-5.3): với mỗi công ty Đang theo dõi — so `rawContent` bản lưu
  mới với bản lưu gần nhất TRƯỚC khi rút phát hiện; **chỉ gọi LLM khi nội dung thực sự khác**,
  tránh gọi tốn phí mỗi vòng cho nội dung không đổi. Tái dùng nguyên vẹn `SnapshotService` +
  `FindingExtractionService` của Nhóm 2 — không có logic đọc/rút phát hiện riêng cho Nhóm 5. Tự
  thêm 1 `TimelineEntry(entryType=SYSTEM_SCAN, addedBy=SYSTEM)` kèm câu trích cho mỗi phát hiện
  mới. Dừng hẳn (không quét, không log) khi `AiToggleState` tắt (FR-6.3).
- **`ScanCycleLog`** (FR-5.5): 1 dòng mỗi vòng (giờ chạy, số công ty quét, phát hiện mới, mục
  thêm, thời lượng, lỗi) + 1 dòng tổng hợp cộng dồn (`isAggregate=true`) sau mỗi 10 vòng thật.
  Endpoint `GET /admin/scan-cycles` (chỉ ADMIN, theo `SecurityConfig`).
- **`ScanIntervalTrigger` + `ScanConfigService`** (FR-5.4, NFR-3): lịch chạy dùng
  `ThreadPoolTaskScheduler.schedule(..., Trigger)` với 1 `Trigger` tự viết — mỗi lần tính thời
  điểm chạy kế tiếp đều đọc lại `scan_config` từ DB, nên đổi chu kỳ có hiệu lực **ngay từ vòng kế
  tiếp**, không cần restart, đúng theo quyết định ở `tech-tradeoff.md` (không dùng
  `@Scheduled(fixedRate=...)` tĩnh).
- FR-5.6 (Sales xoá được mục do hệ thống thêm) đã tự động đúng từ Nhóm 1 — `TimelineService.delete`
  không phân biệt `addedBy`, ai xoá cũng được miễn là người dùng thật.
- 7 unit test mới (ScanCycleRunner, ScanIntervalTrigger) — tổng 35 test, `./gradlew test` pass 100%.

## Đã code xong (Nhóm 6 — Bảng điều khiển Quản trị)

- **`AiToggleService`** (FR-6.3, FR-6.5): bọc `AiToggleState` (đã có từ Nhóm 2) — lật cờ runtime
  ngay lập tức + ghi `AiToggleLog` (ai, TAT/MO, lúc nào) mỗi lần bấm. Không xoá dữ liệu đã sinh —
  tắt AI chỉ ngăn các service Nhóm 2–5 tạo nội dung mới (chúng đã tự kiểm tra `AiToggleState` từ
  trước, nên bản thân Nhóm 6 không cần sửa gì ở Nhóm 2–5, chỉ cần cung cấp nút bấm).
- **`AdminScanConfigController`** (FR-6.2): đọc/ghi `scan_config` qua `ScanConfigService` (đã có
  từ Nhóm 5) — thêm hàm `update()` với validate biên 5–86 400 giây (giải quyết câu hỏi #6 trong
  `docs/requirements.analysis.md` — xem TODO(spec-gap) #16).
- **`AdminMetricsService`** (FR-6.1): tổng hợp trực tiếp từ `FindingRepository` (Nhóm 2),
  `SuggestionRepository`/`SuggestionDecisionRepository` (Nhóm 3), `NextStepAutoLogRepository`/
  `NextStepUndoLogRepository` (Nhóm 4) — không có bảng tổng hợp riêng, tính on-the-fly mỗi lần gọi
  (đủ nhanh ở quy mô dữ liệu hackathon). Chia cho 0 luôn trả `0.0`, không NaN.
- Endpoint: `GET/POST /admin/ai-toggle`, `GET/PUT /admin/scan-config`, `GET /admin/metrics`,
  `GET /admin/scan-cycles` (đã có từ Nhóm 5).
- **Sửa `SecurityConfig`** (FR-6.4 — xem TODO(spec-gap) #15): thêm ngoại lệ cho đúng
  `GET /api/v1/admin/ai-toggle` để Sales (không chỉ ADMIN) đọc được trạng thái AI hiển thị banner.
- 5 unit test mới (AiToggleService, AdminMetricsService) + 4 test mới cho `ScanConfigService.update`
  — tổng **44 test**, `./gradlew test` pass 100%. `./gradlew clean build` chạy sạch (compile + test
  + bootJar).

## Đã sửa so với scaffold ban đầu

1. **Gradle 9.6.0 → 8.8**: `bootJar` (Spring Boot Gradle plugin 3.3.2) không tương thích API với
   Gradle 9.6.0 (`CopyProcessingSpec.getDirMode()`). Đã đổi `gradle-wrapper.properties` sang bản
   8.8 đã có sẵn trong cache máy — `./gradlew clean build` chạy sạch (compile + 11 test + bootJar).
2. Thêm plugin `kotlin("plugin.jpa")` — cần thiết để Hibernate tạo được no-arg constructor cho
   các `@Entity` class Kotlin.
3. Thêm dependency `io.jsonwebtoken:jjwt-*` (auth) và `org.mockito.kotlin` +
   `org.junit.platform:junit-platform-launcher` (test).

## Lệnh build / run

- Build: `./gradlew build`
- Test: `./gradlew test`
- Chạy: cần Postgres đang chạy + role/DB đã tạo (xem mục "Hạ tầng cục bộ dùng để test" bên dưới),
  rồi `DB_USERNAME=crm DB_PASSWORD=crm JWT_SECRET=<bất kỳ ≥32 ký tự> ./gradlew bootRun`
- Healthcheck: `curl http://localhost:8080/api/v1/health` → `{"status":"UP"}`
- Login demo: `curl -X POST http://localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' -d '{"email":"sales@hblab.vn","password":"password123"}'`

## Hạ tầng cục bộ dùng để test (không phải hướng dẫn production)

Máy dev này có sẵn 1 Postgres 15 dùng chung nhiều project (`docker ps` → container `postgres-db`).
Database `ai_native_crm` đã tồn tại sẵn; đã tạo thêm role `crm`/`crm` (chỉ có quyền trên đúng
database này, không đụng database khác) để khớp `.env.example`. Production thật sẽ dùng
instance Postgres riêng theo NFR-6, không dùng chung instance dev này.

## TODO(spec-gap) phát sinh khi code Nhóm 1–6

1. **Không có endpoint sửa `name`/`expectedValue`/`expectedCloseMonth` của Opportunity sau khi
   tạo** — `docs/design/openapi.yaml` hiện chỉ có POST tạo mới + PATCH stage + PUT
   qualification/loss-reason/next-step, không có PUT chung cho Opportunity. Sales sẽ không sửa
   được giá trị deal khi đàm phán tiếp — cần bổ sung 1 endpoint (ví dụ `PUT /opportunities/{id}`)
   ở lần cập nhật `openapi.yaml` tiếp theo, có thể phải cân nhắc lại với FR-7.2 (không tự sửa giá
   trị tiền cơ hội) để đảm bảo endpoint đó vẫn bắt buộc `Actor.User`.
2. **`erd.puml` không có cột riêng cho "loại hoạt động"** (FR-1.8 yêu cầu ngày/loại/mô tả/người
   liên hệ) — `TimelineEntry.description` hiện ghép `"[type] description"` thay vì lưu tách bạch.
   Cân nhắc thêm cột `activity_type` vào ERD nếu cần lọc/thống kê theo loại hoạt động sau này.
3. **Không có endpoint tạo "ghi chú" (NOTE)** trong `openapi.yaml` dù FR-1.9 nhắc tới "hoạt động +
   đổi giai đoạn + ghi chú" trong dòng thời gian hợp nhất — hiện chỉ có ACTIVITY và STAGE_CHANGE.
4. **Chủ sở hữu công ty (`ownerAccountId`)** hiện luôn gán bằng tài khoản đang tạo công ty —
   khớp với giả định "dữ liệu mẫu chỉ có 1 tài khoản Sales" (mục 2 spec gốc), nhưng chưa rõ đây là
   miễn trừ tạm thời hay giả định lâu dài (câu hỏi #7 trong `docs/requirements.analysis.md`).
5. **Chưa có seed script (TSK-DEVOPS-01)** nạp bản chụp thật vào `data/company-sources/` — cho
   tới lúc đó, `POST /companies/{id}/version` với công ty thật sẽ luôn trả `Snapshot.readable=false`
   (đúng hành vi FR-2.9, không phải lỗi). Muốn test thủ công: tự tạo
   `data/company-sources/{companyId}/before.txt` và `after.txt`.
6. **Chưa test `AnthropicLlmClient` với LLM thật** (cần `LLM_API_KEY` + gọi mạng thật, ngoài phạm
   vi unit test) — logic lọc câu trích bịa (NFR-13) đã test bằng `LlmClient` giả lập, nhưng chưa
   xác nhận prompt thật sự tạo JSON đúng định dạng với model production.
7. **Độ dài `rawContent`/`raw_content` không giới hạn** — nếu bản chụp thật rất dài, gọi
   `llmClient.complete(...)` nguyên văn có thể vượt context window hoặc tốn phí không cần thiết;
   spec không nói rõ giới hạn kích thước bản chụp — để nguyên, xử lý khi có dữ liệu thật.
8. **`erd.puml` gốc thiếu `Suggestion.target_field`** — không có cách nào biết UPDATE_FIELD phải
   áp vào cột Company nào khi duyệt. Đã bổ sung cột này qua `V3__suggestion_and_notification_gaps.sql`
   + cập nhật `erd.puml`, giới hạn giá trị hợp lệ ở `COUNTRY/SIZE/WEBSITE` (enum
   `SuggestibleCompanyField`) — hiện chỉ dùng `SIZE` (xem mục #9).
9. **Không có trường Company nào map rõ ràng theo từng loại tín hiệu** (không có "số vốn gọi
   được", "tên lãnh đạo mới", "số nhân sự") để sinh gợi ý UPDATE_FIELD chính xác — giới hạn phạm
   vi: chỉ đề xuất sửa `size`, chỉ khi tín hiệu HIRING hoặc EXPANSION. Mở rộng thêm loại
   tín hiệu/cột khác cần thêm trường cấu trúc vào `Company` trước.
10. **Tiêu chí "phát hiện đáng chú ý" (FR-4.1) đã tự định nghĩa** (giải quyết câu hỏi #1 trong
    `docs/requirements.analysis.md`): `confidenceLevel == CHAC` và `signalType != OTHER`. Hệ quả
    được chấp nhận: cùng 1 phát hiện đủ ngưỡng này sẽ VỪA tự đặt Next Step (Nhóm 4) VỪA sinh gợi ý
    chờ duyệt (Nhóm 3) — chấp nhận trùng lặp thông báo thay vì có nguy cơ bỏ sót tín hiệu quan
    trọng. Cần xác nhận lại với stakeholder nếu hành vi này gây khó chịu khi demo.
11. **Bảng ngày hạn theo loại tín hiệu (FR-4.3) đã tự định nghĩa** (giải quyết câu hỏi #2):
    FUNDING=2 ngày, EXEC_HIRE=5, NEW_BUSINESS=10, EXPANSION=14, HIRING=14, OTHER=7 (không tự đặt
    cho OTHER trong thực tế vì bị lọc ở tiêu chí "đáng chú ý" #10, giữ lại cho đầy đủ enum). Số
    ngày là ước lượng hợp lý, chưa được xác nhận với ban tổ chức/stakeholder.
12. **`erd.puml` gốc không có entity Notification** cho FR-4.5 ("thông báo... không tự biến mất
    trước khi xem") — đã tái dùng `NextStepAutoLog` bằng cách thêm cột `seen_at` (thay vì tạo bảng
    mới) và bổ sung 2 endpoint `GET /notifications` + `POST /notifications/{id}/seen` vào
    `openapi.yaml` (không có trong bản thiết kế gốc — bổ sung tối thiểu để FR-4.5 khả thi).
13. **`erd.puml` gốc thiếu `Company.current_source_version`** — Nhóm 2 (POST /version) là hành
    động thủ công có người chỉ định version mỗi lần gọi nên không cần cột này, nhưng Nhóm 5 (vòng
    quét tự động, không người giám sát) bắt buộc phải biết đọc bản nào mà không cần ai chỉ định.
    Đã bổ sung cột qua `V4__company_current_source_version.sql` + cập nhật `erd.puml`; đồng thời
    di chuyển `enum SourceVersion` từ package `ingestion` sang `crm` (Company sở hữu field này) để
    giữ đúng chiều phụ thuộc (`ingestion` phụ thuộc `crm`, không phải ngược lại).
14. **Nội dung không đổi giữa 2 lần đọc liên tiếp trong vòng quét** được so bằng
    `rawContent` (so chuỗi trực tiếp) — nếu bản chụp thật có timestamp/nội dung động không ổn định
    (dù về bản chất không đổi), vòng quét sẽ hiểu nhầm là "có tin mới" mỗi vòng và tốn phí gọi LLM
    không cần thiết. Không phải vấn đề với bản chụp tĩnh của bộ dữ liệu demo (§3 spec gốc).
15. **`GET /api/v1/admin/ai-toggle` không thể để chung rule "`/admin/**` chỉ ADMIN"** — FR-6.4 yêu
    cầu chính Sales phải đọc được trạng thái AI để hiển thị banner, dù endpoint nằm dưới path
    `/admin/` (do openapi.yaml nhóm theo tag, không phải theo phân quyền thật). Đã thêm 1 rule
    ngoại lệ trong `SecurityConfig` cho đúng method+path này, đứng trước rule chung. Rủi ro nếu
    thêm endpoint `/admin/*` mới trong tương lai: phải tự hỏi lại "endpoint này Sales có cần đọc
    không?" thay vì mặc định theo path prefix.
16. **Biên hợp lệ của chu kỳ vòng quét (FR-6.2) đã tự định nghĩa** (giải quyết câu hỏi #6 trong
    `docs/requirements.analysis.md` — spec gốc không nêu min/max): 5–86 400 giây (`MIN/MAX_SCAN_
    INTERVAL_SECONDS` trong `ScanConfigService`). Số liệu là ước lượng hợp lý, chưa xác nhận với
    ban tổ chức/stakeholder.

## Việc còn thiếu để chạy demo thật (ngoài phạm vi backend Nhóm 1–6)

1. **Script nạp/reset dữ liệu mẫu** (FR-8.1, FR-8.2, NFR-10) — chỉ mới có 2 tài khoản demo qua
   `V2__seed_accounts.sql`, chưa có 12-15 công ty/30 liên hệ/8 cơ hội/bản chụp "trước-sau" theo
   mục 3 spec gốc. Đây là việc còn lại lớn nhất để demo được — không có seed thì không có gì để
   bấm trong UI.
2. **Bộ test tự động T-1→T-10 gộp 1 lệnh** (FR-8.4, NFR-9): 44 unit test hiện có phủ phần lớn logic
   nghiệp vụ của T-1→T-9 (xem test tương ứng từng Nhóm ở trên) và T-10 (`DomainGuardTest`,
   `CompanyServiceTest`, `OpportunityServiceTest`), nhưng CHƯA được tổ chức lại thành 1 bộ có tên
   rõ ràng ánh xạ đúng 10 tiêu chí + in kết quả dạng bảng như FR-8.4 yêu cầu — hiện chỉ là
   `./gradlew test` chạy chung mọi test.
3. **Production build pipeline** (NFR-5): chưa cấu hình tắt hẳn dev-tools/hot-reload/debug mode
   riêng cho profile production (hiện chưa có `application-production.yml` hay tương đương).
4. Log Claude Code → Grafana (NFR-7), log runtime sản phẩm có cấu trúc hơn — hiện chỉ log
   `INFO` mặc định ra console (NFR-8).
5. **FE chưa có gì** — toàn bộ 6 nhóm mới chỉ là API/service backend + test. Không có màn hình nào
   để demo trực quan cho tới khi có FE gọi các endpoint này.
6. Chưa test end-to-end với Postgres thật cho Nhóm 3–6 (unit test đều mock repository) — nên chạy
   thử 1 lượt `bootRun` thật + gọi API bằng `curl`/Postman trước khi coi là "chạy được" ngoài đời.
