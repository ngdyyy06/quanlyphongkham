package quanly_phongkham.common.session;

import java.util.Objects;
import quanly_phongkham.model.account.Account;
import quanly_phongkham.model.account.Role;

/** Một phiên cho ứng dụng desktop; không lưu thông tin mật khẩu. */
public final class Session {
    private static volatile Account current;
    private Session() { }
    public static Account getAccount() { return current; }
    public static void start(Account account) {
        Objects.requireNonNull(account);
        if (!account.active()) throw new SecurityException("Tài khoản đã bị khóa.");
        current = account;
    }
    public static void clear() { current = null; }
    public static Account require(Role role) {
        Account account = current;
        if (account == null || !account.active() || account.role() != role) {
            throw new SecurityException("Bạn không có quyền truy cập chức năng này.");
        }
        return account;
    }
}
