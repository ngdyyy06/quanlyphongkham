# Form đăng nhập và xác thực tài khoản

Cập nhật: phần còn lại của dự án đã được nâng cấp. Xem [báo cáo đầy đủ](upgrade-report.md) và [kiểm thử hiện tại](validation.md).

## Phạm vi hoàn thành

Đã thực hiện yêu cầu chi tiết về Login trong dự án gốc tại
`D:\Users\ADMIN\Documents\quanly_phongkham`. Thư mục chat ban đầu chỉ chứa schema,
không phải bản mã nguồn được sửa. Các chỉnh sửa có sẵn của người dùng được giữ lại.

Login có đúng một `JTextField` cho email/số điện thoại và một `JPasswordField`.
Gợi ý được vẽ khi JTextField trống, không trở thành dữ liệu nhập. Nút con mắt là
`JToggleButton`, có icon thường/selected riêng, gọi `setEchoChar()` và giữ nguyên
nội dung mật khẩu. Enter gọi nút Đăng nhập mặc định của root pane. Lỗi hiển thị
trong form; SQL và xác thực nằm ngoài `initComponents()`.

Màu navy `#173B62`, xanh `#285F96`, font Segoe UI dùng lại từ Admin hiện tại.
Các form mới dùng BorderLayout/GridBagLayout được GUI Builder hỗ trợ; component,
Properties và Events có metadata trong `.form`, có các vùng GEN trong `.java`.

Luồng: Main → LoginFrame → AuthService → AccountDao → DatabaseConnection → MySQL.
DAO sử dụng PreparedStatement và try-with-resources. Service xác định email qua
ký tự `@`, xác thực hash rồi kiểm tra trạng thái và quyền đọc từ database.
View chạy JDBC/hash bằng SwingWorker; chỉ tạo Session và mở màn hình sau khi
worker thành công và cửa sổ đăng nhập vẫn còn tồn tại.

ADMIN mở AdminFrame hiện có; CUSTOMER mở CustomerFrame riêng hiển thị mã tài
khoản, email, điện thoại của phiên hiện tại. Các API quản trị tại PatientService,
DoctorService, InvoiceService và ClinicService đều yêu cầu Session ADMIN.
Đăng xuất xóa Session, đóng cửa sổ hiện tại và mở LoginFrame mới.

Nút Đăng ký mở RegisterFrame thực: chỉ email, số điện thoại, mật khẩu; mặc định
CUSTOMER đang hoạt động. Không tạo hồ sơ bệnh nhân khi đăng ký. Email được trim,
chuyển chữ thường, tối đa 150 ký tự và kiểm tra định dạng; điện thoại giữ số 0
đầu, gồm 8–15 chữ số và có thể bắt đầu bằng `+`. Không tự đổi `+84` thành `0`.
Mật khẩu đăng ký từ 12 đến 128 ký tự, không chỉ chứa khoảng trắng; không trim
mật khẩu. UNIQUE trong DB ngăn trùng cả khi đăng ký đồng thời.

CustomerFrame hiện đã có đầy đủ menu và các module đặt lịch, lịch sử, hóa đơn, đánh giá; các phần này được mô tả trong upgrade-report.md. Các kết quả bên dưới là báo cáo của giai đoạn Login trước khi mở rộng toàn dự án.

## File mới

- `database/migrations/001_accounts.sql`
- `src/quanly_phongkham/model/account/Account.java`, `Role.java`
- `src/quanly_phongkham/dao/account/AccountDao.java`
- `src/quanly_phongkham/service/auth/AuthService.java`
- `src/quanly_phongkham/common/security/PasswordHasher.java`, `AdminBootstrap.java`
- `src/quanly_phongkham/common/session/Session.java`
- `src/quanly_phongkham/view/auth/LoginFrame.java`, `LoginFrame.form`
- `src/quanly_phongkham/view/auth/RegisterFrame.java`, `RegisterFrame.form`
- `src/quanly_phongkham/view/customer/CustomerFrame.java`, `CustomerFrame.form`
- `src/quanly_phongkham/view/common/TextFieldPrompt.java`
- `src/icons/eye.png`, `eye-off.png`
- `test/quanly_phongkham/auth/AuthIntegrationTest.java`
- `test/quanly_phongkham/auth/AuthenticatedRegressionTest.java`
- `docs/login.md`

File sửa cho tính năng này: Main.java; AdminFrame.java và AdminFrame.form (thêm
Đăng xuất và kiểm tra quyền); bốn Service quản trị nói trên; README.md (chỉ dẫn
luồng khởi động mới). Các khác biệt Git khác đã tồn tại trước khi thực hiện.
Thư mục build/dist thay đổi do Ant build.

## Database và mật khẩu

Migration chỉ thêm `tai_khoan`, không ALTER/DROP bốn bảng cũ. Bảng có PK tự tăng,
UNIQUE email/điện thoại, CHECK hai quyền ADMIN/CUSTOMER và trạng thái hoạt động.
Không cần FK cho bảng tài khoản độc lập ở giai đoạn Login.

