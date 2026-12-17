package quanly_phongkham.service.schedule;

import java.sql.*;
import java.time.*;
import java.util.List;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.common.security.Access;
import quanly_phongkham.dao.schedule.ScheduleDao;
import quanly_phongkham.model.account.Role;
import quanly_phongkham.model.schedule.*;

public class ScheduleService {
    private final ScheduleDao dao=new ScheduleDao();
    public List<WorkSchedule> list(String doctor,LocalDate date) throws SQLException,ValidationException {
        return Jdbc.read(c->{Access.require(c,Role.ADMIN);return dao.list(c,doctor,date);});
    }
    public List<TimeSlot> freeSlots(String doctor,LocalDate date) throws SQLException,ValidationException {
        if(date==null) throw new ValidationException("date","Hãy chọn ngày khám.");
        return Jdbc.read(c->{Access.authenticated(c);return dao.freeSlots(c,doctor,date);});
    }
    public List<SlotReservation> slots(long schedule) throws SQLException,ValidationException {
        return Jdbc.read(c->{Access.require(c,Role.ADMIN);return dao.allSlots(c,schedule);});
    }
    public long save(long id,String doctor,LocalDate date,LocalTime start,LocalTime end,int minutes,boolean active) throws SQLException,ValidationException {
        if(doctor==null || doctor.isBlank()) throw new ValidationException("doctor","Hãy chọn bác sĩ.");
        if(date==null || date.isBefore(LocalDate.now()) || date.getYear()>9999) throw new ValidationException("date","Ngày làm việc không được trong quá khứ.");
        if(start==null || end==null || !start.isBefore(end) || start.getSecond()!=0 || end.getSecond()!=0 || minutes<5 || minutes>240
                || Duration.between(start,end).toMinutes()%minutes!=0) {
            throw new ValidationException("time","Giờ bắt đầu/kết thúc phải hợp lệ; ca phải chia hết cho thời lượng 5–240 phút.");
        }
        return Jdbc.transaction(c->{
            Access.require(c,Role.ADMIN);
            if(dao.lockDoctor(c,doctor)==null) throw new ValidationException("doctor","Bác sĩ không tồn tại.");
            if(id!=0) {
                WorkSchedule old=dao.find(c,id);
                if(old==null || !old.doctorId().equalsIgnoreCase(doctor)) throw new ValidationException("schedule","Không được đổi bác sĩ của lịch làm việc.");
                if(dao.hasAppointments(c,id)) throw new ValidationException("schedule","Ca đã có lịch hẹn, không được sửa các khung giờ. Hãy xử lý lịch hẹn liên quan.");
            }
            if(dao.overlaps(c,doctor,date,start,end,id)) throw new ValidationException("schedule","Ca làm việc bị chồng chéo với lịch của bác sĩ.");
            long schedule=id;
            if(id==0) schedule=dao.insert(c,doctor,date,start,end,minutes,active);
            else {dao.clearSlots(c,id);dao.update(c,id,date,start,end,minutes,active);}
            for(LocalTime time=start;time.isBefore(end);time=time.plusMinutes(minutes)) {
                dao.addSlot(c,schedule,LocalDateTime.of(date,time),LocalDateTime.of(date,time.plusMinutes(minutes)));
            }
            return schedule;
        });
    }
    public void delete(long id) throws SQLException,ValidationException {
        Jdbc.transaction(c->{
            Access.require(c,Role.ADMIN);
            WorkSchedule old=dao.find(c,id);
            if(old==null) throw new ValidationException("schedule","Lịch làm việc không tồn tại.");
            dao.lockDoctor(c,old.doctorId());
            if(dao.hasAppointments(c,id)) throw new ValidationException("schedule","Không xóa ca đã có lịch hẹn hoặc lịch sử khám.");
            dao.clearSlots(c,id);dao.delete(c,id);return null;
        });
    }
}
