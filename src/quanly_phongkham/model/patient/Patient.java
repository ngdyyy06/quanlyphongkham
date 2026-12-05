package quanly_phongkham.model.patient;

import java.time.LocalDate;

/** Du lieu ho so va mot lan visit, dung dung cau truc MySQL hien tai. */
public record Patient(String patientId, String fullName, LocalDate dateOfBirth,
        String gender, String phoneNumber, String email, String address,
        int clinicId, String doctorId, LocalDate visitDate, Long examinationFee,
        String doctorName, String clinicName, boolean hasInvoice) {
}
