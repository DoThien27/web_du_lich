-- SQL script để cập nhật cấu trúc cơ sở dữ liệu cho hệ thống RBAC mới

-- 1. Cập nhật bảng TaiKhoan
-- Thêm cột phong_ban
ALTER TABLE TaiKhoan ADD COLUMN phong_ban ENUM('SALE', 'CSKH', 'DIEU_HANH', 'KE_TOAN') NULL AFTER vai_tro;

-- Mapping dữ liệu role cũ sang tạm thời (nếu có dữ liệu) để tránh lỗi khi sửa ENUM
UPDATE TaiKhoan SET vai_tro = 'ADMIN' WHERE vai_tro IN ('SUPER_ADMIN', 'ADMIN');
UPDATE TaiKhoan SET vai_tro = 'TRUONG_PHONG', phong_ban = 'DIEU_HANH' WHERE vai_tro = 'TOUR_MANAGER';
UPDATE TaiKhoan SET vai_tro = 'NHAN_VIEN', phong_ban = 'SALE' WHERE vai_tro = 'BOOKING_STAFF';
UPDATE TaiKhoan SET vai_tro = 'NHAN_VIEN', phong_ban = 'KE_TOAN' WHERE vai_tro = 'ACCOUNTANT';

-- Thay đổi định nghĩa ENUM cho vai_tro
ALTER TABLE TaiKhoan MODIFY COLUMN vai_tro ENUM('ADMIN', 'GIAM_DOC', 'TRUONG_PHONG', 'NHAN_VIEN', 'CUSTOMER') DEFAULT 'CUSTOMER';

-- 2. Cập nhật bảng DatTour
-- Thêm người xử lý (Nhân viên được phân công)
ALTER TABLE DatTour ADD COLUMN nguoi_xu_ly_id INT NULL AFTER tong_tien;
ALTER TABLE DatTour ADD CONSTRAINT fk_dattour_nguoixuly FOREIGN KEY (nguoi_xu_ly_id) REFERENCES TaiKhoan(id);

-- 3. Cập nhật bảng Tour
-- Thêm người tạo / người quản lý tour
ALTER TABLE Tour ADD COLUMN nguoi_tao_id INT NULL AFTER trang_thai;
ALTER TABLE Tour ADD CONSTRAINT fk_tour_nguoitao FOREIGN KEY (nguoi_tao_id) REFERENCES TaiKhoan(id);

-- Gán mặc định Admin cho các tour và booking hiện có (để không bị lỗi null pointer khi lấy dữ liệu theo phân quyền)
SET @admin_id = (SELECT id FROM TaiKhoan WHERE vai_tro = 'ADMIN' LIMIT 1);
UPDATE Tour SET nguoi_tao_id = @admin_id WHERE nguoi_tao_id IS NULL AND @admin_id IS NOT NULL;
UPDATE DatTour SET nguoi_xu_ly_id = @admin_id WHERE nguoi_xu_ly_id IS NULL AND @admin_id IS NOT NULL;
