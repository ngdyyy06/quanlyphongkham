package quanlyphongkham.dao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;
import quanlyphongkham.model.BacSi;

public final class BacSiDAO {
    private final SQLiteDataSource dataSource;

    public BacSiDAO(Path file) throws IOException, SQLException {
        Path absolute = file.toAbsolutePath().normalize();
        Files.createDirectories(absolute.getParent());
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        config.setBusyTimeout(2000);
        config.setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE);
        dataSource = new SQLiteDataSource(config);
        dataSource.setUrl("jdbc:sqlite:" + absolute);
        try (var db = dataSource.getConnection(); var stmt = db.createStatement()) {
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS bac_si (
                        ma_bs TEXT PRIMARY KEY NOT NULL COLLATE NOCASE,
                        ho_ten TEXT NOT NULL,
                        lien_he TEXT NOT NULL,
                        dang_nhan_dat_kham INTEGER NOT NULL CHECK (dang_nhan_dat_kham IN (0, 1)),
                        tong_sao INTEGER NOT NULL DEFAULT 0 CHECK (typeof(tong_sao) = 'integer'),
                        so_luot_danh_gia INTEGER NOT NULL DEFAULT 0
                            CHECK (typeof(so_luot_danh_gia) = 'integer' AND so_luot_danh_gia >= 0),
                        CHECK (tong_sao >= so_luot_danh_gia AND tong_sao <= 5 * so_luot_danh_gia)
                    )
                    """);
        }
    }

    public List<BacSi> danhSach(boolean chiDangHoatDong) throws SQLException {
        String where = chiDangHoatDong ? " WHERE dang_nhan_dat_kham = 1" : "";
        try (var db = dataSource.getConnection();
                var query = db.createStatement();
                var rows = query.executeQuery("SELECT * FROM bac_si" + where + " ORDER BY ma_bs")) {
            List<BacSi> result = new ArrayList<>();
            while (rows.next()) {
                result.add(docBacSi(rows));
            }
            return List.copyOf(result);
        }
    }

    public Optional<BacSi> timTheoMa(String maBS) throws SQLException {
        try (var db = dataSource.getConnection();
                var query = db.prepareStatement("SELECT * FROM bac_si WHERE ma_bs = ?")) {
            query.setString(1, maBS);
            try (var rows = query.executeQuery()) {
                return rows.next() ? Optional.of(docBacSi(rows)) : Optional.empty();
            }
        }
    }

    public int demDangHoatDong() throws SQLException {
        try (var db = dataSource.getConnection(); var query = db.createStatement();
                var rows = query.executeQuery("SELECT COUNT(*) FROM bac_si WHERE dang_nhan_dat_kham = 1")) {
            rows.next();
            return rows.getInt(1);
        }
    }

    public boolean them(BacSi bacSi) throws SQLException {
        try (var db = dataSource.getConnection(); var stmt = db.prepareStatement("""
                INSERT INTO bac_si (ho_ten, lien_he, dang_nhan_dat_kham, ma_bs)
                VALUES (?, ?, ?, ?) ON CONFLICT (ma_bs) DO NOTHING
                """)) {
            ganThongTin(stmt, bacSi);
            return stmt.executeUpdate() == 1;
        }
    }

    public boolean sua(BacSi bacSi) throws SQLException {
        try (var db = dataSource.getConnection(); var stmt = db.prepareStatement("""
                UPDATE bac_si SET ho_ten = ?, lien_he = ?, dang_nhan_dat_kham = ? WHERE ma_bs = ?
                """)) {
            ganThongTin(stmt, bacSi);
            return stmt.executeUpdate() == 1;
        }
    }

    public boolean danhGia(String maBS, int sao) throws SQLException {
        try (var db = dataSource.getConnection(); var stmt = db.prepareStatement("""
                UPDATE bac_si SET tong_sao = tong_sao + ?, so_luot_danh_gia = so_luot_danh_gia + 1
                WHERE ma_bs = ?
                """)) {
            stmt.setInt(1, sao);
            stmt.setString(2, maBS);
            return stmt.executeUpdate() == 1;
        }
    }

    public boolean xoa(String maBS, Runnable kiemTraLichSu) throws SQLException {
        try (Connection db = dataSource.getConnection()) {
            db.setAutoCommit(false);
            try (var stmt = db.prepareStatement("DELETE FROM bac_si WHERE ma_bs = ?")) {
                kiemTraLichSu.run();
                stmt.setString(1, maBS);
                boolean daXoa = stmt.executeUpdate() == 1;
                db.commit();
                return daXoa;
            } catch (SQLException | RuntimeException ex) {
                try {
                    db.rollback();
                } catch (SQLException rollback) {
                    ex.addSuppressed(rollback);
                }
                throw ex;
            }
        }
    }

    private static void ganThongTin(PreparedStatement stmt, BacSi bacSi) throws SQLException {
        stmt.setString(1, bacSi.hoTen());
        stmt.setString(2, bacSi.lienHe());
        stmt.setBoolean(3, bacSi.dangNhanDatKham());
        stmt.setString(4, bacSi.maBS());
    }

    private static BacSi docBacSi(ResultSet row) throws SQLException {
        return new BacSi(row.getString("ma_bs"), row.getString("ho_ten"), row.getString("lien_he"),
                row.getBoolean("dang_nhan_dat_kham"), row.getLong("tong_sao"), row.getLong("so_luot_danh_gia"));
    }
}
