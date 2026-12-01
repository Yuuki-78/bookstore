# BookStore – phiên bản MVP (Lab 11)

Ứng dụng web bán sách trực tuyến, xây dựng bằng **Spring Boot** và **Salespoint framework**. Phiên bản MVP gồm luồng
cốt lõi: *xem / tìm sách → giỏ hàng → đặt hàng* cho khách hàng và *kho hàng, thêm sách, đơn hàng* cho quản trị viên.

## Sản phẩm nộp

| Sản phẩm | Vị trí |
|---|---|
| Tài liệu yêu cầu (vắn tắt) | [`docs/01-requirements.md`](docs/01-requirements.md) |
| Domain model | [`docs/02-domain-model.md`](docs/02-domain-model.md) |
| Architecture | [`docs/03-architecture.md`](docs/03-architecture.md) |
| Mã nguồn MVP | `src/main/java`, `src/main/resources`, `src/test/java` |
| Ảnh chụp màn hình | `docs/screenshots/` – xem hướng dẫn trong [`docs/04-screenshots-guide.md`](docs/04-screenshots-guide.md) |

> Các sơ đồ trong `docs/` viết bằng **Mermaid**. Xem trực tiếp trên GitHub / GitLab, hoặc trong VS Code với extension
> *Markdown Preview Mermaid Support*, hoặc dán nội dung khối `mermaid` vào <https://mermaid.live> rồi xuất PNG/SVG để
> chèn vào báo cáo Word/PDF. Eclipse không hiển thị Mermaid.

## Chức năng đã hiện thực

| Nhóm | Chức năng | Ai dùng |
|---|---|---|
| Danh mục | Xem danh sách, chi tiết sách, tìm theo tiêu đề / tác giả, lọc theo thể loại | Mọi người |
| Tài khoản | Đăng ký (có kiểm tra dữ liệu, tên đăng nhập duy nhất), đăng nhập, đăng xuất | Mọi người |
| Mua hàng | Thêm vào giỏ, xóa khỏi giỏ, xem tổng tiền, đặt hàng (tiền mặt), lịch sử đơn của tôi | Khách hàng |
| Quản trị | Xem kho, nhập thêm hàng, thêm sách mới + số lượng ban đầu, xem đơn hàng, xem khách hàng | Quản trị viên |

Tài khoản mẫu (tạo tự động khi khởi động):

| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| Quản trị viên (`BOSS`) | `admin` | `admin123` |
| Khách hàng (`CUSTOMER`) | `alice` | `alice123` |
| Khách hàng (`CUSTOMER`) | `bob` | `bob123` |

14 cuốn sách mẫu được nạp sẵn, mỗi cuốn tồn kho 10.

## Cấu trúc mã nguồn

```
bookstore
├── pom.xml                         ← parent st-lab-parent (kéo theo Spring Boot + Salespoint)
├── docs/                           ← tài liệu yêu cầu, domain model, kiến trúc, hướng dẫn chụp ảnh
└── src
    ├── main
    │   ├── java/bookstore
    │   │   ├── BookStore.java      ← @EnableSalespoint + cấu hình đăng nhập
    │   │   ├── catalog/            ← Book, BookCatalog, CatalogController, CatalogDataInitializer
    │   │   ├── customer/           ← Customer, CustomerManagement, CustomerController, RegistrationForm, ...
    │   │   ├── inventory/          ← InventoryController, BookForm, InventoryInitializer
    │   │   └── order/              ← OrderController (giỏ hàng, đặt hàng, đơn hàng)
    │   └── resources
    │       ├── templates/          ← các trang Thymeleaf
    │       ├── static/css/         ← style.css
    │       └── application.properties
    └── test/java/bookstore         ← kiểm thử tích hợp và web
```

## Chạy ứng dụng

### Yêu cầu

- **JDK 25** (ví dụ Temurin: <https://adoptium.net/temurin/releases/?version=25>); kiểm tra bằng `java --version`.
- **Eclipse bản mới** (đã có sẵn Maven – m2e). Cần kết nối mạng ở lần đầu để Maven tải thư viện, trong đó có
  Salespoint từ repository của TU Dresden (khai báo sẵn trong `pom.xml`).

### Trong Eclipse

1. **Window › Preferences › Java › Installed JREs › Add…** → chọn thư mục JDK 25 và đặt làm mặc định.
2. **File › Import › Maven › Existing Maven Projects** → chọn thư mục `bookstore` (có `pom.xml`) → **Finish**. Chờ Maven
   tải thư viện (thanh tiến trình ở góc dưới bên phải).
3. Nếu xuất hiện lỗi đỏ: chuột phải project › **Maven › Update Project…** (Alt+F5) › tick *Force Update of Snapshots/Releases*.
4. Mở `src/main/java/bookstore/BookStore.java` › chuột phải › **Run As › Java Application**.
5. Mở trình duyệt: <http://localhost:8080>.

### Dòng lệnh

```
./mvnw spring-boot:run        (Windows: mvnw.cmd spring-boot:run)
```

### Chạy kiểm thử

Eclipse: chuột phải project › **Run As › JUnit Test**. Dòng lệnh: `./mvnw test`.

## Lưu dữ liệu bền vững

Mặc định dùng H2 trong bộ nhớ (dữ liệu mất khi tắt ứng dụng, được nạp lại từ dữ liệu mẫu). Để lưu vào tệp, bỏ comment hai
dòng `spring.datasource.url` và `spring.jpa.hibernate.ddl-auto` trong `src/main/resources/application.properties`.

## Xử lý lỗi thường gặp

| Hiện tượng | Cách xử lý |
|---|---|
| `release version 25 not supported` / lỗi biên dịch phiên bản Java | Eclipse đang dùng JDK cũ: kiểm tra *Installed JREs* và *Java Compiler* (Properties của project) = 25. |
| Không tải được `st-lab-parent` hoặc Salespoint | Kiểm tra mạng / proxy; xác nhận repository `salespointframework` trong `pom.xml` truy cập được. |
| Chữ đỏ khắp nơi sau khi import | Maven › Update Project (Force Update). |
| Cổng 8080 đã bị chiếm | Thêm `server.port=8081` vào `application.properties`. |
| Tiếng Việt bị lỗi font | Đặt Eclipse: *Window › Preferences › General › Workspace › Text file encoding* = UTF-8. |

## Giới hạn của MVP

Chưa có: sửa / xóa sách, thanh toán trực tuyến, hủy đơn, ảnh bìa, đánh giá, báo cáo. Chi tiết trong
[`docs/01-requirements.md`](docs/01-requirements.md) và hướng phát triển trong [`docs/03-architecture.md`](docs/03-architecture.md).
