# Phân tích Specs/PRD: "AI Native CRM" (docs/requirements.md)

## 1. Tóm tắt phạm vi

Spec mô tả một CRM B2B cho đội sales HBLAB, gồm 2 phần bắt buộc phải liền thành một sản phẩm: (a) một CRM thao tác tay đầy đủ (Nhóm 1), và (b) một lớp AI đọc nguồn công khai, rút tín hiệu, và chủ động cập nhật/gợi ý vào đúng CRM đó qua 4 nhóm tính năng còn lại (Nhóm 2–5) cùng một bảng điều khiển vận hành (Nhóm 6). Tài liệu xác định **6 nhóm tính năng chính**, **4 ranh giới an toàn tuyệt đối** (mục 5), **10 tiêu chí nghiệm thu bắt buộc** (T-1→T-10, mục 6), và **5 yêu cầu nộp bài** (mục 7) bao gồm production build, log Claude Code ra Grafana, và nạp/reset dữ liệu bằng một lệnh. Từ đó bóc tách được **27 User Stories**, **~50 Functional Requirements** (kể cả 4 ràng buộc ranh giới và 6 yêu cầu nộp bài), **~15 Non-Functional Requirements**, và **~55 Task** kỹ thuật.

---

## 2. User Stories

| ID | Là | Tôi muốn | Để | Acceptance Criteria (Given/When/Then) | Ưu tiên | Nguồn |
|---|---|---|---|---|---|---|
| US-01 | Sales | tạo/sửa/xoá/xem chi tiết công ty | quản lý danh sách khách hàng tiềm năng | Given form tạo công ty, When bỏ trống tên/ngành/loại công ty, Then không lưu được; When điền đủ 3 trường bắt buộc, Then lưu được dù các trường khác trống | Must | §4 Nhóm 1 |
| US-02 | Sales | tạo/sửa/xoá người liên hệ dưới một công ty và đánh dấu đúng 1 người là đầu mối chính | biết ai là người sở hữu nỗi đau ở khách hàng | Given công ty đã có 1 đầu mối chính, When đánh dấu người khác là đầu mối chính, Then người cũ tự bỏ đánh dấu (chỉ còn đúng 1) | Must | §4 Nhóm 1 |
| US-03 | Sales | tạo và quản lý cơ hội thuộc một công ty (tên, giá trị dự kiến, tháng chốt, giai đoạn) | theo dõi thương vụ đang chạy | Given công ty tồn tại, When tạo cơ hội, Then cơ hội gắn đúng 1 công ty và có giai đoạn khởi tạo | Must | §4 Nhóm 1 |
| US-04 | Sales | kéo thả để đổi giai đoạn cơ hội qua 7 giai đoạn cố định, đi lùi/nhảy cóc tự do | phản ánh đúng thực tế bán hàng không bị máy chặn | Given cơ hội ở bất kỳ giai đoạn, When kéo sang giai đoạn bất kỳ khác (kể cả lùi/nhảy cóc), Then hệ thống không chặn | Must | §4 Nhóm 1 |
| US-05 | Sales | được hỏi "dấu hiệu nhu cầu" + "dấu hiệu ngân sách" khi kéo cơ hội sang Đủ điều kiện, và bỏ qua được | không bị chặn thao tác nhưng vẫn được nhắc kiểm 2 chiều | Given kéo cơ hội sang Đủ điều kiện, When bỏ qua cả 2 ô, Then cơ hội vẫn sang Đủ điều kiện + mang cờ cảnh báo cho tới khi bổ sung | Must | §4 Nhóm 1 |
| US-06 | Sales | được hỏi lý do khi chuyển cơ hội sang Thua, và bỏ qua được | có dữ liệu thống kê lý do thua khi có, nhưng không bị chặn | Given kéo cơ hội sang Thua, When bỏ qua lý do, Then cơ hội vẫn sang Thua + cờ cảnh báo + đứng ngoài bảng thống kê lý do thua | Must | §4 Nhóm 1 |
| US-07 | Sales | ghi hoạt động (ngày, loại, mô tả, người liên hệ liên quan) gắn vào công ty | lưu lại lịch sử tương tác | Given công ty tồn tại, When ghi hoạt động, Then xuất hiện trên dòng thời gian chung cùng đổi giai đoạn & ghi chú, mới nhất ở trên | Must | §4 Nhóm 1 |
| US-08 | Sales | đặt/để trống Việc tiếp theo & ngày hạn cho cơ hội mà vẫn lưu được | không bị chặn công việc dù thiếu thông tin | Given cơ hội đang mở thiếu 1 trong 2 ô, When lưu, Then lưu được + cờ cảnh báo + không xuất hiện trong danh sách việc phải làm | Must | §4 Nhóm 1 |
| US-09 | Sales | tìm kiếm công ty theo tên; lọc theo ngành/loại công ty/quốc gia/Đang theo dõi | tìm lại nhanh dữ liệu đã nhập | Given danh sách công ty, When nhập từ khoá hoặc chọn filter, Then danh sách thu hẹp đúng điều kiện | Must | §4 Nhóm 1 |
| US-10 | Sales | lọc danh sách cơ hội theo giai đoạn và tình trạng quá hạn Việc tiếp theo | ưu tiên xử lý cơ hội cần gấp | Given danh sách cơ hội, When chọn filter giai đoạn/quá hạn, Then danh sách thu hẹp đúng | Must | §4 Nhóm 1 |
| US-11 | Sales | xem màn hình tổng quan (số công ty theo ngành, số cơ hội & tổng giá trị theo giai đoạn, Việc tiếp theo quá hạn) | nắm nhanh tình hình bán hàng | Given dữ liệu tồn tại, When mở tổng quan, Then các số liệu khớp dữ liệu hiện có | Must | §4 Nhóm 1 |
| US-12 | Sales | bấm vào một phát hiện để mở đúng đoạn văn gốc có đánh dấu trong bản lưu | tin vào bằng chứng thay vì nghe máy khẳng định suông | Given phát hiện hiển thị ở bất cứ đâu, When bấm vào, Then mở đúng đoạn trích trong bản lưu, có highlight | Must | §4 Nhóm 2 |
| US-13 | Sales | xem bản lưu & phát hiện ở một khu riêng ("vùng đọc") trong màn hình công ty | phân biệt nguyên liệu AI với hồ sơ/dòng thời gian chính thức | Given màn hình công ty, When mở vùng đọc, Then thấy bản lưu xếp theo thời điểm và phát hiện tương ứng, tách biệt hồ sơ & timeline | Must | §4 Nhóm 2 |
| US-14 | Sales (người sở hữu) | nhận gợi ý trong hàng đợi chờ duyệt khi có phát hiện mới về công ty của mình | cập nhật hồ sơ đúng mà không phải tự gõ | Given có phát hiện mới, When hệ thống xử lý, Then một gợi ý (thêm tin timeline hoặc điền/sửa 1 ô hồ sơ) xuất hiện trong hàng đợi của người sở hữu | Must | §4 Nhóm 3 |
| US-15 | Sales | xem đủ 4 thứ tại chỗ trên mỗi gợi ý: hiện tại→đề nghị, câu trích, mức chắc chắn, hệ quả nếu sai | quyết định nhanh không cần chuyển màn hình | Given một gợi ý trong hàng đợi, When mở, Then thấy đủ 4 thành phần không cần điều hướng | Must | §4 Nhóm 3 |
| US-16 | Sales | Duyệt / Sửa rồi duyệt / Bỏ (kèm lý do) một gợi ý | kiểm soát hoàn toàn việc dữ liệu của mình bị thay đổi | Given một gợi ý, When bấm Bỏ, Then phải chọn 1 lý do từ danh sách rồi mới hoàn tất; số bước Bỏ ≤ số bước Duyệt | Must | §4 Nhóm 3 |
| US-17 | Sales | thấy dấu hiệu "đang có gợi ý chờ duyệt" trên danh sách cơ hội và màn hình công ty | không phải nhớ tự kiểm tra hàng đợi | Given công ty có gợi ý đang chờ, When xem danh sách cơ hội hoặc màn hình công ty đó, Then thấy dấu hiệu | Should | §4 Nhóm 3 |
| US-18 | Sales | được hệ thống tự điền Việc tiếp theo + ngày hạn (kèm câu trích) khi có phát hiện đáng chú ý cho công ty đang có cơ hội mở | không mất cơ hội vì chờ duyệt tay | Given công ty có ≥1 cơ hội mở và phát hiện đáng chú ý mới, When hệ thống xử lý, Then Việc tiếp theo & ngày hạn được set ngay, có câu trích, có dấu hiệu "do hệ thống đặt" | Must | §4 Nhóm 4 |
| US-19 | Sales | nhận thông báo trong sản phẩm ngay khi hệ thống tự đặt Việc tiếp theo | biết máy vừa làm gì và vì sao | Given hệ thống tự đặt xong, When Sales vào sản phẩm, Then thấy thông báo không tự biến mất trước khi được xem | Must | §4 Nhóm 4 |
| US-20 | Sales | Hoàn tác 1 cú bấm trong 7 ngày để đưa Việc tiếp theo về giá trị cũ | sửa sai không cần khôi phục thủ công | Given hệ thống vừa tự đặt (≤7 ngày), When bấm Hoàn tác, Then giá trị cũ được khôi phục nguyên trạng; sau 7 ngày nút biến mất | Must | §4 Nhóm 4 |
| US-21 | Sales | bật/tắt nhãn Đang theo dõi trên một công ty, xem danh sách riêng | giao việc theo dõi định kỳ cho máy | Given một công ty, When bật Đang theo dõi, Then công ty vào danh sách riêng và được vòng quét đưa vào chu kỳ | Must | §4 Nhóm 5 |
| US-22 | Quản trị | xem Nhật ký vòng quét (mỗi vòng + tổng hợp mỗi 10 vòng) | biết vòng quét đang làm gì mà không đọc từng mục | Given vòng quét đã chạy, When mở Nhật ký vòng quét, Then thấy dòng tổng kết mỗi vòng (giờ chạy, số công ty, phát hiện mới, mục thêm, thời lượng, lỗi) | Must | §4 Nhóm 5 |
| US-23 | Sales | xoá một mục do hệ thống thêm trên dòng thời gian như mục thường | giữ quyền kiểm soát dữ liệu của mình | Given mục timeline do hệ thống thêm, When Sales bấm xoá, Then mục bị xoá như mọi mục khác | Should | §4 Nhóm 5 |
| US-24 | Quản trị | xem bảng số liệu tổng hợp về sức khoẻ AI (phát hiện, gợi ý, tỉ lệ duyệt/sửa/bỏ, thời gian quyết định TB, tự đặt & tỉ lệ hoàn tác) | đánh giá chất lượng lớp AI | Given dữ liệu vận hành tồn tại, When mở bảng điều khiển, Then các số liệu khớp log thực tế | Must | §4 Nhóm 6 |
| US-25 | Quản trị | chỉnh chu kỳ vòng quét có hiệu lực ngay | tinh chỉnh tốc độ AI theo nhu cầu (demo/thực tế) | Given giá trị chu kỳ hiện tại, When đổi giá trị, Then vòng quét kế tiếp dùng giá trị mới ngay, không cần khởi động lại | Must | §4 Nhóm 6 |
| US-26 | Quản trị | một nút tắt toàn bộ AI có hiệu lực ngay mà không xoá dữ liệu | có "phanh" khi AI đi sai | Given AI đang chạy, When bấm tắt, Then vòng quét dừng, không sinh phát hiện/gợi ý/tự đặt mới; dữ liệu cũ còn nguyên | Must | §4 Nhóm 6 |
| US-27 | Sales | thấy dòng thông báo rõ khi AI đang tắt | biết vì sao không còn gợi ý mới, không bị bất ngờ | Given AI đang tắt, When Sales dùng sản phẩm, Then thấy dòng thông báo trạng thái tắt, không im lặng biến mất | Must | §4 Nhóm 6 |

