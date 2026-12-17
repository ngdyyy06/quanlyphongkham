package quanly_phongkham.service.patient;

import java.sql.SQLException;
import quanly_phongkham.common.exception.ValidationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Objects;
import quanly_phongkham.dao.patient.PatientDao;
import quanly_phongkham.dao.clinic.ClinicDao;
import quanly_phongkham.dao.doctor.DoctorDao;
import quanly_phongkham.model.doctor.DoctorOption;
import quanly_phongkham.model.patient.Patient;
import quanly_phongkham.model.clinic.ClinicInfo;
import quanly_phongkham.model.patient.PatientInput;

public class PatientService {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private final PatientDao dao = new PatientDao();
    private final ClinicDao clinicDao = new ClinicDao();
    private final DoctorDao doctorDao = new DoctorDao();

    public List<Patient> getAllPatients() throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return searchPatients("");
    }

    public List<Patient> searchPatients(String keyword) throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return dao.searchPatients(trimToEmpty(keyword));
    }

    public Patient findPatientById(String patientId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        Patient b = dao.findPatientById(trimToEmpty(patientId));
        if (b == null) {
            throw new ValidationException("patientId", "Hồ sơ không còn tồn tại. Hãy tải lại danh sách.");
        }
        return b;
    }

    public ClinicInfo getClinic() throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return clinicDao.getClinic();
    }

    public List<DoctorOption> getAvailableDoctors() throws SQLException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return doctorDao.getAvailableDoctors(null);
    }

    public List<DoctorOption> getAvailableDoctorsForPatient(String patientId)
            throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        return doctorDao.getAvailableDoctors(findPatientById(patientId).doctorId());
    }

    public void createPatient(PatientInput input) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        createPatient(mapPatientInput(input));
    }

    public void updatePatient(String originalPatientId, PatientInput input)
            throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        updatePatient(originalPatientId, mapPatientInput(input));
    }

    public void createPatient(Patient patient) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        savePatient(patient, true);
    }

    public void updatePatient(String originalPatientId, Patient patient)
            throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        if (patient == null || !trimToEmpty(originalPatientId).equals(trimToEmpty(patient.patientId()))) {
            throw new ValidationException("patientId", "Không được thay đổi mã bệnh nhân khi sửa hồ sơ.");
        }
        savePatient(patient, false);
    }

    private void savePatient(Patient input, boolean isNewPatient) throws SQLException, ValidationException {
        Patient b = validatePatient(input);
        Patient old = isNewPatient ? null : findPatientById(b.patientId());
        if (old != null && old.hasInvoice()
                && (!Objects.equals(old.doctorId(), b.doctorId())
                || !Objects.equals(old.visitDate(), b.visitDate())
                || !Objects.equals(old.examinationFee(), b.examinationFee())
                || old.clinicId() != b.clinicId())) {
            throw new ValidationException("visit", "Đã có hóa đơn, không được thay đổi thông tin khám.");
        }
        if (b.doctorId() != null) {
            String currentDoctorId = old == null ? null : old.doctorId();
            boolean validDoctor = doctorDao.getAvailableDoctors(currentDoctorId).stream()
                    .anyMatch(bs -> bs.doctorId().equals(b.doctorId()));
            if (!validDoctor) {
                throw new ValidationException("doctorId", "Bác sĩ không tồn tại hoặc đã ngừng nhận khám. Hãy mở lại hồ sơ.");
            }
        }
        try {
            if (isNewPatient) {
                dao.insertPatient(b);
            } else if (!dao.updatePatient(b)) {
                throw new ValidationException("patientId", "Hồ sơ không còn tồn tại. Hãy tải lại danh sách.");
            }
        } catch (SQLException ex) {
            throw translateSqlException(ex);
        }
    }

    public void deletePatient(String patientId) throws SQLException, ValidationException {
        quanly_phongkham.common.security.Access.require(quanly_phongkham.model.account.Role.ADMIN);
        Patient b = findPatientById(patientId);
        if (b.hasInvoice() || b.visitDate() != null) {
            throw new ValidationException("visit", "Không xóa hồ sơ đã ghi nhận khám hoặc có hóa đơn. Hãy xem lại hồ sơ.");
        }
        try {
            if (!dao.deleteUnexaminedPatient(b.patientId())) {
                throw new ValidationException("patientId", "Hồ sơ vừa thay đổi hoặc không còn tồn tại. Hãy tải lại danh sách.");
            }
        } catch (SQLException ex) {
            throw translateSqlException(ex);
        }
    }

    private Patient validatePatient(Patient b) throws ValidationException {
        if (b == null) {
            throw new ValidationException("patient", "Chưa có thông tin bệnh nhân.");
        }
        String patientId = trimToEmpty(b.patientId());
        if (!patientId.matches("[A-Za-z0-9_-]{1,20}")) {
            throw new ValidationException("patientId", "Mã bệnh nhân gồm 1–20 chữ không dấu, chữ số, dấu _ hoặc -.");
        }
        String fullName = requireText(b.fullName(), "fullName", "Họ tên", 100);
        if (b.dateOfBirth() == null || b.dateOfBirth().isBefore(LocalDate.of(1000, 1, 1))
                || b.dateOfBirth().isAfter(LocalDate.now())) {
            throw new ValidationException("dateOfBirth", "Ngày sinh không hợp lệ hoặc ở tương lai.");
        }
        String phone = trimToEmpty(b.phoneNumber());
        if (!phone.matches("\\+?[0-9]{8,15}")) {
            throw new ValidationException("phoneNumber", "Số điện thoại gồm 8–15 chữ số, có thể bắt đầu bằng +.");
        }
        String email = normalizeOptionalText(b.email(), "email", "Email", 150);
        if (email != null && !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new ValidationException("email", "Email không hợp lệ.");
        }
        String address = normalizeOptionalText(b.address(), "address", "Địa chỉ", 255);
        String gender = normalizeOptionalText(b.gender(), "gender", "Giới tính", 20);
        boolean unexamined = b.doctorId() == null && b.visitDate() == null && b.examinationFee() == null;
        if (!unexamined && (trimToEmpty(b.doctorId()).isEmpty() || b.visitDate() == null
                || b.examinationFee() == null || b.examinationFee() < 0)) {
            throw new ValidationException("visit", "Thông tin khám phải có đủ bác sĩ, ngày khám và phí nguyên VND không âm.");
        }
        if (b.visitDate() != null && (b.visitDate().isBefore(b.dateOfBirth())
                || b.visitDate().isAfter(LocalDate.of(9999, 12, 31)))) {
            throw new ValidationException("visitDate", "Ngày khám không hợp lệ hoặc trước ngày sinh.");
        }
        if (b.clinicId() != 1) {
            throw new ValidationException("visit", "Phòng khám không hợp lệ.");
        }
        return new Patient(patientId, fullName, b.dateOfBirth(), gender, phone, email, address,
                b.clinicId(), unexamined ? null : trimToEmpty(b.doctorId()), b.visitDate(),
                b.examinationFee(), null, null, false);
    }

    private Patient mapPatientInput(PatientInput input) throws ValidationException {
        if (input == null) {
            throw new ValidationException("patient", "Chưa có thông tin bệnh nhân.");
        }
        LocalDate birthDate = parseDate(input.dateOfBirth(), "dateOfBirth", "Ngày sinh");
        String doctorId = null;
        LocalDate visitDate = null;
        Long fee = null;
        if (input.hasVisit()) {
            doctorId = requireText(input.doctorId(), "doctorId", "Mã bác sĩ", 20);
            visitDate = parseDate(input.visitDate(), "visitDate", "Ngày khám");
            String rawFee = trimToEmpty(input.examinationFee());
            if (!rawFee.matches("[0-9]+")) {
                throw new ValidationException("examinationFee", "Phí khám phải là số nguyên VND không âm, không có dấu phân cách.");
            }
            try {
                fee = Long.valueOf(rawFee);
            } catch (NumberFormatException ex) {
                throw new ValidationException("examinationFee", "Phí khám vượt quá giới hạn cho phép.");
            }
        }
        return new Patient(input.patientId(), input.fullName(), birthDate, input.gender(),
                input.phoneNumber(), input.email(), input.address(), 1,
                doctorId, visitDate, fee, null, null, false);
    }

    private LocalDate parseDate(String input, String field, String label) throws ValidationException {
        try {
            return LocalDate.parse(trimToEmpty(input), DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new ValidationException(field, label + " phải là ngày hợp lệ theo định dạng dd/MM/yyyy.");
        }
    }

    private SQLException translateSqlException(SQLException ex) throws ValidationException {
        switch (ex.getErrorCode()) {
            case 1062 -> throw new ValidationException("patientId", "Mã bệnh nhân đã tồn tại.");
            case 1451 -> throw new ValidationException("visit", "Hồ sơ đang được tài khoản hoặc hóa đơn sử dụng, không thể xóa.");
            case 1452 -> throw new ValidationException("visit", "Bác sĩ hoặc phòng khám không còn tồn tại. Hãy tải lại dữ liệu.");
            case 1644 -> throw new ValidationException("visit", "Thông tin khám vừa thay đổi hoặc đã có hóa đơn. Hãy mở lại hồ sơ.");
            case 4025, 3819 -> throw new ValidationException("visit", "Dữ liệu không đáp ứng ràng buộc của database.");
            default -> { return ex; }
        }
    }

    private String requireText(String value, String field, String label, int max) throws ValidationException {
        String result = trimToEmpty(value);
        if (result.isEmpty() || result.length() > max) {
            throw new ValidationException(field, label + " không được trống và tối đa " + max + " ký tự.");
        }
        return result;
    }

    private String normalizeOptionalText(String value, String field, String label, int max) throws ValidationException {
        String result = trimToEmpty(value);
        if (result.length() > max) {
            throw new ValidationException(field, label + " tối đa " + max + " ký tự.");
        }
        return result.isEmpty() ? null : result;
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
