# Hệ Thống Quản Lý Cửa Hàng Đồ Chơi Trẻ Em (OOSD_ChildStore)

> Ứng dụng web quản lý bán hàng tại quầy (POS nội bộ) cho cửa hàng đồ chơi trẻ em, được phát triển theo quy trình hướng đối tượng trên nền **Java**, **Spring Boot** và **Salespoint Framework**.

## 1. Khai báo đề tài học phần

| Thông tin | Chi tiết |
| :--- | :--- |
| **Học phần** | Phát triển phần mềm hướng đối tượng |
| **Hình thức** | Đồ án nhóm (02 sinh viên) |
| **Mã đề tài** | **Đề tài số 16** (theo Mục 19 đề bài) |
| **Tên đề tài** | **Quản lý cửa hàng đồ chơi trẻ em** |
| **Nhóm sản phẩm chính** | Đồ chơi lắp ráp, búp bê, trò chơi giáo dục |
| **Đặc thù nghiệp vụ** | Độ tuổi phù hợp (ví dụ `6–12 tuổi`, `12+ tuổi`), thương hiệu, nhóm đồ chơi, cảnh báo an toàn |
| **Chức năng mở rộng đã chọn (02/02)** | **EX-03** (Cảnh báo sản phẩm sắp hết hàng) & **EX-04** (Lọc sản phẩm theo thuộc tính đặc thù của đồ chơi) |
| **Công nghệ chính** | Java 25, Spring Boot 4.1.1, Salespoint Framework 11.0.0, Maven, Spring MVC + Thymeleaf, PostgreSQL, Selenium 4 |
| **Đơn vị tiền tệ** | Việt Nam Đồng (`VND`) |

## 2. Thông tin nhóm thực hiện

Phân công nhiệm vụ cho nhóm 02 sinh viên:

| STT | Họ và tên | MSSV | Vai trò / Công việc chính |
| :---: | :--- | :--- | :--- |
| 1 | **Nhi** | `Chưa cung cấp` | Tồn kho, nhập hàng & lịch sử nhập kho, cảnh báo `EX-03`, quản lý danh mục, bộ lọc `EX-04` và kiểm thử liên quan. |
| 2 | **Châu** | `Chưa cung cấp` | Tài khoản & phân quyền, giao diện, giỏ hàng, đơn hàng, thanh toán mô phỏng, kiểm thử tích hợp và báo cáo. |


## 3. Bối cảnh và mục tiêu hệ thống

Cửa hàng **OOSD_ChildStore** kinh doanh ba nhóm sản phẩm chính: **đồ chơi lắp ráp**, **búp bê** và **trò chơi giáo dục**. Việc ghi chép sổ sách hoặc quản lý rời rạc dễ dẫn đến sai lệch tồn kho, nhầm giá bán, khó tư vấn đồ chơi đúng độ tuổi an toàn và khó tra cứu lại hóa đơn cũ.

Ứng dụng hướng tới các mục tiêu chính:

1. Giúp **Nhân viên bán hàng** nhanh chóng tìm/lọc đồ chơi theo tên, mã SKU, độ tuổi phù hợp, nhóm đồ chơi và thương hiệu; lập giỏ hàng; tính tiền chính xác tại máy chủ; chốt đơn bằng thanh toán mô phỏng và tra cứu lại các đơn hàng do chính mình lập.
2. Giúp **Quản lý cửa hàng** thêm/sửa/ngừng kinh doanh sản phẩm (không làm mất lịch sử hóa đơn cũ), ghi nhận phiếu nhập thêm hàng, theo dõi cảnh báo hàng sắp hết hoặc hết hàng (`EX-03`), xem toàn bộ đơn hàng và hỗ trợ bán tại quầy khi cần.
3. Đáp ứng trọn vẹn yêu cầu học phần: đặc tả yêu cầu chuẩn **IEEE Std 830-1998** (`D01`), mô hình hóa UML bằng PlantUML (`D02`), thiết kế hướng đối tượng tận dụng **Salespoint Framework**, kiểm thử các quy tắc nghiệp vụ cốt lõi (`D04`) và tài liệu hướng dẫn triển khai (`D05`, `D06`).

## 4. Tóm tắt phạm vi chức năng

### 4.1. Chức năng bắt buộc (`FR-01` – `FR-12`)

