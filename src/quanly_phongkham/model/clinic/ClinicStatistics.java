package quanly_phongkham.model.clinic;

import java.time.LocalDate;

// Lưu trữ thông tin thống kê của phòng khám.
// Doanh thu được tính theo ngày và tháng tham chiếu.
// Số bác sĩ đang trực được lấy theo trạng thái hiện tại trong database.

public record ClinicStatistics(
        LocalDate referenceDate,
        long dailyRevenue,
        long monthlyRevenue,
        long onDutyDoctorCount
) {
}