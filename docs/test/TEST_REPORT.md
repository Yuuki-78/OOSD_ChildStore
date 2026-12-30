# D04 - Báo cáo Kiểm thử

## 1. Phạm vi và môi trường

- Lệnh xác minh cuối: `.\mvnw.cmd -B verify`
- Database: PostgreSQL 17 native
- Database test: `childstore_it`
- Schema: `childstore`
- Profile Maven mặc định: `native-postgresql`
- Không dùng Docker, Docker Desktop, WSL2 hoặc Testcontainers.
- JaCoCo: `0.8.14`
- Java: 25
- Ngày chạy cuối: 30/12/2026

## 2. Kết quả tổng hợp thực tế

Nguồn số liệu:

- Console `./mvnw -B verify`
- `target/surefire-reports/TEST-*.xml`
- `target/site/jacoco/jacoco.xml`
- `target/site/jacoco/index.html`

| Chỉ tiêu | Kết quả thực tế |
|---|---:|
| Test classes/XML | 24 |
| Tests | 127 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Failsafe reports | 0 |
| JaCoCo Line | 85.78% |
| JaCoCo Branch | 70.16% |
| Maven result | `BUILD SUCCESS` |

Tổng test được tổng hợp từ 24 XML Surefire. `ChildStoreApplicationTests` được thêm vào Surefire bằng include `**/*Tests.java`, nên không còn bỏ sót test class plural.

## 3. Kết quả test theo class

| Test class | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| `ChildStoreApplicationTests` | 2 | 0 | 0 | 0 |
| `ProductAdminControllerTest` | 2 | 0 | 0 | 0 |
| `ProductSearchAndFilterTest` | 3 | 0 | 0 | 0 |
| `ProductServiceTest` | 4 | 0 | 0 | 0 |
| `ToyProductTest` | 2 | 0 | 0 | 0 |
| `AuthSecurityTest` | 12 | 0 | 0 | 0 |
| `DevelopmentManagerAccountInitializerTest` | 3 | 0 | 0 | 0 |
| `FormatHelperTest` | 2 | 0 | 0 | 0 |
| `GlobalExceptionHandlerTest` | 2 | 0 | 0 | 0 |
| `BusinessInvariantIntegrationTest` | 5 | 0 | 0 | 0 |
| `ConcurrentCheckoutIntegrationTest` | 2 | 0 | 0 | 0 |
| `PerformanceAndPersistenceIntegrationTest` | 1 | 0 | 0 | 0 |
| `SalesEndToEndIntegrationTest` | 6 | 0 | 0 | 0 |
| `SecurityAccessMatrixIntegrationTest` | 28 | 0 | 0 | 0 |
| `SecurityHardeningAndErrorSafetyTest` | 4 | 0 | 0 | 0 |
| `InventoryQueryAndLockTest` | 4 | 0 | 0 | 0 |
| `LowStockAlertTest` | 2 | 0 | 0 | 0 |
| `StockImportAndSeedTest` | 5 | 0 | 0 | 0 |
| `OrderQueryAndAuthorizationTest` | 7 | 0 | 0 | 0 |
| `OrderQueryHttpIntegrationTest` | 2 | 0 | 0 | 0 |
| `SimulatedPaymentStrategyTest` | 9 | 0 | 0 | 0 |
| `PosCartTest` | 9 | 0 | 0 | 0 |
| `PosCheckoutHttpIntegrationTest` | 3 | 0 | 0 | 0 |
| `SalesCheckoutTest` | 8 | 0 | 0 | 0 |

## 4. Hiệu năng và bền vững thực tế

Lần verify cuối:

| Chỉ tiêu | Dữ liệu đầu vào | Kết quả mong đợi | Kết quả thực tế |
|---|---|---|---|
| PER-01 tìm/lọc | 500 SP, 40 lượt lọc EX-04 | p95 <= 1.000 ms | p95 = 392 ms |
| PER-02 checkout | 500 SP, 5.000 đơn, 20 checkout | p95 <= 2.000 ms | p95 = 35 ms |
| BR-15 đồng thời | 2 luồng mua món còn 1 | 1 COMPLETED, 1 InsufficientStockException, tồn = 0 | PASS |
| BR-15 deadlock | 2 luồng mua chéo `[A,B]` / `[B,A]` | Cả 2 hoàn tất <= 15s, tồn giảm đúng | PASS |
| QR-03 persistence | Đơn, tồn kho, phiếu nhập sau restart context | Truy xuất đúng 100% | PASS |

`PerformanceAndPersistenceIntegrationTest` tạo 482 sản phẩm test + 18 sản phẩm seed = 500 SP, nạp 5.000 đơn bằng JDBC batch, đo 40 lượt tìm/lọc và 20 checkout. Full verify cuối in:

