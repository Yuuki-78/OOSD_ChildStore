# Checklist Kiểm thử - Trang Châu

Checklist tổng được tách theo parent Jira để tránh lẫn giữa 2 lane.

## Lane A - SCRUM-24 / US-06.1

- Parent: `SCRUM-24`
- Mục tiêu: Kiểm thử tích hợp End-to-End các luồng nghiệp vụ liên phân hệ.
- Subtask:
  - `SCRUM-70` - `SalesEndToEndIntegrationTest`
  - `SCRUM-71` - `BusinessInvariantIntegrationTest`
- Checklist chi tiết: [SCRUM-24_CHECKLIST.md](SCRUM-24_CHECKLIST.md)

## Lane B - SCRUM-25 / US-06.2

- Parent: `SCRUM-25`
- Mục tiêu: Kiểm thử bảo mật, phân quyền 3 lớp và chống giả mạo CSRF.
- Subtask:
  - `SCRUM-72` - `SecurityAccessMatrixIntegrationTest`
  - `SCRUM-73` - `SecurityHardeningAndErrorSafetyTest`
- Checklist chi tiết: [SCRUM-25_CHECKLIST.md](SCRUM-25_CHECKLIST.md)

## Quy tắc phân biệt

- Không dùng `SCRUM-24/25` làm tên test class.
- Test class thuộc subtask con:
  - `SCRUM-70` -> `SalesEndToEndIntegrationTest`
  - `SCRUM-71` -> `BusinessInvariantIntegrationTest`
  - `SCRUM-72` -> `SecurityAccessMatrixIntegrationTest`
  - `SCRUM-73` -> `SecurityHardeningAndErrorSafetyTest`
- Commit riêng từng subtask.
- Chỉ mark Done khi test class pass và acceptance criteria Jira đạt.
