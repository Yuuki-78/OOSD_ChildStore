# Bộ Tài Liệu Yêu Cầu Phần Mềm (D01) — Đề Tài 16

Thư mục này chứa tài liệu **Đặc tả Yêu cầu Phần mềm (`D01`)** cho dự án **OOSD_ChildStore — Quản lý cửa hàng đồ chơi trẻ em** (*Đồ chơi lắp ráp, búp bê, trò chơi giáo dục*), được biên soạn theo chuẩn **IEEE Std 830-1998** (kết hợp quy chuẩn câu yêu cầu **ISO/IEC/IEEE 29148:2018** và mô hình chất lượng **ISO/IEC 25010**).

## 1. Tài liệu chính

| Tệp | Mô tả |
| :--- | :--- |
| **[SRS.md](SRS.md)** | **Tài liệu SRS duy nhất và đầy đủ** (sẵn sàng xuất PDF để nộp sản phẩm `D01`), viết theo góc nhìn **Khách hàng (Chủ cửa hàng đồ chơi)** — dễ đọc, dễ kiểm tra nghiệm thu, và gom toàn bộ ràng buộc kỹ thuật (**Salespoint Framework**, **Spring MVC + Thymeleaf**, **PostgreSQL**) gọn gàng vào Mục 2.4, Mục 3.6 và Phụ lục A. |

## 2. Cấu trúc nhanh của `SRS.md`

- **Thông tin kiểm soát tài liệu & Lịch sử phiên bản**
- **1. Giới thiệu:** Mục đích, phạm vi trong/ngoài dự án (`EX-03`, `EX-04`), bảng thuật ngữ dễ hiểu, tài liệu tham khảo.
- **2. Mô tả tổng quan:** Bối cảnh sản phẩm, **Sơ đồ Use Case tổng quan (PlantUML nhúng PNG)** & danh sách `UC-01` – `UC-13`, đặc điểm 02 vai trò & ma trận phân quyền, ràng buộc chung, giả định (`AS-01` – `AS-14`).
- **3. Các yêu cầu cụ thể:** Giao diện bên ngoài (`UI`), yêu cầu chức năng viết chuẩn *"Hệ thống phải..."* (`FR-01` – `FR-12`, `EX-03`, `EX-04`), **đặc tả chi tiết toàn bộ 13 Use Case (`UC-01` – `UC-13`) theo bảng mẫu chuẩn 10 mục**, yêu cầu hiệu năng (`PER`), **Sơ đồ lớp phân tích mức SRS (PlantUML nhúng PNG)** & dữ liệu logic, 15 quy tắc nghiệp vụ (`BR-01` – `BR-15`) & **Sơ đồ trạng thái đơn hàng (PlantUML nhúng PNG)**, ràng buộc thiết kế (`CON-01` – `CON-06`), và thuộc tính chất lượng (`NFR-01` – `NFR-07`, `QR-01` – `QR-08`).
- **Phụ lục A / B / C:** Phân định trách nhiệm với Salespoint Framework, ma trận truy vết kiểm thử/nghiệm thu (RTM) và đối chiếu câu hỏi bảo vệ đồ án.

## 3. Quy ước mã định danh

| Tiền tố | Ý nghĩa | Phạm vi |
| :--- | :--- | :--- |
| **`FR-xx`** | Yêu cầu chức năng bắt buộc (giữ nguyên mã đề bài) | `FR-01` – `FR-12` |
| **`UC-xx`** | Ca sử dụng (Use Case) — mô tả mục tiêu người dùng với hệ thống | `UC-01` – `UC-13` |
| **`EX-xx`** | Chức năng mở rộng đã chọn (giới hạn tối đa 02) | `EX-03`, `EX-04` |
| **`BR-xx`** | Quy tắc nghiệp vụ (10 cốt lõi + 05 đặc thù Đề tài 16) | `BR-01` – `BR-15` |
| **`UI-xx`** / **`PER-xx`** | Yêu cầu giao diện người dùng và hiệu năng (chuẩn IEEE) | `UI-01` – `UI-04`, `PER-01` – `PER-03` |
| **`NFR-xx`** | Yêu cầu phi chức năng cốt lõi (giữ nguyên mã đề bài) | `NFR-01` – `NFR-07` |
| **`QR-xx`** | Chỉ tiêu chất lượng định lượng (ISO/IEC 25010) | `QR-01` – `QR-08` |
| **`CON-xx`** | Ràng buộc công nghệ, thiết kế và quy định nộp bài | `CON-01` – `CON-06` |

## 4. Nguồn đối chiếu và bước tiếp theo

- **Đề bài gốc:** [do_an_quan_ly_ban_hang_salespoint.md](../req_base/do_an_quan_ly_ban_hang_salespoint.md).
- **Các sơ đồ PlantUML đã hoàn thiện và nhúng trong `SRS.md`:**
  - Use Case Diagram: [usecase_diagram.puml](../uml/usecase/usecase_diagram.puml) | [usecase_diagram.png](../uml/usecase/usecase_diagram.png)
  - Analysis Class Diagram (mức SRS): [analysis_class_diagram.puml](../uml/class/analysis_class_diagram.puml) | [analysis_class_diagram.png](../uml/class/analysis_class_diagram.png)
  - Order State Diagram: [order_state_diagram.puml](../uml/state/order_state_diagram.puml) | [order_state_diagram.png](../uml/state/order_state_diagram.png)
- **Bước tiếp theo (Mục 13 đề bài):** Hoàn thiện các sơ đồ thiết kế còn lại trong hồ sơ UML bằng PlantUML (`D02`, lưu tại `docs/uml/`): 02 Sequence Diagram, Design Class Diagram và Component Diagram.
