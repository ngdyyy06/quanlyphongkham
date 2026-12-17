package quanly_phongkham.model.patient;
import java.time.LocalDate;
public record PatientProfile(String patientId, String fullName, LocalDate birthDate, String gender,
        String phone, String email, String address, String legacyDoctor, LocalDate legacyVisit, Long legacyFee) { }
