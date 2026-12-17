-- Chạy một lần trên database hiện tại; không sửa hoặc xóa dữ liệu cũ.
SET NAMES utf8mb4;
USE quanly_phongkham;
CREATE TABLE tai_khoan (
    ma_tai_khoan BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(150) NOT NULL,
    so_dien_thoai VARCHAR(20) NOT NULL,
    mat_khau_hash VARCHAR(255) NOT NULL,
    quyen VARCHAR(10) NOT NULL DEFAULT 'CUSTOMER',
    hoat_dong BOOLEAN NOT NULL DEFAULT TRUE,
    ngay_tao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (ma_tai_khoan),
    CONSTRAINT uq_tai_khoan_email UNIQUE (email),
    CONSTRAINT uq_tai_khoan_dien_thoai UNIQUE (so_dien_thoai),
    CONSTRAINT ck_tai_khoan_quyen CHECK (quyen IN ('ADMIN', 'CUSTOMER')),
    CONSTRAINT ck_tai_khoan_hoat_dong CHECK (hoat_dong IN (0, 1)),
    CONSTRAINT ck_tai_khoan_email CHECK (CHAR_LENGTH(TRIM(email)) > 0),
    CONSTRAINT ck_tai_khoan_dien_thoai CHECK (CHAR_LENGTH(TRIM(so_dien_thoai)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
