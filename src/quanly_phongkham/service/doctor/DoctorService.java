package quanly_phongkham.service.doctor;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.dao.doctor.DoctorDao;
import quanly_phongkham.model.doctor.Doctor;
import quanly_phongkham.model.doctor.DoctorInput;
import quanly_phongkham.model.doctor.DoctorOption;

public class DoctorService {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private final DoctorDao doctorDao = new DoctorDao();

    public List<Doctor> getAllDoctors() throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return searchDoctors("");
    }

    public List<Doctor> searchDoctors(String keyword) throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return doctorDao.searchDoctors(trimToEmpty(keyword));
    }

    public Doctor findDoctorById(String doctorId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        Doctor doctor = doctorDao.findDoctorById(trimToEmpty(doctorId));
        if (doctor == null) throw missingDoctor();
        return doctor;
    }

    public List<DoctorOption> getAvailableDoctors() throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return doctorDao.getAvailableDoctors(null);
    }

    public void createDoctor(DoctorInput input) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        Doctor doctor = validateDoctor(input);
        try {
            doctorDao.insertDoctor(doctor);
        } catch (SQLException ex) {
            throw translateSqlException(ex);
        }
    }

    public void updateDoctor(String originalDoctorId, DoctorInput input)
            throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        Doctor doctor = validateDoctor(input);
        if (!trimToEmpty(originalDoctorId).equals(doctor.doctorId())) {
            throw new ValidationException("doctorId", "Không được thay đổi mã bác sĩ khi sửa.");
        }
        try {
            requireUpdated(doctorDao.updateDoctor(doctor));
        } catch (SQLException ex) {
            throw translateSqlException(ex);
        }
    }

    public void updateAppointmentStatus(String doctorId, boolean acceptsAppointments)
            throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        try {
            requireUpdated(doctorDao.updateAppointmentStatus(trimToEmpty(doctorId), acceptsAppointments));
        } catch (SQLException ex) {
            throw translateSqlException(ex);
        }
    }

    public void updateOnDutyStatus(String doctorId, boolean onDuty)
            throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        try {
            requireUpdated(doctorDao.updateOnDutyStatus(trimToEmpty(doctorId), onDuty));
        } catch (SQLException ex) {
            throw translateSqlException(ex);
        }
    }


    public long countAvailableDoctors() throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return doctorDao.countAvailableDoctors();
    }

    public long countOnDutyDoctors() throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return doctorDao.countOnDutyDoctors();
    }

    public boolean hasClinicalRecords(String doctorId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return doctorDao.hasClinicalRecords(findDoctorById(doctorId).doctorId());
    }

    public void deleteDoctor(String doctorId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        Doctor doctor = findDoctorById(doctorId);
        if (doctorDao.hasClinicalRecords(doctor.doctorId())) {
            throw new ValidationException("doctorId", "Bác sĩ đã có dữ liệu khám hoặc hóa đơn, không thể xóa. Có thể chuyển sang ngừng nhận khám.");
        }
        try {
            if (!doctorDao.deleteUnreferencedDoctor(doctor.doctorId())) {
                throw new ValidationException("doctorId", "Dữ liệu bác sĩ vừa thay đổi hoặc đã có hồ sơ khám. Hãy tải lại danh sách.");
            }
        } catch (SQLException ex) {
            throw translateSqlException(ex);
        }
    }

    private Doctor validateDoctor(DoctorInput input) throws ValidationException {
        if (input == null) throw new ValidationException("doctor", "Chưa có thông tin bác sĩ.");
        String id = trimToEmpty(input.doctorId());

        if (!id.matches("[A-Za-z0-9_-]{1,20}")) {
            throw new ValidationException("doctorId", "Mã bác sĩ gồm 1–20 chữ không dấu, chữ số, dấu _ hoặc -.");
        }

        String name = normalizeText(input.fullName(), "fullName", "Họ tên", 100);
        if (name == null) throw new ValidationException("fullName", "Họ tên không được trống.");
        LocalDate birthDate = null;
        String rawDate = trimToEmpty(input.dateOfBirth());

        if (!rawDate.isEmpty()) {
            try {
                birthDate = LocalDate.parse(rawDate, DATE_FORMAT);
            } catch (DateTimeParseException ex) {
                throw new ValidationException("dateOfBirth", "Ngày sinh phải là ngày hợp lệ theo định dạng dd/MM/yyyy.");
            }

            if (birthDate.isBefore(LocalDate.of(1000, 1, 1)) || birthDate.isAfter(LocalDate.now())) {
                throw new ValidationException("dateOfBirth", "Ngày sinh không hợp lệ hoặc ở tương lai.");
            }
        }

        String gender = normalizeText(input.gender(), "gender", "Giới tính", 20);

        String phone = normalizeText(input.phoneNumber(), "phoneNumber", "Số điện thoại", 20);

        if (phone != null && !phone.matches("\\+?[0-9]{8,15}")) {
            throw new ValidationException("phoneNumber", "Số điện thoại gồm 8–15 chữ số, có thể bắt đầu bằng +.");
        }

        String email = normalizeText(input.email(), "email", "Email", 150);

        if (email != null && !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new ValidationException("email", "Email không hợp lệ.");
        }

        return new Doctor(id, name, birthDate, gender, phone, email, 1,
                input.acceptsAppointments(), input.onDuty(), null);
    }

    private String normalizeText(String value, String field, String label, int maxLength)
            throws ValidationException {
        String text = trimToEmpty(value);
        if (text.length() > maxLength) {
            throw new ValidationException(field, label + " tối đa " + maxLength + " ký tự.");
        }
        return text.isEmpty() ? null : text;
    }

    private void requireUpdated(boolean updated) throws ValidationException {
        if (!updated) throw missingDoctor();
    }

    private ValidationException missingDoctor() {
        return new ValidationException("doctorId", "Bác sĩ không còn tồn tại. Hãy tải lại danh sách.");
    }

    private SQLException translateSqlException(SQLException ex) throws ValidationException {
        switch (ex.getErrorCode()) {
            case 1062 -> throw new ValidationException("doctorId", "Mã bác sĩ đã tồn tại.");
            case 1451 -> throw new ValidationException("doctorId", "Bác sĩ đang được hồ sơ khám hoặc hóa đơn sử dụng, không thể xóa.");
            case 1452 -> throw new ValidationException("clinicId", "Phòng khám không tồn tại. Hãy kiểm tra cấu hình database.");
            case 1644 -> throw new ValidationException("doctorId", "Không được thay đổi mã bác sĩ.");
            case 4025, 3819 -> throw new ValidationException("doctor", "Thông tin bác sĩ không đáp ứng ràng buộc database.");
            default -> { return ex; }
        }
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