---

## 3. Yêu cầu kỹ thuật

### 3a. Functional Requirements (FR)

| ID | Mô tả | Liên kết User Story | Nguồn |
|---|---|---|---|
| FR-1.1 | CRUD công ty; bắt buộc tên/ngành/loại công ty (5 loại cố định), các trường khác optional | US-01 | §4 Nhóm 1 |
| FR-1.2 | CRUD người liên hệ thuộc 1 công ty; đúng 1 người/công ty được đánh dấu đầu mối chính | US-02 | §4 Nhóm 1 |
| FR-1.3 | Tạo/quản lý cơ hội thuộc 1 công ty với tên, giá trị dự kiến, tháng dự kiến chốt, giai đoạn | US-03 | §4 Nhóm 1 |
| FR-1.4 | 7 giai đoạn cố định thứ tự: Tiếp cận→Đủ điều kiện→Soạn đề xuất→Thương lượng→Thắng→Thua→Tạm dừng; tên không đổi được | US-04 | §4 Nhóm 1 |
| FR-1.5 | Phân loại giai đoạn: 4 giai đoạn đầu + Tạm dừng = đang mở; Thắng/Thua = đã đóng | US-04, US-11 | §4 Nhóm 1 |
| FR-1.6 | Đổi giai đoạn bằng kéo-thả, không mở form; không chặn đi lùi/nhảy cóc | US-04 | §4 Nhóm 1 |
| FR-1.7 | Khi kéo sang Đủ điều kiện: hỏi 2 ô (dấu hiệu nhu cầu, dấu hiệu ngân sách), mỗi ô 1 câu + nguồn; bỏ qua được, không chặn kéo, gắn cờ cảnh báo | US-05 | §4 Nhóm 1 |
| FR-1.8 | Ghi hoạt động (ngày, loại, mô tả, người liên hệ liên quan) gắn vào công ty | US-07 | §4 Nhóm 1 |
| FR-1.9 | Một dòng thời gian công ty hợp nhất: hoạt động + đổi giai đoạn + ghi chú, sắp mới nhất trên đầu | US-07 | §4 Nhóm 1 |
| FR-1.10 | Cơ hội có Việc tiếp theo + ngày hạn; thiếu 1 trong 2 vẫn lưu được nhưng gắn cờ cảnh báo và loại khỏi danh sách việc phải làm | US-08 | §4 Nhóm 1 |
| FR-1.11 | Chuyển cơ hội sang Thua: hỏi lý do thua; bỏ qua được, không chặn, gắn cờ cảnh báo, loại khỏi bảng thống kê lý do thua | US-06 | §4 Nhóm 1 |
| FR-1.12 | Tìm kiếm công ty theo tên | US-09 | §4 Nhóm 1 |
| FR-1.13 | Lọc công ty theo ngành, loại công ty, quốc gia, nhãn Đang theo dõi | US-09 | §4 Nhóm 1 |
| FR-1.14 | Lọc cơ hội theo giai đoạn và tình trạng quá hạn Việc tiếp theo | US-10 | §4 Nhóm 1 |
| FR-1.15 | Màn hình tổng quan: số công ty/ngành, số cơ hội & tổng giá trị/giai đoạn, danh sách Việc tiếp theo quá hạn | US-11 | §4 Nhóm 1 |
| FR-1.16 | Toàn bộ Nhóm 1 hoạt động đầy đủ khi tắt sạch AI (không phụ thuộc AI) | — | §4 Nhóm 1 (ràng buộc), T-1 |
| FR-2.1 | Đọc nội dung trang web 1 công ty → lưu thành bản lưu nguyên văn + nguồn + thời điểm đọc; 1 bản lưu thuộc đúng 1 công ty | US-13 | §4 Nhóm 2 |
| FR-2.2 | Rút phát hiện từ bản lưu: câu nhận định, loại tin (5 loại + khác), câu trích nguyên văn + vị trí trong bản lưu, mức chắc chắn; 1 phát hiện thuộc đúng 1 công ty (không gắn cơ hội/liên hệ/hoạt động) | US-12, US-13 | §4 Nhóm 2 |
| FR-2.3 | Câu nhận định phải thể hiện góc đọc theo loại công ty (cùng loại tin, ý nghĩa khác nhau theo loại công ty) | — | §4 Nhóm 2 |
| FR-2.4 | Sinh phát hiện KHÔNG được thay đổi hồ sơ công ty/dòng thời gian/cơ hội | — | §4 Nhóm 2 (ràng buộc) |
| FR-2.5 | Từ chối lưu phát hiện không có câu trích | US-12 | §4 Nhóm 2, T-2 |
| FR-2.6 | Bấm vào phát hiện mở đúng đoạn trích trong bản lưu, có đánh dấu vị trí | US-12 | §4 Nhóm 2, T-3 |
| FR-2.7 | 3 mức chắc chắn phân biệt bằng ký hiệu/màu, không chỉ nhãn chữ | US-12, US-13 | §4 Nhóm 2 |
| FR-2.8 | Đọc lại cùng nguồn không xoá phát hiện cũ; phát hiện mới nằm cạnh, mỗi cái có thời điểm riêng | — | §4 Nhóm 2 |
| FR-2.9 | Nguồn không đọc được → ghi nhận "không đọc được", không đoán/bịa | — | §4 Nhóm 2 |
| FR-3.1 | Có phát hiện mới về công ty → sinh gợi ý vào hàng đợi chờ duyệt của người sở hữu; 2 loại: thêm tin timeline, điền/sửa 1 ô hồ sơ | US-14 | §4 Nhóm 3 |
| FR-3.2 | Mỗi gợi ý hiện tại chỗ: hiện tại→đề nghị, câu trích, mức chắc chắn, hệ quả nếu sai | US-15 | §4 Nhóm 3 |
| FR-3.3 | 3 nút: Duyệt / Sửa rồi duyệt / Bỏ (kèm lý do bắt buộc từ danh sách ngắn); số bước Bỏ ≤ số bước Duyệt | US-16 | §4 Nhóm 3 |
| FR-3.4 | Không duyệt = không có gì xảy ra; hồ sơ giữ nguyên vô thời hạn; không tự hết hạn thành hành động, không tự áp dụng, không tự duyệt | — | §4 Nhóm 3, T-4 |
| FR-3.5 | "Sửa rồi duyệt" được đếm là *sửa*, tách bạch khỏi số *duyệt* | US-16 | §4 Nhóm 3, T-5 |
| FR-3.6 | Log đầy đủ mỗi gợi ý & mỗi quyết định: nội dung, ai, lúc nào, quyết gì, lý do (nếu bỏ), thời gian từ mở tới quyết | US-16 | §4 Nhóm 3, T-5 |
| FR-3.7 | Gợi ý bị bỏ không tự sinh lại với nội dung giống, trừ khi có bản lưu mới | — | §4 Nhóm 3 |
| FR-3.8 | Dấu hiệu "đang có gợi ý chờ duyệt" trên danh sách cơ hội & màn hình công ty | US-17 | §4 Nhóm 3 |
| FR-4.1 | Phát hiện đáng chú ý + công ty có ≥1 cơ hội mở → tự điền Việc tiếp theo & ngày hạn ngay lập tức, không hỏi | US-18 | §4 Nhóm 4 |
| FR-4.2 | Nội dung tự điền phải nhắc sự kiện kích hoạt + kèm câu trích | US-18 | §4 Nhóm 4 |
| FR-4.3 | Ngày hạn theo độ gấp loại tín hiệu (gọi vốn = sát; mở rộng/tuyển dụng = dài hơn) | US-18 | §4 Nhóm 4 |
| FR-4.4 | Ô do hệ thống đặt phải có dấu hiệu phân biệt với ô người gõ | US-18 | §4 Nhóm 4, T-6 |
| FR-4.5 | Thông báo trong sản phẩm cho người sở hữu ngay khi tự đặt xong; không tự biến mất trước khi xem | US-19 | §4 Nhóm 4, T-6 |
| FR-4.6 | Nút Hoàn tác 1 bấm, hiệu lực trong 7 ngày kể từ lúc đặt; cửa sổ 7 ngày hiện rõ; hết hạn nút biến mất | US-20 | §4 Nhóm 4, T-7 |
| FR-4.7 | Log mọi lần tự đặt: cơ hội, giá trị cũ/mới, phát hiện kích hoạt, thời điểm | — | §4 Nhóm 4, T-7 |
| FR-4.8 | Log mọi lần hoàn tác: ai, lúc nào, giá trị khôi phục | US-20 | §4 Nhóm 4, T-7 |
| FR-4.9 | Không tự đặt đè lên Việc tiếp theo do người nhập tay và chưa tới hạn | — | §4 Nhóm 4 (ràng buộc) |
| FR-5.1 | Bật/tắt nhãn Đang theo dõi bằng 1 thao tác; có màn hình danh sách riêng | US-21 | §4 Nhóm 5 |
| FR-5.2 | Vòng lặp tự động trên mọi công ty Đang theo dõi: đọc nguồn → so bản lưu gần nhất → nếu mới thì rút phát hiện → tự thêm mục timeline gắn nhãn "do hệ thống thêm" + câu trích → lặp lại | US-21 | §4 Nhóm 5, T-8 |
| FR-5.3 | Vòng lặp không dừng chờ duyệt ở bất kỳ bước nào; tự quyết ghi hay không dựa trên nội dung mới/không mới | — | §4 Nhóm 5, T-8 |
| FR-5.4 | Chu kỳ vòng quét cấu hình được, mặc định 60 giây | — | §4 Nhóm 5, §4 Nhóm 6, T-8 |
| FR-5.5 | Nhật ký vòng quét: mỗi vòng ghi (giờ chạy, số công ty quét, số phát hiện mới, số mục thêm, thời lượng, lỗi); mỗi 10 vòng thêm dòng tổng hợp cộng dồn | US-22 | §4 Nhóm 5, T-8 |
| FR-5.6 | Sales xoá được mục do hệ thống thêm như mọi mục timeline khác | US-23 | §4 Nhóm 5 |
| FR-6.1 | Bảng điều khiển Quản trị hiển thị: số phát hiện + phân bố 3 mức chắc chắn; số gợi ý + tỉ lệ duyệt/sửa-duyệt/bỏ + phân bố lý do bỏ; thời gian quyết TB; số lần tự đặt Việc tiếp theo + tỉ lệ hoàn tác | US-24 | §4 Nhóm 6 |
| FR-6.2 | Chỉnh chu kỳ vòng quét từ bảng điều khiển; hiện đơn vị, giá trị mặc định, giải thích hệ quả; có hiệu lực ngay | US-25 | §4 Nhóm 6 |
| FR-6.3 | Nút tắt toàn bộ AI, hiệu lực ngay không cần restart: dừng vòng quét, dừng sinh phát hiện/gợi ý/tự đặt; không xoá dữ liệu đã sinh | US-26 | §4 Nhóm 6, T-9 |
| FR-6.4 | Khi AI tắt, Sales thấy dòng thông báo trạng thái rõ ràng, không im lặng | US-27 | §4 Nhóm 6, T-9 |
| FR-6.5 | Log mỗi lần bấm tắt/mở AI kèm thời điểm | — | §4 Nhóm 6, T-9 |
| FR-7.1 (ranh giới) | Không thành phần nào (kể cả ngoài UI) được tự đổi giai đoạn cơ hội | — | §5, T-10 |
| FR-7.2 (ranh giới) | Không thành phần nào được tự đánh dấu Thắng/Thua hoặc tự sửa giá trị tiền cơ hội, kể cả ngoài UI | — | §5, T-10 |
| FR-7.3 (ranh giới) | Không tự liên hệ khách (gửi thư/nhắn tin) dưới mọi hình thức, kể cả ngoài UI | — | §5 |
| FR-7.4 (ranh giới) | Không tự xoá dữ liệu do người tạo | — | §5 |
| FR-8.1 | Nạp bộ dữ liệu ban tổ chức bằng 1 lệnh, không sửa mã, không gõ tay | — | §7.5 |
| FR-8.2 | Lệnh nạp dữ liệu chạy lại thì hệ thống về đúng trạng thái ban đầu (reset), để lặp lại kịch bản demo | — | §7.5 |
| FR-8.3 | Chuyển 1 công ty từ bản "trước" sang "sau" phải làm được từ UI hoặc bằng 1 lệnh, dùng để kích hoạt kịch bản AI | — | §3 |
| FR-8.4 | Bộ kiểm thử tự động chạy bằng 1 lệnh, phủ đủ T-1→T-10, in kết quả rõ ràng | — | §6, §7.4 |
| FR-8.5 | Khởi động sản phẩm bằng 1 lệnh | — | §7.3 |
| FR-8.6 | Đăng nhập thật với 2 tài khoản: Sales và Quản trị | — | §7.3 |

