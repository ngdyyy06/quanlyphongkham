package quanly_phongkham.model.doctor;

/** Rating is changed through updateDoctorRating, independently of personal information. */
public record DoctorInput(String doctorId, String fullName, String dateOfBirth,
        String gender, String phoneNumber, String email,
        boolean acceptsAppointments, boolean onDuty) {
}
