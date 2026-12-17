package quanly_phongkham.dao.schedule;

import java.sql.*;
import java.time.*;
import java.util.List;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.model.schedule.*;

public class ScheduleDao {
    public Boolean lockDoctor(Connection c,String doctorId) throws SQLException {
        return Jdbc.one(c,"SELECT nhan_dat_kham FROM bac_si WHERE ma_bac_si=? FOR UPDATE",r->r.getBoolean(1),doctorId);
    }
    public List<WorkSchedule> list(Connection c,String doctorId,LocalDate date) throws SQLException {
        return Jdbc.list(c,"SELECT l.*,b.ho_ten FROM lich_lam_viec l JOIN bac_si b ON b.ma_bac_si=l.ma_bac_si "
                + "WHERE (?='' OR l.ma_bac_si=?) AND (? IS NULL OR l.ngay_lam=?) ORDER BY l.ngay_lam,l.gio_bat_dau",
                this::map,doctorId,doctorId,date,date);
    }
    public WorkSchedule find(Connection c,long id) throws SQLException {
        return Jdbc.one(c,"SELECT l.*,b.ho_ten FROM lich_lam_viec l JOIN bac_si b ON b.ma_bac_si=l.ma_bac_si WHERE l.ma_lich=?",this::map,id);
    }
    private WorkSchedule map(ResultSet r) throws SQLException {
        return new WorkSchedule(r.getLong("ma_lich"),r.getString("ma_bac_si"),r.getString("ho_ten"),
                r.getDate("ngay_lam").toLocalDate(),r.getTime("gio_bat_dau").toLocalTime(),r.getTime("gio_ket_thuc").toLocalTime(),r.getInt("phut_moi_luot"),r.getBoolean("kha_dung"));
    }
    public boolean overlaps(Connection c,String doctor,LocalDate date,LocalTime start,LocalTime end,long except) throws SQLException {
        return Jdbc.one(c,"SELECT EXISTS(SELECT 1 FROM lich_lam_viec WHERE ma_bac_si=? AND ngay_lam=? AND gio_bat_dau<? AND gio_ket_thuc>? AND ma_lich<>?)",
                r->r.getBoolean(1),doctor,date,end,start,except);
    }
    public boolean hasAppointments(Connection c,long schedule) throws SQLException {
        return Jdbc.one(c,"SELECT EXISTS(SELECT 1 FROM lich_hen h JOIN khung_gio_kham k ON k.ma_khung=h.ma_khung WHERE k.ma_lich=?)",r->r.getBoolean(1),schedule);
    }
    public long insert(Connection c,String doctor,LocalDate date,LocalTime start,LocalTime end,int minutes,boolean active) throws SQLException {
        return Jdbc.insert(c,"INSERT INTO lich_lam_viec(ma_bac_si,ngay_lam,gio_bat_dau,gio_ket_thuc,phut_moi_luot,kha_dung) VALUES (?,?,?,?,?,?)",doctor,date,start,end,minutes,active);
    }
    public void update(Connection c,long id,LocalDate date,LocalTime start,LocalTime end,int minutes,boolean active) throws SQLException {
        Jdbc.update(c,"UPDATE lich_lam_viec SET ngay_lam=?,gio_bat_dau=?,gio_ket_thuc=?,phut_moi_luot=?,kha_dung=? WHERE ma_lich=?",date,start,end,minutes,active,id);
    }
    public void clearSlots(Connection c,long schedule) throws SQLException {Jdbc.update(c,"DELETE FROM khung_gio_kham WHERE ma_lich=?",schedule);}
    public void delete(Connection c,long schedule) throws SQLException {Jdbc.update(c,"DELETE FROM lich_lam_viec WHERE ma_lich=?",schedule);}
    public void addSlot(Connection c,long schedule,LocalDateTime start,LocalDateTime end) throws SQLException {
        Jdbc.update(c,"INSERT INTO khung_gio_kham(ma_lich,bat_dau,ket_thuc) VALUES (?,?,?)",schedule,start,end);
    }
    private static final String SLOT_SELECT="SELECT k.*,l.ma_bac_si,l.kha_dung,b.nhan_dat_kham FROM khung_gio_kham k "
            + "JOIN lich_lam_viec l ON l.ma_lich=k.ma_lich JOIN bac_si b ON b.ma_bac_si=l.ma_bac_si ";
    private TimeSlot mapSlot(ResultSet r) throws SQLException {
        return new TimeSlot(r.getLong("ma_khung"),r.getLong("ma_lich"),r.getString("ma_bac_si"),
                r.getTimestamp("bat_dau").toLocalDateTime(),r.getTimestamp("ket_thuc").toLocalDateTime(),r.getBoolean("kha_dung"),r.getBoolean("nhan_dat_kham"));
    }
    public TimeSlot slot(Connection c,long id,boolean lock) throws SQLException {
        String sql=SLOT_SELECT+"WHERE k.ma_khung=?";
        if(lock) sql+=" FOR UPDATE";
        return Jdbc.one(c,sql,this::mapSlot,id);
    }
    public List<TimeSlot> freeSlots(Connection c,String doctor,LocalDate date) throws SQLException {
        return Jdbc.list(c,SLOT_SELECT+"WHERE l.ma_bac_si=? AND l.ngay_lam=? AND l.kha_dung=TRUE AND b.nhan_dat_kham=1 "
                +"AND k.bat_dau>? AND NOT EXISTS(SELECT 1 FROM lich_hen h WHERE h.khung_giu_cho=k.ma_khung) ORDER BY k.bat_dau",
                this::mapSlot,doctor,date,LocalDateTime.now());
    }
    public List<SlotReservation> allSlots(Connection c,long schedule) throws SQLException {
        return Jdbc.list(c,"SELECT k.*,l.ma_bac_si,l.kha_dung,b.nhan_dat_kham,h.ma_lich_hen,h.trang_thai FROM khung_gio_kham k "
                +"JOIN lich_lam_viec l ON l.ma_lich=k.ma_lich JOIN bac_si b ON b.ma_bac_si=l.ma_bac_si "
                +"LEFT JOIN lich_hen h ON h.khung_giu_cho=k.ma_khung WHERE k.ma_lich=? ORDER BY k.bat_dau",
                r->{String status=r.getString("trang_thai");quanly_phongkham.model.appointment.AppointmentStatus state=null;
                    if(status!=null) state=quanly_phongkham.model.appointment.AppointmentStatus.valueOf(status);
                    return new SlotReservation(mapSlot(r),(Long)r.getObject("ma_lich_hen"),state);},schedule);
    }
    public boolean reserved(Connection c,long slot,long exceptAppointment) throws SQLException {
        return Jdbc.one(c,"SELECT EXISTS(SELECT 1 FROM lich_hen WHERE khung_giu_cho=? AND ma_lich_hen<>?)",r->r.getBoolean(1),slot,exceptAppointment);
    }
}
