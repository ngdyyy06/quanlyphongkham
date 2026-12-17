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
    public AuthService() { this(new AccountDao()); }
    public AuthService(AccountDao dao) { this.dao = java.util.Objects.requireNonNull(dao); }

    public Account login(String identifier, char[] password) throws SQLException, ValidationException {
        if (identifier == null || identifier.isBlank()) {
            throw new ValidationException("identifier", "Vui lòng nhập email hoặc số điện thoại.");
        }
        if (password == null || password.length == 0) {
            throw new ValidationException("password", "Vui lòng nhập mật khẩu.");
        }
        String value = identifier.trim();
        boolean email = value.contains("@");
        if (email) value = validateEmail(value);
        else value = validatePhone(value);
        AccountDao.Credentials credentials = dao.findForLogin(value, email);
        if (credentials == null || !hasher.verify(password, credentials.passwordHash())) {
            throw new ValidationException("credentials", "Email, số điện thoại hoặc mật khẩu không chính xác.");
        }
        if (!credentials.account().active()) {
            throw new ValidationException("credentials", "Tài khoản đã bị khóa. Vui lòng liên hệ phòng khám.");
        }
        return credentials.account();
    }

    public void register(String email, String phone, char[] password) throws SQLException, ValidationException {
        String validEmail = validateEmail(email);
        String validPhone = validatePhone(phone);
        validatePassword(password);
        try {
            dao.insert(validEmail, validPhone, hasher.hash(password), Role.CUSTOMER);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new ValidationException("account", "Email hoặc số điện thoại đã được đăng ký.");
            }
            throw ex;
        }
    }

    public String validateEmail(String value) throws ValidationException {
        if (value == null || value.trim().length() > 150
                || !value.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new ValidationException("email", "Vui lòng nhập email hợp lệ (tối đa 150 ký tự).");
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    public String validatePhone(String value) throws ValidationException {
        if (value == null || !value.trim().matches("\\+?[0-9]{8,15}")) {
            throw new ValidationException("phone", "Số điện thoại gồm 8–15 chữ số, có thể bắt đầu bằng +.");
        }
        return value.trim();
    }

    public void validatePassword(char[] password) throws ValidationException {
        if (password == null || password.length < 12 || password.length > 128) {
            throw new ValidationException("password", "Mật khẩu cần từ 12 đến 128 ký tự.");
        }
        boolean blank = true;
        for (char character : password) {
            if (!Character.isWhitespace(character)) blank = false;
        }
        if (blank) throw new ValidationException("password", "Mật khẩu không được chỉ chứa khoảng trắng.");
    }
}
