# Báo Cáo Tổng Kết OOSD_ChildStore

## 1. Tổng quan

Dự án là ứng dụng POS web cho cửa hàng đồ chơi trẻ em, sử dụng Java 25, Spring Boot 4.1.1, Salespoint Framework 11.0.0, Thymeleaf, PostgreSQL 17, H2 profile và Selenium 4 Chrome E2E.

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

