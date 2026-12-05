package quanly_phongkham.model.doctor;

public record DoctorOption(String doctorId, String fullName, boolean acceptsAppointments) {
    @Override
    public String toString() {
        return doctorId + " - " + fullName + (acceptsAppointments ? "" : " (ngừng nhận khám)");
    }
}
