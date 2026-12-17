# Backend bác sĩ

Giao diện gọi `quanly_phongkham.service.doctor.DoctorService`. Mọi thao tác lấy/ghi dữ liệu thật trong bảng `bac_si` của MySQL XAMPP. Không có Swing hoặc dữ liệu mẫu tự tạo khi mở app.

## File và dữ liệu

| File | Nội dung |
| --- | --- |
| `src/quanly_phongkham/model/doctor/Doctor.java` | Bản ghi đọc từ MySQL: mã, họ tên, ngày sinh, giới tính, số điện thoại, email, mã cơ sở, nhận khám, đang trực và số sao. |
| `src/quanly_phongkham/model/doctor/DoctorInput.java` | Dữ liệu từ form thêm/sửa. Ngày sinh là chuỗi dd/MM/yyyy hoặc để trống. |
| `src/quanly_phongkham/model/doctor/DoctorOption.java` | Mã, tên, trạng thái để chọn bác sĩ trên form bệnh nhân. |
| `src/quanly_phongkham/dao/doctor/DoctorDao.java` | SQL/JDBC/PreparedStatement. |
| `src/quanly_phongkham/service/doctor/DoctorService.java` | API dùng cho form và quy tắc nghiệp vụ. |

Không có chuyên khoa hoặc địa chỉ bác sĩ. `Doctor` là Java record, đọc bằng `doctor.doctorId()`, `doctor.fullName()`, `doctor.phoneNumber()`, `doctor.acceptsAppointments()`, `doctor.onDuty()`, `doctor.rating()`...

## Các hàm giao cho TV1

| Hàm | Kết quả |
| --- | --- |
| `getAllDoctors()` | `List<Doctor>` lấy mới từ MySQL. |
| `searchDoctors(String keyword)` | Tìm một phần mã hoặc tên, không phân biệt hoa thường; null/rỗng trả toàn bộ. `%`/`_` được tìm như văn bản. |
| `findDoctorById(String doctorId)` | Bác sĩ hiện tại, báo lỗi nếu không tồn tại. |
| `createDoctor(DoctorInput input)` | Thêm bác sĩ, chưa có đánh giá. |
| `updateDoctor(String originalDoctorId, DoctorInput input)` | Sửa thông tin và trạng thái, không đổi mã; không nhận tham số đánh giá. |
| `deleteDoctor(String doctorId)` | Chỉ xóa bác sĩ không được bệnh nhân/hóa đơn/lịch làm việc tham chiếu. |
| `getAvailableDoctors()` | Danh sách `DoctorOption` đang nhận khám. |
| `updateAppointmentStatus(String doctorId, boolean acceptsAppointments)` | Đổi nhận/ngừng nhận khám, giữ nguyên trạng thái trực và số sao. |
| `updateOnDutyStatus(String doctorId, boolean onDuty)` | Đổi đang/không trực, giữ nguyên trạng thái nhận khám và số sao. |
| `countAvailableDoctors()` | `long`, số bác sĩ đang nhận khám. |
| `countOnDutyDoctors()` | `long`, số bác sĩ đang trực, dùng cho thống kê phòng khám. |
| `hasClinicalRecords(String doctorId)` | Kiểm tra có hồ sơ khám hoặc hóa đơn liên kết hay chưa. |

Hai trạng thái nhận khám/đang trực được lưu và đếm riêng. Bác sĩ ngừng nhận khám vẫn hiện tên trên hồ sơ cũ; hồ sơ mới không chọn bác sĩ này. Khi sửa bệnh nhân, dùng `PatientService.getAvailableDoctorsForPatient(patientId)` để giữ được bác sĩ cũ.

## Nhận dữ liệu từ form

