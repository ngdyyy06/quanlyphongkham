package quanly_phongkham.invoice;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.dao.invoice.InvoiceDao;
import quanly_phongkham.model.doctor.DoctorInput;
import quanly_phongkham.model.invoice.Invoice;
import quanly_phongkham.model.patient.PatientInput;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.service.invoice.InvoicePdfExporter;
import quanly_phongkham.service.invoice.InvoiceService;
import quanly_phongkham.service.patient.PatientService;

public class InvoiceIntegrationTest {
    private static final InvoiceService service = new InvoiceService();
    private static final PatientService patientService = new PatientService();
    private static final DoctorService doctorService = new DoctorService();
    private static int passed;

    public static void main(String[] args) throws Exception {
        String prefix = "QI" + Long.toUnsignedString(System.nanoTime(), 36);
        String doctorId = prefix + "D";
        List<String> patientIds = new ArrayList<>();
        for (int i = 0; i < 6; i++) patientIds.add(prefix + "P" + i);
        Path directory = Path.of("tmp", "pdfs").toAbsolutePath();
        Files.createDirectories(directory);
        Path normalPdf = directory.resolve("invoice-normal-" + prefix + ".pdf");
        Path stressPdf = directory.resolve("invoice-stress-" + prefix + ".pdf");
        LocalDate day = LocalDate.of(2026, 12, 5);
        long dailyBefore = service.getDailyRevenue(day);
        long monthlyBefore = service.getMonthlyRevenue(YearMonth.of(2026, 12));
        try {
            doctorService.createDoctor(new DoctorInput(doctorId, "Trần Đức Minh - bác sĩ dữ liệu thử",
                    "01/01/1980", null, "0900000000", null, true, false));
            long[] fees = {200000, 350000, 100000, 500000, 700000};
            for (int i = 0; i < 5; i++) {
                patientService.createPatient(patient(patientIds.get(i), doctorId,
                        i == 0 ? "Nguyễn Thị Bích Ngọc - dữ liệu thử" : "QA_%_" + prefix + " " + i,
                        "0900123456", fees[i]));
            }
            patientService.createPatient(new PatientInput(patientIds.get(5), "Unexamined fixture", "01/01/2000",
                    null, "0900000000", null, null, false, null, null, null));
            expect("invoice", () -> service.getInvoiceForPatient(patientIds.get(0)));
            check(new InvoiceDao().findInvoiceByPatientId(patientIds.get(0)) == null, "View without invoice does not write database");
            expect("patientId", () -> service.getInvoiceForPatient(prefix + "M"));
            expect("visit", () -> service.createInvoiceForPatient(patientIds.get(5)));
            expect("issueDate", () -> service.createInvoiceForPatient(patientIds.get(0), null));

            var pool = Executors.newFixedThreadPool(3);
            Invoice first;
            try {
                CountDownLatch start = new CountDownLatch(1);
                List<Future<Invoice>> futures = new ArrayList<>();
                for (int i = 0; i < 3; i++) {
                    futures.add(pool.submit(() -> {
                        start.await();
                        return service.createInvoiceForPatient(patientIds.get(0), day);
                    }));
                }
                start.countDown();
                first = futures.get(0).get();
                for (Future<Invoice> future : futures) {
                    check(future.get().invoiceId().equals(first.invoiceId()), "Concurrent create returns the same invoice");
                }
            } finally { pool.shutdownNow(); }
            check(first.invoiceId().length() == 20 && first.amount() == 200000, "Generate stable ID and take fee from MySQL");
            check(first.patientName().equals("Nguyễn Thị Bích Ngọc - dữ liệu thử")
                    && first.patientPhoneNumber().equals("0900123456"), "Snapshot patient name and phone number");
            check(service.findInvoiceById(first.invoiceId()).patientId().equals(patientIds.get(0)), "Read invoice by ID");
            check(patientService.findPatientById(patientIds.get(0)).hasInvoice(), "Patient table can see invoice state");
            Invoice repeated = service.createInvoiceForPatient(patientIds.get(0), day.plusDays(10));
            check(repeated.invoiceId().equals(first.invoiceId()) && repeated.issueDate().equals(day), "Repeated click does not change invoice date or total");

            LocalDate[] dates = {day, day, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 30), LocalDate.of(2027, 1, 1)};
            Invoice second = null;
            for (int i = 1; i < 5; i++) {
                Invoice invoice = service.createInvoiceForPatient(patientIds.get(i), dates[i]);
                if (i == 1) second = invoice;
            }
            check(service.searchInvoices(prefix).size() == 5, "Search by patient ID");
            check(service.searchInvoices("QA_%_" + prefix).size() == 4, "Search literal percent and underscore in stored patient name");
            check(service.searchInvoices("' OR 1=1 -- " + prefix).isEmpty(), "Parameterized invoice search");
            check(service.getAllInvoices().stream().anyMatch(i -> i.invoiceId().equals(first.invoiceId())), "Read all invoices");
            check(service.getDailyRevenue(day) == dailyBefore + 550000, "Daily total is 550000 VND");
            check(service.getMonthlyRevenue(YearMonth.of(2026, 12)) == monthlyBefore + 650000, "Monthly total is 650000 VND; exclude next month");
            check(service.getTotalRevenue(LocalDate.of(1600, 1, 1), LocalDate.of(1600, 1, 2)) == 0, "Empty period returns zero");
            expect("period", () -> service.getTotalRevenue(day, day));
            expect("period", () -> service.getTotalRevenue(day.plusDays(1), day));
            expect("period", () -> service.getMonthlyRevenue(null));
            service.updateInvoiceDate(second.invoiceId(), day.plusDays(1));
            check(service.getDailyRevenue(day) == dailyBefore + 200000, "Update issue date updates daily totals");
            service.updateInvoiceDate(second.invoiceId(), day);

            patientService.updatePatient(patientIds.get(0), patient(patientIds.get(0), doctorId, "Tên hồ sơ đã sửa", "0900999999", 200000));
            Invoice snapshot = service.getInvoiceForPatient(patientIds.get(0));
            check(snapshot.patientName().equals(first.patientName()) && snapshot.patientPhoneNumber().equals(first.patientPhoneNumber()),
                    "Editing patient does not change invoice name or phone snapshot");
            expect("visit", () -> patientService.updatePatient(patientIds.get(0), patient(patientIds.get(0), doctorId, "Tên", "0900999999", 1)));
            try {
                execute("UPDATE hoa_don SET so_tien=1 WHERE ma_hoa_don=?", first.invoiceId());
                throw new AssertionError("Invoice amount must be immutable");
            } catch (SQLException ex) { check(ex.getErrorCode() == 1644, "Database prevents direct amount change"); }
            doctorService.updateAppointmentStatus(doctorId, false);
            check(service.getInvoiceForPatient(patientIds.get(0)).doctorName().contains("Trần Đức Minh"), "Invoice still displays inactive doctor");

            service.exportPatientInvoicePdf(patientIds.get(0), normalPdf);
            check(Files.size(normalPdf) > 1000, "Print creates an actual PDF file");
            try (PDDocument pdf = Loader.loadPDF(normalPdf.toFile())) {
                String text = new PDFTextStripper().getText(pdf);
                check(pdf.getNumberOfPages() == 1, "Normal invoice fits one A4 page");
                check(text.contains("HÓA ĐƠN KHÁM BỆNH") && text.contains(first.patientName())
                        && text.contains("0900123456") && !text.contains("0900999999"), "PDF contains Vietnamese and stored snapshot values");
                check(text.contains("200.000") && text.contains(first.invoiceId()) && text.contains("Trần Đức Minh"), "PDF contains invoice ID, doctor and VND amount");
                for (var name : pdf.getPage(0).getResources().getFontNames()) {
                    check(pdf.getPage(0).getResources().getFont(name).isEmbedded(), "Embed Unicode PDF font");
                }
            }
            byte[] originalBytes = Files.readAllBytes(normalPdf);
            try {
                service.exportInvoicePdf(first.invoiceId(), normalPdf);
                throw new AssertionError("Existing PDF must not be overwritten silently");
            } catch (FileAlreadyExistsException ex) {
                check(Arrays.equals(originalBytes, Files.readAllBytes(normalPdf)), "Existing PDF remains unchanged");
            }
            expect("outputFile", () -> service.exportInvoicePdf(first.invoiceId(), directory.resolve("wrong.txt")));
            expect("outputFile", () -> service.exportInvoicePdf(first.invoiceId(), null));
            expect("invoiceId", () -> service.exportInvoicePdf(prefix + "M", directory.resolve("missing-" + prefix + ".pdf")));
            try {
                service.exportInvoicePdf(first.invoiceId(), directory.resolve(prefix).resolve("invoice.pdf"));
                throw new AssertionError("Missing destination directory must fail");
            } catch (IOException ex) { check(!Files.exists(directory.resolve(prefix)), "Failed export does not create a partial output"); }

            Invoice stress = new Invoice("HDSTRESS000000000001", "BNSTRESS001", "Nguyễn Thị " + "W".repeat(90),
                    "0900123456", doctorId, "Trần Đức " + "W".repeat(90), day, day, Long.MAX_VALUE,
                    1, "PHÒNG KHÁM " + "W".repeat(138), "Địa chỉ thử " + "W".repeat(242), "0900123456");
            new InvoicePdfExporter().exportInvoice(stress, stressPdf);
            try (PDDocument pdf = Loader.loadPDF(stressPdf.toFile())) {
                String text = new PDFTextStripper().getText(pdf);
                check(text.contains("9.223.372.036.854.775.807"), "Export long VND amount without truncation");
            }
            check(service.getSuggestedPdfFileName(first.invoiceId()).equals("invoice_" + first.invoiceId() + ".pdf"), "Suggest PDF filename using invoice ID");
            service.deleteInvoice(first.invoiceId());
            check(service.getDailyRevenue(day) == dailyBefore + 350000, "After deletion daily total is 350000 VND");
            check(service.getMonthlyRevenue(YearMonth.of(2026, 12)) == monthlyBefore + 450000, "After deletion monthly total is 450000 VND");
            expect("invoiceId", () -> service.findInvoiceById(first.invoiceId()));
            expect("invoiceId", () -> service.deleteInvoice(first.invoiceId()));
            patientService.updatePatient(patientIds.get(0), patient(patientIds.get(0), doctorId, "Tên hồ sơ đã sửa", "0900999999", 210000));
            Invoice reissued = service.createInvoiceForPatient(patientIds.get(0), day);
            check(reissued.amount() == 210000 && reissued.patientName().equals("Tên hồ sơ đã sửa"), "Explicit reissue snapshots corrected patient and fee");
            doctorService.updateAppointmentStatus(doctorId, true);
            patientService.updatePatient(patientIds.get(5), patient(patientIds.get(5), doctorId, "Zero fee fixture", "0900000000", 0));
            check(service.createInvoiceForPatient(patientIds.get(5), day).amount() == 0, "Allow a valid zero-fee invoice");
            System.out.println("PDF_NORMAL=" + normalPdf);
            System.out.println("PDF_STRESS=" + stressPdf);
        } finally {
            for (String patientId : patientIds) execute("DELETE FROM hoa_don WHERE ma_benh_nhan=?", patientId);
            for (String patientId : patientIds) execute("DELETE FROM benh_nhan WHERE ma_benh_nhan=?", patientId);
            execute("DELETE FROM bac_si WHERE ma_bac_si=?", doctorId);
            System.out.println("Removed this test's fake database records.");
        }
        check(service.getDailyRevenue(day) == dailyBefore && service.getMonthlyRevenue(YearMonth.of(2026, 12)) == monthlyBefore,
                "Restore original totals after cleanup");
        System.out.println("PASS " + passed + " invoice/PDF integration checks.");
    }

    private static PatientInput patient(String id, String doctorId, String name, String phone, long fee) {
        return new PatientInput(id, name, "01/01/2000", null, phone, null, null,
                true, doctorId, "01/11/2026", Long.toString(fee));
    }

    private static void execute(String sql, String... values) throws Exception {
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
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
        } catch (ValidationException ex) { check(field.equals(ex.getField()), "Reject invalid " + field); }
    }
}
