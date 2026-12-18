# Mô tả phần backend phụ trách

## 1. Tổng quan

Phần backend này phục vụ ứng dụng quản lý phòng khám viết bằng Java Swing, Java 17 và MySQL/MariaDB. Mã nguồn được chia thành `model` (dữ liệu), `dao` (truy vấn JDBC), `service` (nghiệp vụ, kiểm tra dữ liệu và quyền), `common` (kết nối, phiên đăng nhập, bảo mật) và `view` (giao diện gọi service). Đây là backend nội bộ của ứng dụng desktop, không phải REST API.

Hai vai trò đang được hỗ trợ là **ADMIN** và **CUSTOMER**. Khách hàng tự đăng ký và sử dụng các chức năng cá nhân; quản trị viên quản lý tài khoản, lịch làm việc, lịch khám, hóa đơn và thống kê. Bác sĩ là dữ liệu nghiệp vụ, không có vai trò đăng nhập riêng.

| Nhóm chức năng | Vai trò | Service chính | Dữ liệu chính |
|---|---|---|---|
| Đăng ký, đăng nhập, phân quyền | Khách hàng, quản trị viên | `AuthService`, `Access` | `tai_khoan` |
| Thông tin tài khoản, đổi mật khẩu | Chủ tài khoản | `AccountService` | `tai_khoan` |
| Tài khoản khách hàng, hồ sơ | Quản trị viên | `AccountService`, `ProfileService` | `tai_khoan`, `benh_nhan` |
| Lịch làm việc | Quản trị viên | `ScheduleService` | `lich_lam_viec`, `khung_gio_kham` |
| Quản lý lịch khám | Quản trị viên; khách hàng đặt/hủy lịch của mình | `AppointmentService` | `lich_hen`, `khung_gio_kham` |
| Hóa đơn | Quản trị viên | `InvoiceService`, `AppointmentService` | `hoa_don`, `lich_hen` |
| Hóa đơn của tôi | Khách hàng | `CustomerInvoiceService` | `hoa_don`, `tai_khoan` |
| Phòng khám, thống kê | Quản trị viên | `ClinicService`, `ClinicDao` | `phong_kham`, `bac_si`, `hoa_don` |

## 2. Mô tả từng chức năng

### 2.1. Đăng ký, đăng nhập và phân quyền

- Khách hàng đăng ký bằng email, số điện thoại và mật khẩu. Hệ thống chuẩn hóa email về chữ thường, kiểm tra định dạng và ngăn email hoặc số điện thoại trùng. Tài khoản tự đăng ký luôn có quyền `CUSTOMER`.
- Đăng nhập chấp nhận email **hoặc** số điện thoại cùng mật khẩu. Mật khẩu được đối chiếu với hash PBKDF2-HMAC-SHA256 có salt riêng; tài khoản bị khóa không được đăng nhập.
- Sau khi đăng nhập, phiên lưu tài khoản hiện tại. `Access` kiểm tra lại quyền và trạng thái hoạt động từ cơ sở dữ liệu mỗi khi service xử lý nghiệp vụ. Vì vậy tài khoản bị khóa trong lúc đang đăng nhập cũng mất quyền sử dụng.
- Các thao tác quản trị yêu cầu `ADMIN`; chức năng cá nhân yêu cầu đúng chủ tài khoản hoặc `CUSTOMER` tùy nghiệp vụ. Đăng xuất xóa phiên và đóng các cửa sổ thuộc phiên.
- Tài khoản Admin đầu tiên được tạo qua `AdminBootstrap`, không được tạo từ màn hình đăng ký khách hàng.

**Lớp chính:** `AuthService`, `AccountDao`, `PasswordHasher`, `Access`, `Session`.

### 2.2. Thông tin tài khoản và đổi mật khẩu

- Người đã đăng nhập có thể đọc thông tin tài khoản của mình qua `AccountService.mine()`.
- Đổi mật khẩu yêu cầu nhập đúng mật khẩu hiện tại; mật khẩu mới phải dài 12–128 ký tự và không chỉ gồm khoảng trắng. Service tạo hash mới trước khi lưu.
- Thông tin hồ sơ bệnh nhân là phần dữ liệu liên kết với tài khoản. Khách hàng có thể xem hồ sơ của chính mình; Admin có thể xem hồ sơ khách hàng khi xử lý lịch khám.
- Mã tài khoản, email, số điện thoại, quyền, trạng thái hoạt động và mã hồ sơ bệnh nhân là các dữ liệu riêng; không dùng email hoặc số điện thoại để tự suy ra chủ sở hữu hồ sơ cũ.

