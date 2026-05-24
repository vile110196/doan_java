# E-Commerce Web Application (Java Spring Boot Version)

Dự án Website mua sắm trực tuyến (E-Commerce) đã được chuyển đổi từ nền tảng **Node.js (Express & EJS)** sang **Java Spring Boot, Spring Data MongoDB và Thymeleaf**. Website giữ nguyên giao diện hiện đại (Lazada-inspired) và toàn bộ các tính năng client/admin.

---

## 🚀 Các Tính Năng Chính

### 1. Phân hệ Khách hàng (Client Side)
* **Trang chủ & Danh mục:** Hiển thị banner khuyến mãi, tự động tính số lượng sản phẩm trong mỗi danh mục, phân chia danh mục sản phẩm trực quan.
* **Tìm kiếm & Bộ lọc:** Tìm kiếm sản phẩm thông minh theo tên sản phẩm (regex không phân biệt chữ hoa/thường).
* **Chi tiết Sản phẩm:** 
  * Hiển thị hình ảnh sản phẩm lớn cùng các ảnh thu nhỏ đại diện.
  * Hiển thị giá khuyến mãi (sale price) kèm phần trăm giảm giá trực quan.
  * Hiển thị thông tin vận chuyển, chính sách đổi trả.
* **Đánh giá & Nhận xét sản phẩm (Product Reviews):**
  * Đánh giá theo số sao (1-5 sao) và bình luận nội dung.
  * Hỗ trợ đăng tải hình ảnh thực tế của sản phẩm (tối đa 3 ảnh).
  * **Ràng buộc bảo mật:** Chỉ những khách hàng đã đăng nhập và đã từng mua sản phẩm đó thành công mới được quyền gửi đánh giá.
* **Giỏ hàng (Shopping Cart):** Thêm sản phẩm, xóa sản phẩm, và cập nhật số lượng trực tiếp bằng Ajax/jQuery kết nối tới API Spring Boot.
* **Thanh toán & Đặt hàng:** Hỗ trợ nhập thông tin giao hàng, chọn hình thức thanh toán (COD hoặc ATM/Chuyển khoản).
* **Quản lý Tài khoản:** Đăng ký, đăng nhập và cập nhật thông tin cá nhân (Profile) kèm hình đại diện (Avatar).

### 2. Phân hệ Quản trị (Admin Side - `/admin`)
* **Tổng quan (Dashboard):** Thống kê nhanh tình trạng hệ thống: Tổng số đơn hàng, tổng số sản phẩm, tổng số người dùng và doanh thu (tổng tiền các đơn hàng đã thanh toán).
* **Quản lý Danh mục (Categories Management):** Thêm mới, chỉnh sửa thông tin danh mục, hỗ trợ xóa mềm (`isDeleted`).
* **Quản lý Sản phẩm (Products Management):** 
  * Đăng tải sản phẩm mới kèm hình ảnh sản phẩm.
  * Thiết lập giá gốc, giá khuyến mãi, phần trăm giảm giá.
  * Tích hợp công cụ soạn thảo mô tả chi tiết sản phẩm.
* **Quản lý Đơn hàng (Orders Management):** Xem danh sách đơn hàng chi tiết, theo dõi tổng tiền, cập nhật trạng thái đơn hàng (Chờ thanh toán, Đã thanh toán).
* **Quản lý Người dùng (Users Management):** Quản lý danh sách thành viên, cập nhật thông tin tài khoản, phân quyền vai trò (ADMIN, STOCKER, CUSTOMER).

---

## 🛠️ Công Nghệ Sử Dụng

* **Backend:** Java 17, Spring Boot 3.2.5 (Spring MVC, Thymeleaf)
* **Database:** MongoDB, Spring Data MongoDB Repositories
* **Authentication:** Custom Session-based Interceptor (`LocalVarsInterceptor` & `WebMvcConfig`) bảo mật các route Admin và Profile.
* **Template Engine:** Thymeleaf (Embedded HTML templates chuyển đổi từ EJS)
* **File Uploads:** Spring Boot `MultipartFile` và `FileStorageService` (lưu trữ hình ảnh tại thư mục `public/upload/`)
* **Password Hashing:** BCrypt (`jbcrypt`)
* **Frontend styling:** Bootstrap v2, FontAwesome, jQuery, Custom Modern CSS (`modern-client.css` với variables và hiệu ứng mượt mà)

---

## 📁 Cấu Trúc Thư Mục Dự Án Java

```text
ban_hang-java/
├── pom.xml                                   # Quản lý thư viện Maven
├── public/                                   # Nơi lưu trữ hình ảnh tải lên từ người dùng và admin
│   └── upload/
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── shopping/
        │           ├── ShoppingApplication.java # Khởi chạy ứng dụng
        │           ├── config/                # Cấu hình MVC, Resource Handler và Interceptor
        │           ├── constants/             # Enums/Constants (UserRole, OrderStatus)
        │           ├── controller/            # Điều hướng trang (Web Controller) & API Endpoints
        │           ├── interceptor/           # Xử lý phân quyền Session và truyền biến toàn cục
        │           ├── model/                 # Entity Document MongoDB (User, Product, Category, Order, Review)
        │           ├── repository/            # Giao tiếp cơ sở dữ liệu MongoDB
        │           └── service/               # Tự động tăng ID, Giỏ hàng và Lưu trữ file
        └── resources/
            ├── application.properties         # Cấu hình cổng chạy ứng dụng, DB connection string
            ├── static/                        # Tài nguyên tĩnh (CSS, JS, Images)
            └── templates/                     # Giao diện HTML của Thymeleaf
```

---

## 💻 Hướng Dẫn Khởi Chạy Dự Án

### Yêu Cầu Hệ Thống
* Đã cài đặt **Java JDK 17** trở lên.
* Đã cài đặt **Maven** (hoặc dùng `mvnw` đi kèm).
* Đã cài đặt và đang chạy **MongoDB Server** cục bộ tại máy tính (`mongodb://localhost:27017`).

### Các Bước Cài Đặt

1. **Khởi động cơ sở dữ liệu MongoDB:** Đảm bảo dịch vụ MongoDB đang chạy tại máy local của bạn.
2. **Cấu hình Cơ sở dữ liệu:**
   * Mở file `src/main/resources/application.properties`.
   * Chỉnh sửa chuỗi kết nối tại `spring.data.mongodb.uri` nếu bạn dùng MongoDB Atlas hoặc cổng khác:
     ```properties
     spring.data.mongodb.uri=mongodb://localhost:27017/shopping
     ```
3. **Build & Khởi chạy ứng dụng:**
   * Mở terminal tại thư mục `ban_hang-java` và chạy lệnh:
     ```bash
     mvn clean package
     mvn spring-boot:run
     ```
   * Server sẽ khởi chạy tại cổng **3000** (theo cấu hình `server.port=3000`).
4. **Truy cập ứng dụng:**
   * Mở trình duyệt và truy cập: [http://localhost:3000/](http://localhost:3000/)
