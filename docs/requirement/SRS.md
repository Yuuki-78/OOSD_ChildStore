# ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS)

## Hệ Thống Quản Lý Cửa Hàng Đồ Chơi Trẻ Em (OOSD_ChildStore)

> Tài liệu này được biên soạn theo cấu trúc **IEEE Std 830-1998** kết hợp quy chuẩn phát biểu yêu cầu của **ISO/IEC/IEEE 29148:2018** và mô hình chất lượng **ISO/IEC 25010**, nhằm giúp **Khách hàng (Chủ cửa hàng đồ chơi trẻ em)** dễ dàng rà soát, xác nhận và nghiệm thu sản phẩm, đồng thời đáp ứng đầy đủ tiêu chí học phần **Phát triển phần mềm hướng đối tượng**.

---

## Thông tin kiểm soát tài liệu

| Thông tin | Chi tiết |
| :--- | :--- |
| **Tên tài liệu** | Đặc tả Yêu cầu Phần mềm (Software Requirements Specification — SRS) |
| **Mã sản phẩm bàn giao** | `D01` — Báo cáo yêu cầu |
| **Đề tài thực hiện** | **Đề tài số 16** — Quản lý cửa hàng đồ chơi trẻ em (*Đồ chơi lắp ráp, búp bê, trò chơi giáo dục*) |
| **Đơn vị sử dụng / Khách hàng** | Chủ cửa hàng đồ chơi trẻ em **OOSD_ChildStore** |
| **Nhóm phát triển** | Nhóm 02 sinh viên — Nguyễn Yến Nhi (`4651050189`) và Võ Trần Trang Châu (`4651050023`) (Học phần Phát triển phần mềm hướng đối tượng) |
| **Phiên bản** | `1.4` (Chuẩn hóa bảng 2 cột gọn sạch cho FR, EX, NFR, QR) |
| **Ngày phát hành** | `23/12/2026` |
| **Chuẩn biên soạn** | IEEE Std 830-1998; ISO/IEC/IEEE 29148:2018; ISO/IEC 25010 |
| **Trạng thái** | Chờ Khách hàng và Giảng viên rà soát, phê duyệt |

### Lịch sử phiên bản

| Phiên bản | Ngày | Nội dung thay đổi | Người thực hiện |
| :---: | :---: | :--- | :--- |
| `0.1` | `23/12/2026` | Thu thập yêu cầu ban đầu và tách thành 03 tệp đặc tả nội bộ theo đề tài 16. | Nhóm phát triển |
| `1.0` | `23/12/2026` | Hợp nhất và viết lại toàn bộ thành tài liệu `SRS.md` theo chuẩn **IEEE Std 830-1998**, diễn đạt theo góc nhìn Khách hàng và tách bạch ràng buộc kỹ thuật vào Mục 2.4, Mục 3.6 và Phụ lục A. | Nhóm phát triển |
| `1.1` | `23/12/2026` | Xác định danh sách 13 Use Case (`UC-01` – `UC-13`), vẽ sơ đồ Use Case chuẩn UML 2.5 bằng PlantUML (không dùng note), nhúng ảnh vào Mục `2.2.1`, bổ sung đặc tả chi tiết 03 Use Case trọng tâm (`UC-06`, `UC-10`, `UC-11`) tại Mục `3.2.6` và cập nhật Phụ lục B. | Nhóm phát triển |
| `1.2` | `23/12/2026` | Chuẩn hóa và bổ sung đặc tả chi tiết cho toàn bộ **13 Use Case (`UC-01` – `UC-13`)** theo cấu trúc bảng mẫu 10 mục tại Mục `3.2.6`, khớp 1-1 với sơ đồ Use Case và ngôn ngữ nghiệp vụ hướng Khách hàng. | Nhóm phát triển |
| `1.3` | `23/12/2026` | Vẽ bằng PlantUML (không dùng note), xuất PNG và nhúng **Sơ đồ lớp phân tích mức SRS** (*Hình 2*, Mục `3.4.1`, kèm bảng trách nhiệm các lớp nghiệp vụ) và **Sơ đồ trạng thái đơn hàng** (*Hình 3*, thay thế sơ đồ Mermaid cũ tại Mục `3.5.3`). | Nhóm phát triển |
| `1.4` | `23/12/2026` | Tinh gọn **Yêu cầu chức năng (`FR-01` – `FR-12`, `EX-03`, `EX-04`)**, **Yêu cầu phi chức năng (`NFR-01` – `NFR-07`)** và **Yêu cầu chất lượng (`QR-01` – `QR-08`)** sang định dạng bảng 2 cột (`Mã yêu cầu` và `Yêu cầu`), lược bỏ các thông tin râu ria trùng lặp; cập nhật số mục đặc tả Use Case từ `3.2.6` thành `3.2.3`. | Nhóm phát triển |
| `1.5` | `28/12/2026` | Chốt nền tảng triển khai theo project Maven: Java 25, Spring Boot 4.1.1 và Salespoint Framework 11.0.0. | Nhóm phát triển |

---

## Mục lục

