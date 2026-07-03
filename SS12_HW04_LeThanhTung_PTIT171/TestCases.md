# Tài liệu Kiểm thử & Đánh giá chất lượng API Đăng ký tài khoản (Bài 4)

Tài liệu này bao gồm nhận xét mã nguồn, bảng Test Cases chi tiết và hướng dẫn thực thi Unit Test cho Bài tập 04.

---

## 1. Nhận xét về mã nguồn & Lỗi logic tiềm ẩn

### A. Điểm tốt
*   **Kiến trúc rõ ràng:** Cấu trúc dự án phân lớp MVC chuẩn Spring Boot, giúp dễ dàng bảo trì và viết kiểm thử.
*   **Validation chặt chẽ:** Sử dụng các annotations tiêu chuẩn của Spring Validation giúp lọc bỏ dữ liệu không hợp lệ ngay tại tầng Controller.
*   **Xử lý ngoại lệ tập trung:** `GlobalExceptionHandler` hoạt động tốt, trả về cấu trúc lỗi thống nhất và mã HTTP phù hợp.

### B. Lỗi thiết kế & Logic phát hiện
1.  **Race Condition (Tranh chấp luồng) khi sinh Số tài khoản:**
    *   Hàm sinh `accountNumber` kiểm tra sự tồn tại trong DB bằng `existsByAccountNumber` trước khi lưu. Trong môi trường đa luồng thực tế, 2 luồng đồng thời có thể sinh ra cùng 1 số tài khoản, check trùng đều trả về `false`, sau đó cùng thực hiện `save()`. Điều này gây lỗi vi phạm ràng buộc duy nhất tại database.
    *   *Giải pháp:* Dựa vào ràng buộc `UNIQUE` ở DB kết hợp `try-catch` ngoại lệ ghi DB để thực hiện retry, thay vì kiểm tra trước rồi mới lưu.
2.  **Trùng lặp Email do phân biệt Hoa/Thường (Case-Sensitivity):**
    *   Hàm `existsByEmail` của JpaRepository phân biệt chữ hoa/thường. Người dùng có thể đăng ký `abc@gmail.com` và `ABC@gmail.com` thành 2 tài khoản khác nhau.
    *   *Giải pháp:* Chuẩn hóa email thành chữ thường (lowercase) trước khi so khớp và lưu: `email.toLowerCase()`.
3.  **Vấn đề hiệu năng khi sinh ngẫu nhiên:**
    *   Sử dụng `java.util.Random` có thể gây thread contention trong môi trường concurrency cao.
    *   *Giải pháp:* Đổi sang `ThreadLocalRandom.current()`.

---

## 2. Bảng Test Cases chi tiết

