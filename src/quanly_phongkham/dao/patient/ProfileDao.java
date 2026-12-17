package quanly_phongkham.dao.patient;

import java.sql.*;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.model.patient.PatientProfile;

public class ProfileDao {
    public PatientProfile find(Connection c,String id,boolean lock) throws SQLException {
        String sql="SELECT * FROM benh_nhan WHERE ma_benh_nhan=?";
        if (lock) sql+=" FOR UPDATE";
        return Jdbc.one(c,sql,r->new PatientProfile(r.getString("ma_benh_nhan"),r.getString("ho_ten"),
                r.getDate("ngay_sinh").toLocalDate(),r.getString("gioi_tinh"),r.getString("so_dien_thoai"),
                r.getString("email"),r.getString("dia_chi"),r.getString("ma_bac_si"),
                r.getObject("ngay_kham",java.time.LocalDate.class),(Long)r.getObject("phi_kham")),id);
    }
    public void insert(Connection c,PatientProfile p) throws SQLException {
        Jdbc.update(c,"INSERT INTO benh_nhan(ma_benh_nhan,ho_ten,ngay_sinh,gioi_tinh,so_dien_thoai,email,dia_chi) VALUES (?,?,?,?,?,?,?)",
                p.patientId(),p.fullName(),p.birthDate(),p.gender(),p.phone(),p.email(),p.address());
    }
    public void update(Connection c,PatientProfile p) throws SQLException {
        Jdbc.update(c,"UPDATE benh_nhan SET ho_ten=?,ngay_sinh=?,gioi_tinh=?,so_dien_thoai=?,email=?,dia_chi=? WHERE ma_benh_nhan=?",
                p.fullName(),p.birthDate(),p.gender(),p.phone(),p.email(),p.address(),p.patientId());
    }
    public boolean hasOwner(Connection c,String id) throws SQLException {
        return Jdbc.one(c,"SELECT EXISTS(SELECT 1 FROM tai_khoan WHERE ma_benh_nhan=?)",r->r.getBoolean(1),id);
    }
}
