package quanly_phongkham.service.auth;

import java.sql.SQLException;
import java.util.Locale;

import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.common.security.PasswordHasher;
import quanly_phongkham.dao.account.AccountDao;
import quanly_phongkham.model.account.Account;
import quanly_phongkham.model.account.Role;

public class AuthService {

    private final AccountDao dao;
    private final PasswordHasher hasher = new PasswordHasher();

    // nạp chồng hàm khởi tạo

    // new AccountDao() vì gọi thẳng xuống database
    public AuthService() {
        this.dao = new AccountDao();
    }

    public AuthService(AccountDao dao) {
        if (dao == null) {
            throw new IllegalArgumentException("AccountDao không được để trống.");
        }

        this.dao = dao;
    }

    // hàm đăng nhập
    public Account login(String identifier, char[] password)
            throws SQLException, ValidationException {

        if (identifier == null || identifier.trim().isEmpty()) {
            throw new ValidationException(
                    "identifier",
                    "Vui lòng nhập email hoặc số điện thoại.");
        }

        if (password == null || password.length == 0) {
            throw new ValidationException(
                    "password",
                    "Vui lòng nhập mật khẩu.");
        }

        String value = identifier.trim();
        boolean isEmail = value.contains("@");

        if (isEmail) {
            value = validateEmail(value);
        } else {
            value = validatePhone(value);
        }

        // tìm tài khoản
        // Credentials là kiểu dữ liệu dùng để gom 2 thông tin cần cho đăng nhập
        AccountDao.Credentials credentials = dao.findForLogin(value, isEmail);

        if (credentials == null) {
            throw new ValidationException(
                    "credentials",
                    "Email, số điện thoại hoặc mật khẩu không chính xác.");
        }

        boolean correctPassword = hasher.verify(
                password,
                credentials.passwordHash());

        if (!correctPassword) {
            throw new ValidationException(
                    "credentials",
                    "Email, số điện thoại hoặc mật khẩu không chính xác.");
        }

        Account account = credentials.account();

        if (!account.active()) {
            throw new ValidationException(
                    "credentials",
                    "Tài khoản đã bị khóa. Vui lòng liên hệ phòng khám.");
        }

        return account;
    }

    // hàm đăng kí
    // sau khi user nhập mk -> database lưu chuỗi hash -> mảng password được đổi
    // thành "\0\0\0..."
    public void register(String email, String phone, char[] password)
            throws SQLException, ValidationException {

        String validEmail = validateEmail(email);
        String validPhone = validatePhone(phone);

        validatePassword(password);

        String passwordHash = hasher.hash(password);

        try {
            dao.insert(validEmail, validPhone, passwordHash, Role.CUSTOMER);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new ValidationException(
                        "account",
                        "Email hoặc số điện thoại đã được đăng ký.");
            }

            throw ex;
        }
    }

    public String validateEmail(String value) throws ValidationException {
        if (value == null) {
            throw new ValidationException(
                    "email",
                    "Vui lòng nhập email hợp lệ (tối đa 150 ký tự).");
        }

        String email = value.trim();

        if (email.length() > 150
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new ValidationException(
                    "email",
                    "Vui lòng nhập email hợp lệ (tối đa 150 ký tự).");
        }

        // Locale.ROOT giúp chuyển chữ hoa thành chữ thường theo quy tắc chung
        return email.toLowerCase(Locale.ROOT);
    }

    public String validatePhone(String value) throws ValidationException {
        if (value == null) {
            throw new ValidationException(
                    "phone",
                    "Số điện thoại gồm 8–15 chữ số, có thể bắt đầu bằng +.");
        }

        String phone = value.trim();

        if (!phone.matches("\\+?[0-9]{8,15}")) {
            throw new ValidationException(
                    "phone",
                    "Số điện thoại gồm 8–15 chữ số, có thể bắt đầu bằng +.");
        }

        return phone;
    }

    public void validatePassword(char[] password) throws ValidationException {
        if (password == null || password.length < 12 || password.length > 128) {
            throw new ValidationException(
                    "password",
                    "Mật khẩu cần từ 12 đến 128 ký tự.");
        }

        boolean hasNonWhitespaceCharacter = false;

        for (int i = 0; i < password.length; i++) {
            if (!Character.isWhitespace(password[i])) {
                hasNonWhitespaceCharacter = true;
                break;
            }
        }

        if (!hasNonWhitespaceCharacter) {
            throw new ValidationException(
                    "password",
                    "Mật khẩu không được chỉ chứa khoảng trắng.");
        }
    }
}