- [1. Giới thiệu](#1-giới-thiệu)
- [2. Mô tả tổng quan](#2-mô-tả-tổng-quan)
  - [2.2. Tóm tắt các chức năng chính và Sơ đồ Use Case](#22-tóm-tắt-các-chức-năng-chính)
- [3. Các yêu cầu cụ thể](#3-các-yêu-cầu-cụ-thể)
  - [3.1. Yêu cầu giao diện bên ngoài](#31-yêu-cầu-giao-diện-bên-ngoài)
  - [3.2. Yêu cầu chức năng](#32-yêu-cầu-chức-năng)
    - [3.2.3. Đặc tả chi tiết các Use Case (UC-01 đến UC-13)](#323-đặc-tả-chi-tiết-các-use-case-uc-01-đến-uc-13)
  - [3.3. Yêu cầu hiệu năng](#33-yêu-cầu-hiệu-năng)
  - [3.4. Yêu cầu dữ liệu logic](#34-yêu-cầu-dữ-liệu-logic)
    - [3.4.1. Sơ đồ lớp phân tích ở mức SRS](#341-sơ-đồ-lớp-phân-tích-ở-mức-srs)
    - [3.4.2. Đặc tả dữ liệu logic và ràng buộc lưu trữ](#342-đặc-tả-dữ-liệu-logic-và-ràng-buộc-lưu-trữ)
  - [3.5. Quy tắc nghiệp vụ và vòng đời đơn hàng](#35-quy-tắc-nghiệp-vụ-và-vòng-đời-đơn-hàng)
  - [3.6. Ràng buộc thiết kế và triển khai](#36-ràng-buộc-thiết-kế-và-triển-khai)
  - [3.7. Thuộc tính chất lượng hệ thống](#37-thuộc-tính-chất-lượng-hệ-thống)
- [Phụ lục A. Phân định trách nhiệm với Salespoint Framework](#phụ-lục-a-phân-định-trách-nhiệm-với-salespoint-framework)
- [Phụ lục B. Ma trận truy vết yêu cầu và kịch bản nghiệm thu](#phụ-lục-b-ma-trận-truy-vết-yêu-cầu-và-kịch-bản-nghiệm-thu)
- [Phụ lục C. Đối chiếu các câu hỏi trọng tâm khi nghiệm thu và bảo vệ](#phụ-lục-c-đối-chiếu-các-câu-hỏi-trọng-tâm-khi-nghiệm-thu-và-bảo-vệ)

---

## 1. Giới thiệu

### 1.1. Mục đích

Tài liệu này mô tả đầy đủ, chính xác và có thể kiểm chứng toàn bộ các yêu cầu nghiệp vụ, chức năng, quy tắc vận hành, ràng buộc và tiêu chí chất lượng của **Hệ thống Quản lý Cửa hàng Đồ chơi Trẻ em (OOSD_ChildStore)**.

Tài liệu đóng vai trò là **bản thống nhất chung** giữa:
- **Chủ cửa hàng đồ chơi (Khách hàng):** Dùng để xác nhận phần mềm đáp ứng đúng thực tế bán hàng, quản lý kho và kiểm soát nhân sự tại cửa hàng trước khi xây dựng và khi nghiệm thu.
- **Đội ngũ phát triển (02 sinh viên):** Dùng làm cơ sở đầu vào cho thiết kế hướng đối tượng (`D02`), xây dựng ứng dụng (`D03`), lập kịch bản kiểm thử (`D04`) và soạn hướng dẫn sử dụng (`D05`).
- **Giảng viên đánh giá:** Dùng để đối chiếu mức độ bám sát đề bài học phần và tính nhất quán giữa yêu cầu, thiết kế và sản phẩm bàn giao.

### 1.2. Phạm vi sản phẩm

Cửa hàng **OOSD_ChildStore** chuyên kinh doanh ba nhóm đồ chơi trẻ em: **Đồ chơi lắp ráp**, **Búp bê** và **Trò chơi giáo dục**. Hiện nay, việc ghi chép hàng hóa, kiểm đếm tồn kho, tư vấn sản phẩm phù hợp với độ tuổi an toàn của trẻ và lập hóa đơn tại quầy dễ phát sinh sai sót khi làm thủ công hoặc dùng bảng tính rời rạc.

Hệ thống **OOSD_ChildStore** là ứng dụng web quản lý bán hàng tại quầy (POS nội bộ) giúp cửa hàng giải quyết triệt để các nhu cầu cốt lõi sau:

**A. Phạm vi thực hiện (Trong phạm vi dự án)**
1. Quản lý tài khoản đăng nhập và phân quyền chặt chẽ giữa **Quản lý cửa hàng** và **Nhân viên bán hàng**.
2. Quản lý danh mục đồ chơi trẻ em (xem, tìm kiếm theo tên/mã hàng; thêm mới, chỉnh sửa, ngừng kinh doanh mà không làm mất hóa đơn cũ).
3. Theo dõi số lượng tồn kho thực tế và ghi nhận phiếu nhập thêm hàng để tra cứu lại khi cần.
4. Lập giỏ hàng tại quầy, tự động tính thành tiền từng món và tổng tiền đơn hàng bằng Việt Nam Đồng (`VND`).
5. Xác nhận bán hàng bằng hình thức thanh toán mô phỏng và kiểm tra đầy đủ điều kiện hợp lệ, số lượng tồn kho trước khi chốt đơn.
6. Lưu trữ đơn hàng và chi tiết từng món hàng (giữ nguyên đơn giá tại thời điểm bán) lâu dài trong cơ sở dữ liệu.
7. Cập nhật trừ tồn kho chính xác chỉ khi đơn hàng thành công; ngăn chặn bán vượt tồn kho.
8. Tra cứu lịch sử đơn hàng đúng theo quyền hạn của từng vai trò.
9. **Chức năng mở rộng 01 (`EX-04`):** Tìm kiếm và lọc đồ chơi theo thuộc tính đặc thù của cửa hàng đồ chơi (**độ tuổi phù hợp**, **nhóm đồ chơi**, **thương hiệu**).
10. **Chức năng mở rộng 02 (`EX-03`):** Cảnh báo sớm các sản phẩm đang kinh doanh bị **hết hàng** hoặc **sắp hết hàng** theo ngưỡng riêng của từng sản phẩm.

> **Ghi chú phạm vi mở rộng:** Theo quy định của đề bài (tối đa 02 chức năng mở rộng), dự án chỉ bổ sung đúng `EX-03` và `EX-04`. Các chức năng mở rộng khác trong đề bài không thuộc phiên bản này nhằm đảm bảo độ ổn định và chất lượng tối ưu cho luồng nghiệp vụ cốt lõi.

**B. Phạm vi ngoài dự án (Không thực hiện)**
1. Cổng mua sắm trực tuyến hoặc tài khoản tự đăng ký cho khách mua lẻ bên ngoài.
2. Kết nối cổng thanh toán điện tử thật hoặc máy quẹt thẻ ngân hàng thật.
3. Quản lý giao hàng hoặc kết nối đơn vị vận chuyển.
4. Quản lý nhiều chi nhánh hoặc nhiều kho tách biệt.
5. Ứng dụng điện thoại di động riêng biệt.
6. Hệ thống kế toán tổng hợp, quản lý công nợ hoặc báo cáo thuế.
7. Quản lý nhà cung cấp và quy trình đặt mua hàng phức tạp nhiều bước duyệt.
8. Đồng bộ dữ liệu tự động với phần mềm bên thứ ba.
9. Hoàn trả hàng hoặc hủy đơn hàng sau khi đơn đã ở trạng thái **Hoàn tất**.
10. Kiến trúc phân tán phức tạp (microservices).

### 1.3. Định nghĩa, thuật ngữ và từ viết tắt

| Thuật ngữ / Viết tắt | Giải thích dễ hiểu |
| :--- | :--- |
| **Mã sản phẩm (SKU)** | Mã hàng hóa nội bộ duy nhất do cửa hàng quy định để phân biệt từng mẫu đồ chơi (ví dụ: `LAP-001`, `BUP-002`, `GD-003`). |
| **Sản phẩm ngừng kinh doanh (Xóa mềm)** | Mặt hàng cửa hàng tạm dừng hoặc ngừng bán; được chuyển sang trạng thái *Ngừng kinh doanh* thay vì xóa mất dữ liệu nhằm đảm bảo các hóa đơn cũ vẫn tra cứu được nguyên vẹn. |
| **Tồn kho** | Số lượng đơn vị sản phẩm (cái/bộ/hộp) hiện có sẵn tại cửa hàng để bán cho khách. |
| **Ngưỡng cảnh báo tồn kho** | Mức tồn kho tối thiểu do Quản lý thiết lập riêng cho từng sản phẩm (mặc định là **5**). Khi số lượng tồn xuống bằng hoặc thấp hơn mức này, hệ thống sẽ cảnh báo cần nhập thêm hàng. |
| **Độ tuổi phù hợp** | Khoảng tuổi khuyến nghị in trên bao bì đồ chơi (ví dụ: *6–12 tuổi* hoặc *12+ tuổi* nếu không giới hạn tuổi tối đa). |
| **Thanh toán mô phỏng** | Hình thức ghi nhận thanh toán giả lập phục vụ vận hành và trình diễn đồ án (Tiền mặt hoặc Thẻ/Chuyển khoản mô phỏng), không thực hiện giao dịch tiền thật qua ngân hàng. |
| **POS (Point of Sale)** | Điểm bán hàng / quầy thu ngân nội bộ nơi nhân viên thao tác bán hàng trực tiếp cho khách. |
| **SRS** | *Software Requirements Specification* — Tài liệu đặc tả yêu cầu phần mềm. |
| **`FR` / `EX`** | Mã yêu cầu chức năng bắt buộc (`FR-01` – `FR-12`) và yêu cầu chức năng mở rộng đã chọn (`EX-03`, `EX-04`). |
| **`UC`** | *Use Case* — Ca sử dụng mô tả một mục tiêu hoàn chỉnh mà người dùng thực hiện với hệ thống (`UC-01` – `UC-13`). |
| **`BR`** | *Business Rule* — Quy tắc nghiệp vụ mà phần mềm bắt buộc phải tuân thủ (`BR-01` – `BR-15`). |
| **`PER` / `NFR` / `QR`** | Mã yêu cầu hiệu năng (`PER`), yêu cầu phi chức năng cốt lõi từ đề bài (`NFR`) và yêu cầu chất lượng định lượng (`QR`). |
| **`CON`** | *Constraint* — Ràng buộc công nghệ, thiết kế và quy định bàn giao của dự án (`CON-01` – `CON-06`). |
| **Salespoint Framework** | Bộ khung phần mềm nền tảng hỗ trợ sẵn các nghiệp vụ bán hàng cơ bản (danh mục, tồn kho, đơn hàng, tài khoản) theo yêu cầu của học phần. |

### 1.4. Tài liệu tham khảo

1. **IEEE Std 830-1998**, *IEEE Recommended Practice for Software Requirements Specifications*.
2. **ISO/IEC/IEEE 29148:2018**, *Systems and software engineering — Life cycle processes — Requirements engineering* (quy chuẩn viết câu yêu cầu rõ ràng bằng mệnh đề *"Hệ thống phải..."*).
3. **ISO/IEC 25010**, *Systems and software Quality Requirements and Evaluation (SQuaRE)* (mô hình thuộc tính chất lượng sản phẩm phần mềm).
4. Đề bài gốc của học phần: [do_an_quan_ly_ban_hang_salespoint.md](../req_base/do_an_quan_ly_ban_hang_salespoint.md).
5. Bernd Bruegge và Allen H. Dutoit, *Object-Oriented Software Engineering Using UML, Patterns, and Java*, Third Edition.
6. TU Dresden — Software Technology Group, [Salespoint Framework Reference](https://st.inf.tu-dresden.de/SalesPoint/salespoint-reference.html).

### 1.5. Tổng quan cấu trúc tài liệu

- **Phần 2 — Mô tả tổng quan:** Giúp Chủ cửa hàng nắm nhanh bức tranh toàn cảnh về bối cảnh vận hành, các nhóm chức năng, hai vai trò sử dụng, các ràng buộc chung và giả định kinh doanh.
- **Phần 3 — Các yêu cầu cụ thể:** Trình bày chi tiết yêu cầu giao diện, từng chức năng (viết theo chuẩn *"Hệ thống phải..."* kèm tiêu chí nghiệm thu rõ ràng), hiệu năng, dữ liệu logic, 15 quy tắc nghiệp vụ, vòng đời đơn hàng, ràng buộc kỹ thuật và chỉ tiêu chất lượng định lượng.
- **Các Phụ lục (A, B, C):** Dành cho đối chiếu kỹ thuật với nền tảng Salespoint, ma trận truy vết kiểm thử nghiệm thu và chuẩn bị trả lời câu hỏi đánh giá đồ án.

---

## 2. Mô tả tổng quan

### 2.1. Bối cảnh sản phẩm

Hệ thống **OOSD_ChildStore** là một ứng dụng web **độc lập, hoạt động nội bộ** phục vụ một cửa hàng đồ chơi trẻ em duy nhất, thay thế quy trình quản lý sổ sách và bảng tính rời rạc. Mọi dữ liệu hàng hóa, tồn kho, phiếu nhập và đơn bán hàng đều được tập trung lưu giữ trong một cơ sở dữ liệu thống nhất để đảm bảo số liệu khớp nhau ở mọi thời điểm và không bị mất khi tắt/mở lại hệ thống.

```mermaid
flowchart LR
    M["Quan ly cua hang"] -->|"Quan tri hang, nhap kho, xem canh bao, xem toan bo don, ban hang"| SYS["He thong Quan ly Cua hang Do choi OOSD_ChildStore"]
    S["Nhan vien ban hang"] -->|"Tim loc do choi, xem ton kho, ban hang, xem don cua minh"| SYS
    SYS <-->|"Luu tru va truy xuat ben vung"| DB[("Co so du lieu Cua hang")]
```

### 2.2. Tóm tắt các chức năng chính

Hệ thống gồm **05 nhóm chức năng nghiệp vụ chính**:

1. **Đăng nhập và Kiểm soát quyền hạn (`FR-01`, `FR-02`):** Đảm bảo chỉ nhân sự được cấp tài khoản mới sử dụng được hệ thống và chỉ thao tác đúng trong phạm vi vai trò được giao.
2. **Danh mục đồ chơi trẻ em (`FR-03`, `FR-04`, `EX-04`):** Tra cứu nhanh theo tên, mã SKU, nhóm đồ chơi, thương hiệu và độ tuổi phù hợp của trẻ; cho phép Quản lý thêm, chỉnh sửa thông tin hoặc ngừng kinh doanh sản phẩm an toàn.
3. **Quản lý tồn kho và Cảnh báo (`FR-05`, `FR-06`, `EX-03`):** Theo dõi số lượng thực tế tại cửa hàng, lập phiếu nhập thêm hàng kèm lịch sử kiểm tra và tự động cảnh báo những mặt hàng đang bán sắp hết hoặc đã hết.
4. **Bán hàng tại quầy (`FR-07` – `FR-11`):** Lập và chỉnh sửa giỏ hàng, tự động tính tiền chuẩn `VND`, xác nhận thanh toán mô phỏng, lưu hóa đơn giữ nguyên giá tại thời điểm bán và tự động trừ tồn kho nhất quán.
5. **Tra cứu lịch sử đơn hàng (`FR-12`):** Xem lại danh sách và chi tiết hóa đơn đã lập theo đúng quyền hạn từng vai trò.

#### 2.2.1. Sơ đồ Use Case tổng quan

![Sơ đồ Use Case — Hệ thống Quản lý Cửa hàng Đồ chơi Trẻ em](../uml/usecase/usecase_diagram.png)

*Hình 1. Sơ đồ Use Case tổng quan chuẩn UML 2.5 (nguồn PlantUML: [usecase_diagram.puml](../uml/usecase/usecase_diagram.puml)).*

**Cách đọc sơ đồ:** **Quản lý cửa hàng** kế thừa toàn bộ quyền bán hàng, tìm lọc và tra cứu cơ bản của **Nhân viên bán hàng** (đường mũi tên tam giác rỗng) và có thêm các quyền quản trị sản phẩm, nhập kho và xem cảnh báo tồn kho. Chức năng *Lọc sản phẩm theo thuộc tính đồ chơi (`UC-04`)* mở rộng tùy chọn cho *Tìm kiếm và xem sản phẩm (`UC-03`)*; mỗi lần *Thực hiện bán hàng tại quầy (`UC-06`)* luôn bao gồm hai bước *Lập và cập nhật giỏ hàng (`UC-07`)* và *Thanh toán mô phỏng và lưu đơn hàng (`UC-08`)*.

#### 2.2.2. Danh sách các Use Case đã xác định

| Mã UC | Tên Use Case | Tác nhân tham gia | Quan hệ UML | Ánh xạ yêu cầu |
| :--- | :--- | :--- | :--- | :--- |
| **`UC-01`** | Đăng nhập | Nhân viên bán hàng *(Quản lý kế thừa)* | Liên kết | `FR-01`, `FR-02` |
| **`UC-02`** | Đăng xuất | Nhân viên bán hàng *(Quản lý kế thừa)* | Liên kết | `FR-01` |
| **`UC-03`** | Tìm kiếm và xem sản phẩm đồ chơi | Nhân viên bán hàng *(Quản lý kế thừa)* | Liên kết | `FR-03` |
| **`UC-04`** | Lọc sản phẩm theo thuộc tính đồ chơi | *(Mở rộng cho `UC-03`)* | `«extend»` → `UC-03` | `EX-04` |
| **`UC-05`** | Xem tồn kho sản phẩm | Nhân viên bán hàng *(Quản lý kế thừa)* | Liên kết | `FR-05` |
| **`UC-06`** | Thực hiện bán hàng tại quầy | Nhân viên bán hàng *(Quản lý kế thừa)* | Liên kết | `FR-07` – `FR-11` |
| **`UC-07`** | Lập và cập nhật giỏ hàng | *(Bao gồm trong `UC-06`)* | `UC-06` → `«include»` | `FR-07`, `FR-08` |
| **`UC-08`** | Thanh toán mô phỏng và lưu đơn hàng | *(Bao gồm trong `UC-06`)* | `UC-06` → `«include»` | `FR-09` – `FR-11` |
| **`UC-09`** | Tra cứu lịch sử đơn hàng | Nhân viên bán hàng *(Quản lý kế thừa)* | Liên kết | `FR-12` |
| **`UC-10`** | Quản lý thông tin sản phẩm đồ chơi | Quản lý cửa hàng | Liên kết | `FR-04` |
| **`UC-11`** | Nhập thêm hàng vào kho | Quản lý cửa hàng | Liên kết | `FR-06` |
| **`UC-12`** | Xem lịch sử nhập kho | Quản lý cửa hàng | Liên kết | `FR-06` |
| **`UC-13`** | Xem cảnh báo sản phẩm sắp hết hàng | Quản lý cửa hàng | Liên kết | `EX-03` |

### 2.3. Đặc điểm người dùng và Phân quyền

Hệ thống phục vụ đúng **02 nhóm người dùng nội bộ** tại cửa hàng (khách mua đồ chơi trao đổi trực tiếp với nhân viên tại quầy nên không trực tiếp sử dụng phần mềm):

| Vai trò | Đặc điểm & Kinh nghiệm sử dụng | Mục tiêu công việc |
| :--- | :--- | :--- |
| **Quản lý cửa hàng** | Chủ cửa hàng hoặc cửa hàng trưởng, sử dụng máy tính văn phòng và trình duyệt web thành thạo ở mức cơ bản; cần thông tin tổng quan, chính xác để ra quyết định nhập hàng và giám sát giao dịch. | Quản lý danh mục đồ chơi, nhập thêm hàng, kiểm tra lịch sử nhập kho, theo dõi cảnh báo hết hàng, giám sát **toàn bộ** đơn bán hàng và hỗ trợ bán tại quầy khi đông khách. |
| **Nhân viên bán hàng** | Nhân viên trực quầy, thao tác web cơ bản; cần màn hình đơn giản, tìm lọc nhanh theo độ tuổi/nhóm đồ chơi và tính tiền chính xác khi khách chờ thanh toán. | Tư vấn chọn đồ chơi đúng tuổi, kiểm tra còn hàng, lập giỏ hàng, xác nhận giao dịch bằng thanh toán mô phỏng và tra cứu lại **chỉ những đơn hàng do chính mình lập**. |

#### Ma trận phân quyền nghiệp vụ

> **Nguyên tắc an toàn:** Hệ thống kiểm soát quyền hạn **trực tiếp ở máy chủ xử lý**, không chỉ ẩn nút bấm trên màn hình. Người dùng chưa đăng nhập chỉ thấy màn hình đăng nhập.

| Chức năng | Nhân viên bán hàng | Quản lý cửa hàng | Ghi chú phạm vi |
| :--- | :---: | :---: | :--- |
| Đăng nhập / Đăng xuất (`FR-01`) | Được phép | Được phép | Phải có tài khoản hợp lệ do cửa hàng cấp. |
| Xem & tìm kiếm sản phẩm theo tên/SKU (`FR-03`) | Được phép | Được phép | Nhân viên chỉ thấy hàng *Đang kinh doanh* khi bán; Quản lý xem được cả hàng *Ngừng kinh doanh*. |
| Lọc đồ chơi theo độ tuổi, nhóm, thương hiệu (`EX-04`) | Được phép | Được phép | Dùng để tư vấn nhanh cho khách mua quà theo tuổi trẻ. |
| Thêm / sửa / ngừng kinh doanh / mở bán lại (`FR-04`) | Không được phép | Được phép | Bị chặn ngay tại máy chủ nếu Nhân viên cố truy cập. |
| Xem số lượng tồn kho hiện tại (`FR-05`) | Được phép | Được phép | Nhân viên chỉ xem, không được sửa trực tiếp. |
| Nhập thêm hàng & xem lịch sử nhập kho (`FR-06`) | Không được phép | Được phép | Phiếu nhập đã lưu không được chỉnh sửa hoặc xóa. |
| Xem cảnh báo hết hàng / sắp hết hàng (`EX-03`) | Không được phép | Được phép | Chỉ áp dụng cho mặt hàng *Đang kinh doanh*. |
| Lập, sửa giỏ hàng & xem tổng tiền (`FR-07`, `FR-08`) | Được phép | Được phép | Quản lý được hỗ trợ bán hàng khi cần. |
| Xác nhận thanh toán mô phỏng & hoàn tất đơn (`FR-09`–`FR-11`) | Được phép | Được phép | Tự động kiểm tra tồn kho và lưu vết người bán. |
| Tra cứu lịch sử & chi tiết đơn hàng (`FR-12`) | **Chỉ đơn của mình** | **Toàn bộ cửa hàng** | Nhân viên không thể xem đơn do nhân viên khác lập. |

### 2.4. Các ràng buộc chung

1. **Mô hình triển khai nội bộ:** Ứng dụng chạy trên trình duyệt web phục vụ một cửa hàng duy nhất; không triển khai như sàn thương mại điện tử công khai.
2. **Đơn vị tiền tệ và tính toán:** Toàn bộ giá bán, thành tiền và tổng tiền sử dụng Việt Nam Đồng (`VND`) dưới dạng số nguyên (không lẻ thập phân).
3. **Thanh toán mô phỏng:** Không tích hợp ngân hàng hoặc cổng thanh toán trực tuyến thật; chỉ ghi nhận thanh toán mô phỏng phục vụ mục đích đồ án và kiểm thử.
4. **An toàn tài khoản:** Không lưu mật khẩu nhân sự dưới dạng chữ thường dễ đọc; mọi thông tin đăng nhập phải được bảo vệ bằng cơ chế băm mật khẩu chuẩn.
5. **Nền tảng công nghệ theo yêu cầu học phần:** Ứng dụng bắt buộc xây dựng bằng **Java**, **Spring Boot**, **Salespoint Framework** (tái sử dụng các mô-đun *Catalog, Inventory, Orders, User Accounts*), giao diện web **Spring MVC + Thymeleaf** và lưu trữ bền vững trên **PostgreSQL** (xem chi tiết tại [Mục 3.6](#36-ràng-buộc-thiết-kế-và-triển-khai)).

### 2.5. Giả định và phụ thuộc

**Giả định cơ sở (theo đề bài):**
- **`AS-01`:** Hệ thống phục vụ **01 cửa hàng** (01 điểm bán hàng nội bộ).
- **`AS-02`:** Mỗi sản phẩm có **01 giá bán lẻ duy nhất** đang áp dụng (không quản lý giá sỉ, khuyến mãi hay mã giảm giá).
- **`AS-03`:** Việc thanh toán được thực hiện bằng **phương thức mô phỏng**, không kết nối thiết bị thanh toán hay ngân hàng thật.
- **`AS-04`:** Dữ liệu vận hành được lưu trữ lâu dài trên cơ sở dữ liệu quan hệ (**PostgreSQL**).
- **`AS-05`:** Hệ thống có sẵn dữ liệu mẫu (tài khoản mẫu và sản phẩm đủ 03 nhóm đồ chơi) để trình diễn và kiểm thử.
- **`AS-06`:** Không xử lý các quy trình đặt mua từ nhà cung cấp, vận chuyển, kế toán hay quản lý đa chi nhánh.

**Giả định bổ sung cho cửa hàng đồ chơi trẻ em:**
- **`AS-07`:** Khách mua đồ chơi giao dịch trực tiếp với nhân viên tại quầy nên không phải là người dùng của phần mềm.
- **`AS-08`:** Tiền tệ giao dịch là **`VND`** và giá niêm yết đã là giá cuối cùng (không phát sinh thuế cộng thêm hay phí giao hàng).
- **`AS-09`:** Đơn vị tính tồn kho cho mọi đồ chơi là đơn vị rời rạc (**cái/bộ/hộp**), luôn là số nguyên không âm.
- **`AS-10`:** Độ tuổi phù hợp trên hộp đồ chơi được thể hiện bằng tuổi tối thiểu (≥ 0) và tuổi tối đa (có thể để trống để thể hiện *không giới hạn trên*, ví dụ `12+`).
- **`AS-11`:** Trong màn hình thanh toán mô phỏng, có tùy chọn giả lập tình huống *"Thanh toán thất bại"* phục vụ trình diễn và kiểm chứng nguyên tắc không trừ tồn kho khi giao dịch lỗi.
- **`AS-12`:** Các tài khoản dùng thử mẫu chỉ phục vụ mục đích demo học phần; mật khẩu được thiết lập riêng theo hướng dẫn sử dụng chứ không lưu mật khẩu thật trong kho mã nguồn.
- **`AS-13`:** Máy tính triển khai ứng dụng có thể cài đặt công cụ chạy cơ sở dữ liệu PostgreSQL (khuyến nghị qua Docker Compose hoặc cài trực tiếp trên máy).
- **`AS-14`:** Nhân viên bán hàng có quyền tư vấn bán bằng toàn bộ sản phẩm đang kinh doanh nhưng không tự ý thay đổi giá hay số lượng tồn kho.

---

## 3. Các yêu cầu cụ thể

> **Quy ước đọc câu yêu cầu (chuẩn IEEE):** Từ **"phải"** thể hiện yêu cầu bắt buộc để nghiệm thu hệ thống; mỗi yêu cầu có một mã định danh duy nhất (ví dụ `FR-04`) để tiện đối chiếu và kiểm thử.

### 3.1. Yêu cầu giao diện bên ngoài

#### 3.1.1. Giao diện người dùng
- **`UI-01`:** Hệ thống phải cung cấp toàn bộ giao diện bằng **tiếng Việt** rõ ràng, nhất quán, bố cục tối ưu cho thao tác nhanh tại quầy bán hàng trên màn hình máy tính để bàn và máy tính xách tay.
- **`UI-02`:** Hệ thống phải tự động điều chỉnh thanh điều hướng và các nút chức năng hiển thị theo đúng vai trò đang đăng nhập (Quản lý cửa hàng hoặc Nhân viên bán hàng).
- **`UI-03`:** Hệ thống phải hiển thị rõ ràng nhãn **nhóm đồ chơi** (Đồ chơi lắp ráp / Búp bê / Trò chơi giáo dục), **độ tuổi phù hợp** (ví dụ `6–12 tuổi`, `12+ tuổi`), **cảnh báo an toàn** (nếu có), **giá bán** có phân tách hàng nghìn theo chuẩn Việt Nam (ví dụ `450.000 ₫`) và **trạng thái tồn kho** (*Còn hàng* / *Sắp hết hàng* / *Hết hàng*).
- **`UI-04`:** Hệ thống phải hiển thị thông báo rõ ràng sau mọi thao tác thành công hoặc thất bại, nêu cụ thể nguyên nhân lỗi và gợi ý cách xử lý (ví dụ tên sản phẩm thiếu hàng và số lượng còn lại), không hiển thị thông báo lỗi kỹ thuật khó hiểu.

#### 3.1.2. Giao diện phần cứng
- Hệ thống phải hoạt động ổn định trên máy tính để bàn hoặc máy tính xách tay phổ thông dùng bàn phím và chuột; **không** bắt buộc máy quét mã vạch, két tiền điện tử hay máy in nhiệt chuyên dụng.

#### 3.1.3. Giao diện phần mềm
- Hệ thống phải chạy được trên các trình duyệt web hiện đại (Google Chrome, Microsoft Edge, Firefox phiên bản cập nhật gần nhất).
- Hệ thống phải kết nối với cơ sở dữ liệu **PostgreSQL** để lưu trữ lâu dài và tích hợp 04 mô-đun nền tảng của **Salespoint Framework** (*Catalog*, *Inventory*, *Orders*, *User Accounts*) theo đúng yêu cầu đề bài.

#### 3.1.4. Giao diện truyền thông
- Hệ thống phải giao tiếp giữa trình duyệt người dùng và máy chủ ứng dụng qua giao thức web tiêu chuẩn (HTTP trong môi trường chạy thử cục bộ/nội bộ; sẵn sàng hỗ trợ HTTPS khi triển khai thực tế).

---

### 3.2. Yêu cầu chức năng

#### 3.2.1. Yêu cầu chức năng bắt buộc (FR-01 đến FR-12)

| Mã yêu cầu | Yêu cầu |
| :--- | :--- |
| **`FR-01`** | Hệ thống phải cho phép người dùng đăng nhập bằng tên đăng nhập và mật khẩu hợp lệ (báo lỗi chung khi sai thông tin), đăng xuất an toàn (hủy phiên và giỏ hàng tạm), và chuyển hướng người dùng chưa đăng nhập về trang đăng nhập khi truy cập chức năng nghiệp vụ. |
| **`FR-02`** | Hệ thống phải phân biệt tối thiểu hai vai trò (**Quản lý cửa hàng** và **Nhân viên bán hàng**) và thực hiện kiểm tra quyền hạn ngay tại phía máy chủ cho mọi yêu cầu thao tác, không chỉ ẩn/hiện nút trên giao diện. |
| **`FR-03`** | Hệ thống phải cho phép xem danh sách và chi tiết sản phẩm đồ chơi (mã SKU, tên, nhóm đồ chơi, độ tuổi phù hợp dạng `6–12 tuổi` / `12+ tuổi`, thương hiệu, giá bán `VND`, trạng thái, tồn kho, chất liệu, cảnh báo an toàn, mô tả) và tìm kiếm không phân biệt hoa/thường theo tên hoặc mã SKU; màn hình bán hàng chỉ hiển thị sản phẩm *Đang kinh doanh*. |
| **`FR-04`** | Hệ thống phải cho phép **Quản lý cửa hàng** thêm mới, cập nhật thông tin sản phẩm (mã SKU duy nhất, tên, giá `VND` > 0, nhóm đồ chơi, thương hiệu, tuổi tối thiểu ≥ 0, tuổi tối đa ≥ tuổi tối thiểu hoặc để trống cho dạng `12+`, ngưỡng cảnh báo ≥ 0 mặc định `5`, tồn kho ban đầu ≥ 0, thông tin tùy chọn) và chuyển trạng thái *Ngừng kinh doanh* / *Mở bán lại* (xóa mềm); không được xóa mất sản phẩm đã có đơn hàng hoặc phiếu nhập và phải giữ nguyên đơn giá/thông tin trong các đơn hàng cũ. |
| **`FR-05`** | Hệ thống phải cho phép người dùng đã đăng nhập xem chính xác số lượng tồn kho hiện tại của từng sản phẩm đồ chơi; **Quản lý cửa hàng** xem thêm ngưỡng cảnh báo và nhãn tình trạng (*Còn hàng* / *Sắp hết hàng* / *Hết hàng*), còn **Nhân viên bán hàng** chỉ được xem, không được sửa trực tiếp số tồn. |
| **`FR-06`** | Hệ thống phải cho phép **Quản lý cửa hàng** nhập thêm hàng với số lượng nguyên dương (≥ 1) kèm ghi chú tùy chọn, đồng thời cộng dồn tồn kho và lưu **Phiếu nhập hàng** bất biến (mã phiếu, sản phẩm, số lượng, thời điểm, người thực hiện, ghi chú) để tra cứu lịch sử nhập kho sắp xếp mới nhất lên đầu. |
| **`FR-07`** | Hệ thống phải cho phép người bán tạo giỏ hàng, thêm sản phẩm *Đang kinh doanh* (cộng dồn nếu trùng sản phẩm), cập nhật số lượng nguyên dương (≥ 1), xóa từng dòng hoặc làm trống giỏ; từ chối số lượng không hợp lệ và sản phẩm *Ngừng kinh doanh*, đồng thời cảnh báo sớm khi số lượng vượt tồn kho hiện tại. |
| **`FR-08`** | Hệ thống phải tự động tính thành tiền từng dòng hàng (`đơn giá niêm yết × số lượng`) và tổng tiền giỏ hàng bằng `VND` hoàn toàn tại máy chủ theo giá niêm yết mới nhất trong danh mục, tuyệt đối không tin tưởng bất kỳ đơn giá hay tổng tiền nào do trình duyệt gửi lên. |
| **`FR-09`** | Hệ thống phải cho phép người bán xác nhận bán hàng bằng **02 phương thức thanh toán mô phỏng** (**Tiền mặt** kèm tùy chọn nhập tiền khách đưa và **Thẻ / Chuyển khoản ngân hàng mô phỏng**), hỗ trợ tùy chọn giả lập *Thanh toán thất bại* để kiểm thử; trước khi chốt phải kiểm tra giỏ không rỗng, không chứa hàng *Ngừng kinh doanh*, giá và số lượng hợp lệ, đủ tồn kho cho toàn bộ mặt hàng; khi lỗi phải từ chối giao dịch và giữ nguyên giỏ hàng. |
| **`FR-10`** | Hệ thống phải lưu lâu dài đơn hàng và các dòng hàng chi tiết sau khi giao dịch thành công (mã đơn, thời điểm tạo, người bán, phương thức thanh toán, trạng thái, tổng tiền `VND`, số lượng và **đơn giá cùng thông tin sản phẩm tại thời điểm bán**) để không bị thay đổi khi danh mục cập nhật về sau. |
| **`FR-11`** | Hệ thống phải trừ đúng số lượng tồn kho chỉ khi giao dịch hoàn tất thành công, tuyệt đối không trừ tồn kho khi giao dịch thất bại (thiếu hàng, ngừng kinh doanh, lỗi thanh toán mô phỏng), và đảm bảo an toàn đồng thời sao cho khi hai nhân viên cùng mua món chỉ còn `1` đơn vị thì chỉ `1` giao dịch thành công và tồn kho không bao giờ âm. |
| **`FR-12`** | Hệ thống phải cho phép tra cứu danh sách và chi tiết lịch sử đơn hàng sắp xếp mới nhất lên đầu có kiểm soát quyền tại máy chủ: **Quản lý cửa hàng** xem toàn bộ đơn hàng của cửa hàng, **Nhân viên bán hàng** chỉ xem các đơn do chính mình lập. |

#### 3.2.2. Yêu cầu chức năng mở rộng (EX-03, EX-04)

| Mã yêu cầu | Yêu cầu |
| :--- | :--- |
| **`EX-03`** | Hệ thống phải cung cấp màn hình cảnh báo tồn kho cho **Quản lý cửa hàng** (kèm chỉ số đếm trên thanh menu), tự động hiển thị các sản phẩm *Đang kinh doanh* có tồn kho ≤ ngưỡng cảnh báo riêng (mặc định `5`), phân mức **Hết hàng** (`= 0`) ưu tiên trên **Sắp hết hàng** (`0 < tồn ≤ ngưỡng`), loại trừ sản phẩm *Ngừng kinh doanh*, tự cập nhật sau khi bán/nhập/đổi ngưỡng và có lối tắt sang nhập thêm hàng. |
| **`EX-04`** | Hệ thống phải cho phép lọc sản phẩm đồng thời theo **nhóm đồ chơi**, **thương hiệu**, **độ tuổi phù hợp** (nhập tuổi cụ thể theo `tuổi tối thiểu ≤ tuổi lọc ≤ tuổi tối đa` hoặc dạng `12+`, hay lọc theo khoảng độ tuổi giao nhau) kết hợp từ khóa tên/mã SKU, từ chối giá trị tuổi không hợp lệ và cung cấp nút **Xóa bộ lọc**. |

---

#### 3.2.3. Đặc tả chi tiết các Use Case (UC-01 đến UC-13)

*(Đặc tả đầy đủ toàn bộ 13 Use Case khớp 1-1 với Sơ đồ Use Case tại Mục `2.2.1`, trình bày theo cấu trúc bảng chuẩn 10 mục để Khách hàng và đội phát triển dễ dàng đối chiếu, kiểm thử và nghiệm thu.)*

##### `UC-01` — Đăng nhập

| ***Tên Use case*** | Đăng nhập (`UC-01`) |
|---|---|
| ***Tác nhân (Actor)*** | Quản lý cửa hàng, Nhân viên bán hàng |
| ***Level*** | User-goal |
| ***Mô tả ngắn (Brief)*** | Người dùng đăng nhập bằng tài khoản được cửa hàng cấp để sử dụng các chức năng đúng theo vai trò được phân công. |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người dùng đã được cửa hàng cấp tài khoản hợp lệ.<br>- Người dùng chưa có phiên đăng nhập còn hiệu lực (hoặc muốn xác thực lại phiên). |
| ***Kết quả***<br>***(Postconditions)*** | - Khi thành công, hệ thống tạo phiên đăng nhập hợp lệ, mở trang đích phù hợp vai trò và chỉ cho phép sử dụng các chức năng đúng thẩm quyền.<br>- Khi thất bại, không tạo phiên đăng nhập và hiển thị thông báo phù hợp. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Người dùng mở trang đăng nhập hoặc truy cập một chức năng nghiệp vụ khi chưa đăng nhập. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Người dùng mở trang đăng nhập.<br>2. Người dùng nhập tên đăng nhập, mật khẩu và gửi biểu mẫu.<br>3. Hệ thống kiểm tra tính hợp lệ biểu mẫu, xác thực thông tin đăng nhập và kiểm tra trạng thái tài khoản.<br>4. Hệ thống tạo phiên làm việc, xác định vai trò (Quản lý cửa hàng hoặc Nhân viên bán hàng) và chuyển tới trang đích tương ứng.<br>5. Khi người dùng chọn một chức năng, máy chủ kiểm tra phiên và quyền hạn trước khi thực hiện. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 1:<br>**a)** Người dùng đã đăng nhập<br>1.a.1: Người dùng mở lại trang đăng nhập khi phiên vẫn còn hiệu lực.<br>1.a.2: Hệ thống nhận diện phiên hiện tại và vai trò của người dùng.<br>1.a.3: Hệ thống chuyển thẳng tới trang đích tương ứng.<br>(Tiếp tục tại bước 5 của luồng sự kiện chính.) |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 2:<br>**a)** Thiếu tên đăng nhập hoặc mật khẩu<br>2.a.1: Hệ thống từ chối biểu mẫu và thông báo rõ thông tin còn thiếu.<br>2.a.2: Người dùng bổ sung và gửi lại.<br>(Quay lại bước 2 của luồng sự kiện chính.)<br><br>**b)** Biểu mẫu hết hạn hoặc thiếu mã bảo vệ hợp lệ<br>2.b.1: Máy chủ từ chối yêu cầu đăng nhập và giữ nguyên trạng thái chưa xác thực.<br>2.b.2: Hệ thống yêu cầu người dùng tải lại trang để nhận biểu mẫu mới.<br>(Quay lại bước 1 của luồng sự kiện chính.)<br><br>Tại bước 3:<br>**a)** Sai tên đăng nhập hoặc mật khẩu<br>3.a.1: Hệ thống từ chối đăng nhập và không tạo phiên.<br>3.a.2: Hệ thống hiển thị thông báo chung *"Tên đăng nhập hoặc mật khẩu không đúng"*, không chỉ rõ trường nào sai.<br>(Quay lại bước 2 của luồng sự kiện chính.)<br><br>**b)** Tài khoản bị vô hiệu hóa<br>3.b.1: Hệ thống dừng xác thực và thông báo tài khoản đã bị vô hiệu hóa.<br>3.b.2: Ca sử dụng kết thúc mà không tạo phiên đăng nhập.<br><br>Tại bước 5:<br>**a)** Phiên làm việc hết hạn<br>5.a.1: Máy chủ dừng yêu cầu và không trả dữ liệu nghiệp vụ.<br>5.a.2: Hệ thống chuyển người dùng về trang đăng nhập.<br>(Quay lại bước 1 của luồng sự kiện chính.)<br><br>**b)** Tài khoản không có quyền thực hiện thao tác<br>5.b.1: Máy chủ từ chối yêu cầu, kể cả khi người dùng truy cập trực tiếp bằng đường dẫn.<br>5.b.2: Hệ thống thông báo không đủ quyền truy cập, giữ nguyên dữ liệu và kết thúc yêu cầu. |

##### `UC-02` — Đăng xuất

| ***Tên Use case*** | Đăng xuất (`UC-02`) |
|---|---|
| ***Tác nhân (Actor)*** | Quản lý cửa hàng, Nhân viên bán hàng |
| ***Level*** | User-goal |
| ***Mô tả ngắn (Brief)*** | Người dùng kết thúc phiên làm việc hiện tại một cách an toàn khi nghỉ hoặc giao ca. |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người dùng đang có phiên đăng nhập còn hiệu lực. |
| ***Kết quả***<br>***(Postconditions)*** | - Khi thành công, phiên đăng nhập cũ hết hiệu lực hoàn toàn (kể cả giỏ hàng tạm chưa thanh toán) và người dùng được chuyển về trang đăng nhập.<br>- Khi thất bại hoặc hủy bỏ, phiên làm việc hiện tại vẫn giữ nguyên. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Người dùng chọn chức năng **Đăng xuất** trên thanh điều hướng. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Người dùng chọn **Đăng xuất** trên giao diện.<br>2. Hệ thống kiểm tra phiên làm việc hiện tại và tính hợp lệ của yêu cầu đăng xuất.<br>3. Hệ thống hủy phiên đăng nhập cũ và làm trống giỏ hàng tạm chưa thanh toán (nếu có).<br>4. Hệ thống chuyển về trang đăng nhập và thông báo đăng xuất thành công. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 1:<br>**a)** Giỏ hàng còn sản phẩm chưa thanh toán và người dùng hủy thao tác<br>1.a.1: Nếu giao diện hiển thị nhắc nhở xác nhận khi giỏ hàng còn hàng, người dùng chọn **Ở lại**.<br>1.a.2: Hệ thống giữ nguyên phiên làm việc cùng giỏ hàng hiện tại.<br>(Ca sử dụng kết thúc.) |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 2:<br>**a)** Phiên làm việc đã hết hạn trước đó<br>2.a.1: Hệ thống không cần hủy lại phiên cũ.<br>2.a.2: Hệ thống chuyển người dùng thẳng về trang đăng nhập và thông báo phiên đã kết thúc.<br>(Ca sử dụng kết thúc.)<br><br>**b)** Yêu cầu đăng xuất thiếu mã bảo vệ hợp lệ<br>2.b.1: Máy chủ từ chối yêu cầu đăng xuất bất thường để bảo vệ phiên người dùng.<br>2.b.2: Hệ thống yêu cầu người dùng tải lại trang trước khi thử lại.<br>(Quay lại bước 1 của luồng sự kiện chính.) |

##### `UC-03` — Tìm kiếm và xem sản phẩm đồ chơi

| ***Tên Use case*** | Tìm kiếm và xem sản phẩm đồ chơi (`UC-03`) |
|---|---|
| ***Tác nhân (Actor)*** | Quản lý cửa hàng, Nhân viên bán hàng |
| ***Level*** | User-goal |
| ***Mô tả ngắn (Brief)*** | Người dùng xem danh sách, tìm kiếm đồ chơi theo tên hoặc mã SKU và xem thông tin chi tiết từng sản phẩm. |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người dùng đã đăng nhập vào hệ thống (`UC-01`).<br>- Danh mục sản phẩm đã có sẵn dữ liệu (hoặc trống nếu cửa hàng mới khởi tạo). |
| ***Kết quả***<br>***(Postconditions)*** | - Hệ thống hiển thị danh sách sản phẩm phù hợp (hoặc thông tin chi tiết sản phẩm đã chọn) kèm số lượng tồn kho hiện tại; không làm thay đổi dữ liệu hệ thống. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Người dùng mở trang danh mục sản phẩm hoặc nhập từ khóa vào ô tìm kiếm. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Người dùng mở màn hình danh mục sản phẩm đồ chơi.<br>2. Hệ thống truy xuất và hiển thị danh sách sản phẩm gồm mã SKU, tên đồ chơi, nhóm đồ chơi, độ tuổi phù hợp (`6–12 tuổi`, `12+ tuổi`), thương hiệu, giá bán (`VND`), trạng thái kinh doanh và số tồn kho hiện tại (màn hình bán hàng chỉ hiển thị sản phẩm *Đang kinh doanh*).<br>3. Người dùng nhập từ khóa (tên sản phẩm hoặc mã SKU, không phân biệt chữ hoa/thường) và thực hiện tìm kiếm.<br>4. Hệ thống trả về danh sách các sản phẩm khớp từ khóa.<br>5. Người dùng chọn một sản phẩm để xem trang chi tiết (chất liệu, cảnh báo an toàn, mô tả bổ sung). |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 3:<br>**a)** Không nhập từ khóa<br>3.a.1: Người dùng bấm tìm kiếm khi ô từ khóa để trống (hoặc bấm *Xóa từ khóa*).<br>3.a.2: Hệ thống hiển thị lại toàn bộ danh sách mặc định theo vai trò.<br>(Tiếp tục tại bước 5 của luồng sự kiện chính.)<br><br>**b)** Người dùng lọc theo thuộc tính đặc thù của đồ chơi<br>3.b.1: Người dùng chọn tiêu chí nhóm đồ chơi, thương hiệu hoặc độ tuổi phù hợp để thực hiện **`UC-04` (Lọc sản phẩm theo thuộc tính đồ chơi)**.<br>3.b.2: Hệ thống trả danh sách khớp đồng thời với điều kiện lọc.<br>(Tiếp tục tại bước 5 của luồng sự kiện chính.)<br><br>**c)** Quản lý xem cả sản phẩm *Ngừng kinh doanh*<br>3.c.1: Trên màn hình quản trị, Quản lý cửa hàng chọn bộ lọc trạng thái *Tất cả* hoặc *Ngừng kinh doanh*.<br>3.c.2: Hệ thống hiển thị đúng các sản phẩm theo trạng thái đã chọn (không kèm nút thêm vào giỏ cho hàng *Ngừng kinh doanh*).<br>(Tiếp tục tại bước 5 của luồng sự kiện chính.) |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 4:<br>**a)** Không tìm thấy sản phẩm phù hợp<br>4.a.1: Hệ thống hiển thị thông báo rõ ràng rằng không có sản phẩm khớp với từ khóa đã nhập.<br>4.a.2: Người dùng điều chỉnh hoặc xóa từ khóa để tìm lại.<br>(Quay lại bước 3 của luồng sự kiện chính.)<br><br>Tại bước 5:<br>**a)** Sản phẩm không tồn tại<br>5.a.1: Nếu người dùng mở đường dẫn chi tiết của một sản phẩm không tồn tại, hệ thống thông báo không tìm thấy sản phẩm.<br>5.a.2: Hệ thống cung cấp nút quay lại danh mục sản phẩm.<br>(Ca sử dụng kết thúc.)<br><br>Tại bước 1 hoặc bước 3:<br>**a)** Phiên làm việc hết hạn<br>1.a.1: Máy chủ dừng yêu cầu và chuyển người dùng về trang đăng nhập (`UC-01`). |

##### `UC-04` — Lọc sản phẩm theo thuộc tính đồ chơi

| ***Tên Use case*** | Lọc sản phẩm theo thuộc tính đồ chơi (`UC-04`) |
|---|---|
| ***Tác nhân (Actor)*** | Quản lý cửa hàng, Nhân viên bán hàng |
| ***Level*** | Subfunction |
| ***Mô tả ngắn (Brief)*** | Mở rộng chức năng `UC-03` cho phép lọc đồng thời đồ chơi theo nhóm hàng, thương hiệu và độ tuổi phù hợp của trẻ để tư vấn nhanh cho khách. |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người dùng đã đăng nhập (`UC-01`) và đang ở màn hình danh mục sản phẩm (`UC-03`). |
| ***Kết quả***<br>***(Postconditions)*** | - Hệ thống hiển thị đúng giao tập các sản phẩm thỏa tất cả điều kiện lọc đang áp dụng (cùng từ khóa tìm kiếm nếu có); dữ liệu hệ thống không đổi. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Người dùng chọn ít nhất một tiêu chí lọc (nhóm đồ chơi, thương hiệu hoặc độ tuổi phù hợp) trên màn hình `UC-03` và bấm **Lọc**. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Người dùng chọn **nhóm đồ chơi** (*Đồ chơi lắp ráp* / *Búp bê* / *Trò chơi giáo dục*), chọn **thương hiệu**, và/hoặc nhập **độ tuổi cụ thể của trẻ** (có thể kết hợp thêm từ khóa tên hoặc mã SKU).<br>2. Người dùng bấm **Lọc**.<br>3. Hệ thống kiểm tra tính hợp lệ của giá trị độ tuổi vừa nhập.<br>4. Hệ thống lọc và trả về danh sách sản phẩm thỏa đồng thời mọi tiêu chí (với độ tuổi cụ thể: `tuổi tối thiểu ≤ tuổi lọc ≤ tuổi tối đa`, hoặc `tuổi tối thiểu ≤ tuổi lọc` đối với đồ chơi dạng `12+`).<br>5. Hệ thống hiển thị kết quả kèm các tiêu chí lọc đang áp dụng để người dùng dễ theo dõi. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 1:<br>**a)** Lọc theo khoảng độ tuổi<br>1.a.1: Người dùng chọn chế độ lọc theo khoảng (*từ tuổi* đến *đến tuổi*) thay vì một độ tuổi cụ thể.<br>1.a.2: Tại bước 4, hệ thống trả các sản phẩm có khoảng tuổi khuyến nghị giao nhau với khoảng lọc đã nhập.<br>(Tiếp tục tại bước 5 của luồng sự kiện chính.)<br><br>Tại bước 5:<br>**a)** Người dùng xóa bộ lọc<br>5.a.1: Người dùng bấm **Xóa bộ lọc**.<br>5.a.2: Hệ thống xóa toàn bộ tiêu chí lọc và quay lại danh sách sản phẩm đầy đủ của `UC-03`.<br>(Ca sử dụng kết thúc.) |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 3:<br>**a)** Giá trị độ tuổi không hợp lệ<br>3.a.1: Nếu người dùng nhập số âm, ký tự không phải số hoặc khoảng tuổi có *tuổi bắt đầu lớn hơn tuổi kết thúc*, hệ thống từ chối lọc.<br>3.a.2: Hệ thống hiển thị thông báo lỗi rõ ràng và giữ nguyên kết quả trước đó.<br>(Quay lại bước 1 của luồng sự kiện chính.)<br><br>Tại bước 4:<br>**a)** Không có sản phẩm thỏa đồng thời các điều kiện<br>4.a.1: Hệ thống thông báo không tìm thấy sản phẩm phù hợp với bộ lọc hiện tại và gợi ý bấm *Xóa bộ lọc*.<br>(Quay lại bước 1 của luồng sự kiện chính.)<br><br>Tại bước 2:<br>**a)** Phiên làm việc hết hạn<br>2.a.1: Máy chủ dừng yêu cầu và chuyển người dùng về trang đăng nhập (`UC-01`). |

