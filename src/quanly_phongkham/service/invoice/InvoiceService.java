package quanly_phongkham.service.invoice;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.dao.invoice.InvoiceDao;
import quanly_phongkham.dao.patient.PatientDao;
import quanly_phongkham.model.invoice.Invoice;
import quanly_phongkham.model.patient.Patient;

public class InvoiceService {
    private final InvoiceDao invoiceDao = new InvoiceDao();
    private final PatientDao patientDao = new PatientDao();
    private final InvoicePdfExporter pdfExporter = new InvoicePdfExporter();

    public List<Invoice> getAllInvoices() throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return searchInvoices("");
    }

    public List<Invoice> searchInvoices(String keyword) throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return invoiceDao.searchInvoices(trimToEmpty(keyword));
    }

    public Invoice findInvoiceById(String invoiceId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        Invoice invoice = invoiceDao.findInvoiceById(trimToEmpty(invoiceId));
        if (invoice == null) throw new ValidationException("invoiceId", "Hóa đơn không còn tồn tại. Hãy tải lại dữ liệu.");
        return invoice;
    }

    public Invoice getInvoiceForPatient(String patientId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        Patient patient = requirePatient(patientId);
        Invoice invoice = invoiceDao.findInvoiceByPatientId(patient.patientId());
        if (invoice == null) {
            throw new ValidationException("invoice", "Bệnh nhân chưa có hóa đơn. Hãy lập hóa đơn sau khi xác nhận phí khám.");
        }
        return invoice;
    }

    public List<Invoice> getInvoicesForPatient(String patientId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        Patient patient=requirePatient(patientId);
        return invoiceDao.findAllForPatient(patient.patientId());
    }

    public Invoice createInvoiceForPatient(String patientId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return createInvoiceForPatient(patientId, LocalDate.now());
    }

    public Invoice createInvoiceForPatient(String patientId, LocalDate issueDate)
            throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        validateDate(issueDate, "issueDate");
        Patient patient = requirePatient(patientId);

        if (patient.visitDate() == null || patient.doctorId() == null || patient.examinationFee() == null) {
            throw new ValidationException("visit", "Bệnh nhân chưa có đủ bác sĩ, ngày khám và phí khám để lập hóa đơn.");
        }

        String invoiceId = "HD" + UUID.randomUUID().toString().replace("-", "").substring(0, 18).toUpperCase(Locale.ROOT);

        try {
            return invoiceDao.createOrFindInvoice(invoiceId, patient.patientId(), issueDate);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new ValidationException("invoiceId", "Mã hóa đơn bị trùng. Hãy tải lại và thử lại.");
            }

            if (ex.getErrorCode() == 1644 || ex.getErrorCode() == 1452) {
                throw new ValidationException("visit", "Thông tin bệnh nhân/khám vừa thay đổi. Hãy tải lại trước khi lập hóa đơn.");
            }
            throw ex;
        }
    }

    public void updateInvoiceDate(String invoiceId, LocalDate issueDate) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        validateDate(issueDate, "issueDate");
        if (!invoiceDao.updateInvoiceDate(trimToEmpty(invoiceId), issueDate)) {
            throw new ValidationException("invoiceId", "Hóa đơn không còn tồn tại. Hãy tải lại dữ liệu.");
        }
    }

    public void deleteInvoice(String invoiceId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        if (invoiceDao.isAppointmentInvoice(invoiceId)) throw new ValidationException("invoice","Hóa đơn lịch hẹn là chứng từ lịch sử, không được xóa.");
        if (!invoiceDao.deleteInvoice(trimToEmpty(invoiceId))) {
            throw new ValidationException("invoiceId", "Hóa đơn không còn tồn tại. Hãy tải lại dữ liệu.");
        }
    }

    public long getTotalRevenue(LocalDate startInclusive, LocalDate endExclusive)
            throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        validateDate(startInclusive, "period");
        validateDate(endExclusive, "period");
        if (!startInclusive.isBefore(endExclusive)) {
            throw new ValidationException("period", "Ngày đầu kỳ phải trước ngày cuối loại trừ.");
        }
        return invoiceDao.getTotalRevenue(startInclusive, endExclusive);
    }

    public long getDailyRevenue(LocalDate date) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        validateDate(date, "period");
        return getTotalRevenue(date, date.plusDays(1));
    }

    public long getMonthlyRevenue(YearMonth month) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        if (month == null) throw new ValidationException("period", "Chưa chọn tháng thống kê.");
        LocalDate start = month.atDay(1);
        validateDate(start, "period");
        return getTotalRevenue(start, start.plusMonths(1));
    }

    /** Print saves a PDF of fresh persisted data, never data trusted from text fields on the form. */
    public Path exportInvoicePdf(String invoiceId, Path outputFile)
            throws SQLException, ValidationException, IOException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        validatePdfPath(outputFile);
        return pdfExporter.exportInvoice(findInvoiceById(invoiceId), outputFile);
    }

    public Path exportPatientInvoicePdf(String patientId, Path outputFile)
            throws SQLException, ValidationException, IOException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        validatePdfPath(outputFile);
        return pdfExporter.exportInvoice(getInvoiceForPatient(patientId), outputFile);
    }

    public String getSuggestedPdfFileName(String invoiceId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        String storedId = findInvoiceById(invoiceId).invoiceId();
        return "invoice_" + storedId.replaceAll("[^A-Za-z0-9_-]", "_") + ".pdf";
    }

    private Patient requirePatient(String patientId) throws SQLException, ValidationException {
        Patient patient = patientDao.findPatientById(trimToEmpty(patientId));
        if (patient == null) throw new ValidationException("patientId", "Bệnh nhân không còn tồn tại. Hãy tải lại dữ liệu.");
        return patient;
    }

    private void validateDate(LocalDate date, String field) throws ValidationException {
        if (date == null || date.getYear() < 1000 || date.getYear() > 9999) {
            throw new ValidationException(field, "Ngày không hợp lệ hoặc nằm ngoài khoảng năm 1000–9999.");
        }
    }

    private void validatePdfPath(Path path) throws ValidationException {
        if (path == null || path.getFileName() == null
                || !path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new ValidationException("outputFile", "Hãy chọn tên file có phần mở rộng .pdf.");
        }
    }

    private String trimToEmpty(String value) { return value == null ? "" : value.trim(); }
}
