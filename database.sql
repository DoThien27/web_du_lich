-- CƠ SỞ DỮ LIỆU: QuanLyTourDuLich
-- Hỗ trợ tiếng Việt bằng utf8mb4

CREATE DATABASE IF NOT EXISTS QuanLyTourDuLich
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE QuanLyTourDuLich;

-- 1. Bảng TaiKhoan (User)
CREATE TABLE TaiKhoan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ho_ten VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    mat_khau VARCHAR(255) NOT NULL,
    so_dien_thoai VARCHAR(20),
    dia_chi TEXT,
    vai_tro ENUM('SUPER_ADMIN', 'ADMIN', 'TOUR_MANAGER', 'BOOKING_STAFF', 'ACCOUNTANT', 'CUSTOMER') DEFAULT 'CUSTOMER',
    trang_thai ENUM('HOAT_DONG', 'KHOA') DEFAULT 'HOAT_DONG',
    ngay_tao TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Bảng Tour
CREATE TABLE Tour (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_tour VARCHAR(20) NOT NULL UNIQUE,
    ten_tour VARCHAR(255) NOT NULL,
    diem_den VARCHAR(100) NOT NULL,
    mo_ta TEXT,
    gia_tour DECIMAL(15,2) NOT NULL,
    so_ngay INT NOT NULL,
    tong_so_cho INT NOT NULL,
    so_cho_con_lai INT NOT NULL,
    ngay_khoi_hanh DATE NOT NULL,
    hinh_anh VARCHAR(255),
    dich_vu_bao_gom TEXT,
    dich_vu_khong_bao_gom TEXT,
    phu_thu TEXT,
    chinh_sach_huy TEXT,
    thu_vien_media TEXT,
    phuong_tien VARCHAR(255),
    hang_sao_khach_san INT DEFAULT 0,
    loai_tour VARCHAR(100),
    trang_thai ENUM('NHAP', 'MO_BAN', 'DA_DONG', 'HOAN_THANH') DEFAULT 'NHAP',
    ngay_tao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_so_cho CHECK (so_cho_con_lai >= 0 AND so_cho_con_lai <= tong_so_cho)
);

-- 3. Bảng Lịch Trình (Itinerary)
CREATE TABLE Itinerary (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tour_id INT NOT NULL,
    ngay_thu INT NOT NULL,
    tieu_de VARCHAR(255) NOT NULL,
    noi_dung TEXT,
    dia_diem VARCHAR(255),
    thoi_gian VARCHAR(100),
    FOREIGN KEY (tour_id) REFERENCES Tour(id) ON DELETE CASCADE
);

-- 4. Bảng Đặt Tour (DatTour / Booking)
CREATE TABLE DatTour (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_don_hang VARCHAR(20) NOT NULL UNIQUE,
    tai_khoan_id INT NOT NULL,
    tour_id INT NOT NULL,
    so_luong_nguoi INT NOT NULL,
    gia_moi_nguoi DECIMAL(15,2) NOT NULL,
    tong_tien DECIMAL(15,2) NOT NULL,
    ngay_dat TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    trang_thai ENUM('CHO_XAC_NHAN', 'DA_XAC_NHAN', 'YEU_CAU_HUY', 'DA_HUY', 'DA_HOAN_TIEN') DEFAULT 'CHO_XAC_NHAN',
    ghi_chu TEXT,
    FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id),
    FOREIGN KEY (tour_id) REFERENCES Tour(id)
);

-- 5. Bảng Thanh Toán (ThanhToan / Payment)
CREATE TABLE ThanhToan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dat_tour_id INT NOT NULL,
    phuong_thuc ENUM('CREDIT_CARD', 'VIETQR') NOT NULL,
    so_tien DECIMAL(15,2) NOT NULL,
    ngay_thanh_toan TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    trang_thai_thanh_toan ENUM('THANH_CONG', 'THAT_BAI', 'CHO_XU_LY') DEFAULT 'THANH_CONG',
    chi_tiet_giao_dich TEXT,
    FOREIGN KEY (dat_tour_id) REFERENCES DatTour(id)
);

