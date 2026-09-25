package com.tourbooking.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.tourbooking.model.Refund;
import com.tourbooking.util.DBConnection;

public class RefundDAO {

    public boolean requestRefund(Refund refund) {
        String sqlInsertRefund = "INSERT INTO HoanHuy (dat_tour_id, so_tien_du_kien, ly_do_huy, trang_thai) VALUES (?, ?, ?, 'CHO_XU_LY')";
        String sqlUpdateBooking = "UPDATE DatTour SET trang_thai = 'YEU_CAU_HUY' WHERE id = ?";
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            try (PreparedStatement ps1 = conn.prepareStatement(sqlInsertRefund)) {
                ps1.setInt(1, refund.getDatTourId());
                ps1.setBigDecimal(2, refund.getSoTienHoan());
                ps1.setString(3, refund.getLyDo());
                ps1.executeUpdate();
            }
            
            try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdateBooking)) {
                ps2.setInt(1, refund.getDatTourId());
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
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public boolean approveRefund(int refundId, int datTourId, int tourId, int soLuongNguoi, int adminId) {
        String sqlApproveRefund = "UPDATE HoanHuy SET trang_thai = 'DA_DUYET', nguoi_xu_ly_id = ?, ngay_xu_ly = CURRENT_TIMESTAMP WHERE id = ?";
        String sqlUpdateBooking = "UPDATE DatTour SET trang_thai = 'DA_HUY' WHERE id = ?";
        String sqlRestoreTourSlots = "UPDATE Tour SET so_cho_con_lai = so_cho_con_lai + ? WHERE id = ?";
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            try (PreparedStatement ps1 = conn.prepareStatement(sqlApproveRefund)) {
                ps1.setInt(1, adminId);
                ps1.setInt(2, refundId);
                ps1.executeUpdate();
            }
            
            try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdateBooking)) {
                ps2.setInt(1, datTourId);
                ps2.executeUpdate();
            }
            
            try (PreparedStatement ps3 = conn.prepareStatement(sqlRestoreTourSlots)) {
                ps3.setInt(1, soLuongNguoi);
                ps3.setInt(2, tourId);
                ps3.executeUpdate();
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
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public Refund getRefundByBookingId(int bookingId) {
        String sql = "SELECT * FROM HoanHuy WHERE dat_tour_id = ? AND trang_thai = 'CHO_XU_LY'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Refund r = new Refund();
                    r.setId(rs.getInt("id"));
                    r.setDatTourId(rs.getInt("dat_tour_id"));
                    r.setSoTienHoan(rs.getBigDecimal("so_tien_du_kien"));
                    r.setLyDo(rs.getString("ly_do_huy"));
                    r.setNgayYeuCau(rs.getTimestamp("ngay_yeu_cau"));
                    r.setTrangThaiHoan(rs.getString("trang_thai"));
                    return r;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Refund> getAllRefunds() {
        List<Refund> refunds = new ArrayList<>();
        String sql = "SELECT * FROM HoanHuy ORDER BY ngay_yeu_cau DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Refund r = new Refund();
                r.setId(rs.getInt("id"));
                r.setDatTourId(rs.getInt("dat_tour_id"));
                r.setSoTienHoan(rs.getBigDecimal("so_tien_du_kien"));
                r.setLyDo(rs.getString("ly_do_huy"));
                r.setNgayYeuCau(rs.getTimestamp("ngay_yeu_cau"));
                r.setTrangThaiHoan(rs.getString("trang_thai"));
                r.setNguoiDuyetId(rs.getInt("nguoi_xu_ly_id"));
                refunds.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return refunds;
    }
    
    public List<Refund> searchAdminRefunds(String keyword, String status, String fromDate, String toDate, com.tourbooking.model.User currentUser) {
        List<Refund> refunds = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT h.* FROM HoanHuy h JOIN DatTour d ON h.dat_tour_id = d.id LEFT JOIN Tour t ON d.tour_id = t.id WHERE 1=1");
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
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND d.ma_don_hang LIKE ?");
            params.add("%" + keyword.trim() + "%");
        }
        
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND h.trang_thai = ?");
            params.add(status);
        }
        
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND DATE(h.ngay_yeu_cau) >= ?");
            params.add(fromDate);
        }
        
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND DATE(h.ngay_yeu_cau) <= ?");
            params.add(toDate);
        }
        
        sql.append(" ORDER BY h.ngay_yeu_cau DESC");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Refund r = new Refund();
                    r.setId(rs.getInt("id"));
                    r.setDatTourId(rs.getInt("dat_tour_id"));
                    r.setSoTienHoan(rs.getBigDecimal("so_tien_du_kien"));
                    r.setLyDo(rs.getString("ly_do_huy"));
                    r.setNgayYeuCau(rs.getTimestamp("ngay_yeu_cau"));
                    r.setTrangThaiHoan(rs.getString("trang_thai"));
                    r.setNguoiDuyetId(rs.getInt("nguoi_xu_ly_id"));
                    refunds.add(r);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return refunds;
    }

    public boolean rejectRefund(int refundId, int datTourId, int adminId, String ghiChu) {
        String sqlRejectRefund = "UPDATE HoanHuy SET trang_thai = 'TU_CHOI', nguoi_xu_ly_id = ?, ngay_xu_ly = CURRENT_TIMESTAMP, ghi_chu_xu_ly = ? WHERE id = ?";
        String sqlUpdateBooking = "UPDATE DatTour SET trang_thai = 'DA_XAC_NHAN' WHERE id = ?";
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            try (PreparedStatement ps1 = conn.prepareStatement(sqlRejectRefund)) {
                ps1.setInt(1, adminId);
                ps1.setString(2, ghiChu);
                ps1.setInt(3, refundId);
                ps1.executeUpdate();
            }
            
            try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdateBooking)) {
                ps2.setInt(1, datTourId);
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
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }
}
