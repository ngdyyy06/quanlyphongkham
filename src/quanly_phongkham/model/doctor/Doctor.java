package quanly_phongkham.model.doctor;
import java.time.LocalDate;
import java.math.BigDecimal;
/** Điểm tổng hợp chỉ lấy từ đánh giá hợp lệ của các lần khám hoàn tất. */
public record Doctor(String doctorId,String fullName,LocalDate dateOfBirth,String gender,
        String phoneNumber,String email,int clinicId,boolean acceptsAppointments,boolean onDuty,
        BigDecimal rating,long ratingCount) {
    public Doctor(String id,String name,LocalDate birth,String gender,String phone,String email,
            int clinic,boolean accepting,boolean onDuty,BigDecimal rating) {
        this(id,name,birth,gender,phone,email,clinic,accepting,onDuty,rating,0);
    }
    public String ratingText() {
        if(rating==null || ratingCount==0) return "Chưa có đánh giá";
        return rating.setScale(2,java.math.RoundingMode.HALF_UP).toPlainString()+"/5 ("+ratingCount+" lượt)";
    }
}
