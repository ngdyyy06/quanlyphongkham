# Backend phòng khám

Phần này chỉ đọc ba số liệu từ MySQL: tổng thu theo ngày, tổng thu theo tháng và số bác sĩ đang trực hiện tại. Không tạo giao diện hoặc sửa database.

## File và API

- `src/quanly_phongkham/service/clinic/ClinicService.java`: API cho màn hình Phòng khám, dùng lại hàm tổng tiền của InvoiceService và đếm trực của DoctorService.
- `src/quanly_phongkham/model/clinic/ClinicStatistics.java`: ba số liệu trả về cùng ngày đang xem.

| Hàm | Kết quả |
| --- | --- |
| `getCurrentStatistics()` | Số liệu hôm nay, tháng hiện tại và số bác sĩ đang trực. |
| `getStatistics(LocalDate referenceDate)` | Thu nhập ngày được chọn, tháng chứa ngày đó và số bác sĩ đang trực hiện tại. |
| `getDailyRevenue(LocalDate date)` | Tổng số tiền trên hóa đơn có ngày lập trong ngày được chọn. |
| `getMonthlyRevenue(YearMonth month)` | Tổng số tiền trên hóa đơn có ngày lập trong tháng/năm được chọn. |
| `countOnDutyDoctors()` | Đếm bác sĩ có `dang_truc=1` trong database. |

Ngày dùng khoảng `[ngày, ngày kế tiếp)`, tháng dùng `[đầu tháng, đầu tháng sau)`. Không có hóa đơn trong kỳ trả 0 VND. Không cộng phí trên hồ sơ chưa lập hóa đơn. Các số tiền là long VND; tổng vượt giới hạn long báo SQLException, không trả số bị tràn.

Số bác sĩ đang trực là trạng thái tại lúc truy vấn. Database chưa có lịch sử ca trực, nên khi chọn ngày/tháng cũ, phần doanh thu theo kỳ được chọn còn số bác sĩ vẫn là số đang trực hiện tại. Trạng thái `nhan_dat_kham` không quyết định con số này.

## Gọi từ form kéo thả của TV1

```java
import quanly_phongkham.service.clinic.ClinicService;
import quanly_phongkham.model.clinic.ClinicStatistics;

ClinicService clinicService = new ClinicService();

// Thực hiện trong doInBackground() của SwingWorker:
ClinicStatistics statistics = clinicService.getCurrentStatistics();

// TV1 hiển thị trong done():
long dailyRevenue = statistics.dailyRevenue();
long monthlyRevenue = statistics.monthlyRevenue();
long onDutyDoctorCount = statistics.onDutyDoctorCount();
```

Nếu form có ô chọn ngày, dùng `clinicService.getStatistics(selectedDate)`. Nếu chọn riêng tháng, gọi `getMonthlyRevenue(selectedYearMonth)`.

TV1 định dạng tiền bằng NumberFormat theo vi-VN và thêm đơn vị đ/VND. Gọi tải lại khi mở mục Phòng khám hoặc sau khi lập/xóa/sửa ngày hóa đơn, thay đổi trạng thái trực bác sĩ. Backend không cache kết quả; mỗi lần gọi đều đọc MySQL.

Xử lý `ValidationException` cho kỳ không hợp lệ (trường `period`), `SQLException` cho lỗi kết nối/truy vấn. Khi lỗi, thông báo tải thất bại; không thay bằng ba số 0 như thể dữ liệu hợp lệ.

## Kiểm tra

```powershell
& 'D:\Program Files\Apache NetBeans\jdk\bin\java.exe' --class-path 'build\classes;lib\mysql-connector-j-26.10.0.jar;lib\pdfbox-app-3.0.8.jar' 'test\quanly_phongkham\clinic\ClinicIntegrationTest.java'
```

Bài kiểm tra dùng dữ liệu giả riêng, xác nhận tổng ngày 550.000 và tháng 650.000, sau xóa còn 350.000 và 450.000, ranh giới tháng/năm và thay đổi trạng thái trực. Dữ liệu thử được dọn trong finally.
