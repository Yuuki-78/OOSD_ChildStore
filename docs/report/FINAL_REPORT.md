# Báo Cáo Tổng Kết OOSD_ChildStore

## 1. Tổng quan

Dự án là ứng dụng POS web cho cửa hàng đồ chơi trẻ em, sử dụng Java 25, Spring Boot 4.1.1, Salespoint Framework 11.0.0, Thymeleaf, PostgreSQL 17, H2 profile và Selenium 4 Chrome E2E.

### 1.1. Thành viên thực hiện & Phân công

Bảng phân công cụ thể công việc giữa hai thành viên trong nhóm (chi tiết từng hạng mục xem tại [bảng minh chứng làm việc nhóm](../submission/D07_GitEvidence.md)):

| STT | Họ và tên | MSSV | Công việc đảm nhận |
| :---: | :--- | :---: | :--- |
| 1 | **Nguyễn Yến Nhi** | `4651050189` | Thiết lập kho Git, nhánh làm việc và quy ước commit; khởi tạo dự án Maven, Spring Boot tích hợp Salespoint Framework và cấu hình PostgreSQL; xây dựng mô hình, quản trị sản phẩm (thêm, sửa, ngừng bán/mở bán lại dạng xóa mềm), xem danh mục, chi tiết, tìm kiếm theo tên/mã và lọc theo nhóm đồ chơi, thương hiệu, độ tuổi; xây dựng tra cứu tồn kho, khóa đồng thời chống bán âm kho, nhập thêm hàng, lịch sử phiếu nhập bất biến, dữ liệu mẫu cửa hàng và cảnh báo hàng sắp hết/hết hàng; viết kiểm thử cho danh mục, bộ lọc, tồn kho, nhập kho, cảnh báo, kiểm thử đồng thời chống bán vượt tồn/chống khóa chéo, kiểm thử hiệu năng và độ bền vững dữ liệu; cấu hình chạy kiểm thử một lệnh kèm đo độ phủ mã nguồn và lập báo cáo kiểm thử; đồng bộ 08 sơ đồ UML (PlantUML) với mã nguồn thực tế và biên soạn hướng dẫn cài đặt, cấu hình, sử dụng hệ thống. |
| 2 | **Võ Trần Trang Châu** | `4651050023` | Xây dựng khung giao diện tiếng Việt trên Thymeleaf, tiện ích định dạng tiền tệ/thời gian, bộ trang báo lỗi và cơ chế xử lý ngoại lệ tập trung; cấu hình xác thực đăng nhập/đăng xuất, phân quyền 3 lớp (Quản lý cửa hàng và Nhân viên bán hàng), bảo vệ chống giả mạo yêu cầu, chống cố định phiên và khởi tạo tài khoản mẫu; cài đặt thanh toán mô phỏng tiền mặt và thẻ/chuyển khoản theo mẫu Strategy; xây dựng giỏ hàng phiên làm việc, tính tổng tiền tại máy chủ và điều phối giao dịch chốt đơn nguyên tử theo mẫu Facade; xây dựng tra cứu danh sách/chi tiết đơn hàng có phân trang, giữ nguyên đơn giá lúc bán và kiểm soát quyền sở hữu; viết kiểm thử cho xử lý lỗi, bảo mật, thanh toán, giỏ hàng, chốt đơn, lịch sử đơn hàng, kiểm thử tích hợp end-to-end 9 bước, các bất biến nghiệp vụ và ma trận phân quyền trên toàn bộ đường dẫn; đồng bộ thông tin nhóm, biên soạn báo cáo tổng kết kèm kịch bản trình diễn 7 bước, rà soát bảo mật kho Git, xuất hồ sơ báo cáo và tổng hợp minh chứng làm việc nhóm. |

## 2. Kiến trúc và trách nhiệm

- Catalog và Inventory quản lý sản phẩm/tồn kho.
- Sales xử lý giỏ hàng, thanh toán Strategy và checkout Facade.
- Order lưu hóa đơn và dòng hàng giữ snapshot giá.
- Security kiểm soát URL, method security và ownership.
- Exception handler trả 400/403/404/409/500 bằng trang tiếng Việt.

## 3. 15 câu hỏi trọng tâm khi bảo vệ

| STT | Câu hỏi trọng tâm | Câu trả lời grounded vào mã nguồn |
|---:|---|---|
| 1 | Vì sao dùng Salespoint? | Dùng `Catalog`, `UniqueInventory`, `Order`, `OrderManagement`, `UserAccountManagement` trong các service/repository. |
| 2 | Luồng checkout hoạt động thế nào? | `SalesCheckoutFacade.checkout()` khóa tồn, tạo `Order`, thanh toán, trừ tồn và hoàn tất trong transaction. |
| 3 | Giá đơn hàng được giữ thế nào? | `OrderLine` của Salespoint lưu tên/giá tại thời điểm tạo dòng hóa đơn. |
| 4 | Sao không tin tổng tiền client? | `CheckoutRequest` không có `totalVnd`; `buildCartSummary()` tính lại giá từ `ToyCatalogRepository`. |
| 5 | Tại sao dùng Strategy? | `SimulatedPaymentStrategy` với `CashPaymentStrategy` và `CardTransferPaymentStrategy` hỗ trợ OCP. |
| 6 | Số lượng giỏ không hợp lệ xử lý ra sao? | `InvalidCartQuantityException` ném khi quantity <= 0 hoặc binding nhận số thập phân. |
| 7 | Sản phẩm ngừng kinh doanh xử lý thế nào? | `ProductDiscontinuedException` chặn thêm giỏ hoặc checkout. |
| 8 | Thiếu tồn kho xử lý thế nào? | `InventoryService.lockAndCheckStock()` ném `InsufficientStockException` HTTP 409. |
| 9 | Thanh toán thất bại có trừ tồn không? | Không; `checkout()` gọi cancel order, giữ cart và không giảm inventory. |
| 10 | Phân quyền ở đâu? | `SecurityConfig` chặn URL; `@EnableMethodSecurity` bảo vệ service/controller. |
| 11 | Ownership đơn hàng hoạt động ra sao? | `OrderQueryService.findOrderDetailForUser()` chặn staff xem đơn không thuộc mình. |
| 12 | Mật khẩu lưu thế nào? | Salespoint `UserAccountManagement` tạo tài khoản qua `Password.UnencryptedPassword`; mật khẩu được framework băm BCrypt. |
| 13 | CSRF có được bật không? | Spring Security CSRF mặc định bật; form POST dùng `_csrf`, logout nằm trong POST form. |
| 14 | Lỗi hệ thống được che giấu thế nào? | `GlobalExceptionHandler` trả `error/500` và chỉ log server-side, không trả secret/stack trace cho client. |
| 15 | Kiểm thử bao phủ những gì? | Có unit/MVC/integration/concurrency/p95/persistence và 15 Selenium Chrome E2E cho login, staff sales cycle, catalog/cart/order/inventory/product/import/alerts/security/payment. Full verify: 142 tests PASS. |

## 4. Hạn chế còn lại

- Chưa có tài khoản staff/manager nếu không cấu hình biến seed.
- Kịch bản checkout thực tế cần tài khoản Salespoint tồn tại trong PostgreSQL.
- Bộ PDF D01/D02/D06 có thể được xuất thêm từ Markdown và PlantUML.

