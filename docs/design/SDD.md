# ChildStore — Tài liệu Thiết kế Phần mềm (SDD)

**Đề tài 16 · Quản lý cửa hàng đồ chơi trẻ em · `OOSD_ChildStore`**

| Thuộc tính | Chi tiết |
| :--- | :--- |
| **Dự án / Đề tài** | `OOSD_ChildStore` — Đề tài 16: Quản lý cửa hàng đồ chơi trẻ em (*Đồ chơi lắp ráp, búp bê, trò chơi giáo dục*) |
| **Phiên bản tài liệu** | `1.1` — Thiết kế mục tiêu (*Target Design*) cho giai đoạn cài đặt `D03` (đồng bộ với `SRS.md` phiên bản `1.5` và 08 sơ đồ PlantUML) |
| **Trạng thái mã nguồn** | Đã khởi tạo project Maven và Spring Boot; các phân hệ nghiệp vụ còn chờ triển khai |
| **Ngăn xếp công nghệ** | Java 25 · Spring Boot 4.1.1 · Salespoint Framework 11.0.0 · Maven · Spring MVC + Thymeleaf · PostgreSQL (Docker Compose) · JUnit 5 |
| **Ngày lập** | `23/12/2026` |
| **Tài liệu đầu vào** | [SRS.md](../requirement/SRS.md) (`D01`) · [Đề bài gốc](../req_base/do_an_quan_ly_ban_hang_salespoint.md) · Bộ 08 sơ đồ PlantUML trong `docs/uml/` (`D02`) |