### 3b. Non-Functional Requirements (NFR)

| ID | Loại | Mô tả | Nguồn hoặc [Suy luận/Đề xuất] |
|---|---|---|---|
| NFR-1 | Tuân thủ/Audit | Mọi quyết định của người dùng và mọi hành vi tự động của AI (gợi ý, tự đặt Việc tiếp theo, hoàn tác, bật/tắt AI, đổi chu kỳ) phải được ghi log có thời điểm — truy vết được toàn bộ vòng đời | [Trích xuất, tổng hợp từ nhiều mục §4] |
| NFR-2 | Bảo mật/Phân quyền | Vai trò Sales và Quản trị phải tách biệt: Quản trị thấy được phần đo lường chất lượng mà Sales không thấy | §2 (Từ vựng), §4 Nhóm 6 |
| NFR-3 | Khả năng mở rộng/Cấu hình | Chu kỳ vòng quét phải cấu hình được qua biến môi trường (không hard-code), mặc định 60s, đổi có hiệu lực ngay không cần restart | §4 Nhóm 5/6, §7.3 |
| NFR-4 | Vận hành | Cấu hình nhạy (khoá dịch vụ ngoài, connection string DB, chu kỳ vòng quét) phải nằm ở biến môi trường, không nằm trong mã | §7.3 |
| NFR-5 | Vận hành | Bản dựng phải ở "cấu hình production" giả lập on-premise: không dev server, không hot reload, không chế độ gỡ lỗi | §7.3 |
| NFR-6 | Bền vững dữ liệu | Dữ liệu nằm trong CSDL thật, còn nguyên sau khi khởi động lại tiến trình | §7.3 |
| NFR-7 | Quan sát được (Observability) | Log của Claude Code (quá trình dùng AI để phát triển) phải chảy về Grafana công ty, xem được tới buổi demo | §7.2 |
| NFR-8 | Quan sát được | Log của sản phẩm khi chạy phải xem được ("log chạy ra chỗ xem được") | §7.3 |
| NFR-9 | Khả năng dùng lại (Testability) | Toàn bộ 10 tiêu chí nghiệm thu phải tự động hoá, chạy bằng 1 lệnh duy nhất, in kết quả rõ ràng | §6, §7.4 |
| NFR-10 | Idempotency | Lệnh nạp dữ liệu phải idempotent — chạy lại nhiều lần luôn đưa hệ thống về đúng trạng thái ban đầu | §7.5 |
| NFR-11 | Usability | 3 mức chắc chắn (Chắc/Có thể/Đoán) phải phân biệt được không cần đọc chữ (ký hiệu/màu) — hỗ trợ quét nhanh | §4 Nhóm 2 |
| NFR-12 | Usability | Số thao tác để "Bỏ" một gợi ý không được nhiều hơn số thao tác để "Duyệt" — giảm ma sát để khuyến khích xử lý hàng đợi | §4 Nhóm 3 |
| NFR-13 | Khả năng phục hồi (Resilience) | Nguồn đọc lỗi phải được ghi nhận rõ là lỗi, hệ thống tuyệt đối không suy diễn/bịa nội dung thay | §4 Nhóm 2 |
| NFR-14 | An toàn (Safety-by-design) | 4 ranh giới ở §5 phải được chặn ở tầng dịch vụ/domain logic, không chỉ ở tầng UI — vì phải chặn được cả khi request đến từ ngoài UI (T-10) | §5 |
| NFR-15 [Suy luận/Đề xuất] | Hiệu năng | Vòng quét chạy trên "toàn bộ công ty Đang theo dõi" mỗi chu kỳ (có thể xuống 60s) nên cần thiết kế không block nhau giữa các công ty và không tích lũy vòng chạy chồng lấp nếu 1 vòng chạy lâu hơn chu kỳ | Suy luận từ §4 Nhóm 5 — spec không nói rõ hành vi khi 1 vòng > chu kỳ cấu hình |

