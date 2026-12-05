# Pizza Home iPOS — J2EE (COS141)

Ứng dụng quản lý bán hàng nhà hàng pizza, thực hiện bằng Java Spring Boot. Seminar buổi 3, nhóm 15: **Tìm kiếm, sắp xếp và phân trang**. Demo sử dụng dữ liệu giả lập, không phải hệ thống đang vận hành của Pizza Home Phú Quốc.

## 1. Technology stack

| Công nghệ | Phiên bản / mục đích |
|---|---|
| Java | JDK 21 LTS |
| Maven | Khuyến nghị 3.9+ |
| Spring Boot | 3.5.0 |
| Spring MVC + Thymeleaf | Giao diện server-side |
| Spring Data JPA + Hibernate | ORM và repository |
| MySQL | 8.4, database chính |
| H2 | Database file cho local/offline |
| Spring Security | Login, BCrypt, role-based authorization, CSRF |
| Jakarta Validation | Kiểm tra dữ liệu |
| JUnit, Spring Boot Test, MockMvc | Kiểm thử |
| Playwright (Python) | Browser E2E và video demo |
| Docker Compose V2 | Chạy app/DB local |
| GitHub Actions | Build, test, đóng gói JAR, ghi demo |

## 2. Quick start — Windows 11 và Ubuntu/Linux

**Hướng dẫn đầy đủ từng bước:** [docs/LOCAL_SETUP.md](docs/LOCAL_SETUP.md). Bao gồm cài đặt, JAVA_HOME/PATH, VS Code, MySQL, Maven, reset dữ liệu, troubleshooting và record demo.

### 2.1 Windows 11 (PowerShell)

```powershell
winget install --exact --id Git.Git
winget install --exact --id EclipseAdoptium.Temurin.21.JDK
winget install --exact --id Microsoft.VisualStudioCode
```

