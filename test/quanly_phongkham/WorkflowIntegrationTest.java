package quanly_phongkham;

import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import quanly_phongkham.common.config.*;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.common.security.PasswordHasher;
import quanly_phongkham.common.session.Session;
import quanly_phongkham.dao.account.AccountDao;
import quanly_phongkham.model.account.*;
import quanly_phongkham.model.appointment.*;
import quanly_phongkham.model.doctor.*;
import quanly_phongkham.model.invoice.Invoice;
import quanly_phongkham.model.schedule.*;
import quanly_phongkham.service.account.*;
import quanly_phongkham.service.appointment.AppointmentService;
import quanly_phongkham.service.auth.AuthService;
import quanly_phongkham.service.doctor.*;
import quanly_phongkham.service.invoice.*;
import quanly_phongkham.service.review.ReviewService;
import quanly_phongkham.service.schedule.ScheduleService;

/** Kiểm thử trên MySQL thật; không sử dụng dữ liệu người dùng làm fixture. */
public class WorkflowIntegrationTest {
    private static final char[] PASSWORD="QA Workflow only 2026!".toCharArray();
    private static final AppointmentService appointments=new AppointmentService();
    private static final ScheduleService schedules=new ScheduleService();
    private static final AccountService accounts=new AccountService();
    private static final ProfileService profiles=new ProfileService();
    private static final ReviewService reviews=new ReviewService();
    private static final CustomerInvoiceService customerInvoices=new CustomerInvoiceService();
    private static int passed;
    private static Account admin,alice,bob,eve;
    private static String prefix,doctor,doctor2,legacyPatient;

