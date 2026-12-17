package quanly_phongkham.service.doctor;
import java.sql.SQLException;
import java.util.List;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.common.security.Access;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.dao.doctor.DoctorDao;
import quanly_phongkham.model.doctor.Doctor;
public class DirectoryService {
    public List<Doctor> search(String keyword) throws SQLException,ValidationException {
        Jdbc.read(c->{Access.authenticated(c);return null;});
        if(keyword==null) keyword="";
        return new DoctorDao().searchDoctors(keyword.trim());
    }
}
