package quanly_phongkham.model.clinic;

import java.time.LocalDate;

/** Revenue follows the reference day/month; on-duty count is the current database state. */
public record ClinicStatistics(LocalDate referenceDate, long dailyRevenue,
        long monthlyRevenue, long onDutyDoctorCount) {
}
