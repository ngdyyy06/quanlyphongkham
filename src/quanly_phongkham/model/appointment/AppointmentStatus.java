package quanly_phongkham.model.appointment;
public enum AppointmentStatus {
    PENDING("Chờ duyệt"), CONFIRMED("Đã duyệt"), IN_PROGRESS("Đang khám"),
    COMPLETED("Đã khám xong"), REJECTED("Đã từ chối"), CANCELLED("Đã hủy"), NO_SHOW("Không đến khám");
    private final String label;
    AppointmentStatus(String label) { this.label=label; }
    @Override public String toString() { return label; }
    public boolean canChangeTo(AppointmentStatus next) {
        if (this==PENDING) return next==CONFIRMED || next==REJECTED || next==CANCELLED;
        if (this==CONFIRMED) return next==IN_PROGRESS || next==CANCELLED || next==NO_SHOW;
        if (this==IN_PROGRESS) return next==COMPLETED;
        return false;
    }
}