**Mục lục nhanh:** [1. Giới thiệu](#1-introduction) · [2. Tổng quan & Kiến trúc](#2-architecture) · [3. Thiết kế Dữ liệu](#3-data-design) · [4. Thiết kế Chi tiết](#4-detailed-design) ([4.2. Mẫu thiết kế](#42-design-patterns)) · [5. Giao tiếp & Giao diện](#5-interface-api) · [6. Phi chức năng & Dùng chung](#6-nfr-cross-cutting) · [7. Quyết định & Ràng buộc](#7-decisions-constraints)

---

<a id="1-introduction"></a>

## 1. Giới thiệu (Introduction)

### 1.1. Mục đích (Purpose)

Tài liệu **Software Design Document (SDD)** chuyển hóa toàn bộ yêu cầu nghiệp vụ, quy tắc vận hành và chỉ tiêu chất lượng đã chốt trong [SRS.md](../requirement/SRS.md) (`D01`) thành bản thiết kế kỹ thuật thống nhất phục vụ giai đoạn cài đặt (`D03`), kiểm thử (`D04`), hướng dẫn triển khai (`D05`) và báo cáo tổng kết/bảo vệ đồ án (`D06`). Cụ thể, tài liệu làm rõ:

- Kiến trúc phân tầng, ranh giới phân hệ, góc nhìn triển khai và cơ chế tái sử dụng **Salespoint Framework**.
- Thiết kế cơ sở dữ liệu quan hệ **PostgreSQL** (06 bảng bền vững), chỉ mục và lược đồ trạng thái phiên `HttpSession`.
- Cấu trúc hướng đối tượng, các mẫu thiết kế (**Strategy**, **Facade**, cùng nhóm mẫu kiến trúc/dữ liệu **Repository**, **DTO / Value Object & Immutable Snapshot**, **Domain Events / Observer**, **Layered MVC / PRG** tại [Mục 4.2](#42-design-patterns)), luồng tương tác tuần tự và vòng đời trạng thái.
- Đặc tả tường minh **Interface – Hook – Slot** xuyên suốt cả tầng Backend (OOP / Spring Boot / Salespoint) lẫn tầng Frontend (Thymeleaf + Spring Security Extras + Bootstrap 5).
- Hợp đồng tuyến HTTP MVC, bảo mật, xử lý lỗi, ghi log và các quyết định kiến trúc (`ADR-01`..`ADR-08`).

**Đối tượng sử dụng:** Nhóm phát triển (`<Sinh viên A>`, `<Sinh viên B>`, `<Sinh viên C>`), thành viên kiểm thử/review chéo và giảng viên hướng dẫn/đánh giá học phần.

### 1.2. Phạm vi (Scope)

**Trong phạm vi phiên bản `1.0`:**

- **Tài khoản và phân quyền (`FR-01`, `FR-02`, `BR-09`):** Đăng nhập/đăng xuất bằng tài khoản nội bộ được cấp sẵn; kiểm soát quyền phía máy chủ bằng Spring Security và kiểm tra quyền sở hữu đơn hàng cho 02 vai trò **Quản lý cửa hàng** (`ROLE_MANAGER`) và **Nhân viên bán hàng** (`ROLE_STAFF`).
- **Danh mục đồ chơi & bộ lọc đặc thù (`FR-03`, `FR-04`, `EX-04`, `BR-11`, `BR-12`):** Xem, tìm kiếm không phân biệt hoa/thường theo tên/mã SKU; lọc kết hợp `AND` theo nhóm đồ chơi (*Đồ chơi lắp ráp, Búp bê, Trò chơi giáo dục*), thương hiệu và độ tuổi phù hợp (`minAge` – `maxAge`, hỗ trợ `12+`); thêm/sửa và **xóa mềm** (`ACTIVE` ↔ `DISCONTINUED`), cấm xóa vật lý sản phẩm đã phát sinh giao dịch.
- **Tồn kho, nhập hàng & cảnh báo (`FR-05`, `FR-06`, `EX-03`, `BR-13`, `BR-14`):** Theo dõi tồn kho duy nhất trên từng sản phẩm (`UniqueInventory`), nhập thêm hàng số lượng nguyên dương kèm lưu chứng từ bất biến `StockImportRecord`, và cảnh báo sớm hàng *Đang kinh doanh* có tồn ≤ `lowStockThreshold` (mặc định `5`, loại trừ hàng `DISCONTINUED`).
- **Giỏ hàng, tính tiền & thanh toán mô phỏng (`FR-07` – `FR-11`, `BR-01` – `BR-08`, `BR-15`):** Giỏ hàng theo phiên cho `ROLE_STAFF` và `ROLE_MANAGER` (Quản lý được hỗ trợ bán khi cần); tính tổng tiền `VND` hoàn toàn tại máy chủ; 02 phương thức thanh toán mô phỏng (**Tiền mặt** kèm tùy chọn nhập tiền khách đưa và **Thẻ / Chuyển khoản ngân hàng mô phỏng**), hỗ trợ giả lập *Thanh toán thất bại*; khóa đồng thời chống bán vượt tồn kho.
- **Tra cứu lịch sử đơn hàng (`FR-12`, `BR-08`, `BR-09`, `BR-10`):** Lưu và tra cứu đơn hàng cùng dòng hàng đóng băng đơn giá tại thời điểm bán; `ROLE_MANAGER` xem toàn bộ đơn hàng, `ROLE_STAFF` chỉ xem đơn do chính mình lập.

**Ngoài phạm vi phiên bản `1.0` (khớp [SRS §1.2](../requirement/SRS.md#12-phạm-vi-sản-phẩm)):**

- Cổng mua sắm trực tuyến hoặc tài khoản tự đăng ký cho khách mua lẻ bên ngoài.
- Kết nối cổng thanh toán điện tử thật, máy quẹt thẻ thật, ngân hàng thật hoặc đơn vị vận chuyển.
- Nhiều chi nhánh/nhiều kho tách biệt, ứng dụng di động riêng, kiến trúc Microservices, Message Queue, Distributed Cache (Redis) hay REST JSON API / OpenAPI công khai.
- Quản lý nhà cung cấp, quy trình đặt mua hàng nhiều bước duyệt, kế toán/thuế, khuyến mãi/giảm giá hay tích điểm.
- Hoàn trả hàng hoặc hủy đơn sau khi đơn đã ở trạng thái `COMPLETED`.
- Các chức năng mở rộng không chọn ngoài `EX-03` và `EX-04` (`EX-01`, `EX-02`, `EX-06`, `EX-07`, `EX-08`).

### 1.3. Thuật ngữ, Từ viết tắt & Quy ước Slot / Hook / Interface (Definitions & Acronyms)

#### A. Thuật ngữ miền và kỹ thuật

| Thuật ngữ / Ký hiệu | Giải thích trong `OOSD_ChildStore` |
| :--- | :--- |
| `ToyProduct` | Thực thể sản phẩm đồ chơi kế thừa `org.salespointframework.catalog.Product`, bổ sung `sku`, `status`, `category`, `brand`, `minAge`, `maxAge`, `lowStockThreshold`, `material`, `safetyWarning`, `description`. |
| `StockImportRecord` | Chứng từ nhập thêm hàng bất biến (*append-only*), mang mã `importCode` duy nhất, tham chiếu sản phẩm và Quản lý thực hiện, ghi số lượng nhập, thời điểm và ghi chú. |
| `Order` / `OrderLine` | Thực thể đơn hàng và dòng hàng của Salespoint; `OrderLine` đóng băng tên sản phẩm và đơn giá `VND` tại thời điểm bán (`BR-08`). |
| `CardTransferPaymentMethod` | Lớp giá trị kế thừa `org.salespointframework.payment.PaymentMethod`, biểu diễn thanh toán thẻ/chuyển khoản mô phỏng kèm `referenceCode`. |
| `ProductStatus` | Trạng thái kinh doanh xóa mềm: `ACTIVE` (Đang kinh doanh) hoặc `DISCONTINUED` (Ngừng kinh doanh). |
| `ToyCategory` | Phân loại đồ chơi theo Đề tài 16: `ASSEMBLY` (Đồ chơi lắp ráp), `DOLL` (Búp bê), `EDUCATIONAL` (Trò chơi giáo dục). |
| `PRG` | *Post / Redirect / Get* — trả `HTTP 302` sau thao tác `POST` thành công nhằm tránh nhấn F5 gửi trùng đơn hàng hoặc phiếu nhập. |
| `CSRF` | *Cross-Site Request Forgery* — token bảo vệ `_csrf` bắt buộc trên mọi biểu mẫu `POST` thay đổi dữ liệu. |
| `PESSIMISTIC_WRITE` / `version` | Cơ chế khóa ghi bi quan (`SELECT ... FOR UPDATE`) hoặc khóa lạc quan (`@Version`) trên `UniqueInventoryItem` để chống bán vượt tồn đồng thời (`BR-15`). |
| `FR` / `EX` / `UC` / `BR` / `NFR` / `QR` / `CON` / `ADR` / `INIT` | Tiền tố truy vết lần lượt: Yêu cầu chức năng, Mở rộng, Ca sử dụng, Quy tắc nghiệp vụ, Phi chức năng, Yêu cầu chất lượng, Ràng buộc, Quyết định kiến trúc, Hạng mục khởi tạo mã nguồn. |

#### B. Quy ước chuẩn 03 khái niệm **Interface · Hook · Slot** dùng xuyên suốt SDD

| Khái niệm | Định nghĩa chuẩn trong kiến trúc Spring Boot MVC + Salespoint + Thymeleaf | Ví dụ tiêu biểu trong `OOSD_ChildStore` |
| :--- | :--- | :--- |
| **Interface** *(Hợp đồng giao tiếp)* | Tập chữ ký công khai mà các tầng/module phụ thuộc vào nhau: Java `interface`, Salespoint API, Spring Security/MVC contract, hoặc hợp đồng HTTP route + Form DTO. | `SimulatedPaymentStrategy`, `ToyCatalogRepository`, `StockImportRepository`, `UniqueInventory<UniqueInventoryItem>`, `OrderManagement<Order>`, `UserAccountManagement`, các route MVC (`/pos/**`, `/products/**`, `/inventory/**`, `/orders/**`). |
| **Hook** *(Điểm móc thực thi)* | Điểm mở rộng hành vi theo cơ chế *Inversion of Control* (IoC), nơi framework gọi ngược lại mã tùy biến tại một thời điểm xác định trong vòng đời thực thi. | Salespoint Domain Events (`OrderCompleted` / `OrderCanceled`) trừ tồn tự động; Spring Security callbacks (`AuthenticationSuccessHandler`, `AuthenticationFailureHandler`, `AccessDeniedHandler`); `@PreAuthorize`, `@LoggedIn`, `@ControllerAdvice` (`GlobalExceptionHandler`), `DataInitializer`; Thymeleaf `th:action` (CSRF hook), `sec:authorize`, `th:errors`. |
| **Slot** *(Điểm cắm thành phần / bố cục)* | Vị trí chứa trừu tượng cho phép cắm, thay thế hoặc bổ sung cài đặt cụ thể mà không sửa lớp chứa hay khung bố cục bao ngoài. | Backend: `SalesCheckoutFacade.paymentStrategies` (`List<SimulatedPaymentStrategy>`), điểm kế thừa `Product` (`ToyProduct`) và `PaymentMethod` (`CardTransferPaymentMethod`), Spring Datasource Profile (`default` PostgreSQL / `test` H2), biến môi trường `DB_*` & `CHILDSTORE_SEED_*_PASSWORD`. Frontend: layout fragment `content`, navbar theo vai trò, khối nhập liệu thanh toán động theo phương thức và trang lỗi `templates/error/{403,404,500}.html`. |

### 1.4. Tài liệu tham khảo (References)

| Tài liệu | Mô tả | Liên kết |
| :--- | :--- | :--- |
| **SRS (`D01`)** | Đặc tả yêu cầu phần mềm chuẩn IEEE Std 830-1998, 13 Use Case & 03 sơ đồ phân tích | [SRS.md](../requirement/SRS.md) |
| **Đề bài học phần** | Yêu cầu Mục 5–12, Mục 18 (15 câu hỏi bảo vệ) và Đề tài 16 (Mục 19) | [do_an_quan_ly_ban_hang_salespoint.md](../req_base/do_an_quan_ly_ban_hang_salespoint.md) |
| **Khai báo dự án** | Thông tin nhóm 03 sinh viên, cấu trúc thư mục và liên kết toàn bộ sơ đồ | [README.md](../../README.md) |
| **Bộ sơ đồ UML (`D02`)** | 08 sơ đồ PlantUML (`.puml` + `.png`): Use Case, Analysis/Design Class, State, Subsystem, ERD, 02 Sequence | [usecase](../uml/usecase/usecase_diagram.png) · [subsystem](../uml/architechture/subsystem_diagram.png) · [erd](../uml/erd/erd_diagram.png) · [design_class](../uml/class/design_class_diagram.png) · [seq_sales](../uml/sequence/seq_sales_checkout.png) · [seq_import](../uml/sequence/seq_stock_import.png) · [state](../uml/state/order_state_diagram.png) |
| **Tài liệu chuẩn** | Bruegge & Dutoit (*OOSE*, 3rd Ed.); [Salespoint Framework Reference](https://st.inf.tu-dresden.de/SalesPoint/salespoint-reference.html); ISO/IEC 25010 | — |

---

<a id="2-architecture"></a>

## 2. Tổng quan Hệ thống & Kiến trúc (System Overview & Architecture)

### 2.1. Ngữ cảnh hệ thống (System Context)

![Sơ đồ Use Case tổng quan — OOSD_ChildStore](../uml/usecase/usecase_diagram.png)

*Hình 1. Sơ đồ Use Case và ngữ cảnh tác nhân hệ thống OOSD_ChildStore.* [Mã PlantUML](../uml/usecase/usecase_diagram.puml)

Hệ thống phục vụ **01 cửa hàng đồ chơi trẻ em, 01 kho logic duy nhất** kinh doanh 03 dòng sản phẩm (*Đồ chơi lắp ráp, Búp bê, Trò chơi giáo dục*). Không có cổng mua hàng trực tuyến cho khách lẻ bên ngoài. Ba trạng thái người dùng tương tác qua trình duyệt web:

| Tác nhân / Trạng thái | Vai trò hệ thống | Tương tác chính | Giới hạn quyền |
| :--- | :--- | :--- | :--- |
| **Người chưa đăng nhập** | Anonymous | Truy cập màn hình đăng nhập (`/login`). | Chuyển hướng về `/login` với mọi URL nghiệp vụ. |
| **Nhân viên bán hàng** | `ROLE_STAFF` | Xem/tìm/lọc sản phẩm *Đang kinh doanh* (`FR-03`, `EX-04`), xem tồn kho (`FR-05`), lập giỏ & bán hàng (`FR-07`–`FR-11`), xem lịch sử **đơn do chính mình lập** (`FR-12`). | Bị chặn `403` tại `/products/**`, `/inventory/import`, `/inventory/imports`, `/inventory/alerts` và đơn của nhân viên khác. |
| **Quản lý cửa hàng** | `ROLE_MANAGER` | Kế thừa toàn bộ quyền bán hàng của `ROLE_STAFF`; thêm/sửa/ngừng kinh doanh/mở bán lại sản phẩm (`FR-04`), nhập thêm hàng & xem lịch sử nhập kho (`FR-06`), xem cảnh báo sắp hết hàng (`EX-03`), xem **toàn bộ** đơn hàng (`FR-12`). | Không được xóa vật lý sản phẩm đã có giao dịch/phiếu nhập; không sửa/xóa phiếu nhập đã lưu. |

### 2.2. Mô hình kiến trúc (Architecture Pattern)

Hệ thống áp dụng **Layered Modular Monolith trên Spring Boot MVC + Salespoint Framework**, kết hợp **Internal Domain Events / Observer** (cơ chế sự kiện nội bộ của Salespoint) và hai mẫu thiết kế GoF (**Strategy Pattern**, **Facade Pattern** — chi tiết tại [Mục 4.2](#42-design-patterns)).

Luồng phụ thuộc đi một chiều từ trên xuống:

```text
Client (Web Browser / Thymeleaf + Bootstrap 5 Views)
   │  HTTP Request / Form POST (+ _csrf token)
   ▼
Presentation Layer (Spring Security Filter Chain + 05 Thin Controllers + GlobalExceptionHandler)
   │  @Valid Form DTO / PRG 302 / View Model
   ▼
Application & Domain Subsystems (catalog, inventory, sales + Facade, sales.payment + Strategy, order)
   │  @Transactional / Locking (BR-15) / Ownership Check (FR-12)
   ▼
Salespoint Framework Modules (Catalog, UniqueInventory, Orders, User Accounts)
   │  Domain Events: Orders ──► Inventory (trừ tồn khi COMPLETED)
   ▼
Persistence Layer (Spring Data JPA / Hibernate, open-in-view: false)
   │  JDBC
   ▼
Relational Database (PostgreSQL — Docker Compose / cục bộ)
```

**Lý do lựa chọn:**

1. **Khớp quy mô và yêu cầu vận hành (`NFR-06`, `AS-01`):** Một cửa hàng đồ chơi duy nhất không cần chi phí phức tạp của Microservices, API Gateway hay Message Broker; dễ dựng và chạy trên máy giảng viên bằng Docker Compose + Maven/Gradle.
2. **Bảo đảm toàn vẹn giao dịch ACID (`NFR-04`, `BR-07`, `BR-15`):** Toàn bộ chuỗi kiểm tra giỏ → tính lại tổng tiền → khóa & kiểm tra tồn kho → thanh toán mô phỏng → tạo đơn → trừ tồn kho nằm trong **01 database transaction cục bộ** của PostgreSQL.
3. **Phân tách trách nhiệm rõ ràng (`NFR-05`, `QR-06`):** Chia rõ 04 phân hệ độc lập trong cùng một tiến trình giúp bảo trì, viết unit test dễ dàng và đáp ứng trọn vẹn Mục 8–9 của đề bài.

### 2.3. Ngăn xếp công nghệ (Tech Stack)

| Tầng / Mục đích | Công nghệ / Thư viện | Phiên bản / Cấu hình | Vai trò chính |
| :--- | :--- | :--- | :--- |
| **Ngôn ngữ & Build** | Java JDK · Maven Wrapper | **Java 25** | Biên dịch, kiểm thử và đóng gói JAR thực thi độc lập. |
| **Web & Core Framework** | Spring Boot | **4.1.1** | Spring Web MVC, DI Container, Bean Validation (`@Valid`). |
| **Domain Framework** | Salespoint Framework | **11.0.0** | Cung cấp `Catalog`, `UniqueInventory`, `Orders`, `User Accounts`, `PaymentMethod`, `Cash`, JavaMoney. |
| **View Engine & UI** | Spring MVC + Thymeleaf + Bootstrap 5 | SSR HTML, `thymeleaf-extras-springsecurity6` | Kết xuất giao diện tiếng Việt tại máy chủ, layout dùng chung, ẩn/hiện menu theo vai trò. |
| **Bảo mật** | Spring Security (tích hợp Salespoint) | BCrypt · CSRF · `@EnableMethodSecurity` | Xác thực, băm mật khẩu một chiều, chống CSRF, phân quyền URL + method. |
| **Tiền tệ & Thời gian** | JavaMoney (`MonetaryAmount`) · `LocalDateTime`/`Instant` | **`VND`** (số nguyên đồng) · **`Asia/Ho_Chi_Minh` (`UTC+7`)** | Triệt tiêu sai số dấu phẩy động khi tính tiền; thống nhất hiển thị ngày giờ Việt Nam. |
| **ORM & CSDL** | Spring Data JPA / Hibernate · **PostgreSQL** | `open-in-view: false` · Docker Compose / cục bộ | Lưu trữ bền vững toàn bộ sản phẩm, tồn kho, phiếu nhập, đơn hàng và tài khoản. |
| **Kiểm thử** | JUnit 5 · Spring Boot Test · MockMvc | H2 in-memory / Testcontainers *(chỉ cho test)* | Kiểm thử đơn vị, tích hợp, phân quyền và đồng thời (`NFR-07`, `QR-07`). |

> **Ghi chú:** Phiên bản `1.0` **không** sử dụng Redis, Elasticsearch, Message Queue, SPA frontend riêng (React/Vue) hay REST/OpenAPI công khai.

### 2.4. Thiết kế Thành phần, Phân hệ & Bản đồ Slot – Hook – Interface (Component / Package Design)

![Sơ đồ phân hệ kiến trúc 4 tầng — OOSD_ChildStore](../uml/architechture/subsystem_diagram.png)

*Hình 2. Sơ đồ phân hệ kiến trúc 4 tầng và phụ thuộc một chiều với Salespoint Framework.* [Mã PlantUML](../uml/architechture/subsystem_diagram.puml)

#### A. Cấu trúc gói mã nguồn (`com.oosd.childstore`)

| Phân hệ / Package | Lớp cốt lõi | Trách nhiệm |
| :--- | :--- | :--- |
| **`config`** | `SecurityConfig`, `WebMvcConfig`, `DataInitializer` | Cấu hình xác thực/phân quyền phía máy chủ, trang lỗi và seed dữ liệu mẫu lũy đẳng (02 tài khoản demo + ~15–20 đồ chơi đủ 03 nhóm). |
| **`catalog`** | `ToyProduct`, `ToyCatalogRepository`, `ProductService`, `ProductController`, `ToyCategory`, `ProductStatus` | CRUD sản phẩm, kiểm tra hợp lệ (`sku`, `price`, `minAge`/`maxAge`, `lowStockThreshold`), xóa mềm (`BR-12`), tìm kiếm & lọc `EX-04`. |
| **`inventory`** | `StockImportRecord`, `StockImportRepository`, `InventoryService`, `InventoryController`, `LowStockAlert` | Theo dõi tồn kho (`UniqueInventory`), khóa đồng thời (`BR-15`), nhập hàng nguyên tử (`FR-06`, `BR-13`) và cảnh báo sắp hết hàng (`EX-03`, `BR-14`). |
| **`sales`** | `PosController`, `SalesCheckoutFacade` | Mặt tiền **Facade** điều phối giỏ phiên, tính lại tổng tiền `VND` phía máy chủ (`BR-04`), kiểm tra tồn kho, gọi chiến lược thanh toán và `OrderManagement`. |
| **`sales.payment`** | `SimulatedPaymentStrategy`, `CashPaymentStrategy`, `CardTransferPaymentStrategy`, `CardTransferPaymentMethod`, `PaymentType`, `PaymentResult` | Cụm **Strategy** đóng gói logic kiểm tra/mô phỏng cho 02 phương thức thanh toán và giả lập lỗi (`BR-07`). |
| **`order`** | `OrderQueryService`, `OrderController`, `OrderSummaryView`, `OrderDetailView` | Truy vấn chỉ đọc qua `OrderManagement<Order>` và kiểm tra quyền sở hữu `FR-12` (`ROLE_STAFF` chỉ xem đơn mình; `ROLE_MANAGER` xem tất cả). |
| **`exception`** | `BusinessRuleException`, `GlobalExceptionHandler` | Ánh xạ toàn bộ lỗi nghiệp vụ sang mã HTTP và thông báo tiếng Việt thân thiện, không lộ stack trace (`NFR-01`). |

#### B. Phân định trách nhiệm: Salespoint Framework vs. Nhóm phát triển

| Mô-đun Salespoint | Thành phần tái sử dụng trực tiếp | Phần nhóm tự phát triển | Cơ chế OOP |
| :--- | :--- | :--- | :--- |
| **`Catalog`** | `Product`, `ProductIdentifier`, `Catalog<T>`, `MonetaryAmount` | `ToyProduct extends Product`, `ToyCatalogRepository extends Catalog<ToyProduct>`, `ProductService` (lọc `EX-04`, xóa mềm `BR-12`) | **Inheritance** + Spring Data query |
| **`Inventory`** | `UniqueInventory<UniqueInventoryItem>`, `UniqueInventoryItem`, `Quantity` | `StockImportRecord`, `StockImportRepository`, `InventoryService` (nhập hàng, khóa đồng thời `BR-15`, cảnh báo `EX-03`) | **Composition / Delegation** |
| **`Orders`** | `Cart`, `CartItem`, `Order`, `OrderLine`, `OrderStatus`, `OrderManagement<Order>`, `PaymentMethod`, `Cash` | `CardTransferPaymentMethod extends PaymentMethod`, `SalesCheckoutFacade`, `SimulatedPaymentStrategy` (+ 02 concrete strategies), `OrderQueryService` | **Inheritance** + **Facade** + **Strategy** |
| **`User Accounts`** | `UserAccount`, `UserAccountManagement`, `Role`, `Password`, `@LoggedIn` | `SecurityConfig`, `DataInitializer`, kiểm tra quyền sở hữu đơn hàng `FR-12` | **Composition** + Spring Security Adapter |

#### C. Bản đồ tổng hợp **Slot – Hook – Interface** toàn hệ thống (Backend & Frontend)

| Lớp | Loại | Tên thành phần | Vị trí / Gói | Vai trò & Cách mở rộng không sửa lõi |
| :--- | :---: | :--- | :--- | :--- |
| **Backend (OOP Pattern)** | **Interface** | `SimulatedPaymentStrategy` | `sales.payment` | Hợp đồng `supports(PaymentType)` và `process(MonetaryAmount, CheckoutRequest)` cho từng phương thức thanh toán. |
| **Backend (OOP Pattern)** | **Slot** | `SalesCheckoutFacade.paymentStrategies` | `sales` | Spring DI nạp tự động mọi bean `SimulatedPaymentStrategy`; thêm phương thức mới không sửa `SalesCheckoutFacade`. |
| **Backend (OOP Pattern)** | **Interface / Facade** | `SalesCheckoutFacade` | `sales` | Điểm vào duy nhất cho `PosController` (`addToCart`, `updateQuantity`, `removeItem`, `checkout`), che giấu phức tạp các hệ thống con. |
| **Backend (Data / Salespoint)** | **Interface** | `ToyCatalogRepository`, `StockImportRepository`, `UniqueInventory`, `OrderManagement`, `UserAccountManagement` | `catalog`, `inventory` & Salespoint | Hợp đồng truy xuất dữ liệu; Controller và View không gọi trực tiếp DB. |
| **Backend (Data / Salespoint)** | **Slot** | `ToyProduct extends Product`, `CardTransferPaymentMethod extends PaymentMethod` | `catalog`, `sales.payment` | Điểm cắm kế thừa mở rộng thực thể và phương thức thanh toán của Salespoint. |
| **Backend (Data / Salespoint)** | **Hook** | Salespoint `OrderCompleted` / `OrderCanceled` events | `Orders` → `Inventory` | Tự động trừ tồn kho khi `completeOrder()` thành công và giữ nguyên khi hủy (`BR-07`). |
| **Backend (Spring)** | **Hook** | `AuthenticationSuccessHandler`, `AuthenticationFailureHandler`, `AccessDeniedHandler`, `@PreAuthorize`, `@LoggedIn`, `GlobalExceptionHandler`, `DataInitializer` | `config`, `exception` | Xử lý điều hướng sau đăng nhập, chặn quyền phía máy chủ, bắt lỗi tập trung và seed dữ liệu mẫu lũy đẳng. |
| **Backend (Config)** | **Slot** | Spring Profiles (`default` PostgreSQL / `test` H2) & env-var `DB_*`, `CHILDSTORE_SEED_*_PASSWORD` | `src/main/resources/` | Tách cấu hình CSDL và mật khẩu demo ra ngoài kho Git (`CON-04`, `NFR-02`). |
| **Frontend (Thymeleaf)** | **Slot** | Layout fragment `content`, Navbar theo vai trò (`sec:authorize`), vùng nhập liệu thanh toán động (`CASH` / `CARD_TRANSFER`), `templates/error/{403,404,500}.html` | `templates/` | Khung giao diện thống nhất, chỉ hiển thị trường phù hợp phương thức thanh toán, trang lỗi tiếng Việt thân thiện. |
| **Frontend (Thymeleaf)** | **Hook** | `th:action` (CSRF hidden token), `th:object` / `th:field` / `th:errors`, banner flash | Tất cả form Thymeleaf | Tự gắn `_csrf`, liên kết Form DTO và hiển thị lỗi từng trường khi trả `400`. |

### 2.5. Góc nhìn triển khai (Deployment View)

Hệ thống chạy dưới dạng **01 tệp JAR thực thi** kết nối với dịch vụ **PostgreSQL** (khuyến nghị khởi động bằng `docker-compose.yml` đi kèm kho mã nguồn, hoặc cài PostgreSQL trực tiếp trên máy):

- **Client Device:** Trình duyệt web hiện đại (Chrome, Edge, Firefox) giao tiếp HTTP cổng `8080` (sẵn sàng đặt sau Reverse Proxy HTTPS khi triển khai thực tế), gửi cookie phiên `JSESSIONID` (`HttpOnly`) và token `_csrf`.
- **Application Host:** JVM (Java 25) chạy ứng dụng Spring Boot + Salespoint + Tomcat nhúng.
- **Database Service:** Container hoặc dịch vụ **PostgreSQL** (cổng `5432`, volume bền vững để giữ dữ liệu sau khi khởi động lại).

| Profile Spring | Cơ sở dữ liệu | Mục đích | Lệnh chạy gợi ý |
| :--- | :--- | :--- | :--- |
| **`default`** *(chính)* | **PostgreSQL** (`${DB_URL:jdbc:postgresql://localhost:5432/childstore}`) | Chạy ứng dụng & trình diễn; có thể dùng PostgreSQL cài trực tiếp hoặc khởi động bằng Docker Compose | `.\mvnw.cmd spring-boot:run` |
| **`test`** *(kiểm thử)* | H2 in-memory hoặc Testcontainers PostgreSQL | Chạy bộ kiểm thử tự động độc lập, không ảnh hưởng dữ liệu thật | `.\mvnw.cmd test` |

**Biến môi trường cấu hình (Slot cấu hình ngoài Git — `CON-04`):**

| Biến môi trường | Giá trị mặc định / Ghi chú |
| :--- | :--- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/childstore` |
| `DB_USERNAME`, `DB_PASSWORD` | Đọc từ tệp `.env` cục bộ (cung cấp `.env.example`, không commit mật khẩu thật). |
| `CHILDSTORE_SEED_MANAGER_PASSWORD`, `CHILDSTORE_SEED_STAFF_PASSWORD` | Mật khẩu tài khoản mẫu `manager` và `staff` cho `DataInitializer`. |

---

<a id="3-data-design"></a>

## 3. Thiết kế Dữ liệu (Data Design)

### 3.1. Sơ đồ ERD & Đối chiếu Lớp Phân tích (ERD & Conceptual Model)

![Sơ đồ ERD PostgreSQL — OOSD_ChildStore](../uml/erd/erd_diagram.png)

*Hình 3. Sơ đồ quan hệ thực thể ERD (ký pháp Crow's Foot IE) cho PostgreSQL.* [Mã PlantUML](../uml/erd/erd_diagram.puml) · [Đối chiếu Analysis Class Diagram mức SRS](../uml/class/analysis_class_diagram.png)

DDL khởi tạo có thể chạy tại [childstore-schema.sql](../../src/main/resources/db/childstore-schema.sql); script tạo 06 bảng trong PostgreSQL schema `childstore`, kèm khóa, chỉ mục và ràng buộc dữ liệu. Script được chạy riêng theo hướng dẫn trong README; các JPA mapping nghiệp vụ vẫn là hạng mục triển khai tiếp theo.

**Quy ước mô hình dữ liệu:**

- **`PK`:** Khóa chính (`UUID`) · **`UK`:** Khóa duy nhất · **`FK`:** Khóa ngoại quan hệ · **`snapshot`:** Dữ liệu đóng băng tại thời điểm giao dịch (`BR-08`).
- **Không có bảng `CART`:** Giỏ hàng của Salespoint là đối tượng tạm trong phiên làm việc (`HttpSession`). Sau khi máy chủ tính lại giỏ, một lần checkout được ghi thành `ORDERS`/`ORDER_LINE` ở trạng thái `OPEN`; giao dịch thành công chuyển qua `PAID` tới `COMPLETED`, còn kiểm tra tồn/trạng thái không đạt hoặc thanh toán mô phỏng thất bại chuyển thành `CANCELED` để đối soát. Các trạng thái không thành công không làm giảm tồn kho; giỏ vẫn được giữ lại.
- **Định dạng tiền tệ:** Toàn bộ cột tiền (`price_vnd`, `unit_price_snapshot`, `line_total_vnd`, `total_vnd`) dùng **`BIGINT`** lưu số nguyên đồng `VND` để loại bỏ sai số số thực. `cashReceived` và tiền thối là dữ liệu xử lý tạm của `CashPaymentStrategy`; tiền thối được tính từ tiền nhận trừ tổng đơn, không lưu lặp vào hóa đơn. CSDL chỉ lưu loại thanh toán và mã tham chiếu mô phỏng khi áp dụng.

<a id="32-data-dictionary"></a>

### 3.2. Từ điển Dữ liệu (Data Dictionary — PostgreSQL)

#### 1. `USER_ACCOUNT` *(Salespoint `UserAccount`)*

| Tên cột | Kiểu PostgreSQL | Null | Khóa | Ràng buộc & Ghi chú |
| :--- | :--- | :---: | :---: | :--- |
| `id` | `UUID` | NO | **PK** | Định danh duy nhất tài khoản Salespoint. |
| `username` | `VARCHAR(100)` | NO | **UK** | Tên đăng nhập duy nhất toàn cửa hàng; so sánh theo quy ước nhất quán của User Accounts. |
| `password_hash` | `VARCHAR(255)` | NO | — | Mật khẩu băm một chiều **BCrypt** (`NFR-02`); không lưu mật khẩu rõ. |
| `full_name` | `VARCHAR(150)` | NO | — | Họ tên hiển thị trên hóa đơn và lịch sử nhập kho. |
| `role` | `VARCHAR(30)` | NO | — | Chỉ nhận `ROLE_MANAGER` hoặc `ROLE_STAFF`. |
| `enabled` | `BOOLEAN` | NO | — | Chỉ tài khoản đang kích hoạt mới đăng nhập được; vô hiệu hóa thay cho xóa tài khoản có giao dịch. |

#### 2. `TOY_PRODUCT` *(`ToyProduct extends Product`)*

| Tên cột | Kiểu PostgreSQL | Null | Khóa | Ràng buộc & Ghi chú |
| :--- | :--- | :---: | :---: | :--- |
| `id` | `UUID` | NO | **PK** | `ProductIdentifier` của Salespoint. |
| `sku` | `VARCHAR(30)` | NO | **UK** | Mã kinh doanh chuẩn hóa in hoa, 3–30 ký tự, duy nhất; ghi nhận SKU chuẩn hóa ở máy chủ. |
| `name` | `VARCHAR(150)` | NO | — | Tên sản phẩm đồ chơi (2–150 ký tự, không rỗng sau khi trim). |
| `price_vnd` | `BIGINT` | NO | — | Đơn giá bán lẻ hiện hành (`> 0` VND). |
| `status` | `VARCHAR(20)` | NO | — | Chỉ nhận `ACTIVE` \| `DISCONTINUED` (xóa mềm, cấm xóa cứng khi đã có giao dịch `BR-12`). |
| `category` | `VARCHAR(30)` | NO | — | Chỉ nhận `ASSEMBLY` \| `DOLL` \| `EDUCATIONAL`. |
| `brand` | `VARCHAR(80)` | NO | — | Thương hiệu đồ chơi (không rỗng sau khi trim). |
| `min_age` | `INTEGER` | NO | — | Độ tuổi tối thiểu (`>= 0`). |
| `max_age` | `INTEGER` | YES | — | `NULL` biểu thị dạng `minAge+` (vd `12+`); nếu khác `NULL` thì `max_age >= min_age` (`BR-11`). |
| `low_stock_threshold` | `INTEGER` | NO | — | Ngưỡng cảnh báo `EX-03` (`>= 0`, mặc định `5`, `BR-14`). |
| `material` | `VARCHAR(100)` | YES | — | Chất liệu chính (tùy chọn). |
| `safety_warning` | `VARCHAR(255)` | YES | — | Cảnh báo an toàn (tùy chọn, vd chi tiết nhỏ cho trẻ dưới 3 tuổi). |
| `description` | `VARCHAR(1000)` | YES | — | Mô tả bổ sung (tùy chọn). |

#### 3. `UNIQUE_INVENTORY_ITEM` *(Salespoint `UniqueInventoryItem`)*

| Tên cột | Kiểu PostgreSQL | Null | Khóa | Ràng buộc & Ghi chú |
| :--- | :--- | :---: | :---: | :--- |
| `id` | `UUID` | NO | **PK** | Khóa kỹ thuật Salespoint. |
| `product_id` | `UUID` | NO | **FK, UK** | Quan hệ `1–1` với `TOY_PRODUCT.id`. |
| `quantity` | `INTEGER` | NO | — | Tồn kho khả dụng (`>= 0`), đơn vị cái/bộ/hộp; ràng buộc DB không cho phép tồn âm. |
| `version` | `BIGINT` | NO | — | Phiên bản phục vụ kiểm soát đồng thời (`BR-15`); mỗi sản phẩm chỉ có một dòng tồn kho nhờ `UNIQUE(product_id)`. |

#### 4. `STOCK_IMPORT_RECORD` *(Bất biến / Append-only — `FR-06`, `BR-13`)*

| Tên cột | Kiểu PostgreSQL | Null | Khóa | Ràng buộc & Ghi chú |
| :--- | :--- | :---: | :---: | :--- |
| `id` | `UUID` | NO | **PK** | Khóa kỹ thuật. |
| `import_code` | `VARCHAR(40)` | NO | **UK** | Mã phiếu nhập duy nhất (tự sinh phía máy chủ). |
| `product_id` | `UUID` | NO | **FK** | Tham chiếu `TOY_PRODUCT.id`. |
| `imported_by` | `UUID` | NO | **FK** | Tham chiếu `USER_ACCOUNT.id` (tài khoản `ROLE_MANAGER` thực hiện). |
| `quantity` | `INTEGER` | NO | — | Số lượng nhập (`>= 1`). |
| `imported_at` | `TIMESTAMP` | NO | — | Thời điểm do máy chủ ghi theo múi giờ nghiệp vụ `Asia/Ho_Chi_Minh` (`UTC+7`). |
| `note` | `VARCHAR(255)` | YES | — | Ghi chú tùy chọn. Phiếu nhập là append-only: tầng nghiệp vụ không cung cấp thao tác sửa/xóa. |

#### 5. `ORDERS` *(Salespoint `Order`)*

| Tên cột | Kiểu PostgreSQL | Null | Khóa | Ràng buộc & Ghi chú |
| :--- | :--- | :---: | :---: | :--- |
| `id` | `UUID` | NO | **PK** | `OrderIdentifier` của Salespoint. |
| `order_code` | `VARCHAR(40)` | NO | **UK** | Mã hóa đơn hiển thị & tra cứu. |
| `user_account_id` | `UUID` | NO | **FK** | Tham chiếu `USER_ACCOUNT.id` của người lập đơn (dùng kiểm tra quyền `FR-12`). |
| `created_at` | `TIMESTAMP` | NO | — | Thời điểm tạo đơn theo múi giờ nghiệp vụ `Asia/Ho_Chi_Minh` (`UTC+7`). |
| `status` | `VARCHAR(20)` | NO | — | Chỉ nhận `OPEN`, `PAID`, `COMPLETED`, `CANCELED` (`BR-10`); chuyển trạng thái hợp lệ do `OrderManagement` quản lý. |
| `payment_method_type` | `VARCHAR(30)` | NO | — | Chỉ nhận `CASH` hoặc `CARD_TRANSFER`. |
| `payment_reference` | `VARCHAR(80)` | YES | — | Mã tham chiếu mô phỏng cho `CARD_TRANSFER`; không lưu dữ liệu thẻ/ngân hàng thật. |
| `total_vnd` | `BIGINT` | NO | — | Tổng tiền đơn hàng tính tại máy chủ, bằng tổng `ORDER_LINE.line_total_vnd`; không nhận từ trình duyệt. |

#### 6. `ORDER_LINE` *(Salespoint `OrderLine`)*

| Tên cột | Kiểu PostgreSQL | Null | Khóa | Ràng buộc & Ghi chú |
| :--- | :--- | :---: | :---: | :--- |
| `id` | `UUID` | NO | **PK** | Khóa kỹ thuật dòng hàng. |
| `order_id` | `UUID` | NO | **FK** | Tham chiếu `ORDERS.id`. |
| `product_id` | `UUID` | NO | **FK** | Tham chiếu `TOY_PRODUCT.id`. |
| `product_name_snapshot` | `VARCHAR(150)` | NO | — | Bản chụp tên sản phẩm tại thời điểm bán (`BR-08`); không lấy tên hiện tại từ danh mục khi hiển thị hóa đơn cũ. |
| `unit_price_snapshot` | `BIGINT` | NO | — | Bản chụp đơn giá `VND` tại thời điểm bán (`> 0`, `BR-08`). |
| `quantity` | `INTEGER` | NO | — | Số lượng bán (`>= 1`, `BR-01`). |
| `line_total_vnd` | `BIGINT` | NO | — | `unit_price_snapshot × quantity` (tính tại máy chủ; kiểm tra trong cùng transaction, `BR-04`). |

#### Ràng buộc toàn vẹn và tham chiếu

- Dùng `NOT NULL`, `UNIQUE` và `CHECK` ở schema để bảo vệ các quy tắc đơn hàng/sản phẩm/tồn kho có thể kiểm tra trên một dòng: giá và tổng đơn > 0; `min_age >= 0`; `max_age IS NULL OR max_age >= min_age`; ngưỡng, tồn kho và `version` >= 0; số lượng nhập và số lượng dòng đơn >= 1; các mã trạng thái/nhóm/phương thức thuộc tập enum đã nêu.
- `ORDER_LINE` có `UNIQUE(order_id, product_id)` để một sản phẩm chỉ xuất hiện một lần trong một đơn (phù hợp quy tắc cộng dồn sản phẩm trùng trong giỏ). `line_total_vnd` phải bằng `unit_price_snapshot * quantity`.
- Không thể biểu diễn `ORDERS.total_vnd = SUM(ORDER_LINE.line_total_vnd)` bằng `CHECK` thông thường vì đây là ràng buộc nhiều dòng; `SalesCheckoutFacade`/`OrderManagement` phải tính và lưu tổng trong cùng transaction. Cùng transaction đó kiểm tra trạng thái sản phẩm, khóa tồn theo `product_id` tăng dần, hoàn tất đơn và trừ tồn (`BR-07`, `BR-15`).
- Các FK lịch sử từ phiếu nhập, đơn hàng và dòng đơn đến sản phẩm/tài khoản không cascade-delete; dùng `RESTRICT`/`NO ACTION`. Sản phẩm hoặc tài khoản cần ngừng sử dụng thì chuyển trạng thái/vô hiệu hóa, không xóa vật lý. `STOCK_IMPORT_RECORD` append-only ở tầng nghiệp vụ; chỉ cấp quyền ghi cần thiết cho tài khoản ứng dụng.
- Quy tắc thanh toán: `CASH` không có `payment_reference`; `CARD_TRANSFER` có mã tham chiếu mô phỏng khi thanh toán thành công. `cashReceived` (nếu nhập), tiền thối và cờ giả lập thất bại chỉ phục vụ xử lý tại quầy, không lưu trong CSDL; không lưu dữ liệu thẻ/ngân hàng thật.

#### Tổng hợp Chỉ mục (Indexes) đề xuất & 05 Enum miền nghiệp vụ

| Bảng | Tên Index | Cột | Loại | Mục đích truy vấn |
| :--- | :--- | :--- | :---: | :--- |
| `USER_ACCOUNT` | `uk_user_account_username` | `(username)` | UNIQUE | Tra cứu đăng nhập và chống trùng tên tài khoản. |
| `TOY_PRODUCT` | `uk_toy_product_sku` | `(sku)` | UNIQUE | Chống trùng mã SKU và tìm kiếm nhanh (`FR-03`). |
| `TOY_PRODUCT` | `idx_toy_product_filter` | `(status, category, brand)` | B-TREE | Tối ưu bộ lọc đa tiêu chí `EX-04` (`PER-01` ≤ 1s). |
| `UNIQUE_INVENTORY_ITEM` | `uk_inventory_product_id` | `(product_id)` | UNIQUE | Tra cứu & khóa đồng thời `1–1` theo sản phẩm. |
| `STOCK_IMPORT_RECORD` | `idx_import_imported_at` | `(imported_at DESC)` | B-TREE | Sắp xếp lịch sử nhập kho mới nhất trước (`FR-06`). |
| `STOCK_IMPORT_RECORD` | `idx_import_product_time` | `(product_id, imported_at DESC)` | B-TREE | Lọc lịch sử theo sản phẩm và vẫn sắp xếp mới nhất trước (`UC-12`). |
| `ORDERS` | `idx_orders_user_created` | `(user_account_id, created_at DESC, id DESC)` | B-TREE | Tra cứu/phân trang đơn riêng của `ROLE_STAFF` theo thứ tự ổn định (`FR-12`). |
| `ORDERS` | `idx_orders_created_at` | `(created_at DESC, id DESC)` | B-TREE | Tra cứu/phân trang toàn bộ đơn hàng cho `ROLE_MANAGER`. |
| `ORDER_LINE` | `uk_order_line_order_product` | `(order_id, product_id)` | UNIQUE | Không lặp sản phẩm trong cùng đơn; hỗ trợ tải chi tiết dòng đơn theo đơn. |

**05 Enum miền:** `ToyCategory` (`ASSEMBLY`, `DOLL`, `EDUCATIONAL`), `ProductStatus` (`ACTIVE`, `DISCONTINUED`), `PaymentType` (`CASH`, `CARD_TRANSFER`), `OrderStatus` (`OPEN`, `PAID`, `COMPLETED`, `CANCELED` — của Salespoint), `Role` (`ROLE_MANAGER`, `ROLE_STAFF`).

### 3.3. Lược đồ Trạng thái Phiên & Bộ nhớ (`HttpSession` — Không dùng Redis/NoSQL)

Ở quy mô 01 cửa hàng, lưu trạng thái phiên trực tiếp trong **`HttpSession` phía máy chủ** loại bỏ phụ thuộc dịch vụ ngoài (`NFR-06`) và cô lập hoàn toàn giỏ hàng giữa các nhân viên trực quầy:

| Key trong `HttpSession` / Cookie | Kiểu dữ liệu | Quản lý bởi | Vòng đời & Bảo mật |
| :--- | :--- | :--- | :--- |
| Cookie **`JSESSIONID`** | `String` | Tomcat | Tái sinh khi đăng nhập (`changeSessionId()`); `timeout: 30m`; `HttpOnly`, `SameSite=Lax`. |
| **`SPRING_SECURITY_CONTEXT`** | `SecurityContext` | Spring Security | Tạo sau xác thực thành công; xóa khi đăng xuất (`POST /logout`) hoặc hết phiên. |
| **`cart`** | Salespoint `Cart` | `@SessionAttributes` (`PosController`) | Khởi tạo khi mở quầy bán hàng; xóa sạch (`cart.clear()`) khi `COMPLETED` hoặc khi đăng xuất. **Không giữ chỗ tồn kho** trước khi xác nhận đơn. |

---

<a id="4-detailed-design"></a>

## 4. Thiết kế Chi tiết (Detailed Design)

### 4.1. Sơ đồ Lớp thiết kế & Đặc tả Slot – Hook – Interface theo Phân hệ

![Sơ đồ lớp thiết kế — OOSD_ChildStore](../uml/class/design_class_diagram.png)

*Hình 4. Sơ đồ lớp thiết kế (Design Class Diagram) kết nối các lớp nhóm phát triển với Salespoint Framework.* [Mã PlantUML](../uml/class/design_class_diagram.puml)

| Phân hệ | Interfaces / Contracts | Hooks | Slots | Ranh giới `@Transactional` & Trọng tâm |
| :--- | :--- | :--- | :--- | :--- |
| **`catalog`** | `ToyCatalogRepository extends Catalog<ToyProduct>` | `@PreAuthorize("hasRole('MANAGER')")` cho thêm/sửa/ngừng bán | `ToyProduct extends Product` | `ProductService.createProduct`: tạo SP + khởi tạo `UniqueInventoryItem` trong cùng tx; `changeStatus`: xóa mềm `ACTIVE` ↔ `DISCONTINUED`. |
| **`inventory`** | `UniqueInventory`, `StockImportRepository` | Salespoint `OrderEvents` listener | `UniqueInventoryItem.version` / `PESSIMISTIC_WRITE` | `importStock`: cộng tồn + lưu `StockImportRecord` bất biến nguyên tử; `lockAndCheckStock`: khóa theo `productId` tăng dần; `getLowStockAlerts`: lọc `ACTIVE && stock <= threshold`. |
| **`sales`** | `SalesCheckoutFacade` | `@LoggedIn`, `@Transactional` | `paymentStrategies` (`List<SimulatedPaymentStrategy>`) | `checkout`: tính lại tổng tiền server-side (`BR-04`), tạo `OPEN`, khóa & kiểm tra tồn, chạy chiến lược thanh toán; lỗi nghiệp vụ dự kiến được chuyển `CANCELED` và commit không trừ kho, còn lỗi hệ thống rollback. |
| **`sales.payment`** | `SimulatedPaymentStrategy` | `supports(PaymentType)`, `process(...)` | `CardTransferPaymentMethod extends PaymentMethod` | Đóng gói riêng logic Tiền mặt (kiểm tra tiền khách đưa, tiền thối) và Thẻ/Chuyển khoản mô phỏng (sinh `referenceCode`), hỗ trợ `simulateFail`. |
| **`order`** | `OrderManagement<Order>` | `@PreAuthorize("hasAnyRole('MANAGER','STAFF')")`, kiểm tra ownership `FR-12` | `OrderSummaryView`, `OrderDetailView` | `@Transactional(readOnly = true)`: ánh xạ sang DTO trong giao dịch (`open-in-view: false`), từ chối `403` nếu `ROLE_STAFF` mở đơn nhân viên khác. |

<a id="42-design-patterns"></a>

### 4.2. Mẫu Thiết kế áp dụng (Design Patterns — Mục 8.4 đề bài)

Hệ thống chỉ áp dụng các mẫu thiết kế giải quyết vấn đề thực tế của Đề tài 16; không ép số lượng và không tự viết lại cơ chế Spring Boot / Salespoint đã cung cấp.

| STT | Mẫu thiết kế | Phân loại | Vị trí áp dụng | Vấn đề giải quyết | Cấp độ |
| :-: | :--- | :---: | :--- | :--- | :--- |
| 1 | **Strategy** | GoF — Behavioral | `sales.payment` (`SimulatedPaymentStrategy` + 02 concrete strategies) | Tách riêng quy tắc thanh toán Tiền mặt và Thẻ/Chuyển khoản mô phỏng + giả lập lỗi (`FR-09`, `BR-07`, Câu #10). | Nhóm tự cài đặt |
| 2 | **Facade** | GoF — Structural | `sales` (`SalesCheckoutFacade`) | Che giấu và điều phối trọn gói Catalog, Inventory, Orders, Cart và Strategy sau một điểm vào đơn giản (`NFR-05`, `QR-06`). | Nhóm tự cài đặt |
| 3 | **Repository** | Data Access | `ToyCatalogRepository`, `StockImportRepository`, Salespoint repos | Tách nghiệp vụ khỏi truy vấn JPA/PostgreSQL (`ADR-01`). | Spring Data & Salespoint |
| 4 | **DTO & Immutable Snapshot** | Enterprise / DDD | Form DTOs, View DTOs, `OrderLine` snapshots, `StockImportRecord` | An toàn khi tắt `open-in-view`, chặn mass-assignment và đóng băng giá bán cũ (`BR-08`). | Nhóm tự cài đặt |
| 5 | **Domain Event / Observer** | Event | Salespoint `OrderCompleted` / `OrderCanceled` → Inventory | Tự động cập nhật tồn kho theo sự kiện đơn hàng (`BR-07`). | Tái sử dụng từ Salespoint |
| 6 | **Layered MVC, `@ControllerAdvice`, PRG** | Architectural / Web | 05 Thin Controllers, `GlobalExceptionHandler`, `302 Redirect` | Tách tầng HTTP/nghiệp vụ, thông báo lỗi tiếng Việt không lộ stack trace, tránh F5 gửi trùng đơn. | Spring MVC & Thymeleaf |

#### 4.2.1. Strategy Pattern — Xử lý thanh toán mô phỏng (`sales.payment`)

- **Vấn đề thiết kế cần giải quyết:** Hai phương thức thanh toán mô phỏng có logic kiểm tra và tạo chứng từ khác nhau (**Tiền mặt**: kiểm tra tiền khách đưa ≥ tổng tiền, tính tiền thối; **Thẻ / Chuyển khoản mô phỏng**: sinh mã tham chiếu; cả hai hỗ trợ cờ giả lập thất bại cho `BR-07`). Nếu rẽ nhánh `if/else` trong luồng bán hàng, việc thêm phương thức mới sẽ phải sửa trực tiếp mã lõi, vi phạm nguyên tắc Đóng/Mở (OCP).
- **Lý do lựa chọn mẫu:** Salespoint cung cấp lớp dữ liệu `PaymentMethod` (`Cash`) nhưng không đóng gói quy trình xác thực/mô phỏng quầy thu ngân. **Strategy** tách mỗi phương thức thành một lớp độc lập, dễ kiểm thử đơn vị và mở rộng sạch.
- **Các lớp tham gia & trách nhiệm:**
  - `SimulatedPaymentStrategy` *(Strategy interface)*: `supports(PaymentType)` và `process(MonetaryAmount, CheckoutRequest)`.
  - `CashPaymentStrategy` *(ConcreteStrategy)*: kiểm tra `cashReceived`, tính tiền thối, xử lý `simulateFail`, trả về `Cash`.
  - `CardTransferPaymentStrategy` *(ConcreteStrategy)*: sinh `referenceCode`, xử lý `simulateFail`, trả về `CardTransferPaymentMethod`.
  - `SalesCheckoutFacade` *(Context)*: nhận danh sách chiến lược qua Spring DI và chọn chiến lược khớp `PaymentType`.
- **Vị trí áp dụng:** Gói `sales.payment` và `sales.SalesCheckoutFacade`.

#### 4.2.2. Facade Pattern — Điều phối giao dịch bán hàng tại quầy (`sales`)

- **Vấn đề thiết kế cần giải quyết:** Một lượt bán hàng (`UC-06`, `UC-08`) cần phối hợp đồng thời `ToyCatalogRepository`, `InventoryService` (khóa đồng thời `BR-15`), `OrderManagement`, `Cart` và `SimulatedPaymentStrategy`. Nếu Controller gọi rời rạc từng thành phần, Controller sẽ ôm nghiệp vụ (`NFR-05`) và dễ mất nhất quán giao dịch.
- **Lý do lựa chọn mẫu:** **Facade** gói gọn toàn bộ trình tự nghiệp vụ sau một giao diện duy nhất chạy trong `@Transactional`, giúp Controller mỏng và bảo toàn tính nguyên tử (`BR-07`).
- **Các lớp tham gia & trách nhiệm:**
  - `SalesCheckoutFacade` *(Facade)*: cung cấp `addToCart`, `updateQuantity`, `removeItem`, `checkout`.
  - *Hệ thống con (Subsystems):* `ToyCatalogRepository`, `InventoryService`, `OrderManagement`, `Cart`, `SimulatedPaymentStrategy`.
  - `PosController` *(Client)*: tiếp nhận request, gọi `SalesCheckoutFacade` và chọn view Thymeleaf.
- **Vị trí áp dụng:** Gói `sales` (`SalesCheckoutFacade` phục vụ `PosController`).

#### 4.2.3. Các mẫu không tự cài đặt lại (Anti-Over-Engineering — Mục 8.4)

- **Singleton thủ công:** Spring IoC đã quản lý bean Service/Facade/Strategy dạng singleton mặc định.
- **Observer thủ công:** Salespoint đã tích hợp sự kiện miền trừ tồn khi đơn hoàn tất; chỉ sử dụng và giải thích.
- **State Pattern tự viết / mẫu khởi tạo hay bọc chồng tầng phức tạp:** `OrderStatus` đã được Salespoint `OrderManagement` quản lý chặt (4 trạng thái cố định); cửa hàng không có yêu cầu giảm giá chồng tầng nên không bổ sung mẫu thừa thãi.

### 4.3. Sơ đồ Tuần tự (Sequence Diagrams)

#### A. Luồng bán hàng và thanh toán mô phỏng (`UC-06` / `UC-08`)

![Sơ đồ tuần tự luồng bán hàng — OOSD_ChildStore](../uml/sequence/seq_sales_checkout.png)

*Hình 5. Sequence Diagram cho luồng bán hàng tại quầy và thanh toán mô phỏng.* [Mã PlantUML](../uml/sequence/seq_sales_checkout.puml)

- **Điểm kiểm chứng:** Tính lại tổng tiền từ giá niêm yết (`BR-04`) → tạo `Order` (`OPEN`, đóng băng đơn giá `BR-08`) → khóa & kiểm tra trạng thái `ACTIVE` + tồn kho (`BR-02`, `BR-15`) → nhánh lỗi thiếu tồn/ngừng bán chuyển `CANCELED`, commit dấu vết nhưng giữ nguyên tồn và giỏ → nhánh hợp lệ gọi `SimulatedPaymentStrategy.process(...)` → nhánh giả lập thất bại chuyển `CANCELED` (không trừ tồn, giữ giỏ) → nhánh thành công `payOrder` (`PAID`) → `completeOrder` (`COMPLETED`, trừ tồn kho) → `Cart.clear()` → PRG hiển thị hóa đơn.

#### B. Luồng nhập thêm hàng và cập nhật cảnh báo (`UC-11` / `FR-06` / `EX-03`)

![Sơ đồ tuần tự luồng nhập thêm hàng — OOSD_ChildStore](../uml/sequence/seq_stock_import.png)

*Hình 6. Sequence Diagram cho luồng nhập thêm hàng và cập nhật cảnh báo sắp hết hàng.* [Mã PlantUML](../uml/sequence/seq_stock_import.puml)

- **Điểm kiểm chứng:** `SecurityFilter` chặn `403 Forbidden` nếu không có `ROLE_MANAGER` → kiểm tra sản phẩm tồn tại và `quantity >= 1` (nhánh lỗi giữ nguyên tồn, không tạo phiếu) → nhánh hợp lệ thực hiện cộng dồn `UniqueInventoryItem` + lưu `StockImportRecord` bất biến trong cùng transaction → tính lại danh sách cảnh báo `EX-03`.

<a id="44-state-machine"></a>

### 4.4. Sơ đồ Trạng thái (State Machine Diagram)

#### A. Vòng đời đơn hàng (`OrderStatus` — `BR-10`)

![Sơ đồ trạng thái đơn hàng — OOSD_ChildStore](../uml/state/order_state_diagram.png)

*Hình 7. Sơ đồ trạng thái vòng đời đơn hàng chuẩn UML 2.5.* [Mã PlantUML](../uml/state/order_state_diagram.puml)

| Chuyển trạng thái | Sự kiện / Điều kiện canh gác | Ảnh hưởng tồn kho |
| :--- | :--- | :--- |
| `[*]` → `OPEN` | Khởi tạo đơn `[giỏ hàng không rỗng]` | Chưa trừ |
| `OPEN` → `PAID` | Xác nhận thanh toán `[đủ tồn kho, hàng đang bán và thanh toán thành công]` | Chưa trừ (giữ khóa) |
| `OPEN` → `CANCELED` | Kiểm tra không đạt `[thiếu tồn kho / hàng ngừng kinh doanh]` hoặc thanh toán mô phỏng thất bại | **Không trừ** |
| `PAID` → `COMPLETED` | Hoàn tất giao dịch qua `OrderManagement.completeOrder(...)` | **Trừ đúng số lượng đã bán** |

#### B. Vòng đời sản phẩm (`ProductStatus` — `BR-12`, `BR-14`)

| Trạng thái | Chuyển đổi hợp lệ | Tác động nghiệp vụ |
| :---: | :--- | :--- |
| `ACTIVE` | `[*]` → `ACTIVE` · `DISCONTINUED` → `ACTIVE` | Hiển thị trên danh mục bán hàng, được thêm vào giỏ và xét cảnh báo `EX-03`. |
| `DISCONTINUED` | `ACTIVE` → `DISCONTINUED` | Ẩn khỏi màn hình bán hàng, chặn thêm vào giỏ mới, loại khỏi cảnh báo `EX-03`, giữ nguyên trên hóa đơn cũ (`BR-08`). |

---

<a id="5-interface-api"></a>

## 5. Thiết kế Giao tiếp & Giao diện (Interface & API Design)

### 5.1. Đặc tả Hợp đồng HTTP MVC, Form DTO & View

> Ứng dụng sử dụng **Spring MVC + Thymeleaf (SSR)** kèm cơ chế **PRG (`302`)**. Không cung cấp REST JSON API công khai. Mọi request `POST` **bắt buộc `_csrf` token** (thiếu/sai trả `403`).

#### 1. `AuthController` & Tuyến Bảo mật

| Method & URL | Quyền (`BR-09`) | CSRF | Params / DTO | Status | View / Redirect |
| :--- | :---: | :---: | :--- | :---: | :--- |
| `GET /` | Đã đăng nhập | — | — | `200` / `302` | Chuyển trang chính theo vai trò (chưa đăng nhập → `/login`) |
| `GET /login` | `permitAll` | — | `?error`, `?logout`, `?expired` | `200` / `302` | `auth/login.html` |
| `POST /login` | `permitAll` | **Có** | `username`, `password` | `302` / `403` | Đúng → `/catalog` (`STAFF`) hoặc `/products` (`MANAGER`); sai → `/login?error` |
| `POST /logout` | Đã đăng nhập | **Có** | — | `302` / `403` | Hủy phiên & giỏ tạm → `/login?logout` |

#### 2. `ProductController` (`FR-03`, `FR-04`, `EX-04`)

| Method & URL | Quyền | CSRF | Params / DTO | Status | View / Redirect |
| :--- | :---: | :---: | :--- | :---: | :--- |
| `GET /catalog` | `STAFF`, `MANAGER` | — | `ToyFilter` (`keyword`, `category`, `brand`, `targetAge`, `filterMinAge`, `filterMaxAge`) | `200` / `400` | `catalog/list.html` (chỉ `ACTIVE`; lọc tuổi âm / min > max → `400`) |
| `GET /catalog/{id}` | `STAFF`, `MANAGER` | — | `{id}` (`UUID`) | `200` / `404` | `catalog/detail.html` |
| `GET /products` | `MANAGER` | — | `ToyFilter` + `status` | `200` / `403` | `catalog/manage.html` (cả `ACTIVE` & `DISCONTINUED`) |
| `GET /products/new` | `MANAGER` | — | — | `200` / `403` | `catalog/form.html` |
| `POST /products` | `MANAGER` | **Có** | `ProductForm` | `302` / `400` / `403` | Hợp lệ → `302 /products`; trùng SKU/lỗi → `400` |
| `GET /products/{id}/edit` | `MANAGER` | — | `{id}` | `200` / `404` / `403` | `catalog/form.html` |
| `POST /products/{id}` | `MANAGER` | **Có** | `ProductForm` | `302` / `400` / `404` / `403` | Hợp lệ → `302 /products`; lỗi → `400` |
| `POST /products/{id}/discontinue` | `MANAGER` | **Có** | `{id}` | `302` / `404` / `403` | Xóa mềm `DISCONTINUED` → `302 /products` |
| `POST /products/{id}/reactivate` | `MANAGER` | **Có** | `{id}` | `302` / `404` / `403` | Mở bán lại `ACTIVE` → `302 /products` |

#### 3. `InventoryController` (`FR-05`, `FR-06`, `EX-03`)

| Method & URL | Quyền | CSRF | Params / DTO | Status | View / Redirect |
| :--- | :---: | :---: | :--- | :---: | :--- |
| `GET /inventory` | `STAFF`, `MANAGER` | — | `keyword` | `200` | `inventory/list.html` (Quản lý thấy thêm ngưỡng & mức cảnh báo) |
| `GET /inventory/import` | `MANAGER` | — | `productId` *(tùy chọn)* | `200` / `403` | `inventory/import.html` |
| `POST /inventory/import` | `MANAGER` | **Có** | `StockImportForm` (`productId`, `quantity`, `note`) | `302` / `400` / `404` / `403` | Hợp lệ → `302 /inventory`; `quantity <= 0` → `400` |
| `GET /inventory/imports` | `MANAGER` | — | `keyword` | `200` / `403` | `inventory/imports.html` (lịch sử `StockImportRecord` mới nhất trước) |
| `GET /inventory/alerts` | `MANAGER` | — | — | `200` / `403` | `inventory/alerts.html` (`EX-03`: ưu tiên *Hết hàng* trên *Sắp hết hàng*) |

#### 4. `PosController` (`FR-07` – `FR-11`)

| Method & URL | Quyền | CSRF | Params / DTO | Status | View / Redirect |
| :--- | :---: | :---: | :--- | :---: | :--- |
| `GET /pos/cart` | `STAFF`, `MANAGER` | — | — | `200` | `pos/cart.html` (giỏ, tổng `VND`, chọn `CASH` / `CARD_TRANSFER`) |
| `POST /pos/cart/items` | `STAFF`, `MANAGER` | **Có** | `productId`, `quantity` | `302` / `400` / `403` | Cộng dồn nếu trùng; `DISCONTINUED` hoặc `qty <= 0` → `400` |
| `POST /pos/cart/items/{id}` | `STAFF`, `MANAGER` | **Có** | `{id}`, `quantity` | `302` / `400` | Cập nhật số lượng dòng hàng |
| `POST /pos/cart/items/{id}/remove` | `STAFF`, `MANAGER` | **Có** | `{id}` | `302` | Xóa dòng hàng khỏi giỏ |
| `POST /pos/cart/clear` | `STAFF`, `MANAGER` | **Có** | — | `302` | Làm trống toàn bộ giỏ hàng |
| `POST /pos/checkout` | `STAFF`, `MANAGER` | **Có** | `CheckoutRequest` (`paymentType`, `cashReceived`, `simulateFail`) | `302` / `400` / `409` | Thành công → `302 /orders/{id}`; lỗi thanh toán/dữ liệu → `400` (giữ giỏ); thiếu tồn/ngừng bán → `409` (giữ giỏ) |

#### 5. `OrderController` (`FR-12`)

| Method & URL | Quyền | CSRF | Params / DTO | Status | View / Redirect |
| :--- | :---: | :---: | :--- | :---: | :--- |
| `GET /orders` | `STAFF`, `MANAGER` | — | `page`, `size` (mặc định `20`) | `200` | `order/list.html` (`STAFF`: chỉ đơn mình; `MANAGER`: toàn bộ) |
| `GET /orders/{id}` | `MANAGER` hoặc chủ đơn | — | `{id}` | `200` / `403` / `404` | `order/detail.html` (khác chủ → `403`; không có → `404`) |

#### Đặc tả tóm tắt các Form DTO cốt lõi

| Form DTO | Các trường & Ràng buộc chính |
| :--- | :--- |
| **`ProductForm`** | `sku` (3–30 ký tự, duy nhất, in hoa) · `name` (2–150) · `priceVnd` (`> 0`) · `category` (`ToyCategory`) · `brand` (≤ 80, không rỗng) · `minAge` (`>= 0`) · `maxAge` (`null` hoặc `>= minAge`) · `lowStockThreshold` (`>= 0`, mặc định `5`) · `initialStock` (`>= 0`, mặc định `0`) · `material`, `safetyWarning`, `description`. |
| **`ToyFilter`** | `keyword` (tên/SKU) · `category` · `brand` · `targetAge` (`>= 0`) · `filterMinAge`, `filterMaxAge` (`filterMinAge <= filterMaxAge`) · `status` (chỉ Quản lý). |
| **`StockImportForm`** | `productId` (bắt buộc, tồn tại) · `quantity` (nguyên `>= 1`) · `note` (tùy chọn, ≤ 255). |
| **`CheckoutRequest`** | `paymentType` (`CASH` \| `CARD_TRANSFER`) · `cashReceived` (tùy chọn cho `CASH`; nếu nhập phải `>= totalVnd`) · `simulateFail` (`boolean`, mặc định `false` — phục vụ kiểm thử `BR-07`). |

### 5.2. Tham chiếu UI/UX (UI/UX Reference)

*(Để trống — sẽ bổ sung sau khi nhóm hoàn thiện wireframe / thiết kế giao diện chi tiết.)*

---

<a id="6-nfr-cross-cutting"></a>

## 6. Yếu tố Phi chức năng & Dùng chung (Non-Functional & Cross-Cutting Concerns)

### 6.1. Bảo mật (Security — `NFR-02`, `NFR-03`, `QR-04`)

1. **Phòng thủ 03 lớp độc lập:**
   - *Lớp 1 — URL Rules (`SecurityConfig`):* Chặn cứng `/products/**`, `/inventory/import`, `/inventory/imports`, `/inventory/alerts` chỉ cho `ROLE_MANAGER`; mặc định `.anyRequest().authenticated()`.
   - *Lớp 2 — Method Security (`@EnableMethodSecurity` + `@PreAuthorize`):* Bảo vệ thêm ở tầng Controller/Service.
   - *Lớp 3 — Ownership Check (`FR-12`):* `OrderQueryService` xác minh `order.userAccountIdentifier == currentUser.id` đối với `ROLE_STAFF` (`403` nếu khác chủ).
2. **Xác thực & Phiên:** Mật khẩu băm **BCrypt** qua Salespoint `UserAccountManagement`; thông báo lỗi đăng nhập chung không tiết lộ tên tài khoản tồn tại hay không; `changeSessionId()` chống session fixation; `JSESSIONID` `HttpOnly` (`30m`); bắt buộc `_csrf` trên mọi biểu mẫu `POST`.
3. **Bảo vệ bí mật:** Không commit mật khẩu thật, khóa bí mật hay dữ liệu cá nhân lên Git (`CON-04`); nạp qua `.env` / biến môi trường.

### 6.2. Hiệu năng, Đồng thời & Khả năng mở rộng (`PER-01`–`03`, `QR-02`, `QR-03`)

- **Tắt `spring.jpa.open-in-view: false`:** Mọi dữ liệu hiển thị được ánh xạ sang DTO trong giao dịch Service, tránh giữ kết nối DB kéo dài và lỗi `LazyInitializationException`.
- **Phân trang & Chỉ mục:** Phân trang `20` đơn/trang kèm bộ chỉ mục PostgreSQL tại [Mục 3.2](#32-data-dictionary) để đáp ứng `≤ 1s` tìm/lọc và `≤ 2s` thanh toán với ≥ 500 sản phẩm và ≥ 5.000 đơn hàng.
- **Chống bán vượt tồn kho & chống Deadlock (`BR-15`):** `InventoryService.lockAndCheckStock` khóa bản ghi `UniqueInventoryItem` theo thứ tự **`productId` tăng dần** (dùng `PESSIMISTIC_WRITE` và/hoặc cột `version`), bảo đảm khi 02 nhân viên cùng bán món còn `1` đơn vị chỉ có `1` đơn thành công và tồn kho không bao giờ âm.

### 6.3. Xử lý Lỗi & Ghi Log (Error Handling & Logging)

| Ngoại lệ / Tình huống | HTTP Status | Xử lý UX & Tác động dữ liệu |
| :--- | :---: | :--- |
| Lỗi dữ liệu đầu vào (`InvalidProductException`, `DuplicateSkuException`, `InvalidImportQuantityException`, `InvalidAgeFilterException`, `InvalidCartQuantityException`) | `400` | Giữ dữ liệu form/giỏ không lỗi, hiển thị thông báo tiếng Việt rõ trường vi phạm; không đổi DB. |
| Lỗi thanh toán mô phỏng (`simulateFail = true` hoặc tiền khách đưa < tổng đơn) | `400` | Ghi đơn `CANCELED` để đối soát, giữ nguyên giỏ hàng và tồn kho; thông báo lý do rõ ràng (`BR-07`). |
| Thiếu tồn kho / sản phẩm `DISCONTINUED` / xung đột đồng thời (`InsufficientStockException`, `ProductDiscontinuedException`) | `409` | Ghi đơn `CANCELED` trong transaction, không trừ tồn; nêu rõ tên sản phẩm & số tồn còn lại, giữ nguyên giỏ. |
| Vi phạm quyền / CSRF (`AccessDeniedException`, `InvalidCsrfTokenException`) | `403` | Render `templates/error/403.html`; không đổi dữ liệu. |
| Không tìm thấy sản phẩm / đơn hàng | `404` | Render `templates/error/404.html`. |
| Lỗi hệ thống không mong đợi | `500` | Rollback transaction, render `templates/error/500.html` thông báo chung, **không lộ stack trace**. |

- Các nhánh từ chối nghiệp vụ sau khi tạo `OPEN` là kết quả checkout có kiểm soát: Facade hủy đơn và hoàn tất transaction để giữ `CANCELED`, rồi mới trả lỗi hiển thị cho Controller. Chỉ lỗi hệ thống bất ngờ mới rollback transaction này.
- **Ghi log (SLF4J / Logback, múi giờ `UTC+7`):** `INFO` cho khởi tạo mẫu, nhập kho (`importCode`, `sku`, `quantity`, `performedBy`), chốt đơn (`orderCode`, `paymentType`, `totalVnd`); `WARN` cho truy cập trái quyền `403`, thiếu tồn kho, lỗi nhập liệu; `ERROR` cho lỗi `500` (stack trace chỉ ghi trên máy chủ). **Cấm ghi log:** `password`, `JSESSIONID`, giá trị `DB_PASSWORD` / `CHILDSTORE_SEED_*_PASSWORD`.

---

<a id="7-decisions-constraints"></a>

## 7. Quyết định Thiết kế & Ràng buộc (Design Decisions & Constraints)

<a id="71-constraints"></a>

### 7.1. Ràng buộc hệ thống & Kế hoạch khởi tạo mã nguồn (`INIT-01`..`INIT-08`)

#### A. Ràng buộc kỹ thuật (`CON-01` – `CON-06`)

- **Ngôn ngữ & Framework:** Java 25, Spring Boot 4.1.1, **Salespoint Framework 11.0.0** (`CON-01`).
- **Giao diện & CSDL:** Spring MVC + Thymeleaf (`CON-02`), **PostgreSQL** qua `docker-compose.yml` hoặc cục bộ (`CON-03`).
- **Tái sử dụng Framework:** Không xây dựng lại `Catalog`, `Inventory`, `Orders`, `User Accounts` (`CON-04`).
- **Quy chuẩn mã nguồn & hồ sơ:** Phân tầng sạch, Javadoc cho lớp/phương thức nghiệp vụ chính, không lưu mật khẩu thật lên Git (`CON-05`), sơ đồ UML vẽ bằng PlantUML và báo cáo xuất PDF (`CON-06`).

#### B. Khởi tạo mã nguồn và các hạng mục triển khai tiếp theo

| Mã | Hạng mục cài đặt | Tệp / Gói mục tiêu | Truy vết SRS |
| :---: | :--- | :--- | :---: |
| **`INIT-01`** | Đã tạo Maven Wrapper, project Spring Boot + Salespoint, cấu hình PostgreSQL, `.env.example` và `application.yml` (`open-in-view: false`). | `pom.xml`, `mvnw.cmd`, `docker-compose.yml`, `application.yml` | `CON-01`–`CON-03`, `QR-08` |
| **`INIT-02`** | `SecurityConfig` (03 lớp bảo mật, CSRF, BCrypt, trang `403`) & `DataInitializer` (tài khoản mẫu + ~15–20 đồ chơi 03 nhóm). | `config/` | `FR-01`, `FR-02`, `QR-04` |
| **`INIT-03`** | Mô hình `ToyProduct`, `ToyCatalogRepository`, `ProductService`, `ProductController` (xóa mềm, lọc `EX-04`). | `catalog/` | `FR-03`, `FR-04`, `EX-04` |
| **`INIT-04`** | `StockImportRecord`, `StockImportRepository`, `InventoryService` (khóa `BR-15`, cảnh báo `EX-03`), `InventoryController`. | `inventory/` | `FR-05`, `FR-06`, `EX-03` |
| **`INIT-05`** | Cụm **Strategy** thanh toán (`SimulatedPaymentStrategy`, `CashPaymentStrategy`, `CardTransferPaymentStrategy`, `CardTransferPaymentMethod`). | `sales/payment/` | `FR-09`, `QR-06` |
| **`INIT-06`** | `SalesCheckoutFacade` (**Facade**) & `PosController` (giỏ phiên, tính lại giá server-side, checkout nguyên tử). | `sales/` | `FR-07`–`FR-11`, `BR-01`–`BR-08` |
| **`INIT-07`** | `OrderQueryService` (kiểm tra ownership `FR-12`) & `OrderController`. | `order/` | `FR-12`, `BR-09` |
| **`INIT-08`** | Giao diện Thymeleaf + `GlobalExceptionHandler` + Bộ kiểm thử tự động JUnit 5 / MockMvc (bao phủ 06 kịch bản Mục 10.2 + `EX-03`, `EX-04`, đồng thời `BR-15`). | `templates/`, `exception/`, `src/test/` | `NFR-01`, `NFR-07`, `QR-07` |

### 7.2. Hồ sơ Quyết định Kiến trúc — ADR (Architecture Decision Records)

| Mã ADR | Quyết định | Bối cảnh & Lựa chọn | Phương án bị loại / Đánh đổi | Truy vết |
| :---: | :--- | :--- | :--- | :---: |
| **`ADR-01`** | **Layered Modular Monolith + 04 mô-đun Salespoint** | Quy mô 01 cửa hàng, yêu cầu tái sử dụng Salespoint (Mục 9); tổ chức 05 Controller mỏng, 04 phân hệ nghiệp vụ trong 01 JAR. | *Loại:* Microservices, REST SPA tách biệt (phức tạp vượt quy mô). | `CON-01`, `CON-04`, `NFR-05` |
| **`ADR-02`** | **02 vai trò nội bộ; Quản lý được hỗ trợ bán hàng** | `ROLE_STAFF` bán tại quầy và chỉ xem đơn của mình; `ROLE_MANAGER` quản trị + xem toàn bộ đơn + hỗ trợ bán khi đông khách. | *Loại:* Thêm tác nhân Khách hàng mua online (ngoài phạm vi đề bài). | `FR-01`, `FR-02`, `FR-12` |
| **`ADR-03`** | **PostgreSQL làm CSDL chính (Docker Compose / cục bộ)** | Lưu bền vững chuẩn ACID, đáp ứng kiểm thử đồng thời thực tế; test tự động dùng H2 in-memory / Testcontainers. | *Loại:* Lưu file tạm cục bộ làm CSDL chính theo lựa chọn nhóm. | `CON-03`, `NFR-04`, `QR-03` |
| **`ADR-04`** | **Xóa mềm `ACTIVE` / `DISCONTINUED` & khoảng tuổi `minAge`–`maxAge`** | Không mất dữ liệu đơn cũ (`BR-12`); hỗ trợ `maxAge = null` biểu thị `12+`, lọc linh hoạt theo tuổi cụ thể hoặc khoảng giao nhau. | *Loại:* Xóa cứng `DELETE` hoặc enum nhóm tuổi cố định kém linh hoạt. | `FR-04`, `EX-04`, `BR-11`, `BR-12` |
| **`ADR-05`** | **Ngưỡng cảnh báo `EX-03` riêng từng sản phẩm (mặc định `5`)** | Linh hoạt giữa đồ chơi lắp ráp giá trị cao và đồ chơi phổ thông; loại trừ hàng `DISCONTINUED`. | *Loại:* Một ngưỡng cứng duy nhất toàn cửa hàng. | `EX-03`, `BR-14` |
| **`ADR-06`** | **Strategy Pattern cho 02 phương thức thanh toán mô phỏng** | Tách logic `CASH` và `CARD_TRANSFER` kèm giả lập lỗi `BR-07`; dễ thêm phương thức mới không sửa luồng bán. | *Loại:* `if/else` cứng trong lớp điều phối bán hàng. | `FR-09`, `QR-06`, Câu #10 |
| **`ADR-07`** | **Facade Pattern + Transaction nguyên tử & Khóa chống âm kho** | `SalesCheckoutFacade` giữ Controller mỏng và bảo đảm khóa `UniqueInventoryItem` theo `productId` tăng dần chống bán vượt tồn (`BR-15`). | *Loại:* Để Controller gọi trực tiếp nhiều mô-đun Salespoint rời rạc. | `FR-07`–`FR-11`, `BR-07`, `BR-15` |
| **`ADR-08`** | **Đóng băng snapshot đơn hàng, `BIGINT` VND & Không lưu `CART` trong DB** | Bảo toàn hóa đơn cũ (`BR-08`), loại sai số làm tròn dấu phẩy động, giữ `CART` nhẹ trong `HttpSession` (xóa khi logout/hoàn tất). | *Loại:* Join trực tiếp giá hiện tại từ `TOY_PRODUCT`; dùng `float`/`double`. | `FR-08`, `FR-10`, `BR-04`, `BR-08` |