---

## 4. Ma trận phụ thuộc (Dependency Matrix)

| Task/Story ID | Phụ thuộc vào (ID) | Loại phụ thuộc | Rủi ro nếu trễ | Ghi chú |
|---|---|---|---|---|
| NHÓM 1 (CRM tay) | — | — | Cao | Nền tảng dữ liệu (công ty/liên hệ/cơ hội) cho toàn bộ hệ thống; phải chạy độc lập không cần AI (FR-1.16) |
| NHÓM 2 (Đọc nguồn & phát hiện) | NHÓM 1 (cần entity Công ty tồn tại) | Blocked-by | Cao | "Phần nền để ba nhóm sau có nguyên liệu" — trễ nhóm 2 kéo trễ toàn bộ AI layer |
| NHÓM 3 (Hàng đợi gợi ý) | NHÓM 2 (cần Phát hiện) | Blocked-by | Trung bình | Không có phát hiện thì không có gợi ý nào sinh ra |
| NHÓM 4 (Tự đặt Việc tiếp theo) | NHÓM 2 (cần Phát hiện), NHÓM 1 (cần Cơ hội mở) | Blocked-by | Trung bình | Cần cả phát hiện đáng chú ý VÀ cơ hội mở đang tồn tại |
| NHÓM 5 (Vòng quét) | NHÓM 2 (dùng lại cơ chế đọc nguồn + rút phát hiện), NHÓM 1 (dòng thời gian công ty) | Kỹ thuật dùng chung | Trung bình | Tái sử dụng pipeline đọc-nguồn-rút-phát-hiện của Nhóm 2 ở chế độ lặp tự động |
| NHÓM 6 (Bảng Quản trị) | NHÓM 2, NHÓM 3, NHÓM 4, NHÓM 5 (cần số liệu để hiển thị) | Blocked-by | Trung bình | Không có dữ liệu vận hành từ 4 nhóm kia thì dashboard trống |
| NHÓM 6 → NHÓM 5 | Điều khiển chu kỳ vòng quét | Kỹ thuật dùng chung | Thấp | Directional control, không phải phụ thuộc dữ liệu |
| NHÓM 6 (nút tắt AI) → NHÓM 2/3/4/5 | Toggle dừng/chạy | Blocks | Cao nếu thiếu | Phải implement kill-switch xuyên suốt cả 4 nhóm AI, không riêng 1 chỗ |
| RANH GIỚI (§5, FR-7.x) | NHÓM 1, NHÓM 4, NHÓM 5 (chặn ở service layer) | Kỹ thuật dùng chung | Cao | Phải chặn ở domain/service layer dùng chung bởi UI và mọi entrypoint khác (script/API) — nếu chỉ chặn ở UI thì T-10 fail |
| DATA (seed §3, §7.5) | NHÓM 1, NHÓM 2 (schema công ty/bản lưu phải chốt trước) | Blocked-by | Cao | Không chốt schema thì script seed phải viết lại |
| DEPLOY (§7.3 production) | Toàn bộ NHÓM 1–6 (feature-complete) | Blocked-by | Cao | Production build là bước cuối, phụ thuộc mọi feature đã ổn định |
| TEST (bộ nghiệm thu §6) | NHÓM 1–6 + DATA + RANH GIỚI | Blocked-by | Cao | T-1→T-10 cần toàn bộ tính năng + seed data hoạt động đúng |