    public static void main(String[] args) throws Exception {
        if(args.length>0 && args[0].equals("race")) {child(args);return;}
        prefix="QW"+Long.toUnsignedString(System.nanoTime(),36);
        doctor=prefix+"D";doctor2=prefix+"E";legacyPatient=prefix+"P";
        long oldPatients=count("SELECT COUNT(*) FROM benh_nhan"),oldDoctors=count("SELECT COUNT(*) FROM bac_si"),oldInvoices=count("SELECT COUNT(*) FROM hoa_don");
        try {
            seedAccounts();Session.start(admin);
            DoctorService doctors=new DoctorService();
            doctors.createDoctor(new DoctorInput(doctor,"QA workflow doctor","",null,"","",true,false));
            doctors.createDoctor(new DoctorInput(doctor2,"QA workflow doctor 2","",null,"","",true,false));
            execute("UPDATE bac_si SET so_sao=5 WHERE ma_bac_si=?",doctor);
            check(doctors.findDoctorById(doctor).rating()==null,"Legacy manual star is not used as customer rating");
            check(Arrays.stream(DoctorService.class.getMethods()).noneMatch(m->m.getName().equals("updateDoctorRating")),"Administrator rating API is removed");
            LocalDate day=LocalDate.now().plusDays(2);
            long schedule=schedules.save(0,doctor,day,LocalTime.of(9,0),LocalTime.of(12,0),30,true);
            schedules.save(0,doctor2,day,LocalTime.of(9,0),LocalTime.of(12,0),30,true);
            check(schedules.freeSlots(doctor,day).size()==6,"Schedule generates configurable 30-minute slots");
            invalid(()->schedules.save(0,doctor,day,LocalTime.of(10,0),LocalTime.of(13,0),30,true),"Overlapping doctor schedules rejected");
            invalid(()->schedules.save(0,doctor,LocalDate.now().minusDays(1),LocalTime.of(9,0),LocalTime.of(10,0),30,true),"Past schedule rejected");
            invalid(()->schedules.save(0,doctor,day,LocalTime.of(14,0),LocalTime.of(14,45),30,true),"Partial last slot rejected");
            check(schedules.freeSlots(doctor,day.plusDays(1)).isEmpty(),"No slots outside working day");
            List<TimeSlot> slots=schedules.freeSlots(doctor,day);
            List<TimeSlot> second=schedules.freeSlots(doctor2,day);
            doctors.updateAppointmentStatus(doctor,false);
            Session.start(alice);
            invalid(()->appointments.book(slots.get(0).id(),""),"Doctor stopped accepting bookings");
            check(schedules.freeSlots(doctor,day).isEmpty(),"Stopped doctor has no bookable slots");
            Session.start(admin);doctors.updateAppointmentStatus(doctor,true);
            Session.start(alice);
            invalid(()->appointments.book(Long.MAX_VALUE,""),"Unknown slot cannot be booked");
            execute("UPDATE khung_gio_kham SET bat_dau=?,ket_thuc=? WHERE ma_khung=?",LocalDateTime.now().minusHours(2),LocalDateTime.now().minusHours(1),slots.get(5).id());
            invalid(()->appointments.book(slots.get(5).id(),""),"Past appointment rejected");
            execute("UPDATE khung_gio_kham SET bat_dau=?,ket_thuc=? WHERE ma_khung=?",slots.get(5).start(),slots.get(5).end(),slots.get(5).id());
            long first=appointments.book(slots.get(0).id(),"Khám định kỳ");
            check(appointments.find(first).status()==AppointmentStatus.PENDING,"New booking is PENDING");
            check(profiles.get(alice.accountId()).patientId()==null,"Booking works without full patient profile");
            check(profiles.get(alice.accountId()).email().equals(alice.email()),"Unfinished profile contains registered contacts");
            check(schedules.freeSlots(doctor,day).size()==5,"PENDING holds the slot");
            invalid(()->appointments.book(second.get(0).id(),""),"Customer overlapping appointment with another doctor rejected");
            Session.start(bob);
            invalid(()->appointments.book(slots.get(0).id(),""),"Second customer cannot take a held slot");
            denied(()->appointments.find(first),"Customer cannot inspect another customer's appointment");
            denied(()->profiles.get(alice.accountId()),"Customer cannot inspect another patient's profile");
            denied(()->accounts.search(""),"Customer cannot manage accounts");
            denied(()->profiles.save(bob.accountId(),"Fake",LocalDate.of(2000,1,1),"",""),"Customer cannot write patient profile");
            Session.start(admin);
            check(schedules.slots(schedule).stream().anyMatch(row->row.slot().id()==slots.get(0).id() && row.status()==AppointmentStatus.PENDING),"Admin slot table shows pending reservation");
            invalid(()->schedules.delete(schedule),"Cannot delete booked schedule");
            invalid(()->schedules.save(schedule,doctor,day,LocalTime.of(9,0),LocalTime.of(13,0),30,true),"Cannot change booked time slots");
            doctors.updateAppointmentStatus(doctor,false);
            invalid(()->appointments.changeStatus(first,AppointmentStatus.CONFIRMED,null,""),"Approval rechecks accepting status");
            doctors.updateAppointmentStatus(doctor,true);
            appointments.changeStatus(first,AppointmentStatus.CONFIRMED,null,"");
            check(appointments.find(first).status()==AppointmentStatus.CONFIRMED,"Administrator approves appointment");
            invalid(()->appointments.changeStatus(first,AppointmentStatus.COMPLETED,null,""),"Invalid status jump rejected");
            invalid(()->appointments.changeStatus(first,AppointmentStatus.NO_SHOW,null,""),"Early no-show rejected");
            invalid(()->appointments.changeStatus(first,AppointmentStatus.IN_PROGRESS,200000L,""),"Cannot start visit without linked profile");
            String patient=profiles.save(alice.accountId(),"QA workflow Alice",LocalDate.of(2000,2,29),"Nữ","QA address");
            check(patient.startsWith("BN") && patient.length()==20,"Patient ID follows BN rule");
            check(profiles.save(alice.accountId(),"QA updated Alice",LocalDate.of(2000,2,29),"Nữ","Updated QA address").equals(patient),"Updating profile reuses patient ID");
            accounts.update(alice.accountId(),alice.email(),"060000000001");
            check(profiles.get(alice.accountId()).phone().equals("060000000001"),"Account contact update synchronizes linked profile");
            invalid(()->accounts.delete(alice.accountId()),"Account with history must be locked instead of deleted");
            verifyStatusForm(first);
            check(appointments.find(first).status()==AppointmentStatus.IN_PROGRESS,"Visit starts with profile and fee");
            invalid(()->appointments.transferInvoice(first),"Cannot transfer missing invoice");
            invalid(()->appointments.invoice(first),"Viewing missing invoice does not create it");
            Invoice invoice=appointments.createInvoice(first);
            check(invoice.amount()==200000L && invoice.patientId().equals(patient),"Invoice snapshots exact appointment and patient");
            check(appointments.createInvoice(first).invoiceId().equals(invoice.invoiceId()),"Repeated create returns same invoice");
            appointments.invoice(first);
            check(!appointments.find(first).transferred(),"Viewing invoice never transfers it");
            invalid(()->new InvoiceService().deleteInvoice(invoice.invoiceId()),"Appointment invoice cannot be deleted through legacy module");
            Session.start(alice);
            check(customerInvoices.mine().isEmpty(),"Untransferred invoices hidden from customer list");
            invalid(()->customerInvoices.find(invoice.invoiceId()),"Guessing untransferred invoice ID does not grant access");
            invalid(()->reviews.submit(first,5,""),"Cannot review before COMPLETED");
            Session.start(admin);
            appointments.changeStatus(first,AppointmentStatus.COMPLETED,null,"");
            check(!appointments.find(first).transferred(),"Completing visit does not automatically transfer invoice");
            denied(()->reviews.submit(first,5,""),"Admin cannot submit customer review");
            appointments.transferInvoice(first);
            String transferredAt=scalar("SELECT thoi_gian_chuyen FROM hoa_don WHERE ma_hoa_don=?",invoice.invoiceId());
            appointments.transferInvoice(first);
            check(transferredAt.equals(scalar("SELECT thoi_gian_chuyen FROM hoa_don WHERE ma_hoa_don=?",invoice.invoiceId())),"Repeated transfer preserves timestamp");
            check(count("SELECT COUNT(*) FROM hoa_don WHERE ma_lich_hen=?",first)==1,"Transfer never creates a duplicate invoice");
            Session.start(alice);
            check(customerInvoices.mine().size()==1 && customerInvoices.find(invoice.invoiceId()).amount()==200000L,"Customer sees transferred own invoice");
            Path pdf=Path.of("tmp","workflow-"+prefix+".pdf");customerInvoices.export(invoice.invoiceId(),pdf);
            check(Files.size(pdf)>1000,"Customer exports transferred invoice with existing PDF exporter");
            reviews.submit(first,5,"Khám tốt");
            invalid(()->reviews.submit(first,4,""),"One review per visit enforced");
            Session.start(bob);
            invalid(()->customerInvoices.find(invoice.invoiceId()),"Other customer cannot view transferred invoice");
            denied(()->reviews.submit(first,1,""),"Cannot review another customer's completed visit");
            Session.start(admin);
            check(doctors.findDoctorById(doctor).rating().compareTo(new java.math.BigDecimal("5"))==0,"Doctor average comes from completed customer review");
            execute("INSERT INTO benh_nhan(ma_benh_nhan,ho_ten,ngay_sinh,so_dien_thoai) VALUES (?,?,?,?)",legacyPatient,"QA verified legacy",LocalDate.of(1990,1,1),"060000000009");
            invalid(()->profiles.linkExisting(bob.accountId(),legacyPatient,false),"Old profile requires explicit verification");
            profiles.linkExisting(bob.accountId(),legacyPatient,true);
            check(profiles.get(bob.accountId()).patientId().equals(legacyPatient),"Verified legacy profile linked without creating duplicate");
            invalid(()->profiles.linkExisting(eve.accountId(),legacyPatient,true),"Old profile cannot link to two accounts");
            Session.start(bob);long next=appointments.book(slots.get(1).id(),"Second visit");
            Session.start(admin);appointments.changeStatus(next,AppointmentStatus.CONFIRMED,null,"");appointments.changeStatus(next,AppointmentStatus.IN_PROGRESS,150000L,"");
            Invoice bobInvoice=appointments.createInvoice(next);appointments.changeStatus(next,AppointmentStatus.COMPLETED,null,"");
            Session.start(bob);reviews.submit(next,4,"");
            Session.start(admin);
            Doctor rated=doctors.findDoctorById(doctor);
            check(rated.rating().compareTo(new java.math.BigDecimal("4.5"))==0 && rated.ratingCount()==2,"Decimal average and review count are correct");
            Session.start(alice);long repeat=appointments.book(slots.get(2).id(),"Repeated visit");
            Session.start(admin);appointments.changeStatus(repeat,AppointmentStatus.CONFIRMED,null,"");appointments.changeStatus(repeat,AppointmentStatus.IN_PROGRESS,300000L,"");
            Invoice repeatInvoice=appointments.createInvoice(repeat);
            check(!repeatInvoice.invoiceId().equals(invoice.invoiceId()) && repeatInvoice.patientId().equals(patient),"Same patient can have separate invoices for different appointments");
            check(new quanly_phongkham.service.patient.PatientService().searchPatients(patient).size()==1,"Multiple invoices do not duplicate legacy patient table rows");
            check(new InvoiceService().getInvoicesForPatient(patient).size()==2,"Legacy patient view can list invoices by exact patient ID");
            appointments.changeStatus(repeat,AppointmentStatus.COMPLETED,null,"");
            Session.start(alice);
            invalid(()->customerInvoices.find(repeatInvoice.invoiceId()),"A later completed visit still needs explicit invoice transfer");
            long cancelled=appointments.book(slots.get(3).id(),"");appointments.cancel(cancelled);
            check(appointments.find(cancelled).status()==AppointmentStatus.CANCELLED,"Customer cancels upcoming booking");
            Session.start(bob);long reused=appointments.book(slots.get(3).id(),"");
            check(reused!=cancelled,"Cancellation releases the slot");
            Session.start(admin);
            invalid(()->appointments.changeStatus(reused,AppointmentStatus.REJECTED,null,""),"Rejection requires a reason");
            appointments.changeStatus(reused,AppointmentStatus.REJECTED,null,"Bác sĩ có việc đột xuất");
            check(schedules.freeSlots(doctor,day).stream().anyMatch(s->s.id()==slots.get(3).id()),"Rejection releases the slot");
            invalid(()->appointments.changeStatus(cancelled,AppointmentStatus.IN_PROGRESS,1L,""),"Cancelled visit cannot reopen as in progress");
            accounts.setActive(alice.accountId(),false);Session.start(alice);
            denied(()->appointments.mine(),"Lock takes effect for an existing customer session");
            denied(()->customerInvoices.find(invoice.invoiceId()),"Locked account loses invoice access");
            Session.start(admin);accounts.setActive(alice.accountId(),true);
            accounts.resetPassword(alice.accountId(),"Replacement QA password!".toCharArray());
            invalid(()->new AuthService().login(alice.email(),PASSWORD),"Admin password reset invalidates old password");
            alice=new AuthService().login(alice.email(),"Replacement QA password!".toCharArray());
            Session.start(alice);accounts.changePassword("Replacement QA password!".toCharArray(),PASSWORD);
            check(new AuthService().login(alice.email(),PASSWORD).accountId()==alice.accountId(),"Customer can change own password using current password");
            raceBookings(slots.get(4).id(),alice.email(),bob.email());
            Session.start(admin);
            check(count("SELECT COUNT(*) FROM lich_hen WHERE ma_khung=? AND khung_giu_cho IS NOT NULL",slots.get(4).id())==1,"Concurrent bookings leave exactly one reservation");
            check(new DirectoryService().search(doctor).stream().anyMatch(d->d.ratingCount()==2),"Customer directory reads real aggregate ratings");
            for(int index:new int[]{3,5}) {
                Session.start(alice);long visit=appointments.book(slots.get(index).id(),"Average fixture");
                Session.start(admin);appointments.changeStatus(visit,AppointmentStatus.CONFIRMED,null,"");
                appointments.changeStatus(visit,AppointmentStatus.IN_PROGRESS,0L,"");appointments.changeStatus(visit,AppointmentStatus.COMPLETED,null,"");
                Session.start(alice);reviews.submit(visit,4,"");
            }
            Session.start(admin);Doctor decimal=doctors.findDoctorById(doctor);
            check(decimal.rating().compareTo(new java.math.BigDecimal("4.25"))==0 && decimal.ratingCount()==4,"Average preserves 4.25/5 and four reviews");
            Session.start(eve);long absent=appointments.book(second.get(2).id(),"");
            Session.start(admin);appointments.changeStatus(absent,AppointmentStatus.CONFIRMED,null,"");
            execute("UPDATE khung_gio_kham SET bat_dau=?,ket_thuc=? WHERE ma_khung=?",LocalDateTime.now().minusHours(2),LocalDateTime.now().minusHours(1),second.get(2).id());
            appointments.changeStatus(absent,AppointmentStatus.NO_SHOW,null,"");
            check(appointments.find(absent).status()==AppointmentStatus.NO_SHOW,"Administrator records no-show after the slot ends");
            long editable=schedules.save(0,doctor2,day.plusDays(3),LocalTime.of(8,0),LocalTime.of(9,0),30,true);
            schedules.save(editable,doctor2,day.plusDays(3),LocalTime.of(8,0),LocalTime.of(10,0),20,false);
            check(schedules.list(doctor2,day.plusDays(3)).get(0).minutes()==20,"Unbooked schedule can be edited with another slot duration");
            long inactiveSlot=schedules.slots(editable).get(0).slot().id();
            Session.start(alice);invalid(()->appointments.book(inactiveSlot,""),"Inactive work schedule cannot be booked");Session.start(admin);
            schedules.delete(editable);
            check(schedules.list(doctor2,day.plusDays(3)).isEmpty(),"Unbooked schedule can be deleted safely");
            String unusedEmail=prefix+"-unused@example.test";
            new AuthService().register(unusedEmail,"04"+digits(6),PASSWORD);
            Account unused=new AuthService().login(unusedEmail,PASSWORD);
            accounts.delete(unused.accountId());
            check(count("SELECT COUNT(*) FROM tai_khoan WHERE ma_tai_khoan=?",unused.accountId())==0,"Unused customer account can be deleted conditionally");
            System.out.println("PASS "+passed+" workflow integration assertions");
        } finally {
            cleanup();Session.clear();
        }
        check(count("SELECT COUNT(*) FROM benh_nhan")==oldPatients && count("SELECT COUNT(*) FROM bac_si")==oldDoctors && count("SELECT COUNT(*) FROM hoa_don")==oldInvoices,"Original patient/doctor/invoice row counts restored after fixture cleanup");
    }

