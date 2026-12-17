package quanly_phongkham.service.clinic;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.model.clinic.ClinicStatistics;
import quanly_phongkham.service.doctor.DoctorService;
import quanly_phongkham.service.invoice.InvoiceService;

public class ClinicService {
    private final InvoiceService invoiceService = new InvoiceService();
    private final DoctorService doctorService = new DoctorService();

    public long getDailyRevenue(LocalDate date) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return invoiceService.getDailyRevenue(date);
    }

    public long getMonthlyRevenue(YearMonth month) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return invoiceService.getMonthlyRevenue(month);
    }

    public long countOnDutyDoctors() throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return doctorService.countOnDutyDoctors();
    }

    public ClinicStatistics getStatistics(LocalDate referenceDate)
            throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        long dailyRevenue = getDailyRevenue(referenceDate);
        long monthlyRevenue = getMonthlyRevenue(YearMonth.from(referenceDate));
        long onDutyCount = countOnDutyDoctors();
        return new ClinicStatistics(referenceDate, dailyRevenue, monthlyRevenue, onDutyCount);
    }

    public ClinicStatistics getCurrentStatistics() throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return getStatistics(LocalDate.now());
    }
}