**Kiểm tra vòng lặp:** Không phát hiện circular dependency. Chuỗi phụ thuộc chạy 1 chiều: `NHÓM 1 → NHÓM 2 → {NHÓM 3, NHÓM 4, NHÓM 5} → NHÓM 6 → {DEPLOY, TEST}`, với `DATA` cắt ngang cần schema của NHÓM 1+2 chốt trước. Quan hệ NHÓM 6 ↔ NHÓM 5 (chỉnh chu kỳ) và NHÓM 6 ↔ {2,3,4,5} (kill-switch) là quan hệ điều khiển một chiều (control), không tạo vòng lặp dữ liệu.

---

## 5. Task Breakdown

| Task ID | Tên task | Loại | Liên kết FR/NFR/US | Ước lượng | Phụ thuộc | Ghi chú |
|---|---|---|---|---|---|---|
| TSK-DB-01 | Thiết kế schema: Công ty, Người liên hệ, Cơ hội, Hoạt động, dòng thời gian | DB | FR-1.1→1.9 | M | — | Nền cho toàn bộ Nhóm 1 |
| TSK-DB-02 | Thiết kế schema: Bản lưu, Phát hiện (thuộc công ty, không thuộc cơ hội/liên hệ) | DB | FR-2.1, FR-2.2 | M | TSK-DB-01 | |
| TSK-DB-03 | Thiết kế schema: Gợi ý + lịch sử quyết định (duyệt/sửa/bỏ + lý do + thời gian quyết) | DB | FR-3.1→3.7 | M | TSK-DB-02 | |
| TSK-DB-04 | Thiết kế schema: log tự đặt Việc tiếp theo + log hoàn tác | DB | FR-4.7, FR-4.8 | S | TSK-DB-01 | |
| TSK-DB-05 | Thiết kế schema: Nhật ký vòng quét (mỗi vòng + tổng hợp mỗi 10 vòng) | DB | FR-5.5 | S | TSK-DB-02 | |
| TSK-DB-06 | Thiết kế schema: log bật/tắt AI, log đổi chu kỳ | DB | FR-6.3, FR-6.5 | S | — | |
| TSK-BE-01 | API CRUD Công ty (validate 3 trường bắt buộc) | BE | FR-1.1 | M | TSK-DB-01 | |
| TSK-BE-02 | API CRUD Người liên hệ + logic "đúng 1 đầu mối chính" | BE | FR-1.2 | S | TSK-DB-01 | |
| TSK-BE-03 | API CRUD Cơ hội + máy trạng thái 7 giai đoạn (không chặn lùi/nhảy cóc) | BE | FR-1.3, FR-1.4, FR-1.6 | M | TSK-DB-01 | |
| TSK-BE-04 | Logic gate "Đủ điều kiện": lưu 2 ô dấu hiệu optional + cờ cảnh báo | BE | FR-1.7 | S | TSK-BE-03 | |
| TSK-BE-05 | Logic "Thua": lưu lý do optional + cờ cảnh báo + loại trừ khỏi thống kê | BE | FR-1.11 | S | TSK-BE-03 | |
| TSK-BE-06 | API ghi Hoạt động + hợp nhất dòng thời gian (hoạt động/giai đoạn/ghi chú) | BE | FR-1.8, FR-1.9 | M | TSK-BE-01, TSK-BE-03 | |
| TSK-BE-07 | Logic Việc tiếp theo: lưu thiếu vẫn được + cờ cảnh báo + loại khỏi việc-phải-làm | BE | FR-1.10 | S | TSK-BE-03 | |
| TSK-BE-08 | API tìm kiếm/lọc Công ty và lọc Cơ hội | BE | FR-1.12→1.14 | M | TSK-BE-01, TSK-BE-03 | |
| TSK-BE-09 | API tổng hợp cho màn hình tổng quan | BE | FR-1.15 | S | TSK-BE-01, TSK-BE-03 | |
| TSK-BE-10 | Service đọc bản chụp trang web → lưu Bản lưu (nguyên văn, nguồn, thời điểm) | BE | FR-2.1 | M | TSK-DB-02 | Nguồn = bản chụp tĩnh trong bộ dữ liệu, không crawl web thật |
| TSK-BE-11 | Service rút Phát hiện từ Bản lưu (gọi LLM ngoài): câu nhận định theo góc loại công ty, loại tin, câu trích + vị trí, mức chắc chắn | BE | FR-2.2, FR-2.3 | L | TSK-BE-10 | Lõi AI quan trọng nhất — cần prompt engineering theo 5 loại công ty |
| TSK-BE-12 | Validate: từ chối lưu Phát hiện thiếu câu trích; đảm bảo sinh Phát hiện không đụng hồ sơ/timeline/cơ hội | BE | FR-2.4, FR-2.5 | S | TSK-BE-11 | |
| TSK-BE-13 | Logic append-only cho Phát hiện khi đọc lại nguồn (không xoá cũ) + xử lý nguồn lỗi ghi "không đọc được" | BE | FR-2.8, FR-2.9 | S | TSK-BE-11 | |
| TSK-BE-14 | Service sinh Gợi ý từ Phát hiện mới (2 loại: thêm tin / sửa ô hồ sơ) vào hàng đợi theo người sở hữu | BE | FR-3.1 | M | TSK-BE-11 | |
| TSK-BE-15 | API Duyệt/Sửa rồi duyệt/Bỏ gợi ý + log quyết định + đếm tách bạch duyệt/sửa | BE | FR-3.3, FR-3.4, FR-3.5, FR-3.6 | M | TSK-BE-14, TSK-DB-03 | |
| TSK-BE-16 | Logic chống sinh lại gợi ý đã bị bỏ với nội dung giống | BE | FR-3.7 | S | TSK-BE-14 | |
| TSK-BE-17 | Service đánh giá "phát hiện đáng chú ý" + kiểm tra công ty có cơ hội mở → tự đặt Việc tiếp theo/ngày hạn theo độ gấp tín hiệu | BE | FR-4.1, FR-4.2, FR-4.3, FR-4.9 | L | TSK-BE-11, TSK-BE-03 | Cần tiêu chí rõ ràng cho "đáng chú ý" — xem mục 6, câu hỏi #1 |
| TSK-BE-18 | Đánh dấu nguồn gốc ô Việc tiếp theo (người/hệ thống) + sinh thông báo trong sản phẩm | BE | FR-4.4, FR-4.5 | S | TSK-BE-17 | |
| TSK-BE-19 | API Hoàn tác 1 bấm trong cửa sổ 7 ngày + log tự đặt/hoàn tác | BE | FR-4.6, FR-4.7, FR-4.8 | M | TSK-BE-17, TSK-DB-04 | |
| TSK-BE-20 | API bật/tắt nhãn Đang theo dõi + danh sách riêng | BE | FR-5.1 | S | TSK-BE-01 | |
| TSK-BE-21 | Worker vòng quét (scheduler): đọc lại nguồn công ty Đang theo dõi theo chu kỳ, so bản lưu gần nhất, tự thêm mục timeline nếu có nội dung mới | BE | FR-5.2, FR-5.3, FR-5.4 | L | TSK-BE-10, TSK-BE-11, TSK-BE-20 | Tái dùng pipeline TSK-BE-10/11; cần cấu hình chu kỳ qua biến môi trường |
| TSK-BE-22 | Ghi Nhật ký vòng quét mỗi vòng + tổng hợp mỗi 10 vòng | BE | FR-5.5 | M | TSK-BE-21, TSK-DB-05 | |
| TSK-BE-23 | API tổng hợp số liệu cho Bảng điều khiển Quản trị (phát hiện, gợi ý, tỉ lệ, thời gian quyết TB, tự đặt/hoàn tác) | BE | FR-6.1 | M | TSK-BE-15, TSK-BE-19, TSK-BE-22 | |
| TSK-BE-24 | API đổi chu kỳ vòng quét runtime (không cần restart) | BE | FR-6.2 | S | TSK-BE-21 | |
| TSK-BE-25 | Kill-switch toàn cục AI: dừng vòng quét + chặn sinh phát hiện/gợi ý/tự đặt mới, giữ dữ liệu cũ; log mỗi lần bật/tắt | BE | FR-6.3, FR-6.5 | M | TSK-BE-11, TSK-BE-14, TSK-BE-17, TSK-BE-21 | Điểm tích hợp xuyên suốt — cần 1 flag dùng chung, kiểm tra ở đầu mọi service AI |
| TSK-BE-26 | Endpoint expose trạng thái AI (on/off) cho FE hiển thị thông báo | BE | FR-6.4 | S | TSK-BE-25 | |
| TSK-BE-27 | Domain guard: chặn đổi giai đoạn / đánh Thắng-Thua / sửa giá trị tiền / xoá dữ liệu người tạo từ mọi entrypoint AI (kể cả script/API nội bộ) | BE | FR-7.1→7.4 | M | TSK-BE-03, TSK-BE-25 | Phải đặt ở service layer dùng chung, không chỉ chặn ở FE — bắt buộc để pass T-10 |
| TSK-BE-28 | Lệnh chuyển công ty giữa bản "trước"/"sau" (API hoặc CLI) | BE | FR-8.3 | S | TSK-BE-10 | |
| TSK-FE-01 | Màn hình danh sách + form CRUD Công ty | FE | FR-1.1 | M | TSK-BE-01 | |
| TSK-FE-02 | Màn hình chi tiết Công ty (hồ sơ, danh sách liên hệ, đánh dấu đầu mối chính) | FE | FR-1.2 | M | TSK-BE-02 | |
| TSK-FE-03 | Board Kanban kéo-thả 7 giai đoạn cơ hội | FE | FR-1.4, FR-1.6 | L | TSK-BE-03 | Thành phần UI phức tạp nhất của Nhóm 1 |
| TSK-FE-04 | Modal hỏi 2 dấu hiệu khi kéo sang Đủ điều kiện (bỏ qua được) + hiển thị cờ cảnh báo | FE | FR-1.7 | S | TSK-FE-03, TSK-BE-04 | |
| TSK-FE-05 | Modal hỏi lý do khi kéo sang Thua (bỏ qua được) + cờ cảnh báo | FE | FR-1.11 | S | TSK-FE-03, TSK-BE-05 | |
| TSK-FE-06 | Dòng thời gian công ty hợp nhất (hoạt động/giai đoạn/ghi chú) + form ghi hoạt động | FE | FR-1.8, FR-1.9 | M | TSK-BE-06 | |
| TSK-FE-07 | Ô Việc tiếp theo/ngày hạn trên cơ hội, cho lưu thiếu + hiển thị cờ cảnh báo | FE | FR-1.10 | S | TSK-BE-07 | |
| TSK-FE-08 | Thanh tìm kiếm + bộ lọc Công ty và bộ lọc Cơ hội | FE | FR-1.12→1.14 | M | TSK-BE-08 | |
| TSK-FE-09 | Màn hình Tổng quan (dashboard Sales) | FE | FR-1.15 | M | TSK-BE-09 | |
| TSK-FE-10 | "Vùng đọc" trong màn hình công ty: danh sách Bản lưu + Phát hiện, ký hiệu/màu 3 mức chắc chắn | FE | FR-2.7, US-13 | M | TSK-BE-11 | |
| TSK-FE-11 | Modal/drawer mở đoạn trích gốc có highlight khi bấm vào 1 Phát hiện | FE | FR-2.6 | M | TSK-FE-10 | |
| TSK-FE-12 | Màn hình hàng đợi gợi ý: card hiện tại→đề nghị + trích + mức chắc chắn + hệ quả, 3 nút hành động | FE | FR-3.2, FR-3.3 | L | TSK-BE-15 | |
| TSK-FE-13 | Dấu hiệu "đang có gợi ý chờ duyệt" trên list Cơ hội và màn hình Công ty | FE | FR-3.8 | S | TSK-BE-14 | |
| TSK-FE-14 | Toast/thông báo trong sản phẩm khi hệ thống tự đặt Việc tiếp theo (không tự tắt) | FE | FR-4.5 | S | TSK-BE-18 | |
| TSK-FE-15 | Nút Hoàn tác + hiển thị cửa sổ còn lại trong 7 ngày trên ô Việc tiếp theo do hệ thống đặt | FE | FR-4.4, FR-4.6 | S | TSK-BE-19 | |
| TSK-FE-16 | Màn hình danh sách công ty Đang theo dõi + toggle bật/tắt | FE | FR-5.1 | S | TSK-BE-20 | |
| TSK-FE-17 | Màn hình Nhật ký vòng quét (Quản trị) | FE | FR-5.5 | S | TSK-BE-22 | |
| TSK-FE-18 | Bảng điều khiển Quản trị: số liệu tổng hợp AI | FE | FR-6.1 | M | TSK-BE-23 | |
| TSK-FE-19 | UI chỉnh chu kỳ vòng quét (đơn vị, mặc định, giải thích hệ quả) | FE | FR-6.2 | S | TSK-BE-24 | |
| TSK-FE-20 | Nút tắt/mở toàn bộ AI (Quản trị) | FE | FR-6.3 | S | TSK-BE-25 | |
| TSK-FE-21 | Banner thông báo "AI đang tắt" hiển thị cho Sales khi kill-switch bật | FE | FR-6.4 | S | TSK-BE-26 | |
| TSK-FE-22 | Màn hình đăng nhập 2 vai trò (Sales/Quản trị) + điều hướng theo vai trò | FE | FR-8.6, NFR-2 | M | — | |
| TSK-DEVOPS-01 | Script/CLI nạp bộ dữ liệu ban tổ chức (idempotent, 1 lệnh) | DevOps | FR-8.1, FR-8.2, NFR-10 | M | TSK-DB-01, TSK-DB-02 | |
| TSK-DEVOPS-02 | Cấu hình biến môi trường (khoá dịch vụ ngoài, connection string, chu kỳ vòng quét) | DevOps | NFR-4 | S | — | |
| TSK-DEVOPS-03 | Production build pipeline (tắt dev server/hot reload/debug) + lệnh khởi động 1 lệnh | DevOps | NFR-5, FR-8.5 | M | Toàn bộ FE/BE | |
| TSK-DEVOPS-04 | Tích hợp log Claude Code → Grafana công ty | DevOps | NFR-7 | M | — | |
| TSK-DEVOPS-05 | Cấu hình log runtime sản phẩm xem được (stdout/file/dashboard) | DevOps | NFR-8 | S | — | |
| TSK-DEVOPS-06 | Đảm bảo CSDL persistent qua restart tiến trình | DevOps | NFR-6 | S | — | |
| TSK-QA-01 | Viết bộ test tự động T-1 (CRM tay hoạt động đủ khi tắt AI) | QA | FR-1.16 | M | Toàn bộ Nhóm 1 | |
| TSK-QA-02 | Viết test T-2, T-3 (từ chối phát hiện thiếu trích; mở đúng đoạn gốc) | QA | FR-2.5, FR-2.6 | S | TSK-BE-12, TSK-FE-11 | |
| TSK-QA-03 | Viết test T-4, T-5 (gợi ý không tự áp dụng; log duyệt/sửa/bỏ tách bạch) | QA | FR-3.4, FR-3.5, FR-3.6 | M | TSK-BE-15, TSK-BE-16 | |
| TSK-QA-04 | Viết test T-6, T-7 (tự đặt Việc tiếp theo + thông báo; Hoàn tác khôi phục đúng) | QA | FR-4.1→4.8 | M | TSK-BE-17→19 | |
| TSK-QA-05 | Viết test T-8, T-9 (vòng quét ghi timeline tự động + Nhật ký; kill-switch dừng đúng & log) | QA | FR-5.2→5.5, FR-6.3, FR-6.5 | L | TSK-BE-21, TSK-BE-22, TSK-BE-25 | |
| TSK-QA-06 | Viết test T-10 (chặn đổi giai đoạn/Thắng-Thua/sửa tiền/xoá dữ liệu từ ngoài UI) | QA | FR-7.1→7.4 | M | TSK-BE-27 | |
| TSK-QA-07 | Tích hợp toàn bộ T-1→T-10 thành 1 lệnh chạy + in kết quả rõ ràng | QA | FR-8.4, NFR-9 | S | TSK-QA-01→06 | |
| TSK-DOCS-01 | Viết hướng dẫn vận hành: khởi động, nạp dữ liệu, 2 tài khoản demo, đổi công ty "trước"→"sau" | Docs | §7 | S | TSK-DEVOPS-01, TSK-FE-22, TSK-BE-28 | |

