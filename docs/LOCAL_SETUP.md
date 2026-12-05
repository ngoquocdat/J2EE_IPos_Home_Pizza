# Hướng dẫn chạy Pizza Home iPOS trên Windows 11 và Ubuntu/Linux

Áp dụng cho source trên branch `main`. Project Maven, Java 21, Spring Boot 3.5.0, Thymeleaf, Spring Security, Spring Data JPA. Không cần Node.js, npm, Tomcat riêng hoặc cài đặt frontend riêng: Spring Boot phục vụ cả backend và giao diện.

## 1. Chọn cách chạy

| Cách chạy | Cần cài | Database | Dùng khi nào |
|---|---|---|---|
| VS Code + F5 (H2) | JDK, VS Code, Git; Maven để build/test | H2 file | Demo nhanh và debug source |
| VS Code + F5 (MySQL) | Như trên + Docker Compose V2 | MySQL 8.4 | Demo đúng nội dung MySQL của môn |
| Terminal + Maven | JDK, Maven, Git | H2 hoặc MySQL | Build, test, chạy không qua IDE |
| Docker Compose toàn bộ | Docker + Compose V2, Git | MySQL 8.4 | Chạy cả app và database trong container |
| JAR offline | Java 21 | H2 file | Phương án dự phòng khi không có Internet |

Chỉ chạy **một** instance ứng dụng ở cổng 8080 tại một thời điểm. H2 và MySQL lưu dữ liệu riêng, không tự đồng bộ. Dữ liệu mẫu không phải menu hay giá thực tế của nhà hàng.

## 2. Chuẩn bị Windows 11 (PowerShell)

### 2.1 Cài Git, Java JDK 21, VS Code

Mở Windows Terminal / PowerShell:

```powershell
winget install --exact --id Git.Git
winget install --exact --id EclipseAdoptium.Temurin.21.JDK
winget install --exact --id Microsoft.VisualStudioCode
```