```java
import quanly_phongkham.model.doctor.DoctorInput;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.common.exception.ValidationException;
import java.sql.SQLException;

DoctorService doctorService = new DoctorService();
DoctorInput input = new DoctorInput(
        doctorId,             // String từ ô mã bác sĩ
        fullName,             // String, bắt buộc
        dateOfBirth,          // String dd/MM/yyyy hoặc null/rỗng
        gender,               // String hoặc null/rỗng
        phoneNumber,          // String hoặc null/rỗng; tương ứng Liên hệ trên form
        email,                // String hoặc null/rỗng
        acceptsAppointments,  // boolean từ checkbox nhận khám
        onDuty                // boolean từ checkbox đang trực
);

try {
    doctorService.createDoctor(input);
    // Khi sửa: doctorService.updateDoctor(originalDoctorId, input);
    // Sau thành công: doctorService.searchDoctors(currentKeyword) để tải lại bảng.
} catch (ValidationException ex) {
    String field = ex.getField();
    String message = ex.getMessage();
    // TV1 hiển thị message, đưa con trỏ về trường lỗi.
} catch (SQLException ex) {
    // TV1 thông báo lỗi đọc/ghi hoặc kết nối; không báo lưu thành công.
}
```

Ngày sinh, giới tính, điện thoại, email không bắt buộc. Khi nhập phải hợp lệ; ngày sinh không ở tương lai, điện thoại 8–15 chữ số (có thể bắt đầu bằng +), email đúng dạng địa chỉ email. Các chuỗi được cắt khoảng trắng đầu/cuối; điện thoại lưu chuỗi để giữ số 0 đầu.

Mã bắt buộc gồm 1–20 chữ không dấu, chữ số, `_` hoặc `-`; không đổi sau khi tạo. Họ tên bắt buộc và tối đa 100 ký tự. Khi form sửa không hiển thị một trường tùy chọn, truyền lại giá trị đã đọc của trường đó nếu muốn giữ nguyên.

Form chỉ có mã, tên, liên hệ và nhận khám vẫn dùng được: các trường tùy chọn khác truyền null khi thêm. Khi sửa phải giữ giá trị `onDuty` hiện tại nếu form chưa có checkbox đang trực.

## Điểm đánh giá và thao tác theo mã

```java
doctorService.updateAppointmentStatus(selectedDoctorId, false);
doctorService.updateOnDutyStatus(selectedDoctorId, true);
long available = doctorService.countAvailableDoctors();
long onDutyCount = doctorService.countOnDutyDoctors();
```

Điểm hiện là BigDecimal trung bình từ ReviewService sau các lịch COMPLETED, có ratingCount và nhận xét. DoctorPanel chỉ đọc điểm bằng ratingText(). Admin không được nhập, chỉnh hoặc xóa điểm. Customer gửi một review cho mỗi lần khám của chính mình.

Lấy mã từ dòng đã chọn sau khi chuyển `convertRowIndexToModel` nếu JTable có sắp xếp/lọc. `originalDoctorId` lấy từ bản ghi được mở, không lấy lại từ ô mã đang cho phép chỉnh sửa. TV1 xác nhận trước khi gọi xóa. Chạy truy vấn trên SwingWorker để không làm đứng giao diện.

Bác sĩ đã có liên kết bị chặn xóa; dùng ngừng nhận khám để giữ thông tin cũ. Backend và khóa ngoại cùng bảo vệ ràng buộc này.

`ValidationException.getField()` trả các mã: `doctor`, `doctorId`, `fullName`, `dateOfBirth`, `gender`, `phoneNumber`, `email`, `clinicId`. Lỗi kết nối/truy vấn còn lại là `SQLException`.

## Kiểm tra MySQL

Các Service hiện yêu cầu phiên ADMIN. Dùng tools/verify.ps1 hoặc AuthenticatedRegressionTest để chạy test cũ trong phiên đã xác thực; xem validation.md.

Sau khi build, chạy từ thư mục project:

```powershell
& 'D:\Program Files\Apache NetBeans\jdk\bin\java.exe' --class-path 'build\classes;lib\mysql-connector-j-26.10.0.jar' 'test\quanly_phongkham\doctor\DoctorIntegrationTest.java'
```

Bài kiểm tra tạo dữ liệu giả có mã riêng và dọn trong `finally`, bao gồm liên kết bác sĩ–bệnh nhân–hóa đơn. Không dùng dữ liệu bệnh nhân thực.
