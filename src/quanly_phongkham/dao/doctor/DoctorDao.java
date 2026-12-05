package quanly_phongkham.dao.doctor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.model.doctor.Doctor;
import quanly_phongkham.model.doctor.DoctorOption;

public class DoctorDao {
    private static final String SELECT = "SELECT ma_bac_si,ho_ten,ngay_sinh,gioi_tinh,"
            + "so_dien_thoai,email,ma_phong_kham,nhan_dat_kham,dang_truc,so_sao FROM bac_si ";

    public List<Doctor> searchDoctors(String keyword) throws SQLException {
        String escaped = keyword.replace("=", "==").replace("%", "=%").replace("_", "=_");
        String sql = SELECT + "WHERE ma_bac_si LIKE ? ESCAPE '=' OR ho_ten LIKE ? ESCAPE '=' ORDER BY ma_bac_si";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + escaped + "%");
            statement.setString(2, "%" + escaped + "%");
            try (ResultSet rows = statement.executeQuery()) {
                List<Doctor> doctors = new ArrayList<>();
                while (rows.next()) doctors.add(mapDoctor(rows));
                return doctors;
            }
        }
    }

    public Doctor findDoctorById(String doctorId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE ma_bac_si=?")) {
            statement.setString(1, doctorId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? mapDoctor(rows) : null;
            }
        }
    }

    public List<DoctorOption> getAvailableDoctors(String currentDoctorId) throws SQLException {
        String sql = "SELECT ma_bac_si,ho_ten,nhan_dat_kham FROM bac_si "
                + "WHERE nhan_dat_kham=1 OR ma_bac_si=? ORDER BY ho_ten,ma_bac_si";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, currentDoctorId);
            try (ResultSet rows = statement.executeQuery()) {
                List<DoctorOption> doctors = new ArrayList<>();
                while (rows.next()) {
                    doctors.add(new DoctorOption(rows.getString("ma_bac_si"),
                            rows.getString("ho_ten"), rows.getBoolean("nhan_dat_kham")));
                }
                return doctors;
            }
        }
    }

    public void insertDoctor(Doctor doctor) throws SQLException {
        String sql = "INSERT INTO bac_si (ho_ten,ngay_sinh,gioi_tinh,so_dien_thoai,email,"
                + "ma_phong_kham,nhan_dat_kham,dang_truc,ma_bac_si) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindDoctor(statement, doctor);
            if (statement.executeUpdate() != 1) throw new SQLException("Không ghi được thông tin bác sĩ.");
        }
    }

    /** General edits preserve the existing rating, including concurrent rating changes. */
    public boolean updateDoctor(Doctor doctor) throws SQLException {
        String sql = "UPDATE bac_si SET ho_ten=?,ngay_sinh=?,gioi_tinh=?,so_dien_thoai=?,email=?,"
                + "ma_phong_kham=?,nhan_dat_kham=?,dang_truc=? WHERE ma_bac_si=?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindDoctor(statement, doctor);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean updateAppointmentStatus(String doctorId, boolean acceptsAppointments) throws SQLException {
        return updateValue("UPDATE bac_si SET nhan_dat_kham=? WHERE ma_bac_si=?", doctorId, acceptsAppointments);
    }

    public boolean updateOnDutyStatus(String doctorId, boolean onDuty) throws SQLException {
        return updateValue("UPDATE bac_si SET dang_truc=? WHERE ma_bac_si=?", doctorId, onDuty);
    }

    public boolean updateDoctorRating(String doctorId, Integer rating) throws SQLException {
        return updateValue("UPDATE bac_si SET so_sao=? WHERE ma_bac_si=?", doctorId, rating);
    }

    public long countAvailableDoctors() throws SQLException {
        return countDoctors("SELECT COUNT(*) FROM bac_si WHERE nhan_dat_kham=1");
    }

    public long countOnDutyDoctors() throws SQLException {
        return countDoctors("SELECT COUNT(*) FROM bac_si WHERE dang_truc=1");
    }

    public boolean hasClinicalRecords(String doctorId) throws SQLException {
        String sql = "SELECT EXISTS(SELECT 1 FROM benh_nhan WHERE ma_bac_si=?) "
                + "OR EXISTS(SELECT 1 FROM hoa_don WHERE ma_bac_si=?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, doctorId);
            statement.setString(2, doctorId);
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return rows.getBoolean(1);
            }
        }
    }

    public boolean deleteUnreferencedDoctor(String doctorId) throws SQLException {
        String sql = "DELETE FROM bac_si WHERE ma_bac_si=? "
                + "AND NOT EXISTS(SELECT 1 FROM benh_nhan WHERE ma_bac_si=?) "
                + "AND NOT EXISTS(SELECT 1 FROM hoa_don WHERE ma_bac_si=?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) statement.setString(i, doctorId);
            return statement.executeUpdate() == 1;
        }
    }

    private boolean updateValue(String sql, String doctorId, Object value) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (value == null) statement.setNull(1, java.sql.Types.TINYINT);
            else if (value instanceof Boolean flag) statement.setBoolean(1, flag);
            else statement.setInt(1, (Integer) value);
            statement.setString(2, doctorId);
            return statement.executeUpdate() == 1;
        }
    }

    private long countDoctors(String sql) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            rows.next();
            return rows.getLong(1);
        }
    }

    private void bindDoctor(PreparedStatement statement, Doctor doctor) throws SQLException {
        statement.setString(1, doctor.fullName());
        statement.setDate(2, doctor.dateOfBirth() == null ? null : Date.valueOf(doctor.dateOfBirth()));
        statement.setString(3, doctor.gender());
        statement.setString(4, doctor.phoneNumber());
        statement.setString(5, doctor.email());
        statement.setInt(6, doctor.clinicId());
        statement.setBoolean(7, doctor.acceptsAppointments());
        statement.setBoolean(8, doctor.onDuty());
        statement.setString(9, doctor.doctorId());
    }

    private Doctor mapDoctor(ResultSet rows) throws SQLException {
        Date birthDate = rows.getDate("ngay_sinh");
        int ratingValue = rows.getInt("so_sao");
        Integer rating = rows.wasNull() ? null : ratingValue;
        return new Doctor(rows.getString("ma_bac_si"), rows.getString("ho_ten"),
                birthDate == null ? null : birthDate.toLocalDate(), rows.getString("gioi_tinh"),
                rows.getString("so_dien_thoai"), rows.getString("email"), rows.getInt("ma_phong_kham"),
                rows.getBoolean("nhan_dat_kham"), rows.getBoolean("dang_truc"), rating);
    }
}
