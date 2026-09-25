USE QuanLyTourDuLich;
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM TaiKhoan;
SET FOREIGN_KEY_CHECKS = 1;

-- Mật khẩu mặc định là '123456' (đã hash bằng BCrypt)
SET @default_pwd = '$2a$10$vN0vH/M233M0Q3p.Wq4yqezr04sUfJtP1ZtD0wZgW2v4fC/xXjG/e';

INSERT INTO TaiKhoan (ho_ten, email, mat_khau, so_dien_thoai, vai_tro, phong_ban, trang_thai, hang_thanh_vien, tong_chi_tieu) VALUES
('Quản Trị Viên', 'admin@tourbooking.com', @default_pwd, '0900000001', 'ADMIN', NULL, 'HOAT_DONG', 'NONE', 0),
('Giám Đốc', 'giamdoc@tourbooking.com', @default_pwd, '0900000002', 'GIAM_DOC', NULL, 'HOAT_DONG', 'NONE', 0),
('Trưởng Phòng Điều Hành', 'truongphong.dl@tourbooking.com', @default_pwd, '0900000003', 'TRUONG_PHONG', 'DIEU_HANH', 'HOAT_DONG', 'NONE', 0),
('Trưởng Phòng CSKH', 'truongphong.cs@tourbooking.com', @default_pwd, '0900000004', 'TRUONG_PHONG', 'CSKH', 'HOAT_DONG', 'NONE', 0),
('Nhân Viên Điều Hành 1', 'nhanvien.dl1@tourbooking.com', @default_pwd, '0900000005', 'NHAN_VIEN', 'DIEU_HANH', 'HOAT_DONG', 'NONE', 0),
('Nhân Viên Điều Hành 2', 'nhanvien.dl2@tourbooking.com', @default_pwd, '0900000006', 'NHAN_VIEN', 'DIEU_HANH', 'HOAT_DONG', 'NONE', 0),
('Nhân Viên CSKH', 'nhanvien.cs@tourbooking.com', @default_pwd, '0900000007', 'NHAN_VIEN', 'CSKH', 'HOAT_DONG', 'NONE', 0),
('Kế Toán Trưởng', 'ketoan@tourbooking.com', @default_pwd, '0900000008', 'NHAN_VIEN', 'KE_TOAN', 'HOAT_DONG', 'NONE', 0),

-- Khách hàng
('Nguyễn Văn Khách', 'khachhang1@gmail.com', @default_pwd, '0912345678', 'CUSTOMER', NULL, 'HOAT_DONG', 'KIM_CUONG', 150000000),
('Trần Thị Thường', 'khachhang2@gmail.com', @default_pwd, '0987654321', 'CUSTOMER', NULL, 'HOAT_DONG', 'VANG', 50000000),
('Lê Khách Mới', 'khachhang3@gmail.com', @default_pwd, '0922334455', 'CUSTOMER', NULL, 'HOAT_DONG', 'NONE', 0),
('Phạm Khách Tiềm Năng', 'khachhang4@gmail.com', @default_pwd, '0933445566', 'CUSTOMER', NULL, 'HOAT_DONG', 'BAC', 15000000),
('Hoàng Khách Cũ', 'khachhang5@gmail.com', @default_pwd, '0944556677', 'CUSTOMER', NULL, 'KHOA', 'NONE', 0);
