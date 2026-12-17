# Hệ thống Quản lý Bán hàng (Spring Boot 4.2 + PostgreSQL + Render - COS141)

Dự án đồ án môn học **COS141 - Phát triển Ứng dụng với J2EE** (Đề tài số 3: **Quản lý bán hàng**), xây dựng trọn vẹn kiến thức 8 chương giáo trình với **Java 21**, **Spring Boot 4.2.0**, **Thymeleaf Layout Dialect**, **Jakarta Validation**, **Spring Data JPA (PostgreSQL 16)**, **Spring Security 7**, **JUnit 5 / Mockito / H2**, **Docker** và triển khai trực tuyến trên **Render**.

## 1. Tính năng & Nghiệp vụ cốt lõi

- **Quản lý Sản phẩm & Danh mục**: CRUD sản phẩm, upload hình ảnh, tìm kiếm theo từ khóa, lọc theo danh mục, sắp xếp, phân trang (`Pageable`), cảnh báo tồn kho thấp.
- **Quản lý Khách hàng**: CRUD hồ sơ khách hàng, kiểm tra trùng số điện thoại, liên kết tài khoản đăng nhập.
- **Giỏ hàng & Đơn hàng**:
  - Giỏ hàng lưu theo phiên làm việc (`@SessionScope`), kiểm tra tồn kho ngay khi thêm/cập nhật.
  - **Kiểm tra tồn kho & Trừ kho an toàn (`@Transactional`)**: Kiểm tra tồn kho trước khi lập đơn, trừ tồn kho nguyên tử, tự động hoàn trả tồn kho khi hủy đơn.
  - **Tính tổng tiền tự động**: Tính `lineTotal = unitPrice * quantity`, `subtotal`, `discountAmount`, `totalAmount` cho đơn hàng và cộng thuế VAT 10% cho hóa đơn.
  - **Cập nhật trạng thái đơn hàng theo vòng đời hợp lệ**: `PENDING -> CONFIRMED -> SHIPPING -> COMPLETED` hoặc `CANCELLED` (chặn chuyển trạng thái sai quy trình).
- **Quản lý Hóa đơn**: Tự động phát hành hóa đơn VAT gắn 1-1 với đơn hàng, xác nhận thanh toán (`UNPAID -> PAID`), hoàn tiền (`REFUNDED`) khi hủy đơn, hỗ trợ in hóa đơn.
- **Xác thực & Phân quyền 2 giao diện tách biệt (Spring Security 7)**:
  - **Cửa hàng (`/`, `/products`, `/cart/**`)**: Dành chung cho Khách vãng lai (chưa đăng nhập) và Khách hàng (`ROLE_USER`), chỉ hiển thị chức năng xem sản phẩm dạng thẻ và quản lý giỏ hàng; đăng nhập xong sẽ đặt hàng và xem đơn/hóa đơn cá nhân (`/orders/**`, `/invoices/{id}`).
  - **Khu vực Bán hàng / Quản trị (`/admin/**`)**: Giao diện sidebar riêng cho `ROLE_ADMIN` (Dashboard `/admin`, Sản phẩm `/admin/products`, Khách hàng `/admin/customers`, Đơn hàng `/admin/orders`, Hóa đơn `/admin/invoices`). Đăng nhập `admin` tự động chuyển vào `/admin`, đăng nhập `user` tự động chuyển về `/`.
- **REST API**: Cung cấp API JSON tại `/api/products/**` và `/api/orders/**` kèm xử lý ngoại lệ tập trung (`GlobalExceptionHandler`).

## 2. Yêu cầu môi trường

- **JDK 21** trở lên (khuyến nghị OpenJDK / Eclipse Temurin 21).
- **Apache Maven 3.9+** (hoặc dùng Maven tích hợp trong IntelliJ IDEA).
- **PostgreSQL 16+** (cài cục bộ kèm pgAdmin 4, hoặc chạy qua Docker Compose / Render PostgreSQL).

## 3. Hướng dẫn cài đặt & chạy cục bộ

### Bước 1: Tạo cơ sở dữ liệu PostgreSQL
Mở **pgAdmin 4** hoặc `psql` và tạo database rỗng tên `sales_management_db`:

```sql
CREATE DATABASE sales_management_db;
```

Cập nhật tài khoản/mật khẩu PostgreSQL trong `src/main/resources/application.properties` (mặc định `postgres` / `postgres`):

```properties
spring.datasource.username=postgres
spring.datasource.password=mat_khau_cua_ban
```

Khi khởi chạy, Hibernate (`ddl-auto=update`) và `DataSeeder` sẽ tự động tạo đủ 9 bảng cùng dữ liệu mẫu.

### Bước 2: Chạy ứng dụng
```bash
mvn spring-boot:run
```
Hoặc chạy nhanh cả PostgreSQL 16 + Spring Boot bằng **Docker Compose**:
```bash
docker compose up --build
```

### Bước 3: Truy cập hệ thống
Mở trình duyệt tại: **http://localhost:8080**

| Vai trò | Tên đăng nhập | Mật khẩu | Quyền hạn |
| :--- | :--- | :--- | :--- |
| Quản trị / Bán hàng (`ROLE_ADMIN`) | `admin` | `admin123` | Tự chuyển vào `/admin`: Dashboard, CRUD sản phẩm/khách hàng, tạo đơn tại quầy, duyệt/hủy đơn, xác nhận hóa đơn |
| Khách hàng (`ROLE_USER`) | `user` | `user123` | Tự chuyển về `/`: Xem sản phẩm, quản lý giỏ hàng, thanh toán đặt hàng, xem đơn hàng & hóa đơn cá nhân |

## 4. Triển khai trực tuyến lên Render (Miễn phí)

Dự án đã cấu hình sẵn tệp `render.yaml` (Render Blueprint) và `Dockerfile` tối ưu bộ nhớ (`-Xmx384m`) + hỗ trợ cổng động `${PORT}`:
1. Đẩy mã nguồn lên **GitHub** (đảm bảo `pom.xml`, `Dockerfile`, `render.yaml` nằm ở thư mục gốc repository).
2. Đăng nhập [Render Dashboard](https://dashboard.render.com) -> chọn **New + -> Blueprint** -> kết nối repository GitHub.
3. Render sẽ tự động tạo cơ sở dữ liệu **PostgreSQL 16** (`sales-management-db`) và **Web Service** (`quan-ly-ban-hang-cos141`), tự gắn biến môi trường `PGHOST`, `PGPORT`, `PGDATABASE`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` và triển khai ứng dụng công khai qua HTTPS.

## 5. Kiểm thử tự động & Đóng gói JAR

```bash
# Chạy toàn bộ Unit Test (Mockito) & Integration Test (H2 MODE=PostgreSQL + MockMvc)
mvn test

# Đóng gói thành file JAR thực thi
mvn clean package
java -jar target/sales-0.0.1-SNAPSHOT.jar
```
