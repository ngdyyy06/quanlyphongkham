package quanly_phongkham.model.patient;

// Tiếp nhận và đóng gói dữ liệu bệnh nhân được nhập từ giao diện.
// Ngày tháng sử dụng định dạng dd/MM/yyyy.
// Phí khám là số nguyên VND, không chứa dấu phân cách.

public record PatientInput(
        String patientId,
        String fullName,
        String dateOfBirth,
        String gender,
        String phoneNumber,
        String email,
        String address,

        boolean hasVisit,
        String doctorId,
        String visitDate,
        String examinationFee
) {
}