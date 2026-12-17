package quanly_phongkham.service.account;

import java.sql.*;
import java.util.List;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.common.security.*;
import quanly_phongkham.dao.account.AccountDao;
import quanly_phongkham.model.account.*;
import quanly_phongkham.service.auth.AuthService;

public class AccountService {
    private final AccountDao dao=new AccountDao();
    private final AuthService auth=new AuthService();
    public List<CustomerAccount> search(String keyword) throws SQLException,ValidationException {
        return Jdbc.read(c->{Access.require(c,Role.ADMIN);return dao.search(c,keyword);});
    }
    public Account mine() throws SQLException,ValidationException {
        return Jdbc.read(c->Access.authenticated(c));
    }
    public Account find(long id) throws SQLException,ValidationException {
        return Jdbc.read(c->{Access.require(c,Role.ADMIN);return requireCustomer(c,id,false);});
    }
    public Account requireCustomer(Connection c,long id,boolean lock) throws SQLException,ValidationException {
        Access.require(c,Role.ADMIN);
        Account account=dao.findById(c,id,lock);
        if (account==null || account.role()!=Role.CUSTOMER) throw new ValidationException("account","Không tìm thấy tài khoản khách hàng.");
        return account;
    }
    public void update(long id,String email,String phone) throws SQLException,ValidationException {
        String validEmail=auth.validateEmail(email),validPhone=auth.validatePhone(phone);
        try {
            Jdbc.transaction(c->{Access.require(c,Role.ADMIN);requireCustomer(c,id,true);dao.updateContacts(c,id,validEmail,validPhone);return null;});
        } catch (SQLException ex) {
            if (ex.getErrorCode()==1062) throw new ValidationException("account","Email hoặc số điện thoại đã được sử dụng.");
            throw ex;
        }
    }
    public void setActive(long id,boolean active) throws SQLException,ValidationException {
        Jdbc.transaction(c->{Access.require(c,Role.ADMIN);requireCustomer(c,id,true);dao.setActive(c,id,active);return null;});
    }
    public void resetPassword(long id,char[] password) throws SQLException,ValidationException {
        auth.validatePassword(password);
        String hash=new PasswordHasher().hash(password);
        Jdbc.transaction(c->{Access.require(c,Role.ADMIN);requireCustomer(c,id,true);dao.setPassword(c,id,hash);return null;});
    }
    public void changePassword(char[] oldPassword,char[] newPassword) throws SQLException,ValidationException {
        auth.validatePassword(newPassword);
        Jdbc.transaction(c->{
            Account current=Access.authenticated(c);
            Account locked=dao.findById(c,current.accountId(),true);
            if(locked==null || !locked.active() || locked.role()!=current.role()) throw new SecurityException("Tài khoản không còn hoạt động.");
            if (!new PasswordHasher().verify(oldPassword,dao.passwordHash(c,current.accountId()))) {
                throw new ValidationException("password","Mật khẩu hiện tại không chính xác.");
            }
            dao.setPassword(c,current.accountId(),new PasswordHasher().hash(newPassword));return null;
        });
    }
    public void delete(long id) throws SQLException,ValidationException {
        Jdbc.transaction(c->{
            Access.require(c,Role.ADMIN);requireCustomer(c,id,true);
            if (dao.patientId(c,id)!=null || dao.hasHistory(c,id)) {
                throw new ValidationException("account","Tài khoản có hồ sơ hoặc lịch sử. Hãy khóa thay vì xóa.");
            }
            dao.delete(c,id);return null;
        });
    }
}
