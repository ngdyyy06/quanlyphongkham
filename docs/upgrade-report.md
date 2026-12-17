# Báo cáo nâng cấp quản lý phòng khám

Ngày thực hiện: 17/12/2026. Dự án gốc:
`D:\Users\ADMIN\Documents\quanly_phongkham`.

Các chức năng được nối thành luồng đăng ký → đặt lịch → Admin duyệt → bổ sung hồ
sơ → đang khám → lập hóa đơn → hoàn tất → chủ động chuyển hóa đơn → Customer xem
và đánh giá. Giữ Java Swing, MySQL/MariaDB, Ant, cấu trúc common/model/dao/service/view
và các màn hình quản lý cũ. Không tạo quyền DOCTOR hoặc tài khoản bác sĩ.

## Giai đoạn 1 — Phân tích dự án và database

- Đã đối chiếu model/DAO/Service/View, schema, trigger, thư viện, cấu hình NetBeans
  và các test cũ. Bản nguồn đúng là dự án ở đường dẫn trên, có chỉnh sửa sẵn của
  người dùng; không thay bằng bản dự án rỗng tại thư mục chat ban đầu.
- Schema cũ chỉ chứa một lượt khám trong `benh_nhan`, UNIQUE hóa đơn theo bệnh
  nhân và số sao nguyên nhập thủ công trên bác sĩ. Đây là ba điểm cần mở rộng.
- Đầu đợt nâng cấp đầy đủ: 2 bệnh nhân, 2 bác sĩ, 1 hóa đơn, 0 tài khoản. Các số
  liệu được kiểm tra lại sau khi dọn fixture kiểm thử.
- Kết quả: tiếp tục dùng các API cũ cho lượt khám cũ, bổ sung lịch hẹn cho nhiều
  lần khám. Chưa sửa dữ liệu ở bước phân tích; không thêm thư viện.

## Giai đoạn 2 — Migration

- File mới: `database/migrations/002_booking_workflow.sql`, `database/README.md`.
  Migration `001_accounts.sql` thuộc phần Login trước đó và được dùng tiếp.
- Đã kiểm tra hóa đơn cũ không trùng bệnh nhân trước khi đổi UNIQUE. Sao lưu cục
  bộ trước thay đổi: `tmp/before-workflow-migration.sql` (không đưa lên Git).
- Thêm `lich_lam_viec`, `khung_gio_kham`, `lich_hen`, `danh_gia`; liên kết tài
  khoản–bệnh nhân bằng FK và UNIQUE; bổ sung trạng thái chuyển hóa đơn, thời điểm
  và Admin chuyển. PK/FK/CHECK/UNIQUE được áp dụng trên MariaDB 10.11.19 thực tế.
- `khung_giu_cho` là cột sinh có UNIQUE cho PENDING/CONFIRMED/IN_PROGRESS/COMPLETED/
  NO_SHOW. REJECTED/CANCELLED tạo giá trị NULL nên giải phóng khung giờ. Hóa đơn
  có UNIQUE lịch hẹn và UNIQUE riêng cho lượt cũ, không xóa dữ liệu cũ.
- Thay hai trigger hóa đơn để kiểm tra đúng bệnh nhân/lần khám/chi phí và lưu
  snapshot. So sánh mã bệnh nhân dùng BINARY để tương thích collation sẵn có.
- Luồng: migration chỉ chạy thủ công một lần; ứng dụng không chạy DDL lúc mở.
  Không DROP database/bảng hoặc reset dữ liệu. DDL tự commit; đã ghi hướng dẫn
  kiểm tra/sao lưu, không hứa rollback DDL như transaction nghiệp vụ.

## Giai đoạn 3 — Login, đăng ký, Session và phân quyền

- Dùng tiếp LoginFrame/RegisterFrame cùng `.form`, AccountDao/AuthService,
  PasswordHasher và AdminBootstrap đã làm trước. Main khởi động bằng Login.
- File mới: `common/security/Access.java`, `view/common/SessionWindows.java`.
  File sửa: các Service quản trị cũ, AdminFrame, CustomerFrame, ViewTasks.