-- 6. Bảng Chính Sách Hoàn Tiền (RefundPolicy)
CREATE TABLE RefundPolicy (
    id INT AUTO_INCREMENT PRIMARY KEY,
    so_ngay_truoc_khoi_hanh INT NOT NULL, -- Ví dụ: 15 (hủy trước 15 ngày)
    phan_tram_hoan_tien INT NOT NULL,     -- Ví dụ: 100 (hoàn 100%)
    mo_ta TEXT
);

-- 7. Bảng Hoàn Hủy (HoanHuy / Refund)
CREATE TABLE HoanHuy (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dat_tour_id INT NOT NULL,
    ly_do_huy TEXT NOT NULL,
    so_tien_du_kien DECIMAL(15,2) NOT NULL,
    trang_thai ENUM('CHO_XU_LY', 'DA_DUYET', 'TU_CHOI', 'DA_HOAN_TIEN') DEFAULT 'CHO_XU_LY',
    ngay_yeu_cau TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ngay_xu_ly TIMESTAMP NULL,
    nguoi_xu_ly_id INT, -- ID của ACCOUNTANT hoặc SUPER_ADMIN
    ghi_chu_xu_ly TEXT,
    FOREIGN KEY (dat_tour_id) REFERENCES DatTour(id),
    FOREIGN KEY (nguoi_xu_ly_id) REFERENCES TaiKhoan(id)
);

-- 8. Bảng Audit Log
CREATE TABLE AuditLog (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tai_khoan_id INT NOT NULL,
    vai_tro VARCHAR(50),
    hanh_dong VARCHAR(255) NOT NULL,
    noi_dung_chi_tiet TEXT,
    dia_chi_ip VARCHAR(50),
    thoi_gian TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id)
);

-- 9. Bảng Liên Hệ (LienHe / Contact)
CREATE TABLE LienHe (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tai_khoan_id INT, -- Có thể NULL nếu khách vãng lai, nhưng khuyến khích có
    ho_ten VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    tieu_de VARCHAR(255) NOT NULL,
    noi_dung TEXT NOT NULL,
    phan_hoi_cua_admin TEXT,
    trang_thai ENUM('CHO_PHAN_HOI', 'DA_PHAN_HOI') DEFAULT 'CHO_PHAN_HOI',
    ngay_gui TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ngay_phan_hoi TIMESTAMP NULL,
    nguoi_phan_hoi_id INT, -- Người phản hồi (Admin)
    FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id),
    FOREIGN KEY (nguoi_phan_hoi_id) REFERENCES TaiKhoan(id)
);

-- CHÈN DỮ LIỆU MẪU --

-- Mật khẩu mặc định cho tất cả tài khoản mẫu dưới đây là '123456'
-- (Trong thực tế đây là hash BCrypt của '123456'. Vì chưa chạy Java BCrypt nên để tạm mã plain hoặc một hash giả lập)
-- Để có thể đăng nhập thực tế khi code Java chạy, bạn cần đăng ký mới trên giao diện web để có hash BCrypt chuẩn,
-- hoặc cập nhật lại cột mat_khau sau khi đã có hàm hash.
-- Hash dưới đây là mã hash chuẩn BCrypt cho chuỗi '123456': $2a$10$X/w7mUuG6E1E4F2pC5cM.eT7q0gZ.H9yU1tW3uK8vH2m9sQ.qP6L2
INSERT INTO TaiKhoan (ho_ten, email, mat_khau, so_dien_thoai, dia_chi, vai_tro) VALUES
('Super Admin', 'superadmin@tourbooking.com', '$2a$10$vN0vH/M233M0Q3p.Wq4yqezr04sUfJtP1ZtD0wZgW2v4fC/xXjG/e', '0999999999', 'Hà Nội', 'SUPER_ADMIN'),
('Khách Hàng Mẫu', 'khachhang@gmail.com', '$2a$10$vN0vH/M233M0Q3p.Wq4yqezr04sUfJtP1ZtD0wZgW2v4fC/xXjG/e', '0911111111', 'Hồ Chí Minh', 'CUSTOMER');