##### `UC-05` — Xem tồn kho sản phẩm

| ***Tên Use case*** | Xem tồn kho sản phẩm (`UC-05`) |
|---|---|
| ***Tác nhân (Actor)*** | Quản lý cửa hàng, Nhân viên bán hàng |
| ***Level*** | User-goal |
| ***Mô tả ngắn (Brief)*** | Người dùng kiểm tra số lượng tồn kho thực tế của từng sản phẩm đồ chơi tại cửa hàng (Quản lý xem thêm ngưỡng cảnh báo và nhãn tình trạng). |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người dùng đã đăng nhập vào hệ thống (`UC-01`). |
| ***Kết quả***<br>***(Postconditions)*** | - Hiển thị số lượng tồn kho chính xác khớp với dữ liệu thực tế lưu trữ tại cửa hàng; không làm thay đổi số lượng tồn. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Người dùng chọn mục **Tồn kho** trên thanh điều hướng. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Người dùng mở màn hình **Tồn kho**.<br>2. Hệ thống kiểm tra vai trò và truy xuất số lượng tồn kho hiện tại của từng sản phẩm từ cơ sở dữ liệu.<br>3. Hệ thống hiển thị danh sách gồm mã SKU, tên sản phẩm, nhóm đồ chơi, trạng thái kinh doanh và số lượng tồn kho hiện tại.<br>4. Đối với Quản lý cửa hàng, hệ thống hiển thị thêm **ngưỡng cảnh báo tồn kho** và nhãn tình trạng (*Còn hàng* / *Sắp hết hàng* / *Hết hàng*). |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 3:<br>**a)** Tìm nhanh sản phẩm trong danh sách tồn kho<br>3.a.1: Người dùng nhập tên hoặc mã SKU để thu hẹp danh sách đang xem.<br>3.a.2: Hệ thống hiển thị các dòng tồn kho tương ứng.<br>(Ca sử dụng kết thúc.)<br><br>Tại bước 4:<br>**a)** Quản lý chuyển sang nhập thêm hàng hoặc xem cảnh báo<br>4.a.1: Quản lý cửa hàng chọn lối tắt *Nhập thêm hàng* (`UC-11`) hoặc mở *Cảnh báo tồn kho* (`UC-13`).<br>(Ca sử dụng kết thúc và chuyển sang ca sử dụng được chọn.) |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 2:<br>**a)** Phiên làm việc hết hạn<br>2.a.1: Máy chủ dừng yêu cầu và chuyển người dùng về trang đăng nhập (`UC-01`).<br><br>Tại bước 3:<br>**a)** Nhân viên bán hàng cố gắng chỉnh sửa trực tiếp số lượng tồn kho<br>3.a.1: Máy chủ chặn yêu cầu sửa tồn do không đủ quyền hạn.<br>3.a.2: Hệ thống thông báo không đủ quyền và giữ nguyên số lượng tồn kho thực tế. |