- Access kiểm tra lại quyền và trạng thái từ MySQL ở mỗi nghiệp vụ. Phiên đã
  đăng nhập cũng bị chặn sau khi tài khoản bị khóa. Không có ComboBox chọn quyền.
- Đăng ký chỉ email/điện thoại/mật khẩu, luôn CUSTOMER hoạt động; DB giữ UNIQUE.
  PBKDF2-HMAC-SHA256 600.000 vòng, salt riêng và khóa 256 bit được giữ nguyên.
  Không thêm thư viện hoặc tài khoản mặc định; CLI Admin nhập mật khẩu ẩn.
- Đăng xuất xóa Session, đóng cả cửa sổ chi tiết/hộp thoại của phiên và quay lại
  Login. Kết quả worker của cửa sổ đã đóng không mở lại thông báo của phiên cũ.
- Luồng: View/SwingWorker → Service/Access → DAO/JDBC → MySQL; SQL không nằm trong
  View/initComponents. 41 assertion xác thực được chạy lại sau khi mở rộng app.

## Giai đoạn 4 — Tài khoản và hồ sơ bệnh nhân

- File mới: `model/account/CustomerAccount.java`, `model/patient/PatientProfile.java`,
  `dao/patient/ProfileDao.java`, `service/account/AccountService.java`,
  `service/account/ProfileService.java`; AccountPanel, CustomerDetailPanel và
  CustomerDetailFrame (mỗi giao diện có `.java` và `.form`).
- AccountDao được mở rộng để đọc/tìm tài khoản không chứa hash cho View, cập nhật
  liên hệ, khóa/mở, reset mật khẩu và xóa có điều kiện. Không cho quản lý này đổi
  quyền hoặc xóa/reset Admin như một tài khoản khách hàng.
- Lưu hồ sơ mới và liên kết trong cùng transaction, khóa hàng tài khoản để hai
  thao tác đồng thời không tạo trùng hồ sơ. Mã mới `BN` + 18 ký tự UUID, phù hợp
  ràng buộc mã hiện tại. Cập nhật tiếp theo dùng lại mã cũ.
- Hồ sơ thiếu được điền email/điện thoại đăng ký. Hồ sơ đã liên kết được đọc đầy
  đủ; hiển thị riêng liên hệ tài khoản và liên hệ đã lưu của bệnh nhân. Lịch sử
  hiển thị các lịch hẹn, lượt khám cũ và hóa đơn theo bệnh nhân.
- Liên kết hồ sơ cũ cần Admin nhập mã đã xác minh và tích xác nhận. Không tự dò
  email/điện thoại để ghép. Không ghi đè một liên kết đang có; một hồ sơ chỉ thuộc
  một tài khoản. Khóa tài khoản được ưu tiên khi đã có hồ sơ/lịch sử.
- Validation: tên bắt buộc ≤100 ký tự, ngày sinh thực và không ở tương lai,
  giới tính ≤20, địa chỉ ≤255; liên hệ dùng validation AuthService; đổi mật khẩu
  phải biết mật khẩu cũ, reset do Admin thực hiện. SQL nằm ở DAO, nhiều bảng dùng
  transaction. Không thêm thư viện. Các trường hợp tạo/cập nhật/liên kết/khóa/
  reset/đổi mật khẩu đều nằm trong test workflow.

## Giai đoạn 5 — Lịch làm việc và khung giờ

- File mới: `model/schedule/WorkSchedule.java`, `TimeSlot.java`,
  `dao/schedule/ScheduleDao.java`, `service/schedule/ScheduleService.java`,
  `view/schedule/SchedulePanel.java` và `.form`.
- Admin chọn bác sĩ, ngày, giờ bắt đầu/kết thúc, số phút/lượt và khả dụng; xem,
  thêm, sửa/xóa ca chưa có lịch hẹn. Mặc định 30 phút, hỗ trợ 5–240 phút.
- Khóa hàng bác sĩ trước khi kiểm tra chồng lấn và tạo/sửa/xóa ca. Sinh các khung
  giờ trong cùng transaction; không tạo khung lẻ ở cuối ca. Ca có lịch hẹn được
  giữ để bảo toàn lịch sử, kể cả khi lịch hẹn đã bị hủy/từ chối.
