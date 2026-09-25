-- Dữ liệu mẫu mở rộng (Tự động thêm vào)

-- Mật khẩu mặc định: '123456' (Hash BCrypt)
INSERT IGNORE INTO TaiKhoan (ho_ten, email, mat_khau, so_dien_thoai, vai_tro) VALUES 
('Kế Toán Viên', 'ketoan@tourbooking.com', '$2a$10$vN0vH/M233M0Q3p.Wq4yqezr04sUfJtP1ZtD0wZgW2v4fC/xXjG/e', '0988888888', 'ACCOUNTANT'),
('Nhân Viên Sale', 'sale@tourbooking.com', '$2a$10$vN0vH/M233M0Q3p.Wq4yqezr04sUfJtP1ZtD0wZgW2v4fC/xXjG/e', '0977777777', 'TOUR_MANAGER'),
('Khách Hàng Vip', 'vip@gmail.com', '$2a$10$vN0vH/M233M0Q3p.Wq4yqezr04sUfJtP1ZtD0wZgW2v4fC/xXjG/e', '0922222222', 'CUSTOMER');

INSERT IGNORE INTO Tour (ma_tour, ten_tour, diem_den, mo_ta, gia_tour, so_ngay, tong_so_cho, so_cho_con_lai, ngay_khoi_hanh, hinh_anh, trang_thai) VALUES 
('TOUR03', 'Săn mây Tà Xùa', 'Sơn La', 'Trải nghiệm săn mây hùng vĩ trên đỉnh Tà Xùa...', 2500000, 2, 16, 16, DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'taxua.jpg', 'ACTIVE'),
('TOUR04', 'Lạc bước Đà Lạt mộng mơ', 'Đà Lạt', 'Khám phá thành phố ngàn hoa, thưởng thức cà phê chồn...', 4200000, 3, 20, 20, DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'dalat.jpg', 'ACTIVE'),
('TOUR05', 'Hành trình di sản Miền Trung', 'Huế', 'Khám phá cố đô, lăng tẩm và ẩm thực độc đáo...', 5500000, 4, 25, 25, DATE_ADD(CURDATE(), INTERVAL 30 DAY), 'hue.jpg', 'ACTIVE'),
('TOUR06', 'Vịnh Hạ Long kỳ quan thế giới', 'Hạ Long', 'Du thuyền Hạ Long đẳng cấp 5 sao...', 3800000, 2, 30, 30, DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'halong.jpg', 'ACTIVE');
