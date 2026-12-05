# Backend quản lý phòng khám

Java Application (Ant), Java 17 trở lên, mở bằng NetBeans. TV2 làm backend, TV1 làm giao diện kéo thả. Tên class dùng PascalCase; tên hàm/biến dùng lowerCamelCase bằng tiếng Anh. Database vẫn dùng tên bảng/cột hiện có.

## Cấu trúc thư mục

```text
src/
  config/database.properties
  fonts/NotoSans-Regular.ttf, NotoSans-Bold.ttf, OFL.txt
  quanly_phongkham/
    Main.java
    common/
      config/DatabaseConnection.java
      exception/ValidationException.java
    model/
      patient/Patient.java, PatientInput.java
      doctor/Doctor.java, DoctorInput.java, DoctorOption.java
      invoice/Invoice.java
      clinic/ClinicInfo.java, ClinicStatistics.java
    dao/
      patient/PatientDao.java
      doctor/DoctorDao.java
      invoice/InvoiceDao.java
      clinic/ClinicDao.java
    service/
      patient/PatientService.java
      doctor/DoctorService.java
      invoice/InvoiceService.java, InvoicePdfExporter.java
      clinic/ClinicService.java

test/quanly_phongkham/
  patient/PatientIntegrationTest.java
  doctor/DoctorIntegrationTest.java
  invoice/InvoiceIntegrationTest.java
  clinic/ClinicIntegrationTest.java

docs/
  patient-backend.md
  doctor-backend.md
  invoice-backend.md
  clinic-backend.md
```

Các chức năng bệnh nhân, bác sĩ, hóa đơn và thống kê phòng khám có backend riêng. Giao diện do TV1 ghép.

## API cho giao diện TV1

```java
import quanly_phongkham.service.patient.PatientService;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.service.invoice.InvoiceService;
import quanly_phongkham.service.clinic.ClinicService;
import quanly_phongkham.common.exception.ValidationException;

PatientService patientService = new PatientService();
DoctorService doctorService = new DoctorService();
InvoiceService invoiceService = new InvoiceService();
ClinicService clinicService = new ClinicService();
```

- [Backend bệnh nhân và ví dụ gọi hàm](docs/patient-backend.md): danh sách, tìm theo mã/tên, thêm, sửa, xóa; thông tin một lần khám được lưu trong hồ sơ bệnh nhân, không có chẩn đoán.
- [Backend bác sĩ và ví dụ gọi hàm](docs/doctor-backend.md): CRUD, tìm kiếm, trạng thái nhận khám/đang trực, đánh giá một số sao nguyên 1–5, đếm bác sĩ.
- [Backend hóa đơn và ví dụ nối nút Xem/Print](docs/invoice-backend.md): đọc hóa đơn theo bệnh nhân, lập chống trùng, sửa ngày, xóa, tổng thu ngày/tháng và xuất PDF tiếng Việt.
- [Backend phòng khám](docs/clinic-backend.md): thu nhập ngày/tháng và số bác sĩ đang trực hiện tại, lấy đủ ba số liệu bằng `getCurrentStatistics()`.

Các import cũ `quanly_phongkham.service.PatientService`, `quanly_phongkham.config.DatabaseConnection` và model/DAO ở package gốc đã đổi sang các package con trong cây trên. Không giữ hai bản class song song.

Giao diện gọi service, không tự viết SQL. Các hàm luôn lấy/ghi trực tiếp MySQL bằng JDBC/PreparedStatement. Dùng SwingWorker cho thao tác database, rồi cập nhật bảng sau khi thành công. Phản hồi nhập liệu dùng `ValidationException.getField()` và `getMessage()`; lỗi kết nối/truy vấn dùng `SQLException`.

## Build và cấu hình

1. Bật MySQL trong XAMPP. Database `quanly_phongkham` trên máy hiện tại đã có bảng.
2. Mở project, chạy Clean and Build để bỏ class/package cũ.
3. F6 kiểm tra kết nối, đếm bệnh nhân/bác sĩ/hóa đơn và đọc thống kê ngày/tháng hiện tại; không mở cửa sổ hoặc thêm dữ liệu.

Lớp kết nối: `src/quanly_phongkham/common/config/DatabaseConnection.java`. Cấu hình: `src/config/database.properties`, mặc định XAMPP tại `127.0.0.1:3306`, user root, mật khẩu trống. Có thể ghi đè bằng biến môi trường `CLINIC_DB_URL`, `CLINIC_DB_USER`, `CLINIC_DB_PASSWORD`; không đưa mật khẩu thật lên GitHub.

JDBC và PDFBox nằm trong `lib/`, classpath dùng đường dẫn tương đối. Font trong `src/fonts/` được đóng gói vào JAR để PDF giữ dấu tiếng Việt trên máy khác. Giữ đủ thư viện và font khi ghép project.

`database/schema.sql` chỉ tạo mới khi chưa có bảng, không chạy lại trên database hiện có. Backend hóa đơn sử dụng schema và các ràng buộc đã có, không đổi cấu trúc database.

## Kiểm tra tích hợp

Sau khi build, chạy từ thư mục project:

```powershell
& 'D:\Program Files\Apache NetBeans\jdk\bin\java.exe' --class-path 'build\classes;lib\mysql-connector-j-26.10.0.jar' 'test\quanly_phongkham\patient\PatientIntegrationTest.java'
& 'D:\Program Files\Apache NetBeans\jdk\bin\java.exe' --class-path 'build\classes;lib\mysql-connector-j-26.10.0.jar' 'test\quanly_phongkham\doctor\DoctorIntegrationTest.java'
& 'D:\Program Files\Apache NetBeans\jdk\bin\java.exe' --class-path 'build\classes;lib\mysql-connector-j-26.10.0.jar;lib\pdfbox-app-3.0.8.jar' 'test\quanly_phongkham\invoice\InvoiceIntegrationTest.java'
& 'D:\Program Files\Apache NetBeans\jdk\bin\java.exe' --class-path 'build\classes;lib\mysql-connector-j-26.10.0.jar;lib\pdfbox-app-3.0.8.jar' 'test\quanly_phongkham\clinic\ClinicIntegrationTest.java'
```

Các bài kiểm tra dùng MySQL thật với bản ghi giả có mã riêng và dọn dữ liệu trong `finally`.

Khi ghép GitHub, giữ Main/AdminFrame của TV1. Đưa các package backend, thư viện và cấu hình vào project chung; Main ở đây chỉ để kiểm tra backend. Không đưa `build/`, `dist/`, `nbproject/private/` lên GitHub.
