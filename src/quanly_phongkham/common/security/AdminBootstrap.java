package quanly_phongkham.common.security;

import java.io.Console;
import java.util.Arrays;
import quanly_phongkham.dao.account.AccountDao;
import quanly_phongkham.model.account.Role;
import quanly_phongkham.service.auth.AuthService;

/** Chạy cục bộ từ terminal để tạo Admin; không có mật khẩu mặc định. */
public final class AdminBootstrap {
    private AdminBootstrap() { }
    public static void main(String[] args) throws Exception {
        Console console = System.console();
        if (console == null) {
            System.err.println("Hãy chạy bằng terminal có console để nhập mật khẩu ẩn.");
            return;
        }
        AuthService auth = new AuthService();
        String email = auth.validateEmail(console.readLine("Email Admin: "));
        String phone = auth.validatePhone(console.readLine("So dien thoai: "));
        char[] password = console.readPassword("Mat khau (12-128 ky tu): ");
        char[] confirmation = console.readPassword("Nhap lai mat khau: ");
        try {
            auth.validatePassword(password);
            if (!Arrays.equals(password, confirmation)) {
                throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
            }
            new AccountDao().insert(email, phone, new PasswordHasher().hash(password), Role.ADMIN);
            console.printf("Da tao tai khoan Admin.%n");
        } finally {
            if (password != null) Arrays.fill(password, '\0');
            if (confirmation != null) Arrays.fill(confirmation, '\0');
        }
    }
}
