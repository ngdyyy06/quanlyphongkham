package quanly_phongkham.doctor;

import java.lang.reflect.Field;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import javax.swing.*;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.view.doctor.DoctorPanel;

/** Exercises the actual panel listeners and MySQL without showing a desktop window. */
public class DoctorPanelIntegrationTest {
    private static DoctorPanel panel;
    private static int passed;

    public static void main(String[] args) throws Exception {
        String id = "QDU" + Long.toUnsignedString(System.nanoTime(), 36);
        DoctorService service = new DoctorService();
        try {
            panel = onEdt(DoctorPanel::new);
            awaitIdle();
            check(onEdt(() -> button("btnAddDoctor").isEnabled()), "Add enabled for a new record");
            onEdt(() -> {
                text("txtDoctorId").setText(id);
                text("txtFullName").setText("QA panel doctor");
                text("txtDateOfBirth").setText("29/02/2000");
                text("txtPhoneNumber").setText("0900000000");
                button("btnAddDoctor").doClick();
                return null;
            });
            awaitIdle();
            check(service.findDoctorById(id).fullName().equals("QA panel doctor"), "Add button persists to MySQL");
            check(onEdt(() -> id.equals(field("selectedDoctorId"))), "Reload selects the saved doctor");
            check(onEdt(() -> !text("txtDoctorId").isEditable()), "Editing cannot change the primary key");
            onEdt(() -> { text("txtFullName").setText("QA panel updated"); button("btnEditDoctor").doClick(); return null; });
            awaitIdle();
            check(service.findDoctorById(id).fullName().equals("QA panel updated"), "Edit button persists to MySQL");
            onEdt(() -> { ((JComboBox<?>) field("cboRating")).setSelectedIndex(5); button("btnSaveRating").doClick(); return null; });
            awaitIdle();
            check(service.findDoctorById(id).rating() == 5, "Rating button persists five stars");
            onEdt(() -> { ((JComboBox<?>) field("cboRating")).setSelectedIndex(0); button("btnSaveRating").doClick(); return null; });
            awaitIdle();
            check(service.findDoctorById(id).rating() == null, "Rating button can clear a rating");
            onEdt(() -> { text("txtDoctorsKeyword").setText(id); button("btnSearchDoctors").doClick(); return null; });
            awaitIdle();
            check(onEdt(() -> ((JTable) field("tblDoctors")).getRowCount() == 1), "Search displays database results");
            onEdt(() -> { button("btnRefreshDoctors").doClick(); return null; });
            awaitIdle();
            check(onEdt(() -> text("txtDoctorId").getText().isEmpty()
                    && text("txtDoctorId").isEditable() && button("btnAddDoctor").isEnabled()), "Refresh prepares a new record");
            check(onEdt(() -> !button("btnEditDoctor").isEnabled()
                    && !button("btnDeleteDoctor").isEnabled() && !button("btnSaveRating").isEnabled()), "Selection actions require a selected doctor");
        } finally {
            // The generated ID belongs exclusively to this test.
            if (new quanly_phongkham.dao.doctor.DoctorDao().findDoctorById(id) != null) service.deleteDoctor(id);
        }
        System.out.println("PASS " + passed + " doctor panel integration checks. Fake record removed.");
    }

    private static Object field(String name) throws Exception {
        Field field = DoctorPanel.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(panel);
    }
    private static JTextField text(String name) throws Exception { return (JTextField) field(name); }
    private static JButton button(String name) throws Exception { return (JButton) field(name); }
    private static <T> T onEdt(Callable<T> work) throws Exception {
        FutureTask<T> task = new FutureTask<>(work);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }
    private static void awaitIdle() throws Exception {
        long deadline = System.nanoTime() + 20_000_000_000L;
        while (onEdt(() -> (boolean) field("busy"))) {
            if (System.nanoTime() > deadline) throw new AssertionError("Panel database task timed out");
            Thread.sleep(30);
        }
    }
    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
        passed++;
        System.out.println("PASS " + label);
    }
}
