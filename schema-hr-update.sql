-- SQL Script để tạo các bảng cho Phân hệ Quản lý Nhân sự, Chấm công, Tính lương và Thưởng

-- 1. Bảng Cấu hình Lương (hr_salary_configs)
CREATE TABLE IF NOT EXISTS hr_salary_configs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tai_khoan_id INT NOT NULL UNIQUE,
    luong_co_ban DECIMAL(15,2) DEFAULT 0,
    luong_theo_ngay DECIMAL(15,2) DEFAULT 0,
    phu_cap DECIMAL(15,2) DEFAULT 0,
    trang_thai ENUM('HOAT_DONG', 'KHOA') DEFAULT 'HOAT_DONG',
    FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id) ON DELETE CASCADE
);

-- 2. Bảng Chấm công (hr_attendance)
CREATE TABLE IF NOT EXISTS hr_attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tai_khoan_id INT NOT NULL,
    ngay_cham_cong DATE NOT NULL,
    check_in TIMESTAMP NULL,
    check_out TIMESTAMP NULL,
    trang_thai ENUM('CHUA_CHECK_IN', 'DA_CHECK_IN', 'DA_CHECK_OUT', 'CHO_DIEU_CHINH', 'DA_XAC_NHAN', 'TU_CHOI') DEFAULT 'CHUA_CHECK_IN',
    ly_do_dieu_chinh TEXT,
    nguoi_xac_nhan_id INT NULL,
    ghi_chu TEXT,
    ngay_tao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id) ON DELETE CASCADE,
    FOREIGN KEY (nguoi_xac_nhan_id) REFERENCES TaiKhoan(id) ON DELETE SET NULL,
    UNIQUE(tai_khoan_id, ngay_cham_cong) -- Một người một ngày chỉ có 1 bản ghi công chính
);

-- 3. Bảng Yêu cầu Nghỉ phép (hr_leave_requests)
CREATE TABLE IF NOT EXISTS hr_leave_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tai_khoan_id INT NOT NULL,
    tu_ngay DATE NOT NULL,
    den_ngay DATE NOT NULL,
    loai_nghi ENUM('NGHI_PHEP_NAM', 'NGHI_OM', 'NGHI_KHONG_LUONG', 'KHAC') DEFAULT 'NGHI_PHEP_NAM',
    ly_do TEXT NOT NULL,
    trang_thai ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI') DEFAULT 'CHO_DUYET',
    nguoi_duyet_id INT NULL,
    ngay_tao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id) ON DELETE CASCADE,
    FOREIGN KEY (nguoi_duyet_id) REFERENCES TaiKhoan(id) ON DELETE SET NULL
);

-- 4. Bảng Chính sách Thưởng (hr_bonus_policies)
CREATE TABLE IF NOT EXISTS hr_bonus_policies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_chinh_sach VARCHAR(50) NOT NULL UNIQUE,
    ten_chinh_sach VARCHAR(255) NOT NULL,
    loai_thuong ENUM('CO_DINH_THEO_BOOKING', 'TY_LE_PHAN_TRAM', 'KHAC') DEFAULT 'CO_DINH_THEO_BOOKING',
    so_tien DECIMAL(15,2) DEFAULT 0,
    dieu_kien_tour ENUM('HOAN_THANH', 'BAT_KY') DEFAULT 'HOAN_THANH',
    trang_thai ENUM('HOAT_DONG', 'NGUNG_HOAT_DONG') DEFAULT 'HOAT_DONG',
    ghi_chu TEXT,
    ngay_tao TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. Bảng Bản ghi Thưởng cá nhân (hr_employee_bonuses)
CREATE TABLE IF NOT EXISTS hr_employee_bonuses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tai_khoan_id INT NOT NULL, -- Người nhận thưởng
    dat_tour_id INT NOT NULL,  -- Booking phát sinh thưởng
    tour_id INT NOT NULL,      -- Tour liên quan
    policy_id INT NOT NULL,    -- Chính sách áp dụng
    so_tien DECIMAL(15,2) NOT NULL,
    ngay_phat_sinh TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    trang_thai ENUM('CHO_DUYET', 'DA_DUYET', 'DA_TINH_LUONG', 'TU_CHOI', 'DA_HUY') DEFAULT 'CHO_DUYET',
    nguoi_duyet_id INT NULL,
    ghi_chu TEXT,
    FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id),
    FOREIGN KEY (dat_tour_id) REFERENCES DatTour(id),
    FOREIGN KEY (tour_id) REFERENCES Tour(id),
    FOREIGN KEY (policy_id) REFERENCES hr_bonus_policies(id),
    FOREIGN KEY (nguoi_duyet_id) REFERENCES TaiKhoan(id),
    UNIQUE(dat_tour_id, policy_id) -- Chống thưởng trùng: Một booking chỉ áp dụng 1 chính sách 1 lần
);

-- 6. Bảng Kỳ Lương (hr_payroll_periods)
CREATE TABLE IF NOT EXISTS hr_payroll_periods (
    id INT AUTO_INCREMENT PRIMARY KEY,
    thang INT NOT NULL,
    nam INT NOT NULL,
    tu_ngay DATE NOT NULL,
    den_ngay DATE NOT NULL,
    trang_thai ENUM('NHAP', 'DA_CHOT', 'DA_THANH_TOAN') DEFAULT 'NHAP',
    nguoi_tao_id INT NOT NULL,
    ngay_tao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (nguoi_tao_id) REFERENCES TaiKhoan(id),
    UNIQUE(thang, nam)
);

-- 7. Bảng Bảng lương cá nhân (hr_payroll_records)
CREATE TABLE IF NOT EXISTS hr_payroll_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    period_id INT NOT NULL,
    tai_khoan_id INT NOT NULL,
    tong_ngay_cong DECIMAL(5,1) DEFAULT 0,
    luong_co_ban_thuc_te DECIMAL(15,2) DEFAULT 0,
    tong_phu_cap DECIMAL(15,2) DEFAULT 0,
    tong_thuong DECIMAL(15,2) DEFAULT 0,
    khau_tru DECIMAL(15,2) DEFAULT 0,
    thuc_lanh DECIMAL(15,2) DEFAULT 0,
    trang_thai ENUM('DRAFT', 'APPROVED', 'PAID') DEFAULT 'DRAFT',
    ghi_chu TEXT,
    FOREIGN KEY (period_id) REFERENCES hr_payroll_periods(id) ON DELETE CASCADE,
    FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id),
    UNIQUE(period_id, tai_khoan_id) -- Mỗi người chỉ có 1 bản ghi trong 1 kỳ lương
);

-- Insert dữ liệu mẫu cho chính sách thưởng
INSERT IGNORE INTO hr_bonus_policies (ma_chinh_sach, ten_chinh_sach, loai_thuong, so_tien, dieu_kien_tour, trang_thai, ghi_chu)
VALUES ('BONUS_COMPLETED_BOOKING', 'Thưởng hoàn thành chốt tour', 'CO_DINH_THEO_BOOKING', 50000, 'HOAN_THANH', 'HOAT_DONG', 'Thưởng 50,000 VNĐ cho nhân viên phụ trách khi Tour chuyển trạng thái Hoàn thành và Booking Đã xác nhận');
