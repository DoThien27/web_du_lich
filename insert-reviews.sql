USE QuanLyTourDuLich;

-- 1. Tạo 10 tài khoản khách hàng mẫu
INSERT IGNORE INTO TaiKhoan (ho_ten, email, mat_khau, so_dien_thoai, vai_tro, trang_thai) VALUES
('Trần Nhất Tâm', 'reviewer1@mail.com', '123456', '0911000001', 'CUSTOMER', 'HOAT_DONG'),
('Lý Hải Nhị', 'reviewer2@mail.com', '123456', '0911000002', 'CUSTOMER', 'HOAT_DONG'),
('Lê Bích Tam', 'reviewer3@mail.com', '123456', '0911000003', 'CUSTOMER', 'HOAT_DONG'),
('Phạm Tứ Quý', 'reviewer4@mail.com', '123456', '0911000004', 'CUSTOMER', 'HOAT_DONG'),
('Hoàng Ngũ Sắc', 'reviewer5@mail.com', '123456', '0911000005', 'CUSTOMER', 'HOAT_DONG'),
('Vũ Lục Hà', 'reviewer6@mail.com', '123456', '0911000006', 'CUSTOMER', 'HOAT_DONG'),
('Đặng Thất Tinh', 'reviewer7@mail.com', '123456', '0911000007', 'CUSTOMER', 'HOAT_DONG'),
('Bùi Bát Trân', 'reviewer8@mail.com', '123456', '0911000008', 'CUSTOMER', 'HOAT_DONG'),
('Đỗ Cửu Long', 'reviewer9@mail.com', '123456', '0911000009', 'CUSTOMER', 'HOAT_DONG'),
('Hồ Thập Toàn', 'reviewer10@mail.com', '123456', '0911000010', 'CUSTOMER', 'HOAT_DONG');

-- 2. Tạo 10 Đơn đặt tour (Trạng thái ĐÃ XÁC NHẬN) cho Tour ID 1
INSERT INTO DatTour (ma_don_hang, tai_khoan_id, tour_id, so_luong_nguoi, gia_moi_nguoi, tong_tien, trang_thai, ngay_dat)
SELECT CONCAT('BK-', 100000 + FLOOR(RAND() * 900000)), id, 1, 2, 3500000, 7000000, 'DA_XAC_NHAN', DATE_SUB(NOW(), INTERVAL id DAY)
FROM TaiKhoan 
WHERE email LIKE 'reviewer%'
  AND id NOT IN (SELECT tai_khoan_id FROM DatTour WHERE tour_id = 1);

-- 3. Tạo 10 Đánh giá cho các đơn trên
INSERT INTO DanhGia (tour_id, tai_khoan_id, dat_tour_id, so_sao, nhan_xet, ngay_danh_gia)
SELECT 1, t.id, d.id, 
       -- Random số sao từ 4-5
       (4 + (t.id % 2)), 
       -- Comment đa dạng
       CASE (t.id % 5)
           WHEN 0 THEN 'Tour rất tuyệt vời, HDV nhiệt tình và đồ ăn ngon! Sẽ ủng hộ công ty dài dài.'
           WHEN 1 THEN 'Chuyến đi ý nghĩa. Cảnh quá đẹp, thời tiết cũng ủng hộ. Cảm ơn TourBooking!'
           WHEN 2 THEN 'Dịch vụ tốt, phòng nghỉ thoải mái, tuy nhiên thời gian di chuyển hơi nhiều một chút.'
           WHEN 3 THEN 'Rất đáng tiền! Điểm 10 cho chất lượng phục vụ của hướng dẫn viên.'
           WHEN 4 THEN 'Cả gia đình mình đã có một kỳ nghỉ thật vui vẻ. Chân thành cảm ơn các bạn!'
       END,
       DATE_SUB(NOW(), INTERVAL (t.id % 3) DAY)
FROM TaiKhoan t
JOIN DatTour d ON d.tai_khoan_id = t.id
WHERE t.email LIKE 'reviewer%' 
AND d.tour_id = 1
AND d.id NOT IN (SELECT dat_tour_id FROM DanhGia);

-- 4. Tạo vài đánh giá cho Tour ID 2 để phong phú thêm
INSERT INTO DatTour (ma_don_hang, tai_khoan_id, tour_id, so_luong_nguoi, gia_moi_nguoi, tong_tien, trang_thai, ngay_dat)
SELECT CONCAT('BK-', 100000 + FLOOR(RAND() * 900000)), id, 2, 1, 5000000, 5000000, 'DA_XAC_NHAN', DATE_SUB(NOW(), INTERVAL (id+5) DAY)
FROM TaiKhoan 
WHERE email IN ('reviewer1@mail.com', 'reviewer3@mail.com', 'reviewer5@mail.com')
  AND id NOT IN (SELECT tai_khoan_id FROM DatTour WHERE tour_id = 2);

INSERT INTO DanhGia (tour_id, tai_khoan_id, dat_tour_id, so_sao, nhan_xet, ngay_danh_gia)
SELECT 2, t.id, d.id, 
       5, 
       'Tour Phú Quốc thật sự xuất sắc, bãi biển đẹp và hải sản tuyệt vời!',
       DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM TaiKhoan t
JOIN DatTour d ON d.tai_khoan_id = t.id
WHERE t.email IN ('reviewer1@mail.com', 'reviewer3@mail.com', 'reviewer5@mail.com') 
AND d.tour_id = 2
AND d.id NOT IN (SELECT dat_tour_id FROM DanhGia);
