# Backend bệnh nhân

Cập nhật workflow: các API lượt khám cũ được giữ; lần khám mới dùng lịch hẹn. Danh sách bệnh nhân vẫn chỉ có một dòng mỗi hồ sơ dù có nhiều hóa đơn. Hồ sơ liên kết tài khoản do ProfileService quản lý; không ghi đè các trường lượt khám cũ để lưu lịch hẹn mới. Xem [báo cáo nâng cấp](upgrade-report.md). Các lệnh test cũ cần phiên ADMIN; dùng tools/verify.ps1.


Project Java Application (Ant) dùng Java 17 trở lên, mở bằng NetBeans. Phân công hiện tại: TV2 cung cấp backend; TV1 tạo giao diện kéo thả và gọi service. Project này không chứa giao diện.

## Cấu trúc mã nguồn

| File trong `src/quanly_phongkham/` | Trách nhiệm |
| --- | --- |
| `model/patient/Patient.java` | Hồ sơ lấy từ MySQL, ngày dùng LocalDate, phí dùng Long; có tên bác sĩ, phòng khám và trạng thái hóa đơn từ JOIN. |
| `model/patient/PatientInput.java` | Giá trị nhập từ form; ngày và phí nhận dạng chuỗi để service xác thực. |
| `service/patient/PatientService.java` | Các hàm giao diện cần gọi, xác thực và xử lý quy tắc nghiệp vụ. |
| `common/exception/ValidationException.java` | Lỗi nhập liệu/nghiệp vụ; `getField()` xác định trường lỗi, `getMessage()` là thông báo tiếng Việt. |
| `dao/patient/PatientDao.java` | Đọc/ghi bệnh nhân qua JDBC và PreparedStatement. |
| `dao/doctor/DoctorDao.java`, `dao/clinic/ClinicDao.java` | Đọc dữ liệu tham chiếu bác sĩ/phòng khám dùng chung. Backend bệnh nhân không lập hóa đơn. |
| `model/doctor/DoctorOption.java`, `model/clinic/ClinicInfo.java` | Dữ liệu tham chiếu cho form bệnh nhân. |
| `common/config/DatabaseConnection.java` | Tạo kết nối MySQL dùng chung. |
| `Main.java` | Kiểm tra kết nối và đếm hồ sơ, chỉ đọc dữ liệu. |

Tên class dùng PascalCase, tên phương thức/biến dùng lowerCamelCase bằng tiếng Anh. Tên bảng/cột SQL giữ nguyên theo database đang có. Các model là Java record; đọc thuộc tính bằng `patient.patientId()`, `patient.fullName()`, `patient.dateOfBirth()`...

## API giao cho TV1

Giao diện gọi `PatientService`, không truy vấn SQL trực tiếp.

| Hàm | Kết quả |
| --- | --- |
| `getAllPatients()` | `List<Patient>` lấy mới từ MySQL. |
| `searchPatients(String keyword)` | Tìm một phần mã hoặc họ tên, không phân biệt hoa thường; null/chuỗi rỗng trả toàn bộ. Ký tự `%` và `_` được tìm như văn bản. |
| `findPatientById(String patientId)` | Hồ sơ mới nhất; ném ValidationException nếu không còn tồn tại. |
| `createPatient(PatientInput input)` | Xác thực và thêm hồ sơ. |
| `updatePatient(String originalPatientId, PatientInput input)` | Sửa đúng hồ sơ đã chọn, chặn đổi mã bệnh nhân. |
| `deletePatient(String patientId)` | Chỉ xóa hồ sơ chưa khám và chưa có hóa đơn. |
| `getClinic()` | Cơ sở phòng khám duy nhất lấy từ MySQL. |
| `getAvailableDoctors()` | Bác sĩ đang nhận khám cho hồ sơ mới. |
| `getAvailableDoctorsForPatient(String patientId)` | Bác sĩ đang nhận khám và bác sĩ cũ của hồ sơ, kể cả khi bác sĩ cũ đã ngừng nhận khám. |

`createPatient` và `updatePatient` cũng có overload nhận `Patient` khi bên gọi đã có ngày LocalDate và phí Long. Những trường chỉ đọc trong Patient như tên bác sĩ/phòng khám/trạng thái hóa đơn được service lấy lại từ database khi cần, không tin giá trị do form truyền lên.

### Nhận dữ liệu từ form

