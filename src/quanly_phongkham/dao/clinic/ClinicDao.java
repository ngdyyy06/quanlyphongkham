package quanly_phongkham.dao.clinic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.model.clinic.ClinicInfo;

public class ClinicDao {
    public ClinicInfo getClinic() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT ma_phong_kham,ten_phong_kham FROM phong_kham WHERE ma_phong_kham=1");
             ResultSet rows = statement.executeQuery()) {

            // nếu hàng tiếp theo (sau hàng tên thuộc tính) không có nội dung thì báo lỗi
            if (!rows.next()) {
                throw new SQLException("Chưa cấu hình phòng khám trong database.");
            }
            return new ClinicInfo(rows.getInt("ma_phong_kham"), rows.getString("ten_phong_kham"));
        }
    }
}
