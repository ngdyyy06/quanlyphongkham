package quanly_phongkham.model.account;

/** Thông tin phiên đăng nhập, không chứa mật khẩu hoặc hash. */
public record Account(long accountId, String email, String phoneNumber, Role role, boolean active) {
}
