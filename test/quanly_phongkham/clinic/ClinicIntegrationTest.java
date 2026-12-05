package quanly_phongkham.clinic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.model.clinic.ClinicStatistics;
import quanly_phongkham.model.doctor.DoctorInput;
import quanly_phongkham.model.invoice.Invoice;
import quanly_phongkham.model.patient.PatientInput;
import quanly_phongkham.service.clinic.ClinicService;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.service.invoice.InvoiceService;
import quanly_phongkham.service.patient.PatientService;

/** Verifies the dashboard against real invoices and live doctor state, with isolated fake IDs. */
public class ClinicIntegrationTest {
    private static final ClinicService service = new ClinicService();
    private static final DoctorService doctorService = new DoctorService();
    private static final PatientService patientService = new PatientService();
    private static final InvoiceService invoiceService = new InvoiceService();
    private static int passed;

    public static void main(String[] args) throws Exception {
        String prefix = "QC" + Long.toUnsignedString(System.nanoTime(), 36);
        String onDutyId = prefix + "D1", availableId = prefix + "D2";
        List<String> patients = new ArrayList<>();
        for (int index = 0; index < 5; index++) patients.add(prefix + "P" + index);
        LocalDate day = LocalDate.of(2026, 12, 5);
        long dailyBefore = service.getDailyRevenue(day);
        long monthlyBefore = service.getMonthlyRevenue(YearMonth.of(2026, 12));
        long nextDayBefore = service.getDailyRevenue(day.plusDays(1));
        long nextYearDayBefore = service.getDailyRevenue(LocalDate.of(2027, 1, 1));
        long nextYearMonthBefore = service.getMonthlyRevenue(YearMonth.of(2027, 1));
        long dutyBefore = service.countOnDutyDoctors();
        try {
            doctorService.createDoctor(new DoctorInput(onDutyId, "On-duty QA doctor", null,
                    null, null, null, false, true));
            doctorService.createDoctor(new DoctorInput(availableId, "Available QA doctor", null,
                    null, null, null, true, false));
            check(service.countOnDutyDoctors() == dutyBefore + 1, "Count on-duty state independently of appointment availability");
            long[] amounts = {200000, 350000, 100000, 500000, 700000};
            LocalDate[] dates = {day, day, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 30), LocalDate.of(2027, 1, 1)};
            List<Invoice> invoices = new ArrayList<>();
            for (int index = 0; index < patients.size(); index++) {
                patientService.createPatient(new PatientInput(patients.get(index), "Clinic QA fixture " + index,
                        "01/01/2000", null, "0900000000", null, null,
                        true, availableId, "01/11/2026", Long.toString(amounts[index])));
                invoices.add(invoiceService.createInvoiceForPatient(patients.get(index), dates[index]));
            }
            ClinicStatistics statistics = service.getStatistics(day);
            check(statistics.referenceDate().equals(day), "Dashboard uses the selected date");
            check(statistics.dailyRevenue() == dailyBefore + 550000, "Dashboard daily revenue is 550000 VND");
            check(statistics.monthlyRevenue() == monthlyBefore + 650000, "Dashboard month excludes previous month and next year");
            check(statistics.onDutyDoctorCount() == dutyBefore + 1, "Dashboard returns current on-duty count");
            check(service.getStatistics(LocalDate.of(2027, 1, 1)).dailyRevenue() == nextYearDayBefore + 700000
                    && service.getMonthlyRevenue(YearMonth.of(2027, 1)) == nextYearMonthBefore + 700000,
                    "Handle December to January boundary");

            doctorService.updateOnDutyStatus(availableId, true);
            check(service.getStatistics(day).onDutyDoctorCount() == dutyBefore + 2, "Reload sees the changed doctor status immediately");
            doctorService.updateAppointmentStatus(availableId, false);
            check(service.countOnDutyDoctors() == dutyBefore + 2, "Stopping appointments does not remove an on-duty doctor");
            doctorService.updateOnDutyStatus(onDutyId, false);
            check(service.countOnDutyDoctors() == dutyBefore + 1, "Ending duty updates the dashboard count");

            invoiceService.updateInvoiceDate(invoices.get(0).invoiceId(), day.plusDays(1));
            check(service.getDailyRevenue(day) == dailyBefore + 350000
                    && service.getDailyRevenue(day.plusDays(1)) == nextDayBefore + 200000,
                    "Revenue follows invoice issue date, not visit date");
            check(service.getMonthlyRevenue(YearMonth.of(2026, 12)) == monthlyBefore + 650000,
                    "Moving an invoice within the month keeps monthly revenue");
            invoiceService.updateInvoiceDate(invoices.get(0).invoiceId(), day);
            invoiceService.deleteInvoice(invoices.get(0).invoiceId());
            ClinicStatistics afterDelete = service.getStatistics(day);
            check(afterDelete.dailyRevenue() == dailyBefore + 350000
                    && afterDelete.monthlyRevenue() == monthlyBefore + 450000,
                    "Deleting an incorrect invoice refreshes both totals");
            check(service.getCurrentStatistics().referenceDate().equals(LocalDate.now()), "Default dashboard uses today");
            try {
                service.getStatistics(null);
                throw new AssertionError("Null report date must be rejected");
            } catch (ValidationException ex) { check(ex.getField().equals("period"), "Reject missing report date"); }
        } finally {
            for (String patientId : patients) execute("DELETE FROM hoa_don WHERE ma_benh_nhan=?", patientId);
            for (String patientId : patients) execute("DELETE FROM benh_nhan WHERE ma_benh_nhan=?", patientId);
            execute("DELETE FROM bac_si WHERE ma_bac_si IN (?,?)", onDutyId, availableId);
            System.out.println("Removed this test's fake records.");
        }
        check(service.getDailyRevenue(day) == dailyBefore
                && service.getMonthlyRevenue(YearMonth.of(2026, 12)) == monthlyBefore
                && service.countOnDutyDoctors() == dutyBefore, "Restore original totals and on-duty count after cleanup");
        System.out.println("PASS " + passed + " clinic integration checks.");
    }

    private static void execute(String query, String... values) throws Exception {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            for (int index = 0; index < values.length; index++) statement.setString(index + 1, values[index]);
            statement.executeUpdate();
        }
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        passed++;
        System.out.println("PASS " + name);
    }
}
