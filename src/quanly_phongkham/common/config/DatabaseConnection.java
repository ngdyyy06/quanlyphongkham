package quanly_phongkham.common.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Ket noi dung chung cho cac DAO cua TV1 va TV2. */
public final class DatabaseConnection {

    private DatabaseConnection() {
    }

    /** Moi lan goi tao mot ket noi moi; DAO dong bang try-with-resources. */
    public static Connection getConnection() throws SQLException {
        Properties config = new Properties();
        try (InputStream input = DatabaseConnection.class.getResourceAsStream(
                "/config/database.properties")) {
            if (input == null) {
                throw new SQLException("Khong tim thay config/database.properties.");
            }
            config.load(input);
        } catch (IOException ex) {
            throw new SQLException("Khong doc duoc cau hinh database.", ex);
        }

        String url = getSetting("CLINIC_DB_URL", config, "db.url");
        String user = getSetting("CLINIC_DB_USER", config, "db.user");
        String password = getSetting("CLINIC_DB_PASSWORD", config, "db.password");
        if (url.isBlank() || user.isBlank()) {
            throw new SQLException("Can cau hinh db.url va db.user.");
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Thieu thu vien MySQL Connector/J trong Libraries.", ex);
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String getSetting(String environmentName, Properties config, String key) {
        String value = System.getenv(environmentName);
        return value != null ? value : config.getProperty(key, "");
    }
}
