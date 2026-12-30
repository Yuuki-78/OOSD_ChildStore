# D05 - Hướng dẫn Cài đặt, Cấu hình & Sử dụng

## 1. Mục tiêu

Tài liệu này giúp máy mới chạy OOSD_ChildStore bằng PostgreSQL 17 native và truy cập được `/login` trong tối đa 10 phút. Không chứa mật khẩu thật, token cá nhân hoặc khóa bí mật.

## 2. Yêu cầu

- Windows 10/11.
- Java 25.
- PostgreSQL 17 native, ví dụ `D:\PostgreSQL\17`.
- Maven wrapper đi kèm kho (`mvnw.cmd`).
- Git.
- Quyền tạo database/schema trong PostgreSQL.

Kiểm tra:

```powershell
java -version
git --version
& "D:\PostgreSQL\17\bin\psql.exe" --version
```

## 3. Clone và mở kho

```powershell
git clone <repository-url> OOSD_ChildStore
cd OOSD_ChildStore
```

Nếu đã có kho cục bộ:

```powershell
cd D:\SD-OOSD\OOSD_ChildStore
```

## 4. Tạo database và role local

Mở pgAdmin hoặc `psql` bằng superuser PostgreSQL. Thay `<local-db-password>` bằng mật khẩu local do bạn tự đặt.

```sql
CREATE ROLE childstore LOGIN PASSWORD '<local-db-password>';
CREATE DATABASE childstore OWNER childstore;
```

Nếu role/database đã tồn tại, bỏ qua bước tạo tương ứng.

Tạo schema:

```powershell
& "D:\PostgreSQL\17\bin\psql.exe" `
  -h localhost -p 5432 -U childstore -d childstore `
  -c "CREATE SCHEMA IF NOT EXISTS childstore;"
```

`psql` sẽ hỏi password của user `childstore`.

## 5. Tạo `.env` local

Tạo file `.env` tại thư mục gốc kho. Không commit file này.

```properties
DB_URL=jdbc:postgresql://localhost:5432/childstore?currentSchema=childstore
DB_USERNAME=childstore
DB_PASSWORD=<local-db-password>
CHILDSTORE_SEED_MANAGER_PASSWORD=<manager-password>
CHILDSTORE_SEED_STAFF_PASSWORD=<staff-password>
SERVER_PORT=8080
```

Quy tắc:

- `<local-db-password>`: password role `childstore`.
- `<manager-password>`: password tài khoản demo `manager`; tự đặt mạnh.
- `<staff-password>`: password tài khoản demo `staff`; tự đặt mạnh.
- Không đưa password thật vào Git, chat, báo cáo hoặc tài liệu.
- Sau khi seed tài khoản lần đầu, có thể xóa hai biến seed password khỏi `.env`; tài khoản đã lưu trong database vẫn còn.

## 6. Khởi động ứng dụng

```powershell
.\mvnw.cmd spring-boot:run
```

Lần đầu Maven tải dependency và Hibernate tạo/cập nhật bảng. Khi console hiện `Started ChildStoreApplication`, truy cập:

```text
http://localhost:8080/login
```

Ứng dụng:

- Tạo/cập nhật schema `childstore`.
- Bổ sung 18 sản phẩm mẫu còn thiếu.
- Tạo tài khoản `manager`/`staff` nếu biến seed password được cấu hình và username chưa tồn tại.
- Không ghi đè tài khoản đã tồn tại.

## 7. Tài khoản demo

| Username | Role | Cách cấu hình password |
|---|---|---|
| `manager` | `MANAGER` | `CHILDSTORE_SEED_MANAGER_PASSWORD` |
| `staff` | `STAFF` | `CHILDSTORE_SEED_STAFF_PASSWORD` |

Password thật không được ghi trong tài liệu này. Người triển khai tự đặt password trong `.env`.

## 8. Hướng dẫn sử dụng

### 8.1 Đăng nhập

1. Mở `/login`.
2. Nhập username `staff` hoặc `manager`.
3. Nhập password tương ứng trong `.env`.
4. Đăng nhập thành công chuyển về trang chủ.

### 8.2 Nhân viên bán hàng

