# SCRUM-25 - US-06.2 Kiểm thử Bảo mật & CSRF

Parent Jira: `SCRUM-25`

Mục tiêu: kiểm thử bảo mật, phân quyền 3 lớp, CSRF, BCrypt, cookie/session và error safety.

## Subtask

| Jira | Test class | Trạng thái | Kết quả |
|---|---|---|---|
| SCRUM-72 | `SecurityAccessMatrixIntegrationTest` | In Progress | PASS - 28 test |
| SCRUM-73 | `SecurityHardeningAndErrorSafetyTest` | In Progress | PASS - 4 test |

## SCRUM-72 - SecurityAccessMatrixIntegrationTest

- [x] Anonymous route nghiệp vụ redirect `/login`.
- [x] Staff bị 403 ở manager routes.
- [x] Staff dùng được staff routes.
- [x] Manager dùng được manager routes.
- [x] POST không CSRF bị 403.
- [x] 22 route × anonymous/staff/manager.
- [x] Staff gọi trực tiếp manager inventory service bị `AccessDeniedException`.
- [x] Manager route POST có CSRF test.

Lệnh:

```powershell
.\mvnw.cmd test "-Dtest=SecurityAccessMatrixIntegrationTest"
```

## SCRUM-73 - SecurityHardeningAndErrorSafetyTest

- [x] BCrypt hash không bằng plain password.
- [x] 403 response không lộ Whitelabel/stack trace.
- [x] Unknown route không lộ Whitelabel/stack trace.
- [x] Error response dùng trang lỗi tiếng Việt.
- [x] Seed account staff hash BCrypt, không bằng plain password, matches Staff@2026.

Lệnh:

```powershell
.\mvnw.cmd test "-Dtest=SecurityHardeningAndErrorSafetyTest"
```

## Kết quả thực tế

- Ngày: 30/12/2026.
- SCRUM-72: 28 tests, 0 failure, 0 error.
- SCRUM-73: 4 tests, 0 failure, 0 error.
- Maven: `BUILD SUCCESS`.
