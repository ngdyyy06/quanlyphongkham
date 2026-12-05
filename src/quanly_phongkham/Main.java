package quanly_phongkham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;
import java.util.TreeSet;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.service.patient.PatientService;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.service.invoice.InvoiceService;
import quanly_phongkham.service.clinic.ClinicService;
import quanly_phongkham.model.clinic.ClinicStatistics;
import quanly_phongkham.common.exception.ValidationException;

/** Read-only backend check. TV1 supplies the desktop application's entry point. */
public class Main {

    public static void main(String[] args) {
        checkDatabase();
    }

    private static void checkDatabase() {
        String sql = "SELECT TABLE_NAME FROM information_schema.TABLES "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = 'BASE TABLE' "
                + "ORDER BY TABLE_NAME";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            Set<String> tables = new TreeSet<>();
            while (rows.next()) {
                tables.add(rows.getString("TABLE_NAME"));
            }
            Set<String> required = Set.of("bac_si", "benh_nhan", "hoa_don", "phong_kham");
            if (!tables.containsAll(required)) {
                Set<String> missing = new TreeSet<>(required);
                missing.removeAll(tables);
                throw new SQLException("Database thieu bang: " + missing);
            }
            System.out.println("Kết nối MySQL XAMPP thành công.");
            System.out.println("Database: " + connection.getCatalog());
            System.out.println("Các bảng: " + String.join(", ", tables));
            System.out.println("Số hồ sơ bệnh nhân: " + new PatientService().getAllPatients().size());
            DoctorService doctorService = new DoctorService();
            System.out.println("Số bác sĩ: " + doctorService.getAllDoctors().size());
            System.out.println("Bác sĩ nhận khám: " + doctorService.countAvailableDoctors());
            ClinicStatistics statistics = new ClinicService().getCurrentStatistics();
            System.out.println("Bác sĩ đang trực: " + statistics.onDutyDoctorCount());
            System.out.println("Số hóa đơn: " + new InvoiceService().getAllInvoices().size());
            System.out.println("Thu nhập ngày " + statistics.referenceDate() + ": " + statistics.dailyRevenue() + " VND");
            System.out.println("Thu nhập tháng: " + statistics.monthlyRevenue() + " VND");
            System.out.println("Backend đã sẵn sàng. Giao diện do TV1 cung cấp.");
        } catch (SQLException | ValidationException ex) {
            System.err.println("Không kết nối/kiểm tra được database: " + ex.getMessage());
            System.err.println("Kiểm tra MySQL XAMPP và src/config/database.properties.");
            System.exit(1);
        }
    }
}
