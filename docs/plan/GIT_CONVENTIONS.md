# Quy uoc Git va Jira cho ChildStore

## Nhanh lam viec

- `main`: nhánh ổn định, chỉ nhận code đã kiểm tra.
- `dev`: nhánh phát triển tích hợp cho giai đoạn hiện tại.
- Nhánh tính năng: `feat/<JIRA-KEY>-<mo-ta-ngan>`.
- Nhánh sửa lỗi: `fix/<JIRA-KEY>-<mo-ta-ngan>`.
- Nhánh hạ tầng: `chore/<JIRA-KEY>-<mo-ta-ngan>`.

## Dinh dang commit

Moi commit phai bat dau bang Jira Issue Key that:

```text
<JIRA-KEY> <type>(<scope>): <mo-ta-ngan>
```

Vi du:

```text
SCRUM-4 chore(git): khoi tao kho Git, gitignore va quy uoc commit Jira #done
SCRUM-6 chore(setup): khoi tao Spring Boot va cau hinh co so du lieu cuc bo #done
```

Smart Commit co the kem:

- `#in-progress`
- `#comment <noi dung>`
- `#done`

## Kiem tra truoc khi commit

Chay `git status --short --branch` va dam bao khong dua cac tep sau vao commit:

- `.env`
- `target/`
- `*.log`
- `.idea/`
- `.vscode/`
- mat khau, khoa API hoac thong tin dang nhap that