- Validation: ngày không trong quá khứ, giờ HH:mm, bắt đầu trước kết thúc, ca
  chia hết thời lượng. Không dùng `dang_truc` hiện tại để quyết định ngày tương
  lai. Khả dụng ca và `nhan_dat_kham` được kiểm tra riêng.
- DoctorDao/DoctorService cũng bảo vệ bác sĩ đã có ca làm việc khỏi thao tác xóa.
  Không thêm thư viện. Test tạo/sửa/xóa ca chưa đặt, chồng lấn, thời lượng và bảo
  vệ ca đã đặt đều đã chạy.

## Giai đoạn 6 — Customer và đặt lịch

- File mới: các panel CustomerHomePanel, DoctorDirectoryPanel, BookingPanel,
  BookingFrame, MyAppointmentsPanel, MyAccountPanel và `.form` tương ứng;
  `service/doctor/DirectoryService.java`, `model/appointment/Appointment.java`,
  `AppointmentStatus.java`, `dao/appointment/AppointmentDao.java`,
  `service/appointment/AppointmentService.java`.
- CustomerFrame được mở rộng thành sidebar/CardLayout riêng với Trang chủ,
  bác sĩ, đặt lịch, lịch của tôi, lịch sử, hóa đơn, tài khoản, đổi mật khẩu và
  đăng xuất. Dữ liệu động đều lấy từ MySQL, model JTable mặc định không có dòng.
- Đặt lịch chỉ cần tài khoản, không cần hồ sơ hoàn chỉnh. Service đọc lại slot,
  bác sĩ, lịch làm việc, thời gian và trạng thái hoạt động tài khoản. PENDING
  giữ chỗ ngay khi transaction commit.
- Thứ tự khóa: tài khoản khách hàng → bác sĩ → khung giờ. Kiểm tra thêm khoảng
  thời gian giao nhau của cùng khách hàng, kể cả chọn bác sĩ khác. UNIQUE DB
  bảo vệ thêm việc hai người cùng đặt một slot.
- UI yêu cầu tải lại giờ khi ngày/bác sĩ đổi và xác nhận trước khi đặt. Khách hàng
  chỉ được hủy PENDING/CONFIRMED trước giờ khám; Service kiểm tra quyền sở hữu.
- Không thêm thư viện. Đã kiểm thử cả hai tiến trình Java độc lập đăng nhập hai
  tài khoản và tranh cùng slot: đúng một BOOKED, một BLOCKED.

## Giai đoạn 7 — Admin quản lý/duyệt lịch và chi tiết khách hàng

- File mới: AppointmentPanel, AppointmentDetailFrame (`.java`/`.form`). File sửa:
  AdminFrame.java/.form, thêm menu tài khoản, lịch làm việc và quản lý lịch khám;
  giữ các panel bệnh nhân/bác sĩ/hóa đơn/thống kê hiện có.
- JTable có mã lịch/tài khoản/bệnh nhân, tên, email, điện thoại, bác sĩ, ngày/giờ,
  trạng thái và hóa đơn/đã chuyển. Lọc keyword, ngày, bác sĩ, trạng thái; mở chi
  tiết lịch hoặc khách hàng. Bảng nhiều cột có thanh cuộn ngang.
- Duyệt kiểm tra lại tài khoản hoạt động, bác sĩ nhận khám, lịch khả dụng, slot
  và lịch trùng của khách hàng. Từ chối bắt buộc lý do; hủy/từ chối giải phóng chỗ.
- UI gọi AppointmentService qua SwingWorker; chi tiết nhúng CustomerDetailPanel
  để dùng lại hồ sơ/lịch sử. Không viết SQL trong form, không thêm thư viện.
- Đã kiểm tra các tình huống duyệt, bác sĩ ngừng nhận khám, từ chối không có lý do,
  giải phóng chỗ và không cho khách hàng đọc chi tiết của người khác.

## Giai đoạn 8 — Cập nhật trạng thái khám

- Enum có đủ bảy trạng thái và nhãn tiếng Việt. ComboBox có sẵn bảy giá trị trong
  `.form`; label hiện trạng thái hiện tại. Chỉ nút Cập nhật trạng thái mới lưu.
