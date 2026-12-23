package quanly_phongkham.dao.account;

import java.sql.*;
import java.util.List;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.model.account.Account;
import quanly_phongkham.model.account.CustomerAccount;
import quanly_phongkham.model.account.Role;

public class AccountDao {

    /** Hash chỉ trả về cho tầng xác thực. */
    public record Credentials(Account account, String passwordHash) {
        @Override
        public String toString() {
            return "Credentials[protected]";
        }
    }

    // chuyển để chuyển 1 dòng dữ liệu từ bảng tai_khoan thành đối tượng Account

    // kiểm tra dữ liệu khi đọc tài khoản, chuyển giá trị quyền trong database thành
    // 1 giá trị của enum Role
    private Account mapAccount(ResultSet r) throws SQLException {
        try {
            return new Account(
                    r.getLong("ma_tai_khoan"),
                    r.getString("email"),
                    r.getString("so_dien_thoai"),
                    Role.valueOf(r.getString("quyen")),
                    r.getBoolean("hoat_dong"));
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new SQLException("Quyền tài khoản không hợp lệ.", ex);
        }
    }

    // Tìm tài khoản theo ID (lock = true sẽ khóa dòng để cập nhật an toàn)
    public Account findById(Connection c, long id, boolean lock) throws SQLException {
        String sql = "SELECT ma_tai_khoan, email, so_dien_thoai, quyen, hoat_dong FROM tai_khoan WHERE ma_tai_khoan = ?"
                + (lock ? " FOR UPDATE" : "");

        // trả về đối tượng Account hoặc null
        return Jdbc.one(c, sql, this::mapAccount, id);
    }

    // Tìm danh sách khách hàng theo mã, email hoặc SĐT
    private CustomerAccount mapCustomerAccount(ResultSet r) throws SQLException {
        Account account = mapAccount(r);
        String patientId = r.getString("ma_benh_nhan");
        String patientName = r.getString("ho_ten");

        return new CustomerAccount(account, patientId, patientName);
    }

    // tìm danh sách tài khoản khách hàng trong database theo từ khoá
    public List<CustomerAccount> search(Connection c, String keyword) throws SQLException {

        String like = Jdbc.like(keyword);

        String sql = """
                SELECT t.*, b.ho_ten
                FROM tai_khoan t
                LEFT JOIN benh_nhan b ON b.ma_benh_nhan = t.ma_benh_nhan
                WHERE t.quyen = 'CUSTOMER'
                  AND (CAST(t.ma_tai_khoan AS CHAR) LIKE ? ESCAPE '='
                       OR t.email LIKE ? ESCAPE '='
                       OR t.so_dien_thoai LIKE ? ESCAPE '=')
                ORDER BY t.ma_tai_khoan DESC
                """;

        return Jdbc.list(c, sql, this::mapCustomerAccount, like, like, like);
    }

    // Lấy mã bệnh nhân gắn với tài khoản
    public String patientId(Connection c, long id) throws SQLException {
        return Jdbc.one(c, "SELECT ma_benh_nhan FROM tai_khoan WHERE ma_tai_khoan = ?", r -> r.getString(1), id);
    }

    // Liên kết tài khoản với hồ sơ bệnh nhân
    public void link(Connection c, long id, String patientId) throws SQLException {
        Jdbc.update(c, "UPDATE tai_khoan SET ma_benh_nhan = ? WHERE ma_tai_khoan = ?", patientId, id);
    }

    // Cập nhật email & SĐT ở cả bảng tài khoản và bảng bệnh nhân
    public void updateContacts(Connection c, long id, String email, String phone) throws SQLException {
        Jdbc.update(c, "UPDATE tai_khoan SET email = ?, so_dien_thoai = ? WHERE ma_tai_khoan = ?", email, phone, id);
        Jdbc.update(c, "UPDATE benh_nhan b JOIN tai_khoan t ON t.ma_benh_nhan = b.ma_benh_nhan "
                + "SET b.email = ?, b.so_dien_thoai = ? WHERE t.ma_tai_khoan = ?", email, phone, id);
    }

    // Bật/tắt trạng thái hoạt động
    public void setActive(Connection c, long id, boolean active) throws SQLException {
        Jdbc.update(c, "UPDATE tai_khoan SET hoat_dong = ? WHERE ma_tai_khoan = ?", active, id);
    }

    // Đổi mật khẩu đã băm
    public void setPassword(Connection c, long id, String hash) throws SQLException {
        Jdbc.update(c, "UPDATE tai_khoan SET mat_khau_hash = ? WHERE ma_tai_khoan = ?", hash, id);
    }

    // Lấy mật khẩu băm theo ID
    public String passwordHash(Connection c, long id) throws SQLException {
        return Jdbc.one(c, "SELECT mat_khau_hash FROM tai_khoan WHERE ma_tai_khoan = ?", r -> r.getString(1), id);
    }

    // Kiểm tra tài khoản đã từng đặt lịch hẹn chưa
    public boolean hasHistory(Connection c, long id) throws SQLException {
        return Jdbc.one(c, "SELECT EXISTS(SELECT 1 FROM lich_hen WHERE ma_tai_khoan = ?)", r -> r.getBoolean(1), id);
    }

    // Xóa tài khoản khách hàng
    public void delete(Connection c, long id) throws SQLException {
        Jdbc.update(c, "DELETE FROM tai_khoan WHERE ma_tai_khoan = ? AND quyen = 'CUSTOMER'", id);
    }

    // Tìm tài khoản + mật khẩu băm để đăng nhập (theo email hoặc SĐT)
    public Credentials findForLogin(String identifier, boolean email) throws SQLException {
        String col = email ? "email" : "so_dien_thoai";
        String sql = "SELECT * FROM tai_khoan WHERE " + col + " = ?";
        try (Connection c = DatabaseConnection.getConnection()) {
            return Jdbc.one(c, sql, r -> new Credentials(mapAccount(r), r.getString("mat_khau_hash")), identifier);
        }
    }

    // Thêm tài khoản mới
    public void insert(String email, String phone, String hash, Role role) throws SQLException {
        String sql = "INSERT INTO tai_khoan(email, so_dien_thoai, mat_khau_hash, quyen, hoat_dong) VALUES (?, ?, ?, ?, TRUE)";
        try (Connection c = DatabaseConnection.getConnection()) {
            Jdbc.update(c, sql, email, phone, hash, role.name());
        }
    }
}