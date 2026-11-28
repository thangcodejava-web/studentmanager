# EduManage V5 – Java 21 / Spring Boot / SQL Server

## Cài đặt
1. Mở SSMS, kết nối SQL Server bằng tài khoản `sa`.
2. Mở file `quanlysinhvien_full.sql` và chạy toàn bộ bằng F5. Script tạo database `quanlysinhvien`, bảng `dbo.students`, `dbo.classes`, thêm 12 mã sinh viên mẫu nếu chưa có và nhập tên lớp. Không xóa hoặc ghi đè dữ liệu cũ. Nếu cấu trúc bảng cũ không tương thích, dừng và kiểm tra, không xóa bảng.
3. Mở thư mục chứa `pom.xml` bằng VS Code. Chạy `RUN.bat` hoặc chạy PowerShell:

```powershell
$env:DB_PASSWORD=[System.Net.NetworkCredential]::new('',(Read-Host 'Nhap mat khau SQL Server' -AsSecureString)).Password
.\mvnw.cmd clean spring-boot:run
```

Mặc định profile `sqlserver`: localhost:1433, database `quanlysinhvien`, user `sa`, schema dbo. Có thể thay bằng biến `DB_URL`, `DB_USER`. SQL Server phải bật TCP/IP và lắng nghe cổng đúng. Mật khẩu nhập tại máy, không lưu trong source. Không sử dụng cấu hình này để triển khai công khai; dùng tài khoản giới hạn quyền và chứng chỉ hợp lệ trong môi trường thật.

## Đường dẫn
- Giao diện quản lý sinh viên đơn giản: http://localhost:8080/students
- Nút Test API trên trang sinh viên mở Swagger trong tab mới.
- Swagger: http://localhost:8080/swagger-ui.html
- API sinh viên: http://localhost:8080/api/students
- API lớp học vẫn hoạt động nhưng ẩn khỏi Swagger.

## Kiểm tra dữ liệu
```sql
USE quanlysinhvien;
SELECT * FROM dbo.students ORDER BY student_code;
SELECT * FROM dbo.classes ORDER BY class_name;
```
Refresh bảng sau khi thao tác trên trang quản lý sinh viên. Dữ liệu H2 cũ không tự chuyển sang SQL Server.

## Chạy H2 hoặc kiểm thử (tùy chọn)
```powershell
$env:SPRING_PROFILES_ACTIVE='h2'
.\mvnw.cmd clean spring-boot:run
```
H2 dùng file `data/studentmanager.mv.db`. Không xóa nếu cần dữ liệu. Kiểm thử ` .\mvnw.cmd test` dùng profile test và H2 trong bộ nhớ. Lần chạy Maven Wrapper đầu tiên cần Internet. Java 21.
