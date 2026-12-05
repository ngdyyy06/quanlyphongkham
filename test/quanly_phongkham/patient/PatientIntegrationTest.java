package quanly_phongkham.patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.Locale;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.dao.patient.PatientDao;
import quanly_phongkham.model.patient.Patient;
import quanly_phongkham.model.patient.PatientInput;
import quanly_phongkham.service.patient.PatientService;
import quanly_phongkham.common.exception.ValidationException;

/** Kiem tra tich hop MySQL that. Du lieu gia co patientId rieng, don dep trong finally. */
public class PatientIntegrationTest {
    private static final PatientService service = new PatientService();
    private static int passed;

    public static void main(String[] args) throws Exception {
        String prefix = "QA" + Long.toUnsignedString(System.nanoTime(), 36);
        String a = prefix + "A", b = prefix + "B", patientC = prefix + "C";
        String bs = prefix + "BS", off = prefix + "OFF", hd = prefix + "HD";
        try {
            sql("INSERT INTO bac_si(ma_bac_si,ho_ten) VALUES(?,?)", bs, "Bac si gia kiem tra");
            sql("INSERT INTO bac_si(ma_bac_si,ho_ten,nhan_dat_kham) VALUES(?,?,0)", off, "Bac si gia nghi");
            Patient input = patient(" " + a + " ", "  QA_%_" + prefix + "  ", "0900000000", null, null, null);
            savePatient(input, true);
            Patient fresh = new PatientDao().findPatientById(a);
            check(fresh != null && fresh.fullName().equals("QA_%_" + prefix), "Them va trim du lieu vao MySQL");
            check(fresh.phoneNumber().equals("0900000000") && fresh.examinationFee() == null, "SDT giu so 0, ho so chua visit");
            check(service.searchPatients(a.toLowerCase(Locale.ROOT)).stream().anyMatch(x -> x.patientId().equals(a)), "Tim patientId khong phan biet hoa thuong");
            check(service.searchPatients("QA_%_" + prefix).size() == 1, "Tim ky tu % va _ theo nghia den");
            check(service.searchPatients("' OR 1=1 -- " + prefix).isEmpty(), "Tim kiem dung PreparedStatement");
            service.createPatient(formInput(patientC, "29/02/2000", false, null, null));
            check(service.findPatientById(patientC).dateOfBirth().equals(LocalDate.of(2000, 2, 29)), "Parse valid leap-day form input");
            service.updatePatient(patientC, formInput(patientC, "01/01/2001", false, null, null));
            check(service.findPatientById(patientC).dateOfBirth().equals(LocalDate.of(2001, 1, 1)), "Update form input in MySQL");
            check(service.getAllPatients().stream().anyMatch(p -> p.patientId().equals(patientC)), "Read all patients from MySQL");
            expect("dateOfBirth", () -> service.createPatient(formInput(patientC, "31/02/2000", false, null, null)));
            expect("dateOfBirth", () -> service.createPatient(formInput(patientC, "2000-01-01", false, null, null)));
            expect("patientId", () -> service.updatePatient(patientC, formInput(a, "01/01/2000", false, null, null)));
            expect("patient", () -> service.createPatient((PatientInput) null));
            expect("doctorId", () -> service.createPatient(formInput(patientC, "01/01/2000", true, " ", "0")));
            expect("examinationFee", () -> service.createPatient(formInput(patientC, "01/01/2000", true, bs, "1.5")));
            expect("examinationFee", () -> service.createPatient(formInput(patientC, "01/01/2000", true, bs, "-1")));
            expect("examinationFee", () -> service.createPatient(formInput(patientC, "01/01/2000", true, bs, "9223372036854775808")));
            service.deletePatient(patientC);
            expect("patientId", () -> savePatient(input, true));
            expect("dateOfBirth", () -> savePatient(new Patient(a, "Thu", LocalDate.now().plusDays(1),
                    null, "0900000000", null, null, 1, null, null, null, null, null, false), true));
            expect("phoneNumber", () -> savePatient(patient(a, "Thu", "abc", null, null, null), false));
            expect("visit", () -> savePatient(patient(a, "Thu", "0900000000", bs, null, 0L), false));
            expect("visit", () -> savePatient(patient(a, "Thu", "0900000000", bs, LocalDate.now(), -1L), false));
            expect("doctorId", () -> savePatient(patient(b, "Thu", "0900000001", off, LocalDate.now(), 0L), true));
            savePatient(patient(a, "Da updatePatient", "0900000002", null, null, null), false);
            savePatient(patient(a, "Da updatePatient", "0900000002", null, null, null), false);
            check(new PatientDao().findPatientById(a).fullName().equals("Da updatePatient"), "Sua va savePatient lai khong doi du lieu");
            service.deletePatient(a);
            check(new PatientDao().findPatientById(a) == null, "Xoa ho so chua visit trong MySQL");
            savePatient(patient(b, "Da visit", "0900000003", bs, LocalDate.now(), 200000L), true);
            Patient examined = service.findPatientById(b);
            check(examined.examinationFee() == 200000L && examined.doctorName().equals("Bac si gia kiem tra"), "Doc phi va fullName bac si tu JOIN database");
            expect("visit", () -> service.deletePatient(b));
            sql("UPDATE bac_si SET nhan_dat_kham=0 WHERE ma_bac_si=?", bs);
            savePatient(patient(b, "Da visit", "0900000003", bs, LocalDate.now(), 210000L), false);
            check(service.getAvailableDoctorsForPatient(b).stream().anyMatch(x -> x.doctorId().equals(bs) && !x.acceptsAppointments()), "Giu bac si cu da nghi");
            expect("doctorId", () -> savePatient(patient(a, "Thu", "0900000000", bs, LocalDate.now(), 0L), true));
            sql("INSERT INTO hoa_don(ma_hoa_don,ma_benh_nhan,ngay_lap,so_tien) VALUES(?,?,CURRENT_DATE,210000)", hd, b);
            check(service.findPatientById(b).hasInvoice(), "Doc trang thai hoa don truc tiep");
            savePatient(patient(b, "Sua thong tin ca nhan", "0900000099", bs, LocalDate.now(), 210000L), false);
            expect("visit", () -> savePatient(patient(b, "Thu", "0900000003", bs, LocalDate.now(), 220000L), false));
            try (Connection c = DatabaseConnection.getConnection(); PreparedStatement s = c.prepareStatement(
                    "SELECT ten_benh_nhan,so_dien_thoai_benh_nhan FROM hoa_don WHERE ma_hoa_don=?")) {
                s.setString(1, hd);
                try (ResultSet r = s.executeQuery()) {
                    check(r.next() && r.getString(1).equals("Da visit") && r.getString(2).equals("0900000003"), "Sua ho so khong doi fullName SDT da chot tren hoa don");
                }
            }
            System.out.println("PASS " + passed + " kiem tra tich hop MySQL.");
        } finally {
            sql("DELETE FROM hoa_don WHERE ma_hoa_don=?", hd);
            sql("DELETE FROM benh_nhan WHERE ma_benh_nhan IN (?,?,?)", a, b, patientC);
            sql("DELETE FROM bac_si WHERE ma_bac_si IN (?,?)", bs, off);
            System.out.println("Da don dep du lieu gia cua lan kiem tra.");
        }
    }

