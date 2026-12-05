package quanlyphongkham.model;

public record BacSi(String maBS, String hoTen, String lienHe, boolean dangNhanDatKham,
        long tongSao, long soLuotDanhGia) {

    public String hienThiDanhGia() {
        if (soLuotDanhGia == 0) {
            return "Chưa có đánh giá";
        }
        return Math.round((double) tongSao / soLuotDanhGia) + "/5";
    }
}
