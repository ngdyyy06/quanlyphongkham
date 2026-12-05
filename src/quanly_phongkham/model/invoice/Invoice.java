package quanly_phongkham.model.invoice;

import java.time.LocalDate;

/** Stored invoice values plus doctor/clinic details read from MySQL for display. */
public record Invoice(String invoiceId, String patientId, String patientName,
        String patientPhoneNumber, String doctorId, String doctorName,
        LocalDate issueDate, LocalDate visitDate, long amount,
        int clinicId, String clinicName, String clinicAddress, String clinicPhoneNumber) {
}
