package quanly_phongkham.auth;

import java.sql.*;
import java.util.Arrays;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.common.security.PasswordHasher;
import quanly_phongkham.common.session.Session;
import quanly_phongkham.dao.account.AccountDao;
import quanly_phongkham.model.account.Role;
import quanly_phongkham.service.auth.AuthService;

/** Chạy lại các bài kiểm tra cũ trong một phiên Admin xác thực qua MySQL. */
public class AuthenticatedRegressionTest {
    public static void main(String[] args) throws Exception {
        String suffix = Long.toUnsignedString(System.nanoTime(), 36);
        String email = "qa-regression-" + suffix + "@example.test";
        String phone = "07" + String.format("%012d", System.nanoTime() % 1_000_000_000_000L);
        char[] password = java.util.UUID.randomUUID().toString().toCharArray();
        try {
            new AccountDao().insert(email, phone, new PasswordHasher().hash(password), Role.ADMIN);
            Session.start(new AuthService().login(email, password));
            for (String type : new String[] {
                    "quanly_phongkham.patient.PatientIntegrationTest",
                    "quanly_phongkham.doctor.DoctorIntegrationTest",
                    "quanly_phongkham.invoice.InvoiceIntegrationTest",
                    "quanly_phongkham.clinic.ClinicIntegrationTest",
                    "quanly_phongkham.doctor.DoctorPanelIntegrationTest",
                    "quanly_phongkham.ScreenIntegrationTest"}) {
                System.out.println("RUN " + type);
                try {
                    Class.forName(type).getMethod("main", String[].class).invoke(null, (Object) new String[0]);
                } catch (java.lang.reflect.InvocationTargetException ex) {
                    throw new AssertionError(type, ex.getCause());
                }
            }
        } finally {
            Session.clear(); Arrays.fill(password, '\0');
            try (Connection c = DatabaseConnection.getConnection();
                 PreparedStatement s = c.prepareStatement("DELETE FROM tai_khoan WHERE email=?")) {
                s.setString(1,email); s.executeUpdate();
            }
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                for (java.awt.Window window : java.awt.Window.getWindows()) window.dispose();
            });
        }
    }
}