Nếu WinGet không có sẵn, tải installer từ [Git for Windows](https://git-scm.com/download/win), [Eclipse Temurin 21](https://adoptium.net/temurin/releases/?version=21) và [VS Code](https://code.visualstudio.com/download). Cần JDK, không chỉ JRE, để compile source.

### 2.2 Cài Maven

1. Tải Apache Maven 3.9.x binary ZIP từ [Apache Maven](https://maven.apache.org/download.cgi).
2. Giải nén vào thư mục riêng, ví dụ `C:\Tools\apache-maven-3.9.x` (thay 3.9.x bằng phiên bản thực tế).
3. Mở Start, tìm **Edit the system environment variables** > Environment Variables.
4. Trong User variables, đặt `JAVA_HOME` trỏ đến thư mục gốc JDK 21 thực tế, không phải thư mục bin.
5. Thêm `%JAVA_HOME%\bin` và thư mục `bin` của Maven vào Path. Đưa JDK 21 lên trước Java cũ nếu cần.
6. Đóng và mở lại toàn bộ VS Code / PowerShell để nhận môi trường mới.

Kiểm tra:

```powershell
java -version
javac -version
mvn -v
git --version
code --version
$env:JAVA_HOME
Get-Command java, javac, mvn
```

Mong đợi: Java/Javac 21, Maven 3.9+ và Maven báo Java version 21. Nếu khác, sửa JAVA_HOME và PATH. [Tài liệu Maven](https://maven.apache.org/install.html).

### 2.3 Cài Docker nếu chọn MySQL

Bỏ qua nếu chỉ dùng H2 hoặc JAR offline.

- Cài [Docker Desktop for Windows](https://docs.docker.com/desktop/setup/install/windows-install/), bật WSL 2/virtualization theo hướng dẫn nếu được yêu cầu. Sử dụng Linux containers.
- Mở Docker Desktop và đợi engine sẵn sàng.

```powershell
docker version
docker compose version
docker info
```

Compose V2 sử dụng lệnh `docker compose`, không phải `docker-compose` cũ.

## 3. Chuẩn bị Ubuntu/Linux (Bash)

### 3.1 Cài Git, JDK 21, Maven

Trên Ubuntu hoặc distro Debian-based có gói JDK 21:

```bash
sudo apt update
sudo apt install -y git openjdk-21-jdk maven
java -version
javac -version
mvn -v
git --version
```

Nếu distro không có JDK 21 trong apt, cài từ [Eclipse Temurin](https://adoptium.net/installation/). Nếu Maven apt cũ hơn 3.9, tải Maven 3.9.x binary tar.gz theo [Apache Maven](https://maven.apache.org/install.html), giải nén và thêm thư mục bin vào PATH trong ~/.bashrc. Với Fedora/Arch hoặc distro khác, dùng package manager tương ứng hoặc binary chính thức; không dùng apt trên các distro không hỗ trợ apt.

Nếu có nhiều JDK trên Ubuntu, chọn Java và Javac 21:

```bash
sudo update-alternatives --config java
sudo update-alternatives --config javac
export JAVA_HOME="$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")"
export PATH="$JAVA_HOME/bin:$PATH"
echo "$JAVA_HOME"
mvn -v
```

Hai lệnh export chỉ áp dụng cho shell hiện tại. Sau khi xác nhận JDK đúng, lưu JAVA_HOME và PATH phù hợp trong ~/.bashrc (hoặc file cấu hình shell của bạn).

### 3.2 Cài VS Code

Tải gói .deb phù hợp kiến trúc máy từ [VS Code](https://code.visualstudio.com/download) rồi cài qua apt, ví dụ từ thư mục chứa file tải về:

```bash
sudo apt install ./code_*.deb
code --version
```

Chỉ để một file code_*.deb phù hợp trong thư mục hoặc chỉ định chính xác tên file. Xem [hướng dẫn Linux chính thức](https://code.visualstudio.com/docs/setup/linux).

### 3.3 Cài Docker nếu chọn MySQL

Thực hiện theo [Docker Engine on Ubuntu](https://docs.docker.com/engine/install/ubuntu/) để thêm repository chính thức và cài Docker Engine cùng Compose plugin. Các distro khác xem [Docker Engine](https://docs.docker.com/engine/install/).

```bash
sudo systemctl enable --now docker
docker version
docker compose version
docker info
```

Nếu báo permission denied khi truy cập Docker socket, sử dụng sudo với các lệnh Docker hoặc thiết lập quyền theo [Docker post-installation](https://docs.docker.com/engine/install/linux-postinstall/). Nhóm docker có quyền tương đương root; chỉ cấp trên máy dev đáng tin cậy. Nếu chạy Docker Desktop hoặc rootless Docker, làm theo hướng dẫn tương ứng thay vì systemctl hệ thống.

## 4. Clone / cập nhật source (cả hai OS)

Mở terminal tại thư mục lưu project:

```bash
git clone https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza.git
cd J2EE_IPos_Home_Pizza
code .
```

Nếu đã clone, mở terminal tại repo và chạy `git status`, sau đó `git pull --ff-only` trên main khi không có thay đổi cần giữ. Không xóa/ghi đè công việc local để ép pull.

Mở đúng thư mục chứa pom.xml, .vscode và src. Nếu lệnh code không có trên PATH, mở VS Code > File > Open Folder và chọn thư mục project.

Cài extensions bằng terminal hoặc Extensions panel:

```bash
code --install-extension vscjava.vscode-java-pack
code --install-extension vmware.vscode-boot-dev-pack
```

Extension thứ hai là tùy chọn. Chọn Trust Workspace nếu bạn tin tưởng source; chờ Java/Maven import hoàn tất. Ctrl+Shift+P > Java: Configure Java Runtime > kiểm tra project sử dụng JDK 21.

## 5. Build và kiểm thử

Tại project root, trên cả PowerShell và Bash:

```bash
mvn clean verify
```

Bản Seminar CI Run #43 có 20/20 test pass, HTTP smoke test H2/MySQL và browser E2E pass. Local cần tự xác minh kết quả tương tự. Maven phải tải dependencies trong lần build đầu, cần Internet. Test mặc định dùng H2 in-memory và không cần MySQL.

- Chạy riêng nhóm 15: `mvn "-Dtest=CatalogTest" test`.
- Báo cáo test: `target/surefire-reports/`.
- JAR sau build: `target/ipos-1.0.0.jar`.
- VS Code: Testing sidebar để chạy JUnit, hoặc Ctrl+Shift+P > Tasks: Run Task > Pizza Home: Build and test.
- Sau khi đã cache đủ dependencies: thử `mvn -o verify` trước buổi demo; nếu thiếu dependency, build online trước. JAR đã đóng gói không cần cache Maven.

## 6. Cách A: Chạy H2 trực tiếp từ source

### VS Code (Windows và Linux)

1. Ctrl+Shift+D để mở Run and Debug.
2. Chọn **Pizza Home — Local H2 (offline)** trong dropdown.
3. F5 (debug) hoặc Ctrl+F5 (run without debugging).
4. Chờ terminal có log Tomcat started on port 8080 và Started Application.
5. Mở [http://localhost:8080](http://localhost:8080).
6. Dừng bằng Shift+F5 hoặc Stop trên debug toolbar.

Không cần chạy MySQL. Database H2 mặc định lưu dưới `data/ipos.mv.db` trong project root. Fresh database có 30 món, 8 bàn và 5 tài khoản; dữ liệu đã sửa trước đó không bị reset tự động.

### Maven terminal (Windows/Linux)

```bash
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.address=127.0.0.1"
```

Dừng bằng Ctrl+C. Để chạy JAR vừa build:

```bash
java -jar target/ipos-1.0.0.jar --server.address=127.0.0.1
```

## 7. Cách B: Chạy Java trong VS Code + MySQL trong Docker

Dùng khi cần giải thích JPA/MySQL trong buổi học. Đảm bảo Docker engine đang chạy và không có app khác giữ cổng 8080.

```bash
docker compose -f compose.yaml -f compose.vscode.yaml up -d --wait db
docker compose -f compose.yaml -f compose.vscode.yaml ps
```

Lệnh chỉ chạy service db. MySQL expose cổng 3307 trên localhost, tránh xung đột cổng 3306. Có thể dùng task **Pizza Home: Start MySQL for VS Code** thay cho terminal.

| Setting | Value |
|---|---|
| Host | 127.0.0.1 |
| Host port | 3307 |
| Container port | 3306 |
| Database | ipos |
| User | ipos |
| Password | local-demo-only (chỉ demo) |
| Profile | mysql |

Mở Run and Debug > **Pizza Home — Local MySQL** > F5. Cấu hình .vscode/launch.json đã đặt profile và biến môi trường kết nối.

### Không dùng IDE: Maven + MySQL (PowerShell Windows)

```powershell
$env:SPRING_PROFILES_ACTIVE = 'mysql'
$env:DB_URL = 'jdbc:mysql://127.0.0.1:3307/ipos?allowPublicKeyRetrieval=true&useSSL=false'
$env:DB_USER = 'ipos'
$env:DB_PASSWORD = 'local-demo-only'
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.address=127.0.0.1"
```

Sau khi Ctrl+C dừng ứng dụng, xóa biến vừa đặt trong shell để lần chạy H2 không vô tình dùng MySQL:

```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE, Env:DB_URL, Env:DB_USER, Env:DB_PASSWORD -ErrorAction SilentlyContinue
```

### Không dùng IDE: Maven + MySQL (Bash Linux)

```bash
SPRING_PROFILES_ACTIVE=mysql \
DB_URL='jdbc:mysql://127.0.0.1:3307/ipos?allowPublicKeyRetrieval=true&useSSL=false' \
DB_USER=ipos DB_PASSWORD=local-demo-only \
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.address=127.0.0.1"
```

Các biến chỉ áp dụng cho lệnh này.

### Kiểm tra dữ liệu MySQL thực tế

```bash
docker compose -f compose.yaml -f compose.vscode.yaml exec db mysql -u ipos -p ipos
```

Nhập mật khẩu local-demo-only khi được hỏi. Trong MySQL shell:

```sql
SHOW TABLES;
SELECT COUNT(*) FROM products;
SELECT id, name, price FROM products ORDER BY price ASC, id ASC LIMIT 5 OFFSET 0;
SELECT id, name, price FROM products ORDER BY price ASC, id ASC LIMIT 5 OFFSET 5;
SELECT id, stage, paid_amount FROM sales_orders ORDER BY id DESC;
EXIT;
```

Hai câu SELECT LIMIT/OFFSET minh họa nguyên lý phân trang; Hibernate có thể sinh cú pháp SQL khác tương đương tùy dialect. Xem query Hibernate khi cần bằng cách thêm tham số `--spring.jpa.show-sql=true` vào launch args (không bắt buộc). Chỉ dùng demo credentials với localhost.

Dừng app rồi dừng database (không xóa dữ liệu):

```bash
docker compose -f compose.yaml -f compose.vscode.yaml stop db
```

## 8. Cách C: Chạy cả app và MySQL bằng Docker Compose

Không chạy F5 hoặc Maven song song. Cần Docker + Compose V2, Internet lần đầu để pull image và tải dependencies.

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f app
```

Khi app đã start, mở http://localhost:8080. Ctrl+C khi đang xem logs chỉ thoát logs, không dừng container.

```bash
docker compose down
```

Database lưu trong named volume db. Không thêm -v nếu muốn giữ dữ liệu. Dockerfile build JAR và chạy test trong build stage, sau đó chạy bằng Java 21 runtime image.

## 9. Cách D: JAR offline dự phòng

Tải [artifact đã kiểm thử của Seminar](https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions/runs/47524799810/artifacts/15934917241) hoặc chọn artifact pizza-home-demo trong [CI runs](https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions) có kết quả success. GitHub có thể yêu cầu đăng nhập; artifact có thời hạn lưu trữ, nên lưu ZIP trước buổi học. Nếu artifact hết hạn, build từ source bằng mvn clean verify và lấy JAR trong target.

Giải nén toàn bộ vào thư mục riêng. Dừng app đang chạy trước.

Windows PowerShell:

```powershell
.\start-demo.bat
# Hoặc:
java -jar ipos-1.0.0.jar --server.address=127.0.0.1
```

Ubuntu/Linux:

```bash
sh start-demo.sh
# Hoặc:
java -jar ipos-1.0.0.jar --server.address=127.0.0.1
```

Chỉ cần Java 21, không cần Maven/Docker/Internet sau khi tải. JAR dùng H2 và dữ liệu trong thư mục chạy. Nếu đã đặt biến SPRING_PROFILES_ACTIVE=mysql trong shell, xóa biến trước khi chạy H2.

## 10. Demo và xác nhận readiness

Tất cả tài khoản demo mặc định có password **Demo123!**. Chỉ dùng trên máy local.

| Username | Vai trò | Màn hình |
|---|---|---|
| manager | Quản lý | Menu, Reports |
| waiter | Phục vụ | POS, Orders |
| kitchen | Bếp | Kitchen |
| cashier | Thu ngân | POS, Payment, Receipt |
| admin | Quản trị | Staff |

### Nhóm 15 (trọng tâm Seminar)

1. manager đăng nhập, chọn Menu Management.
2. Kiểm tra 30 sản phẩm, 5 bản ghi/trang, tổng 6 trang trên database mới.
3. Từ khóa L, Category Pizza, Price low to high, Search / sort.
4. Next: giữ keyword, category, sort, size; page tăng 1.
5. Chuyển Price high to low; bấm Search / sort.
6. Từ khóa NO_MATCH_123: không có kết quả, không crash.
7. Nhập URL http://localhost:8080/menu?size=500 để bỏ qua giới hạn input browser; server trả HTTP 400.
8. Quay lại Menu; đặt breakpoint CatalogService.java tại PageRequest.of nếu cần giải thích.

### Toàn bộ ứng dụng

waiter: POS > Open table > tìm Pepperoni L, thêm 2; tìm Coca Cola, thêm 2 > tổng 428000 VND nếu giá seed chưa thay đổi > Send to kitchen.
kitchen: Start preparing > Mark ready.
waiter: mở order > Mark served.
cashier: mở order > Confirm payment (CASH) > Print receipt.
manager: Reports > kiểm tra doanh thu, món bán chạy; POS xác nhận bàn Available.
admin: Staff > quản lý tài khoản.
waiter: truy cập /staff trực tiếp để minh họa HTTP 403.

Logout/login giữa các role hoặc dùng các browser profile khác nhau; nhiều tab cùng profile chia sẻ session.

### Chạy kiểm thử và ghi video tùy chọn

CI đã ghi video và ảnh từ browser thật: [Seminar recording](https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions/runs/47524799810/artifacts/15934763021), [verification logs](https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions/runs/47524799810/artifacts/15935106570).

Để tự ghi lại trên local, cần Python 3 và Internet để cài Playwright/Chromium lần đầu; dùng database demo mới, không dùng dữ liệu cần giữ. Các script thực hiện đơn hàng thật trên database đang chạy.

Windows PowerShell:

```powershell
py -3 -m venv .venv
.\.venv\Scripts\python.exe -m pip install playwright
.\.venv\Scripts\python.exe -m playwright install chromium
.\.venv\Scripts\python.exe scripts\record_demo.py http://127.0.0.1:8080
```

Ubuntu/Linux:

```bash
sudo apt install -y python3 python3-venv
python3 -m venv .venv
.venv/bin/python -m pip install playwright
.venv/bin/python -m playwright install --with-deps chromium
.venv/bin/python scripts/record_demo.py http://127.0.0.1:8080
```

Video WebM và PNG trong demo-recording/. Chạy HTTP smoke test (cũng tạo đơn thật) bằng `py -3 scripts/smoke.py http://127.0.0.1:8080` trên Windows hoặc `python3 scripts/smoke.py http://127.0.0.1:8080` trên Linux.

## 11. Troubleshooting

| Lỗi | Cách xử lý |
|---|---|
| java/javac/mvn not recognized | Kiểm tra PATH, JAVA_HOME; mở lại terminal/IDE |
| invalid target release: 21 | mvn -v phải báo Java 21; chọn đúng JDK |
| Maven cannot resolve dependency | Kiểm tra mạng, proxy, Maven settings; build online trước |
| VS Code chưa nhận project | Mở thư mục có pom.xml, Trust Workspace, chờ import; Java: Clean Java Language Server Workspace nếu cần |
| Port 8080 already in use | Dừng đúng app cũ hoặc đổi server.port sang 8081 |
| Database connection refused | Kiểm tra docker compose ps, MySQL healthy, profile mysql và host port 3307 |
| Access denied MySQL | Kiểm tra username/password; volume cũ có thể lưu credential cũ |
| Public Key Retrieval is not allowed | Dùng DB_URL local đã cấu hình; chỉ dùng tùy chọn không TLS trên localhost/dev |
| H2 database already in use | Dừng app khác dùng cùng file data/ipos.mv.db; không xóa file lock khi app còn chạy |
| 403 Forbidden | Role không đủ quyền hoặc POST thiếu CSRF; đăng nhập đúng role |
| Ít hơn 30 sản phẩm | Kiểm tra database đã có dữ liệu cũ; dùng database demo mới nếu cần |
| Docker permission denied | Kiểm tra engine và quyền theo tài liệu Docker; không cấp quyền bừa bãi |

Kiểm tra port Windows:

```powershell
Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
```

Linux:

```bash
ss -ltnp 'sport = :8080'
```

Nếu không thể giải phóng cổng, chạy JAR với `--server.port=8081` hoặc chỉnh args của cấu hình VS Code; truy cập localhost:8081.

### Reset dữ liệu H2 an toàn

Dừng ứng dụng. Từ project root (hoặc thư mục JAR), đổi tên thư mục data để sao lưu; khởi động lại tạo dữ liệu demo mới. Chọn tên backup chưa tồn tại.

Windows: `Rename-Item -Path data -NewName data-backup`

Linux: `mv data data-backup`

Nếu chưa có thư mục data thì bỏ qua.

### Reset MySQL (chỉ khi chắc chắn muốn xóa dữ liệu)

Dừng app, sao lưu dữ liệu cần giữ. Lệnh sau xóa named volume cùng toàn bộ dữ liệu MySQL của project:

```bash
docker compose -f compose.yaml -f compose.vscode.yaml down -v
```

Sau đó chạy lại lệnh khởi động db tương ứng. Không dùng reset nếu chỉ muốn stop/start.

## 12. Checklist trước buổi học

- [ ] Java 21 / Maven 3.9+ / VS Code và extension hoạt động.
- [ ] Clone/pull main; mvn clean verify thành công.
- [ ] F5 khởi động đúng profile, đăng nhập manager.
- [ ] Demo nhóm 15 đủ tình huống thành công, lỗi HTTP 400.
- [ ] Full flow POS và hóa đơn, báo cáo, quyền truy cập.
- [ ] Có ZIP JAR và video dự phòng, thử chạy offline.
- [ ] Không bật breakpoint trước khi demo nếu không chủ định debug.
- [ ] Kiểm tra dữ liệu mẫu và giá trước khi trình chiếu.

## Tài liệu chính thức

- [Java trên Windows](https://learn.microsoft.com/windows/dev-environment/java)
- [Maven installation](https://maven.apache.org/install.html)
- [VS Code Java](https://code.visualstudio.com/docs/languages/java)
- [Docker Desktop Windows](https://docs.docker.com/desktop/setup/install/windows-install/)
- [Docker Engine Ubuntu](https://docs.docker.com/engine/install/ubuntu/)
- [Spring Boot Maven plugin](https://docs.spring.io/spring-boot/maven-plugin/run.html)

Ghi chú xác minh: phiên bản Seminar đã chạy trên GitHub Actions với H2 và MySQL, 20 tests và browser E2E. Các bước cài đặt và launch VS Code trên máy Windows/Linux cá nhân chưa được thực thi trực tiếp từ môi trường này; cần kiểm tra tại máy sử dụng. Không thay đổi nghiệp vụ trong lần cập nhật tài liệu này.
