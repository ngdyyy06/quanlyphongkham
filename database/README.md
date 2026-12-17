# Nâng cấp database

Ứng dụng sử dụng database `quanly_phongkham`. Không chạy lại `schema.sql` trên
database đang có dữ liệu và không reset database để sử dụng bản nâng cấp.

Trên máy hiện tại, migration **001 và 002 đã được áp dụng**. Không chạy lại.

Trên máy khác chưa nâng cấp:

1. Sao lưu database và đối chiếu schema hiện có với `schema.sql`.
2. Chạy `migrations/001_accounts.sql` nếu chưa có bảng tài khoản.
3. Kiểm tra `hoa_don` hiện còn UNIQUE `uq_hoa_don_benh_nhan`, dữ liệu cũ không
   trùng bệnh nhân và chưa có các bảng workflow.
4. Chạy `migrations/002_booking_workflow.sql` một lần.
5. Build ứng dụng, tạo Admin bằng `AdminBootstrap` từ terminal có console.

Migration 002 giữ các lượt khám/hóa đơn cũ. Hóa đơn mới liên kết `ma_lich_hen`;
hóa đơn cũ có trường này NULL. Hai UNIQUE riêng bảo vệ một hóa đơn/lượt cũ và
một hóa đơn/lịch hẹn. Không tự ghép tài khoản với bệnh nhân từ email/điện thoại.

Các script không DROP database hoặc bảng dữ liệu. Migration 002 thay hai trigger
hóa đơn để hỗ trợ cả lượt cũ và lịch hẹn, và thay index UNIQUE cũ bằng các index
phù hợp. DDL MySQL tự commit: không coi việc bọc script trong transaction là một
cơ chế rollback toàn bộ migration. Đối chiếu trước khi chạy và giữ bản sao lưu.

Múi giờ làm việc là giờ địa phương phòng khám (Asia/Ho_Chi_Minh). Máy chạy Java
và máy MySQL cần được cấu hình cùng giờ địa phương. Các khung khám dùng DATETIME.
