package quanly_phongkham.dao.account;

import java.sql.*;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.model.account.Account;
import quanly_phongkham.model.account.Role;

public class AccountDao {
    public Account findById(Connection c, long id, boolean lock) throws SQLException {
        String sql = "SELECT ma_tai_khoan,email,so_dien_thoai,quyen,hoat_dong FROM tai_khoan WHERE ma_tai_khoan=?";
        if (lock) sql += " FOR UPDATE";
        return quanly_phongkham.common.config.Jdbc.one(c, sql, this::mapAccount, id);
    }

    private Account mapAccount(ResultSet r) throws SQLException {
        return new Account(r.getLong("ma_tai_khoan"),r.getString("email"),r.getString("so_dien_thoai"),
                Role.valueOf(r.getString("quyen")),r.getBoolean("hoat_dong"));
    }

    public java.util.List<quanly_phongkham.model.account.CustomerAccount> search(Connection c, String keyword) throws SQLException {
        String like = quanly_phongkham.common.config.Jdbc.like(keyword);
        return quanly_phongkham.common.config.Jdbc.list(c,
                "SELECT t.*,b.ho_ten FROM tai_khoan t LEFT JOIN benh_nhan b ON b.ma_benh_nhan=t.ma_benh_nhan "
                + "WHERE t.quyen='CUSTOMER' AND (CAST(t.ma_tai_khoan AS CHAR) LIKE ? ESCAPE '=' "
                + "OR t.email LIKE ? ESCAPE '=' OR t.so_dien_thoai LIKE ? ESCAPE '=') ORDER BY t.ma_tai_khoan DESC",
                r -> new quanly_phongkham.model.account.CustomerAccount(mapAccount(r),r.getString("ma_benh_nhan"),r.getString("ho_ten")),like,like,like);
    }

    public String patientId(Connection c, long id) throws SQLException {
        return quanly_phongkham.common.config.Jdbc.one(c,"SELECT ma_benh_nhan FROM tai_khoan WHERE ma_tai_khoan=?",r->r.getString(1),id);
    }

    public void link(Connection c, long id, String patientId) throws SQLException {
        quanly_phongkham.common.config.Jdbc.update(c,"UPDATE tai_khoan SET ma_benh_nhan=? WHERE ma_tai_khoan=?",patientId,id);
    }
    public void updateContacts(Connection c, long id, String email, String phone) throws SQLException {
        quanly_phongkham.common.config.Jdbc.update(c,"UPDATE tai_khoan SET email=?,so_dien_thoai=? WHERE ma_tai_khoan=?",email,phone,id);
        quanly_phongkham.common.config.Jdbc.update(c,"UPDATE benh_nhan b JOIN tai_khoan t ON t.ma_benh_nhan=b.ma_benh_nhan SET b.email=?,b.so_dien_thoai=? WHERE t.ma_tai_khoan=?",email,phone,id);
    }
    public void setActive(Connection c, long id, boolean active) throws SQLException {
        quanly_phongkham.common.config.Jdbc.update(c,"UPDATE tai_khoan SET hoat_dong=? WHERE ma_tai_khoan=?",active,id);
    }
    public void setPassword(Connection c, long id, String hash) throws SQLException {
        quanly_phongkham.common.config.Jdbc.update(c,"UPDATE tai_khoan SET mat_khau_hash=? WHERE ma_tai_khoan=?",hash,id);
    }
    public String passwordHash(Connection c, long id) throws SQLException {
        return quanly_phongkham.common.config.Jdbc.one(c,"SELECT mat_khau_hash FROM tai_khoan WHERE ma_tai_khoan=?",r->r.getString(1),id);
    }
    public boolean hasHistory(Connection c,long id) throws SQLException {
        return quanly_phongkham.common.config.Jdbc.one(c,"SELECT EXISTS(SELECT 1 FROM lich_hen WHERE ma_tai_khoan=?)",r->r.getBoolean(1),id);
    }
    public void delete(Connection c,long id) throws SQLException {
        quanly_phongkham.common.config.Jdbc.update(c,"DELETE FROM tai_khoan WHERE ma_tai_khoan=? AND quyen='CUSTOMER'",id);
    }
    /** Hash chỉ được trả về cho tầng xác thực. */
    public record Credentials(Account account, String passwordHash) {
        @Override public String toString() { return "Credentials[protected]"; }
    }

    public Credentials findForLogin(String identifier, boolean email) throws SQLException {
        String sql;
        if (email) {
            sql = "SELECT * FROM tai_khoan WHERE email = ?";
        } else {
            sql = "SELECT * FROM tai_khoan WHERE so_dien_thoai = ?";
        }
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, identifier);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) return null;
                Role role;
                try {
                    role = Role.valueOf(rows.getString("quyen"));
                } catch (IllegalArgumentException | NullPointerException ex) {
                    throw new SQLException("Quyền tài khoản không hợp lệ.", ex);
                }
                Account account = new Account(rows.getLong("ma_tai_khoan"), rows.getString("email"),
                        rows.getString("so_dien_thoai"), role, rows.getBoolean("hoat_dong"));
                return new Credentials(account, rows.getString("mat_khau_hash"));
            }
        }
    }

    public void insert(String email, String phone, String hash, Role role) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO tai_khoan(email, so_dien_thoai, mat_khau_hash, quyen, hoat_dong) VALUES (?, ?, ?, ?, TRUE)")) {
            statement.setString(1, email);
            statement.setString(2, phone);
            statement.setString(3, hash);
            statement.setString(4, role.name());
            statement.executeUpdate();
        }
    }
}
