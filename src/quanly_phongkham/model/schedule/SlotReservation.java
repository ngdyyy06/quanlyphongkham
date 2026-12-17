package quanly_phongkham.model.schedule;
import quanly_phongkham.model.appointment.AppointmentStatus;
public record SlotReservation(TimeSlot slot, Long appointmentId, AppointmentStatus status) { }
