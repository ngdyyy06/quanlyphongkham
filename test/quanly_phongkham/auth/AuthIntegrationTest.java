package quanly_phongkham.auth;

import java.awt.Window;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import javax.swing.*;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.common.security.PasswordHasher;
import quanly_phongkham.common.session.Session;
import quanly_phongkham.dao.account.AccountDao;
import quanly_phongkham.model.account.*;
import quanly_phongkham.service.auth.AuthService;
import quanly_phongkham.service.patient.PatientService;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.service.invoice.InvoiceService;
import quanly_phongkham.service.clinic.ClinicService;
import quanly_phongkham.view.auth.*;
import quanly_phongkham.view.customer.CustomerFrame;
import quanly_phongkham.view.AdminFrame;

/** MySQL thật; chỉ thêm tài khoản có định danh ngẫu nhiên và dọn trong finally. */
public class AuthIntegrationTest {
    private static int passed;
    private static final AuthService auth = new AuthService();
    private static final char[] PASSWORD = "Clinic test password 2026!".toCharArray();

    public static void main(String[] args) throws Exception {
        String suffix = Long.toUnsignedString(System.nanoTime(), 36);
        String customerEmail = "qa-" + suffix + "@example.test";
        String adminEmail = "qa-admin-" + suffix + "@example.test";
        String phone = "08" + String.format("%012d", System.nanoTime() % 1_000_000_000_000L);
        String adminPhone = "09" + phone.substring(2);
        try {
            invalid(() -> auth.login(" ", PASSWORD), "Empty identifier");
            invalid(() -> auth.login(customerEmail, new char[0]), "Empty password");
            invalid(() -> auth.login("' OR 1=1 --", PASSWORD), "SQL injection rejected");
            invalid(() -> auth.register("invalid", phone, PASSWORD), "Invalid registration email");
            invalid(() -> auth.register(customerEmail, "abc", PASSWORD), "Invalid registration phone");
            invalid(() -> auth.register(customerEmail, phone, "short".toCharArray()), "Weak password");
            auth.register(customerEmail, phone, PASSWORD);
            Account customer = auth.login(" " + customerEmail.toUpperCase(java.util.Locale.ROOT) + " ", PASSWORD);
            check(customer.role() == Role.CUSTOMER && customer.active(), "Registered CUSTOMER is active; email normalized");
            check(auth.login(phone, PASSWORD).accountId() == customer.accountId(), "Phone login finds same account");
            AccountDao.Credentials credentials = new AccountDao().findForLogin(customerEmail, true);
            check(!credentials.passwordHash().equals(new String(PASSWORD)), "Database stores hash, not plaintext");
            PasswordHasher hasher = new PasswordHasher();
            String anotherHash = hasher.hash(PASSWORD);
            check(!anotherHash.equals(credentials.passwordHash()) && hasher.verify(PASSWORD, anotherHash), "Random salt per password");
            check(!hasher.verify(PASSWORD, "pbkdf2-sha256$bad$bad$bad"), "Malformed hash fails closed");
            invalid(() -> auth.login(customerEmail, "wrong password".toCharArray()), "Wrong password");
            invalid(() -> auth.login("missing-" + customerEmail, PASSWORD), "Missing account");
            invalid(() -> auth.register(customerEmail, adminPhone, PASSWORD), "Duplicate email");
            invalid(() -> auth.register(adminEmail, phone, PASSWORD), "Duplicate phone");
            updateActive(customer.accountId(), false);
            invalid(() -> auth.login(phone, PASSWORD), "Locked account");
            updateActive(customer.accountId(), true);
            new AccountDao().insert(adminEmail, adminPhone, hasher.hash(PASSWORD), Role.ADMIN);
            Account admin = auth.login(adminEmail, PASSWORD);
            check(admin.role() == Role.ADMIN, "ADMIN role comes from MySQL");
            Session.start(customer);
            denied(() -> new PatientService().getAllPatients(), "Customer cannot read patients");
            denied(() -> new DoctorService().createDoctor(null), "Customer cannot manage doctors");
            denied(() -> new InvoiceService().getAllInvoices(), "Customer cannot read admin invoices");
            denied(() -> new ClinicService().getCurrentStatistics(), "Customer cannot read revenue");
            denied(() -> new AdminFrame(), "Customer cannot open AdminFrame");
            Session.clear();
            denied(() -> new PatientService().getAllPatients(), "Logged out service access denied");
            Session.start(admin);
            check(new PatientService().getAllPatients() != null, "Admin can use existing patient service");
            Session.clear();
            testSwing(customerEmail, phone, adminEmail);
            System.out.println("PASS: " + passed + " auth assertions");
        } finally {
            edt(() -> { for (Window window : Window.getWindows()) window.dispose(); return null; });
            Session.clear();
            try (Connection c = DatabaseConnection.getConnection();
                 PreparedStatement s = c.prepareStatement("DELETE FROM tai_khoan WHERE email IN (?, ?)")) {
                s.setString(1, customerEmail); s.setString(2, adminEmail); s.executeUpdate();
            }
            Arrays.fill(PASSWORD, '\0');
        }
    }

