# Backend hóa đơn và xuất PDF

Cập nhật workflow: các API lượt khám cũ được giữ; lần khám mới dùng lịch hẹn. getInvoiceForPatient đọc hóa đơn lượt cũ; getInvoicesForPatient trả tất cả hóa đơn đúng mã bệnh nhân. Việc tạo/xem/chuyển hóa đơn lịch hẹn qua AppointmentService, Customer qua CustomerInvoiceService. Xem [báo cáo nâng cấp](upgrade-report.md). Các lệnh test cũ cần phiên ADMIN; dùng tools/verify.ps1.


Giao diện TV1 dùng `quanly_phongkham.service.invoice.InvoiceService`. Không có form hoặc JButton trong backend. Các package mới: `model/invoice`, `dao/invoice`, `service/invoice`; mọi dữ liệu lấy từ MySQL.

## Luồng chọn bệnh nhân → Xem hóa đơn → Print

1. Khi bảng bệnh nhân có dòng được chọn, TV1 bật nút **Xem hóa đơn**; không có dòng thì khóa nút.
2. Lấy mã bệnh nhân từ model của dòng được chọn, dùng `convertRowIndexToModel` nếu bảng có sắp xếp/lọc. Gọi `getInvoiceForPatient(patientId)` trên SwingWorker.
3. Truyền `Invoice` nhận được vào form hóa đơn của TV1, hiển thị tên cơ sở, mã/ngày hóa đơn, tên và điện thoại bệnh nhân, bác sĩ, ngày khám, phí và tổng tiền. Form xem dùng dữ liệu chỉ đọc.
4. Nếu lỗi trường `invoice`, bệnh nhân chưa có hóa đơn: TV1 thông báo hoặc hỏi người dùng có muốn lập sau khi xác nhận phí khám không. Chỉ khi người dùng đồng ý mới gọi `createInvoiceForPatient(patientId)`, rồi hiển thị hóa đơn trả về. Bấm Xem không tự tạo chứng từ.
5. Nút **Print** mở JFileChooser chọn nơi lưu `.pdf`; gợi ý tên bằng `getSuggestedPdfFileName(invoiceId)`. Nếu Hủy thì không gọi hàm xuất.
6. Gọi `exportInvoicePdf(invoiceId, chosenPath)` trên SwingWorker. Chỉ thông báo thành công khi hàm trả về Path; backend đọc lại hóa đơn từ database trước khi xuất, không dùng các ô text có thể đã bị sửa trên form.

Print ở đây là xuất file PDF, không gửi tới máy in. Không tự mở ứng dụng ngoài hoặc tự ghi vào thư mục cố định. Nếu file đã tồn tại, backend báo `FileAlreadyExistsException`; TV1 cho người dùng chọn tên khác. Không ghi đè ngầm file cũ.

## File backend

| File trong `src/quanly_phongkham/` | Vai trò |
| --- | --- |
| `model/invoice/Invoice.java` | Dữ liệu hóa đơn cho form và PDF. |
| `dao/invoice/InvoiceDao.java` | JDBC: đọc, tìm, tạo giao dịch, sửa ngày, xóa và cộng tiền. |
| `service/invoice/InvoiceService.java` | Các hàm giao diện cần gọi, kiểm tra nghiệp vụ, xuất PDF. |
| `service/invoice/InvoicePdfExporter.java` | Dàn trang A4 và nhúng font tiếng Việt bằng Java/PDFBox. |

`Invoice` là Java record. Các accessor: `invoiceId()`, `patientId()`, `patientName()`, `patientPhoneNumber()`, `doctorId()`, `doctorName()`, `issueDate()`, `visitDate()`, `amount()`, `clinicId()`, `clinicName()`, `clinicAddress()`, `clinicPhoneNumber()`.

Tên/điện thoại bệnh nhân, mã bác sĩ, ngày lập và số tiền lấy từ hóa đơn đã chốt. Tên bác sĩ và thông tin cơ sở đọc theo mã từ database hiện tại. Sửa hồ sơ bệnh nhân sau đó không đổi tên/điện thoại/số tiền trên hóa đơn cũ. Không có chẩn đoán hoặc thuế/phụ phí tự thêm.

## Các hàm công khai

| Hàm | Kết quả |
| --- | --- |
| `getAllInvoices()` | `List<Invoice>` từ MySQL, mới nhất trước. |
| `searchInvoices(String keyword)` | Tìm một phần mã hóa đơn, mã bệnh nhân hoặc tên bệnh nhân đã chốt; null/rỗng trả tất cả. |
| `findInvoiceById(String invoiceId)` | Hóa đơn theo mã; báo lỗi nếu không tồn tại. |
| `getInvoiceForPatient(String patientId)` | Hóa đơn của bệnh nhân được chọn; chỉ đọc, không tự lập. |
| `createInvoiceForPatient(String patientId)` | Lập hóa đơn ngày hôm nay từ hồ sơ đã ghi nhận khám. Tự tạo mã HD tối đa 20 ký tự. |
| `createInvoiceForPatient(String patientId, LocalDate issueDate)` | Lập với ngày chỉ định hợp lệ. |
| `updateInvoiceDate(String invoiceId, LocalDate issueDate)` | Chỉ sửa ngày lập. Không có API sửa bệnh nhân, bác sĩ hoặc số tiền trên chứng từ. |
| `deleteInvoice(String invoiceId)` | Xóa hóa đơn lập nhầm sau khi giao diện xác nhận. Sau đó có thể sửa phí khám và lập lại. |
| `getTotalRevenue(LocalDate startInclusive, LocalDate endExclusive)` | Tổng tiền hóa đơn theo khoảng `[đầu kỳ, cuối kỳ loại trừ)`, rỗng trả 0. |
| `getDailyRevenue(LocalDate date)` | Tổng thu theo ngày lập. |
| `getMonthlyRevenue(YearMonth month)` | Tổng thu theo tháng lập. |
| `getSuggestedPdfFileName(String invoiceId)` | Tên file an toàn `invoice_<mã>.pdf`. |
| `exportInvoicePdf(String invoiceId, Path outputFile)` | Xuất hóa đơn theo mã ra PDF, trả đường dẫn tuyệt đối. |
| `exportPatientInvoicePdf(String patientId, Path outputFile)` | Xuất hóa đơn đã có của bệnh nhân, không tự lập mới. |

