package quanly_phongkham.dao.invoice;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import quanly_phongkham.common.config.DatabaseConnection;
import quanly_phongkham.model.invoice.Invoice;

public class InvoiceDao {
    private static final String SELECT = "SELECT hd.*,bs.ho_ten AS doctor_name,COALESCE(DATE(k.bat_dau),bn.ngay_kham) AS ngay_kham,"
            + "pk.ma_phong_kham,pk.ten_phong_kham,pk.dia_chi AS clinic_address,"
            + "pk.so_dien_thoai AS clinic_phone FROM hoa_don hd "
            + "JOIN benh_nhan bn ON bn.ma_benh_nhan=hd.ma_benh_nhan "
            + "JOIN bac_si bs ON bs.ma_bac_si=hd.ma_bac_si "
            + "JOIN phong_kham pk ON pk.ma_phong_kham=bn.ma_phong_kham "
            + "LEFT JOIN lich_hen h ON h.ma_lich_hen=hd.ma_lich_hen "
            + "LEFT JOIN khung_gio_kham k ON k.ma_khung=h.ma_khung ";

    public List<Invoice> searchInvoices(String keyword) throws SQLException {
        String escaped = keyword.replace("=", "==").replace("%", "=%").replace("_", "=_");
        String sql = SELECT + "WHERE hd.ma_hoa_don LIKE ? ESCAPE '=' "
                + "OR hd.ma_benh_nhan LIKE ? ESCAPE '=' OR hd.ten_benh_nhan LIKE ? ESCAPE '=' "
                + "ORDER BY hd.ngay_lap DESC,hd.ma_hoa_don";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) statement.setString(i, "%" + escaped + "%");
            try (ResultSet rows = statement.executeQuery()) {
                List<Invoice> invoices = new ArrayList<>();
                while (rows.next()) invoices.add(mapInvoice(rows));
                return invoices;
            }
        }
    }

    public Invoice findInvoiceById(String invoiceId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return findInvoice(connection, "hd.ma_hoa_don", invoiceId);
        }
    }

    public Invoice findInvoiceByPatientId(String patientId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return findInvoice(connection, "hd.benh_nhan_luot_cu", patientId);
        }
    }

    public List<Invoice> findAllForPatient(String patientId) throws SQLException {
        try (Connection c=DatabaseConnection.getConnection()) {
            return quanly_phongkham.common.config.Jdbc.list(c,SELECT+"WHERE hd.ma_benh_nhan=? ORDER BY hd.ngay_lap DESC,hd.ma_hoa_don",this::mapInvoice,patientId);
        }
    }

    /** Locks the patient, snapshots current values and returns the existing invoice on a repeated click. */
    public Invoice createOrFindInvoice(String invoiceId, String patientId, LocalDate issueDate)
            throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String patientName;
                String phone;
                String doctorId;
                long fee;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT ho_ten,so_dien_thoai,ma_bac_si,ngay_kham,phi_kham "
                                + "FROM benh_nhan WHERE ma_benh_nhan=? FOR UPDATE")) {
                    statement.setString(1, patientId);
                    try (ResultSet rows = statement.executeQuery()) {
                        if (!rows.next()) throw new SQLException("Bệnh nhân không tồn tại.", "45000", 1644);
                        patientName = rows.getString("ho_ten");
                        phone = rows.getString("so_dien_thoai");
                        doctorId = rows.getString("ma_bac_si");
                        fee = rows.getLong("phi_kham");
                        if (rows.wasNull() || doctorId == null || rows.getDate("ngay_kham") == null) {
                            throw new SQLException("Bệnh nhân chưa ghi nhận đủ thông tin khám.", "45000", 1644);
                        }
                    }
                }
                // A current read also sees an invoice committed while this transaction waited for the patient lock.
                String existingId = null;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT ma_hoa_don FROM hoa_don WHERE benh_nhan_luot_cu=? FOR UPDATE")) {
                    statement.setString(1, patientId);
                    try (ResultSet rows = statement.executeQuery()) {
                        if (rows.next()) existingId = rows.getString(1);
                    }
                }
                if (existingId == null) {
                    String sql = "INSERT INTO hoa_don (ma_hoa_don,ma_benh_nhan,ten_benh_nhan,"
                            + "so_dien_thoai_benh_nhan,ma_bac_si,ngay_lap,so_tien) VALUES (?,?,?,?,?,?,?)";
                    try (PreparedStatement statement = connection.prepareStatement(sql)) {
                        statement.setString(1, invoiceId);
                        statement.setString(2, patientId);
                        statement.setString(3, patientName);
                        statement.setString(4, phone);
                        statement.setString(5, doctorId);
                        statement.setDate(6, Date.valueOf(issueDate));
                        statement.setLong(7, fee);
                        statement.executeUpdate();
                    }
                }
                Invoice invoice = findInvoice(connection, "hd.ma_hoa_don", existingId == null ? invoiceId : existingId);
                if (invoice == null) throw new SQLException("Không đọc lại được hóa đơn vừa lập.");
                connection.commit();
                return invoice;
            } catch (SQLException | RuntimeException ex) {
                try { connection.rollback(); } catch (SQLException rollbackError) { ex.addSuppressed(rollbackError); }
                throw ex;
            }
        }
    }

    public boolean updateInvoiceDate(String invoiceId, LocalDate issueDate) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE hoa_don SET ngay_lap=? WHERE ma_hoa_don=?")) {
            statement.setDate(1, Date.valueOf(issueDate));
            statement.setString(2, invoiceId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteInvoice(String invoiceId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM hoa_don WHERE ma_hoa_don=?")) {
            statement.setString(1, invoiceId);
            return statement.executeUpdate() == 1;
        }
    }

    public long getTotalRevenue(LocalDate startInclusive, LocalDate endExclusive) throws SQLException {
        String sql = "SELECT COALESCE(SUM(so_tien),0) FROM hoa_don WHERE ngay_lap>=? AND ngay_lap<?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(startInclusive));
            statement.setDate(2, Date.valueOf(endExclusive));
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                BigDecimal amount = rows.getBigDecimal(1);
                try { return amount.longValueExact(); }
                catch (ArithmeticException ex) { throw new SQLException("Tổng tiền vượt giới hạn long.", "22003", ex); }
            }
        }
    }

    private Invoice findInvoice(Connection connection, String column, String value) throws SQLException {
        // Column names are private constants supplied only by this class; user data is always bound.
        try (PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE " + column + "=?")) {
            statement.setString(1, value);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? mapInvoice(rows) : null;
            }
        }
    }

    private Invoice mapInvoice(ResultSet rows) throws SQLException {
        return new Invoice(rows.getString("ma_hoa_don"), rows.getString("ma_benh_nhan"),
                rows.getString("ten_benh_nhan"), rows.getString("so_dien_thoai_benh_nhan"),
                rows.getString("ma_bac_si"), rows.getString("doctor_name"),
                rows.getDate("ngay_lap").toLocalDate(), rows.getDate("ngay_kham").toLocalDate(),
                rows.getLong("so_tien"), rows.getInt("ma_phong_kham"), rows.getString("ten_phong_kham"),
                rows.getString("clinic_address"), rows.getString("clinic_phone"));
    }

    public Invoice forAppointment(Connection c,long appointmentId) throws SQLException {
        return quanly_phongkham.common.config.Jdbc.one(c,SELECT+"WHERE hd.ma_lich_hen=?",this::mapInvoice,appointmentId);
    }
    public void createForAppointment(Connection c,String id,quanly_phongkham.model.appointment.Appointment a) throws SQLException {
        quanly_phongkham.common.config.Jdbc.update(c,
                "INSERT INTO hoa_don(ma_hoa_don,ma_benh_nhan,ten_benh_nhan,so_dien_thoai_benh_nhan,ma_bac_si,ngay_lap,so_tien,ma_lich_hen) VALUES (?,?,?,?,?,?,?,?)",
                id,a.patientId(),a.patientName(),a.phone(),a.doctorId(),java.time.LocalDate.now(),a.fee(),a.id());
    }
    public void transfer(Connection c,String id,long admin) throws SQLException {
        quanly_phongkham.common.config.Jdbc.update(c,
                "UPDATE hoa_don SET da_chuyen=TRUE,thoi_gian_chuyen=CURRENT_TIMESTAMP,ma_admin_chuyen=? WHERE ma_hoa_don=? AND da_chuyen=FALSE",admin,id);
    }
    private static final String OWNER=" JOIN tai_khoan owner ON owner.ma_tai_khoan=h.ma_tai_khoan "
            +"WHERE owner.ma_tai_khoan=? AND owner.hoat_dong=TRUE AND owner.ma_benh_nhan=hd.ma_benh_nhan AND hd.da_chuyen=TRUE ";
    public List<Invoice> customerInvoices(Connection c,long account) throws SQLException {
        return quanly_phongkham.common.config.Jdbc.list(c,SELECT+OWNER+"ORDER BY hd.ngay_lap DESC",this::mapInvoice,account);
    }
    public Invoice customerInvoice(Connection c,long account,String id) throws SQLException {
        return quanly_phongkham.common.config.Jdbc.one(c,SELECT+OWNER+"AND hd.ma_hoa_don=?",this::mapInvoice,account,id);
    }
    public boolean isAppointmentInvoice(String id) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection()) {
            Boolean result=quanly_phongkham.common.config.Jdbc.one(c,"SELECT ma_lich_hen IS NOT NULL FROM hoa_don WHERE ma_hoa_don=?",r->r.getBoolean(1),id);
            return Boolean.TRUE.equals(result);
        }
    }
}
