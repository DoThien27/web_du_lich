-- =====================================================
-- SCHEMA UPDATE AN TOÀN (tương thích MySQL 5.7 & 8.0)
-- Chạy từng lệnh, bỏ qua lỗi "Duplicate column" là OK
-- =====================================================

USE QuanLyTourDuLich;

-- ---- Bảng TaiKhoan ----
ALTER TABLE TaiKhoan
    ADD COLUMN hang_thanh_vien ENUM('NONE','BAC','VANG','KIM_CUONG') DEFAULT 'NONE' AFTER trang_thai;

ALTER TABLE TaiKhoan
    ADD COLUMN tong_chi_tieu DECIMAL(15,2) DEFAULT 0 AFTER hang_thanh_vien;

-- ---- Bảng DatTour ----
ALTER TABLE DatTour
    ADD COLUMN ma_khuyen_mai VARCHAR(20) NULL AFTER ghi_chu;

ALTER TABLE DatTour
    ADD COLUMN giam_gia DECIMAL(15,2) DEFAULT 0 AFTER ma_khuyen_mai;

-- ---- Bảng Tour ----
ALTER TABLE Tour
    ADD COLUMN hien_thi_hero BOOLEAN DEFAULT FALSE AFTER loai_tour;

ALTER TABLE Tour
    ADD COLUMN noi_bat BOOLEAN DEFAULT FALSE AFTER hien_thi_hero;

-- ---- Bảng DanhGia (mới) ----
CREATE TABLE IF NOT EXISTS DanhGia (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tour_id INT NOT NULL,
    tai_khoan_id INT NOT NULL,
    dat_tour_id INT NOT NULL,
    so_sao INT NOT NULL CHECK (so_sao BETWEEN 1 AND 5),
    nhan_xet TEXT,
    ngay_danh_gia TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (tour_id) REFERENCES Tour(id) ON DELETE CASCADE,
    FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id) ON DELETE CASCADE,
    FOREIGN KEY (dat_tour_id) REFERENCES DatTour(id) ON DELETE CASCADE,
    UNIQUE KEY unique_review (dat_tour_id)
);

-- ---- Bảng KhuyenMai (mới) ----
CREATE TABLE IF NOT EXISTS KhuyenMai (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_km VARCHAR(20) NOT NULL UNIQUE,
    ten_km VARCHAR(200) NOT NULL,
    mo_ta TEXT,
    loai_giam ENUM('PHAN_TRAM','SO_TIEN') NOT NULL DEFAULT 'PHAN_TRAM',
    gia_tri DECIMAL(15,2) NOT NULL,
    gia_tri_giam_toi_da DECIMAL(15,2) NULL,
    so_lan_su_dung_toi_da INT DEFAULT 0,
    so_lan_da_dung INT DEFAULT 0,
    ngay_bat_dau DATE NOT NULL,
    ngay_ket_thuc DATE NOT NULL,
    hang_ap_dung ENUM('TAT_CA','BAC','VANG','KIM_CUONG') DEFAULT 'TAT_CA',
    trang_thai ENUM('HOAT_DONG','TAT') DEFAULT 'HOAT_DONG',
    ngay_tao TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---- Dữ liệu mẫu Khuyến Mãi ----
INSERT IGNORE INTO KhuyenMai (ma_km, ten_km, mo_ta, loai_giam, gia_tri, ngay_bat_dau, ngay_ket_thuc, hang_ap_dung, trang_thai)
VALUES
    ('WELCOME10', 'Chào mừng thành viên mới', 'Giảm 10% cho tất cả tour', 'PHAN_TRAM', 10.00, '2026-01-01', '2026-12-31', 'TAT_CA', 'HOAT_DONG'),
    ('BAC15', 'Ưu đãi thành viên Bạc', 'Giảm 15% dành riêng cho hạng Bạc', 'PHAN_TRAM', 15.00, '2026-01-01', '2026-12-31', 'BAC', 'HOAT_DONG'),
    ('VANG20', 'Ưu đãi thành viên Vàng', 'Giảm 20% dành riêng cho hạng Vàng', 'PHAN_TRAM', 20.00, '2026-01-01', '2026-12-31', 'VANG', 'HOAT_DONG'),
    ('KIM25', 'Ưu đãi thành viên Kim Cương', 'Giảm 25% dành riêng cho hạng Kim Cương', 'PHAN_TRAM', 25.00, '2026-01-01', '2026-12-31', 'KIM_CUONG', 'HOAT_DONG');

-- =====================================================
-- NÂNG CẤP CHI TIẾT TOUR & COMBO GIÁ
-- =====================================================

-- ---- Cập nhật bảng Tour ----
ALTER TABLE Tour
    ADD COLUMN diem_khoi_hanh VARCHAR(100) NULL AFTER diem_den,
    ADD COLUMN dia_diem_tap_trung VARCHAR(255) NULL AFTER diem_khoi_hanh,
    ADD COLUMN thong_tin_khach_san VARCHAR(255) NULL AFTER hang_sao_khach_san,
    ADD COLUMN cb_di_ma VARCHAR(50) NULL AFTER phuong_tien,
    ADD COLUMN cb_di_gio_di VARCHAR(50) NULL AFTER cb_di_ma,
    ADD COLUMN cb_di_gio_den VARCHAR(50) NULL AFTER cb_di_gio_di,
    ADD COLUMN cb_ve_ma VARCHAR(50) NULL AFTER cb_di_gio_den,
    ADD COLUMN cb_ve_gio_di VARCHAR(50) NULL AFTER cb_ve_ma,
    ADD COLUMN cb_ve_gio_den VARCHAR(50) NULL AFTER cb_ve_gio_di,
    ADD COLUMN gia_tre_em DECIMAL(15,2) DEFAULT 0 AFTER gia_tour,
    ADD COLUMN gia_em_be DECIMAL(15,2) DEFAULT 0 AFTER gia_tre_em,
    ADD COLUMN phu_thu_phong_don DECIMAL(15,2) DEFAULT 0 AFTER gia_em_be;

-- ---- Cập nhật bảng DatTour ----
ALTER TABLE DatTour
    ADD COLUMN sl_nguoi_lon INT DEFAULT 1 AFTER so_luong_nguoi,
    ADD COLUMN sl_tre_em INT DEFAULT 0 AFTER sl_nguoi_lon,
    ADD COLUMN sl_em_be INT DEFAULT 0 AFTER sl_tre_em,
    ADD COLUMN gia_tre_em DECIMAL(15,2) DEFAULT 0 AFTER gia_moi_nguoi,
    ADD COLUMN gia_em_be DECIMAL(15,2) DEFAULT 0 AFTER gia_tre_em;

-- FIX: Thêm cột ngay_khoi_hanh vào DatTour (lưu ngày khởi hành riêng của từng booking)
ALTER TABLE DatTour
    ADD COLUMN ngay_khoi_hanh DATE NULL AFTER gia_em_be;

-- FIX CRITICAL: Thêm cột trang_thai vào bảng DanhGia
-- Code dùng WHERE trang_thai = 'HIEN' nhưng cột này không tồn tại trong CREATE TABLE ban đầu
ALTER TABLE DanhGia
    ADD COLUMN trang_thai ENUM('HIEN', 'AN') DEFAULT 'HIEN' AFTER nhan_xet;

-- Cập nhật các đánh giá cũ (nếu có) để có trang_thai = 'HIEN'
UPDATE DanhGia SET trang_thai = 'HIEN' WHERE trang_thai IS NULL;
