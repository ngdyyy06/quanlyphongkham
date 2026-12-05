package quanly_phongkham.dao.patient;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.model.patient.Patient;

public class PatientDao {
    private static final String SELECT = "SELECT bn.*, bs.ho_ten AS ten_bac_si, "
            + "pk.ten_phong_kham, (hd.ma_hoa_don IS NOT NULL) AS da_co_hoa_don "
            + "FROM benh_nhan bn LEFT JOIN bac_si bs ON bs.ma_bac_si=bn.ma_bac_si "
            + "JOIN phong_kham pk ON pk.ma_phong_kham=bn.ma_phong_kham "
            + "LEFT JOIN hoa_don hd ON hd.ma_benh_nhan=bn.ma_benh_nhan ";

    public List<Patient> searchPatients(String keyword) throws SQLException {
        String escaped = keyword.replace("=", "==").replace("%", "=%").replace("_", "=_");
        String sql = SELECT + "WHERE bn.ma_benh_nhan LIKE ? ESCAPE '=' "
                + "OR bn.ho_ten LIKE ? ESCAPE '=' ORDER BY bn.ma_benh_nhan";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, "%" + escaped + "%");
            s.setString(2, "%" + escaped + "%");
            try (ResultSet r = s.executeQuery()) {
                List<Patient> result = new ArrayList<>();
                while (r.next()) {
                    result.add(mapPatient(r));
                }
                return result;
            }
        }
    }

    public Patient findPatientById(String patientId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement s = c.prepareStatement(SELECT + "WHERE bn.ma_benh_nhan=?")) {
            s.setString(1, patientId);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? mapPatient(r) : null;
            }
        }
    }

    public void insertPatient(Patient b) throws SQLException {
        String sql = "INSERT INTO benh_nhan (ho_ten,ngay_sinh,gioi_tinh,so_dien_thoai,"
                + "email,dia_chi,ma_phong_kham,ma_bac_si,ngay_kham,phi_kham,ma_benh_nhan) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            bindPatient(s, b);
            if (s.executeUpdate() != 1) {
                throw new SQLException("Không ghi được hồ sơ bệnh nhân.");
            }
        }
    }

    public boolean updatePatient(Patient b) throws SQLException {
        String sql = "UPDATE benh_nhan SET ho_ten=?,ngay_sinh=?,gioi_tinh=?,so_dien_thoai=?,"
                + "email=?,dia_chi=?,ma_phong_kham=?,ma_bac_si=?,ngay_kham=?,phi_kham=? "
                + "WHERE ma_benh_nhan=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            bindPatient(s, b);
            return s.executeUpdate() == 1;
        }
    }

    /** Dieu kien deletePatient nam ngay trong SQL de tranh deletePatient nham khi du lieu vua thay doi. */
    public boolean deleteUnexaminedPatient(String patientId) throws SQLException {
        String sql = "DELETE FROM benh_nhan WHERE ma_benh_nhan=? AND ngay_kham IS NULL "
                + "AND NOT EXISTS (SELECT 1 FROM hoa_don WHERE ma_benh_nhan=?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, patientId);
            s.setString(2, patientId);
            return s.executeUpdate() == 1;
        }
    }

    private void bindPatient(PreparedStatement s, Patient b) throws SQLException {
        s.setString(1, b.fullName());
        s.setDate(2, Date.valueOf(b.dateOfBirth()));
        s.setString(3, b.gender());
        s.setString(4, b.phoneNumber());
        s.setString(5, b.email());
        s.setString(6, b.address());
        s.setInt(7, b.clinicId());
        s.setString(8, b.doctorId());
        s.setDate(9, b.visitDate() == null ? null : Date.valueOf(b.visitDate()));
        if (b.examinationFee() == null) {
            s.setNull(10, Types.BIGINT);
        } else {
            s.setLong(10, b.examinationFee());
        }
        s.setString(11, b.patientId());
    }

    private Patient mapPatient(ResultSet r) throws SQLException {
        long fee = r.getLong("phi_kham");
        Long nullableFee = r.wasNull() ? null : fee;
        return new Patient(r.getString("ma_benh_nhan"), r.getString("ho_ten"),
                readDate(r, "ngay_sinh"), r.getString("gioi_tinh"), r.getString("so_dien_thoai"),
                r.getString("email"), r.getString("dia_chi"), r.getInt("ma_phong_kham"),
                r.getString("ma_bac_si"), readDate(r, "ngay_kham"), nullableFee,
                r.getString("ten_bac_si"), r.getString("ten_phong_kham"), r.getBoolean("da_co_hoa_don"));
    }

    private LocalDate readDate(ResultSet r, String column) throws SQLException {
        Date value = r.getDate(column);
        return value == null ? null : value.toLocalDate();
    }
}