| Nhóm | Mã | Chức năng |
| :--- | :--- | :--- |
| Tài khoản & Phân quyền | `FR-01`, `FR-02` | Đăng nhập/đăng xuất; kiểm soát quyền phía máy chủ cho **Quản lý cửa hàng** và **Nhân viên bán hàng**. |
| Danh mục đồ chơi | `FR-03`, `FR-04` | Xem & tìm theo tên/mã SKU; thêm, cập nhật và ngừng kinh doanh sản phẩm (xóa mềm, giữ nguyên đơn cũ). |
| Tồn kho & Nhập hàng | `FR-05`, `FR-06` | Xem số lượng tồn kho hiện tại; ghi nhận nhập thêm hàng và lưu lịch sử phiếu nhập kho. |
| Giỏ hàng & Bán hàng | `FR-07` – `FR-12` | Lập/cập nhật giỏ hàng, tính tiền `VND` tại máy chủ, thanh toán mô phỏng (Tiền mặt & Thẻ/Chuyển khoản mô phỏng), lưu hóa đơn giữ nguyên đơn giá lúc bán, trừ tồn kho nhất quán và tra cứu lịch sử đơn theo vai trò. |

### 4.2. Chức năng mở rộng đã chọn (02/02 theo Mục 12.2)

- **`EX-04` — Lọc sản phẩm theo thuộc tính đặc thù đồ chơi:** Lọc kết hợp theo độ tuổi phù hợp (tuổi cụ thể hoặc khoảng tuổi, hỗ trợ dạng `12+`), nhóm đồ chơi, thương hiệu và từ khóa tên/mã SKU.
- **`EX-03` — Cảnh báo sản phẩm sắp hết hàng:** Cảnh báo riêng cho sản phẩm đang kinh doanh khi tồn kho giảm về mức bằng hoặc dưới ngưỡng riêng của từng sản phẩm (mặc định `5`).

### 4.3. Thành phần Salespoint Framework sử dụng

| Mô-đun Salespoint | Mục đích sử dụng trong dự án |
| :--- | :--- |
| **Catalog** | Quản lý và truy vấn danh mục sản phẩm đồ chơi. |
| **Inventory** | Theo dõi và cập nhật tồn kho duy nhất trên từng sản phẩm. |
| **Orders** | Quản lý giỏ hàng, vòng đời đơn hàng, dòng hàng giữ giá bán và thanh toán mô phỏng. |
| **User Accounts** | Quản lý tài khoản nhân sự, mật khẩu bảo vệ an toàn và phân quyền vai trò. |

## 5. Cấu trúc thư mục tài liệu

```text
OOSD_ChildStore/
├── README.md                                       # Khai báo Đề tài số 16 và tổng quan dự án
└── docs/
    ├── req_base/
    │   └── do_an_quan_ly_ban_hang_salespoint.md    # Đề bài gốc của học phần
    ├── requirement/                                # Bộ tài liệu yêu cầu (D01)
    │   ├── README.md                               # Mục lục bộ tài liệu D01 & quy ước mã
    │   └── SRS.md                                  # Đặc tả Yêu cầu Phần mềm chuẩn IEEE Std 830-1998 (có nhúng Sơ đồ Use Case, Lớp phân tích, Trạng thái)
    ├── architechture/                              # Tài liệu kiến trúc chi tiết (sẽ bổ sung khi triển khai)
    ├── design/                                     # Tài liệu thiết kế phần mềm (SDD — D02 / D06)
    │   └── SDD.md                                  # Kiến trúc, Dữ liệu, Strategy & Facade, API MVC, ADR
    └── uml/                                        # Hồ sơ sơ đồ PlantUML (D02)
        ├── usecase/
        │   ├── usecase_diagram.puml                # Nguồn PlantUML sơ đồ Use Case (UML 2.5)
        │   └── usecase_diagram.png                 # Ảnh PNG (Hình 1 trong SRS.md & SDD.md)
        ├── class/
        │   ├── analysis_class_diagram.puml         # Sơ đồ lớp phân tích mức SRS
        │   ├── analysis_class_diagram.png          # Ảnh PNG (Hình 2 trong SRS.md)
        │   ├── design_class_diagram.puml           # Sơ đồ lớp thiết kế (Strategy + Facade + Salespoint)
        │   └── design_class_diagram.png            # Ảnh PNG (Hình 4 trong SDD.md)
        ├── state/
        │   ├── order_state_diagram.puml            # Sơ đồ trạng thái đơn hàng
        │   └── order_state_diagram.png             # Ảnh PNG (Hình 3 trong SRS.md & Hình 7 trong SDD.md)
        ├── architechture/
        │   ├── subsystem_diagram.puml              # Sơ đồ phân hệ kiến trúc 4 tầng
        │   └── subsystem_diagram.png               # Ảnh PNG (Hình 2 trong SDD.md)
        ├── erd/
        │   └── erd_diagram.puml                    # Sơ đồ ERD PostgreSQL theo mapping Salespoint
        └── sequence/
            ├── seq_sales_checkout.puml             # Sơ đồ tuần tự luồng bán hàng & thanh toán mô phỏng
            ├── seq_sales_checkout.png              # Ảnh PNG (Hình 5 trong SDD.md)
            ├── seq_stock_import.puml               # Sơ đồ tuần tự luồng nhập thêm hàng & cảnh báo EX-03
            └── seq_stock_import.png                # Ảnh PNG (Hình 6 trong SDD.md)
```

