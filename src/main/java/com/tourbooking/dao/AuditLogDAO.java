package com.tourbooking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.tourbooking.model.AuditLog;
import com.tourbooking.util.DBConnection;

public class AuditLogDAO {

    public static void logActivity(int taiKhoanId, String vaiTro, String hanhDong, String noiDungChiTiet, String diaChiIp) {
        String sql = "INSERT INTO AuditLog (tai_khoan_id, vai_tro, hanh_dong, noi_dung_chi_tiet, dia_chi_ip) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, taiKhoanId);
            ps.setString(2, vaiTro);
            ps.setString(3, hanhDong);
            ps.setString(4, noiDungChiTiet);
            ps.setString(5, diaChiIp);
            
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public java.util.List<AuditLog> getAllLogs() {
        java.util.List<AuditLog> logs = new java.util.ArrayList<>();
        String sql = "SELECT * FROM AuditLog ORDER BY thoi_gian DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                AuditLog log = new AuditLog();
                log.setId(rs.getInt("id"));
                log.setTaiKhoanId(rs.getInt("tai_khoan_id"));
                log.setVaiTro(rs.getString("vai_tro"));
                log.setHanhDong(rs.getString("hanh_dong"));
                log.setNoiDungChiTiet(rs.getString("noi_dung_chi_tiet"));
                log.setDiaChiIp(rs.getString("dia_chi_ip"));
                log.setThoiGian(rs.getTimestamp("thoi_gian"));
                logs.add(log);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    public java.util.List<AuditLog> getLogsByPage(int offset, int limit) {
        java.util.List<AuditLog> logs = new java.util.ArrayList<>();
        String sql = "SELECT * FROM AuditLog ORDER BY thoi_gian DESC LIMIT ?, ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, offset);
            ps.setInt(2, limit);
            
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AuditLog log = new AuditLog();
                    log.setId(rs.getInt("id"));
                    log.setTaiKhoanId(rs.getInt("tai_khoan_id"));
                    log.setVaiTro(rs.getString("vai_tro"));
                    log.setHanhDong(rs.getString("hanh_dong"));
                    log.setNoiDungChiTiet(rs.getString("noi_dung_chi_tiet"));
                    log.setDiaChiIp(rs.getString("dia_chi_ip"));
                    log.setThoiGian(rs.getTimestamp("thoi_gian"));
                    logs.add(log);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    public int getTotalLogsCount() {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM AuditLog";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    public java.util.List<AuditLog> searchAdminLogs(String keyword, String role, String fromDate, String toDate, int offset, int limit) {
        java.util.List<AuditLog> logs = new java.util.ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM AuditLog WHERE 1=1");
        java.util.List<Object> params = new java.util.ArrayList<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (hanh_dong LIKE ? OR noi_dung_chi_tiet LIKE ?)");
            String searchPattern = "%" + keyword.trim() + "%";
            params.add(searchPattern);
            params.add(searchPattern);
        }
        
        if (role != null && !role.trim().isEmpty()) {
            sql.append(" AND vai_tro = ?");
            params.add(role);
        }
        
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND DATE(thoi_gian) >= ?");
            params.add(fromDate);
        }
        
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND DATE(thoi_gian) <= ?");
            params.add(toDate);
        }
        
        sql.append(" ORDER BY thoi_gian DESC LIMIT ?, ?");
        params.add(offset);
        params.add(limit);
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AuditLog log = new AuditLog();
                    log.setId(rs.getInt("id"));
                    log.setTaiKhoanId(rs.getInt("tai_khoan_id"));
                    log.setVaiTro(rs.getString("vai_tro"));
                    log.setHanhDong(rs.getString("hanh_dong"));
                    log.setNoiDungChiTiet(rs.getString("noi_dung_chi_tiet"));
                    log.setDiaChiIp(rs.getString("dia_chi_ip"));
                    log.setThoiGian(rs.getTimestamp("thoi_gian"));
                    logs.add(log);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    public int getSearchLogsCount(String keyword, String role, String fromDate, String toDate) {
        int count = 0;
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM AuditLog WHERE 1=1");
        java.util.List<Object> params = new java.util.ArrayList<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (hanh_dong LIKE ? OR noi_dung_chi_tiet LIKE ?)");
            String searchPattern = "%" + keyword.trim() + "%";
            params.add(searchPattern);
            params.add(searchPattern);
        }
        
        if (role != null && !role.trim().isEmpty()) {
            sql.append(" AND vai_tro = ?");
            params.add(role);
        }
        
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND DATE(thoi_gian) >= ?");
            params.add(fromDate);
        }
        
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND DATE(thoi_gian) <= ?");
            params.add(toDate);
        }
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }
}
