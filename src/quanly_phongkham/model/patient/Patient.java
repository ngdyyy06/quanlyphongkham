package quanly_phongkham.model.patient;

import java.time.LocalDate;

// Lưu trữ thông tin hồ sơ bệnh nhân và một lần khám bệnh.
// Dữ liệu được tổ chức theo cấu trúc cơ sở dữ liệu MySQL hiện tại.

public record Patient(
        String patientId,
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        String phoneNumber,
        String email,
        String address,

        int clinicId,
        String doctorId,
        LocalDate visitDate,
        Long examinationFee,

        String doctorName,
        String clinicName,
        boolean hasInvoice
) {
}