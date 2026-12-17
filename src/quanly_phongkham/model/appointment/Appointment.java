package quanly_phongkham.model.appointment;
import java.time.LocalDateTime;
public record Appointment(long id, long accountId, String patientId, String patientName,
        String email, String phone, long slotId, long scheduleId, String doctorId, String doctorName,
        LocalDateTime start, LocalDateTime end, AppointmentStatus status, String reason,
        String rejectionReason, Long fee, String invoiceId, boolean transferred, Integer stars) { }
