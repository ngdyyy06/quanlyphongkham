package quanly_phongkham;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import javax.swing.*;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.model.doctor.DoctorInput;
import quanly_phongkham.model.invoice.Invoice;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.service.patient.PatientService;
import quanly_phongkham.service.invoice.InvoiceService;
import quanly_phongkham.service.clinic.ClinicService;
import quanly_phongkham.view.common.ViewTasks;
import quanly_phongkham.view.patient.PatientPanel;
import quanly_phongkham.view.invoice.InvoicePanel;
import quanly_phongkham.view.invoice.InvoiceDialog;
import quanly_phongkham.view.clinic.ClinicPanel;

/** Actual Swing listeners + real MySQL. Uses only generated fixture IDs. */
public class ScreenIntegrationTest {
    private static int passed;
    private static final PatientService patients = new PatientService();
    private static final InvoiceService invoices = new InvoiceService();
    private static final DoctorService doctors = new DoctorService();

    public static void main(String[] args) throws Exception {
        String prefix = "QS" + Long.toUnsignedString(System.nanoTime(), 36);
        String doctorId = prefix + "D", patientId = prefix + "P";
        Invoice invoice = null;
        var original = new ClinicService().getCurrentStatistics();
        try {
            doctors.createDoctor(new DoctorInput(doctorId, "QA screen doctor", "", null, "", "", true, true));
            PatientPanel patientPanel = edt(PatientPanel::new);
            idle(patientPanel);
            edt(() -> {
                text(patientPanel, "txtPatientId").setText(patientId);
                text(patientPanel, "txtFullName").setText("QA screen patient");
                text(patientPanel, "txtDateOfBirth").setText("01/01/2000");
                text(patientPanel, "txtPhoneNumber").setText("0900000000");
                button(patientPanel, "btnAddPatient").doClick(); return null;
            });
            idle(patientPanel);
            check(patients.findPatientById(patientId).fullName().equals("QA screen patient"), "Patient Add writes MySQL");
            check(edt(() -> !text(patientPanel, "txtPatientId").isEditable()), "Patient selection locks ID");
            edt(() -> {
                text(patientPanel, "txtFullName").setText("QA updated patient");
                ((JCheckBox) field(patientPanel, "chkHasVisit")).doClick();
                JComboBox<?> combo = (JComboBox<?>) field(patientPanel, "cboSelectedDoctorId");
                for (int i = 0; i < combo.getItemCount(); i++) {
                    if (combo.getItemAt(i) instanceof quanly_phongkham.model.doctor.DoctorOption d
                            && d.doctorId().equals(doctorId)) combo.setSelectedIndex(i);
                }
                text(patientPanel, "txtVisitDate").setText(ViewTasks.date(LocalDate.now()));
                text(patientPanel, "txtExaminationFee").setText("123456");
                button(patientPanel, "btnEditPatient").doClick(); return null;
            });
            idle(patientPanel);
            var patient = patients.findPatientById(patientId);
            check(patient.doctorId().equals(doctorId) && patient.examinationFee() == 123456L, "Patient Edit saves selected doctor and visit fee");
            check(patient.fullName().equals("QA updated patient"), "Patient Edit saves personal information");
            edt(() -> { text(patientPanel, "txtPatientsKeyword").setText(patientId); button(patientPanel, "btnSearchPatients").doClick(); return null; });
            idle(patientPanel);
            check(edt(() -> table(patientPanel, "tblPatients").getRowCount() == 1), "Patient Search reads MySQL");
            invoice = invoices.createInvoiceForPatient(patientId);
            String invoiceId = invoice.invoiceId();
            check(invoices.getInvoiceForPatient(patientId).invoiceId().equals(invoiceId), "Patient invoice can be retrieved after explicit creation");
            doctors.updateAppointmentStatus(doctorId, false);
            invoke(patientPanel, "loadPatients", new Class<?>[] {String.class, String.class}, "", patientId);
            idle(patientPanel);
            check(edt(() -> !text(patientPanel, "txtExaminationFee").isEnabled()
                    && !((JCheckBox) field(patientPanel, "chkHasVisit")).isEnabled()), "Invoiced visit fields are locked");
            check(edt(() -> ((JComboBox<?>) field(patientPanel, "cboSelectedDoctorId")).getSelectedItem()
                    instanceof quanly_phongkham.model.doctor.DoctorOption d && d.doctorId().equals(doctorId)), "Patient retains inactive original doctor");
            edt(() -> { button(patientPanel, "btnRefreshPatients").doClick(); return null; });
            idle(patientPanel);
            check(edt(() -> text(patientPanel, "txtPatientId").getText().isEmpty()
                    && button(patientPanel, "btnAddPatient").isEnabled()), "Patient Refresh clears selection for a new record");

            InvoicePanel invoicePanel = edt(InvoicePanel::new);
            idle(invoicePanel);
            edt(() -> { text(invoicePanel, "txtInvoicesKeyword").setText(invoiceId); button(invoicePanel, "btnSearchInvoices").doClick(); return null; });
            idle(invoicePanel);
            check(edt(() -> table(invoicePanel, "tblInvoices").getRowCount() == 1), "Invoice Search reads MySQL");
            check(edt(() -> table(invoicePanel, "tblInvoices").getValueAt(0, 1).equals("QA updated patient")), "Invoice table values match its column headings");
            edt(() -> { table(invoicePanel, "tblInvoices").setRowSelectionInterval(0, 0); return null; });
            idle(invoicePanel);
            check(edt(() -> text(invoicePanel, "txtPatientPhoneNumber").getText().equals("0900000000")
                    && text(invoicePanel, "txtDoctorName").getText().equals("QA screen doctor")), "Invoice selection fills stored patient and doctor details");
            LocalDate movedDate = LocalDate.now().minusDays(1);
            edt(() -> { text(invoicePanel, "txtNewIssueDate").setText(ViewTasks.date(movedDate)); button(invoicePanel, "btnUpdateIssueDate").doClick(); return null; });
            idle(invoicePanel);
            invoice = invoices.findInvoiceById(invoiceId);
            check(invoice.issueDate().equals(movedDate), "Invoice date button updates MySQL");
            Invoice savedInvoice = invoice;
            if (!java.awt.GraphicsEnvironment.isHeadless()) {
                edt(() -> {
                    InvoiceDialog dialog = new InvoiceDialog(null, savedInvoice);
                    try {
                        check(text(dialog, "txtPatientName").getText().equals(savedInvoice.patientName()), "Invoice form displays persisted snapshot");
                        check(((JLabel) field(dialog, "lblAmount")).getText().contains(ViewTasks.money(savedInvoice.amount())), "Invoice form displays correct total");
                        check(button(dialog, "btnPrintPdf").isEnabled(), "Invoice form enables PDF export for a saved invoice");
                    } finally { dialog.dispose(); }
                    return null;
                });
            }
            java.nio.file.Path pdf = java.nio.file.Path.of("tmp", "screen-invoice-" + prefix + ".pdf");
            invoices.exportInvoicePdf(invoiceId, pdf);
            check(java.nio.file.Files.size(pdf) > 1000, "Saved invoice exports as an actual PDF");
            ClinicPanel clinicPanel = edt(ClinicPanel::new);
            idle(clinicPanel);
            edt(() -> { text(clinicPanel, "txtReferenceDate").setText(ViewTasks.date(movedDate)); button(clinicPanel, "btnViewStatistics").doClick(); return null; });
            idle(clinicPanel);
            var stats = new ClinicService().getStatistics(movedDate);
            check(edt(() -> label(clinicPanel, "lblDailyRevenue").equals(ViewTasks.money(stats.dailyRevenue()))), "Clinic daily revenue follows selected date");
            check(edt(() -> label(clinicPanel, "lblMonthlyRevenue").equals(ViewTasks.money(stats.monthlyRevenue()))), "Clinic monthly revenue follows selected month");
            check(edt(() -> label(clinicPanel, "lblOnDutyDoctorCount").equals(Long.toString(stats.onDutyDoctorCount()))), "Clinic displays current on-duty doctors");
            edt(() -> { button(clinicPanel, "btnRefreshStatistics").doClick(); return null; });
            idle(clinicPanel);
            check(edt(() -> text(clinicPanel, "txtReferenceDate").getText().equals(ViewTasks.date(LocalDate.now()))), "Clinic Refresh returns to today");
            edt(() -> { button(invoicePanel, "btnRefreshInvoices").doClick(); return null; });
            idle(invoicePanel);
            check(edt(() -> !button(invoicePanel, "btnPrintInvoice").isEnabled()
                    && !button(invoicePanel, "btnDeleteInvoice").isEnabled()), "Invoice selection actions disabled after refresh");
            try { ViewTasks.parseDate("31/02/2026"); throw new AssertionError("Invalid date accepted"); }
            catch (quanly_phongkham.common.exception.ValidationException expected) { check(true, "Strict date validation rejects invalid dates"); }
        } finally {
            execute("DELETE FROM hoa_don WHERE ma_benh_nhan=?", patientId);
            execute("DELETE FROM benh_nhan WHERE ma_benh_nhan=?", patientId);
            execute("DELETE FROM bac_si WHERE ma_bac_si=?", doctorId);
        }
        check(new ClinicService().getCurrentStatistics().equals(original), "Fixture cleanup restores original dashboard totals");
        System.out.println("PASS " + passed + " screen integration checks. Fake records removed.");
    }
    private static void execute(String sql, String id) throws Exception {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement s = c.prepareStatement(sql)) { s.setString(1, id); s.executeUpdate(); }
    }
    private static Object field(Object owner, String name) throws Exception {
        Field f = owner.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(owner);
    }
    private static JTextField text(Object o, String name) throws Exception { return (JTextField) field(o, name); }
    private static JButton button(Object o, String name) throws Exception { return (JButton) field(o, name); }
    private static JTable table(Object o, String name) throws Exception { return (JTable) field(o, name); }
    private static String label(Object o, String name) throws Exception { return ((JLabel) field(o, name)).getText(); }
    private static <T> T edt(Callable<T> callable) throws Exception { FutureTask<T> f = new FutureTask<>(callable); SwingUtilities.invokeAndWait(f); return f.get(); }
    private static void invoke(Object o, String name, Class<?>[] types, Object... args) throws Exception {
        edt(() -> { var m = o.getClass().getDeclaredMethod(name, types); m.setAccessible(true); m.invoke(o, args); return null; });
    }
    private static void idle(Object panel) throws Exception {
        long limit = System.nanoTime() + 20_000_000_000L;
        while (edt(() -> ((ViewTasks) field(panel, "tasks")).isBusy())) {
            if (System.nanoTime() > limit) throw new AssertionError("Screen task timed out");
            Thread.sleep(30);
        }
    }
    private static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); passed++; System.out.println("PASS " + message); }
}