Truy cập nhanh bộ tài liệu yêu cầu (**D01**), thiết kế (**SDD — D02 / D06**) & toàn bộ sơ đồ UML:
- **[Đặc tả Yêu cầu Phần mềm — SRS chuẩn IEEE Std 830-1998](docs/requirement/SRS.md)** | [Mục lục D01](docs/requirement/README.md)
- **[Tài liệu Thiết kế Phần mềm — SDD (Strategy, Facade, PostgreSQL)](docs/design/SDD.md)**
- **Phân tích (mức SRS):** [Use Case](docs/uml/usecase/usecase_diagram.png) · [Analysis Class](docs/uml/class/analysis_class_diagram.png) · [Order State](docs/uml/state/order_state_diagram.png)
- **Thiết kế (mức Design):** [Subsystem](docs/uml/architechture/subsystem_diagram.png) · [Design Class](docs/uml/class/design_class_diagram.png) · [ERD source](docs/uml/erd/erd_diagram.puml) · [Seq Bán hàng](docs/uml/sequence/seq_sales_checkout.png) · [Seq Nhập kho](docs/uml/sequence/seq_stock_import.png)

## 6. Chạy ứng dụng

Yêu cầu JDK 25 và PostgreSQL 17 đang chạy tại `localhost:5432`, với database `childstore` và tài khoản `childstore`. PostgreSQL có thể cài trực tiếp trên Windows; **Docker không bắt buộc**. Maven Wrapper sẽ tự tải Maven khi chạy lần đầu.

Ứng dụng dùng schema PostgreSQL `childstore`. Với database mới/rỗng, trước hết tạo database `childstore` nếu chưa có, sau đó chạy SQL bootstrap/migration một lần:

```powershell
psql -h localhost -p 5432 -U childstore -d childstore -v ON_ERROR_STOP=1 -f src/main/resources/db/migrate-childstore-to-salespoint.sql
```

SQL này tạo schema `childstore` nếu chưa có, rồi tạo 8 bảng chính của ứng dụng: `product`, `user_account`, `user_account_roles`, `unique_inventory_item`, `stock_import_record`, `orders`, `order_line` và `orders_order_lines`. SQL không tạo database PostgreSQL, không chèn dữ liệu mẫu và không tạo toàn bộ bảng nội bộ của Salespoint Framework.

Sau khi chạy SQL, chạy ứng dụng:

```powershell
.\mvnw.cmd spring-boot:run
```

Với database mới/rỗng, Hibernate sẽ dùng `ddl-auto=update` để tạo các bảng nội bộ Salespoint Framework còn thiếu. Với database cũ, Hibernate cũng cập nhật mapping `product` legacy và tạo các bảng framework còn thiếu.

Nếu database cũ có dữ liệu, sao lưu trước rồi chạy SQL migration một lần:

```powershell
psql -h localhost -p 5432 -U childstore -d childstore -v ON_ERROR_STOP=1 -f src/main/resources/db/migrate-childstore-to-salespoint.sql
```

SQL giữ nguyên các dòng trong bảng Salespoint `product`, nhưng chỉ xóa các bảng mapping cũ khi chúng rỗng. Nếu phát hiện dữ liệu trong bảng cũ sẽ bị thay thế, SQL dừng mà không xóa. Sau đó chạy lại:

