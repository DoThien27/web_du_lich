package com.tourbooking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.tourbooking.model.Payment;
import com.tourbooking.util.DBConnection;

public class PaymentDAO {

    public boolean processPayment(Payment payment) {
        String sqlInsertPayment = "INSERT INTO ThanhToan (dat_tour_id, phuong_thuc, so_tien, trang_thai_thanh_toan) VALUES (?, ?, ?, 'THANH_CONG')";
        String sqlUpdateBooking = "UPDATE DatTour SET trang_thai = 'DA_THANH_TOAN' WHERE id = ?";
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Transaction
            
            // 1. Ghi nhận thanh toán
            try (PreparedStatement ps1 = conn.prepareStatement(sqlInsertPayment)) {
                ps1.setInt(1, payment.getDatTourId());
                ps1.setString(2, payment.getPhuongThuc());
                ps1.setBigDecimal(3, payment.getSoTien());
                ps1.executeUpdate();
            }
            
            // 2. Cập nhật trạng thái Booking
            try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdateBooking)) {
                ps2.setInt(1, payment.getDatTourId());
                ps2.executeUpdate();
            }
            
            conn.commit();
            return true;
            
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public java.util.List<Payment> getAllPayments() {
        java.util.List<Payment> payments = new java.util.ArrayList<>();
        String sql = "SELECT * FROM ThanhToan ORDER BY ngay_thanh_toan DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Payment p = new Payment();
                p.setId(rs.getInt("id"));
                p.setDatTourId(rs.getInt("dat_tour_id"));
                p.setPhuongThuc(rs.getString("phuong_thuc"));
                p.setSoTien(rs.getBigDecimal("so_tien"));
                p.setNgayThanhToan(rs.getTimestamp("ngay_thanh_toan"));
                p.setTrangThaiThanhToan(rs.getString("trang_thai_thanh_toan"));
                p.setChiTietGiaoDich(rs.getString("chi_tiet_giao_dich"));
                try { p.setAnhChuyenKhoan(rs.getString("anh_chuyen_khoan")); } catch (SQLException e) {}
                try { p.setNganHangThanhToan(rs.getString("ngan_hang_thanh_toan")); } catch (SQLException e) {}
                payments.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }
    
    public java.util.List<Payment> searchAdminPayments(String keyword, String status, String fromDate, String toDate, com.tourbooking.model.User currentUser) {
        java.util.List<Payment> payments = new java.util.ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT t.* FROM ThanhToan t JOIN DatTour d ON t.dat_tour_id = d.id LEFT JOIN Tour tr ON d.tour_id = tr.id WHERE 1=1");
        java.util.List<Object> params = new java.util.ArrayList<>();
        
        if (currentUser != null) {
            String role = currentUser.getVaiTro();
            if ("NHAN_VIEN".equals(role)) {
                sql.append(" AND d.nguoi_xu_ly_id = ?");
                params.add(currentUser.getId());
            } else if ("TRUONG_PHONG".equals(role)) {
                sql.append(" AND (d.nguoi_xu_ly_id IN (SELECT id FROM TaiKhoan WHERE phong_ban = ?) OR tr.nguoi_tao_id IN (SELECT id FROM TaiKhoan WHERE phong_ban = ?))");
                String pb = currentUser.getPhongBan() != null ? currentUser.getPhongBan() : "NONE";
                params.add(pb);
                params.add(pb);
            }
        }
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND d.ma_don_hang LIKE ?");
            params.add("%" + keyword.trim() + "%");
        }
        
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND t.trang_thai_thanh_toan = ?");
            params.add(status);
        }
        
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND DATE(t.ngay_thanh_toan) >= ?");
            params.add(fromDate);
        }
        
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND DATE(t.ngay_thanh_toan) <= ?");
            params.add(toDate);
        }
        
        sql.append(" ORDER BY t.ngay_thanh_toan DESC");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Payment p = new Payment();
                    p.setId(rs.getInt("id"));
                    p.setDatTourId(rs.getInt("dat_tour_id"));
                    p.setPhuongThuc(rs.getString("phuong_thuc"));
                    p.setSoTien(rs.getBigDecimal("so_tien"));
                    p.setNgayThanhToan(rs.getTimestamp("ngay_thanh_toan"));
                    p.setTrangThaiThanhToan(rs.getString("trang_thai_thanh_toan"));
                    p.setChiTietGiaoDich(rs.getString("chi_tiet_giao_dich"));
                    try { p.setAnhChuyenKhoan(rs.getString("anh_chuyen_khoan")); } catch (SQLException e) {}
                    try { p.setNganHangThanhToan(rs.getString("ngan_hang_thanh_toan")); } catch (SQLException e) {}
                    payments.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }
}
