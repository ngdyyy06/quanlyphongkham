package quanly_phongkham.model.patient;

/** Raw form values. Dates use dd/MM/yyyy; fees are integer VND without separators. */
public record PatientInput(String patientId, String fullName, String dateOfBirth,
        String gender, String phoneNumber, String email, String address,
        boolean hasVisit, String doctorId, String visitDate, String examinationFee) {
}