**Lớp chính:** `AccountService`, `ProfileService`, `AccountDao`, `ProfileDao`.

### 2.3. Tài khoản khách hàng

- Admin tìm kiếm, xem chi tiết, sửa email/số điện thoại, khóa hoặc mở khóa tài khoản khách hàng và đặt lại mật khẩu.
- Admin có thể tạo/cập nhật hồ sơ bệnh nhân rồi liên kết với tài khoản trong một transaction. Liên kết hồ sơ cũ yêu cầu xác minh thủ công; hồ sơ đã thuộc tài khoản khác hoặc tài khoản đã có hồ sơ không bị ghi đè.
- Chỉ xóa tài khoản khi chưa có hồ sơ và chưa có lịch sử liên quan. Với tài khoản đã có dữ liệu nghiệp vụ, thao tác phù hợp là khóa để giữ lịch sử.
- Các API quản lý khách hàng không cho sửa quyền hoặc quản lý tài khoản Admin như tài khoản khách hàng.

**Lớp chính:** `AccountService`, `ProfileService`, `AccountDao`, `ProfileDao`.

### 2.4. Lịch làm việc

- Admin tạo ca làm việc cho bác sĩ theo ngày, giờ bắt đầu/kết thúc, thời lượng mỗi lượt và trạng thái khả dụng. Mỗi ca được chia thành các khung giờ khám.
- Service kiểm tra ngày không ở quá khứ, giờ hợp lệ, thời lượng 5–240 phút, ca chia hết cho thời lượng và không chồng lấn ca khác của cùng bác sĩ.
- Admin có thể xem, sửa hoặc xóa ca chưa có lịch hẹn. Ca đã có lịch hẹn được giữ nguyên để bảo toàn lịch sử, kể cả khi lịch hẹn đã hủy hoặc bị từ chối.
- Việc tạo/sửa ca và sinh khung giờ chạy trong transaction. Thao tác khóa hàng bác sĩ trước khi kiểm tra trùng ca.

**Lớp chính:** `ScheduleService`, `ScheduleDao`, `WorkSchedule`, `TimeSlot`.

### 2.5. Quản lý lịch khám

- Khách hàng chọn khung giờ còn trống để đặt lịch. Lịch mới ở trạng thái `PENDING` và giữ chỗ ngay khi lưu. Hệ thống kiểm tra bác sĩ còn nhận khám, ca khả dụng, thời gian ở tương lai, khung chưa bị giữ và khách hàng không có lịch khác trùng giờ.
- Admin tìm kiếm/lọc lịch theo từ khóa, ngày, bác sĩ và trạng thái; xem chi tiết; duyệt, từ chối, hủy và cập nhật tiến trình khám. Từ chối bắt buộc có lý do.
- Luồng trạng thái hợp lệ: `PENDING → CONFIRMED/REJECTED/CANCELLED`; `CONFIRMED → IN_PROGRESS/CANCELLED/NO_SHOW`; `IN_PROGRESS → COMPLETED`. Trạng thái kết thúc không được mở lại. `NO_SHOW` chỉ ghi nhận sau khi hết giờ khám.
- Trước khi chuyển sang `IN_PROGRESS`, tài khoản phải có hồ sơ bệnh nhân liên kết và phí khám nguyên VND không âm. Phí được chốt ở bước này để lập hóa đơn.
- Khách hàng chỉ xem/hủy lịch của mình; chỉ hủy lịch `PENDING` hoặc `CONFIRMED` trước giờ khám. Hủy và từ chối giải phóng khung giờ.
- Transaction và ràng buộc `UNIQUE` ở cơ sở dữ liệu bảo vệ trường hợp hai khách hàng cùng đặt một khung giờ.

**Lớp chính:** `AppointmentService`, `AppointmentDao`, `ScheduleDao`, `AppointmentStatus`.

### 2.6. Hóa đơn quản trị

- Admin tìm kiếm, xem chi tiết, lập hóa đơn và xuất PDF. Module hóa đơn cũ theo hồ sơ bệnh nhân vẫn được giữ; luồng mới lập hóa đơn riêng cho từng lịch khám.
- Hóa đơn theo lịch khám chỉ được xem, lập hoặc chuyển cho khách hàng khi lịch ở `IN_PROGRESS` hoặc `COMPLETED`. Việc lập lại cùng một lịch trả về hóa đơn hiện có, không tạo bản ghi trùng.
- Hóa đơn lưu thông tin của lần khám và ảnh chụp dữ liệu cần in. PDF được xuất từ dữ liệu đã lưu, không lấy giá trị đang nhập trên giao diện.
- Admin chủ động chuyển hóa đơn để cấp quyền xem cho khách hàng. Hệ thống lưu cờ đã chuyển, thời điểm chuyển và Admin thực hiện. Thao tác chuyển lặp không làm thay đổi thời điểm chuyển cũ.
- Hóa đơn của lịch khám là chứng từ lịch sử và không được xóa qua chức năng xóa hóa đơn cũ. Hóa đơn cũ vẫn hỗ trợ sửa ngày, xóa và xuất PDF theo quy tắc hiện có.

