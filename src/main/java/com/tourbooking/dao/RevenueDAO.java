package com.tourbooking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.tourbooking.model.RevenueDTO;
import com.tourbooking.util.DBConnection;

public class RevenueDAO {

    public List<RevenueDTO> getRevenueByMonth(String year) {
        List<RevenueDTO> list = new ArrayList<>();
        // Tính các đơn đã thu tiền hoặc thành công
        String sql = "SELECT DATE_FORMAT(ngay_dat, '%m/%Y') AS thang, " +
                     "COUNT(id) AS tong_don_hang, " +
                     "SUM(so_luong_nguoi) AS tong_ve, " +
                     "SUM(tong_tien) AS doanh_thu " +
                     "FROM DatTour " +
                     "WHERE trang_thai IN ('DA_XAC_NHAN', 'DA_THANH_TOAN', 'HOAN_THANH') ";
        
        if (year != null && !year.trim().isEmpty()) {
            sql += "AND YEAR(ngay_dat) = ? ";
        }
        
        sql += "GROUP BY thang ORDER BY STR_TO_DATE(CONCAT('01/', thang), '%d/%m/%Y') DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            if (year != null && !year.trim().isEmpty()) {
                ps.setString(1, year);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RevenueDTO r = new RevenueDTO();
                    r.setTimePeriod(rs.getString("thang"));
                    r.setTotalBookings(rs.getInt("tong_don_hang"));
                    r.setTotalTickets(rs.getInt("tong_ve"));
                    // Dùng getBigDecimal để chính xác về tiền tệ
                    r.setTotalRevenue(rs.getBigDecimal("doanh_thu"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<String> getAvailableYears() {
        List<String> years = new ArrayList<>();
        String sql = "SELECT DISTINCT YEAR(ngay_dat) AS nam FROM DatTour WHERE trang_thai IN ('DA_XAC_NHAN', 'DA_THANH_TOAN', 'HOAN_THANH') ORDER BY nam DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                years.add(rs.getString("nam"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return years;
    }
}
