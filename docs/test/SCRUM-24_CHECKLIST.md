# SCRUM-24 - US-06.1 Kiểm thử Tích hợp End-to-End

Parent Jira: `SCRUM-24`

Mục tiêu: kiểm thử luồng nghiệp vụ liên phân hệ từ bán hàng, cảnh báo tồn, nhập kho, thanh toán thẻ và business invariants.

## Subtask

| Jira | Test class | Trạng thái | Kết quả |
|---|---|---|---|
| SCRUM-70 | `SalesEndToEndIntegrationTest` | In Progress | PASS - 6 test |
| SCRUM-71 | `BusinessInvariantIntegrationTest` | In Progress | PASS - 5 test |

## SCRUM-70 - SalesEndToEndIntegrationTest

- [x] Staff mở catalog và cart.
- [x] Manager mở inventory alerts.
- [x] Staff không mở catalog admin.
- [x] Sale → alert → import: tồn `6 → 4 → 14`.
- [x] Alert bật khi tồn `4`, tắt sau nhập `10`.
- [x] Card checkout thành công.
- [x] Order detail hiển thị mã tham chiếu thẻ/chuyển khoản.
- [x] Full 9-step: login/context, catalog/filter, detail, cart, checkout, order, alert, import, old order.

Lệnh:

```powershell
.\mvnw.cmd test "-Dtest=SalesEndToEndIntegrationTest"
```

## SCRUM-71 - BusinessInvariantIntegrationTest

- [x] Cart quantity zero/negative bị reject.
- [x] Decimal quantity bị reject.
- [x] Cart page dùng server-calculated summary.
- [x] Discontinue product trong giỏ -> checkout 409, stock giữ nguyên.
- [x] Payment failure giữ cart/stock.
- [x] Retry payment không cần thêm lại cart.
- [x] Retry thành công -> stock giảm đúng.
- [x] BR-12: discontinue dùng soft delete, không gọi physical delete.

Lệnh:

```powershell
.\mvnw.cmd test "-Dtest=BusinessInvariantIntegrationTest"
```

## Kết quả thực tế

- Ngày: 30/12/2026.
- SCRUM-70: 6 tests, 0 failure, 0 error.
- SCRUM-71: 5 tests, 0 failure, 0 error.
- Maven: `BUILD SUCCESS`.