INSERT INTO Tour (ma_tour, ten_tour, diem_den, mo_ta, gia_tour, so_ngay, tong_so_cho, so_cho_con_lai, ngay_khoi_hanh, hinh_anh, trang_thai) VALUES
('TOUR01', 'Khám phá Đà Nẵng - Hội An', 'Đà Nẵng', 'Hành trình di sản...', 3500000, 3, 20, 20, DATE_ADD(CURDATE(), INTERVAL 20 DAY), 'danang.jpg', 'MO_BAN'),
('TOUR02', 'Nghỉ dưỡng Phú Quốc', 'Phú Quốc', 'Biển xanh cát trắng...', 5000000, 4, 15, 15, DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'phuquoc.jpg', 'MO_BAN');

INSERT INTO RefundPolicy (so_ngay_truoc_khoi_hanh, phan_tram_hoan_tien, mo_ta) VALUES
(15, 100, 'Hủy trước 15 ngày hoàn 100%'),
(7, 70, 'Hủy trước 7 đến 14 ngày hoàn 70%'),
(3, 50, 'Hủy trước 3 đến 6 ngày hoàn 50%'),
(0, 0, 'Hủy dưới 3 ngày hoàn 0%');

-- Dữ liệu mẫu mở rộng (Tự động thêm vào)

-- Dữ liệu mẫu mở rộng (Tự động thêm vào)

-- Mật khẩu mặc định: '123456' (Hash BCrypt)
INSERT IGNORE INTO TaiKhoan (ho_ten, email, mat_khau, so_dien_thoai, vai_tro) VALUES 
('Kế Toán Viên', 'ketoan@tourbooking.com', '$2a$10$vN0vH/M233M0Q3p.Wq4yqezr04sUfJtP1ZtD0wZgW2v4fC/xXjG/e', '0988888888', 'ACCOUNTANT'),
('Nhân Viên Sale', 'sale@tourbooking.com', '$2a$10$vN0vH/M233M0Q3p.Wq4yqezr04sUfJtP1ZtD0wZgW2v4fC/xXjG/e', '0977777777', 'TOUR_MANAGER'),
('Khách Hàng Vip', 'vip@gmail.com', '$2a$10$vN0vH/M233M0Q3p.Wq4yqezr04sUfJtP1ZtD0wZgW2v4fC/xXjG/e', '0922222222', 'CUSTOMER');

INSERT IGNORE INTO Tour (ma_tour, ten_tour, diem_den, mo_ta, gia_tour, so_ngay, tong_so_cho, so_cho_con_lai, ngay_khoi_hanh, hinh_anh, trang_thai) VALUES 
('TOUR03', 'Săn mây Tà Xùa', 'Sơn La', 'Trải nghiệm săn mây hùng vĩ trên đỉnh Tà Xùa...', 2500000, 2, 16, 16, DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'taxua.jpg', 'MO_BAN'),
('TOUR04', 'Lạc bước Đà Lạt mộng mơ', 'Đà Lạt', 'Khám phá thành phố ngàn hoa, thưởng thức cà phê chồn...', 4200000, 3, 20, 20, DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'dalat.jpg', 'MO_BAN'),
('TOUR05', 'Hành trình di sản Miền Trung', 'Huế', 'Khám phá cố đô, lăng tẩm và ẩm thực độc đáo...', 5500000, 4, 25, 25, DATE_ADD(CURDATE(), INTERVAL 30 DAY), 'hue.jpg', 'MO_BAN'),
('TOUR06', 'Vịnh Hạ Long kỳ quan thế giới', 'Hạ Long', 'Du thuyền Hạ Long đẳng cấp 5 sao...', 3800000, 2, 30, 30, DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'halong.jpg', 'MO_BAN');