**Lớp chính:** `InvoiceService`, `AppointmentService`, `InvoiceDao`, `InvoicePdfExporter`.

### 2.7. Hóa đơn của tôi

- Khách hàng xem danh sách, chi tiết và xuất PDF các hóa đơn **đã được Admin chuyển cho mình**.
- Truy vấn kiểm tra đồng thời quyền sở hữu lịch khám, liên kết hồ sơ bệnh nhân, tài khoản đang hoạt động và cờ `da_chuyen`. Biết mã hóa đơn không đủ để xem hóa đơn của người khác hoặc hóa đơn chưa chuyển.
- Khách hàng không có nghiệp vụ sửa, xóa hoặc chuyển hóa đơn.

**Lớp chính:** `CustomerInvoiceService`, `InvoiceDao`, `InvoicePdfExporter`.

### 2.8. Phòng khám và thống kê

- Thông tin phòng khám được đọc từ bảng `phong_kham` qua `ClinicDao` để phục vụ các phần liên quan. Phạm vi hiện tại không có chức năng backend sửa thông tin phòng khám.
- Admin xem doanh thu theo ngày, theo tháng và số bác sĩ đang trực. `ClinicService` tổng hợp thành `ClinicStatistics`; doanh thu lấy từ hóa đơn đã lưu, tính theo khoảng ngày bắt đầu bao gồm và ngày kết thúc loại trừ.
- Dữ liệu thống kê được truy vấn khi mở/tải lại màn hình, không phải con số cố định trong giao diện.

**Lớp chính:** `ClinicService`, `ClinicDao`, `InvoiceService`, `InvoiceDao`, `DoctorService`.

## 3. Luồng xử lý và dữ liệu

Một thao tác đi theo luồng `View → Service → DAO/JDBC → MySQL/MariaDB`. View nhận dữ liệu và hiển thị; Service kiểm tra quyền, trạng thái và quy tắc nghiệp vụ; DAO dùng câu lệnh có tham số để đọc/ghi cơ sở dữ liệu. Nghiệp vụ liên quan nhiều bảng được thực hiện trong transaction.

Luồng chính: khách hàng đăng ký/đăng nhập → Admin tạo lịch làm việc → khách hàng đặt lịch → Admin duyệt → Admin hoàn thiện/liên kết hồ sơ và bắt đầu khám → Admin lập hóa đơn → Admin chuyển hóa đơn → khách hàng xem hoặc xuất hóa đơn của mình.

Các bảng chính gồm `tai_khoan`, `benh_nhan`, `phong_kham`, `bac_si`, `lich_lam_viec`, `khung_gio_kham`, `lich_hen` và `hoa_don`. Bảng `tai_khoan` liên kết tùy chọn với một hồ sơ `benh_nhan`. Một lịch làm việc có nhiều khung giờ; một khung giờ có thể được giữ bởi tối đa một lịch hẹn còn hiệu lực. Mỗi lịch hẹn có tối đa một hóa đơn. Cấu trúc mới nằm trong `database/migrations/001_accounts.sql` và `002_booking_workflow.sql`, bên cạnh schema gốc.

## 4. Kiểm thử và giới hạn

`docs/validation.md` ghi kết quả kiểm thử ngày 17/12/2026: build thành công và các bộ kiểm thử tích hợp cho xác thực, lịch làm việc, lịch khám, hóa đơn, thống kê và màn hình đều đạt trên MariaDB 10.11.19 tại máy thực hiện. Đặc biệt đã kiểm tra hai tiến trình cùng đặt một khung giờ, phân quyền hóa đơn và bảo toàn dữ liệu cũ.

Phạm vi đã triển khai là backend của ứng dụng desktop. Dự án chưa có REST API, nghiệp vụ thanh toán trực tuyến hoặc chức năng sửa thông tin phòng khám. Kết quả kiểm thử nêu trên phản ánh môi trường đã ghi trong `docs/validation.md`, không khẳng định mọi phiên bản MySQL/NetBeans đều đã được kiểm tra.