Đã kiểm tra database cục bộ MariaDB 10.11.19 trong XAMPP, trước đó chỉ có
phong_kham, bac_si, benh_nhan, hoa_don. Đã áp dụng migration 001 trên database này.
Không chạy lại migration trên máy này. Trên máy khác, chạy file migration một lần
sau schema cũ; nếu bảng tai_khoan đã tồn tại, kiểm tra cấu trúc trước khi thực hiện.
Không tự động chạy migration mỗi lần khởi động ứng dụng.

Mật khẩu dùng PBKDF2-HMAC-SHA256: 600.000 vòng, salt ngẫu nhiên 16 byte và khóa
256 bit; định dạng `pbkdf2-sha256$iterations$salt$hash`. So sánh hash bằng
MessageDigest.isEqual. Đây là lựa chọn tương đương an toàn được yêu cầu cho phép,
dùng JDK sẵn có, không thêm thư viện. Không hỗ trợ hash BCrypt cũ tự động; database
trước nâng cấp không có tài khoản. Session không giữ hash; không hiển thị hash
trong View, không log mật khẩu. Các mảng mật khẩu do View/CLI sở hữu được xóa sau dùng.

## Chạy và tạo Admin đầu tiên

Mở dự án gốc trong NetBeans và Build/Run Main. F6 hiện mở Login, không đi thẳng
vào Admin. Cấu hình kết nối tiếp tục dùng `src/config/database.properties` và
các biến CLINIC_DB_URL, CLINIC_DB_USER, CLINIC_DB_PASSWORD đã có.

Không có tài khoản hoặc mật khẩu mặc định. Để tạo Admin, sau khi build, chạy trong
terminal từ thư mục dự án (CLI yêu cầu console thật để nhập mật khẩu ẩn):

```powershell
& 'D:\Program Files\Apache NetBeans\jdk\bin\java.exe' --class-path 'build\classes;lib\mysql-connector-j-26.10.0.jar' quanly_phongkham.common.security.AdminBootstrap
```

Nhập email, điện thoại và mật khẩu riêng của bạn. Không truyền mật khẩu qua tham
số lệnh. CLI chỉ là công cụ thiết lập cục bộ cho người quản lý database; giao diện
Đăng ký không nhận tham số quyền và luôn tạo CUSTOMER. Sau kiểm thử, không để lại
tài khoản test trong database. Người dùng tự tạo Admin thực hoặc đăng ký Customer.

## Build và kiểm thử đã chạy

Ngày 17/12/2026, Java/Ant đi kèm NetBeans trên máy này:

```powershell
$env:JAVA_HOME = 'D:\Program Files\Apache NetBeans\jdk'
& 'D:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat' -q jar
& 'D:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat' -q compile-test
& "$env:JAVA_HOME\bin\java.exe" --class-path 'build\classes;build\test\classes;lib\mysql-connector-j-26.10.0.jar;lib\pdfbox-app-3.0.8.jar' quanly_phongkham.auth.AuthIntegrationTest
& "$env:JAVA_HOME\bin\java.exe" --class-path 'build\classes;build\test\classes;lib\mysql-connector-j-26.10.0.jar;lib\pdfbox-app-3.0.8.jar' quanly_phongkham.auth.AuthenticatedRegressionTest
```

- Build thành công. Còn cảnh báo source/target 17 trên JDK mới và unchecked trong
  PatientPanel có sẵn; không sửa cấu hình build chỉ để loại cảnh báo.
- 41 assertion xác thực/Swing thành công: đăng ký, validation, trùng email/điện
  thoại, đăng nhập hai định danh, sai mật khẩu, khóa tài khoản, hash và salt,
  phân quyền Service, chuyển màn hình hai quyền, con mắt, thông báo lỗi, nút mặc
  định Enter, liên kết đăng ký và đăng xuất.
- 176 assertion hồi quy thành công trong sáu bộ test cũ: Patient 31, Doctor 48,
  Invoice/PDF 48, Clinic 15, DoctorPanel 10, Screen 24. Runner tạo một Admin test
  ngẫu nhiên, xác thực qua MySQL, rồi xóa tài khoản này trong finally. Các lệnh test
  cũ chạy trực tiếp không có Session sẽ bị chặn theo cơ chế quyền mới; dùng runner.
- Dữ liệu test được dọn: bệnh nhân và bác sĩ còn 2 bản ghi mỗi bảng như trước,
  bảng tai_khoan còn 0 bản ghi. Các test hóa đơn/thống kê xác nhận tổng tiền trở
  về giá trị trước khi chạy test.
- XML `.form` đã được parse; đối chiếu component và event với mã Java. Chưa xác
  nhận trực tiếp mở tab Design và thao tác kéo thả trong IDE đang được người dùng
  sử dụng. Không báo bước này đã kiểm thử thành công. Có thể mở
  `view/auth/LoginFrame.java` → Design để kiểm tra trực quan tiếp.

Xem upgrade-report.md để biết các giai đoạn đã triển khai tiếp sau Login.