- Cho phép PENDING → CONFIRMED/REJECTED/CANCELLED;
  CONFIRMED → IN_PROGRESS/CANCELLED/NO_SHOW; IN_PROGRESS → COMPLETED.
  Trạng thái kết thúc không mở lại. NO_SHOW chỉ ghi sau khi hết giờ.
- IN_PROGRESS cần hồ sơ liên kết và phí nguyên VND không âm. Chi phí được chốt
  lúc bắt đầu khám; không dùng thay đổi trạng thái để sửa phí sau khi lập hóa đơn.
- Sau khi lưu: tải lại chi tiết, label, hồ sơ và JTable của cửa sổ cha. Customer
  đọc trạng thái mới khi tải lại. Service chặn quyền cập nhật của Customer.
- Test đã thao tác ComboBox và nút Swing thật: đổi lựa chọn không đổi MySQL,
  bấm nút thì lưu và làm mới cả label/bảng. Không có thay đổi DB/thư viện riêng
  ngoài migration và enum của các giai đoạn trước.

## Giai đoạn 9 — Hóa đơn theo lần khám, xem/chuyển và quyền Customer

- InvoiceDao được mở rộng để dùng `hoa_don` hiện tại cho lịch hẹn, đọc đúng ngày
  khám từ slot và snapshot đúng bệnh nhân/bác sĩ/chi phí. Dùng lại InvoiceDialog
  và InvoicePdfExporter, không viết lại module PDF.
- File mới: CustomerInvoiceService, CustomerInvoicesPanel và PatientInvoicesFrame
  (`.java`/`.form`). File sửa: InvoiceDao, InvoiceService, InvoiceDialog,
  PatientDao, PatientPanel và CustomerDetailPanel.
- Xem/lập/chuyển từ chi tiết lịch chỉ áp dụng IN_PROGRESS/COMPLETED. Lập lặp trả
  lại hóa đơn cũ; chuyển không tạo hóa đơn. Chuyển cần hóa đơn tồn tại, đúng lần
  khám/bệnh nhân, hồ sơ liên kết và quyền Admin; UI có xác nhận riêng.
- Chuyển lưu `da_chuyen`, timestamp và mã Admin; thao tác lặp giữ timestamp cũ.
  Nút chuyển bị vô hiệu hóa và đổi nhãn Đã chuyển. Không gửi email/SMS. Không tự
  chuyển khi duyệt, đang khám, hoàn tất hoặc chỉ xem hóa đơn.
- Customer DAO lọc đồng thời chủ lịch hẹn, hồ sơ liên kết, tài khoản hoạt động và
  `da_chuyen=TRUE`; Service kiểm tra lại cho danh sách, chi tiết và PDF. Biết mã
  hóa đơn cũng không bỏ qua các điều kiện này. Không có quyền sửa/xóa tiền.
- Điều chỉnh truy vấn bệnh nhân từ JOIN hóa đơn sang EXISTS để nhiều hóa đơn
  không nhân đôi dòng bệnh nhân. Nút Xem hóa đơn cũ mở bộ chọn theo lần khám khi
  có nhiều chứng từ; các API hóa đơn lượt cũ vẫn hoạt động. Hóa đơn lịch hẹn là
  chứng từ lịch sử và bị chặn xóa qua Service cũ.
- Đã kiểm tra chưa chuyển/khác chủ/đã hoàn tất vẫn ẩn, chuyển đúng chủ, PDF, chống
  tạo/chuyển trùng, nhiều lần khám một bệnh nhân và hồi quy hóa đơn cũ. Không thêm
  thư viện; thanh toán không được bổ sung vì schema cũ chưa có nghiệp vụ này.

## Giai đoạn 10 — Đánh giá bác sĩ

- File mới: ReviewDao, ReviewService, ReviewFrame.java/.form. File sửa: Doctor,
  DoctorDao, DoctorService, DoctorPanel.java/.form, DoctorInput và test bác sĩ.
