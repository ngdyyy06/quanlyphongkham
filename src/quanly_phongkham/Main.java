package quanly_phongkham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;
import java.util.TreeSet;
import quanly_phongkham.common.config.DatabaseConnection;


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
            System.out.println("Backend database ready.");
        } catch (SQLException ex) {
            System.err.println("Không kết nối/kiểm tra được database: " + ex.getMessage());
            System.err.println("Kiểm tra MySQL XAMPP và src/config/database.properties.");
            System.exit(1);
        }
    }
}
