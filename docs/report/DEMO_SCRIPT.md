# Kịch Bản Demo Hệ Thống

## Chuẩn bị

1. Khởi chạy PostgreSQL 17 và database `childstore`.
2. Tạo schema `childstore`.
3. Cấu hình `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
4. Chạy `.\mvnw.cmd spring-boot:run`.

## Kịch bản 7 bước bắt buộc

1. Đăng nhập bằng tài khoản `staff`.
2. Mở danh mục `/catalog`.
3. Tìm/lọc sản phẩm theo tên hoặc thuộc tính EX-04.
4. Thêm sản phẩm vào `/pos/cart`.
5. Cập nhật số lượng và xem tổng tiền được tính lại tại máy chủ.
6. Chọn thanh toán tiền mặt hoặc thẻ mô phỏng.
7. Xác nhận checkout; hệ thống kiểm tra tồn kho, lưu đơn và trừ tồn khi thành công.

## Kịch bản mở rộng và lỗi

- Chọn một sản phẩm chạm ngưỡng tồn để thấy cảnh báo EX-03.
- Quản lý nhập thêm hàng và xác nhận cảnh báo biến mất.
- Tick `Giả lập thanh toán thất bại`, checkout, xác nhận đơn bị CANCELED và tồn kho không đổi.
- Đăng nhập staff khác hoặc truy cập trực tiếp `/orders/{id}` để xác nhận chặn xem chéo.