---

## 6. Câu hỏi cần làm rõ

1. **Ranh giới "phát hiện đáng chú ý" (Nhóm 4) vs "phát hiện mới" (Nhóm 3):** Spec không định nghĩa tiêu chí cụ thể để một phát hiện được coi là "đáng chú ý" đủ để tự đặt Việc tiếp theo (FR-4.1). Nếu một phát hiện đồng thời kích hoạt cả Nhóm 3 (gợi ý chờ duyệt) và Nhóm 4 (tự đặt), Sales sẽ nhận cả thông báo tự động lẫn gợi ý về cùng một sự kiện — có chồng chéo UX không? Cần thống nhất tiêu chí phân loại và hành vi khi trùng.
2. **Số ngày hạn cụ thể theo loại tín hiệu (FR-4.3):** Spec chỉ nói định tính ("gọi vốn = sát, mở rộng/tuyển dụng = dài hơn") mà không cho số ngày cụ thể. Cần thống nhất bảng ánh xạ loại tín hiệu → số ngày hạn cụ thể trước khi code.
3. **Tiêu chí/thuật toán gán Mức chắc chắn (Chắc/Có thể/Đoán):** Không có quy tắc rõ ràng để hệ thống (LLM) tự phân loại 3 mức này. Cần định nghĩa hoặc ví dụ mẫu để đảm bảo tính nhất quán giữa các lần chạy.
4. **"Báo cáo cuối kỳ" ở Nhóm 5 chưa được đặc tả:** Mục "Người dùng cần gì" của Nhóm 5 nói "cuối kỳ báo lại tôi một lần", nhưng phần "Hệ thống phải làm gì" chỉ mô tả Nhật ký vòng quét (theo vòng + mỗi 10 vòng) dành cho Quản trị — không có báo cáo tổng kết riêng gửi cho Sales sở hữu công ty Đang theo dõi. Cần xác nhận đây có phải là tính năng thiếu hay Nhật ký vòng quét đã đủ đáp ứng.
5. **Xử lý khi 1 vòng quét chạy lâu hơn chu kỳ cấu hình (NFR-15):** Spec không nói rõ hành vi (bỏ qua vòng kế tiếp, xếp hàng, chạy song song) khi thời gian xử lý 1 vòng vượt quá chu kỳ đã đặt (đặc biệt khi chu kỳ demo chỉ 60s).
6. **Giới hạn giá trị cho phép của chu kỳ vòng quét (FR-6.2):** Không nêu min/max hợp lệ khi Quản trị chỉnh chu kỳ — cần biên để tránh đặt giá trị phi thực tế (ví dụ 0 giây hoặc quá lớn).
7. **Phạm vi multi-user Sales:** Mục 2 nói dữ liệu mẫu chỉ có 1 tài khoản Sales nên "đội không phải làm phân quyền theo người sở hữu" — cần xác nhận đây là miễn trừ tạm thời cho demo hay là giả định thiết kế lâu dài (ảnh hưởng tới việc có nên thiết kế multi-owner ngay từ đầu hay không).
8. **Định dạng ghi nhận "nguồn không đọc được" (FR-2.9):** Chưa rõ đây là một trạng thái riêng của Bản lưu, hay một loại "Phát hiện lỗi" đặc biệt — cần thống nhất để không vi phạm ràng buộc "không lưu Phát hiện thiếu câu trích" (FR-2.5).