| Test Case ID | Chức năng | Mục tiêu kiểm thử | Dữ liệu đầu vào | Kết quả mong đợi | Loại Test Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-POS-01** | Đăng ký mở tài khoản | Đăng ký thành công với tất cả dữ liệu hợp lệ | `fullName`: "Nguyễn Văn An"<br>`email`: "an.nguyen@gmail.com"<br>`phone`: "0987654321"<br>`citizenId`: "123456789012" | Trả về HTTP 201 Created.<br>Sinh `accountId`, `accountNumber` ngẫu nhiên 10 số, `status`: "PENDING". | Positive |
| **TC-NEG-01** | Validation đầu vào | Kiểm tra khi `fullName` để trống | `fullName`: ""<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Họ và tên không được để trống" | Negative |
| **TC-NEG-02** | Validation đầu vào | Kiểm tra khi `fullName` bị Null | `fullName`: null<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Họ và tên không được để trống" | Negative |
| **TC-NEG-03** | Validation đầu vào | Kiểm tra khi `fullName` chỉ chứa khoảng trắng | `fullName`: "   "<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Họ và tên không được để trống" | Negative |
| **TC-NEG-04** | Validation đầu vào | Kiểm tra khi `email` để trống | `email`: ""<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Email không được để trống" | Negative |
| **TC-NEG-05** | Validation đầu vào | Kiểm tra khi `email` bị Null | `email`: null<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Email không được để trống" | Negative |
| **TC-NEG-06** | Validation đầu vào | Kiểm tra khi `email` sai định dạng (thiếu `@`) | `email`: "an.nguyengmail.com"<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Email không đúng định dạng" | Negative |
| **TC-NEG-07** | Validation đầu vào | Kiểm tra khi `email` sai định dạng (thiếu domain) | `email`: "an.nguyen@"<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Email không đúng định dạng" | Negative |
| **TC-NEG-08** | Validation đầu vào | Kiểm tra khi `phone` để trống | `phone`: ""<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số điện thoại không được để trống" | Negative |
| **TC-NEG-09** | Validation đầu vào | Kiểm tra khi `phone` bị Null | `phone`: null<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số điện thoại không được để trống" | Negative |
| **TC-NEG-10** | Validation đầu vào | Kiểm tra khi `phone` sai định dạng Việt Nam | `phone`: "0123456789" (Đầu 01 không thuộc nhà mạng VN)<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số điện thoại không đúng định dạng Việt Nam" | Negative |
| **TC-NEG-11** | Validation đầu vào | Kiểm tra khi `phone` chứa chữ cái | `phone`: "098765432a"<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số điện thoại không đúng định dạng Việt Nam" | Negative |
| **TC-NEG-12** | Validation đầu vào | Kiểm tra khi `citizenId` để trống | `citizenId`: ""<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số CCCD không được để trống" | Negative |
| **TC-NEG-13** | Validation đầu vào | Kiểm tra khi `citizenId` bị Null | `citizenId`: null<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số CCCD không được để trống" | Negative |
| **TC-NEG-14** | Validation đầu vào | Kiểm tra khi `citizenId` chứa chữ cái | `citizenId`: "12345678901a"<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số CCCD phải gồm đúng 12 chữ số" | Negative |
| **TC-NEG-15** | Kiểm tra trùng dữ liệu | Kiểm tra trùng `email` | `email` trùng dữ liệu có sẵn<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Địa chỉ Email này đã được đăng ký trong hệ thống!" | Negative |
| **TC-NEG-16** | Kiểm tra trùng dữ liệu | Kiểm tra trùng `phone` | `phone` trùng dữ liệu có sẵn<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số điện thoại này đã được đăng ký trong hệ thống!" | Negative |
| **TC-NEG-17** | Kiểm tra trùng dữ liệu | Kiểm tra trùng `citizenId` | `citizenId` trùng dữ liệu có sẵn<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số CCCD này đã được đăng ký trong hệ thống!" | Negative |
| **TC-NEG-18** | Bảo mật | SQL Injection | `fullName`: "An' OR '1'='1"<br>Các trường khác hợp lệ | Trả về HTTP 201 Created (ngăn chặn SQL Injection thành công). | Negative |
| **TC-NEG-19** | Bảo mật | XSS Injection | `fullName`: "`<script>alert(1)</script>`" | Trả về HTTP 201 Created (lưu chuỗi thô, cần encode khi hiển thị ở Client). | Negative |
| **TC-BOU-01** | Giá trị biên | `fullName` chạm cận dưới (2 ký tự) | `fullName`: "An"<br>Các trường khác hợp lệ | Trả về HTTP 201 Created (Thành công). | Boundary |
| **TC-BOU-02** | Giá trị biên | `fullName` nhỏ hơn cận dưới (1 ký tự) | `fullName`: "A"<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Họ và tên phải từ 2 đến 100 ký tự" | Boundary |
| **TC-BOU-03** | Giá trị biên | `fullName` chạm cận trên (100 ký tự) | `fullName`: Chuỗi 100 ký tự "A..."<br>Các trường khác hợp lệ | Trả về HTTP 201 Created (Thành công). | Boundary |
| **TC-BOU-04** | Giá trị biên | `fullName` vượt quá cận trên (101 ký tự) | `fullName`: Chuỗi 101 ký tự "A..."<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Họ và tên phải từ 2 đến 100 ký tự" | Boundary |
| **TC-BOU-05** | Giá trị biên | `phone` đủ và đúng định dạng bắt đầu bằng 0 (10 số) | `phone`: "0987654321"<br>Các trường khác hợp lệ | Trả về HTTP 201 Created (Thành công). | Boundary |
| **TC-BOU-06** | Giá trị biên | `phone` bắt đầu bằng "+84" (11 số) | `phone`: "+84987654321"<br>Các trường khác hợp lệ | Trả về HTTP 201 Created (Thành công). | Boundary |
| **TC-BOU-07** | Giá trị biên | `phone` thiếu số (9 số) | `phone`: "098765432"<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số điện thoại không đúng định dạng Việt Nam" | Boundary |
| **TC-BOU-08** | Giá trị biên | `phone` thừa số (11 số bắt đầu bằng 0) | `phone`: "09876543210"<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số điện thoại không đúng định dạng Việt Nam" | Boundary |
| **TC-BOU-09** | Giá trị biên | `citizenId` 11 số (thiếu số) | `citizenId`: "12345678901"<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số CCCD phải gồm đúng 12 chữ số" | Boundary |
| **TC-BOU-10** | Giá trị biên | `citizenId` 12 số (đủ số) | `citizenId`: "123456789012"<br>Các trường khác hợp lệ | Trả về HTTP 201 Created (Thành công). | Boundary |
| **TC-BOU-11** | Giá trị biên | `citizenId` 13 số (thừa số) | `citizenId`: "1234567890123"<br>Các trường khác hợp lệ | Trả về HTTP 400 Bad Request.<br>Thông báo: "Số CCCD phải gồm đúng 12 chữ số" | Boundary |

---

## 3. Hướng dẫn chạy Unit Test

### A. Trong IntelliJ IDEA
1. Mở dự án `d:\UngDungAI\CNTT3\Ss12\bai4`.
2. Đợi IDE load xong các dependencies từ file `pom.xml`.
3. Click chuột phải vào thư mục `src/test/java` và chọn **Run 'All Tests'**.
4. Trực quan hóa kết quả chạy test thông qua bảng điều khiển **Run** tích hợp sẵn.

### B. Trong Eclipse IDE
1. Import dự án Maven từ thư mục `d:\UngDungAI\CNTT3\Ss12\bai4`.
2. Click chuột phải vào project hoặc thư mục `src/test/java` chọn **Run As** -> **JUnit Test**.
3. Xem kết quả thống kê tại tab **JUnit**.
