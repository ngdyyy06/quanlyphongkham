package quanly_phongkham.dao.appointment;

import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.model.appointment.*;
import quanly_phongkham.model.schedule.TimeSlot;

public class AppointmentDao {
    private static final String SELECT="SELECT h.*,t.ma_benh_nhan,t.email,t.so_dien_thoai,b.ho_ten AS ten_benh_nhan,"
            +"k.ma_lich,k.bat_dau,k.ket_thuc,l.ma_bac_si,bs.ho_ten AS ten_bac_si,hd.ma_hoa_don,hd.da_chuyen,d.so_sao "
            +"FROM lich_hen h JOIN tai_khoan t ON t.ma_tai_khoan=h.ma_tai_khoan "
            +"LEFT JOIN benh_nhan b ON b.ma_benh_nhan=t.ma_benh_nhan JOIN khung_gio_kham k ON k.ma_khung=h.ma_khung "
            +"JOIN lich_lam_viec l ON l.ma_lich=k.ma_lich JOIN bac_si bs ON bs.ma_bac_si=l.ma_bac_si "
            +"LEFT JOIN hoa_don hd ON hd.ma_lich_hen=h.ma_lich_hen LEFT JOIN danh_gia d ON d.ma_lich_hen=h.ma_lich_hen ";
    private Appointment map(ResultSet r) throws SQLException {
        Number stars=(Number)r.getObject("so_sao");
        Integer value=null;if(stars!=null) value=stars.intValue();
        return new Appointment(r.getLong("ma_lich_hen"),r.getLong("ma_tai_khoan"),r.getString("ma_benh_nhan"),r.getString("ten_benh_nhan"),
                r.getString("email"),r.getString("so_dien_thoai"),r.getLong("ma_khung"),r.getLong("ma_lich"),r.getString("ma_bac_si"),r.getString("ten_bac_si"),
                r.getTimestamp("bat_dau").toLocalDateTime(),r.getTimestamp("ket_thuc").toLocalDateTime(),AppointmentStatus.valueOf(r.getString("trang_thai")),
                r.getString("ly_do"),r.getString("ly_do_tu_choi"),(Long)r.getObject("phi_kham"),r.getString("ma_hoa_don"),r.getBoolean("da_chuyen"),value);
    }
    public Appointment find(Connection c,long id) throws SQLException {return Jdbc.one(c,SELECT+"WHERE h.ma_lich_hen=?",this::map,id);}
    public List<Appointment> search(Connection c,String keyword,LocalDate date,String doctor,AppointmentStatus status,Long owner) throws SQLException {
        String state=null;if(status!=null) state=status.name();
        String pattern=Jdbc.like(keyword);
        return Jdbc.list(c,SELECT+"WHERE (? IS NULL OR h.ma_tai_khoan=?) AND (? IS NULL OR DATE(k.bat_dau)=?) "
                +"AND (?='' OR l.ma_bac_si=?) AND (? IS NULL OR h.trang_thai=?) "
                +"AND (CAST(h.ma_lich_hen AS CHAR) LIKE ? ESCAPE '=' OR t.email LIKE ? ESCAPE '=' OR t.so_dien_thoai LIKE ? ESCAPE '=' "
                +"OR b.ho_ten LIKE ? ESCAPE '=' OR bs.ho_ten LIKE ? ESCAPE '=') ORDER BY k.bat_dau DESC,h.ma_lich_hen DESC",
                this::map,owner,owner,date,date,doctor,doctor,state,state,pattern,pattern,pattern,pattern,pattern);
    }
    public long insert(Connection c,long account,long slot,String reason) throws SQLException {
        return Jdbc.insert(c,"INSERT INTO lich_hen(ma_tai_khoan,ma_khung,ly_do) VALUES (?,?,?)",account,slot,reason);
    }
    public boolean customerOverlap(Connection c,long account,TimeSlot slot,long except) throws SQLException {
        return Jdbc.one(c,"SELECT EXISTS(SELECT 1 FROM lich_hen h JOIN khung_gio_kham k ON k.ma_khung=h.ma_khung "
                +"WHERE h.ma_tai_khoan=? AND h.khung_giu_cho IS NOT NULL AND k.bat_dau<? AND k.ket_thuc>? AND h.ma_lich_hen<>?)",
                r->r.getBoolean(1),account,slot.end(),slot.start(),except);
    }
    public void updateStatus(Connection c,long id,AppointmentStatus status,Long fee,String reason) throws SQLException {
        Jdbc.update(c,"UPDATE lich_hen SET trang_thai=?,phi_kham=?,ly_do_tu_choi=? WHERE ma_lich_hen=?",status.name(),fee,reason,id);
    }
}
