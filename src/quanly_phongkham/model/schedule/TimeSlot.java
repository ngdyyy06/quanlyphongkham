package quanly_phongkham.model.schedule;
import java.time.LocalDateTime;
public record TimeSlot(long id, long scheduleId, String doctorId, LocalDateTime start,
        LocalDateTime end, boolean available, boolean accepting) {
    @Override public String toString() { return start.toLocalTime() + " – " + end.toLocalTime(); }
}