##### `UC-06` — Thực hiện bán hàng tại quầy

| ***Tên Use case*** | Thực hiện bán hàng tại quầy (`UC-06`) |
|---|---|
| ***Tác nhân (Actor)*** | Nhân viên bán hàng *(Quản lý cửa hàng cũng có thể thực hiện do kế thừa quyền)* |
| ***Level*** | User-goal |
| ***Mô tả ngắn (Brief)*** | Người bán chọn đồ chơi khách muốn mua, lập giỏ hàng, tính đúng tiền và hoàn tất giao dịch thanh toán mô phỏng để tạo hóa đơn và trừ tồn kho. |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người bán đã đăng nhập vào hệ thống (`UC-01`).<br>- Cửa hàng có ít nhất một sản phẩm ở trạng thái *Đang kinh doanh* và còn tồn kho. |
| ***Kết quả***<br>***(Postconditions)*** | - Khi thành công: đơn hàng mới được lưu lâu dài ở trạng thái **Hoàn tất (`COMPLETED`)** kèm đơn giá tại thời điểm bán; tồn kho giảm đúng số lượng đã bán; giỏ hàng được làm trống.<br>- Khi thất bại hoặc hủy giỏ: không ghi nhận đơn *Hoàn tất* và tồn kho **không** thay đổi. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Khách mua đồ chơi tại quầy yêu cầu thanh toán và người bán bắt đầu lập đơn hàng mới. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Người bán tìm kiếm hoặc lọc các sản phẩm khách chọn (`UC-03`, tùy chọn `UC-04`).<br>2. Người bán thực hiện **`UC-07` (Lập và cập nhật giỏ hàng)** để thêm sản phẩm, chỉnh số lượng và xem tổng tiền (`VND`) do máy chủ tính.<br>3. Người bán kiểm tra lại các món cùng khách hàng và bấm chuyển sang bước xác nhận thanh toán.<br>4. Người bán thực hiện **`UC-08` (Thanh toán mô phỏng và lưu đơn hàng)** để chọn phương thức thanh toán, xác nhận đơn, lưu hóa đơn và trừ tồn kho.<br>5. Hệ thống hiển thị màn hình hóa đơn hoàn tất kèm thông báo bán hàng thành công và lối tắt xem lại đơn hàng tại `UC-09`. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 3:<br>**a)** Khách muốn thay đổi món hàng trước khi thanh toán<br>3.a.1: Người bán quay lại giỏ hàng để thêm món, sửa số lượng hoặc xóa bớt sản phẩm (`UC-07`).<br>(Quay lại bước 2 của luồng sự kiện chính.)<br><br>**b)** Khách không tiếp tục mua hàng<br>3.b.1: Người bán chọn *Xóa toàn bộ giỏ hàng*.<br>3.b.2: Hệ thống làm trống giỏ mà không tạo đơn hàng và không thay đổi tồn kho.<br>(Ca sử dụng kết thúc.) |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 2:<br>**a)** Thêm sản phẩm hoặc số lượng không hợp lệ trong `UC-07`<br>2.a.1: Hệ thống xử lý lỗi theo luồng lỗi của `UC-07`, thông báo lý do cụ thể và giữ nguyên giỏ cũ.<br>(Quay lại bước 2 của luồng sự kiện chính.)<br><br>Tại bước 3:<br>**a)** Chuyển sang thanh toán khi giỏ hàng đang trống<br>3.a.1: Hệ thống từ chối chuyển bước và thông báo giỏ hàng chưa có sản phẩm nào.<br>(Quay lại bước 1 của luồng sự kiện chính.)<br><br>Tại bước 4:<br>**a)** Xác nhận thanh toán thất bại trong `UC-08` (thiếu tồn kho, sản phẩm ngừng bán, lỗi thanh toán mô phỏng hoặc xung đột đồng thời)<br>4.a.1: Hệ thống không hoàn tất giao dịch, **không** trừ tồn kho, giữ nguyên giỏ hàng và hiển thị rõ nguyên nhân theo luồng lỗi của `UC-08`.<br>(Quay lại bước 2 hoặc bước 3 của luồng sự kiện chính.)<br><br>Tại bất kỳ bước nào:<br>**a)** Phiên làm việc hết hạn<br>1.a.1: Máy chủ dừng thao tác và chuyển người dùng về trang đăng nhập (`UC-01`). |

