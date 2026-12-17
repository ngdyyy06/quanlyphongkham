-- Chạy sau 001_accounts.sql, một lần trên MySQL 8.0.16+/MariaDB 10.11.
-- Giữ nguyên hồ sơ/lượt khám và hóa đơn cũ; không suy diễn tài khoản từ SDT/email.
SET NAMES utf8mb4;
USE quanly_phongkham;

ALTER TABLE tai_khoan ADD ma_benh_nhan VARCHAR(20) NULL,
    ADD CONSTRAINT uq_tai_khoan_benh_nhan UNIQUE (ma_benh_nhan),
    ADD CONSTRAINT fk_tai_khoan_benh_nhan FOREIGN KEY (ma_benh_nhan) REFERENCES benh_nhan(ma_benh_nhan);

CREATE TABLE lich_lam_viec (
    ma_lich BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ma_bac_si VARCHAR(20) NOT NULL,
    ngay_lam DATE NOT NULL,
    gio_bat_dau TIME NOT NULL,
    gio_ket_thuc TIME NOT NULL,
    phut_moi_luot INT NOT NULL DEFAULT 30,
    kha_dung BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_lich_bac_si FOREIGN KEY (ma_bac_si) REFERENCES bac_si(ma_bac_si),
    CONSTRAINT ck_lich_gio CHECK (gio_bat_dau < gio_ket_thuc),
    CONSTRAINT ck_lich_phut CHECK (phut_moi_luot BETWEEN 5 AND 240),
    INDEX idx_lich_bac_si_ngay(ma_bac_si, ngay_lam)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE khung_gio_kham (
    ma_khung BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ma_lich BIGINT NOT NULL,
    bat_dau DATETIME NOT NULL,
    ket_thuc DATETIME NOT NULL,
    CONSTRAINT fk_khung_lich FOREIGN KEY (ma_lich) REFERENCES lich_lam_viec(ma_lich),
    CONSTRAINT ck_khung_gio CHECK (bat_dau < ket_thuc),
    CONSTRAINT uq_khung_lich UNIQUE (ma_lich, bat_dau)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE lich_hen (
    ma_lich_hen BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ma_tai_khoan BIGINT NOT NULL,
    ma_khung BIGINT NOT NULL,
    ly_do VARCHAR(1000) NULL,
    trang_thai VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    ly_do_tu_choi VARCHAR(1000) NULL,
    phi_kham BIGINT NULL,
    ngay_tao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    khung_giu_cho BIGINT GENERATED ALWAYS AS
        (CASE WHEN trang_thai IN ('PENDING','CONFIRMED','IN_PROGRESS','COMPLETED','NO_SHOW') THEN ma_khung ELSE NULL END) STORED,
    CONSTRAINT uq_lich_hen_giu_cho UNIQUE (khung_giu_cho),
    CONSTRAINT fk_hen_tai_khoan FOREIGN KEY (ma_tai_khoan) REFERENCES tai_khoan(ma_tai_khoan),
    CONSTRAINT fk_hen_khung FOREIGN KEY (ma_khung) REFERENCES khung_gio_kham(ma_khung),
    CONSTRAINT ck_hen_trang_thai CHECK (trang_thai IN ('PENDING','CONFIRMED','IN_PROGRESS','COMPLETED','REJECTED','CANCELLED','NO_SHOW')),
    CONSTRAINT ck_hen_phi CHECK (phi_kham IS NULL OR phi_kham >= 0),
    INDEX idx_hen_tai_khoan(ma_tai_khoan, trang_thai)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE danh_gia (
    ma_danh_gia BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ma_lich_hen BIGINT NOT NULL,
    so_sao TINYINT NOT NULL,
    nhan_xet VARCHAR(1000) NULL,
    ngay_tao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_danh_gia_luot UNIQUE (ma_lich_hen),
    CONSTRAINT fk_danh_gia_hen FOREIGN KEY (ma_lich_hen) REFERENCES lich_hen(ma_lich_hen),
    CONSTRAINT ck_danh_gia_sao CHECK (so_sao BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Thay UNIQUE một bệnh nhân/một hóa đơn bằng hai ràng buộc: lượt cũ và lịch hẹn mới.
-- FK vẫn cần index ma_benh_nhan khi gỡ UNIQUE cũ.
ALTER TABLE hoa_don ADD ma_lich_hen BIGINT NULL,
    ADD da_chuyen BOOLEAN NOT NULL DEFAULT FALSE,
    ADD thoi_gian_chuyen DATETIME NULL,
    ADD ma_admin_chuyen BIGINT NULL,
    ADD benh_nhan_luot_cu VARCHAR(20) GENERATED ALWAYS AS
        (CASE WHEN ma_lich_hen IS NULL THEN ma_benh_nhan ELSE NULL END) STORED,
    ADD INDEX idx_hoa_don_benh_nhan(ma_benh_nhan),
    ADD CONSTRAINT uq_hoa_don_lich_hen UNIQUE (ma_lich_hen),
    ADD CONSTRAINT uq_hoa_don_luot_cu UNIQUE (benh_nhan_luot_cu),
    ADD CONSTRAINT fk_hoa_don_hen FOREIGN KEY(ma_lich_hen) REFERENCES lich_hen(ma_lich_hen),
    ADD CONSTRAINT fk_hoa_don_admin FOREIGN KEY(ma_admin_chuyen) REFERENCES tai_khoan(ma_tai_khoan),
    DROP INDEX uq_hoa_don_benh_nhan;

-- Chỉ thay trigger thuộc nghiệp vụ hóa đơn, không xóa bảng hoặc dữ liệu.
DROP TRIGGER trg_hoa_don_truoc_them;
DROP TRIGGER trg_hoa_don_truoc_sua;
DELIMITER $$
CREATE TRIGGER trg_hoa_don_truoc_them BEFORE INSERT ON hoa_don FOR EACH ROW
BEGIN
    DECLARE v_phi BIGINT DEFAULT NULL;
    DECLARE v_bac_si VARCHAR(20) DEFAULT NULL;
    DECLARE v_benh_nhan VARCHAR(20) DEFAULT NULL;
    DECLARE v_ten VARCHAR(100) DEFAULT NULL;
    DECLARE v_dien_thoai VARCHAR(20) DEFAULT NULL;
    IF NEW.ma_lich_hen IS NULL THEN
        SELECT phi_kham, ma_bac_si, ma_benh_nhan, ho_ten, so_dien_thoai
            INTO v_phi,v_bac_si,v_benh_nhan,v_ten,v_dien_thoai
            FROM benh_nhan WHERE ma_benh_nhan=NEW.ma_benh_nhan FOR UPDATE;
    ELSE
        SELECT h.phi_kham,l.ma_bac_si,b.ma_benh_nhan,b.ho_ten,b.so_dien_thoai
            INTO v_phi,v_bac_si,v_benh_nhan,v_ten,v_dien_thoai
            FROM lich_hen h JOIN tai_khoan t ON t.ma_tai_khoan=h.ma_tai_khoan
            JOIN benh_nhan b ON b.ma_benh_nhan=t.ma_benh_nhan
            JOIN khung_gio_kham k ON k.ma_khung=h.ma_khung
            JOIN lich_lam_viec l ON l.ma_lich=k.ma_lich
            WHERE h.ma_lich_hen=NEW.ma_lich_hen AND h.trang_thai IN ('IN_PROGRESS','COMPLETED') FOR UPDATE;
    END IF;
    IF v_phi IS NULL OR v_bac_si IS NULL OR NOT (BINARY NEW.ma_benh_nhan <=> BINARY v_benh_nhan)
        OR NOT (NEW.so_tien <=> v_phi) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Hoa don khong khop dung lan kham va benh nhan.';
    END IF;
    SET NEW.ma_bac_si=v_bac_si;
    SET NEW.ten_benh_nhan=v_ten;
    SET NEW.so_dien_thoai_benh_nhan=v_dien_thoai;
    SET NEW.da_chuyen=FALSE;
    SET NEW.thoi_gian_chuyen=NULL;
    SET NEW.ma_admin_chuyen=NULL;
END$$
CREATE TRIGGER trg_hoa_don_truoc_sua BEFORE UPDATE ON hoa_don FOR EACH ROW
BEGIN
    IF NOT (NEW.ma_hoa_don <=> OLD.ma_hoa_don) OR NOT (NEW.ma_benh_nhan <=> OLD.ma_benh_nhan)
        OR NOT (NEW.ma_lich_hen <=> OLD.ma_lich_hen) OR NOT (NEW.ma_bac_si <=> OLD.ma_bac_si)
        OR NOT (NEW.ten_benh_nhan <=> OLD.ten_benh_nhan)
        OR NOT (NEW.so_dien_thoai_benh_nhan <=> OLD.so_dien_thoai_benh_nhan)
        OR NOT (NEW.so_tien <=> OLD.so_tien) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Khong duoc sua noi dung hoa don da lap.';
    END IF;
    IF OLD.da_chuyen=TRUE AND (NEW.da_chuyen=FALSE
        OR NOT (NEW.thoi_gian_chuyen <=> OLD.thoi_gian_chuyen)
        OR NOT (NEW.ma_admin_chuyen <=> OLD.ma_admin_chuyen)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Khong duoc thu hoi hoa don da chuyen.';
    END IF;
END$$
DELIMITER ;
