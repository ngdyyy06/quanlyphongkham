package quanly_phongkham.model.invoice;

import java.time.LocalDate;

// Lưu trữ thông tin hóa đơn, bác sĩ và phòng khám.
// Dữ liệu được lấy từ MySQL để hiển thị trên giao diện.

public record Invoice(
        String invoiceId,
        String patientId,
        String patientName,
        String patientPhoneNumber,

        String doctorId,
        String doctorName,

        LocalDate issueDate,
        LocalDate visitDate,
        long amount,

        int clinicId,
        String clinicName,
        String clinicAddress,
        String clinicPhoneNumber
) {
}