##### `UC-07` — Lập và cập nhật giỏ hàng

| ***Tên Use case*** | Lập và cập nhật giỏ hàng (`UC-07`) |
|---|---|
| ***Tác nhân (Actor)*** | Nhân viên bán hàng *(Quản lý cửa hàng cũng có thể thực hiện do kế thừa quyền)* |
| ***Level*** | Subfunction |
| ***Mô tả ngắn (Brief)*** | Thực hiện trong `UC-06` để thêm sản phẩm, sửa số lượng, xóa món và để máy chủ tự động tính thành tiền từng dòng cùng tổng tiền giỏ hàng (`VND`). |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người bán đã đăng nhập (`UC-01`) và đang thực hiện bán hàng (`UC-06`). |
| ***Kết quả***<br>***(Postconditions)*** | - Giỏ hàng tạm trong phiên làm việc được cập nhật chính xác với thành tiền từng dòng và tổng tiền do máy chủ tính theo giá niêm yết hiện hành; chưa trừ tồn kho. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Người bán bấm **Thêm vào giỏ**, thay đổi số lượng, xóa một dòng hàng hoặc xóa toàn bộ giỏ hàng. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Người bán chọn một sản phẩm *Đang kinh doanh* và nhập số lượng nguyên dương (≥ 1).<br>2. Người bán bấm **Thêm vào giỏ**.<br>3. Hệ thống kiểm tra trạng thái sản phẩm, số lượng hợp lệ và số lượng tồn kho hiện có.<br>4. Hệ thống thêm sản phẩm vào giỏ (nếu sản phẩm đã tồn tại trong giỏ thì cộng dồn số lượng vào đúng dòng đó).<br>5. Máy chủ tính lại thành tiền từng dòng (`đơn giá niêm yết × số lượng`) và tổng tiền giỏ hàng bằng `VND`, sau đó hiển thị giỏ đã cập nhật. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 1:<br>**a)** Sửa số lượng của một dòng đã có trong giỏ<br>1.a.1: Người bán mở giỏ hàng, nhập số lượng nguyên dương mới và bấm *Cập nhật*.<br>1.a.2: Hệ thống kiểm tra hợp lệ ở bước 3 và cập nhật đè đúng số lượng dòng đó.<br>(Tiếp tục tại bước 5 của luồng sự kiện chính.)<br><br>**b)** Xóa một dòng hàng hoặc xóa toàn bộ giỏ<br>1.b.1: Người bán bấm *Xóa* ở một dòng hàng hoặc bấm *Xóa toàn bộ giỏ*.<br>1.b.2: Hệ thống loại bỏ các dòng tương ứng.<br>(Tiếp tục tại bước 5 của luồng sự kiện chính.)<br><br>Tại bước 5:<br>**a)** Giá bán của sản phẩm vừa thay đổi trong danh mục<br>5.a.1: Máy chủ bỏ qua đơn giá cũ hiển thị tạm trên trình duyệt và tự tính lại thành tiền cùng tổng tiền theo giá niêm yết mới nhất. |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 3:<br>**a)** Số lượng không hợp lệ<br>3.a.1: Nếu số lượng bằng `0`, số âm, số thập phân hoặc ký tự không hợp lệ, hệ thống từ chối cập nhật và báo lỗi rõ ràng.<br>3.a.2: Giỏ hàng giữ nguyên trạng thái trước đó.<br>(Quay lại bước 1 của luồng sự kiện chính.)<br><br>**b)** Sản phẩm đã ngừng kinh doanh<br>3.b.1: Hệ thống chặn thêm hoặc cập nhật sản phẩm *Ngừng kinh doanh* và thông báo mặt hàng không còn được phép bán.<br>(Quay lại bước 1 của luồng sự kiện chính.)<br><br>**c)** Số lượng vượt quá tồn kho hiện tại<br>3.c.1: Hệ thống hiển thị cảnh báo sớm kèm số lượng còn lại thực tế trên kệ để người bán chủ động điều chỉnh trước khi thanh toán.<br><br>Tại bước 2:<br>**a)** Biểu mẫu thiếu mã bảo vệ hợp lệ hoặc phiên hết hạn<br>2.a.1: Máy chủ từ chối yêu cầu, không làm hỏng giỏ hiện tại và hướng dẫn tải lại trang hoặc đăng nhập lại (`UC-01`). |

##### `UC-08` — Thanh toán mô phỏng và lưu đơn hàng

| ***Tên Use case*** | Thanh toán mô phỏng và lưu đơn hàng (`UC-08`) |
|---|---|
| ***Tác nhân (Actor)*** | Nhân viên bán hàng *(Quản lý cửa hàng cũng có thể thực hiện do kế thừa quyền)* |
| ***Level*** | Subfunction |
| ***Mô tả ngắn (Brief)*** | Thực hiện trong `UC-06` để kiểm tra điều kiện chốt đơn, ghi nhận thanh toán mô phỏng, lưu cố định hóa đơn kèm đơn giá tại thời điểm bán và trừ tồn kho nhất quán. |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người bán đã đăng nhập (`UC-01`) và giỏ hàng (`UC-07`) có ít nhất một sản phẩm. |
| ***Kết quả***<br>***(Postconditions)*** | - Khi thành công: đơn hàng được lưu bền vững ở trạng thái **Hoàn tất (`COMPLETED`)** gắn với người lập đơn và đơn giá tại thời điểm bán; tồn kho giảm đúng số lượng đã bán; giỏ hàng được làm trống.<br>- Khi thất bại: đơn hàng không hoàn tất (nếu có ghi nhận hủy thì ở trạng thái **Đã hủy `CANCELED`**); tồn kho giữ nguyên và giỏ hàng không bị mất. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Người bán mở bước thanh toán từ giỏ hàng và bấm **Xác nhận thanh toán**. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Hệ thống hiển thị tóm tắt đơn hàng (từng dòng hàng, đơn giá `VND`, tổng tiền do máy chủ tính) và các tùy chọn thanh toán mô phỏng.<br>2. Người bán chọn phương thức thanh toán **Tiền mặt** (có thể nhập số tiền khách đưa để xem tiền thối tham khảo) và bấm **Xác nhận thanh toán**.<br>3. Máy chủ bỏ qua mọi giá trị tiền gửi từ trình duyệt, tính lại tổng tiền từ giá niêm yết hiện hành và kiểm tra giỏ không rỗng, không chứa hàng *Ngừng kinh doanh*, số lượng và tiền mặt khách đưa hợp lệ.<br>4. Trong một thao tác khép kín có chống xung đột đồng thời, hệ thống kiểm tra đủ tồn kho cho **tất cả** các mặt hàng trong giỏ và ghi nhận đơn khởi tạo ở trạng thái **Đang xử lý (`OPEN`)**.<br>5. Hệ thống ghi nhận thanh toán mô phỏng thành công và chuyển đơn sang trạng thái **Đã thanh toán (`PAID`)**.<br>6. Hệ thống hoàn tất đơn hàng sang trạng thái **Hoàn tất (`COMPLETED`)**, đóng băng đơn giá cùng thông tin sản phẩm tại thời điểm bán và trừ đúng số lượng tồn kho tương ứng.<br>7. Hệ thống làm trống giỏ hàng và chuyển tới trang thông báo thành công kèm mã đơn hàng và chi tiết hóa đơn. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 2:<br>**a)** Thanh toán bằng Thẻ / Chuyển khoản ngân hàng mô phỏng<br>2.a.1: Người bán chọn phương thức **Thẻ / Chuyển khoản ngân hàng mô phỏng** thay vì *Tiền mặt* (không cần nhập tiền khách đưa).<br>(Tiếp tục tại bước 3 của luồng sự kiện chính.)<br><br>**b)** Để trống ô tiền khách đưa khi thanh toán Tiền mặt<br>2.b.1: Hệ thống mặc định hiểu rằng khách thanh toán đúng bằng tổng tiền đơn hàng.<br>(Tiếp tục tại bước 3 của luồng sự kiện chính.) |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 3:<br>**a)** Giỏ hàng rỗng hoặc có sản phẩm đã ngừng kinh doanh<br>3.a.1: Hệ thống từ chối thanh toán, không tạo đơn thành công, không trừ tồn kho và yêu cầu người bán bỏ sản phẩm ngừng bán hoặc chọn thêm hàng.<br><br>**b)** Tiền mặt khách đưa nhỏ hơn tổng đơn hàng<br>3.b.1: Hệ thống từ chối xác nhận, báo rõ số tiền còn thiếu và giữ nguyên giỏ hàng.<br>(Quay lại bước 2 của luồng sự kiện chính.)<br><br>**c)** Biểu mẫu thiếu mã bảo vệ hợp lệ hoặc phiên hết hạn<br>3.c.1: Máy chủ từ chối yêu cầu, không trừ tồn kho và hướng dẫn tải lại trang hoặc đăng nhập lại (`UC-01`).<br><br>Tại bước 4:<br>**a)** Không đủ tồn kho cho ít nhất một sản phẩm trong giỏ<br>4.a.1: Hệ thống từ chối hoàn tất **toàn bộ** giao dịch (không trừ bất kỳ mặt hàng nào khác trong cùng đơn).<br>4.a.2: Hệ thống hiển thị rõ tên sản phẩm thiếu hàng cùng số tồn thực tế còn lại và giữ nguyên giỏ để người bán điều chỉnh.<br><br>**b)** Hai nhân viên cùng thanh toán mặt hàng chỉ còn 01 đơn vị<br>4.b.1: Hệ thống đảm bảo chỉ duy nhất một giao dịch vượt qua kiểm tra khóa tồn kho và đưa tồn về `0`.<br>4.b.2: Giao dịch đến sau bị từ chối với thông báo mặt hàng đã hết hàng; tồn kho không bao giờ âm.<br><br>Tại bước 5:<br>**a)** Thanh toán mô phỏng thất bại (kích hoạt chế độ giả lập lỗi thanh toán)<br>5.a.1: Hệ thống dừng hoàn tất đơn hàng (hủy giao dịch / chuyển **Đã hủy `CANCELED`**), **không** trừ tồn kho.<br>5.a.2: Hệ thống giữ nguyên giỏ hàng, báo thanh toán thất bại và cho phép người bán thử lại hoặc chọn phương thức khác.<br>(Quay lại bước 2 của luồng sự kiện chính.) |

##### `UC-09` — Tra cứu lịch sử đơn hàng

| ***Tên Use case*** | Tra cứu lịch sử đơn hàng (`UC-09`) |
|---|---|
| ***Tác nhân (Actor)*** | Quản lý cửa hàng, Nhân viên bán hàng |
| ***Level*** | User-goal |
| ***Mô tả ngắn (Brief)*** | Người dùng xem danh sách và chi tiết các hóa đơn đã lập theo đúng phạm vi quyền hạn (Nhân viên chỉ xem đơn của mình; Quản lý xem toàn bộ cửa hàng). |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người dùng đã đăng nhập vào hệ thống (`UC-01`). |
| ***Kết quả***<br>***(Postconditions)*** | - Hiển thị danh sách và chi tiết đơn hàng đúng theo quyền hạn cùng nguyên vẹn đơn giá tại thời điểm bán; dữ liệu hệ thống không đổi. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Người dùng mở mục **Lịch sử đơn hàng** hoặc bấm xem chi tiết một đơn ngay sau khi bán xong. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Người dùng mở màn hình **Lịch sử đơn hàng**.<br>2. Máy chủ kiểm tra vai trò người dùng hiện tại: trả về **toàn bộ** đơn hàng cửa hàng đối với Quản lý cửa hàng, hoặc **chỉ các đơn do chính người dùng lập** đối với Nhân viên bán hàng.<br>3. Hệ thống hiển thị danh sách (mã đơn, ngày giờ tạo, người lập, phương thức thanh toán, trạng thái, tổng tiền), sắp xếp đơn mới nhất lên đầu.<br>4. Người dùng chọn một đơn hàng trong danh sách.<br>5. Máy chủ xác minh lại quyền xem đối với đơn hàng đó và hiển thị trang chi tiết gồm từng món đồ chơi, số lượng, **đơn giá tại thời điểm bán**, thành tiền dòng và tổng tiền đơn hàng. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 5:<br>**a)** Đơn hàng cũ chứa sản phẩm đã đổi giá hoặc *Ngừng kinh doanh*<br>5.a.1: Hệ thống vẫn hiển thị nguyên vẹn tên sản phẩm, số lượng và đơn giá đã lưu tại thời điểm giao dịch mà không bị ảnh hưởng bởi thông tin danh mục hiện tại. |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 2:<br>**a)** Phiên làm việc hết hạn<br>2.a.1: Máy chủ dừng yêu cầu và chuyển người dùng về trang đăng nhập (`UC-01`).<br><br>Tại bước 3:<br>**a)** Chưa có đơn hàng nào thuộc phạm vi được xem<br>3.a.1: Hệ thống hiển thị thông báo rõ ràng rằng chưa có giao dịch nào.<br>(Ca sử dụng kết thúc.)<br><br>Tại bước 5:<br>**a)** Nhân viên bán hàng cố mở đường dẫn chi tiết đơn hàng của nhân viên khác<br>5.a.1: Máy chủ từ chối yêu cầu ngay tại phía máy chủ do không đủ quyền hạn.<br>5.a.2: Hệ thống hiển thị thông báo không đủ quyền truy cập và không lộ thông tin đơn hàng.<br><br>**b)** Mã đơn hàng không tồn tại<br>5.b.1: Hệ thống thông báo không tìm thấy đơn hàng và cung cấp nút quay lại danh sách lịch sử đơn hàng. |

##### `UC-10` — Quản lý thông tin sản phẩm đồ chơi