    private static void seedAccounts() throws Exception {
        String hash=new PasswordHasher().hash(PASSWORD);
        AccountDao dao=new AccountDao();
        dao.insert(prefix+"-admin@example.test","05"+digits(1),hash,Role.ADMIN);
        dao.insert(prefix+"-alice@example.test","05"+digits(2),hash,Role.CUSTOMER);
        dao.insert(prefix+"-bob@example.test","05"+digits(3),hash,Role.CUSTOMER);
        dao.insert(prefix+"-eve@example.test","05"+digits(4),hash,Role.CUSTOMER);
        AuthService auth=new AuthService();
        admin=auth.login(prefix+"-admin@example.test",PASSWORD);alice=auth.login(prefix+"-alice@example.test",PASSWORD);
        bob=auth.login(prefix+"-bob@example.test",PASSWORD);eve=auth.login(prefix+"-eve@example.test",PASSWORD);
    }
    private static String digits(int i) {return String.format("%011d",System.nanoTime()%10_000_000_000L)+i;}
    private static void verifyStatusForm(long appointmentId) throws Exception {
        var list=edt(()->new quanly_phongkham.view.appointment.AppointmentPanel());
        edt(()->{list.reload();return null;});idle(list);
        var detail=edt(()->new quanly_phongkham.view.appointment.AppointmentDetailFrame(appointmentId,()->list.reload()));
        try {
            idle(detail);idle(field(detail,"pnlCustomer"));idle(list);
            check(edt(()->((javax.swing.JComboBox<?>)field(detail,"cboStatus")).getItemCount()==7),"Design status combo contains all seven Vietnamese choices");
            edt(()->{((javax.swing.JComboBox<?>)field(detail,"cboStatus")).setSelectedIndex(AppointmentStatus.COMPLETED.ordinal());return null;});
            check(appointments.find(appointmentId).status()==AppointmentStatus.CONFIRMED,"Changing combo selection alone never writes to MySQL");
            edt(()->{
                ((javax.swing.JComboBox<?>)field(detail,"cboStatus")).setSelectedIndex(AppointmentStatus.IN_PROGRESS.ordinal());
                ((javax.swing.JTextField)field(detail,"txtFee")).setText("200000");
                ((javax.swing.JButton)field(detail,"btnUpdateStatus")).doClick();return null;
            });
            idle(detail);idle(field(detail,"pnlCustomer"));idle(list);
            check(appointments.find(appointmentId).status()==AppointmentStatus.IN_PROGRESS,"Actual Swing update button persists selected status");
            check(edt(()->((javax.swing.JLabel)field(detail,"lblCurrentStatus")).getText().contains("Đang khám")),"Detail label refreshes after status update");
            check(edt(()->{
                javax.swing.JTable table=(javax.swing.JTable)field(list,"tblAppointments");
                for(int i=0;i<table.getRowCount();i++) if(((Number)table.getValueAt(i,0)).longValue()==appointmentId) return table.getValueAt(i,9)==AppointmentStatus.IN_PROGRESS;
                return false;
            }),"Parent appointments JTable refreshes after update");
            edt(()->{
                java.awt.image.BufferedImage preview=new java.awt.image.BufferedImage(detail.getRootPane().getWidth(),detail.getRootPane().getHeight(),java.awt.image.BufferedImage.TYPE_INT_RGB);
                java.awt.Graphics2D graphics=preview.createGraphics();detail.getRootPane().printAll(graphics);graphics.dispose();
                javax.imageio.ImageIO.write(preview,"png",Path.of("tmp","appointment-detail-preview.png").toFile());return null;
            });
        } finally {edt(()->{detail.dispose();return null;});}
    }
    private static Object field(Object owner,String name) throws Exception {
        var field=owner.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(owner);
    }
    private static <T> T edt(java.util.concurrent.Callable<T> task) throws Exception {
        var future=new java.util.concurrent.FutureTask<T>(task);javax.swing.SwingUtilities.invokeAndWait(future);return future.get();
    }
    private static void idle(Object owner) throws Exception {
        long until=System.currentTimeMillis()+15000;
        while(edt(()->((quanly_phongkham.view.common.ViewTasks)field(owner,"tasks")).isBusy())) {
            if(System.currentTimeMillis()>until) throw new AssertionError("UI worker timeout");Thread.sleep(40);
        }
        edt(()->null);
    }
    private static void child(String[] args) throws Exception {
        Session.start(new AuthService().login(args[2],PASSWORD));Path barrier=Path.of(args[3]);
        long until=System.currentTimeMillis()+15000;
        while(!Files.exists(barrier)) {if(System.currentTimeMillis()>until) throw new AssertionError("Race barrier timeout");Thread.sleep(10);}
        try {appointments.book(Long.parseLong(args[1]),"Race booking");System.out.println("BOOKED");}
        catch(ValidationException ex) {System.out.println("BLOCKED");}
    }
    private static void raceBookings(long slot,String email1,String email2) throws Exception {
        Path barrier=Path.of("tmp","race-"+prefix);String java=Path.of(System.getProperty("java.home"),"bin","java.exe").toString();
        Process p1=new ProcessBuilder(java,"-cp",System.getProperty("java.class.path"),WorkflowIntegrationTest.class.getName(),"race",String.valueOf(slot),email1,barrier.toString()).redirectErrorStream(true).start();
        Process p2=new ProcessBuilder(java,"-cp",System.getProperty("java.class.path"),WorkflowIntegrationTest.class.getName(),"race",String.valueOf(slot),email2,barrier.toString()).redirectErrorStream(true).start();
        try {
            Files.writeString(barrier,"start");
            if(!p1.waitFor(20,TimeUnit.SECONDS) || !p2.waitFor(20,TimeUnit.SECONDS)) throw new AssertionError("Race processes timed out");
            String a=new String(p1.getInputStream().readAllBytes()).trim(),b=new String(p2.getInputStream().readAllBytes()).trim();
            check(p1.exitValue()==0 && p2.exitValue()==0 && ((a.equals("BOOKED") && b.equals("BLOCKED")) || (b.equals("BOOKED") && a.equals("BLOCKED"))),"Two customer processes cannot book same slot simultaneously: "+a+" / "+b);
        } finally {p1.destroyForcibly();p2.destroyForcibly();Files.deleteIfExists(barrier);}
    }
    private static void cleanup() throws Exception {
        if(prefix==null) return;
        execute("DELETE d FROM danh_gia d JOIN lich_hen h ON h.ma_lich_hen=d.ma_lich_hen JOIN tai_khoan t ON t.ma_tai_khoan=h.ma_tai_khoan WHERE t.email LIKE ?",prefix+"%@example.test");
        execute("DELETE hd FROM hoa_don hd JOIN lich_hen h ON h.ma_lich_hen=hd.ma_lich_hen JOIN tai_khoan t ON t.ma_tai_khoan=h.ma_tai_khoan WHERE t.email LIKE ?",prefix+"%@example.test");
        execute("DELETE h FROM lich_hen h JOIN tai_khoan t ON t.ma_tai_khoan=h.ma_tai_khoan WHERE t.email LIKE ?",prefix+"%@example.test");
        List<String> patientIds;
        try(Connection c=DatabaseConnection.getConnection()) {patientIds=Jdbc.list(c,"SELECT ma_benh_nhan FROM tai_khoan WHERE email LIKE ? AND ma_benh_nhan IS NOT NULL",r->r.getString(1),prefix+"%@example.test");}
        execute("UPDATE tai_khoan SET ma_benh_nhan=NULL WHERE email LIKE ?",prefix+"%@example.test");
        for(String id:patientIds) execute("DELETE FROM benh_nhan WHERE ma_benh_nhan=?",id);
        execute("DELETE FROM benh_nhan WHERE ma_benh_nhan=?",legacyPatient);
        execute("DELETE FROM tai_khoan WHERE email LIKE ?",prefix+"%@example.test");
        execute("DELETE k FROM khung_gio_kham k JOIN lich_lam_viec l ON l.ma_lich=k.ma_lich WHERE l.ma_bac_si IN (?,?)",doctor,doctor2);
        execute("DELETE FROM lich_lam_viec WHERE ma_bac_si IN (?,?)",doctor,doctor2);
        execute("DELETE FROM bac_si WHERE ma_bac_si IN (?,?)",doctor,doctor2);
    }
    private static void execute(String sql,Object... values) throws SQLException {try(Connection c=DatabaseConnection.getConnection()){Jdbc.update(c,sql,values);}}
    private static long count(String sql,Object... values) throws SQLException {try(Connection c=DatabaseConnection.getConnection()){return Jdbc.one(c,sql,r->r.getLong(1),values);}}
    private static String scalar(String sql,Object... values) throws SQLException {try(Connection c=DatabaseConnection.getConnection()){return Jdbc.one(c,sql,r->r.getString(1),values);}}
    @FunctionalInterface private interface Task {void run() throws Exception;}
    private static void invalid(Task action,String label) throws Exception {try{action.run();throw new AssertionError(label);}catch(ValidationException expected){check(true,label);}}
    private static void denied(Task action,String label) throws Exception {try{action.run();throw new AssertionError(label);}catch(SecurityException expected){check(true,label);}}
    private static void check(boolean condition,String label) {if(!condition) throw new AssertionError(label);passed++;System.out.println("PASS "+label);}
}
