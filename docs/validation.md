# Kết quả kiểm thử ngày 17/12/2026

Chạy từ dự án gốc bằng `tools/verify.ps1` với JDK/Ant kèm Apache NetBeans.
Database thực tế: MariaDB 10.11.19 trong XAMPP, database `quanly_phongkham`.

| Bộ kiểm thử | Kết quả thực tế |
|---|---|
| Ant `jar compile-test` | BUILD SUCCESSFUL |
| AuthIntegrationTest | 41 assertion đạt |
| WorkflowIntegrationTest | 84 assertion nghiệp vụ/UI đạt, thêm 1 assertion xác nhận dọn fixture đạt |
| PatientIntegrationTest | 31 đạt |
| DoctorIntegrationTest | 40 đạt |
| InvoiceIntegrationTest | 48 đạt |
| ClinicIntegrationTest | 15 đạt |
| DoctorPanelIntegrationTest | 11 đạt |
| ScreenIntegrationTest | 24 đạt |
| FormMetadataTest | 25 form, 3.287 assertion metadata đạt |

Tổng kiểm tra chức năng/hồi quy: **294 assertion**, ngoài kiểm tra dọn dữ liệu và
metadata. Log cục bộ: `tmp/final-validation.log`. Không coi việc source XML hợp lệ
là xác nhận đã kéo thả trong NetBeans Design.

## Nội dung được kiểm tra

- Đăng ký và validation; email/điện thoại trùng; đăng nhập hai định danh; hash,
  salt, sai mật khẩu, tài khoản khóa; phân quyền, chuyển màn hình và đăng xuất.
- Lịch làm việc, thời lượng slot, chồng lấn, ca không khả dụng, ca đã đặt không
  sửa/xóa; bác sĩ ngừng nhận khám, ngoài ngày làm, slot không tồn tại và quá khứ.
- Đặt trước khi có hồ sơ; PENDING giữ chỗ; trùng thời gian giữa hai bác sĩ;
  **hai tiến trình Java** đăng nhập hai Customer và tranh một slot chỉ có một
  BOOKED và một BLOCKED. DB giữ đúng một reservation sau cuộc tranh chỗ.
- Admin duyệt lại điều kiện; lưu/liên kết hồ sơ có xác minh; không trùng hồ sơ;
  chuyển trạng thái hợp lệ, từ chối không có lý do, hủy và giải phóng chỗ;
  NO_SHOW sau giờ; trạng thái kết thúc không bị mở lại.
- Event Swing thật: chọn ComboBox không thay đổi DB; bấm Cập nhật trạng thái
  mới lưu; label chi tiết và JTable cha đều được tải lại.
- Lập/xem/chuyển từng hóa đơn, lặp không trùng, timestamp chuyển giữ nguyên;
  chưa chuyển/khác chủ/hoàn tất chưa chuyển đều không được Customer đọc. PDF
  dùng đúng dữ liệu đã lưu và exporter cũ.
- Hai lần khám một bệnh nhân có hóa đơn độc lập; danh sách bệnh nhân không bị
  nhân đôi dòng; có thể lấy danh sách hóa đơn đúng mã bệnh nhân từ module cũ.
- Customer không quản trị hồ sơ/tài khoản, không đọc lịch/hồ sơ/hóa đơn của
  người khác; khóa tài khoản có tác dụng với phiên đang đăng nhập. Reset/đổi
  mật khẩu và xóa tài khoản chưa có lịch sử được kiểm tra.
- Chỉ Customer được review lịch COMPLETED của mình, mỗi lượt một review;
  Admin không có API/nút nhập sao; AVG/COUNT cho kết quả 4.25/5 từ bốn review.
- Hồi quy backend và màn hình cũ: CRUD, tìm kiếm có ký tự đặc biệt, invoice
  chống tạo trùng, snapshot, thống kê và PDF tiếng Việt.
- Metadata: component/type/Properties/layout/event, số/tên cột bảng chỉ đọc,
  số/giá trị lựa chọn ComboBox trong các cặp `.java`/`.form`.

## Dữ liệu và giới hạn

Sau dọn fixture: bệnh nhân 2, bác sĩ 2, hóa đơn 1; tài khoản/lịch làm việc/lịch
hẹn/đánh giá đều 0 như trước khi chạy test. Các test thống kê/hóa đơn cũ còn
kiểm tra tổng doanh thu được khôi phục. Không để lại tài khoản Admin mặc định.

Đã thử mở phiên NetBeans kiểm tra riêng nhưng desktop đang có thao tác người dùng,
nên chưa xác nhận trực tiếp tab Design/kéo thả/resize của toàn bộ form. Thử nạp
bộ đọc NetBeans ngoài IDE thiếu ngữ cảnh module/editor và không được tính là một
kiểm thử thành công. FormMetadataTest và kiểm thử component Swing vẫn đạt độc lập.

Build còn cảnh báo source/target 17 trên JDK mới và raw/unchecked Swing model.
Không có lỗi compile; không thêm thư viện mới. Không chạy test trên database
khác hoặc tuyên bố đã kiểm thử mọi phiên bản MySQL/NetBeans.

## Chạy lại

```powershell
.\tools\verify.ps1 -JdkHome 'D:\Program Files\Apache NetBeans\jdk'
```

Script build JAR và compile-test, chạy tuần tự các bộ kiểm thử để fixture doanh
thu không tác động lẫn nhau. Các bộ test cũ được chạy bởi AuthenticatedRegressionTest
trong một phiên Admin test đã xác thực qua MySQL; không bỏ qua kiểm tra quyền.

File ứng dụng sau build: `dist/quanly_phongkham.jar`, cần giữ `dist/lib` cùng thư mục.
