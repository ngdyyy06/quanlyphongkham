package quanly_phongkham.model.doctor;

// Lưu trữ thông tin bác sĩ được nhập từ người dùng.
// Điểm được tổng hợp từ đánh giá của khách hàng sau khi hoàn tất khám.

public record DoctorInput(
        String doctorId,
        String fullName,
        String dateOfBirth,
        String gender,
        String phoneNumber,
        String email,
        boolean acceptsAppointments, // Có nhận lịch hẹn hay không
        boolean onDuty              // Có đang trực hay không
) {
}
