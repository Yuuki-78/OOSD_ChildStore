# D07 - Minh chứng làm việc nhóm bằng Git

## Repository

- Nhánh phát triển tích hợp: `feature/childstore-sprint-0`
- Quy tắc commit: Jira key đầu commit.
- Không có trailer `Co-authored-by: Copilot` trong commit của task.

## Phân công

- Nhi: catalog, inventory, nhập kho, EX-03, EX-04.
- Châu: security, UI, giỏ hàng, thanh toán, đơn hàng, test tích hợp và tài liệu.

## Minh chứng

Chạy:

```powershell
git --no-pager log --decorate --graph --oneline
git --no-pager status --short --branch
git tag -l
```