| ***Tên Use case*** | Quản lý thông tin sản phẩm đồ chơi (`UC-10`) |
|---|---|
| ***Tác nhân (Actor)*** | Quản lý cửa hàng |
| ***Level*** | User-goal |
| ***Mô tả ngắn (Brief)*** | Quản lý thêm mới, cập nhật thông tin/giá bán/ngưỡng cảnh báo hoặc ngừng kinh doanh (mở bán lại) sản phẩm đồ chơi mà vẫn bảo toàn nguyên vẹn lịch sử hóa đơn cũ. |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người dùng đã đăng nhập với vai trò **Quản lý cửa hàng** (`UC-01`). |
| ***Kết quả***<br>***(Postconditions)*** | - Khi thành công: sản phẩm mới được tạo kèm bản ghi tồn kho ban đầu (và phiếu nhập tồn đầu kỳ nếu tồn đầu > 0); thông tin sản phẩm hiện có được cập nhật; hoặc trạng thái đổi sang *Ngừng kinh doanh* / *Đang kinh doanh*. Các hóa đơn cũ luôn giữ nguyên dữ liệu.<br>- Khi thất bại: không có thay đổi nào được lưu vào danh mục. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Quản lý chọn thêm sản phẩm mới, chỉnh sửa thông tin, ngừng kinh doanh hoặc mở bán lại một mẫu đồ chơi. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Quản lý mở màn hình **Quản lý sản phẩm đồ chơi**.<br>2. Quản lý chọn **Thêm sản phẩm**.<br>3. Quản lý nhập đầy đủ thông tin bắt buộc: mã SKU (duy nhất), tên, giá bán (`VND`), nhóm đồ chơi (*Đồ chơi lắp ráp* / *Búp bê* / *Trò chơi giáo dục*), thương hiệu, độ tuổi tối thiểu, độ tuổi tối đa (có thể để trống cho dạng `12+`), ngưỡng cảnh báo tồn kho (mặc định `5`), tồn kho ban đầu (mặc định `0`), cùng thông tin tùy chọn (chất liệu, cảnh báo an toàn, mô tả) và bấm **Lưu**.<br>4. Máy chủ kiểm tra quyền Quản lý và tính hợp lệ của toàn bộ dữ liệu đã nhập.<br>5. Hệ thống lưu sản phẩm mới, khởi tạo bản ghi tồn kho tương ứng (nếu tồn đầu kỳ lớn hơn `0` thì tự động tạo một phiếu nhập tồn đầu kỳ), cập nhật danh sách cảnh báo tồn kho (`UC-13`) và thông báo thành công. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 2:<br>**a)** Cập nhật thông tin sản phẩm hiện có<br>2.a.1: Quản lý chọn một sản phẩm trong danh sách và bấm **Chỉnh sửa**.<br>2.a.2: Quản lý sửa tên, giá bán, khoảng tuổi, ngưỡng cảnh báo, chất liệu, cảnh báo an toàn hoặc mô tả rồi bấm **Lưu**.<br>2.a.3: Tại bước 4 và bước 5, máy chủ kiểm tra hợp lệ và cập nhật sản phẩm (giữ nguyên toàn bộ đơn giá trên các hóa đơn cũ đã bán) cùng danh sách cảnh báo `UC-13`.<br><br>**b)** Ngừng kinh doanh sản phẩm (xóa mềm)<br>2.b.1: Quản lý chọn một sản phẩm *Đang kinh doanh* và bấm **Ngừng kinh doanh**.<br>2.b.2: Hệ thống chuyển trạng thái sản phẩm sang *Ngừng kinh doanh*, ẩn khỏi danh sách bán hàng, chặn thêm vào giỏ mới, loại bỏ khỏi cảnh báo `UC-13` và vẫn giữ nguyên trong các hóa đơn cũ.<br><br>**c)** Mở bán lại sản phẩm đang ngừng kinh doanh<br>2.c.1: Quản lý chọn một sản phẩm *Ngừng kinh doanh* và bấm **Mở bán lại**.<br>2.c.2: Hệ thống chuyển trạng thái về *Đang kinh doanh*, cho phép bán lại và tự động đưa vào kiểm tra cảnh báo `UC-13`. |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 4:<br>**a)** Không đủ quyền hạn<br>4.a.1: Nếu Nhân viên bán hàng cố truy cập chức năng quản lý sản phẩm (kể cả qua đường dẫn trực tiếp), máy chủ từ chối yêu cầu, thông báo không đủ quyền và giữ nguyên dữ liệu.<br><br>**b)** Trùng mã SKU hoặc dữ liệu không hợp lệ<br>4.b.1: Nếu mã SKU bị trùng, thiếu tên/thương hiệu, giá bán ≤ 0, tuổi tối thiểu âm, tuổi tối đa nhỏ hơn tuổi tối thiểu, ngưỡng cảnh báo âm hoặc tồn đầu kỳ âm, hệ thống từ chối lưu.<br>4.b.2: Hệ thống hiển thị rõ lỗi ngay tại trường vi phạm và giữ nguyên dữ liệu đang nhập để sửa lại.<br>(Quay lại bước 3 của luồng sự kiện chính.)<br><br>**c)** Yêu cầu xóa mất sản phẩm đã phát sinh đơn hàng hoặc phiếu nhập<br>4.c.1: Hệ thống từ chối xóa cứng và hướng dẫn Quản lý dùng chức năng *Ngừng kinh doanh* để bảo toàn lịch sử giao dịch.<br><br>**d)** Biểu mẫu thiếu mã bảo vệ hợp lệ hoặc phiên hết hạn<br>4.d.1: Máy chủ từ chối lưu và yêu cầu tải lại trang hoặc đăng nhập lại (`UC-01`). |

##### `UC-11` — Nhập thêm hàng vào kho

| ***Tên Use case*** | Nhập thêm hàng vào kho (`UC-11`) |
|---|---|
| ***Tác nhân (Actor)*** | Quản lý cửa hàng |
| ***Level*** | User-goal |
| ***Mô tả ngắn (Brief)*** | Quản lý ghi nhận số lượng hàng đồ chơi mới nhập thêm để cộng dồn tồn kho và lưu phiếu nhập minh bạch phục vụ đối soát. |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người dùng đã đăng nhập với vai trò **Quản lý cửa hàng** (`UC-01`).<br>- Sản phẩm cần nhập đã tồn tại trong danh mục cửa hàng. |
| ***Kết quả***<br>***(Postconditions)*** | - Khi thành công: tồn kho sản phẩm tăng đúng bằng số lượng nhập; một phiếu nhập hàng bất biến (gắn người thực hiện, thời điểm và ghi chú) được lưu vào lịch sử (`UC-12`); danh sách cảnh báo `UC-13` được cập nhật lại.<br>- Khi thất bại: tồn kho giữ nguyên và không phát sinh phiếu nhập hàng. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Quản lý chọn **Nhập thêm hàng** từ màn hình tồn kho hoặc từ lối tắt trên một dòng cảnh báo tại `UC-13`. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Quản lý mở biểu mẫu **Nhập thêm hàng**.<br>2. Quản lý chọn sản phẩm đồ chơi cần nhập (hệ thống hiển thị kèm số lượng tồn kho hiện tại để dễ đối chiếu).<br>3. Quản lý nhập **số lượng nhập** (số nguyên dương ≥ 1), nhập **ghi chú** (nếu có) và bấm **Xác nhận nhập hàng**.<br>4. Máy chủ kiểm tra quyền Quản lý, sự tồn tại của sản phẩm và tính hợp lệ của số lượng nhập.<br>5. Trong một thao tác trọn vẹn, hệ thống cộng đúng số lượng nhập vào tồn kho hiện tại và lưu mới một phiếu nhập hàng bất biến gắn tài khoản Quản lý thực hiện cùng thời gian nhập.<br>6. Hệ thống cập nhật lại danh sách cảnh báo sắp hết hàng (`UC-13`) và hiển thị thông báo nhập hàng thành công kèm số lượng tồn mới. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 1:<br>**a)** Mở nhanh từ dòng cảnh báo sắp hết hàng (`UC-13`)<br>1.a.1: Hệ thống tự động chọn sẵn đúng sản phẩm cần nhập trong biểu mẫu.<br>(Tiếp tục tại bước 3 của luồng sự kiện chính.)<br><br>Tại bước 3:<br>**a)** Không nhập ghi chú<br>3.a.1: Quản lý để trống ô ghi chú và bấm **Xác nhận nhập hàng**.<br>(Tiếp tục tại bước 4 của luồng sự kiện chính.)<br><br>**b)** Hủy bỏ thao tác nhập<br>3.b.1: Quản lý bấm **Hủy** trước khi lưu; hệ thống không đổi tồn kho và quay về màn hình trước.<br>(Ca sử dụng kết thúc.) |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 4:<br>**a)** Không đủ quyền hạn<br>4.a.1: Nếu Nhân viên bán hàng cố truy cập chức năng nhập hàng, máy chủ chặn yêu cầu, báo không đủ quyền và giữ nguyên tồn kho.<br><br>**b)** Số lượng nhập không hợp lệ<br>4.b.1: Nếu nhập `0`, số âm, số thập phân hoặc ký tự không phải số nguyên, hệ thống từ chối lưu.<br>4.b.2: Tồn kho giữ nguyên, không tạo phiếu nhập và thông báo rõ yêu cầu số lượng phải là số nguyên dương.<br>(Quay lại bước 3 của luồng sự kiện chính.)<br><br>**c)** Sản phẩm không tồn tại<br>4.c.1: Hệ thống từ chối nhập và báo không tìm thấy sản phẩm đã chọn.<br><br>**d)** Biểu mẫu thiếu mã bảo vệ hợp lệ hoặc phiên hết hạn<br>4.d.1: Máy chủ từ chối lưu, không đổi tồn kho và yêu cầu tải lại trang hoặc đăng nhập lại (`UC-01`). |

##### `UC-12` — Xem lịch sử nhập kho

| ***Tên Use case*** | Xem lịch sử nhập kho (`UC-12`) |
|---|---|
| ***Tác nhân (Actor)*** | Quản lý cửa hàng |
| ***Level*** | User-goal |
| ***Mô tả ngắn (Brief)*** | Quản lý tra cứu lại toàn bộ các phiếu nhập hàng bất biến đã ghi nhận để kiểm tra, đối soát số lượng nhập và người thực hiện. |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người dùng đã đăng nhập với vai trò **Quản lý cửa hàng** (`UC-01`). |
| ***Kết quả***<br>***(Postconditions)*** | - Hệ thống hiển thị chính xác danh sách các phiếu nhập hàng sắp xếp mới nhất lên đầu; không có dữ liệu nào bị thay đổi. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Quản lý chọn mục **Lịch sử nhập kho** trên thanh điều hướng quản lý. |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Quản lý mở màn hình **Lịch sử nhập kho**.<br>2. Máy chủ kiểm tra quyền hạn Quản lý cửa hàng và truy xuất toàn bộ phiếu nhập hàng đã lưu.<br>3. Hệ thống hiển thị danh sách sắp xếp phiếu mới nhất lên đầu gồm: mã phiếu nhập, mã SKU và tên sản phẩm, số lượng nhập, thời điểm nhập, Quản lý thực hiện và ghi chú.<br>4. Quản lý xem thông tin phục vụ đối soát hàng hóa. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 3:<br>**a)** Tìm phiếu nhập theo sản phẩm<br>3.a.1: Quản lý nhập tên hoặc mã SKU sản phẩm cần đối soát.<br>3.a.2: Hệ thống lọc và hiển thị các phiếu nhập tương ứng của sản phẩm đó.<br>(Tiếp tục tại bước 4 của luồng sự kiện chính.) |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 2:<br>**a)** Không đủ quyền hạn<br>2.a.1: Nếu Nhân viên bán hàng cố truy cập lịch sử nhập kho, máy chủ từ chối yêu cầu, báo không đủ quyền và không trả dữ liệu.<br><br>**b)** Phiên làm việc hết hạn<br>2.b.1: Máy chủ dừng yêu cầu và chuyển người dùng về trang đăng nhập (`UC-01`).<br><br>Tại bước 3:<br>**a)** Chưa có phiếu nhập hàng nào<br>3.a.1: Hệ thống hiển thị thông báo rõ ràng rằng chưa có dữ liệu nhập kho.<br>(Ca sử dụng kết thúc.)<br><br>Tại bước 4:<br>**a)** Gửi yêu cầu sửa hoặc xóa phiếu nhập đã chốt<br>4.a.1: Hệ thống từ chối mọi thao tác sửa hoặc xóa phiếu nhập đã lưu nhằm bảo toàn dấu vết đối soát minh bạch. |

##### `UC-13` — Xem cảnh báo sản phẩm sắp hết hàng

| ***Tên Use case*** | Xem cảnh báo sản phẩm sắp hết hàng (`UC-13`) |
|---|---|
| ***Tác nhân (Actor)*** | Quản lý cửa hàng |
| ***Level*** | User-goal |
| ***Mô tả ngắn (Brief)*** | Quản lý xem danh sách các sản phẩm đang kinh doanh đã hết hàng hoặc chạm ngưỡng cảnh báo để chủ động lập kế hoạch nhập bổ sung. |
| ***Tiền điều kiện***<br>***(Preconditions)*** | - Người dùng đã đăng nhập với vai trò **Quản lý cửa hàng** (`UC-01`). |
| ***Kết quả***<br>***(Postconditions)*** | - Hiển thị chính xác danh sách sản phẩm *Đang kinh doanh* cần nhập bổ sung, phân biệt rõ mức *Hết hàng* và *Sắp hết hàng* (loại trừ hoàn toàn hàng *Ngừng kinh doanh*); không làm thay đổi dữ liệu tồn kho. |
| ***Điều kiện kích hoạt use case***<br>***(Triggers – specific business event)*** | - Quản lý chọn mục **Cảnh báo tồn kho** (hoặc bấm vào chỉ số đếm số mặt hàng cần chú ý trên thanh điều hướng). |
| ***Luồng sự kiện chính***<br>***(Main scenario, basic flow)*** | 1. Quản lý mở màn hình **Cảnh báo tồn kho**.<br>2. Máy chủ kiểm tra quyền hạn Quản lý cửa hàng.<br>3. Hệ thống lọc toàn bộ các sản phẩm có trạng thái **Đang kinh doanh** và số lượng tồn kho ≤ ngưỡng cảnh báo riêng của sản phẩm đó (bỏ qua mọi sản phẩm *Ngừng kinh doanh*).<br>4. Hệ thống hiển thị danh sách ưu tiên nhóm **Hết hàng** (`tồn kho = 0`) lên trước nhóm **Sắp hết hàng** (`0 < tồn kho ≤ ngưỡng`), gồm mã SKU, tên, nhóm đồ chơi, tồn hiện tại, ngưỡng cảnh báo, mức cảnh báo và lối tắt **Nhập thêm hàng**. |
| ***Luồng thay thế***<br>***(Alternative Flow)*** | Tại bước 4:<br>**a)** Chuyển nhanh sang nhập thêm hàng<br>4.a.1: Quản lý bấm lối tắt **Nhập thêm hàng** trên một dòng sản phẩm cảnh báo.<br>4.a.2: Hệ thống chuyển thẳng sang biểu mẫu `UC-11` với sản phẩm đó đã được chọn sẵn.<br>(Ca sử dụng kết thúc.)<br><br>**b)** Chuyển sang điều chỉnh ngưỡng cảnh báo<br>4.b.1: Quản lý bấm mở thông tin sản phẩm để cập nhật lại ngưỡng cảnh báo tại `UC-10`.<br>(Ca sử dụng kết thúc.) |
| ***Luồng lỗi***<br>***(Exception flow)*** | Tại bước 2:<br>**a)** Không đủ quyền hạn<br>2.a.1: Nếu Nhân viên bán hàng cố truy cập màn hình cảnh báo tồn kho, máy chủ từ chối yêu cầu, báo không đủ quyền và không trả dữ liệu.<br><br>**b)** Phiên làm việc hết hạn<br>2.b.1: Máy chủ dừng yêu cầu và chuyển người dùng về trang đăng nhập (`UC-01`).<br><br>Tại bước 4:<br>**a)** Không có sản phẩm nào chạm ngưỡng cảnh báo<br>4.a.1: Hệ thống hiển thị thông báo tình trạng kho ổn định, hiện chưa có sản phẩm cần nhập bổ sung.<br>(Ca sử dụng kết thúc.) |

---

### 3.3. Yêu cầu hiệu năng

- **`PER-01` (Tốc độ tìm kiếm và lọc):** Hệ thống phải trả kết quả tìm kiếm/lọc sản phẩm (`FR-03`, `EX-04`) trong vòng **≤ 1 giây** đối với ít nhất 95% số lượt thao tác trên dữ liệu tối thiểu **500 sản phẩm** và **5.000 đơn hàng**.
- **`PER-02` (Tốc độ xác nhận bán hàng):** Hệ thống phải hoàn tất kiểm tra tồn kho, thanh toán mô phỏng, lưu đơn và cập nhật tồn kho (`FR-09` – `FR-11`) trong vòng **≤ 2 giây** đối với ít nhất 95% số lượt thao tác trong cùng điều kiện dữ liệu như trên.
- **`PER-03` (Xử lý đồng thời tại quầy):** Hệ thống phải vận hành ổn định và bảo toàn chính xác dữ liệu tồn kho khi nhiều nhân viên đồng thời thao tác tra cứu, lập giỏ và xác nhận thanh toán cùng lúc.

*(Xem đối chiếu chi tiết tại chỉ tiêu `QR-02` và `QR-03` trong Mục 3.7.2.)*

