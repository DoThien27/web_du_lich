USE QuanLyTourDuLich;

CREATE TABLE IF NOT EXISTS LienHe (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tai_khoan_id INT,
    ho_ten VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    tieu_de VARCHAR(255) NOT NULL,
    noi_dung TEXT NOT NULL,
    phan_hoi_cua_admin TEXT,
    trang_thai ENUM('CHO_PHAN_HOI', 'DA_PHAN_HOI') DEFAULT 'CHO_PHAN_HOI',
    ngay_gui TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ngay_phan_hoi TIMESTAMP NULL,
    nguoi_phan_hoi_id INT,
    FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id),
    FOREIGN KEY (nguoi_phan_hoi_id) REFERENCES TaiKhoan(id)
);
