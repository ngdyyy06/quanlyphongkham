package quanly_phongkham.common.config;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import quanly_phongkham.common.exception.ValidationException;

/** Đóng tài nguyên và rollback toàn bộ nghiệp vụ khi có lỗi. */
public final class Jdbc {
    private Jdbc() { }
    @FunctionalInterface public interface Work<T> { T run(Connection connection) throws SQLException, ValidationException; }
    @FunctionalInterface public interface Mapper<T> { T map(ResultSet row) throws SQLException; }
    public static <T> T transaction(Work<T> work) throws SQLException, ValidationException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                T result = work.run(c); c.commit(); return result;
            } catch (SQLException | ValidationException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                throw ex;
            }
        }
    }
    public static <T> T read(Work<T> work) throws SQLException, ValidationException {
        try (Connection c = DatabaseConnection.getConnection()) { return work.run(c); }
    }
    public static PreparedStatement prepare(Connection c, String sql, Object... values) throws SQLException {
        PreparedStatement statement = c.prepareStatement(sql);
        try {
            for (int i=0; i<values.length; i++) statement.setObject(i+1, values[i]);
            return statement;
        } catch (SQLException ex) { statement.close(); throw ex; }
    }
    public static int update(Connection c, String sql, Object... values) throws SQLException {
        try (PreparedStatement s = prepare(c,sql,values)) { return s.executeUpdate(); }
    }
    public static long insert(Connection c, String sql, Object... values) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            for (int i=0; i<values.length; i++) s.setObject(i+1,values[i]);
            s.executeUpdate();
            try (ResultSet rows=s.getGeneratedKeys()) {
                if (!rows.next()) throw new SQLException("Không đọc được mã dữ liệu vừa tạo.");
                return rows.getLong(1);
            }
        }
    }
    public static <T> List<T> list(Connection c, String sql, Mapper<T> mapper, Object... values) throws SQLException {
        try (PreparedStatement s=prepare(c,sql,values); ResultSet rows=s.executeQuery()) {
            List<T> result=new ArrayList<>();
            while (rows.next()) result.add(mapper.map(rows));
            return result;
        }
    }
    public static <T> T one(Connection c, String sql, Mapper<T> mapper, Object... values) throws SQLException {
        List<T> result=list(c,sql,mapper,values);
        if (result.isEmpty()) return null;
        return result.get(0);
    }
    public static String like(String text) {
        if (text==null) text="";
        return "%" + text.trim().replace("=","==").replace("%","=%").replace("_","=_") + "%";
    }
}
