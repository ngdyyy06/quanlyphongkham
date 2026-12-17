# Quản lý phòng khám

Ứng dụng Java Swing + MySQL/MariaDB, Java 17+, Ant/NetBeans. Giữ cấu trúc
common/model/dao/service/view. Main mở Login, xác thực database và chuyển đúng
giao diện ADMIN/CUSTOMER; bác sĩ không có tài khoản đăng nhập.

Đã bổ sung quản lý tài khoản/hồ sơ, lịch làm việc, khung giờ, đặt/duyệt lịch,
trạng thái khám, hóa đơn theo từng lần khám, chuyển hóa đơn trong ứng dụng và
đánh giá của khách hàng sau khi hoàn tất khám.

- [Báo cáo theo 11 giai đoạn](docs/upgrade-report.md)
- [Kết quả và lệnh kiểm thử](docs/validation.md)
- [Danh mục file](docs/upgrade-files.txt)
- [Hướng dẫn database/migration](database/README.md)
- [Login và tạo Admin ban đầu](docs/login.md)

## Chạy trong NetBeans

Mở project tại `D:\Users\ADMIN\Documents\quanly_phongkham`, Build rồi Run Main.
MySQL/XAMPP cần đang chạy. Cấu hình tiếp tục dùng
`src/config/database.properties` hoặc CLINIC_DB_URL, CLINIC_DB_USER,
CLINIC_DB_PASSWORD. Không đưa mật khẩu thật lên Git.

Trên máy hiện tại migration 001 và 002 đã được áp dụng; không chạy lại schema
hoặc migration. Máy khác nâng cấp theo database/README.md. Không có tài khoản
mặc định và không để lại tài khoản kiểm thử. Tạo Admin bằng AdminBootstrap trong
terminal có console; Customer tự đăng ký bằng email, điện thoại và mật khẩu.

## Luồng sử dụng

1. Admin tạo bác sĩ hoặc sử dụng bác sĩ hiện có, bật nhận đặt khám và tạo lịch
   làm việc cùng các khung giờ.
2. Customer đăng ký, chọn bác sĩ/ngày/giờ còn trống và đặt lịch PENDING.
3. Admin mở Quản lý lịch khám, lọc/xem chi tiết và cập nhật CONFIRMED.
4. Khi khách đến, Admin hoàn thiện hồ sơ hoặc xác minh/liên kết hồ sơ cũ, nhập phí
   và bấm cập nhật IN_PROGRESS.
5. Admin lập hóa đơn đúng lần khám, cập nhật COMPLETED và chủ động bấm Chuyển hóa
   đơn khi muốn cấp quyền xem cho khách (có thể chuyển ngay lúc đang khám).
6. Customer tải lại để xem trạng thái, xem/xuất hóa đơn đã chuyển và đánh giá
   bác sĩ sau COMPLETED.

Hóa đơn chưa chuyển luôn bị ẩn với Customer, kể cả khi biết mã. Lịch đã hủy/từ
chối giải phóng chỗ. Không cho Admin nhập số sao. Dữ liệu lượt khám/hóa đơn cũ
được giữ và các chức năng quản lý hiện có tiếp tục dùng được.

## Cấu trúc và thư viện

`src/quanly_phongkham` chứa common, model, dao, service, view và Main.java.
Các form có cặp .java/.form. Service kiểm tra quyền/validation; DAO dùng JDBC,
PreparedStatement và transaction; View chạy thao tác dữ liệu trên SwingWorker.

Giữ hai JAR hiện có trong lib: MySQL Connector/J và PDFBox; font NotoSans trong
src/fonts dùng lại khi xuất PDF. Hash PBKDF2-HMAC-SHA256 sử dụng JDK, không thêm
thư viện ngoài. Dữ liệu động trong bảng/ComboBox lấy từ MySQL.

API cũ: [bệnh nhân](docs/patient-backend.md),
[bác sĩ](docs/doctor-backend.md), [hóa đơn](docs/invoice-backend.md),
[thống kê](docs/clinic-backend.md). Các API cũ cần phiên ADMIN. Các trường khám
trong benh_nhan phục vụ lượt cũ; các lần khám mới sử dụng lich_hen.

## Kiểm thử

Từ thư mục dự án:

```powershell
.\tools\verify.ps1 -JdkHome 'D:\Program Files\Apache NetBeans\jdk'
```

Script build và chạy các test nối MySQL thật, xác thực qua tài khoản test riêng,
dọn fixture trong finally. Không reset database. Có kiểm tra hai tiến trình đặt
trùng slot, quyền hóa đơn, review, trạng thái và metadata NetBeans. Thao tác kéo
thả trực tiếp trong Design chưa được xác minh; xem giới hạn ở báo cáo.