    private static void testSwing(String customerEmail, String phone, String adminEmail) throws Exception {
        LoginFrame frame = edt(LoginFrame::new);
        edt(() -> {
            JTextField identifier = (JTextField) field(frame, "txtIdentifier");
            JPasswordField password = (JPasswordField) field(frame, "txtPassword");
            JToggleButton eye = (JToggleButton) field(frame, "btnTogglePassword");
            check(identifier.getText().isEmpty(), "Placeholder never becomes login data");
            check(frame.getRootPane().getDefaultButton() == field(frame, "btnLogin"), "Enter uses login default button");
            check(password.getEchoChar() != 0, "Password is masked initially");
            password.setText("preserve this text");
            char hidden = password.getEchoChar();
            eye.doClick();
            check(password.getEchoChar() == 0 && Arrays.equals(password.getPassword(), "preserve this text".toCharArray()), "Eye shows without changing password");
            check(eye.getSelectedIcon() != eye.getIcon(), "Eye has different visible/hidden icons");
            eye.doClick();
            check(password.getEchoChar() == hidden && Arrays.equals(password.getPassword(), "preserve this text".toCharArray()), "Eye hides without changing password");
            ((JButton)field(frame,"btnLogin")).doClick();
            check(((JLabel)field(frame,"lblError")).getText().contains("email"), "Inline empty identifier error");
            identifier.setText(customerEmail);
            password.setText("");
            ((JButton)field(frame,"btnLogin")).doClick();
            check(((JLabel)field(frame,"lblError")).getText().contains("mật khẩu"), "Inline empty password error");
            identifier.setText("");
            ((JLabel)field(frame,"lblError")).setText(" ");
            var preview = new java.awt.image.BufferedImage(frame.getRootPane().getWidth(), frame.getRootPane().getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
            var graphics = preview.createGraphics();
            frame.getRootPane().printAll(graphics); graphics.dispose();
            Files.createDirectories(Path.of("tmp"));
            javax.imageio.ImageIO.write(preview, "png", Path.of("tmp/login-preview.png").toFile());
            return null;
        });
        enter(frame, customerEmail, "incorrect password");
        idle(frame);
        check(edt(() -> ((JLabel)field(frame,"lblError")).getText().contains("không chính xác")), "Inline wrong password error from MySQL");
        check(Session.getAccount() == null, "Failed login creates no session");
        enter(frame, phone, new String(PASSWORD));
        idle(frame);
        check(Session.getAccount() != null && Session.getAccount().role() == Role.CUSTOMER, "Customer Swing login creates session");
        CustomerFrame customer = edt(() -> findWindow(CustomerFrame.class));
        check(customer != null && !edt(frame::isDisplayable), "Customer login routes and closes LoginFrame");
        edt(() -> { ((JButton)field(customer,"btnLogout")).doClick(); return null; });
        check(Session.getAccount() == null, "Customer logout clears session");
        LoginFrame next = edt(() -> findWindow(LoginFrame.class));
        enter(next, adminEmail, new String(PASSWORD));
        idle(next);
        AdminFrame admin = edt(() -> findWindow(AdminFrame.class));
        check(admin != null && Session.getAccount().role() == Role.ADMIN, "Admin Swing login routes to existing AdminFrame");
        edt(() -> { ((JButton)field(admin,"btnLogout")).doClick(); return null; });
        check(Session.getAccount() == null, "Admin logout clears session");
        LoginFrame finalLogin = edt(() -> findWindow(LoginFrame.class));
        edt(() -> { ((JButton)field(finalLogin,"btnRegister")).doClick(); return null; });
        RegisterFrame register = edt(() -> findWindow(RegisterFrame.class));
        check(register != null && !edt(finalLogin::isDisplayable), "Registration link opens editable registration frame");
        edt(() -> { ((JButton)field(register,"btnBack")).doClick(); return null; });
        check(edt(() -> findWindow(LoginFrame.class)) != null, "Registration returns to Login");
    }

    private static void enter(LoginFrame frame, String identifier, String password) throws Exception {
        edt(() -> {
            ((JTextField)field(frame,"txtIdentifier")).setText(identifier);
            ((JPasswordField)field(frame,"txtPassword")).setText(password);
            frame.getRootPane().getDefaultButton().doClick();
            return null;
        });
    }
    private static void idle(LoginFrame frame) throws Exception {
        long until = System.currentTimeMillis() + 15000;
        while (edt(() -> (boolean)field(frame,"busy"))) {
            if (System.currentTimeMillis() > until) throw new AssertionError("Login worker timeout");
            Thread.sleep(40);
        }
        edt(() -> null);
    }
    private static <T extends Window> T findWindow(Class<T> type) {
        for (Window w : Window.getWindows()) if (type.isInstance(w) && w.isDisplayable()) return type.cast(w);
        return null;
    }
    private static Object field(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name); field.setAccessible(true); return field.get(owner);
    }
    private static <T> T edt(Callable<T> work) throws Exception {
        FutureTask<T> task = new FutureTask<>(work); SwingUtilities.invokeAndWait(task); return task.get();
    }
    private static void updateActive(long id, boolean active) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement s = c.prepareStatement(
                "UPDATE tai_khoan SET hoat_dong=? WHERE ma_tai_khoan=?")) {
            s.setBoolean(1,active); s.setLong(2,id); s.executeUpdate();
        }
    }
    @FunctionalInterface private interface Task { void run() throws Exception; }
    private static void invalid(Task task, String label) throws Exception {
        try { task.run(); throw new AssertionError(label); } catch (ValidationException expected) { check(true,label); }
    }
    private static void denied(Task task, String label) throws Exception {
        try { task.run(); throw new AssertionError(label); } catch (SecurityException expected) { check(true,label); }
    }
    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
        passed++; System.out.println("PASS " + label);
    }
}