```text
PERF-01 search/filter p95=392 ms (limit=1000 ms)
PERF-02 checkout p95=35 ms (limit=2000 ms)
```

## 5. Đối chiếu 06 kịch bản bắt buộc

| Kịch bản bắt buộc | Test case/truy vết | Kết quả |
|---|---|---|
| 1. Đăng nhập, đăng xuất, phân quyền | `AuthSecurityTest`, `SecurityAccessMatrixIntegrationTest`, `SecurityHardeningAndErrorSafetyTest` | PASS |
| 2. Tìm kiếm/lọc/xem catalog | `ProductSearchAndFilterTest`, `SalesEndToEndIntegrationTest`, `PerformanceAndPersistenceIntegrationTest` | PASS |
| 3. Giỏ hàng và thanh toán | `PosCartTest`, `PosCheckoutHttpIntegrationTest`, `SalesCheckoutTest`, `BusinessInvariantIntegrationTest` | PASS |
| 4. Lưu đơn và tra cứu lịch sử | `SalesEndToEndIntegrationTest`, `OrderQueryAndAuthorizationTest`, `OrderQueryHttpIntegrationTest` | PASS |
| 5. Nhập kho và cảnh báo | `StockImportAndSeedTest`, `InventoryQueryAndLockTest`, `LowStockAlertTest` | PASS |
| 6. Đồng thời, hiệu năng, persistence | `ConcurrentCheckoutIntegrationTest`, `PerformanceAndPersistenceIntegrationTest` | PASS |

## 6. Đối chiếu EX-03, EX-04, BR-15

| Mã | Nội dung | Test case | Kết quả |
|---|---|---|---|
| EX-03 | Cảnh báo tồn thấp/hết hàng | `LowStockAlertTest`, `StockImportAndSeedTest` | PASS |
| EX-04 | Lọc theo nhóm/tuổi/thương hiệu/từ khóa | `ProductSearchAndFilterTest`, `PerformanceAndPersistenceIntegrationTest` | PASS |
| BR-15 | Không bán vượt tồn, không deadlock | `ConcurrentCheckoutIntegrationTest` | PASS |

## 7. Đối chiếu FR-01 đến FR-12

| Requirement | Test/truy vết | Kết quả |
|---|---|---|
| FR-01 | `AuthSecurityTest` - login/logout, CSRF, generic error, session fixation | PASS |
| FR-02 | `SecurityAccessMatrixIntegrationTest` - role URL/method matrix | PASS |
| FR-03 | `ProductSearchAndFilterTest`, `SalesEndToEndIntegrationTest` - catalog/search/filter | PASS |
| FR-04 | `SalesEndToEndIntegrationTest` - catalog/detail/full nine-step | PASS |
| FR-05 | `InventoryQueryAndLockTest`, `StockImportAndSeedTest` - tồn kho | PASS |
| FR-06 | `PosCartTest`, `PosCheckoutHttpIntegrationTest` - giỏ hàng | PASS |
| FR-07 | `SalesCheckoutTest`, `BusinessInvariantIntegrationTest` - checkout/payment | PASS |
| FR-08 | `SalesEndToEndIntegrationTest`, `BusinessInvariantIntegrationTest` - lưu đơn | PASS |
| FR-09 | `OrderQueryAndAuthorizationTest`, `OrderQueryHttpIntegrationTest` - lịch sử/ownership | PASS |
| FR-10 | `ProductServiceTest`, `ProductAdminControllerTest` - quản lý sản phẩm | PASS |
| FR-11 | `StockImportAndSeedTest`, `InventoryQueryAndLockTest` - nhập kho | PASS |
| FR-12 | `BusinessInvariantIntegrationTest`, `ProductServiceTest` - soft delete/ngừng kinh doanh | PASS |

## 8. JaCoCo

Nguồn: `target/site/jacoco/jacoco.xml` và `target/site/jacoco/index.html`.

| Counter | Missed | Covered | Total | Coverage |
|---|---:|---:|---:|---:|
| Line | 147 | 887 | 1.034 | 85.78% |
| Branch | 91 | 214 | 305 | 70.16% |

## 9. Ghi chú

- `target/failsafe-reports` không có file; integration test hiện chạy bằng Surefire với pattern `*Test.java`/`*Tests.java`.
- Không có test `@Disabled` vô lý trong bộ test cuối.
- Không dùng Docker/Testcontainers.
- Password thật không được ghi trong báo cáo này.
- Số test/coverage được lấy từ XML/HTML thật của lần verify cuối, không bịa số.
