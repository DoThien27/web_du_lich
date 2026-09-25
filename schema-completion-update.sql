-- Cập nhật bảng TaiKhoan
ALTER TABLE TaiKhoan
ADD COLUMN gioi_tinh ENUM('NAM', 'NU', 'KHAC') DEFAULT NULL AFTER so_dien_thoai,
ADD COLUMN ngay_sinh DATE DEFAULT NULL AFTER gioi_tinh,
ADD COLUMN avatar VARCHAR(255) DEFAULT 'assets/images/default-avatar.png' AFTER ngay_sinh,
ADD COLUMN cccd VARCHAR(20) DEFAULT NULL AFTER avatar;

-- Cập nhật bảng Tour
ALTER TABLE Tour
ADD COLUMN so_dem INT DEFAULT 0 AFTER so_ngay,
ADD COLUMN han_chot_dat_ve DATETIME DEFAULT NULL AFTER ngay_khoi_hanh,
ADD COLUMN chinh_sach_tre_em TEXT DEFAULT NULL AFTER phu_thu,
ADD COLUMN lich_trinh_tom_tat TEXT DEFAULT NULL AFTER mo_ta;

-- Cập nhật bảng DatTour
ALTER TABLE DatTour
ADD COLUMN ho_ten_nguoi_dat VARCHAR(100) DEFAULT NULL AFTER tai_khoan_id,
ADD COLUMN sdt_nguoi_dat VARCHAR(20) DEFAULT NULL AFTER ho_ten_nguoi_dat,
ADD COLUMN email_nguoi_dat VARCHAR(100) DEFAULT NULL AFTER sdt_nguoi_dat,
ADD COLUMN yeu_cau_dac_biet TEXT DEFAULT NULL AFTER ghi_chu;

-- Cập nhật bảng ThanhToan
ALTER TABLE ThanhToan
ADD COLUMN anh_chuyen_khoan VARCHAR(255) DEFAULT NULL AFTER chi_tiet_giao_dich,
ADD COLUMN ngan_hang_thanh_toan VARCHAR(100) DEFAULT NULL AFTER anh_chuyen_khoan;
