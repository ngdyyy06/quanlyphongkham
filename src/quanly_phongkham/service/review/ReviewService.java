package quanly_phongkham.service.review;
import java.sql.*;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.common.security.Access;
import quanly_phongkham.dao.review.ReviewDao;
import quanly_phongkham.model.account.*;
import quanly_phongkham.model.appointment.*;
import quanly_phongkham.service.appointment.AppointmentService;
public class ReviewService {
    public void submit(long appointmentId,int stars,String comment) throws SQLException,ValidationException {
        if(stars<1 || stars>5) throw new ValidationException("stars","Số sao phải từ 1 đến 5.");
        if(comment==null) comment="";
        if(comment.length()>1000) throw new ValidationException("comment","Nhận xét tối đa 1000 ký tự.");
        final String note=comment.trim();
        try {
            Jdbc.transaction(c->{
                Account current=Access.require(c,Role.CUSTOMER);
                Appointment a=new AppointmentService().lock(c,appointmentId);
                if(a.accountId()!=current.accountId()) throw new SecurityException("Không được đánh giá lần khám của người khác.");
                if(a.status()!=AppointmentStatus.COMPLETED) throw new ValidationException("appointment","Chỉ đánh giá sau khi khám xong.");
                new ReviewDao().insert(c,appointmentId,stars,note);return null;
            });
        } catch(SQLException ex) {
            if(ex.getErrorCode()==1062) throw new ValidationException("review","Lần khám này đã được đánh giá.");
            throw ex;
        }
    }
}
