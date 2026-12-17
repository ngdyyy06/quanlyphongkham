package quanly_phongkham.model.clinic;

public record ClinicInfo(
        int clinicId,
        String clinicName
) {
    public ClinicInfo(int clinicId, String clinicName) {
        this.clinicId = clinicId;
        this.clinicName = clinicName;
    }

    public int clinicId() {
        return this.clinicId;
    }

    public String clinicName() {
        return this.clinicName;
    }
}