Tải [Maven binary ZIP](https://maven.apache.org/download.cgi), giải nén vào thư mục riêng và thêm thư mục bin vào User Path. Đặt JAVA_HOME trỏ đến JDK 21. Mở lại PowerShell/VS Code.

```powershell
java -version
javac -version
mvn -v
git --version
code --version
```

Nếu chạy MySQL, cài và mở [Docker Desktop](https://docs.docker.com/desktop/setup/install/windows-install/), kiểm tra `docker version` và `docker compose version`.

### 2.2 Ubuntu/Linux (Bash)

Trên Ubuntu / Debian-based có JDK 21:

```bash
sudo apt update
sudo apt install -y git openjdk-21-jdk maven
java -version
javac -version
mvn -v
git --version
```

Tải [VS Code .deb](https://code.visualstudio.com/download) và cài từ thư mục chứa một file .deb đã tải:

```bash
sudo apt install ./code_*.deb
code --version
```

Nếu distro không có JDK 21 hoặc Maven đủ mới, xem [LOCAL_SETUP.md](docs/LOCAL_SETUP.md) để chọn binary phù hợp. Với MySQL, cài [Docker Engine + Compose plugin](https://docs.docker.com/engine/install/ubuntu/) và xác nhận engine hoạt động. Các distro khác dùng package manager tương ứng.

### 2.3 Clone và mở IDE (cả hai OS)

```bash
git clone https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza.git
cd J2EE_IPos_Home_Pizza
code .
```

Nếu đã clone: `git status` rồi `git pull --ff-only` trên main khi không có thay đổi cần giữ.

```bash
code --install-extension vscjava.vscode-java-pack
code --install-extension vmware.vscode-boot-dev-pack
mvn clean verify
```

Spring Boot Extension Pack là tùy chọn. Mở đúng thư mục có pom.xml, đợi Maven import, dùng Java: Configure Java Runtime trong Command Palette để chọn JDK 21. Lần build đầu cần Internet.

## 3. Chạy ứng dụng local

Chọn **một** trong các phương án sau. Tất cả sử dụng http://localhost:8080 mặc định. Không cần Node.js hay frontend server riêng.

### A. VS Code + H2 (nhanh nhất)

1. Ctrl+Shift+D (Run and Debug).
2. Chọn **Pizza Home — Local H2 (offline)**.
3. Nhấn F5. Chờ log Started Application.
4. Mở [http://localhost:8080](http://localhost:8080).
5. Dừng bằng Shift+F5.

Hoặc chạy từ terminal Windows/Linux:

```bash
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.address=127.0.0.1"
```

Không cần Docker/MySQL. H2 lưu trong data/ipos.mv.db tại working directory. H2 và MySQL không dùng chung dữ liệu.

### B. VS Code + MySQL 8.4 (khuyến nghị cho Seminar)

Mở Docker Desktop trên Windows hoặc Docker Engine trên Linux. Tại project root:

```bash
docker compose -f compose.yaml -f compose.vscode.yaml up -d --wait db
docker compose -f compose.yaml -f compose.vscode.yaml ps
```

Chỉ database chạy Docker. Trong VS Code, Ctrl+Shift+D > **Pizza Home — Local MySQL** > F5. Project đã cấu hình connection string, profile mysql, username/password local. Java chạy trực tiếp trên host để debug.

| Kết nối MySQL | Giá trị |
|---|---|
| Host | 127.0.0.1 |
| Host port | 3307 |
| Database | ipos |
| User | ipos |
| Password | local-demo-only |

Nếu muốn chạy Maven + MySQL không qua IDE, dùng các biến môi trường dành riêng cho PowerShell/Bash tại [LOCAL_SETUP.md §7](docs/LOCAL_SETUP.md#7-cách-b-chạy-java-trong-vs-code--mysql-trong-docker).

Dừng ứng dụng trước rồi dừng database:

```bash
docker compose -f compose.yaml -f compose.vscode.yaml stop db
```

### C. Docker Compose (app + database)

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f app
```

Mở http://localhost:8080 sau khi app start. Lần đầu cần Internet. Không chạy F5 song song.

```bash
docker compose down
```

Dữ liệu MySQL giữ trong volume db. Không thêm -v nếu muốn giữ dữ liệu.

### D. Executable JAR (offline)

Tải [pizza-home-demo đã kiểm thử – Run #43](https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions/runs/47524799810/artifacts/15934917241), hoặc bản mới nhất từ một [CI run thành công](https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions). Cần đăng nhập GitHub để tải nếu được yêu cầu; artifact có hạn lưu trữ. Giải nén ZIP vào thư mục riêng.

Windows PowerShell:
```powershell
.\start-demo.bat
```

Ubuntu/Linux:
```bash
sh start-demo.sh
```

Hoặc chạy trực tiếp JAR:
```bash
java -jar ipos-1.0.0.jar --server.address=127.0.0.1
```

Nếu tự build source: `java -jar target/ipos-1.0.0.jar --server.address=127.0.0.1`. Chỉ cần Java 21 để chạy JAR, không cần Maven, Docker hay Internet sau khi tải. JAR mặc định dùng H2; xóa biến SPRING_PROFILES_ACTIVE=mysql nếu đã đặt trước đó.

## 4. Tài khoản demo

Database mới tự tạo 30 sản phẩm mẫu, 8 bàn và 5 tài khoản. Mật khẩu chung: **Demo123!** (chỉ môi trường local). Các tài khoản được lưu hash BCrypt, không triển khai public với credential mẫu.

| Username | Role | Chức năng |
|---|---|---|
| admin | ADMIN | Staff, POS, Menu, Reports |
| manager | MANAGER | Menu, POS, Reports |
| waiter | WAITER | POS, Orders |
| kitchen | KITCHEN | Kitchen |
| cashier | CASHIER | POS, Payment, Receipt |

Logout/login khi đổi vai trò hoặc sử dụng browser profile khác nhau. Các tab trong cùng profile dùng chung session.

## 5. Kịch bản Seminar — Nhóm 15

Đăng nhập manager và mở Menu Management:

1. Kiểm tra 30 món, 5 món/trang, tổng 6 trang trên database mới.
2. Nhập keyword L, chọn category Pizza, Price low to high rồi Search / sort.
3. Bấm Next; kiểm tra keyword, category, sort, size vẫn được giữ.
4. Chuyển Price high to low; kiểm tra thứ tự giá giảm dần.
5. Keyword NO_MATCH_123 cho kết quả rỗng, không crash.
6. Truy cập http://localhost:8080/menu?size=500: server trả HTTP 400 và thông báo giới hạn 1–50.
7. Giải thích CatalogService.java, Repositories.java, WebController.java và menu.html; có thể đặt breakpoint ở PageRequest.of.

Phân trang được thực hiện trong database thông qua Spring Data JPA, không lấy toàn bộ dữ liệu về browser để chia trang. Page index bắt đầu từ 0; sắp xếp thêm id làm tie-breaker để thứ tự ổn định. Giới hạn size 1–50, page 0–10000, sort theo allowlist.

## 6. Full flow Pizza Home iPOS

1. Waiter: POS > chọn bàn trống > thêm Pepperoni L x2 và Coca Cola x2 > Send to kitchen. Tổng 428000 VND nếu chưa thay đổi giá mẫu.
2. Kitchen: Start preparing > Mark ready.
3. Waiter: mở đơn > Mark served.
4. Cashier: mở đơn > chọn CASH hoặc TRANSFER > Confirm payment > Print receipt.
5. Manager: Reports > xem doanh thu và món bán chạy; POS kiểm tra bàn đã Available.
6. Admin: Staff > quản lý tài khoản.
7. Waiter: thử truy cập /staff để minh họa HTTP 403.

Xem [kịch bản demo](docs/DEMO.md) và [hướng dẫn chi tiết](docs/LOCAL_SETUP.md).

## 7. Build, test và video

```bash
mvn clean verify
mvn "-Dtest=CatalogTest" test
mvn checkstyle:check
```

- JAR: target/ipos-1.0.0.jar.
- Test report: target/surefire-reports/.
- VS Code task: Pizza Home: Build and test.
- Có thể chạy offline bằng mvn -o verify nếu Maven cache đã đủ dependencies.

Bằng chứng phiên bản Seminar (Run #43): **20 tests pass, 0 failures, 0 errors; H2/MySQL HTTP smoke test pass; browser E2E pass.**

- [GitHub Actions Run #43](https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions/runs/47524799810)
- [Video WebM + screenshot từ ứng dụng thật](https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions/runs/47524799810/artifacts/15934763021)
- [Verification logs](https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions/runs/47524799810/artifacts/15935106570)

Các bước tự ghi hình bằng Playwright trên Windows/Linux có trong [LOCAL_SETUP.md](docs/LOCAL_SETUP.md). Các script smoke/record tạo đơn thực trên database đang chạy, nên dùng DB demo mới.

## 8. Source structure

See [Coding Standards](docs/CODING_STANDARDS.md). Maven verify also enforces the project Checkstyle rules.

```text
.vscode/                 # Launch, tasks, extensions
docs/                    # Local setup và demo
scripts/                 # HTTP smoke test, browser recording
src/main/java/com/pizzahome/ipos/
  Application.java       # Spring Boot entry point
  Category.java, Product.java, DiningTable.java # JPA entities
  SaleOrder.java, OrderItem.java, Staff.java     # JPA entities
  Stage.java, Method.java                      # Enums
  Repositories.java      # Spring Data JPA
  CatalogService.java    # Search, sort, pagination
  OrderService.java      # Transaction, order workflow
  WebController.java     # Menu, login and home
  PosController.java     # POS, orders and payment
  KitchenController.java, StaffController.java, ReportController.java
  MenuService.java, StaffService.java, ReportService.java
  ProductForm.java, WebExceptionHandler.java
  SecurityConfig.java    # Authentication / Authorization
  DemoData.java          # Dữ liệu demo
  ViewRole.java          # Role-aware views
src/main/resources/
  application.yml        # H2 default, MySQL profile
  templates/             # Thymeleaf
  static/css/            # UI
src/test/java/           # JUnit, Spring integration tests
.github/workflows/ci.yml # Build, smoke, browser test, artifacts
compose.yaml             # Full Docker local
compose.vscode.yaml      # Expose MySQL for IDE
Dockerfile
pom.xml
start-demo.bat
start-demo.sh
```

Controller tiếp nhận HTTP request, Service xử lý quy tắc nghiệp vụ và transaction, Repository truy vấn/lưu JPA entities; JdbcTemplate thực hiện báo cáo. Order giữ snapshot giá để không thay đổi lịch sử khi cập nhật giá món. Security kiểm soát quyền ở server; ẩn nút chỉ hỗ trợ UX.

## 9. Troubleshooting nhanh

| Vấn đề | Hướng xử lý |
|---|---|
| Java/Maven không nhận | Kiểm tra PATH và JAVA_HOME; mở lại IDE |
| invalid target release: 21 | mvn -v phải báo Java 21 |
| Port 8080 bận | Dừng app cũ hoặc dùng --server.port=8081 |
| MySQL connection refused | Docker healthy, host port 3307, đúng mysql profile |
| H2 already in use | Dừng app khác dùng cùng file database |
| 403 | Đăng nhập đúng vai trò; giữ CSRF cho POST |
| Dữ liệu cũ | Dừng app, sao lưu/đổi tên data rồi chạy lại H2 |

Xem chi tiết cách xử lý port, database, cache Maven, Docker và reset dữ liệu trong [LOCAL_SETUP.md](docs/LOCAL_SETUP.md). Không xóa dữ liệu hoặc volume khi chưa sao lưu.

## 10. Scope và giới hạn

Phiên bản demo nhà hàng đơn chi nhánh. Pizza size là món riêng; chưa triển khai topping entity riêng, giảm giá, chuyển bàn, trạng thái chế biến từng món, CRUD danh mục đầy đủ, inventory, online ordering, cổng thanh toán thực tế, multi-branch hoặc AI. Thanh toán xác nhận thủ công; phiếu in không phải hóa đơn thuế. Schema dùng Hibernate update cho local demo, không phải migration production.

Kết quả CI xác nhận phiên bản Seminar chạy trên môi trường GitHub Actions. Hướng dẫn IDE Windows/Linux cần được xác minh trực tiếp trên máy người dùng trước khi trình bày. Không khẳng định code coverage 100% chỉ vì tất cả test hiện có pass.

## 11. Documentation

- [Coding Standards](docs/CODING_STANDARDS.md)
- [Local setup — Windows 11 & Ubuntu/Linux](docs/LOCAL_SETUP.md)
- [Windows VS Code quick guide](docs/WINDOWS_VSCODE.md)
- [Demo script](docs/DEMO.md)
- [Spring Boot documentation](https://docs.spring.io/spring-boot/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/)
- [VS Code Java](https://code.visualstudio.com/docs/languages/java)
- [Maven install](https://maven.apache.org/install.html)