```powershell
.\mvnw.cmd spring-boot:run
```

Nếu chưa cài `psql`, có thể chạy file SQL bằng pgAdmin. Nếu không muốn chạy SQL bootstrap/migration, vẫn có thể tạo schema thủ công rồi để Hibernate tạo bảng:

```powershell
psql -h localhost -p 5432 -U childstore -d childstore -v ON_ERROR_STOP=1 -c "CREATE SCHEMA IF NOT EXISTS childstore AUTHORIZATION childstore;"
```

```powershell
.\mvnw.cmd spring-boot:run
```

Mở `http://localhost:8080`; trang khởi đầu hiện công khai, các tuyến ứng dụng khác yêu cầu đăng nhập. Kết nối database đọc từ biến môi trường hoặc file `.env` cục bộ; `DB_URL` cần giữ `currentSchema=childstore`.

`CatalogInventoryDataInitializer` chỉ bổ sung sản phẩm/tồn kho mẫu còn thiếu, không đặt lại dữ liệu đã có. Đặt `CHILDSTORE_SEED_MANAGER_PASSWORD` trong `.env` để tạo tài khoản quản lý phát triển `manager` khi tài khoản chưa tồn tại. Xóa biến này sau khi khởi tạo nếu không muốn tạo lại; tài khoản đã lưu trong database vẫn tồn tại cho đến khi bị xóa riêng. Không commit `.env` hoặc mật khẩu thật.

### 6.1. Chạy kiểm thử

Profile Maven mặc định là PostgreSQL native `childstore_it`; database test phải tồn tại và user `childstore` phải có quyền owner/CONNECT/CREATE.

```powershell
.\mvnw.cmd -B verify
```

Lệnh này chạy toàn bộ unit/integration/Selenium và tạo `target/site/jacoco/index.html`. Full verify hiện tại: 142 tests, 0 failure, 0 error, 0 skipped.

Nếu chỉ muốn H2 local:

```powershell
.\mvnw.cmd -B -Ph2-test verify
```

### 6.2. Chạy Selenium E2E

Selenium 4 chạy Chrome thật trên random port, tạo account STAFF/MANAGER test riêng, và kiểm thử 15 test:

- Login sai → thông báo chung.
- Staff login/logout.
- Staff tìm `ASM-001`, thêm giỏ, checkout CASH, xem hóa đơn `COMPLETED`.
- Manager tạo sản phẩm mới bằng UI và nhập thêm tồn kho.
- Catalog filter/detail.
- Cart update/remove.
- Staff order history/inventory.
- Manager import history/alerts.
- Manager edit/discontinue/reactivate.
- Staff forbidden manager route / manager product management.
- CARD_TRANSFER checkout.
- Failed payment keeps cart.

```powershell
.\mvnw.cmd -B test "-Dtest=SeleniumEndToEndTest,SeleniumFunctionCoverageTest"
```

Lệnh trên chạy Chrome headless, không hiện cửa sổ. Để xem Chrome thao tác trực tiếp:

```powershell
.\mvnw.cmd -B test "-Dtest=SeleniumEndToEndTest,SeleniumFunctionCoverageTest" "-Dselenium.headless=false" "-Dselenium.step.delay=700"
```

Yêu cầu Chrome/Chromium hiện đại. Selenium Manager tự tìm/tải ChromeDriver phù hợp; nếu môi trường offline, đặt ChromeDriver tương thích trong Selenium Manager cache hoặc PATH.

Selenium kiểm thử UI/E2E. Concurrency/deadlock/p95/persistence vẫn dùng JUnit integration test trên PostgreSQL native.

## 7. Tài liệu tham khảo

1. Đề bài đồ án học phần: [do_an_quan_ly_ban_hang_salespoint.md](docs/req_base/do_an_quan_ly_ban_hang_salespoint.md).
2. IEEE Std 830-1998, ISO/IEC/IEEE 29148:2018 và ISO/IEC 25010.
3. Bernd Bruegge và Allen H. Dutoit, *Object-Oriented Software Engineering Using UML, Patterns, and Java*, Third Edition.
4. TU Dresden — Software Technology Group, [Salespoint Framework Reference](https://st.inf.tu-dresden.de/SalesPoint/salespoint-reference.html).