```java
import java.sql.SQLException;
import quanly_phongkham.model.patient.PatientInput;
import quanly_phongkham.service.patient.PatientService;
import quanly_phongkham.common.exception.ValidationException;

PatientService patientService = new PatientService();
PatientInput input = new PatientInput(
        patientId,        // String, từ ô mã bệnh nhân
        fullName,         // String
        dateOfBirth,      // String dd/MM/yyyy
        gender,           // String hoặc null
        phoneNumber,      // String để giữ số 0 đầu
        email,            // String hoặc null
        address,          // String hoặc null
        hasVisit,         // boolean, trạng thái checkbox đã khám
        selectedDoctorId, // String, lấy mã từ DoctorOption được chọn
        visitDate,        // String dd/MM/yyyy
        examinationFee   // String số nguyên VND, không có dấu phân cách
);

try {
    patientService.createPatient(input);
    // Khi sửa dùng mã lấy từ dòng đã chọn, độc lập với ô nhập:
    // patientService.updatePatient(originalPatientId, input);
    // Sau thành công: tải lại bảng bằng patientService.searchPatients(currentKeyword).
} catch (ValidationException ex) {
    String field = ex.getField();
    String message = ex.getMessage();
    // TV1 hiển thị message và đưa con trỏ về trường tương ứng.
} catch (SQLException ex) {
    // TV1 thông báo lỗi kết nối/đọc/ghi database, không báo lưu thành công.
}
```

Các tên trong ví dụ là biến đầu vào, không bắt buộc tên nút/ô nhập giống vậy. Ngày phải đúng định dạng và có thật; ngày sinh không ở tương lai. Phí phải là số nguyên không âm trong phạm vi Long. Số điện thoại gồm 8–15 chữ số, có thể bắt đầu bằng `+`. Mã bệnh nhân gồm tối đa 20 chữ không dấu, chữ số, `_` hoặc `-`.

Khi `hasVisit=false`, service lưu bác sĩ/ngày khám/phí là NULL, bỏ qua giá trị còn sót trong các ô khám. Khi `hasVisit=true`, cả ba trường đều bắt buộc. Mỗi bệnh nhân chỉ giữ một bộ thông tin khám, không có chẩn đoán. Hồ sơ có hóa đơn vẫn sửa được thông tin cá nhân nhưng bị khóa thông tin khám.

### Lấy danh sách và mã đã chọn

```java
var patients = patientService.searchPatients(keyword);
for (var patient : patients) {
    String id = patient.patientId();
    String name = patient.fullName();
    // TV1 đưa các giá trị vào TableModel.
}
var current = patientService.findPatientById(selectedPatientId);
var doctors = patientService.getAvailableDoctorsForPatient(selectedPatientId);
```

Swing gọi các hàm đọc/ghi trên SwingWorker, rồi cập nhật giao diện trong `done()`. Khi JTable có sắp xếp/lọc, TV1 lấy mã bằng `convertRowIndexToModel` trước khi gọi service. Xác nhận xóa và xử lý Hủy do giao diện thực hiện; chỉ gọi `deletePatient()` khi đã xác nhận. Các thao tác thất bại không được hiển thị thành công.

Mã trường lỗi hiện có: `patient`, `patientId`, `fullName`, `dateOfBirth`, `gender`, `phoneNumber`, `email`, `address`, `doctorId`, `visitDate`, `examinationFee`, `visit`.

## Chạy và cấu hình

1. Bật MySQL trong XAMPP; database `quanly_phongkham` trên máy hiện tại đã có bảng.
2. Chạy Clean and Build trong NetBeans để bỏ class giao diện cũ.
3. F6 chạy kiểm tra backend, báo kết nối, số hồ sơ và số bác sĩ; không mở cửa sổ và không thêm dữ liệu.

`src/config/database.properties` dùng `127.0.0.1:3306`, user `root`, mật khẩu trống theo XAMPP hiện tại. Máy khác có thể ghi đè bằng `CLINIC_DB_URL`, `CLINIC_DB_USER`, `CLINIC_DB_PASSWORD`. Không đưa mật khẩu thật lên GitHub. JDBC nằm trong `lib/` và đã được cấu hình bằng đường dẫn tương đối.

`database/schema.sql` chỉ dùng để tạo mới khi chưa có bảng, không chạy lại trên database đang dùng. Backend luôn đọc/ghi MySQL, không tự thay bằng danh sách giả khi mất kết nối.

## Kiểm tra tích hợp

Sau khi build, chạy từ thư mục project:

```powershell
& 'D:\Program Files\Apache NetBeans\jdk\bin\java.exe' --class-path 'build\classes;lib\mysql-connector-j-26.10.0.jar' 'test\quanly_phongkham\patient\PatientIntegrationTest.java'
```

Kiểm tra dùng dữ liệu giả có mã riêng trong database hiện tại, tự dọn trong `finally`. Các bản ghi bác sĩ/hóa đơn giả trong bài kiểm tra này chỉ phục vụ kiểm tra liên kết và khóa thông tin bệnh nhân.

Khi ghép GitHub, TV1 giữ Main/AdminFrame của giao diện và đưa các class backend, thư viện và cấu hình vào project chung. Không cần giữ Main kiểm tra của TV2. Không đưa `build/`, `dist/`, `nbproject/private/` lên GitHub.
