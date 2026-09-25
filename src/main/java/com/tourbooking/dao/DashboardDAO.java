package com.tourbooking.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.tourbooking.util.DBConnection;

public class DashboardDAO {

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Khởi tạo giá trị mặc định để tránh NullPointerException trong JSP
        stats.put("totalTours", 0);
        stats.put("totalBookings", 0);
        stats.put("totalRevenue", BigDecimal.ZERO);
        stats.put("totalCustomers", 0);
        
        String sqlTours = "SELECT COUNT(*) FROM Tour WHERE trang_thai = 'MO_BAN'";
        String sqlBookings = "SELECT COUNT(*) FROM DatTour WHERE trang_thai IN ('CHO_XAC_NHAN', 'DA_THANH_TOAN', 'DA_XAC_NHAN', 'HOAN_THANH')";
        String sqlRevenue = "SELECT COALESCE(SUM(tong_tien), 0) FROM DatTour WHERE trang_thai IN ('DA_XAC_NHAN', 'DA_THANH_TOAN', 'HOAN_THANH')";
        String sqlCustomers = "SELECT COUNT(*) FROM TaiKhoan WHERE vai_tro = 'CUSTOMER'";
        
        try (Connection conn = DBConnection.getConnection()) {
            
            try (PreparedStatement ps = conn.prepareStatement(sqlTours);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("totalTours", rs.getInt(1));
            }
            
            try (PreparedStatement ps = conn.prepareStatement(sqlBookings);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("totalBookings", rs.getInt(1));
            }
            
            try (PreparedStatement ps = conn.prepareStatement(sqlRevenue);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal rev = rs.getBigDecimal(1);
                    stats.put("totalRevenue", rev != null ? rev : BigDecimal.ZERO);
                }
            }
            
            try (PreparedStatement ps = conn.prepareStatement(sqlCustomers);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("totalCustomers", rs.getInt(1));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return stats;
    }

    public Map<String, Integer> getBookingStatusStats() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT trang_thai, COUNT(*) FROM DatTour GROUP BY trang_thai";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString(1), rs.getInt(2));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public java.util.List<com.tourbooking.model.Booking> getRecentBookings(int limit) {
        java.util.List<com.tourbooking.model.Booking> list = new java.util.ArrayList<>();
        String sql = "SELECT d.*, tk.ho_ten, tk.so_dien_thoai FROM DatTour d " +
                     "LEFT JOIN TaiKhoan tk ON d.tai_khoan_id = tk.id " +
                     "ORDER BY d.ngay_dat DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    com.tourbooking.model.Booking b = new com.tourbooking.model.Booking();
                    b.setId(rs.getInt("id"));
                    b.setMaDonHang(rs.getString("ma_don_hang"));
                    b.setTourId(rs.getInt("tour_id"));
                    b.setTaiKhoanId(rs.getInt("tai_khoan_id"));
                    b.setSoLuongNguoi(rs.getInt("so_luong_nguoi"));
                    b.setGiaMoiNguoi(rs.getBigDecimal("gia_moi_nguoi"));
                    b.setTongTien(rs.getBigDecimal("tong_tien"));
                    b.setGiamGia(rs.getBigDecimal("giam_gia"));
                    b.setMaKhuyenMai(rs.getString("ma_khuyen_mai"));
                    b.setNgayDat(rs.getTimestamp("ngay_dat"));
                    b.setTrangThai(rs.getString("trang_thai"));
                    
                    com.tourbooking.model.User u = new com.tourbooking.model.User();
                    u.setHoTen(rs.getString("ho_ten") != null ? rs.getString("ho_ten") : "Khách vãng lai");
                    u.setSoDienThoai(rs.getString("so_dien_thoai") != null ? rs.getString("so_dien_thoai") : "");
                    b.setUser(u);
                    
                    list.add(b);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public BigDecimal getRevenueThisMonth() {
        String sql = "SELECT COALESCE(SUM(tong_tien), 0) FROM DatTour WHERE trang_thai IN ('DA_XAC_NHAN', 'DA_THANH_TOAN', 'HOAN_THANH') AND MONTH(ngay_dat) = MONTH(CURRENT_DATE()) AND YEAR(ngay_dat) = YEAR(CURRENT_DATE())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {}
        return BigDecimal.ZERO;
    }

    public int getNewCustomersThisMonth() {
        String sql = "SELECT COUNT(*) FROM TaiKhoan WHERE vai_tro = 'CUSTOMER' AND MONTH(ngay_tao) = MONTH(CURRENT_DATE()) AND YEAR(ngay_tao) = YEAR(CURRENT_DATE())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {}
        return 0;
    }

    public java.util.List<com.tourbooking.model.Tour> getTopSellingTours(int limit) {
        java.util.List<com.tourbooking.model.Tour> list = new java.util.ArrayList<>();
        String sql = "SELECT t.id, t.ten_tour, t.gia_tour, COUNT(d.id) AS so_don " +
                     "FROM Tour t LEFT JOIN DatTour d ON t.id = d.tour_id AND d.trang_thai IN ('DA_XAC_NHAN', 'DA_THANH_TOAN', 'HOAN_THANH') " +
                     "GROUP BY t.id, t.ten_tour, t.gia_tour ORDER BY so_don DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    com.tourbooking.model.Tour t = new com.tourbooking.model.Tour();
                    t.setId(rs.getInt("id"));
                    t.setTenTour(rs.getString("ten_tour"));
                    t.setGiaTour(rs.getBigDecimal("gia_tour"));
                    t.setSoChoDaDat(rs.getInt("so_don")); // Reusing this field to store booking count for display
                    list.add(t);
                }
            }
        } catch (SQLException e) {}
        return list;
    }

    public java.util.List<com.tourbooking.model.Tour> getUpcomingTours(int limit) {
        java.util.List<com.tourbooking.model.Tour> list = new java.util.ArrayList<>();
        String sql = "SELECT id, ten_tour, ngay_khoi_hanh, tong_so_cho, so_cho_con_lai " +
                     "FROM Tour WHERE ngay_khoi_hanh >= CURRENT_DATE() AND trang_thai = 'MO_BAN' " +
                     "ORDER BY ngay_khoi_hanh ASC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    com.tourbooking.model.Tour t = new com.tourbooking.model.Tour();
                    t.setId(rs.getInt("id"));
                    t.setTenTour(rs.getString("ten_tour"));
                    t.setNgayKhoiHanh(rs.getDate("ngay_khoi_hanh"));
                    t.setTongSoCho(rs.getInt("tong_so_cho"));
                    t.setSoChoConLai(rs.getInt("so_cho_con_lai"));
                    list.add(t);
                }
            }
        } catch (SQLException e) {}
        return list;
    }
}
