package com.tourbooking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.tourbooking.model.Booking;
import com.tourbooking.model.Tour;
import com.tourbooking.model.User;
import com.tourbooking.util.DBConnection;

public class BookingDAO {

    public String createBooking(Booking booking) {
        String sqlCheckTour = "SELECT so_cho_con_lai FROM Tour WHERE id = ? FOR UPDATE";
        String sqlUpdateTour = "UPDATE Tour SET so_cho_con_lai = so_cho_con_lai - ? WHERE id = ?";
        String sqlInsertBooking = "INSERT INTO DatTour (ma_don_hang, tai_khoan_id, tour_id, so_luong_nguoi, gia_moi_nguoi, tong_tien, giam_gia, ma_khuyen_mai, trang_thai, sl_nguoi_lon, sl_tre_em, sl_em_be, gia_tre_em, gia_em_be, ngay_khoi_hanh, ho_ten_nguoi_dat, sdt_nguoi_dat, email_nguoi_dat, yeu_cau_dac_biet) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'CHO_XAC_NHAN', ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            if (booking.getSoLuongNguoi() <= 0) {
                return "Số lượng người phải lớn hơn 0!";
            }
            
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction
            
            // 1. Khóa bản ghi Tour và kiểm tra số lượng
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckTour)) {
                psCheck.setInt(1, booking.getTourId());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        int soChoConLai = rs.getInt("so_cho_con_lai");
                        if (soChoConLai < booking.getSoLuongNguoi()) {
                            conn.rollback();
                            return "Không đủ số lượng chỗ trống!";
                        }
                    } else {
                        conn.rollback();
                        return "Không tìm thấy Tour!";
                    }
                }
            }
            
            // 2. Trừ số lượng chỗ
            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateTour)) {
                psUpdate.setInt(1, booking.getSoLuongNguoi());
                psUpdate.setInt(2, booking.getTourId());
                psUpdate.executeUpdate();
            }
            
            // 2.5 Cập nhật số lượt sử dụng Khuyến Mãi (nếu có)
            if (booking.getMaKhuyenMai() != null && !booking.getMaKhuyenMai().isEmpty()) {
                String sqlUpdatePromo = "UPDATE KhuyenMai SET so_lan_da_dung = so_lan_da_dung + 1 " +
                                        "WHERE ma_km = ? AND (so_lan_su_dung_toi_da = 0 OR so_lan_da_dung < so_lan_su_dung_toi_da)";
                try (PreparedStatement psPromo = conn.prepareStatement(sqlUpdatePromo)) {
                    psPromo.setString(1, booking.getMaKhuyenMai());
                    int rows = psPromo.executeUpdate();
                    if (rows == 0) {
                        conn.rollback();
                        return "Mã khuyến mãi không hợp lệ hoặc đã hết lượt sử dụng!";
                    }
                }
            }
            
            // 3. Tạo mã đơn hàng random (Ví dụ: DH + timestamp)
            String maDon = "DH" + System.currentTimeMillis() % 1000000;
            booking.setMaDonHang(maDon);
            
            // 4. Lưu đơn hàng
            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsertBooking, Statement.RETURN_GENERATED_KEYS)) {
                psInsert.setString(1, booking.getMaDonHang());
                psInsert.setInt(2, booking.getTaiKhoanId());
                psInsert.setInt(3, booking.getTourId());
                psInsert.setInt(4, booking.getSoLuongNguoi());
                psInsert.setBigDecimal(5, booking.getGiaMoiNguoi());
                psInsert.setBigDecimal(6, booking.getTongTien());
                psInsert.setBigDecimal(7, booking.getGiamGia());
                psInsert.setString(8, booking.getMaKhuyenMai());
                psInsert.setInt(9, booking.getSlNguoiLon());
                psInsert.setInt(10, booking.getSlTreEm());
                psInsert.setInt(11, booking.getSlEmBe());
                psInsert.setBigDecimal(12, booking.getGiaTreEm() != null ? booking.getGiaTreEm() : java.math.BigDecimal.ZERO);
                psInsert.setBigDecimal(13, booking.getGiaEmBe() != null ? booking.getGiaEmBe() : java.math.BigDecimal.ZERO);
                if (booking.getNgayKhoiHanh() != null && !booking.getNgayKhoiHanh().trim().isEmpty()) {
                    psInsert.setDate(14, java.sql.Date.valueOf(booking.getNgayKhoiHanh()));
                } else {
                    psInsert.setNull(14, java.sql.Types.DATE);
                }
                psInsert.setString(15, booking.getHoTenNguoiDat());
                psInsert.setString(16, booking.getSdtNguoiDat());
                psInsert.setString(17, booking.getEmailNguoiDat());
                psInsert.setString(18, booking.getYeuCauDacBiet());
                
                int rows = psInsert.executeUpdate();
                if (rows > 0) {
                    try (ResultSet rs = psInsert.getGeneratedKeys()) {
                        if (rs.next()) {
                            booking.setId(rs.getInt(1));
                        }
                    }
                }
            }
            
            conn.commit(); // Hoàn tất Transaction
            return "SUCCESS";
            
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return "Lỗi hệ thống: " + e.getMessage();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT d.*, t.ten_tour, t.ngay_khoi_hanh AS tour_ngay_khoi_hanh FROM DatTour d " +
                     "JOIN Tour t ON d.tour_id = t.id " +
                     "WHERE d.tai_khoan_id = ? ORDER BY d.ngay_dat DESC";
                     
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setId(rs.getInt("id"));
                    b.setMaDonHang(rs.getString("ma_don_hang"));
                    b.setTourId(rs.getInt("tour_id"));
                    b.setSoLuongNguoi(rs.getInt("so_luong_nguoi"));
                    b.setTongTien(rs.getBigDecimal("tong_tien"));
                    b.setNgayDat(rs.getTimestamp("ngay_dat"));
                    b.setTrangThai(rs.getString("trang_thai"));
                    b.setNgayKhoiHanh(rs.getString("ngay_khoi_hanh"));
                    try { b.setHoTenNguoiDat(rs.getString("ho_ten_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setSdtNguoiDat(rs.getString("sdt_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setEmailNguoiDat(rs.getString("email_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setYeuCauDacBiet(rs.getString("yeu_cau_dac_biet")); } catch (SQLException e) {}
                    
                    Tour t = new Tour();
                    t.setTenTour(rs.getString("ten_tour"));
                    t.setNgayKhoiHanh(rs.getDate("tour_ngay_khoi_hanh"));
                    b.setTour(t);
                    
                    bookings.add(b);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT d.*, t.ten_tour, t.ngay_khoi_hanh AS tour_ngay_khoi_hanh, tk.ho_ten, tk.email, tk.so_dien_thoai FROM DatTour d " +
                     "JOIN Tour t ON d.tour_id = t.id " +
                     "JOIN TaiKhoan tk ON d.tai_khoan_id = tk.id " +
                     "ORDER BY d.ngay_dat DESC";
                     
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Booking b = new Booking();
                b.setId(rs.getInt("id"));
                b.setMaDonHang(rs.getString("ma_don_hang"));
                b.setTaiKhoanId(rs.getInt("tai_khoan_id"));
                b.setTourId(rs.getInt("tour_id"));
                b.setSoLuongNguoi(rs.getInt("so_luong_nguoi"));
                b.setTongTien(rs.getBigDecimal("tong_tien"));
                b.setNgayDat(rs.getTimestamp("ngay_dat"));
                b.setTrangThai(rs.getString("trang_thai"));
                b.setNgayKhoiHanh(rs.getString("ngay_khoi_hanh"));
                try { b.setHoTenNguoiDat(rs.getString("ho_ten_nguoi_dat")); } catch (SQLException e) {}
                try { b.setSdtNguoiDat(rs.getString("sdt_nguoi_dat")); } catch (SQLException e) {}
                try { b.setEmailNguoiDat(rs.getString("email_nguoi_dat")); } catch (SQLException e) {}
                try { b.setYeuCauDacBiet(rs.getString("yeu_cau_dac_biet")); } catch (SQLException e) {}
                
                Tour t = new Tour();
                t.setTenTour(rs.getString("ten_tour"));
                t.setNgayKhoiHanh(rs.getDate("tour_ngay_khoi_hanh"));
                b.setTour(t);
                
                User u = new User();
                u.setHoTen(rs.getString("ho_ten"));
                u.setEmail(rs.getString("email"));
                u.setSoDienThoai(rs.getString("so_dien_thoai"));
                b.setUser(u);
                
                bookings.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public List<Booking> getBookingsByTourId(int tourId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT d.*, t.ten_tour, t.ngay_khoi_hanh AS tour_ngay_khoi_hanh, tk.ho_ten, tk.email, tk.so_dien_thoai FROM DatTour d " +
                     "JOIN Tour t ON d.tour_id = t.id " +
                     "JOIN TaiKhoan tk ON d.tai_khoan_id = tk.id " +
                     "WHERE d.tour_id = ? " +
                     "ORDER BY d.ngay_dat DESC";
                     
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, tourId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setId(rs.getInt("id"));
                    b.setMaDonHang(rs.getString("ma_don_hang"));
                    b.setTaiKhoanId(rs.getInt("tai_khoan_id"));
                    b.setTourId(rs.getInt("tour_id"));
                    b.setSoLuongNguoi(rs.getInt("so_luong_nguoi"));
                    b.setGiaMoiNguoi(rs.getBigDecimal("gia_moi_nguoi"));
                    b.setTongTien(rs.getBigDecimal("tong_tien"));
                    b.setNgayDat(rs.getTimestamp("ngay_dat"));
                    b.setTrangThai(rs.getString("trang_thai"));
                    b.setNgayKhoiHanh(rs.getString("ngay_khoi_hanh"));
                    try { b.setHoTenNguoiDat(rs.getString("ho_ten_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setSdtNguoiDat(rs.getString("sdt_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setEmailNguoiDat(rs.getString("email_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setYeuCauDacBiet(rs.getString("yeu_cau_dac_biet")); } catch (SQLException e) {}
                    
                    Tour t = new Tour();
                    t.setTenTour(rs.getString("ten_tour"));
                    t.setNgayKhoiHanh(rs.getDate("tour_ngay_khoi_hanh"));
                    b.setTour(t);
                    
                    User u = new User();
                    u.setHoTen(rs.getString("ho_ten"));
                    u.setEmail(rs.getString("email"));
                    u.setSoDienThoai(rs.getString("so_dien_thoai"));
                    b.setUser(u);
                    
                    bookings.add(b);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    public List<Booking> searchAdminBookings(String keyword, String status, String fromDate, String toDate, String promoCode, com.tourbooking.model.User currentUser) {
        List<Booking> bookings = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT d.*, t.ten_tour, t.ngay_khoi_hanh AS tour_ngay_khoi_hanh, tk.ho_ten, tk.email, tk.so_dien_thoai FROM DatTour d " +
                     "JOIN Tour t ON d.tour_id = t.id " +
                     "JOIN TaiKhoan tk ON d.tai_khoan_id = tk.id WHERE 1=1");
                     
        List<Object> params = new ArrayList<>();
        
        if (currentUser != null) {
            String role = currentUser.getVaiTro();
            if ("NHAN_VIEN".equals(role)) {
                sql.append(" AND d.nguoi_xu_ly_id = ?");
                params.add(currentUser.getId());
            } else if ("TRUONG_PHONG".equals(role)) {
                sql.append(" AND (d.nguoi_xu_ly_id IN (SELECT id FROM TaiKhoan WHERE phong_ban = ?) OR t.nguoi_tao_id IN (SELECT id FROM TaiKhoan WHERE phong_ban = ?))");
                String pb = currentUser.getPhongBan() != null ? currentUser.getPhongBan() : "NONE";
                params.add(pb);
                params.add(pb);
            }
        }
        
        if (promoCode != null && !promoCode.trim().isEmpty()) {
            sql.append(" AND d.ma_khuyen_mai = ?");
            params.add(promoCode.trim());
        }

        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (d.ma_don_hang LIKE ? OR tk.ho_ten LIKE ? OR tk.so_dien_thoai LIKE ?)");
            String searchPattern = "%" + keyword.trim() + "%";
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
        }
        
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND d.trang_thai = ?");
            params.add(status);
        }
        
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND DATE(d.ngay_dat) >= ?");
            params.add(fromDate);
        }
        
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND DATE(d.ngay_dat) <= ?");
            params.add(toDate);
        }
        
        sql.append(" ORDER BY d.ngay_dat DESC");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setId(rs.getInt("id"));
                    b.setMaDonHang(rs.getString("ma_don_hang"));
                    b.setTaiKhoanId(rs.getInt("tai_khoan_id"));
                    b.setTourId(rs.getInt("tour_id"));
                    b.setSoLuongNguoi(rs.getInt("so_luong_nguoi"));
                    b.setGiaMoiNguoi(rs.getBigDecimal("gia_moi_nguoi"));
                    b.setTongTien(rs.getBigDecimal("tong_tien"));
                    b.setNgayDat(rs.getTimestamp("ngay_dat"));
                    b.setTrangThai(rs.getString("trang_thai"));
                    b.setNgayKhoiHanh(rs.getString("ngay_khoi_hanh"));
                    b.setMaKhuyenMai(rs.getString("ma_khuyen_mai"));
                    try { b.setHoTenNguoiDat(rs.getString("ho_ten_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setSdtNguoiDat(rs.getString("sdt_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setEmailNguoiDat(rs.getString("email_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setYeuCauDacBiet(rs.getString("yeu_cau_dac_biet")); } catch (SQLException e) {}
                    b.setGiamGia(rs.getBigDecimal("giam_gia"));
                    try {
                        b.setNguoiXuLyId(rs.getInt("nguoi_xu_ly_id"));
                        if (rs.wasNull()) {
                            b.setNguoiXuLyId(null);
                        }
                    } catch (SQLException e) {}
                    
                    Tour t = new Tour();
                    t.setTenTour(rs.getString("ten_tour"));
                    t.setNgayKhoiHanh(rs.getDate("tour_ngay_khoi_hanh"));
                    b.setTour(t);
                    
                    User u = new User();
                    u.setHoTen(rs.getString("ho_ten"));
                    u.setEmail(rs.getString("email"));
                    u.setSoDienThoai(rs.getString("so_dien_thoai"));
                    b.setUser(u);
                    
                    bookings.add(b);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    public Booking getBookingById(int bookingId, int userId) {
        String sql = "SELECT * FROM DatTour WHERE id = ? AND tai_khoan_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Booking b = new Booking();
                    b.setId(rs.getInt("id"));
                    b.setMaDonHang(rs.getString("ma_don_hang"));
                    b.setTaiKhoanId(rs.getInt("tai_khoan_id"));
                    b.setTourId(rs.getInt("tour_id"));
                    b.setSoLuongNguoi(rs.getInt("so_luong_nguoi"));
                    b.setTongTien(rs.getBigDecimal("tong_tien"));
                    b.setNgayDat(rs.getTimestamp("ngay_dat"));
                    b.setTrangThai(rs.getString("trang_thai"));
                    b.setNgayKhoiHanh(rs.getString("ngay_khoi_hanh"));
                    try { b.setHoTenNguoiDat(rs.getString("ho_ten_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setSdtNguoiDat(rs.getString("sdt_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setEmailNguoiDat(rs.getString("email_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setYeuCauDacBiet(rs.getString("yeu_cau_dac_biet")); } catch (SQLException e) {}
                    return b;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Booking getBookingById(int bookingId) {
        String sql = "SELECT * FROM DatTour WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Booking b = new Booking();
                    b.setId(rs.getInt("id"));
                    b.setMaDonHang(rs.getString("ma_don_hang"));
                    b.setTaiKhoanId(rs.getInt("tai_khoan_id"));
                    b.setTourId(rs.getInt("tour_id"));
                    b.setSoLuongNguoi(rs.getInt("so_luong_nguoi"));
                    b.setTongTien(rs.getBigDecimal("tong_tien"));
                    b.setGiamGia(rs.getBigDecimal("giam_gia"));
                    b.setMaKhuyenMai(rs.getString("ma_khuyen_mai"));
                    b.setNgayDat(rs.getTimestamp("ngay_dat"));
                    b.setTrangThai(rs.getString("trang_thai"));
                    b.setNgayKhoiHanh(rs.getString("ngay_khoi_hanh"));
                    try { b.setHoTenNguoiDat(rs.getString("ho_ten_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setSdtNguoiDat(rs.getString("sdt_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setEmailNguoiDat(rs.getString("email_nguoi_dat")); } catch (SQLException e) {}
                    try { b.setYeuCauDacBiet(rs.getString("yeu_cau_dac_biet")); } catch (SQLException e) {}
                    return b;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateBookingStatus(int bookingId, String status) {
        String sql = "UPDATE DatTour SET trang_thai = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean assignBooking(int bookingId, Integer assigneeId) {
        String sql = "UPDATE DatTour SET nguoi_xu_ly_id = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (assigneeId != null) {
                ps.setInt(1, assigneeId);
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