- Xem/tìm/lọc catalog.
- Xem tồn kho.
- Mở giỏ POS.
- Thêm/cập nhật/xóa dòng giỏ.
- Thanh toán mô phỏng CASH hoặc CARD_TRANSFER.
- Xem đơn hàng do chính nhân viên tạo.

### 8.3 Quản lý cửa hàng

- Tất cả chức năng nhân viên.
- Thêm/sửa/ngừng/kích hoạt lại sản phẩm.
- Nhập thêm hàng.
- Xem lịch sử nhập kho.
- Xem cảnh báo tồn kho.
- Xem toàn bộ đơn hàng.

### 8.4 Đăng xuất

Nhấn `Đăng xuất` ở menu tài khoản. Logout dùng POST + CSRF và hủy session.

## 9. Chạy kiểm thử native PostgreSQL

Tạo database test `childstore_it` và schema `childstore`:

```sql
CREATE DATABASE childstore_it OWNER childstore;
```

```powershell
& "D:\PostgreSQL\17\bin\psql.exe" `
  -h localhost -p 5432 -U childstore -d childstore_it `
  -c "CREATE SCHEMA IF NOT EXISTS childstore;"
```

Chạy:

```powershell
.\mvnw.cmd -B verify
```

Profile native PostgreSQL mặc định dùng:

```text
jdbc:postgresql://localhost:5432/childstore_it?currentSchema=childstore
```

Nếu cần chạy H2 cục bộ:

```powershell
.\mvnw.cmd -B -Ph2-test verify
```

## 9.1. Chạy Selenium E2E

Selenium 4 dùng Chrome thật, app random port và PostgreSQL native `childstore_it`.

```powershell
.\mvnw.cmd -B test "-Dtest=SeleniumEndToEndTest,SeleniumFunctionCoverageTest"
```

Lệnh trên chạy Chrome headless, không hiện cửa sổ. Để xem Chrome thao tác trực tiếp:

```powershell
.\mvnw.cmd -B test "-Dtest=SeleniumEndToEndTest,SeleniumFunctionCoverageTest" "-Dselenium.headless=false" "-Dselenium.step.delay=700"
```

Selenium Manager tự tìm/tải ChromeDriver phù hợp. Nếu máy offline, ChromeDriver tương thích phải có trong Selenium Manager cache hoặc PATH.

Suite hiện có 15 test:

- Login sai → thông báo chung, login staff đúng → logout.
- Staff tìm `ASM-001`, thêm giỏ, checkout CASH và xem hóa đơn `COMPLETED`.
- Manager tạo sản phẩm mới bằng UI và nhập thêm tồn kho.
- Catalog filter/detail.
- Cart update/remove.
- Staff order history/inventory.
- Manager import history/alerts.
- Manager edit/discontinue/reactivate.
- Staff forbidden manager route / manager product management.
- CARD_TRANSFER checkout.
- Failed payment keeps cart.

Selenium không thay thế concurrent/deadlock/p95/persistence test; các test đó vẫn chạy bằng JUnit trên PostgreSQL native.

## 10. Xử lý lỗi

### Không kết nối database

- PostgreSQL 17 đang chạy.
- `DB_URL` đúng `currentSchema=childstore`.
- `DB_USERNAME/DB_PASSWORD` đúng.
- Database/schema đã tồn tại.

### Không tạo tài khoản demo

- `CHILDSTORE_SEED_MANAGER_PASSWORD`/`STAFF` có giá trị.
- Username chưa tồn tại.
- Nếu username đã tồn tại, initializer không ghi đè password.

### Port 8080 đang bận

Đổi `SERVER_PORT` trong `.env`, ví dụ `SERVER_PORT=18080`, rồi truy cập `/login` trên port mới.

### Không truy cập `/login`

- Console không có `Started ChildStoreApplication`.
- Xem lỗi JDBC/hibernate trong console.
- Kiểm tra PostgreSQL và schema.
- Kiểm tra firewall/port.

## 11. Reset local

Không reset database production. Với database local test:

```sql
DROP DATABASE IF EXISTS childstore WITH (FORCE);
CREATE DATABASE childstore OWNER childstore;
```

Sau đó tạo schema và chạy lại ứng dụng.