- Xóa API cập nhật sao thủ công, ComboBox sao và nút/event Lưu đánh giá của Admin.
  Chỉ giữ JLabel/bảng hiển thị điểm. Không tạo đánh giá thay Customer.
- ReviewService kiểm tra CUSTOMER hoạt động, lịch thuộc mình, COMPLETED, số sao
  1–5, nhận xét ≤1000 ký tự. UNIQUE lịch hẹn ngăn gửi lặp; bác sĩ được suy ra từ
  chính slot/lịch làm việc, không nhận mã bác sĩ tùy ý từ form.
- Doctor.rating dùng BigDecimal, thêm ratingCount. DAO tính AVG/COUNT trực tiếp
  từ đánh giá hợp lệ. Không còn dùng cột `bac_si.so_sao` cũ làm nguồn điểm; giữ
  dữ liệu cột cũ để không mất dữ liệu khi nâng cấp. Không ghi đè bằng giá trị giả.
- Không có review hiển thị Chưa có đánh giá; có review hiển thị hai số thập phân
  và số lượt. Đã kiểm thử kết quả 4.25/5 từ bốn lần khám, trước hoàn tất, trùng
  review, sai chủ và Admin bị chặn. Không thêm thư viện.

## Giai đoạn 11 — Kiểm thử và giới hạn xác minh

Các bộ test dùng MySQL thật, fixture có mã/email riêng và dọn trong finally.
Không dùng tài khoản fixture làm tài khoản mặc định của ứng dụng. Bộ kiểm thử
metadata tạo component Swing trong chế độ design-time, không dùng dữ liệu mẫu
để thay thế truy vấn khi chạy ứng dụng.

Kết quả chạy cuối và lệnh build/test được ghi ở `docs/validation.md`.

- Kiểm thử mới bao phủ đặt lịch, quyền sở hữu, liên kết hồ sơ, trạng thái, hóa
  đơn, PDF, review và đồng thời. Các test bác sĩ cũ đã thay phần đánh giá thủ công
  bằng khẳng định UI chỉ đọc và không còn API cập nhật sao.
- FormMetadataTest đối chiếu tên/type component, Properties, layout, model bảng,
  nhãn cột, lựa chọn ComboBox và event handler giữa `.form` và Java.
- Chưa xác minh trực tiếp thao tác kéo thả/resize trong tab Design của tất cả
  form. Việc kiểm tra desktop bị gián đoạn bởi thao tác người dùng; thử bộ đọc
  NetBeans độc lập còn thiếu ngữ cảnh IDE, nên không tính là một lần kiểm thử
  Design thành công. Các file vẫn được cung cấp đầy đủ metadata và vùng GEN để
  GUI Builder chỉnh sửa; cần phân biệt điều này với xác nhận thao tác trực quan.
- Giữ cảnh báo build source/target 17 trên JDK mới và raw Swing model của dự án.
  Không đổi hệ build hoặc tải thư viện chỉ để loại cảnh báo.

## Danh mục file

Danh mục đường dẫn các file mới và file chỉnh sửa của đợt nâng cấp được ghi trong
`docs/upgrade-files.txt`. Không bao gồm các chỉnh sửa trước đó của người dùng
không liên quan hoặc sản phẩm build/dist. Mỗi giao diện mới có `.java`/`.form`.

## Chạy ứng dụng

Migration 001 và 002 đã được áp dụng trên database của máy hiện tại. Mở project
gốc trong NetBeans, Build rồi Run Main. Chưa tạo Admin thực hoặc để lại tài khoản
test: chạy AdminBootstrap theo `docs/login.md` để tự nhập thông tin Admin; khách
hàng đăng ký bằng giao diện. Giữ MySQL/XAMPP đang chạy và cấu hình kết nối cũ.

Các quyết định nghiệp vụ: ca có lịch sử không sửa/xóa; phí được chốt khi bắt đầu
khám; hồ sơ cũ chỉ liên kết sau xác minh; tài khoản có hồ sơ/lịch sử ưu tiên khóa;
lượt cũ và lịch hẹn mới được giữ riêng, không suy diễn/migrate dữ liệu lịch sử
không đủ bằng chứng. Tất cả nghiệp vụ mới kiểm tra quyền tại Service.