---

### 3.4. Yêu cầu dữ liệu logic

#### 3.4.1. Sơ đồ lớp phân tích ở mức SRS

![Sơ đồ lớp phân tích ở mức SRS — Hệ thống Quản lý Cửa hàng Đồ chơi Trẻ em](../uml/class/analysis_class_diagram.png)

*Hình 2. Sơ đồ lớp phân tích (Analysis Class Diagram) mức SRS chuẩn UML 2.5 (nguồn PlantUML: [analysis_class_diagram.puml](../uml/class/analysis_class_diagram.puml)).*

*(Lưu ý: Sơ đồ ở mức phân tích tập trung vào các **khái niệm nghiệp vụ của cửa hàng đồ chơi** và mối quan hệ giữa chúng để Khách hàng và đội phát triển thống nhất chung; chưa đưa chi tiết kỹ thuật cài đặt phần mềm.)*

| Khái niệm / Lớp phân tích | Trách nhiệm nghiệp vụ chính |
| :--- | :--- |
| **Tài khoản người dùng** | Đại diện cho nhân sự nội bộ (Quản lý cửa hàng hoặc Nhân viên bán hàng); quản lý thông tin đăng nhập bảo vệ an toàn, vai trò và quyền thực hiện thao tác. |
| **Sản phẩm đồ chơi** | Lưu thông tin định danh và đặc thù cửa hàng đồ chơi (mã SKU, tên, giá `VND`, nhóm hàng, thương hiệu, khoảng độ tuổi `từ–đến`, ngưỡng cảnh báo, trạng thái *Đang kinh doanh / Ngừng kinh doanh*, chất liệu, cảnh báo an toàn). |
| **Tồn kho** | Gắn 1–1 với từng sản phẩm đồ chơi để theo dõi số lượng hiện còn, kiểm tra đủ hàng khi bán, cộng tồn khi nhập và phát hiện hàng hết/sắp hết. |
| **Phiếu nhập hàng** | Ghi nhận bất biến mỗi lần nhập thêm hàng (mã phiếu, sản phẩm, số lượng, thời điểm, Quản lý thực hiện, ghi chú) phục vụ đối soát. |
| **Giỏ hàng & Mục giỏ hàng** | Lưu tạm các món khách chọn tại quầy trước khi chốt đơn; tự tính thành tiền từng dòng và tổng tiền giỏ từ giá niêm yết hiện hành (ký hiệu `/` là giá trị được hệ thống tính toán, không lưu cứng). |
| **Đơn hàng & Dòng đơn hàng** | Lưu chứng từ giao dịch hoàn chỉnh và trạng thái vòng đời đơn hàng; mỗi dòng đơn hàng đóng băng tên sản phẩm và **đơn giá tại thời điểm bán** để hóa đơn cũ không bị sai lệch khi đổi giá. |
| **Phương thức thanh toán** *(trừu tượng)* | Biểu diễn khái quát các hình thức thanh toán mô phỏng (**Tiền mặt** kèm tiền khách đưa/tiền thối và **Thẻ / Chuyển khoản mô phỏng**), giúp dễ mở rộng hình thức thanh toán mới về sau mà không sửa đổi cấu trúc đơn hàng. |

#### 3.4.2. Đặc tả dữ liệu logic và ràng buộc lưu trữ

Hệ thống phải lưu trữ lâu dài **05 nhóm thông tin nghiệp vụ** sau (dữ liệu phải được bảo toàn sau khi tắt và khởi động lại ứng dụng):

| Nhóm thông tin | Các trường dữ liệu nghiệp vụ chính | Ràng buộc nghiệp vụ |
| :--- | :--- | :--- |
| **Sản phẩm đồ chơi trẻ em** | Mã định danh hệ thống, **mã SKU** (duy nhất), **tên sản phẩm**, **giá bán (`VND`)**, **trạng thái** (*Đang kinh doanh* / *Ngừng kinh doanh*), **nhóm đồ chơi** (*Đồ chơi lắp ráp* / *Búp bê* / *Trò chơi giáo dục*), **thương hiệu**, **tuổi tối thiểu**, **tuổi tối đa** (có thể để trống cho dạng `12+`), **ngưỡng cảnh báo tồn kho** (mặc định `5`), chất liệu *(tùy chọn)*, cảnh báo an toàn *(tùy chọn)*, mô tả *(tùy chọn)*. | SKU không trùng lặp; giá > 0; tuổi tối thiểu ≥ 0; nếu có tuổi tối đa thì tuổi tối đa ≥ tuổi tối thiểu; ngưỡng cảnh báo ≥ 0; không xóa mất sản phẩm đã từng phát sinh đơn hàng hoặc phiếu nhập. |
| **Tồn kho cửa hàng** | Tham chiếu tới sản phẩm đồ chơi, **số lượng tồn hiện tại** (đơn vị: cái/bộ/hộp). | Mỗi sản phẩm có đúng một bản ghi tồn kho duy nhất; số lượng luôn là số nguyên ≥ 0. |
| **Phiếu nhập hàng** | **Mã phiếu nhập**, sản phẩm được nhập, **số lượng nhập**, **thời điểm nhập**, **tài khoản Quản lý thực hiện**, ghi chú *(tùy chọn)*. | Số lượng nhập là số nguyên ≥ 1; bắt buộc gắn người nhập và thời gian; không được chỉnh sửa hoặc xóa sau khi lưu. |
| **Đơn hàng & Chi tiết đơn hàng** | *Đơn hàng:* mã đơn, ngày giờ tạo, người lập đơn, phương thức thanh toán, trạng thái đơn hàng, tổng tiền (`VND`).<br>*Từng dòng hàng:* sản phẩm liên quan, tên sản phẩm, **đơn giá tại thời điểm bán**, số lượng, thành tiền dòng. | Tổng tiền bằng đúng tổng thành tiền các dòng; thông tin dòng hàng được đóng băng tại thời điểm bán, không thay đổi theo danh mục hiện tại. |
| **Tài khoản nhân sự** | Tên đăng nhập (duy nhất), thông tin mật khẩu đã được bảo vệ an toàn (không lưu chữ thường), họ tên hiển thị, vai trò (*Quản lý cửa hàng* / *Nhân viên bán hàng*). | Tên đăng nhập không trùng; mật khẩu không bao giờ lưu hay hiển thị dưới dạng văn bản thuần. |

---

### 3.5. Quy tắc nghiệp vụ và vòng đời đơn hàng

#### 3.5.1. Danh mục 15 quy tắc nghiệp vụ

**A. 10 quy tắc bắt buộc từ đề bài (Mục 6)**

| Mã | Nội dung quy tắc | Áp dụng cho |
| :--- | :--- | :--- |
| **`BR-01`** | Số lượng sản phẩm trong giỏ hàng phải là **số nguyên dương** (≥ 1). | `FR-07`, `FR-09` |
| **`BR-02`** | Giỏ hàng **không được chứa sản phẩm đã ngừng kinh doanh**; nếu mặt hàng bị ngừng bán trong lúc đang chờ thanh toán thì phải chặn xác nhận và yêu cầu bỏ khỏi giỏ. | `FR-03`, `FR-04`, `FR-07`, `FR-09` |
| **`BR-03`** | Giá bán (> 0 `VND`) và số lượng (≥ 1) phải được **kiểm tra hợp lệ tại máy chủ** trước khi chốt giao dịch. | `FR-04`, `FR-07`, `FR-08`, `FR-09` |
| **`BR-04`** | Tổng tiền đơn hàng phải được **tính từ các dòng hàng dựa trên giá niêm yết tại máy chủ**; không tin tưởng tổng tiền hay đơn giá gửi từ trình duyệt. | `FR-08`, `FR-09`, `FR-10` |
| **`BR-05`** | Hệ thống phải **kiểm tra số lượng tồn kho** cho tất cả mặt hàng trong giỏ trước khi hoàn tất đơn hàng. | `FR-05`, `FR-09`, `FR-11` |
| **`BR-06`** | Nếu bất kỳ mặt hàng nào **không đủ tồn kho**, toàn bộ giao dịch phải bị từ chối và yêu cầu nhân viên điều chỉnh giỏ hàng. | `FR-09`, `FR-11` |
| **`BR-07`** | **Chỉ trừ tồn kho khi giao dịch hoàn tất thành công**; giao dịch thất bại hoặc bị từ chối tuyệt đối không làm giảm tồn kho. | `FR-09`, `FR-11` |
| **`BR-08`** | Đơn hàng đã ghi nhận phải **giữ nguyên thông tin tại thời điểm bán** (sản phẩm, số lượng, đơn giá, tổng tiền) kể cả khi thông tin sản phẩm hiện tại thay đổi. | `FR-04`, `FR-10`, `FR-12` |
| **`BR-09`** | Các thao tác quản lý sản phẩm, nhập hàng, cảnh báo hết hàng và tra cứu đơn hàng phải **tuân thủ chặt chẽ phân quyền** theo vai trò và quyền sở hữu đơn. | `FR-02`, `FR-04`, `FR-06`, `FR-12`, `EX-03` |
| **`BR-10`** | Đơn hàng phải tuân theo **các trạng thái và bước chuyển hợp lệ** quy định tại Mục 3.5.3. | `FR-09`, `FR-10`, `FR-12` |

**B. 05 quy tắc bổ sung cho cửa hàng đồ chơi trẻ em**

| Mã | Nội dung quy tắc | Áp dụng cho |
| :--- | :--- | :--- |
| **`BR-11`** | Độ tuổi tối thiểu ≥ 0; nếu có nhập độ tuổi tối đa thì không được nhỏ hơn tuổi tối thiểu. Khi lọc theo tuổi cụ thể, sản phẩm khớp nếu tuổi đó nằm trong khoảng khuyến nghị (`tuổi tối thiểu ≤ tuổi lọc ≤ tuổi tối đa`, hoặc `≥ tuổi tối thiểu` với hàng `12+`). | `FR-04`, `EX-04` |
| **`BR-12`** | Áp dụng cơ chế **ngừng kinh doanh (xóa mềm)**; không cho phép xóa mất bản ghi sản phẩm đã từng nằm trong bất kỳ đơn hàng hoặc phiếu nhập hàng nào. | `FR-04`, `FR-10` |
| **`BR-13`** | Số lượng mỗi lần nhập hàng phải ≥ 1; mỗi phiếu nhập bắt buộc lưu người thực hiện cùng thời điểm nhập và không được sửa hoặc xóa sau khi lưu. | `FR-06` |
| **`BR-14`** | Cảnh báo tồn kho chỉ áp dụng cho sản phẩm **Đang kinh doanh** có ngưỡng ≥ 0 (mặc định `5`). Mức *Hết hàng* khi tồn = `0`; mức *Sắp hết hàng* khi `0 < tồn ≤ ngưỡng`. Hàng *Ngừng kinh doanh* không cảnh báo. | `FR-04`, `EX-03` |
| **`BR-15`** | Bước kiểm tra và trừ tồn kho khi chốt đơn phải diễn ra trọn vẹn trong **một thao tác khép kín có bảo vệ chống xung đột**, đảm bảo hai nhân viên thanh toán cùng lúc không bao giờ làm tồn kho bị âm. | `FR-09`, `FR-11` |

#### 3.5.2. Luồng bán hàng tiêu chuẩn tại quầy (09 bước)

1. Nhân viên (hoặc Quản lý) đăng nhập vào hệ thống (`FR-01`).
2. Tìm kiếm theo tên/mã SKU và/hoặc lọc theo độ tuổi của trẻ, nhóm đồ chơi, thương hiệu (`FR-03`, `EX-04`).
3. Chọn các sản phẩm đang kinh doanh đưa vào giỏ hàng và điều chỉnh số lượng (`FR-07`).
4. Xem thành tiền từng món và tổng tiền đơn hàng (`VND`) do máy chủ tính (`FR-08`).
5. Chọn hình thức thanh toán mô phỏng (*Tiền mặt* hoặc *Thẻ / Chuyển khoản mô phỏng*) và xác nhận bán hàng (`FR-09`).
6. Hệ thống kiểm tra lại toàn bộ tính hợp lệ, giá bán, trạng thái đang kinh doanh và số lượng tồn kho (`BR-01` – `BR-05`, `BR-15`).
7. Nếu hợp lệ và thanh toán thành công: lưu đơn hàng kèm giá tại thời điểm bán (`FR-10`), trừ tồn kho (`FR-11`), làm trống giỏ hàng và báo hoàn tất.
8. Nhân viên mở mục **Lịch sử đơn hàng** để kiểm tra lại đơn vừa tạo (`FR-12`).
9. **Các tình huống ngoại lệ (không làm giảm tồn kho, giữ nguyên giỏ hàng để điều chỉnh):**
   - *Thiếu tồn kho:* Báo rõ tên mặt hàng và số lượng còn lại trên kệ, không hoàn tất đơn.
   - *Thanh toán mô phỏng thất bại:* Không chốt hoàn tất đơn, cho phép chọn lại phương thức hoặc thử lại.
   - *Có sản phẩm vừa ngừng kinh doanh:* Từ chối chốt đơn và yêu cầu bỏ sản phẩm đó khỏi giỏ.

#### 3.5.3. Vòng đời trạng thái đơn hàng (`BR-10`)

![Sơ đồ trạng thái đơn hàng — Hệ thống Quản lý Cửa hàng Đồ chơi Trẻ em](../uml/state/order_state_diagram.png)

*Hình 3. Sơ đồ trạng thái đơn hàng chuẩn UML 2.5 (nguồn PlantUML: [order_state_diagram.puml](../uml/state/order_state_diagram.puml)).*

| Trạng thái hiện tại | Điều kiện chuyển | Trạng thái tiếp theo | Ảnh hưởng tồn kho |
| :--- | :--- | :--- | :--- |
| *(Chưa tạo)* | Bắt đầu xác nhận bán từ giỏ hàng | **Đang xử lý (`OPEN`)** | Chưa trừ |
| **Đang xử lý (`OPEN`)** | Đủ tồn kho, hàng đang kinh doanh và thanh toán mô phỏng thành công | **Đã thanh toán (`PAID`)** | Chưa trừ |
| **Đang xử lý (`OPEN`)** | Thiếu tồn kho, có hàng ngừng bán hoặc thanh toán mô phỏng thất bại | **Đã hủy (`CANCELED`)** | **Không trừ** |
| **Đã thanh toán (`PAID`)** | Hoàn tất ghi nhận đơn hàng tại quầy | **Hoàn tất (`COMPLETED`)** | **Trừ đúng số lượng đã bán** |
| **Hoàn tất (`COMPLETED`)** | *(Trạng thái kết thúc — không sửa hoặc hủy do ngoài phạm vi phiên bản này)* | — | Đã trừ cố định |
| **Đã hủy (`CANCELED`)** | *(Trạng thái kết thúc — giao dịch không thành công)* | — | Không thay đổi |

> **Ghi chú:** Tùy cách ghi nhận kỹ thuật trong tài liệu thiết kế `D02`/`D06`, giao dịch thất bại có thể được hủy hoàn toàn (không sinh bản ghi rác) hoặc lưu lại ở trạng thái *Đã hủy (`CANCELED`)* để đối soát. Ở cả hai cách đều bắt buộc bảo đảm **không trừ tồn kho** (`BR-07`) và hiển thị phân biệt rõ ràng với đơn *Hoàn tất*.

---

### 3.6. Ràng buộc thiết kế và triển khai

> Mục này tập trung toàn bộ các yêu cầu kỹ thuật bắt buộc của học phần để giữ cho các mục nghiệp vụ phía trên luôn dễ hiểu đối với Khách hàng.

