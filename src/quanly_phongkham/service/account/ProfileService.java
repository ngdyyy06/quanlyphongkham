package quanly_phongkham.service.account;

import java.sql.*;
import java.time.LocalDate;
import java.util.UUID;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.common.security.Access;
import quanly_phongkham.dao.account.AccountDao;
import quanly_phongkham.dao.patient.ProfileDao;
import quanly_phongkham.model.account.*;
import quanly_phongkham.model.patient.PatientProfile;

public class ProfileService {
    private final AccountDao accounts=new AccountDao();
    private final ProfileDao profiles=new ProfileDao();
    public PatientProfile get(long accountId) throws SQLException,ValidationException {
        return Jdbc.read(c->{
            Account current=Access.authenticated(c);
            if(current.role()!=Role.ADMIN && current.accountId()!=accountId) throw new SecurityException("Không được xem hồ sơ người khác.");
            Account account=accounts.findById(c,accountId,false);
            if(account==null) throw new ValidationException("account","Tài khoản không tồn tại.");
            String patientId=accounts.patientId(c,accountId);
            if(patientId==null) return new PatientProfile(null,"",null,"",account.phoneNumber(),account.email(),"",null,null,null);
            return profiles.find(c,patientId,false);
        });
    }
    public String save(long accountId,String name,LocalDate birth,String gender,String address) throws SQLException,ValidationException {
        if(name==null || name.isBlank() || name.trim().length()>100) throw new ValidationException("name","Họ tên bắt buộc, tối đa 100 ký tự.");
        if(birth==null || birth.isBefore(LocalDate.of(1000,1,1)) || birth.isAfter(LocalDate.now())) throw new ValidationException("birth","Ngày sinh không hợp lệ.");
        if(gender==null) gender="";
        if(address==null) address="";
        if(gender.length()>20 || address.length()>255) throw new ValidationException("profile","Giới tính tối đa 20 ký tự, địa chỉ tối đa 255 ký tự.");
        final String validGender=gender.trim(),validAddress=address.trim();
        return Jdbc.transaction(c->{
            Access.require(c,Role.ADMIN);
            Account account=new AccountService().requireCustomer(c,accountId,true);
            String id=accounts.patientId(c,accountId);
            boolean creating=id==null;
            if(creating) id="BN"+UUID.randomUUID().toString().replace("-","").substring(0,18).toUpperCase(java.util.Locale.ROOT);
            else profiles.find(c,id,true);
            PatientProfile profile=new PatientProfile(id,name.trim(),birth,validGender,account.phoneNumber(),account.email(),validAddress,null,null,null);
            if(creating) {profiles.insert(c,profile);accounts.link(c,accountId,id);}
            else profiles.update(c,profile);
            return id;
        });
    }
    public void linkExisting(long accountId,String patientId,boolean verified) throws SQLException,ValidationException {
        if(!verified) throw new ValidationException("verified","Admin phải xác minh khách hàng và hồ sơ cũ trước khi liên kết.");
        if(patientId==null || patientId.isBlank()) throw new ValidationException("patientId","Hãy nhập mã bệnh nhân đã xác minh.");
        Jdbc.transaction(c->{
            Access.require(c,Role.ADMIN);new AccountService().requireCustomer(c,accountId,true);
            String linked=accounts.patientId(c,accountId);
            if(linked!=null) {
                if(linked.equalsIgnoreCase(patientId.trim())) return null;
                throw new ValidationException("patientId","Tài khoản đã có hồ sơ, không được ghi đè liên kết.");
            }
            if(profiles.find(c,patientId.trim(),true)==null) throw new ValidationException("patientId","Hồ sơ không tồn tại.");
            if(profiles.hasOwner(c,patientId.trim())) throw new ValidationException("patientId","Hồ sơ đã liên kết tài khoản khác.");
            accounts.link(c,accountId,patientId.trim());return null;
        });
    }
}
