package quanlyphongkham.service;

import java.sql.SQLException;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import quanlyphongkham.dao.BacSiDAO;
import quanlyphongkham.model.BacSi;

public final class BacSiService {
    public enum KhoDuLieu { RIENG_TV01, DUNG_CHUNG }

    private final BacSiDAO dao;
    private final KhoDuLieu kho;
    private final KiemTraLuotKham kiemTraLuotKham;

    public BacSiService(BacSiDAO dao, KhoDuLieu kho, KiemTraLuotKham kiemTraLuotKham) {
        this.dao = Objects.requireNonNull(dao);
        this.kho = Objects.requireNonNull(kho);
        this.kiemTraLuotKham = kiemTraLuotKham;
    }

    public Optional<BacSi> timTheoMa(String maBS) {
        if (maBS == null || maBS.isBlank()) {
            return Optional.empty();
        }
        return truyCap(() -> dao.timTheoMa(maBS.strip()));
    }

    public List<BacSi> danhSachDangHoatDong() {
        return truyCap(() -> dao.danhSach(true));
    }

    public int demDangHoatDong() {
        return truyCap(dao::demDangHoatDong);
    }

    public List<BacSi> timKiem(String tuKhoa) {
        String query = boDau(tuKhoa == null ? "" : tuKhoa.strip());
        return truyCap(() -> dao.danhSach(false)).stream()
                .filter(bs -> boDau(bs.maBS()).contains(query) || boDau(bs.hoTen()).contains(query))
                .toList();
    }

    public void them(String maBS, String hoTen, String lienHe, boolean dangNhanDatKham) {
        var bacSi = thongTin(maBS, hoTen, lienHe, dangNhanDatKham);
        if (!truyCap(() -> dao.them(bacSi))) {
            throw new IllegalArgumentException("Mã bác sĩ đã tồn tại.");
        }
    }

    public void sua(String maBS, String hoTen, String lienHe, boolean dangNhanDatKham) {
        var bacSi = thongTin(maBS, hoTen, lienHe, dangNhanDatKham);
        kiemTraTonTai(truyCap(() -> dao.sua(bacSi)));
    }

    public void danhGia(String maBS, int sao) {
        if (sao < 1 || sao > 5) {
            throw new IllegalArgumentException("Đánh giá phải là số nguyên từ 1 đến 5.");
        }
        String ma = chuanHoaMa(maBS);
        kiemTraTonTai(truyCap(() -> dao.danhGia(ma, sao)));
    }

    public boolean coTheYeuCauXoa() {
        return kho == KhoDuLieu.RIENG_TV01 || kiemTraLuotKham != null;
    }

    public void xoa(String maBS) {
        String ma = chuanHoaMa(maBS);
        if (!coTheYeuCauXoa()) {
            throw new IllegalStateException("Chưa nối kiểm tra lượt khám. Kho dùng chung đang khóa xóa bác sĩ.");
        }
        kiemTraTonTai(truyCap(() -> dao.xoa(ma, () -> {
            if (kiemTraLuotKham != null && kiemTraLuotKham.coLuotKhamTheoBacSi(ma)) {
                throw new IllegalStateException("Bác sĩ đã có lượt khám. Có thể chuyển sang ngừng nhận đặt khám.");
            }
        })));
    }

    private static BacSi thongTin(String maBS, String hoTen, String lienHe, boolean dangNhanDatKham) {
        String ma = chuanHoaMa(maBS);
        String ten = hoTen == null ? "" : hoTen.strip();
        String lienLac = lienHe == null ? "" : lienHe.strip();
        if (ten.isEmpty() || ten.length() > 100 || ten.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Họ tên cần từ 1 đến 100 ký tự và không xuống dòng.");
        }
        if (lienLac.length() > 120 || lienLac.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Liên hệ tối đa 120 ký tự và không xuống dòng.");
        }
        return new BacSi(ma, ten, lienLac, dangNhanDatKham, 0, 0);
    }

    private static String chuanHoaMa(String maBS) {
        String ma = maBS == null ? "" : maBS.strip().toUpperCase(Locale.ROOT);
        if (!ma.matches("[A-Z0-9][A-Z0-9_-]{0,31}")) {
            throw new IllegalArgumentException("Mã bác sĩ dài 1–32 ký tự, dùng chữ A–Z, số, gạch ngang hoặc gạch dưới.");
        }
        return ma;
    }

    private static String boDau(String value) {
        return Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd');
    }

    private static void kiemTraTonTai(boolean tonTai) {
        if (!tonTai) {
            throw new IllegalArgumentException("Bác sĩ đã được xóa hoặc không còn trong danh sách.");
        }
    }

    private static <T> T truyCap(ThaoTac<T> operation) {
        try {
            return operation.run();
        } catch (SQLException ex) {
            throw new IllegalStateException("Không thể truy cập dữ liệu bác sĩ. Vui lòng thử lại.", ex);
        }
    }

    @FunctionalInterface
    private interface ThaoTac<T> {
        T run() throws SQLException;
    }
}
