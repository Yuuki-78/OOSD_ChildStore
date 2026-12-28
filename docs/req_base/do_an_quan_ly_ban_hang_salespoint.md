# ĐỒ ÁN KẾT THÚC HỌC PHẦN

## Xây dựng ứng dụng quản lý bán hàng hướng đối tượng sử dụng Salespoint Framework

| Thông tin | Chi tiết |
| :--- | :--- |
| **Học phần** | Phát triển phần mềm hướng đối tượng |
| **Hình thức** | Đồ án nhóm |
| **Quy mô nhóm** | 2–3 sinh viên |
| **Công nghệ chính** | Java, Spring Boot, Salespoint Framework |
| **Tài liệu tham khảo chính** | *Object-Oriented Software Engineering Using UML, Patterns, and Java*, Third Edition — Bernd Bruegge và Allen H. Dutoit |
| **Tài liệu Salespoint** | [Salespoint Framework Reference](https://www.google.com/search?q=https%3A%2F%2Fst.inf.tu-dresden.de%2FSalesPoint%2Fsalespoint-reference.html) |

## 1. Bối cảnh bài toán

Một cửa hàng hoặc đơn vị kinh doanh nhỏ cần xây dựng ứng dụng hỗ trợ quản lý sản phẩm, tồn kho và hoạt động bán hàng. Hiện tại, một số công việc như quản lý danh mục sản phẩm, ghi nhận nhập hàng, lập đơn bán hàng và tra cứu lịch sử giao dịch có thể đang được thực hiện thủ công hoặc bằng các công cụ rời rạc.

Nhóm được giao xây dựng một ứng dụng quản lý bán hàng phù hợp với bối cảnh kinh doanh do giảng viên phân công. Ứng dụng phải hỗ trợ nhân viên thực hiện một giao dịch bán hàng hoàn chỉnh, đồng thời cung cấp các chức năng quản lý cần thiết cho người quản lý cửa hàng.

Đồ án không chỉ nhằm tạo ra một ứng dụng có thể chạy được. Nhóm phải thể hiện được quá trình phát triển phần mềm hướng đối tượng: tìm hiểu yêu cầu, phân tích nghiệp vụ, mô hình hóa bằng UML, thiết kế lớp và kiến trúc, cài đặt, kiểm thử và đánh giá sản phẩm.

Các nhóm sử dụng **Salespoint Framework** để tận dụng những chức năng nền tảng phù hợp với bài toán. Nhóm cần làm rõ phần nào do framework cung cấp, phần nào do nhóm thiết kế và phát triển, cũng như cách các thành phần tương tác với nhau.

## 2. Mục tiêu đồ án

Sau khi hoàn thành đồ án, sinh viên có thể:

1. Phân tích một bài toán quản lý bán hàng và xác định các tác nhân, yêu cầu chức năng, quy tắc nghiệp vụ và yêu cầu phi chức năng.
2. Xây dựng mô hình phân tích và thiết kế hướng đối tượng bằng UML.
3. Thiết kế các lớp có trách nhiệm rõ ràng, quan hệ phù hợp và khả năng mở rộng ở mức cần thiết.
4. Vận dụng Java, Spring Boot và Salespoint Framework để xây dựng ứng dụng web.
5. Lựa chọn và giải thích việc áp dụng mẫu thiết kế khi phù hợp với vấn đề thiết kế.
6. Kiểm thử các chức năng và quy tắc nghiệp vụ quan trọng.
7. Làm việc nhóm, quản lý mã nguồn và trình bày, bảo vệ các quyết định phát triển phần mềm.

## 3. Phạm vi hệ thống

Mỗi nhóm xây dựng một ứng dụng quản lý bán hàng cho bối cảnh kinh doanh được giao.

### 3.1. Phạm vi bắt buộc

Hệ thống phải hỗ trợ:

- Quản lý tài khoản và phân quyền giữa quản lý và nhân viên bán hàng.
- Quản lý danh mục sản phẩm.
- Theo dõi và cập nhật tồn kho.
- Tạo giỏ hàng và thực hiện giao dịch bán hàng.
- Ghi nhận đơn hàng và chi tiết đơn hàng.
- Tra cứu lịch sử đơn hàng.
- Kiểm tra tính hợp lệ của giao dịch, đặc biệt là số lượng tồn kho.
- Lưu trữ dữ liệu để có thể truy xuất lại sau khi khởi động lại ứng dụng.

### 3.2. Giả định

Để phù hợp với một đồ án học phần, các nhóm được phép sử dụng các giả định sau:

- Hệ thống phục vụ một cửa hàng hoặc một điểm bán.
- Sản phẩm có giá bán được quản lý trong hệ thống.
- Đơn hàng được thanh toán bằng phương thức mô phỏng, không kết nối cổng thanh toán thật.
- Dữ liệu được lưu bằng cơ chế lưu trữ mà nhóm lựa chọn.
- Hệ thống có thể sử dụng dữ liệu mẫu để trình diễn.
- Các quy trình phức tạp như mua hàng từ nhà cung cấp, vận chuyển, kế toán hoặc quản lý nhiều chi nhánh không thuộc phạm vi bắt buộc.

> **Lưu ý:** Nhóm phải ghi rõ các giả định bổ sung trong báo cáo. Không được tự ý loại bỏ chức năng bắt buộc vì bối cảnh kinh doanh có đặc thù riêng.

## 4. Tác nhân và vai trò người dùng

Tối thiểu cần có hai vai trò: **Quản lý cửa hàng** và **Nhân viên bán hàng**.

| Tác nhân | Trách nhiệm chính |
| :--- | :--- |
| **Quản lý cửa hàng** | Quản lý sản phẩm, cập nhật tồn kho, xem lịch sử đơn hàng và thực hiện các chức năng quản lý được phân quyền. |
| **Nhân viên bán hàng** | Tra cứu sản phẩm, lập giỏ hàng, thực hiện bán hàng và tra cứu đơn hàng trong phạm vi được phép. |

Nhóm có thể bổ sung tác nhân khác nếu cần thiết cho bối cảnh được giao, nhưng không được để việc bổ sung làm ảnh hưởng đến phạm vi bắt buộc.

## 5. Yêu cầu chức năng

Các yêu cầu dưới đây là yêu cầu tối thiểu. Nhóm có thể điều chỉnh cách diễn đạt và bổ sung thuộc tính nghiệp vụ theo bối cảnh, nhưng phải giữ nguyên mục đích của yêu cầu.

### 5.1. Quản lý tài khoản

- **FR-01. Đăng nhập và đăng xuất:** Người dùng có thể đăng nhập và đăng xuất khỏi hệ thống. Các chức năng được hiển thị và cho phép thực hiện tùy theo vai trò.
- **FR-02. Phân quyền:** Hệ thống phân biệt tối thiểu vai trò quản lý và nhân viên bán hàng. Việc kiểm tra quyền phải được thực hiện ở phía máy chủ, không chỉ ẩn hoặc hiện nút trên giao diện.

### 5.2. Quản lý sản phẩm

- **FR-03. Xem và tìm kiếm sản phẩm:** Người dùng được phép xem danh mục sản phẩm và tìm kiếm theo tên hoặc mã sản phẩm.
- **FR-04. Quản lý thông tin sản phẩm:** Quản lý có thể thêm, cập nhật thông tin và ngừng kinh doanh sản phẩm. Các thông tin tối thiểu gồm mã, tên, giá bán và trạng thái kinh doanh. Nhóm bổ sung thuộc tính phù hợp với bối cảnh được giao.
  - Sản phẩm đã có trong đơn hàng không được xóa theo cách làm mất dữ liệu lịch sử giao dịch. Nhóm phải lựa chọn và giải thích cách xử lý sản phẩm ngừng kinh doanh.

### 5.3. Quản lý tồn kho

- **FR-05. Xem tồn kho:** Người dùng có quyền phù hợp có thể xem số lượng tồn kho hiện tại của sản phẩm.
- **FR-06. Nhập thêm hàng:** Quản lý có thể ghi nhận việc nhập thêm hàng. Hệ thống cập nhật tồn kho và lưu thông tin cần thiết để tra cứu hoặc kiểm tra lại.

### 5.4. Giỏ hàng và bán hàng

- **FR-07. Tạo và cập nhật giỏ hàng:** Nhân viên có thể tạo giỏ hàng, thêm sản phẩm, thay đổi số lượng hoặc loại bỏ sản phẩm khỏi giỏ.
- **FR-08. Tính tiền:** Hệ thống tính thành tiền của từng dòng hàng và tổng tiền giỏ hàng dựa trên giá bán và số lượng.
- **FR-09. Xác nhận bán hàng:** Nhân viên có thể xác nhận giao dịch bằng phương thức thanh toán mô phỏng. Hệ thống phải kiểm tra dữ liệu đơn hàng và tồn kho trước khi hoàn tất giao dịch.
- **FR-10. Lưu đơn hàng:** Sau khi giao dịch thành công, hệ thống lưu đơn hàng và các dòng hàng tương ứng. Thông tin lưu phải đủ để tra cứu lại giao dịch và xác định sản phẩm, số lượng, đơn giá tại thời điểm bán.
- **FR-11. Cập nhật tồn kho:** Tồn kho được cập nhật theo kết quả xử lý đơn hàng. Hệ thống không được để giao dịch thành công khi số lượng tồn kho không đủ.
- **FR-12. Tra cứu lịch sử đơn hàng:** Người dùng có quyền phù hợp có thể tra cứu đơn hàng. Hệ thống phải kiểm soát quyền truy cập theo vai trò.

## 6. Quy tắc nghiệp vụ

Nhóm phải mô tả và cài đặt các quy tắc sau:

1. Số lượng sản phẩm trong giỏ hàng phải là số nguyên dương.
2. Giỏ hàng không được chứa sản phẩm đã ngừng kinh doanh.
3. Giá bán và số lượng phải được kiểm tra hợp lệ trước khi xác nhận giao dịch.
4. Tổng tiền đơn hàng phải được tính từ các dòng hàng; không được tin tưởng một giá trị tổng tiền do giao diện gửi lên.
5. Hệ thống phải kiểm tra tồn kho trước khi hoàn tất bán hàng.
6. Nếu tồn kho không đủ, giao dịch phải bị từ chối hoặc yêu cầu nhân viên điều chỉnh giỏ hàng.
7. Chỉ cập nhật tồn kho theo kết quả xử lý giao dịch thành công; giao dịch thất bại không được làm giảm tồn kho.
8. Đơn hàng đã ghi nhận phải giữ được thông tin cần thiết để tra cứu, kể cả khi thông tin sản phẩm hiện tại thay đổi.
9. Các thao tác quản lý sản phẩm, nhập hàng và tra cứu đơn hàng phải tuân thủ phân quyền.
10. Nhóm phải xác định trạng thái đơn hàng tối thiểu cần thiết và mô tả các chuyển trạng thái hợp lệ.

### Luồng bán hàng tối thiểu cần trình diễn

1. Nhân viên đăng nhập.
2. Tìm kiếm và chọn sản phẩm.
3. Thêm sản phẩm vào giỏ hàng và cập nhật số lượng.
4. Hệ thống hiển thị tổng tiền.
5. Nhân viên xác nhận giao dịch bằng thanh toán mô phỏng.
6. Hệ thống kiểm tra tồn kho và tính hợp lệ của đơn hàng.
7. Nếu hợp lệ, hệ thống ghi nhận đơn hàng và cập nhật tồn kho.
8. Nhân viên có thể tra cứu đơn hàng vừa tạo.
9. Nếu tồn kho không đủ, hệ thống thông báo phù hợp và không ghi nhận giao dịch thành công.

## 7. Yêu cầu phi chức năng

| Mã | Yêu cầu |
| :--- | :--- |
| **NFR-01** | Giao diện dễ sử dụng, có thông báo rõ ràng khi thao tác thành công hoặc thất bại. |
| **NFR-02** | Mật khẩu không được lưu dưới dạng văn bản thuần; sử dụng cơ chế xác thực phù hợp của framework hoặc thư viện được chấp thuận. |
| **NFR-03** | Chức năng quản lý và bán hàng phải được kiểm soát quyền truy cập ở phía máy chủ. |
| **NFR-04** | Dữ liệu đơn hàng và tồn kho phải nhất quán theo các quy tắc nghiệp vụ đã nêu. |
| **NFR-05** | Mã nguồn được tổ chức theo trách nhiệm, tránh tập trung toàn bộ nghiệp vụ trong controller hoặc một lớp duy nhất. |
| **NFR-06** | Ứng dụng có hướng dẫn cài đặt và chạy trên máy khác theo môi trường đã công bố. |
| **NFR-07** | Có kiểm thử cho các chức năng và quy tắc nghiệp vụ quan trọng. |

## 8. Yêu cầu phân tích và thiết kế hướng đối tượng

Nhóm phải thực hiện phân tích và thiết kế trước khi hoàn thiện cài đặt. Các sơ đồ cần nhất quán với yêu cầu và mã nguồn thực tế.

### 8.1. Phân tích yêu cầu

Báo cáo cần có:

- Danh sách tác nhân và mục tiêu của từng tác nhân.
- Use Case Diagram.
- Mô tả chi tiết ít nhất ba use case, trong đó bắt buộc có luồng bán hàng và ít nhất một luồng quản lý.
- Các quy tắc nghiệp vụ và giả định của hệ thống.

### 8.2. Mô hình phân tích

Nhóm phải xây dựng **Analysis Class Diagram** thể hiện các khái niệm nghiệp vụ chính, ví dụ: sản phẩm, giỏ hàng, đơn hàng, dòng hàng, tồn kho, người dùng và các quan hệ liên quan.

Nhóm cần giải thích ngắn gọn trách nhiệm của các lớp phân tích quan trọng. Không bắt buộc dùng nguyên các tên lớp ví dụ nếu mô hình nghiệp vụ của nhóm có cách đặt tên phù hợp hơn.

### 8.3. Thiết kế và UML

Báo cáo cần có tối thiểu:

- Use Case Diagram.
- Analysis Class Diagram.
- Hai Sequence Diagram cho các luồng quan trọng; một sơ đồ phải thể hiện luồng bán hàng.
- Design Class Diagram thể hiện các lớp do nhóm thiết kế và quan hệ với thành phần Salespoint được sử dụng.
- Component Diagram hoặc sơ đồ kiến trúc tương đương.
- Sơ đồ trạng thái đơn hàng nếu nhóm sử dụng mô hình trạng thái.

Nhóm phải giải thích những quyết định thiết kế đáng chú ý, chẳng hạn: trách nhiệm lớp, cách xử lý lỗi nghiệp vụ, cách cập nhật tồn kho và cách giữ nhất quán dữ liệu đơn hàng.

Không đánh giá dựa trên số lượng sơ đồ đơn thuần. Sơ đồ phải giúp giải thích thiết kế và khớp với mã nguồn.

### 8.4. Mẫu thiết kế

Nhóm cần chỉ ra ít nhất một quyết định thiết kế có liên quan đến mẫu thiết kế đã học. Có thể sử dụng một mẫu phù hợp hoặc giải thích vì sao không cần áp dụng thêm mẫu khác.

Với mỗi mẫu được áp dụng, nhóm phải nêu:

- Vấn đề thiết kế cần giải quyết.
- Lý do lựa chọn mẫu.
- Các lớp tham gia và trách nhiệm của chúng.
- Vị trí áp dụng trong mã nguồn.

Không áp dụng mẫu thiết kế chỉ để đủ số lượng. Không yêu cầu cài đặt lại những cơ chế mà Salespoint hoặc Spring đã cung cấp.

## 9. Yêu cầu sử dụng Salespoint Framework

Nhóm phải sử dụng Salespoint cho các chức năng phù hợp và chỉ rõ thành phần framework được sử dụng trong báo cáo.

| Thành phần | Mục đích sử dụng dự kiến |
| :--- | :--- |
| **Catalog** | Quản lý và tra cứu danh mục sản phẩm. |
| **Inventory** | Theo dõi và cập nhật số lượng tồn kho. |
| **Orders** | Quản lý đơn hàng và các dòng hàng. |
| **User Accounts** | Quản lý tài khoản và vai trò người dùng. |

Nhóm cần trình bày:

1. Những thành phần Salespoint được sử dụng.
2. Những lớp hoặc dịch vụ nghiệp vụ do nhóm tự phát triển.
3. Cách các lớp tự phát triển tương tác với Salespoint.
4. Những điểm mở rộng hoặc điều chỉnh cần thiết cho bối cảnh kinh doanh.
5. Cách nhóm xử lý vòng đời đơn hàng và cập nhật tồn kho để tránh ghi nhận giao dịch không hợp lệ.

Nhóm phải đọc tài liệu Salespoint và sử dụng API phù hợp với phiên bản được giảng viên cung cấp. Không được giả định rằng mọi lớp nghiệp vụ đều phải kế thừa một lớp của framework.

Không yêu cầu nhóm tự xây dựng lại các mô-đun tương đương với Catalog, Inventory, Orders hoặc User Accounts nếu framework đã cung cấp chức năng phù hợp.

## 10. Yêu cầu cài đặt, kiểm thử và trình diễn

### 10.1. Cài đặt

Ứng dụng phải:

- Được cài đặt bằng Java và Spring Boot, sử dụng Salespoint Framework.
- Có giao diện web hoặc giao diện khác được giảng viên chấp thuận.
- Có dữ liệu mẫu đủ để trình diễn các chức năng bắt buộc.
- Có hướng dẫn cài đặt, cấu hình và khởi chạy.
- Có thể chạy trên máy của giảng viên theo hướng dẫn nộp bài.

### 10.2. Kiểm thử

Nhóm phải cung cấp kiểm thử cho các chức năng và quy tắc nghiệp vụ quan trọng, tối thiểu gồm:

- Tính tổng tiền giỏ hàng.
- Kiểm tra số lượng hợp lệ.
- Từ chối bán hàng khi tồn kho không đủ.
- Cập nhật tồn kho khi giao dịch thành công.
- Không cập nhật tồn kho khi giao dịch thất bại.
- Kiểm soát quyền truy cập chức năng quản lý.

Nhóm có thể sử dụng kiểm thử đơn vị, kiểm thử tích hợp hoặc kiểm thử thủ công có kịch bản. Báo cáo cần ghi rõ loại kiểm thử, dữ liệu đầu vào, kết quả mong đợi và kết quả thực tế.

### 10.3. Trình diễn

Trong buổi trình diễn, nhóm phải chứng minh được:

1. Đăng nhập bằng tài khoản quản lý và nhân viên.
2. Quản lý hoặc tìm kiếm sản phẩm.
3. Xem và cập nhật tồn kho.
4. Thực hiện một giao dịch bán hàng thành công.
5. Tra cứu đơn hàng đã tạo.
6. Thử bán vượt tồn kho và chứng minh hệ thống từ chối giao dịch.
7. Giải thích một phần thiết kế hoặc mã nguồn do nhóm thực hiện.

## 11. Sản phẩm cần nộp

Mỗi nhóm nộp một bộ sản phẩm gồm:

| Mã | Sản phẩm | Nội dung |
| :--- | :--- | :--- |
| **D01** | Báo cáo yêu cầu | Bối cảnh, tác nhân, yêu cầu, quy tắc nghiệp vụ, giả định và phạm vi. |
| **D02** | Hồ sơ UML | Các sơ đồ và mô tả use case theo yêu cầu đồ án. |
| **D03** | Mã nguồn | Mã nguồn ứng dụng, cấu hình dự án và các tệp cần thiết để chạy chương trình. Mã nguồn được viết đúng Java conventions, có documentation. |
| **D04** | Bộ kiểm thử | Mã kiểm thử hoặc kịch bản kiểm thử, dữ liệu và kết quả. |
| **D05** | Hướng dẫn sử dụng | Hướng dẫn cài đặt, chạy ứng dụng và tài khoản dữ liệu mẫu. |
| **D06** | Báo cáo tổng kết | Thiết kế, Salespoint được sử dụng, quyết định thiết kế, mẫu thiết kế và giới hạn còn lại có thể giải quyết sau. |
| **D07** | Minh chứng làm việc nhóm | Lịch sử Git hoặc minh chứng tương đương về phân công và đóng góp. |

### Quy định nộp bài

- Nộp mã nguồn qua kho Git, ghi rõ link Git trong báo cáo.
- Báo cáo và sơ đồ UML nộp ở định dạng PDF. UML vẽ bằng PlantUML.
- Không đưa mật khẩu thật, khóa bí mật hoặc dữ liệu cá nhân vào kho mã nguồn.
- Mã nguồn phải có cấu trúc rõ ràng, không chứa các tệp không cần thiết hoặc thư viện không được phép.
- Nhóm phải ghi rõ các phần sử dụng mã nguồn, thư viện hoặc tài liệu tham khảo bên ngoài.

## 12. Chức năng bắt buộc và chức năng mở rộng

### 12.1. Chức năng bắt buộc

Các chức năng **FR-01** đến **FR-12**, các quy tắc nghiệp vụ tại **Mục 6**, các sơ đồ UML tối thiểu và yêu cầu sử dụng Salespoint tại **Mục 9** là phạm vi bắt buộc.

### 12.2. Chức năng mở rộng

Nhóm có thể chọn **tối đa 02 chức năng mở rộng**, khi đã hoàn thành luồng bán hàng bắt buộc.

| Mã | Chức năng mở rộng |
| :--- | :--- |
| **EX-01** | Lọc lịch sử đơn hàng theo khoảng thời gian. |
| **EX-02** | Thống kê doanh thu theo ngày hoặc tháng. |
| **EX-03** | Cảnh báo sản phẩm sắp hết hàng. |
| **EX-04** | Tìm kiếm sản phẩm theo thuộc tính đặc thù của bối cảnh. |
| **EX-05** | Áp dụng giảm giá đơn giản theo quy tắc được mô tả. |
| **EX-06** | Hủy đơn hàng theo điều kiện nghiệp vụ rõ ràng và xử lý tồn kho phù hợp. |
| **EX-07** | In hoặc xuất hóa đơn ở định dạng đơn giản. |
| **EX-08** | Ghi nhận lịch sử thao tác quản lý quan trọng. |

Chức năng mở rộng không thay thế chức năng bắt buộc. Nhóm phải mô tả quy tắc nghiệp vụ và kiểm thử cho chức năng mở rộng đã chọn.

## 13. Kế hoạch thực hiện gợi ý

| # | Công việc | Kết quả cần có |
| :---: | :--- | :--- |
| 1 | Đọc đề, xác định bối cảnh, tác nhân và giả định | Bản mô tả phạm vi và tác nhân |
| 2 | Phân tích yêu cầu và quy tắc nghiệp vụ | Danh sách yêu cầu, use case |
| 3 | Xây dựng mô hình phân tích | Use Case Diagram, Analysis Class Diagram |
| 4 | Thiết kế kiến trúc và lớp | Design Class Diagram, sơ đồ kiến trúc |
| 5 | Khởi tạo dự án, tích hợp Salespoint, cấu hình dữ liệu | Ứng dụng khởi chạy được |
| 6 | Cài đặt quản lý sản phẩm và tài khoản | Mốc kiểm tra: đăng nhập, xem và tìm sản phẩm |
| 7 | Cài đặt tồn kho và nhập thêm hàng | Chức năng quản lý tồn kho |
| 8 | Cài đặt giỏ hàng và tính tiền | Giỏ hàng hoạt động |
| 9 | Cài đặt xác nhận bán hàng, lưu đơn và cập nhật tồn kho | Mốc kiểm tra: luồng bán hàng cơ bản |
| 10 | Cài đặt tra cứu đơn hàng và hoàn thiện phân quyền | Các chức năng bắt buộc được kết nối |
| 11 | Tích hợp và sửa lỗi | Mốc kiểm tra: phiên bản MVP hoàn chỉnh |
| 12 | Kiểm thử, sửa lỗi và bổ sung dữ liệu mẫu | Bộ kiểm thử và kết quả |
| 13 | Hoàn thiện báo cáo, UML, hướng dẫn sử dụng | Bộ sản phẩm nộp bài |
| 14 | Trình diễn và bảo vệ | Sản phẩm cuối cùng |

Nhóm nên tích hợp mã nguồn thường xuyên, không đợi đến cuối kỳ mới ghép các phần. Giảng viên có thể yêu cầu trình diễn ngắn ở các mốc số **6**, **9** và **11**.

## 14. Gợi ý phân công công việc

### Nhóm 2 sinh viên

| Thành viên | Công việc chính |
| :--- | :--- |
| **Sinh viên A** | Phân tích yêu cầu và UML; quản lý sản phẩm, tồn kho; kiểm thử các chức năng liên quan,… |
| **Sinh viên B** | Thiết kế và cài đặt giỏ hàng, đơn hàng, bán hàng; giao diện và kiểm thử luồng bán hàng,… |

Hai thành viên cùng chịu trách nhiệm về kiến trúc, tích hợp Salespoint, phân quyền, báo cáo và bảo vệ. Phân công không có nghĩa là mỗi thành viên chỉ hiểu phần mình viết.

### Nhóm 3 sinh viên

| Thành viên | Công việc chính |
| :--- | :--- |
| **Sinh viên A** | Phân tích yêu cầu, UML, mô hình sản phẩm và quản lý danh mục. |
| **Sinh viên B** | Tồn kho, giỏ hàng, đơn hàng và xử lý nghiệp vụ bán hàng,… |
| **Sinh viên C** | Tài khoản, phân quyền, giao diện, tra cứu đơn hàng và hỗ trợ kiểm thử tích hợp,… |

Cả nhóm cùng thống nhất mô hình miền nghiệp vụ, thiết kế lớp, quy tắc bán hàng và cách sử dụng Salespoint. Mỗi thành viên phải hiểu được luồng nghiệp vụ chính và có khả năng giải thích phần mã nguồn liên quan.

## 15. Tiêu chí đánh giá gợi ý

### Tiêu chí đánh giá tham khảo

| Tiêu chí | Điểm | Nội dung đánh giá |
| :--- | :---: | :--- |
| **Phân tích yêu cầu** | 15 | Bối cảnh, tác nhân, yêu cầu, quy tắc nghiệp vụ và phạm vi rõ ràng; yêu cầu nhất quán. |
| **Thiết kế hướng đối tượng và UML** | 25 | Mô hình phân tích, thiết kế lớp, tương tác đối tượng, kiến trúc; UML nhất quán với mã nguồn; quyết định thiết kế có giải thích. |
| **Sử dụng Salespoint** | 20 | Sử dụng đúng các mô-đun phù hợp; tích hợp hợp lý; không xây dựng lại chức năng nền tảng không cần thiết; xử lý đơn hàng và tồn kho đúng. |
| **Cài đặt và kiểm thử** | 20 | Các chức năng bắt buộc hoạt động; dữ liệu nhất quán; kiểm thử có giá trị; mã nguồn có tổ chức. |
| **Báo cáo và quản lý dự án** | 10 | Báo cáo đầy đủ, hướng dẫn chạy rõ ràng, có minh chứng làm việc nhóm và quản lý mã nguồn. |
| **Trình diễn và bảo vệ** | 10 | Trình diễn luồng nghiệp vụ; giải thích được thiết kế và mã nguồn; trả lời được câu hỏi cá nhân. |
| **Tổng** | **100** | |

### Mức đánh giá tham khảo

- **Tốt:** Đáp ứng đầy đủ yêu cầu; thiết kế và cài đặt nhất quán; có xử lý tốt các tình huống lỗi; nhóm giải thích rõ quyết định thiết kế.
- **Đạt:** Hoàn thành phần lớn chức năng bắt buộc; có UML và sử dụng Salespoint phù hợp; còn một số thiếu sót nhỏ nhưng không làm mất luồng nghiệp vụ chính.
- **Cần cải thiện:** Thiếu một số chức năng quan trọng; thiết kế hoặc UML chưa nhất quán; kiểm thử còn hạn chế; nhóm chưa giải thích rõ các thành phần chính.
- **Không đạt:** Ứng dụng không chạy được hoặc không thực hiện được luồng bán hàng cơ bản; thiếu phần lớn sản phẩm bắt buộc; nhóm không giải thích được mã nguồn hoặc không chứng minh được quá trình thực hiện.

## 16. Đánh giá đóng góp cá nhân

Điểm đồ án là kết hợp giữa điểm nhóm và điểm cá nhân:

- **70% điểm nhóm:** Chất lượng sản phẩm, báo cáo, UML và kết quả trình diễn.
- **30% điểm cá nhân:** Mức độ tham gia, hiểu biết về mã nguồn, khả năng giải thích quyết định thiết kế và trả lời câu hỏi bảo vệ.

Giảng viên có thể sử dụng lịch sử Git, nhật ký công việc, phần trình bày và câu hỏi bảo vệ để đánh giá đóng góp. Lịch sử Git chỉ là một nguồn minh chứng, không phải căn cứ duy nhất để kết luận mức độ đóng góp.

## 17. Giới hạn phạm vi

Để bảo đảm hoàn thành ở mức đồ án học phần, **không bắt buộc** thực hiện:

- Thanh toán trực tuyến thật.
- Giao hàng hoặc tích hợp đơn vị vận chuyển.
- Quản lý nhiều chi nhánh.
- Ứng dụng di động riêng.
- Kiến trúc microservices.
- Tích hợp hệ thống kế toán đầy đủ.
- Quản lý nhà cung cấp và quy trình mua hàng phức tạp.
- Đồng bộ dữ liệu với hệ thống bên ngoài.
- Các chức năng mở rộng không được giảng viên chấp thuận.

Nhóm không nên tự xây dựng lại các mô-đun nền tảng mà Salespoint đã cung cấp nếu không có lý do nghiệp vụ hoặc kỹ thuật rõ ràng.

## 18. Câu hỏi gợi ý cho phần bảo vệ

1. Hãy mô tả luồng bán hàng chính của hệ thống và chỉ ra các lớp tham gia.
2. Vì sao nhóm lựa chọn các lớp nghiệp vụ và quan hệ như trong Design Class Diagram?
3. Thành phần nào của Salespoint được sử dụng? Phần nào do nhóm tự phát triển?
4. Nếu không sử dụng Salespoint, nhóm sẽ phải tự xây dựng những chức năng nền tảng nào?
5. Hệ thống kiểm tra tồn kho ở đâu và làm thế nào để tránh bán vượt tồn kho?
6. Nếu thanh toán thất bại sau khi người dùng xác nhận đơn hàng, hệ thống cần xử lý thế nào?
7. Vì sao thông tin giá bán tại thời điểm giao dịch cần được lưu trong đơn hàng?
8. Mẫu thiết kế nào được nhóm áp dụng? Vấn đề nào khiến nhóm lựa chọn mẫu đó?
9. Hãy chỉ ra một điểm trong mã nguồn thể hiện nguyên tắc hướng đối tượng hoặc quyết định thiết kế đã trình bày.
10. Nếu cần bổ sung một phương thức thanh toán mới, nhóm sẽ thay đổi những thành phần nào?
11. Nếu một sản phẩm ngừng kinh doanh nhưng đã xuất hiện trong đơn hàng cũ, hệ thống xử lý thế nào?
12. Những trường hợp kiểm thử nào được sử dụng để kiểm tra quy tắc nghiệp vụ?
13. Nếu có hai nhân viên cùng bán sản phẩm khi tồn kho chỉ còn một đơn vị, hệ thống cần đảm bảo điều gì?
14. Nếu có thêm một loại sản phẩm với thuộc tính đặc thù, nhóm sẽ mở rộng mô hình như thế nào?
15. Nếu có thêm thời gian, nhóm sẽ cải tiến phần nào của thiết kế hoặc sản phẩm? Vì sao?

## 19. Danh sách 25 bối cảnh bài toán các nhóm có thể chọn

Các nhóm được chọn một bối cảnh trong danh sách dưới đây. Mỗi bối cảnh sử dụng chung các chức năng bắt buộc của đề bài; phần nghiệp vụ riêng được bổ sung trong mô hình sản phẩm, quy tắc nghiệp vụ và chức năng mở rộng.

| STT | Bài toán | Sản phẩm bán | Điểm nghiệp vụ riêng cần bổ sung | Chức năng mở rộng gợi ý |
| :---: | :--- | :--- | :--- | :--- |
| 1 | Quản lý cửa hàng văn phòng phẩm | Bút, vở, giấy, dụng cụ học tập | Đơn vị tính, thương hiệu, nhóm hàng | Cảnh báo sản phẩm sắp hết hàng |
| 2 | Quản lý cửa hàng sách | Sách giáo khoa, sách tham khảo, tiểu thuyết | ISBN, tác giả, nhà xuất bản, thể loại | Tìm kiếm theo tác giả hoặc thể loại |
| 3 | Quản lý cửa hàng mỹ phẩm | Mỹ phẩm, sản phẩm chăm sóc cá nhân | Thương hiệu, dung tích, hạn sử dụng | Cảnh báo sản phẩm gần hết hạn |
| 4 | Quản lý cửa hàng thực phẩm đóng gói | Bánh kẹo, đồ hộp, thực phẩm khô | Lô hàng, hạn sử dụng, quy cách đóng gói | Báo cáo hàng gần hết hạn |
| 5 | Quản lý cửa hàng đồ uống | Cà phê, trà, nước giải khát | Dung tích, loại đồ uống, quy cách đóng gói | Tạo combo sản phẩm |
| 6 | Quản lý cửa hàng thời trang | Áo, quần, váy, phụ kiện | Kích cỡ, màu sắc, kiểu dáng | Tra cứu tồn kho theo kích cỡ và màu |
| 7 | Quản lý cửa hàng giày dép | Giày, dép, sandal | Kích cỡ, màu sắc, loại sản phẩm | Tìm kiếm theo cỡ giày |
| 8 | Quản lý cửa hàng điện thoại và phụ kiện | Ốp lưng, sạc, tai nghe, thiết bị | Mã sản phẩm, hãng, thời hạn bảo hành | Tra cứu sản phẩm theo hãng |
| 9 | Quản lý cửa hàng thiết bị máy tính | Chuột, bàn phím, RAM, ổ cứng | Hãng, thông số kỹ thuật, bảo hành | Tìm kiếm theo thông số |
| 10 | Quản lý cửa hàng đồ gia dụng | Nồi, chảo, dụng cụ nhà bếp | Chất liệu, kích thước, thương hiệu | Gợi ý sản phẩm cùng nhóm |
| 11 | Quản lý cửa hàng đồ dùng thú cưng | Thức ăn, đồ chơi, phụ kiện | Loại thú cưng, trọng lượng, hạn sử dụng | Lọc sản phẩm theo loại thú cưng |
| 12 | Quản lý cửa hàng hoa và quà tặng | Hoa, thiệp, hộp quà, quà lưu niệm | Dịp tặng, kiểu gói quà, thời gian chuẩn bị | Tạo đơn quà tặng kèm lời nhắn |
| 13 | Quản lý cửa hàng đồ thể thao | Quần áo, bóng, dụng cụ tập luyện | Môn thể thao, kích cỡ, thương hiệu | Tìm kiếm theo môn thể thao |
| 14 | Quản lý cửa hàng vật tư mỹ thuật | Màu vẽ, cọ, giấy vẽ, dụng cụ thủ công | Chất liệu, màu sắc, quy cách | Bán theo bộ dụng cụ |
| 15 | Quản lý cửa hàng linh kiện điện tử | Điện trở, tụ điện, cảm biến, bo mạch | Mã linh kiện, thông số, đơn vị tính | Tìm kiếm theo mã hoặc thông số |
| 16 | Quản lý cửa hàng đồ chơi trẻ em | Đồ chơi lắp ráp, búp bê, trò chơi giáo dục | Độ tuổi phù hợp, thương hiệu, nhóm đồ chơi | Lọc sản phẩm theo độ tuổi |
| 17 | Quản lý cửa hàng dụng cụ làm vườn | Chậu cây, đất trồng, dụng cụ làm vườn, hạt giống | Loại cây phù hợp, quy cách đóng gói, đơn vị tính | Gợi ý sản phẩm theo nhóm cây |
| 18 | Quản lý cửa hàng phụ kiện xe máy | Mũ bảo hiểm, găng tay, khóa, phụ kiện trang trí | Loại xe tương thích, thương hiệu, thời hạn bảo hành | Tìm kiếm phụ kiện theo loại xe |
| 19 | Quản lý cửa hàng đồ lưu niệm du lịch | Móc khóa, tranh, đồ thủ công, quà lưu niệm | Địa danh, chất liệu, nghệ nhân hoặc nguồn gốc sản phẩm | Lọc sản phẩm theo địa danh |
| 20 | Quản lý cửa hàng thiết bị và dụng cụ học tập STEM | Bộ lắp ráp robot, cảm biến, mô hình khoa học, dụng cụ thực hành | Độ tuổi hoặc cấp học phù hợp, chủ đề STEM, thành phần bộ sản phẩm | Bán theo bộ học tập hoặc gợi ý sản phẩm bổ trợ |
| 21 | Quản lý cửa hàng dụng cụ âm nhạc | Đàn, sáo, trống, phụ kiện nhạc cụ | Loại nhạc cụ, thương hiệu, tình trạng bảo hành | Tìm kiếm nhạc cụ theo loại hoặc thương hiệu |
| 22 | Quản lý cửa hàng đồ nội thất nhỏ | Ghế, bàn, kệ, đèn trang trí | Chất liệu, kích thước, màu sắc, trạng thái lắp ráp | Lọc sản phẩm theo kích thước |
| 23 | Quản lý cửa hàng thiết bị cắm trại | Lều, túi ngủ, đèn pin, bình nước | Sức chứa, trọng lượng, loại hoạt động phù hợp | Gợi ý bộ sản phẩm theo số người cắm trại |
| 24 | Quản lý cửa hàng dụng cụ sửa chữa | Búa, tua vít, kìm, máy khoan, phụ kiện | Loại dụng cụ, kích thước, thông số kỹ thuật | Tìm kiếm theo loại công việc hoặc thông số |
| 25 | Quản lý cửa hàng sản phẩm chăm sóc cây cảnh | Phân bón, đất trồng, bình tưới, dụng cụ cắt tỉa | Loại cây phù hợp, quy cách đóng gói, hạn sử dụng | Lọc sản phẩm theo loại cây hoặc mục đích chăm sóc |

## 20. Điều kiện nghiệm thu cuối cùng

Đồ án được xem là hoàn thành khi nhóm:

1. Nộp đủ các sản phẩm được yêu cầu.
2. Có ứng dụng chạy được theo hướng dẫn.
3. Trình diễn được luồng bán hàng thành công và tình huống tồn kho không đủ.
4. Chứng minh được việc sử dụng Salespoint trong các chức năng phù hợp.
5. Có UML, báo cáo và mã nguồn nhất quán ở mức hợp lý.
6. Có kiểm thử cho các quy tắc nghiệp vụ quan trọng.
7. Các thành viên có thể giải thích phần việc của mình và hiểu luồng nghiệp vụ chính.

> **Lưu ý:** Đồ án được đánh giá theo chất lượng phân tích, thiết kế và cài đặt, không theo số lượng chức năng mở rộng. Ưu tiên một ứng dụng nhỏ nhưng có mô hình hướng đối tượng rõ ràng, luồng bán hàng đúng và sử dụng Salespoint hợp lý hơn một ứng dụng có nhiều chức năng nhưng thiếu nhất quán hoặc khó giải thích.
