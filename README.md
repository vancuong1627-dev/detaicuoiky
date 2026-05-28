# Hệ thống Quản lý và Đặt Sân Thể thao (Cầu lông / Bóng đá)

Hệ thống web giúp quản lý lịch đặt sân, khách hàng và doanh thu cho sân thể thao.

## Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| **Ngôn ngữ** | Java 17+ |
| **Web Server** | Apache Tomcat 9 |
| **Frontend** | JSP + CSS |
| **Database** | MySQL |
| **IDE** | IntelliJ IDEA |

## Các chương đã triển khai

| Chương | Nội dung | Files chính |
|--------|----------|-------------|
| **Ch.5 - JDBC** | Kết nối MySQL, CRUD sân/hội viên/booking/hóa đơn, cập nhật realtime trạng thái sân | `server/db/*.java` |
| **Ch.2 & 7 - Networking & Multithreading** | Kiến trúc Client-Server (Socket), multi-thread xử lý đồng thời, synchronized để tránh xung đột đặt sân | `server/BookingServer.java`, `server/ClientHandler.java`, `server/service/BookingService.java` |
| **Ch.3 - I/O Streams** | Xuất hóa đơn thanh toán ra file .txt bằng BufferedWriter/PrintWriter | `client/io/InvoiceExporter.java` |
| **Ch.4 - XML** | Lưu trữ ca làm việc nhân viên bằng XML (DOM Parser + Transformer) | `server/xml/ShiftXmlManager.java`, `data/shifts.xml` |
| **Ch.6 - Security** | Hash mật khẩu SHA-256 + salt, phân quyền ADMIN/STAFF/CUSTOMER | `server/security/AuthService.java` |

## Cấu trúc thư mục

```
src/
├── common/          # Models & Protocol (shared)
│   ├── model/       # User, Court, Member, Booking, Invoice, Shift
│   └── protocol/    # ActionType, Request, Response
├── server/          # Server-side
│   ├── db/          # JDBC DAOs
│   ├── security/    # SHA-256 Auth
│   ├── service/     # Business logic (synchronized)
│   ├── servlet/     # Web Servlets
│   └── xml/         # XML shift manager
├── client/          # Desktop client (Swing)
│   ├── ui/          # Giao diện
│   ├── network/     # Socket client
│   └── io/          # Xuất hóa đơn
├── webapp/          # Web frontend
│   ├── WEB-INF/     # web.xml
│   ├── css/         # Stylesheet
│   └── *.jsp        # Trang web
├── data/            # XML data
└── resources/       # SQL init script
```

## Hướng dẫn cài đặt và chạy

### Yêu cầu
- **Java JDK 17+**
- **MySQL Server** (đang chạy)
- **Apache Tomcat 9** (tải tại: https://tomcat.apache.org/download-90.cgi)

### Bước 1: Tạo Database
```sql
-- Chạy file src/resources/db_init.sql trong MySQL
-- Hoặc dùng command line:
mysql -u root -p < src/resources/db_init.sql
```

### Bước 2: Cấu hình Database
Mở file `src/server/db/DatabaseConnection.java` và sửa thông tin kết nối:
```java
private static final String USER = "your_mysql_user";
private static final String PASSWORD = "your_mysql_password";
```

### Bước 3: Deploy lên Tomcat
```powershell
# Sửa đường dẫn Tomcat trong deploy.ps1 nếu cần
# Chạy script deploy
powershell -ExecutionPolicy Bypass -File deploy.ps1
```

### Bước 4: Khởi động Tomcat
```powershell
# Set JAVA_HOME và CATALINA_HOME
$env:JAVA_HOME = "C:\Program Files\Java\jdk-19"
$env:CATALINA_HOME = "đường_dẫn_tomcat"
# Khởi động
cmd /c "$env:CATALINA_HOME\bin\catalina.bat run"
```

### Bước 5: Truy cập web
Mở trình duyệt: **http://localhost:8082/**

## Tài khoản mặc định

| Username | Password | Quyền |
|----------|----------|-------|
| `admin` | `admin123` | Quản lý (toàn quyền) |
| `staff1` | `staff123` | Nhân viên |
| `staff2` | `staff123` | Nhân viên |

## Chức năng chính

- **Trang chủ**: Xem danh sách sân và trạng thái (Trống/Đã đặt/Đang chơi)
- **Đặt sân**: Chọn sân, ngày giờ, đặt sân online
- **Quản lý hội viên**: Thêm/sửa/xóa hội viên
- **Thanh toán**: Tạo hóa đơn, xuất file .txt
- **Thống kê doanh thu**: Xem doanh thu theo khoảng thời gian (Admin)
- **Ca làm việc**: Quản lý ca nhân viên bằng XML (Admin)
- **Quản lý nhân viên**: Thêm/sửa tài khoản nhân viên (Admin)
