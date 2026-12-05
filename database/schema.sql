-- CSDL Java/NetBeans: mot co so, moi benh nhan giu mot luot kham.
-- Moi bac si giu mot so sao nguyen 1-5; NULL la chua danh gia.
-- MySQL 8.0.16+ / MariaDB 10.2.1+ (XAMPP).
-- Script tao moi; khong xoa hay ghi de bang da ton tai.
SET NAMES utf8mb4;
USE quanly_phongkham;

CREATE TABLE phong_kham (
    ma_phong_kham TINYINT UNSIGNED NOT NULL DEFAULT 1,
    ten_phong_kham VARCHAR(150) NOT NULL,
    dia_chi VARCHAR(255) NULL,
    so_dien_thoai VARCHAR(20) NULL,
    PRIMARY KEY (ma_phong_kham),
    CONSTRAINT ck_phong_kham_mot_co_so CHECK (ma_phong_kham = 1),
    CONSTRAINT ck_phong_kham_ten CHECK (CHAR_LENGTH(TRIM(ten_phong_kham)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE bac_si (
    ma_bac_si VARCHAR(20) NOT NULL,
    ma_phong_kham TINYINT UNSIGNED NOT NULL DEFAULT 1,
    ho_ten VARCHAR(100) NOT NULL,
    ngay_sinh DATE NULL,
    gioi_tinh VARCHAR(20) NULL,
    so_dien_thoai VARCHAR(20) NULL,
    email VARCHAR(150) NULL,
    nhan_dat_kham TINYINT NOT NULL DEFAULT 1,
    dang_truc TINYINT NOT NULL DEFAULT 0,
    so_sao TINYINT NULL,
    PRIMARY KEY (ma_bac_si),
    CONSTRAINT fk_bac_si_phong_kham FOREIGN KEY (ma_phong_kham)
        REFERENCES phong_kham (ma_phong_kham) ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT ck_bac_si_ma CHECK (CHAR_LENGTH(TRIM(ma_bac_si)) > 0),
    CONSTRAINT ck_bac_si_ten CHECK (CHAR_LENGTH(TRIM(ho_ten)) > 0),
    CONSTRAINT ck_bac_si_nhan_dat_kham CHECK (nhan_dat_kham IN (0, 1)),
    CONSTRAINT ck_bac_si_dang_truc CHECK (dang_truc IN (0, 1)),
    CONSTRAINT ck_bac_si_so_sao CHECK (so_sao IS NULL OR so_sao BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Chua kham: ma_bac_si, ngay_kham, phi_kham deu NULL.
-- Da kham: dien du ba truong. Khong luu lich su nhieu luot rieng biet.
CREATE TABLE benh_nhan (
    ma_benh_nhan VARCHAR(20) NOT NULL,
    ho_ten VARCHAR(100) NOT NULL,
    ngay_sinh DATE NOT NULL,
    gioi_tinh VARCHAR(20) NULL,
    so_dien_thoai VARCHAR(20) NOT NULL,
    email VARCHAR(150) NULL,
    dia_chi VARCHAR(255) NULL,
    ma_phong_kham TINYINT UNSIGNED NOT NULL DEFAULT 1,
    ma_bac_si VARCHAR(20) NULL,
    ngay_kham DATE NULL,
    phi_kham BIGINT NULL,
    PRIMARY KEY (ma_benh_nhan),
    INDEX idx_benh_nhan_ho_ten (ho_ten),
    CONSTRAINT fk_benh_nhan_phong_kham FOREIGN KEY (ma_phong_kham)
        REFERENCES phong_kham (ma_phong_kham) ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_benh_nhan_bac_si FOREIGN KEY (ma_bac_si)
        REFERENCES bac_si (ma_bac_si) ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT ck_benh_nhan_ma CHECK (CHAR_LENGTH(TRIM(ma_benh_nhan)) > 0),
    CONSTRAINT ck_benh_nhan_ten CHECK (CHAR_LENGTH(TRIM(ho_ten)) > 0),
    CONSTRAINT ck_benh_nhan_dien_thoai CHECK (CHAR_LENGTH(TRIM(so_dien_thoai)) > 0),
    CONSTRAINT ck_benh_nhan_luot_kham CHECK (
        (ma_bac_si IS NULL AND ngay_kham IS NULL AND phi_kham IS NULL)
        OR (ma_bac_si IS NOT NULL AND ngay_kham IS NOT NULL
            AND phi_kham IS NOT NULL AND phi_kham >= 0)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Ten, SDT, bac si, so tien duoc chot tai thoi diem lap hoa don.
-- Trigger tu lay tu benh_nhan; thay doi ho so sau nay khong doi chung tu cu.
CREATE TABLE hoa_don (
    ma_hoa_don VARCHAR(20) NOT NULL,
    ma_benh_nhan VARCHAR(20) NOT NULL,
    ten_benh_nhan VARCHAR(100) NOT NULL,
    so_dien_thoai_benh_nhan VARCHAR(20) NOT NULL,
    ma_bac_si VARCHAR(20) NOT NULL,
    ngay_lap DATE NOT NULL,
    so_tien BIGINT NOT NULL,
    PRIMARY KEY (ma_hoa_don),
    CONSTRAINT uq_hoa_don_benh_nhan UNIQUE (ma_benh_nhan),
    INDEX idx_hoa_don_ngay_lap (ngay_lap),
    CONSTRAINT fk_hoa_don_benh_nhan FOREIGN KEY (ma_benh_nhan)
        REFERENCES benh_nhan (ma_benh_nhan) ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_hoa_don_bac_si FOREIGN KEY (ma_bac_si)
        REFERENCES bac_si (ma_bac_si) ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT ck_hoa_don_ma CHECK (CHAR_LENGTH(TRIM(ma_hoa_don)) > 0),
    CONSTRAINT ck_hoa_don_ten CHECK (CHAR_LENGTH(TRIM(ten_benh_nhan)) > 0),
    CONSTRAINT ck_hoa_don_dien_thoai CHECK (CHAR_LENGTH(TRIM(so_dien_thoai_benh_nhan)) > 0),
    CONSTRAINT ck_hoa_don_so_tien CHECK (so_tien >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DELIMITER $$

CREATE TRIGGER trg_benh_nhan_truoc_them
BEFORE INSERT ON benh_nhan FOR EACH ROW
BEGIN
    IF NEW.ma_bac_si IS NOT NULL AND EXISTS (
        SELECT 1 FROM bac_si WHERE ma_bac_si = NEW.ma_bac_si AND nhan_dat_kham = 0
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Bac si khong nhan dat kham.';
    END IF;
END$$

CREATE TRIGGER trg_benh_nhan_truoc_sua
BEFORE UPDATE ON benh_nhan FOR EACH ROW
BEGIN
    DECLARE v_so_hoa_don INT DEFAULT 0;
    IF NOT (NEW.ma_benh_nhan <=> OLD.ma_benh_nhan) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Khong duoc doi ma benh nhan.';
    END IF;
    SELECT COUNT(*) INTO v_so_hoa_don FROM hoa_don
        WHERE ma_benh_nhan = OLD.ma_benh_nhan FOR UPDATE;
    IF v_so_hoa_don > 0 AND (
        NOT (NEW.ma_bac_si <=> OLD.ma_bac_si)
        OR NOT (NEW.ma_phong_kham <=> OLD.ma_phong_kham)
        OR NOT (NEW.ngay_kham <=> OLD.ngay_kham)
        OR NOT (NEW.phi_kham <=> OLD.phi_kham)
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Da co hoa don, khong duoc sua thong tin kham.';
    END IF;
    IF NOT (NEW.ma_bac_si <=> OLD.ma_bac_si) AND EXISTS (
        SELECT 1 FROM bac_si WHERE ma_bac_si = NEW.ma_bac_si AND nhan_dat_kham = 0
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Bac si moi khong nhan dat kham.';
    END IF;
END$$

CREATE TRIGGER trg_hoa_don_truoc_them
BEFORE INSERT ON hoa_don FOR EACH ROW
BEGIN
    DECLARE v_phi BIGINT DEFAULT NULL;
    DECLARE v_bac_si VARCHAR(20) DEFAULT NULL;
    DECLARE v_ten VARCHAR(100) DEFAULT NULL;
    DECLARE v_dien_thoai VARCHAR(20) DEFAULT NULL;
    SELECT phi_kham, ma_bac_si, ho_ten, so_dien_thoai
        INTO v_phi, v_bac_si, v_ten, v_dien_thoai
        FROM benh_nhan WHERE ma_benh_nhan = NEW.ma_benh_nhan FOR UPDATE;
    IF v_phi IS NULL OR v_bac_si IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Benh nhan khong ton tai hoac chua ghi nhan kham.';
    END IF;
    IF NOT (NEW.so_tien <=> v_phi) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'So tien hoa don phai bang phi kham.';
    END IF;
    SET NEW.ma_bac_si = v_bac_si;
    SET NEW.ten_benh_nhan = v_ten;
    SET NEW.so_dien_thoai_benh_nhan = v_dien_thoai;
END$$

CREATE TRIGGER trg_hoa_don_truoc_sua
BEFORE UPDATE ON hoa_don FOR EACH ROW
BEGIN
    IF NOT (NEW.ma_hoa_don <=> OLD.ma_hoa_don)
       OR NOT (NEW.ma_benh_nhan <=> OLD.ma_benh_nhan)
       OR NOT (NEW.ma_bac_si <=> OLD.ma_bac_si)
       OR NOT (NEW.ten_benh_nhan <=> OLD.ten_benh_nhan)
       OR NOT (NEW.so_dien_thoai_benh_nhan <=> OLD.so_dien_thoai_benh_nhan)
       OR NOT (NEW.so_tien <=> OLD.so_tien) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Hoa don chi duoc sua ngay lap; neu lap nham, xoa va lap lai.';
    END IF;
END$$

CREATE TRIGGER trg_bac_si_truoc_sua
BEFORE UPDATE ON bac_si FOR EACH ROW
BEGIN
    IF NOT (NEW.ma_bac_si <=> OLD.ma_bac_si) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Khong duoc doi ma bac si.';
    END IF;
END$$

DELIMITER ;

INSERT INTO phong_kham (ma_phong_kham, ten_phong_kham)
VALUES (1, 'Phòng khám');

-- So bac si truc: SELECT COUNT(*) FROM bac_si WHERE dang_truc = 1;
-- So bac si nhan dat kham: SELECT COUNT(*) FROM bac_si WHERE nhan_dat_kham = 1;
-- Tong thu: SELECT COALESCE(SUM(so_tien), 0) FROM hoa_don
-- WHERE ngay_lap >= ? AND ngay_lap < ?;
