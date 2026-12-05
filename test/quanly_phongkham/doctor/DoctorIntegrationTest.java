package quanly_phongkham.doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.dao.doctor.DoctorDao;
import quanly_phongkham.model.doctor.Doctor;
import quanly_phongkham.model.doctor.DoctorInput;
import quanly_phongkham.model.patient.PatientInput;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.service.patient.PatientService;

/** Uses real JDBC services with isolated fake IDs and removes only its own fixtures. */
public class DoctorIntegrationTest {
    private static final DoctorService service = new DoctorService();
    private static final PatientService patientService = new PatientService();
    private static int passed;

    public static void main(String[] args) throws Exception {
        String prefix = "QD" + Long.toUnsignedString(System.nanoTime(), 36);
        String firstId = prefix + "A", secondId = prefix + "B", missingId = prefix + "X";
        String patientId = prefix + "P", rejectedPatientId = prefix + "R", invoiceId = prefix + "H";
        long availableBefore = service.countAvailableDoctors();
        long onDutyBefore = service.countOnDutyDoctors();
        try {
            DoctorInput firstInput = input(" " + firstId + " ", "  QA_%_" + prefix + "  ",
                    "29/02/2000", "0900000000", "", true, false);
            service.createDoctor(firstInput);
            Doctor first = new DoctorDao().findDoctorById(firstId);
            check(first != null && first.fullName().equals("QA_%_" + prefix), "Create doctor and trim values in MySQL");
            check(first.dateOfBirth().equals(LocalDate.of(2000, 2, 29)), "Parse optional valid leap-day birth date");
            check(first.phoneNumber().equals("0900000000") && first.rating() == null, "Keep leading zero and unrated NULL");
            check(service.getAllDoctors().stream().anyMatch(d -> d.doctorId().equals(firstId)), "Read all doctors from MySQL");
            check(service.searchDoctors(firstId.toLowerCase(Locale.ROOT)).size() == 1, "Search ID without case sensitivity");
            check(service.searchDoctors("QA_%_" + prefix).size() == 1, "Search literal percent and underscore");
            check(service.searchDoctors("' OR 1=1 -- " + prefix).isEmpty(), "Parameterized search treats SQL as text");
            expect("doctorId", () -> service.createDoctor(firstInput));
            service.createDoctor(input(secondId, "Unreferenced QA doctor", "", "", "", false, true));
            Doctor second = service.findDoctorById(secondId);
            check(second.dateOfBirth() == null && second.phoneNumber() == null && second.email() == null, "Store blank optional values as NULL");
            check(service.countAvailableDoctors() == availableBefore + 1, "Count accepting doctors");
            check(service.countOnDutyDoctors() == onDutyBefore + 1, "Count on-duty doctors independently");

            service.updateAppointmentStatus(firstId, false);
            service.updateAppointmentStatus(firstId, false);
            check(service.countAvailableDoctors() == availableBefore, "Stop appointments and allow unchanged status save");
            check(service.getAvailableDoctors().stream().noneMatch(d -> d.doctorId().equals(firstId)), "Exclude inactive doctor from new appointments");
            service.updateOnDutyStatus(firstId, true);
            check(service.countOnDutyDoctors() == onDutyBefore + 2
                    && !service.findDoctorById(firstId).acceptsAppointments(), "Changing on-duty status preserves appointment status");
            service.updateAppointmentStatus(firstId, true);
            check(service.findDoctorById(firstId).onDuty(), "Changing appointment status preserves on-duty status");

            service.updateDoctorRating(firstId, 1);
            check(service.findDoctorById(firstId).rating() == 1, "Store 1 star");
            service.updateDoctorRating(firstId, 5);
            check(service.findDoctorById(firstId).rating() == 5, "Store 5 stars");
            expect("rating", () -> service.updateDoctorRating(firstId, 0));
            expect("rating", () -> service.updateDoctorRating(firstId, 6));
            expect("rating", () -> service.updateDoctorRating(firstId, -1));
            DoctorInput updated = input(firstId, "Updated QA doctor", "01/01/2000", "0900000001", "qa@example.invalid", true, true);
            service.updateDoctor(firstId, updated);
            service.updateDoctor(firstId, updated);
            check(service.findDoctorById(firstId).fullName().equals("Updated QA doctor")
                    && service.findDoctorById(firstId).rating() == 5, "General edit and unchanged save preserve rating");
            service.updateDoctorRating(firstId, null);
            check(service.findDoctorById(firstId).rating() == null, "Explicitly clear rating to NULL");
            expect("doctorId", () -> service.updateDoctor(firstId, input(secondId, "Wrong target", "", "", "", true, false)));
            check(service.findDoctorById(secondId).fullName().equals("Unreferenced QA doctor"), "Reject ID change without changing another doctor");
            expect("doctor", () -> service.createDoctor(null));
            expect("doctorId", () -> service.createDoctor(input("bad id", "Name", "", "", "", true, false)));
            expect("fullName", () -> service.createDoctor(input(missingId, " ", "", "", "", true, false)));
            expect("fullName", () -> service.createDoctor(input(missingId, "N".repeat(101), "", "", "", true, false)));
            expect("dateOfBirth", () -> service.createDoctor(input(missingId, "Name", "31/02/2000", "", "", true, false)));
            String futureDate = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("dd/MM/uuuu"));
            expect("dateOfBirth", () -> service.createDoctor(input(missingId, "Name", futureDate, "", "", true, false)));
            expect("phoneNumber", () -> service.createDoctor(input(missingId, "Name", "", "abc", "", true, false)));
            expect("email", () -> service.createDoctor(input(missingId, "Name", "", "", "invalid", true, false)));
            expect("doctorId", () -> service.findDoctorById(missingId));
            expect("doctorId", () -> service.updateDoctor(missingId, input(missingId, "Name", "", "", "", true, false)));
            expect("doctorId", () -> service.updateDoctorRating(missingId, 5));
            expect("doctorId", () -> service.updateAppointmentStatus(missingId, false));
            expect("doctorId", () -> service.updateOnDutyStatus(missingId, false));
            expect("doctorId", () -> service.deleteDoctor(missingId));

            patientService.createPatient(patient(patientId, firstId, "200000"));
            check(service.hasClinicalRecords(firstId), "Detect linked examination data");
            expect("doctorId", () -> service.deleteDoctor(firstId));
            service.updateAppointmentStatus(firstId, false);
            check(patientService.findPatientById(patientId).doctorName().equals("Updated QA doctor"), "Inactive doctor name remains readable on patient record");
            check(patientService.getAvailableDoctorsForPatient(patientId).stream()
                    .anyMatch(d -> d.doctorId().equals(firstId) && !d.acceptsAppointments()), "Patient edit can retain old inactive doctor");
            expect("doctorId", () -> patientService.createPatient(patient(rejectedPatientId, firstId, "0")));
            patientService.updatePatient(patientId, patient(patientId, firstId, "210000"));
            execute("INSERT INTO hoa_don(ma_hoa_don,ma_benh_nhan,ngay_lap,so_tien) VALUES(?,?,CURRENT_DATE,210000)", invoiceId, patientId);
            expect("doctorId", () -> service.deleteDoctor(firstId));
            service.updateDoctorRating(firstId, 4);
            check(service.findDoctorById(firstId).rating() == 4, "Linked doctor can still be rated");
            check(!service.hasClinicalRecords(secondId), "Unreferenced doctor has no clinical records");
            service.deleteDoctor(secondId);
            check(new DoctorDao().findDoctorById(secondId) == null, "Delete unreferenced doctor in MySQL");
        } finally {
            execute("DELETE FROM hoa_don WHERE ma_hoa_don=?", invoiceId);
            execute("DELETE FROM benh_nhan WHERE ma_benh_nhan IN (?,?)", patientId, rejectedPatientId);
            execute("DELETE FROM bac_si WHERE ma_bac_si IN (?,?)", firstId, secondId);
            System.out.println("Removed this test's fake data.");
        }
        check(service.countAvailableDoctors() == availableBefore && service.countOnDutyDoctors() == onDutyBefore,
                "Restore original doctor counts after cleanup");
        System.out.println("PASS " + passed + " doctor integration checks.");
    }

    private static DoctorInput input(String id, String name, String birthDate, String phone,
            String email, boolean acceptsAppointments, boolean onDuty) {
        return new DoctorInput(id, name, birthDate, null, phone, email, acceptsAppointments, onDuty);
    }

    private static PatientInput patient(String id, String doctorId, String fee) {
        return new PatientInput(id, "Patient QA fixture", "01/01/2000", null, "0900000000", null,
                null, true, doctorId, "05/12/2026", fee);
    }

    private static void execute(String sql, String... values) throws Exception {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) statement.setString(i + 1, values[i]);
            statement.executeUpdate();
        }
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        passed++;
        System.out.println("PASS " + name);
    }

    @FunctionalInterface private interface Action { void run() throws Exception; }

    private static void expect(String field, Action action) throws Exception {
        try {
            action.run();
            throw new AssertionError("Expected validation error: " + field);
        } catch (ValidationException ex) {
            check(field.equals(ex.getField()), "Reject invalid " + field);
        }
    }
}
