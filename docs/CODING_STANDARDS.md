# Coding conventions – Pizza Home iPOS

Mục tiêu: source Java dễ đọc, dễ kiểm thử và phù hợp đồ án J2EE; ưu tiên thiết kế MVC đơn giản thay vì thêm framework hoặc abstraction không cần thiết.

## Formatting
- UTF-8, LF; 4 spaces cho Java, HTML, CSS, XML; 2 spaces cho YAML/JSON.
- Một statement trên một dòng, dùng braces với if/else/for/while.
- Import rõ tên class; không dùng wildcard imports.
- Tên class PascalCase, method/field camelCase, constant UPPER_SNAKE_CASE.
- Tên biến biểu đạt nghiệp vụ (orderId, product, quantity, categoryId).
- Dùng blank line phân tách các bước xử lý; không thêm comment mô tả lại câu lệnh.
- Ưu tiên constructor injection, dependencies final. Không tạo interface/service chỉ để bọc một dòng nếu không có trách nhiệm riêng.
- Mỗi entity, enum, controller, service và exception nằm trong file riêng. Repositories.java giữ nhóm repository interface nhỏ để khớp tài liệu Seminar; vẫn cùng package để giảm thay đổi ngay trước demo.

## MVC và nghiệp vụ
- WebController: menu, tìm kiếm/phân trang, login và home; PosController, KitchenController, StaffController, ReportController xử lý các route tương ứng.
- CatalogService: validation, allowlist sắp xếp và Pageable. MenuService: thao tác ghi menu. OrderService: chuyển trạng thái và transaction. StaffService: quản lý tài khoản. ReportService: truy vấn báo cáo JDBC.
- WebExceptionHandler: thông báo lỗi tập trung, giữ HTTP 400 cho tham số catalog sai.
- ProductForm: validation tại biên HTTP. Giữ tên field và URL hiện có để không ảnh hưởng Thymeleaf, video demo và automation.
- Entity dùng field access của JPA; giữ package-private fields ở đợt này để không đổi cơ chế mapping và test ngay trước demo. Encapsulation sâu hơn là cải tiến riêng.
- Sử dụng BigDecimal cho tiền; snapshot giá tại lúc tạo item. Transaction bảo vệ thay đổi trạng thái và bàn.
- Không đưa thêm chức năng ngoài phạm vi Seminar.

## Tests
Mỗi test có phần chuẩn bị, thực thi và assert rõ ràng. Kiểm tra cả thành công lẫn lỗi. Không xóa test để đạt kết quả xanh.

```bash
mvn clean verify
mvn checkstyle:check
```

Checkstyle trong verify kiểm tra wildcard imports, braces, nhiều statement trên dòng và tab đối với Java source/test. .editorconfig thiết lập format chung. Đây là bộ quy tắc tối thiểu của project, không phải tuyên bố tuân thủ toàn bộ Google Java Style hoặc chuẩn doanh nghiệp nào.

Tham khảo: https://google.github.io/styleguide/javaguide.html ; https://checkstyle.org/ ; https://editorconfig.org/

## Review checklist
- Route, model attributes, seed data và database schema giữ tương thích với demo.
- Không thay đổi hành vi nghiệp vụ ngoài mục đích refactor.
- Build/test, H2/MySQL smoke, browser demo pass trước khi merge.
- Đọc và hiểu code, tự giải thích được quyết định thiết kế. Không dựa vào tỷ lệ nhận diện AI để đánh giá chất lượng hoặc nguồn gốc mã.
