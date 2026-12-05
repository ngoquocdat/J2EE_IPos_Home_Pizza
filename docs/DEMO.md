# Demo ngày 06/12/2026

## Chuẩn bị trước khi trình chiếu
- Cài Java 21; kiểm tra java -version.
- Tải artifact pizza-home-demo từ lần CI xanh mới nhất, giải nén tất cả file vào một thư mục.
- Windows: double-click start-demo.bat. Linux/macOS: sh start-demo.sh.
- Mở http://localhost:8080. Chỉ cần Java; không cần Maven, Docker, Internet hay MySQL cho bản dự phòng H2.
- MySQL là cấu hình đúng môn học: clone source, docker compose up --build. Chuẩn bị image trước khi mất mạng.
- Không mở cùng lúc hai instance cùng cổng hoặc cùng file H2.

## Kịch bản demo
Tài khoản admin, manager, waiter, kitchen, cashier đều dùng Demo123! (chỉ local).
1. Manager / Menu: xem danh mục và sản phẩm, tìm Pepperoni, sửa giá hoặc tạo món mới.
2. Waiter / POS: mở một bàn Available, thêm Pepperoni L x2 và Coca Cola x2, nhập ghi chú, gửi bếp. Với giá seed chưa chỉnh: 428.000 VND.
3. Kitchen / Kitchen: Start preparing rồi Mark ready.
4. Waiter / POS: mở lại order, Mark served.
5. Cashier / POS: mở order, CASH, Confirm payment, Print receipt. Có thể lưu PDF bằng trình duyệt.
6. Manager / Reports: lọc ngày, kiểm tra doanh thu và món bán chạy. POS: bàn trở lại Available.
7. Admin / Staff: tạo tài khoản waiter mới; kiểm tra đăng nhập và hạn chế truy cập.

Dùng các browser profile riêng nếu muốn giữ các phiên role đồng thời; các tab cùng profile chia sẻ cookie đăng nhập. Có thể logout/login tuần tự trong một cửa sổ.
Không dùng dữ liệu cá nhân hay thông tin thanh toán thực. Phiếu là minh họa, không phải hóa đơn thuế.

## Khi gặp lỗi
- Port 8080 bận: java -jar ipos-1.0.0.jar --server.address=127.0.0.1 --server.port=8081
- Đổi port thì mở đúng localhost:8081.
- Reset H2: dừng app, sao lưu thư mục data, sau đó xóa data nếu muốn khởi tạo lại toàn bộ dữ liệu (mất đơn cũ).
- MySQL chưa sẵn sàng: docker compose ps và docker compose logs app db.
- Dự phòng: dùng JAR H2 đã tải sẵn và chạy thử trước, không phụ thuộc Docker trong buổi thuyết trình.

## Giới hạn
Bản demo single restaurant, thanh toán xác nhận thủ công, pizza size là món riêng, không có topping entity riêng, giảm giá, chuyển bàn, trạng thái từng món, CRUD danh mục đầy đủ hay kho. Không tuyên bố đây là hệ thống thương mại hoặc đã kiểm thử browser E2E.
