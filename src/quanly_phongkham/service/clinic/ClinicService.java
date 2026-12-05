package quanly_phongkham.service.clinic;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.model.clinic.ClinicStatistics;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.service.invoice.InvoiceService;

/** Read-only API for the clinic dashboard; delegates to the existing MySQL-backed services. */
public class ClinicService {
    private final InvoiceService invoiceService = new InvoiceService();
    private final DoctorService doctorService = new DoctorService();

    public long getDailyRevenue(LocalDate date) throws SQLException, ValidationException {
        return invoiceService.getDailyRevenue(date);
    }

    public long getMonthlyRevenue(YearMonth month) throws SQLException, ValidationException {
        return invoiceService.getMonthlyRevenue(month);
    }

    public long countOnDutyDoctors() throws SQLException {
        return doctorService.countOnDutyDoctors();
    }

    /** Loads all three values afresh; the selected day determines the revenue month. */
    public ClinicStatistics getStatistics(LocalDate referenceDate)
            throws SQLException, ValidationException {
        long dailyRevenue = getDailyRevenue(referenceDate);
        long monthlyRevenue = getMonthlyRevenue(YearMonth.from(referenceDate));
        long onDutyCount = countOnDutyDoctors();
        return new ClinicStatistics(referenceDate, dailyRevenue, monthlyRevenue, onDutyCount);
    }

    public ClinicStatistics getCurrentStatistics() throws SQLException, ValidationException {
        return getStatistics(LocalDate.now());
    }
}
