package quanly_phongkham.model.doctor;

// Lưu trữ thông tin bác sĩ để hiển thị trong danh sách lựa chọn.

public record DoctorOption(
        String doctorId,
        String fullName,
        boolean acceptsAppointments
) {

    // Ghi đè phương thức toString để định dạng nội dung hiển thị.
    @Override
    public String toString() {

        String result = doctorId + " - " + fullName;

        // Kiểm tra trạng thái nhận lịch khám của bác sĩ.
        if (acceptsAppointments == false) {
            result = result + " (ngừng nhận khám)";
        }

        return result;
    }
}