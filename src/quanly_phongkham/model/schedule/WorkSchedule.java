package quanly_phongkham.model.schedule;
import java.time.LocalDate;
import java.time.LocalTime;
public record WorkSchedule(long id, String doctorId, String doctorName, LocalDate date,
        LocalTime start, LocalTime end, int minutes, boolean available) { }