    private static PatientInput formInput(String id, String birthDate, boolean hasVisit, String doctorId, String fee) {
        return new PatientInput(id, "  Form input  ", birthDate, null, "0900000000", null, null,
                hasVisit, doctorId, "05/12/2026", fee);
    }

    private static void savePatient(Patient patient, boolean isNewPatient) throws Exception {
        if (isNewPatient) service.createPatient(patient);
        else service.updatePatient(patient.patientId(), patient);
    }

    private static Patient patient(String id, String name, String phone, String doctor, LocalDate readDate, Long fee) {
        return new Patient(id, name, LocalDate.of(2000, 1, 1), null, phone, null, null,
                1, doctor, readDate, fee, null, null, false);
    }

    private static void sql(String query, String... values) throws Exception {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement s = c.prepareStatement(query)) {
            for (int i = 0; i < values.length; i++) s.setString(i + 1, values[i]);
            s.executeUpdate();
        }
    }

    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        passed++;
        System.out.println("PASS " + name);
    }

    @FunctionalInterface private interface Action { void run() throws Exception; }

    private static void expect(String field, Action action) throws Exception {
        try {
            action.run();
            throw new AssertionError("Can tu choi du lieu: " + field);
        } catch (ValidationException ex) {
            check(field.equals(ex.getField()), "Tu choi dung field " + field);
        }
    }
}
