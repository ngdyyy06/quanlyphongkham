package quanly_phongkham.common.security;

import java.sql.Connection;
import java.sql.SQLException;
import quanly_phongkham.common.session.Session;
import quanly_phongkham.dao.account.AccountDao;
import quanly_phongkham.model.account.*;

/** Kiểm tra lại trạng thái và quyền từ MySQL cho mỗi nghiệp vụ mới. */
public final class Access {
    private Access() { }
    public static Account require(Role role) throws SQLException {
        try (Connection c=quanly_phongkham.common.config.DatabaseConnection.getConnection()) {
            return require(c,role);
        }
    }
    public static Account require(Connection c, Role role) throws SQLException {
        Account session = Session.require(role);
        Account stored = new AccountDao().findById(c,session.accountId(),false);
        if (stored==null || !stored.active() || stored.role()!=role) {
            throw new SecurityException("Tài khoản không còn hoạt động hoặc đã thay đổi quyền. Hãy đăng nhập lại.");
        }
        return stored;
    }
    public static Account authenticated(Connection c) throws SQLException {
        Account current=Session.getAccount();
        if (current==null) throw new SecurityException("Bạn cần đăng nhập.");
        return require(c,current.role());
    }
}