Mỗi bệnh nhân có một thông tin khám và tối đa một hóa đơn theo schema đã chốt. Lập lặp hoặc gọi đồng thời trả lại cùng hóa đơn; không cộng tiền hai lần và không đổi ngày/giá của hóa đơn đã có. Phí được đọc và khóa trong giao dịch; số tiền từ form không được truyền vào để thay thế phí đã lưu.

Hồ sơ chưa có đủ bác sĩ/ngày khám/phí bị chặn lập hóa đơn. Bác sĩ đã ngừng nhận khám vẫn có thể xuất hiện trên hóa đơn của hồ sơ cũ. Phí 0 VND hợp lệ.

## Ví dụ gọi từ form TV1

```java
import java.nio.file.Path;
import java.sql.SQLException;
import java.io.IOException;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.model.invoice.Invoice;
import quanly_phongkham.service.invoice.InvoiceService;

InvoiceService invoiceService = new InvoiceService();

// Nút Xem hóa đơn: selectedPatientId lấy từ dòng model đã chọn.
Invoice invoice = invoiceService.getInvoiceForPatient(selectedPatientId);
// TV1 đưa invoice.patientName(), invoice.amount(), ... vào form chỉ đọc.

// Chỉ gọi sau khi người dùng đồng ý lập hóa đơn và xác nhận phí khám:
Invoice created = invoiceService.createInvoiceForPatient(selectedPatientId);

// Nút Print: selectedPath lấy từ JFileChooser của TV1.
Path savedPath = invoiceService.exportInvoicePdf(invoice.invoiceId(), selectedPath);
```

Các dòng trên minh họa từng sự kiện riêng, không gọi lập hóa đơn mỗi lần mở form. Giữ service làm field của form/controller. Phần đọc/ghi/PDF chạy trên SwingWorker, phần cập nhật form và thông báo chạy trong `done()`.

Giao diện xử lý ba loại lỗi:

- `ValidationException`: hiển thị `getMessage()`. `getField()` có thể là `patientId`, `invoice`, `invoiceId`, `visit`, `issueDate`, `period`, `outputFile`.
- `SQLException`: báo không đọc/ghi được database, không dùng dữ liệu giả và không thông báo thành công.
- `IOException`: lỗi file/font, thư mục không tồn tại, file đã có hoặc không có quyền lưu. File đích không xuất hiện dưới dạng PDF ghi dở.

Người dùng đóng/Hủy form không làm thay đổi hóa đơn. Sau khi lập/sửa ngày/xóa thành công, TV1 tải lại bảng hóa đơn, trạng thái hóa đơn trong bảng bệnh nhân và thống kê nếu đang hiển thị.

## PDF và thư viện

PDF được tạo bằng Java với [Apache PDFBox 3.0.8](https://pdfbox.apache.org/download.html), thư viện `lib/pdfbox-app-3.0.8.jar` đã thêm vào NetBeans. File JAR standalone chứa các dependency cần thiết, không cần cài Python trên máy chạy app.

Font Noto Sans Regular/Bold có sẵn trong `src/fonts/`, nhúng vào PDF để giữ tiếng Việt trên máy khác. Giấy phép kèm ở `src/fonts/OFL.txt`; nguồn font: [Noto Fonts](https://github.com/notofonts/noto-fonts). Ant đóng gói font cùng JAR. Giữ cả thư viện/font khi ghép GitHub.

Hóa đơn thông thường nằm trên một trang A4. Tên/địa chỉ dài được xuống dòng; nếu cần thêm trang, bảng tiền và phần ký tên được giữ cùng trang. Không cắt tên hoặc số tiền để vừa trang.

## Kiểm tra tích hợp

Sau khi build:

```powershell
& 'D:\Program Files\Apache NetBeans\jdk\bin\java.exe' --class-path 'build\classes;lib\mysql-connector-j-26.10.0.jar;lib\pdfbox-app-3.0.8.jar' 'test\quanly_phongkham\invoice\InvoiceIntegrationTest.java'
```

Kiểm tra dùng dữ liệu giả có mã riêng và dọn database trong `finally`. PDF thử nằm trong `tmp/pdfs/`, được gitignore. Bao gồm lập đồng thời, hóa đơn trùng, dữ liệu chốt, tổng ngày/tháng, sửa ngày/xóa/lập lại, xuất tiếng Việt, font nhúng, file đã có và nội dung dài/số tiền lớn.
