package quanly_phongkham.service.invoice;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import quanly_phongkham.common.config.Jdbc;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.common.security.Access;
import quanly_phongkham.dao.invoice.InvoiceDao;
import quanly_phongkham.model.account.*;
import quanly_phongkham.model.invoice.Invoice;

public class CustomerInvoiceService {
    private final InvoiceDao dao=new InvoiceDao();
    public List<Invoice> mine() throws SQLException,ValidationException {
        return Jdbc.read(c->{Account a=Access.require(c,Role.CUSTOMER);return dao.customerInvoices(c,a.accountId());});
    }
    public Invoice find(String id) throws SQLException,ValidationException {
        return Jdbc.read(c->{
            Account a=Access.require(c,Role.CUSTOMER);Invoice invoice=dao.customerInvoice(c,a.accountId(),id);
            if(invoice==null) throw new ValidationException("invoice","Hóa đơn không tồn tại hoặc chưa được cấp quyền xem.");
            return invoice;
        });
    }
    public Path export(String id,Path output) throws SQLException,ValidationException,IOException {
        if(output==null || !output.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) throw new ValidationException("file","Hãy chọn tên file PDF.");
        return new InvoicePdfExporter().exportInvoice(find(id),output);
    }
}