| Mã | Nhóm ràng buộc | Yêu cầu bắt buộc |
| :--- | :--- | :--- |
| **`CON-01`** | Ngôn ngữ & nền tảng | Ứng dụng phải được phát triển bằng **Java 25**, **Spring Boot 4.1.1** và **Salespoint Framework 11.0.0** theo cấu hình Maven của dự án. |
| **`CON-02`** | Công nghệ giao diện web | Giao diện web sử dụng mô hình **Spring MVC + Thymeleaf** (dựng trang phía máy chủ, phù hợp tốt với quản lý giỏ hàng phiên làm việc và bảo mật của Salespoint). |
| **`CON-03`** | Cơ sở dữ liệu bền vững | Sử dụng **PostgreSQL** làm cơ sở dữ liệu chính cho vận hành/trình diễn, cung cấp sẵn tệp cấu hình Docker Compose và hướng dẫn cài đặt cục bộ (môi trường kiểm thử tự động có thể dùng cơ sở dữ liệu tạm độc lập). |
| **`CON-04`** | Tái sử dụng Salespoint | Không tự xây dựng lại các phân hệ nền tảng tương đương *Catalog*, *Inventory*, *Orders* hay *User Accounts* khi Salespoint Framework đã cung cấp sẵn (xem [Phụ lục A](#phụ-lục-a-phân-định-trách-nhiệm-với-salespoint-framework)). |
| **`CON-05`** | Tổ chức mã nguồn & bảo mật kho Git | Mã nguồn phải phân tầng rõ trách nhiệm (giao diện, điều hướng, nghiệp vụ, dữ liệu), tuân thủ quy chuẩn lập trình Java và có tài liệu mô tả cho các lớp/phương thức nghiệp vụ chính; tuyệt đối không lưu mật khẩu thật, khóa bí mật hay dữ liệu cá nhân trong kho Git. |
| **`CON-06`** | Hồ sơ thiết kế & quy định nộp bài | Toàn bộ sơ đồ UML (`D02`) phải vẽ bằng **PlantUML** và nhất quán với mã nguồn thực tế; báo cáo (`D01`, `D02`, `D06`) nộp định dạng PDF kèm đường dẫn kho Git. |

---

### 3.7. Thuộc tính chất lượng hệ thống

#### 3.7.1. Yêu cầu phi chức năng (NFR-01 đến NFR-07)

| Mã yêu cầu | Yêu cầu |
| :--- | :--- |
| **`NFR-01`** | Hệ thống phải cung cấp giao diện tiếng Việt dễ sử dụng, hiển thị rõ nhãn độ tuổi, nhóm đồ chơi, cảnh báo an toàn, giá `VND` và thông báo rõ ràng khi thao tác thành công hoặc thất bại. |
| **`NFR-02`** | Hệ thống phải không lưu mật khẩu dưới dạng văn bản thuần và phải sử dụng cơ chế mã hóa một chiều chuẩn của nền tảng xác thực. |
| **`NFR-03`** | Hệ thống phải kiểm soát quyền truy cập cho mọi chức năng quản lý, bán hàng và tra cứu đơn hàng ngay tại phía máy chủ, đồng thời bảo vệ chống giả mạo yêu cầu từ trình duyệt. |
| **`NFR-04`** | Hệ thống phải đảm bảo dữ liệu đơn hàng và tồn kho luôn nhất quán theo các quy tắc nghiệp vụ, không bán vượt tồn kho và được lưu giữ nguyên vẹn sau khi khởi động lại. |
| **`NFR-05`** | Hệ thống phải có mã nguồn tổ chức phân tầng rõ theo trách nhiệm, tránh tập trung toàn bộ nghiệp vụ trong một lớp hay màn hình điều hướng duy nhất. |
| **`NFR-06`** | Hệ thống phải có tài liệu hướng dẫn cài đặt, cấu hình và khởi chạy đầy đủ kèm dữ liệu mẫu để chạy được trên máy tính khác theo đúng môi trường đã công bố. |
| **`NFR-07`** | Hệ thống phải có bộ kiểm thử cho các chức năng và quy tắc nghiệp vụ quan trọng (tối thiểu đủ 06 kịch bản bắt buộc của đề bài và các chức năng mở rộng đã chọn). |

#### 3.7.2. Yêu cầu chất lượng (QR-01 đến QR-08)

| Mã yêu cầu | Yêu cầu |
| :--- | :--- |
| **`QR-01`** | Hệ thống phải bảo đảm tính đúng đắn nghiệp vụ: **100%** đơn hàng hoàn tất có tổng tiền khớp giá niêm yết nhân số lượng tại máy chủ, **0%** đơn chứa hàng *Ngừng kinh doanh* hoặc số lượng ≤ 0, **100%** hóa đơn cũ giữ nguyên đơn giá khi sửa giá sản phẩm và **100%** kết quả lọc tuổi khớp quy tắc `BR-11`. |
| **`QR-02`** | Hệ thống phải đạt hiệu năng phản hồi với ít nhất 95% lượt thao tác trên dữ liệu tối thiểu **500 sản phẩm** và **5.000 đơn hàng**: tìm kiếm/lọc sản phẩm trong **≤ 1 giây** và xác nhận thanh toán kèm trừ tồn kho trong **≤ 2 giây**. |
| **`QR-03`** | Hệ thống phải bảo đảm độ tin cậy và nhất quán đồng thời: **0%** trường hợp tồn kho âm; khi **02 nhân viên cùng bán** món chỉ còn `1` đơn vị thì đúng **01 giao dịch thành công** và **01 bị từ chối** (tồn cuối = `0`); **100%** dữ liệu còn nguyên sau khi tắt/mở lại ứng dụng và cơ sở dữ liệu. |
| **`QR-04`** | Hệ thống phải bảo đảm an toàn bảo mật: **100%** mật khẩu lưu dạng không thể đọc ngược, **100%** yêu cầu trái quyền của Nhân viên bị chặn ngay tại máy chủ, **100%** biểu mẫu thay đổi dữ liệu có mã bảo vệ chống gửi giả mạo và **0%** màn hình lỗi làm lộ chi tiết kỹ thuật nội bộ. |
| **`QR-05`** | Hệ thống phải bảo đảm tính dễ sử dụng: nhân viên hoàn thành một lượt bán hàng cơ bản (từ lúc tìm được sản phẩm đến màn hình hóa đơn) trong **≤ 5 thao tác**, **100%** thông báo bằng tiếng Việt rõ ràng và **100%** giá tiền hiển thị chuẩn `VND` có dấu phân tách hàng nghìn. |
| **`QR-06`** | Hệ thống phải bảo đảm khả năng bảo trì và mở rộng: **0** màn hình giao diện tự xử lý tính tiền hay trừ tồn kho; khi bổ sung thêm **01 phương thức thanh toán mới** hoặc **01 nhóm đồ chơi mới** không phải viết lại quy trình tính tiền giỏ hàng; các thành phần nghiệp vụ chính được tài liệu hóa rõ ràng. |
| **`QR-07`** | Hệ thống phải bảo đảm khả năng kiểm chứng: toàn bộ bộ kiểm thử tự động chạy lặp lại được chỉ bằng **01 thao tác/lệnh chuẩn**, bao phủ **100%** 06 kịch bản bắt buộc của đề bài cùng các kịch bản `EX-03`, `EX-04`, thanh toán thất bại, ngừng kinh doanh và giới hạn xem đơn. |
| **`QR-08`** | Hệ thống phải bảo đảm khả năng cài đặt và triển khai: dựng lại từ đầu đến màn hình đăng nhập trên máy tính mới trong **≤ 10 phút** theo hướng dẫn, với dữ liệu mẫu khởi tạo an toàn (không nhân đôi khi chạy lại nhiều lần), đủ **03 nhóm đồ chơi** và **≥ 02 tài khoản** mẫu. |

---

## Phụ lục A. Phân định trách nhiệm với Salespoint Framework

*(Phụ lục kỹ thuật phục vụ Mục 9 của đề bài học phần — làm rõ phần nền tảng tận dụng từ Salespoint Framework và phần nghiệp vụ đặc thù do nhóm phát triển cho Đề tài 16.)*

| Mô-đun Salespoint | Thành phần nền tảng sử dụng | Phần mở rộng / nghiệp vụ do nhóm tự phát triển |
| :--- | :--- | :--- |
| **Catalog** | Quản lý danh mục sản phẩm gốc (`Product`, `ProductIdentifier`, `Catalog`). | Thực thể sản phẩm đồ chơi (`ToyProduct` mở rộng `Product`) bổ sung mã SKU, trạng thái kinh doanh (*xóa mềm*), nhóm đồ chơi, thương hiệu, khoảng độ tuổi (`minAge`, `maxAge`), ngưỡng cảnh báo (`lowStockThreshold`), chất liệu, cảnh báo an toàn; kèm bộ lọc đa tiêu chí **`EX-04`** và kiểm tra hợp lệ nghiệp vụ. |
| **Inventory** | Theo dõi duy nhất một mức tồn kho trên mỗi sản phẩm (`UniqueInventory`, `UniqueInventoryItem`, `Quantity`). | Thực thể và sổ lưu lịch sử **Phiếu nhập hàng (`StockImportRecord`)**, dịch vụ nhập hàng trọn vẹn (`FR-06`), khóa chống bán vượt tồn đồng thời (`BR-15`) và dịch vụ **Cảnh báo sản phẩm sắp hết hàng (`EX-03`)**. |
| **Orders** | Quản lý giỏ hàng phiên làm việc (`Cart`, `CartItem`), đơn hàng và dòng hàng giữ nguyên đơn giá tại thời điểm bán (`Order`, `OrderLine`, `OrderStatus`, `OrderManagement`), thanh toán tiền mặt (`Cash` / `PaymentMethod`). | Mở rộng phương thức **Thẻ / Chuyển khoản ngân hàng mô phỏng** kèm cơ chế giả lập lỗi thanh toán (`BR-07`); dịch vụ điều phối bán hàng kiểm tra trọn gói (`FR-07` – `FR-11`) và dịch vụ tra cứu đơn hàng có kiểm tra quyền sở hữu (`FR-12`). |
| **User Accounts** | Quản lý tài khoản nhân sự, vai trò và bảo vệ mật khẩu một chiều (`UserAccount`, `UserAccountManagement`, `Role`, `Password`). | Cấu hình phân quyền phía máy chủ (Spring Security) cho **Quản lý cửa hàng** và **Nhân viên bán hàng**, cùng bộ khởi tạo dữ liệu mẫu an toàn (đủ 03 nhóm đồ chơi và tài khoản demo). |
| **Giao diện & xử lý lỗi** | — | Giao diện web tiếng Việt (Spring MVC + Thymeleaf) tối ưu cho quầy bán hàng, định dạng tiền `VND` và trang thông báo lỗi thân thiện. |

---

## Phụ lục B. Ma trận truy vết yêu cầu và kịch bản nghiệm thu

| Mã Use Case | Mã yêu cầu | Quy tắc nghiệp vụ | Phân hệ Salespoint | Kịch bản kiểm thử bắt buộc (Mục 10.2) | Bước trình diễn nghiệm thu (Mục 10.3) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `UC-01`, `UC-02` | `FR-01` | — | User Accounts | *(Kiểm thử đăng nhập / đăng xuất)* | Bước 1 |
| `UC-01` *(kiểm soát chung)* | `FR-02` | `BR-09` | User Accounts | **Kiểm soát quyền truy cập chức năng quản lý** | Bước 1 |
| `UC-03` | `FR-03` | `BR-02`, `BR-09` | Catalog, Inventory | *(Tìm kiếm theo tên / mã SKU)* | Bước 2 |
| `UC-10` | `FR-04` | `BR-02`, `BR-03`, `BR-08`, `BR-09`, `BR-11`, `BR-12`, `BR-14` | Catalog, Inventory | *(Thêm/sửa/ngừng bán & bảo toàn đơn cũ)* | Bước 2 |
| `UC-05` | `FR-05` | `BR-05`, `BR-09` | Inventory | *(Xem tồn kho khớp cơ sở dữ liệu)* | Bước 3 |
| `UC-11`, `UC-12` | `FR-06` | `BR-09`, `BR-13` | Inventory, User Accounts | *(Nhập số lượng dương & từ chối số âm/0)* | Bước 3 |
| `UC-06`, `UC-07` | `FR-07` | `BR-01`, `BR-02`, `BR-03` | Orders | **Kiểm tra số lượng hợp lệ** | Bước 4 |
| `UC-06`, `UC-07` | `FR-08` | `BR-03`, `BR-04` | Orders | **Tính tổng tiền giỏ hàng** *(chống sửa giá gửi lên)* | Bước 4 |
| `UC-06`, `UC-08` | `FR-09` | `BR-01`–`BR-07`, `BR-10`, `BR-15` | Orders, Inventory | **Từ chối bán hàng khi tồn kho không đủ**; thanh toán lỗi | Bước 4, Bước 6 |
| `UC-06`, `UC-08` | `FR-10` | `BR-04`, `BR-08`, `BR-10`, `BR-12` | Orders | *(Giữ nguyên đơn giá & còn dữ liệu sau khởi động lại)* | Bước 4, Bước 5 |
| `UC-06`, `UC-08` | `FR-11` | `BR-05`, `BR-06`, `BR-07`, `BR-15` | Inventory, Orders | **Cập nhật tồn kho khi thành công**; **Không cập nhật khi thất bại**; kiểm thử đồng thời | Bước 4, Bước 6 |
| `UC-09` | `FR-12` | `BR-08`, `BR-09`, `BR-10` | Orders, User Accounts | **Kiểm soát quyền truy cập** *(Nhân viên chỉ xem đơn của mình)* | Bước 5 |
| `UC-13` | `EX-03` | `BR-09`, `BR-14` | Inventory, Catalog | *(Cảnh báo đúng ngưỡng; bỏ qua hàng ngừng bán)* | *(Trình diễn bổ sung)* |
| `UC-04` | `EX-04` | `BR-11` | Catalog | *(Lọc tuổi, nhóm đồ chơi, thương hiệu kết hợp)* | Bước 2 *(mở rộng)* |

---

## Phụ lục C. Đối chiếu các câu hỏi trọng tâm khi nghiệm thu và bảo vệ

*(Ánh xạ theo Mục 18 của đề bài gốc để bảo đảm sự thống nhất giữa SRS, UML và mã nguồn.)*

| Câu hỏi gợi ý | Trọng tâm trả lời | Tham chiếu trong SRS |
| :--- | :--- | :--- |
| **Câu #3 & #4** | Phần nào dùng từ Salespoint Framework, phần nào do nhóm tự phát triển? | `CON-04`, [Phụ lục A](#phụ-lục-a-phân-định-trách-nhiệm-với-salespoint-framework) |
| **Câu #5** | Kiểm tra tồn kho ở đâu và làm thế nào để tránh bán vượt tồn kho? | `FR-09`, `FR-11`, `BR-05`, `BR-06`, `BR-15`, `QR-03` |
| **Câu #6** | Nếu thanh toán thất bại sau khi xác nhận đơn thì hệ thống xử lý thế nào? | `FR-09`, `BR-07`, `BR-10`, Mục `3.5.3` |
| **Câu #7** | Vì sao phải lưu đơn giá tại thời điểm giao dịch trong đơn hàng? | `FR-10`, `BR-08`, `QR-01` |
| **Câu #10** | Nếu cần bổ sung một phương thức thanh toán mới thì thay đổi ở đâu? | `FR-09`, `QR-06`, [Phụ lục A](#phụ-lục-a-phân-định-trách-nhiệm-với-salespoint-framework) |
| **Câu #11** | Sản phẩm ngừng kinh doanh nhưng đã có trong đơn cũ xử lý thế nào? | `FR-04`, `BR-02`, `BR-08`, `BR-12`, `BR-14` |
| **Câu #12** | Những trường hợp kiểm thử nào xác minh các quy tắc nghiệp vụ? | `NFR-07`, `QR-07`, [Phụ lục B](#phụ-lục-b-ma-trận-truy-vết-yêu-cầu-và-kịch-bản-nghiệm-thu) |
| **Câu #13** | Hai nhân viên cùng bán sản phẩm chỉ còn `1` đơn vị thì đảm bảo điều gì? | `FR-11`, `BR-15`, `QR-03` |
| **Câu #14** | Thêm một loại sản phẩm với thuộc tính đặc thù thì mở rộng thế nào? | `QR-06`, Mục `3.4`, [Phụ lục A](#phụ-lục-a-phân-định-trách-nhiệm-với-salespoint-framework) |
