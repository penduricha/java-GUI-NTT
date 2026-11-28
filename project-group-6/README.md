# BookNest — Java Swing CRUD

Desktop app quản lý sách bằng Java Swing. Repository dùng `ArrayList` trong bộ nhớ và đồng bộ dữ liệu với `books.csv`; **không sử dụng Database**. CSV giúp dữ liệu còn sau khi đóng ứng dụng, còn các thao tác CRUD được xử lý trên `ArrayList`.

## Yêu cầu

- Gradle 8+ (hoặc dùng Gradle Wrapper / mở project bằng IntelliJ IDEA và import Gradle)
- Gradle sẽ tự tải JDK 17 qua Foojay nếu máy chưa có toolchain phù hợp; cần kết nối Internet ở lần sync đầu.

## Chạy ứng dụng

Từ thư mục `project-group-6`:

```bash
gradle run
```

Chạy kiểm thử:

```bash
gradle test
```

Ứng dụng đọc/ghi `books.csv` trong working directory hiện tại. Gradle chạy task `run` với thư mục project làm working directory.

## Tính năng

- Thêm, xem, cập nhật, xóa sách; từ chối ID trùng (không phân biệt hoa/thường).
- Kiểm tra các trường bắt buộc và số lượng lớn hơn 0.
- Tìm kiếm nhanh theo ID, tên, tác giả hoặc thể loại; sắp xếp trực tiếp trên bảng.
- Tóm tắt số đầu sách, tổng số bản và số thể loại.
- Đọc/ghi CSV UTF-8 có hỗ trợ dấu phẩy và dấu ngoặc kép trong nội dung.
- Tự hoàn tác thay đổi trong bộ nhớ nếu không ghi được CSV.

Giao diện được giữ bằng Swing để phù hợp project hiện có; JavaFX/Tomcat không được thêm vì đây vẫn là ứng dụng desktop đơn giản, không cần chuyển thành web app.
