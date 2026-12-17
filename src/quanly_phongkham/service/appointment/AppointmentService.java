package quanly_phongkham.service.appointment;

import java.sql.*;
import java.time.*;
import java.util.*;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.common.security.Access;
import quanly_phongkham.dao.account.AccountDao;
import quanly_phongkham.dao.appointment.AppointmentDao;
import quanly_phongkham.dao.schedule.ScheduleDao;
import quanly_phongkham.dao.invoice.InvoiceDao;
import quanly_phongkham.model.account.*;
import quanly_phongkham.model.appointment.*;
import quanly_phongkham.model.schedule.TimeSlot;
import quanly_phongkham.model.invoice.Invoice;

public class AppointmentService {
    private final AppointmentDao dao=new AppointmentDao();
    private final ScheduleDao schedules=new ScheduleDao();
    private final AccountDao accounts=new AccountDao();
    private final InvoiceDao invoices=new InvoiceDao();
    public List<Appointment> search(String keyword,LocalDate date,String doctor,AppointmentStatus status) throws SQLException,ValidationException {
        return Jdbc.read(c->{Access.require(c,Role.ADMIN);return dao.search(c,keyword,date,doctor,status,null);});
    }
    public List<Appointment> mine() throws SQLException,ValidationException {
        return Jdbc.read(c->{Account a=Access.require(c,Role.CUSTOMER);return dao.search(c,"",null,"",null,a.accountId());});
    }
    public List<Appointment> history(long accountId) throws SQLException,ValidationException {
        return Jdbc.read(c->{
            Account current=Access.authenticated(c);
            if(current.role()!=Role.ADMIN && current.accountId()!=accountId) throw new SecurityException("Không được xem lịch sử của người khác.");
            return dao.search(c,"",null,"",null,accountId);
        });
    }
    public Appointment find(long id) throws SQLException,ValidationException {
        return Jdbc.read(c->{Account current=Access.authenticated(c);Appointment a=required(c,id);checkOwner(current,a);return a;});
    }
    private void checkOwner(Account current,Appointment a) {
        if(current.role()!=Role.ADMIN && a.accountId()!=current.accountId()) throw new SecurityException("Lịch khám không thuộc tài khoản của bạn.");
    }
    private Appointment required(Connection c,long id) throws SQLException,ValidationException {
        Appointment a=dao.find(c,id);
        if(a==null) throw new ValidationException("appointment","Lịch khám không tồn tại.");
        return a;
    }
    /** Thứ tự khóa nhất quán: tài khoản khách hàng → bác sĩ → khung giờ. */
    public Appointment lock(Connection c,long id) throws SQLException,ValidationException {
        Account caller=Access.authenticated(c);
        Appointment before=required(c,id);
        checkOwner(caller,before);
        Account owner=accounts.findById(c,before.accountId(),true);
        if(caller.role()==Role.CUSTOMER && (owner==null || !owner.active() || owner.role()!=Role.CUSTOMER)) {
            throw new SecurityException("Tài khoản khách hàng không còn hoạt động.");
        }
        schedules.lockDoctor(c,before.doctorId());
        schedules.slot(c,before.slotId(),true);
        return required(c,id);
    }
    public long book(long slotId,String reason) throws SQLException,ValidationException {
        String note=note(reason);
        try {
            return Jdbc.transaction(c->{
                Account current=Access.require(c,Role.CUSTOMER);
                Account stored=accounts.findById(c,current.accountId(),true);
                if(stored==null || !stored.active() || stored.role()!=Role.CUSTOMER) throw new SecurityException("Tài khoản đã bị khóa hoặc thay đổi quyền.");
                TimeSlot before=schedules.slot(c,slotId,false);
                if(before==null) throw new ValidationException("slot","Khung giờ không tồn tại.");
                schedules.lockDoctor(c,before.doctorId());
                TimeSlot slot=schedules.slot(c,slotId,true);
                validateSlot(c,slot,0);
                if(dao.customerOverlap(c,current.accountId(),slot,0)) throw new ValidationException("slot","Bạn đã có lịch khám bị trùng giờ.");
                return dao.insert(c,current.accountId(),slotId,note);
            });
        } catch (SQLException ex) {
            if(ex.getErrorCode()==1062) throw new ValidationException("slot","Khung giờ vừa được người khác đặt. Hãy tải lại.");
            throw ex;
        }
    }
    private void validateSlot(Connection c,TimeSlot slot,long appointment) throws SQLException,ValidationException {
        if(slot==null || !slot.available() || !slot.accepting()) throw new ValidationException("slot","Bác sĩ hoặc lịch làm việc không nhận đặt khám.");
        if(!slot.start().isAfter(LocalDateTime.now())) throw new ValidationException("slot","Ngày giờ khám đã ở trong quá khứ.");
        if(schedules.reserved(c,slot.id(),appointment)) throw new ValidationException("slot","Khung giờ đã được giữ chỗ.");
    }
    public void changeStatus(long id,AppointmentStatus next,Long fee,String rejection) throws SQLException,ValidationException {
        if(next==null) throw new ValidationException("status","Hãy chọn trạng thái khám.");
        String explanation=note(rejection);
        Jdbc.transaction(c->{
            Access.require(c,Role.ADMIN);
            Appointment a=lock(c,id);
            if(!a.status().canChangeTo(next)) throw new ValidationException("status","Không được chuyển từ "+a.status()+" sang "+next+".");
            if(next==AppointmentStatus.CONFIRMED) {
                Account customer=accounts.findById(c,a.accountId(),false);
                if(customer==null || !customer.active()) throw new ValidationException("account","Tài khoản khách hàng đã bị khóa.");
                TimeSlot slot=schedules.slot(c,a.slotId(),false);validateSlot(c,slot,a.id());
                if(dao.customerOverlap(c,a.accountId(),slot,a.id())) throw new ValidationException("slot","Khách hàng có lịch khác bị trùng giờ.");
            }
            Long storedFee=a.fee();
            if(next==AppointmentStatus.IN_PROGRESS) {
                if(a.patientId()==null) throw new ValidationException("profile","Cần hoàn thiện hoặc liên kết hồ sơ bệnh nhân trước khi bắt đầu khám.");
                if(fee==null || fee<0) throw new ValidationException("fee","Chi phí khám phải là số nguyên VND không âm.");
                storedFee=fee;
            }
            if(next==AppointmentStatus.REJECTED && explanation.isBlank()) throw new ValidationException("reason","Hãy nhập lý do từ chối lịch.");
            if(next==AppointmentStatus.NO_SHOW && LocalDateTime.now().isBefore(a.end())) throw new ValidationException("status","Chỉ ghi nhận không đến sau khi hết giờ khám.");
            dao.updateStatus(c,id,next,storedFee,explanation);return null;
        });
    }
    public void cancel(long id) throws SQLException,ValidationException {
        Jdbc.transaction(c->{
            Account current=Access.require(c,Role.CUSTOMER);Appointment a=lock(c,id);checkOwner(current,a);
            if((a.status()!=AppointmentStatus.PENDING && a.status()!=AppointmentStatus.CONFIRMED) || !a.start().isAfter(LocalDateTime.now())) {
                throw new ValidationException("status","Chỉ hủy lịch đang chờ/đã duyệt trước giờ khám.");
            }
            dao.updateStatus(c,id,AppointmentStatus.CANCELLED,a.fee(),"");return null;
        });
    }
    public Invoice createInvoice(long id) throws SQLException,ValidationException {
        return Jdbc.transaction(c->{
            Access.require(c,Role.ADMIN);Appointment a=lock(c,id);requireInvoiceState(a);
            Invoice existing=invoices.forAppointment(c,id);
            if(existing!=null) return existing;
            if(a.patientId()==null || a.fee()==null) throw new ValidationException("invoice","Cần có hồ sơ liên kết và phí khám trước khi lập hóa đơn.");
            String invoiceId="HD"+UUID.randomUUID().toString().replace("-","").substring(0,18).toUpperCase(Locale.ROOT);
            invoices.createForAppointment(c,invoiceId,a);
            return invoices.forAppointment(c,id);
        });
    }
    public Invoice invoice(long id) throws SQLException,ValidationException {
        return Jdbc.read(c->{Access.require(c,Role.ADMIN);Appointment a=required(c,id);requireInvoiceState(a);
            Invoice invoice=invoices.forAppointment(c,id);
            if(invoice==null) throw new ValidationException("invoice","Chưa lập hóa đơn cho lần khám này.");
            return invoice;
        });
    }
    public void transferInvoice(long id) throws SQLException,ValidationException {
        Jdbc.transaction(c->{
            Account admin=Access.require(c,Role.ADMIN);Appointment a=lock(c,id);requireInvoiceState(a);
            Invoice invoice=invoices.forAppointment(c,id);
            if(invoice==null || a.patientId()==null || !a.patientId().equals(invoice.patientId()) || !a.doctorId().equals(invoice.doctorId())) {
                throw new ValidationException("invoice","Hóa đơn chưa tồn tại hoặc không khớp lần khám/hồ sơ đã liên kết.");
            }
            invoices.transfer(c,invoice.invoiceId(),admin.accountId());return null;
        });
    }
    private void requireInvoiceState(Appointment a) throws ValidationException {
        if(a.status()!=AppointmentStatus.IN_PROGRESS && a.status()!=AppointmentStatus.COMPLETED) {
            throw new ValidationException("invoice","Chỉ xem/lập/chuyển hóa đơn khi đang khám hoặc đã khám xong.");
        }
    }
    private String note(String text) throws ValidationException {
        if(text==null) return "";
        if(text.length()>1000) throw new ValidationException("reason","Nội dung tối đa 1000 ký tự.");
        return text.trim();
    }
}
