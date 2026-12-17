package quanly_phongkham.dao.review;
import java.sql.*;
import quanly_phongkham.common.config.Jdbc;
public class ReviewDao {
    public void insert(Connection c,long appointment,int stars,String comment) throws SQLException {
        Jdbc.update(c,"INSERT INTO danh_gia(ma_lich_hen,so_sao,nhan_xet) VALUES (?,?,?)",appointment,stars,comment);
    }
}
