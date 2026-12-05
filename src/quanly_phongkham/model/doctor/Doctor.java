package quanly_phongkham.model.doctor;

import java.time.LocalDate;

/** A doctor read from MySQL. Null rating means the doctor has not been rated. */
public record Doctor(String doctorId, String fullName, LocalDate dateOfBirth,
        String gender, String phoneNumber, String email, int clinicId,
        boolean acceptsAppointments, boolean onDuty, Integer rating) {
}
