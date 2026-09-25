package com.tourbooking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.tourbooking.model.RefundPolicy;
import com.tourbooking.util.DBConnection;

public class RefundPolicyDAO {

    public List<RefundPolicy> getAllPolicies() {
        List<RefundPolicy> policies = new ArrayList<>();
        String sql = "SELECT * FROM RefundPolicy ORDER BY so_ngay_truoc_khoi_hanh DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                RefundPolicy p = new RefundPolicy();
                p.setId(rs.getInt("id"));
                p.setSoNgayTruocKhoiHanh(rs.getInt("so_ngay_truoc_khoi_hanh"));
                p.setPhanTramHoanTien(rs.getInt("phan_tram_hoan_tien"));
                p.setMoTa(rs.getString("mo_ta"));
                policies.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return policies;
    }

    public RefundPolicy getPolicyById(int id) {
        String sql = "SELECT * FROM RefundPolicy WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RefundPolicy p = new RefundPolicy();
                    p.setId(rs.getInt("id"));
                    p.setSoNgayTruocKhoiHanh(rs.getInt("so_ngay_truoc_khoi_hanh"));
                    p.setPhanTramHoanTien(rs.getInt("phan_tram_hoan_tien"));
                    p.setMoTa(rs.getString("mo_ta"));
                    return p;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public RefundPolicy getApplicablePolicy(int daysBeforeDeparture) {
        // Find the policy where so_ngay_truoc_khoi_hanh <= daysBeforeDeparture 
        // We order by so_ngay_truoc_khoi_hanh DESC and take the first one.
        // Example: If policies are 15 (100%), 7 (70%), 3 (50%), 0 (0%).
        // if days = 10 -> returns 7 (70%)
        String sql = "SELECT * FROM RefundPolicy WHERE so_ngay_truoc_khoi_hanh <= ? ORDER BY so_ngay_truoc_khoi_hanh DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, daysBeforeDeparture);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RefundPolicy p = new RefundPolicy();
                    p.setId(rs.getInt("id"));
                    p.setSoNgayTruocKhoiHanh(rs.getInt("so_ngay_truoc_khoi_hanh"));
                    p.setPhanTramHoanTien(rs.getInt("phan_tram_hoan_tien"));
                    p.setMoTa(rs.getString("mo_ta"));
                    return p;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addPolicy(RefundPolicy p) {
        String sql = "INSERT INTO RefundPolicy (so_ngay_truoc_khoi_hanh, phan_tram_hoan_tien, mo_ta) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, p.getSoNgayTruocKhoiHanh());
            ps.setInt(2, p.getPhanTramHoanTien());
            ps.setString(3, p.getMoTa());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updatePolicy(RefundPolicy p) {
        String sql = "UPDATE RefundPolicy SET so_ngay_truoc_khoi_hanh = ?, phan_tram_hoan_tien = ?, mo_ta = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, p.getSoNgayTruocKhoiHanh());
            ps.setInt(2, p.getPhanTramHoanTien());
            ps.setString(3, p.getMoTa());
            ps.setInt(4, p.getId());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deletePolicy(int id) {
        String sql = "DELETE FROM RefundPolicy WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
