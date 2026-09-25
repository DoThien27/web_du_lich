package com.tourbooking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.tourbooking.model.Itinerary;
import com.tourbooking.util.DBConnection;

public class ItineraryDAO {

    static {
        // Nâng cột noi_dung lên LONGTEXT để hỗ trợ nội dung dài từ Summernote (ảnh embed)
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("ALTER TABLE Itinerary MODIFY noi_dung LONGTEXT")) {
            ps.executeUpdate();
        } catch (Exception e) {
            // Ignore - column may already be LONGTEXT or other harmless error
        }
    }

    public List<Itinerary> getItinerariesByTourId(int tourId) {
        List<Itinerary> itineraries = new ArrayList<>();
        String sql = "SELECT * FROM Itinerary WHERE tour_id = ? ORDER BY ngay_thu ASC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, tourId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Itinerary itinerary = new Itinerary();
                    itinerary.setId(rs.getInt("id"));
                    itinerary.setTourId(rs.getInt("tour_id"));
                    itinerary.setNgayThu(rs.getInt("ngay_thu"));
                    itinerary.setTieuDe(rs.getString("tieu_de"));
                    itinerary.setNoiDung(rs.getString("noi_dung"));
                    itinerary.setDiaDiem(rs.getString("dia_diem"));
                    itinerary.setThoiGian(rs.getString("thoi_gian"));
                    itinerary.setBuaAn(rs.getString("bua_an"));
                    itinerary.setHinhAnh(rs.getString("hinh_anh"));
                    itineraries.add(itinerary);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return itineraries;
    }

    public Itinerary getItineraryById(int id) {
        String sql = "SELECT * FROM Itinerary WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Itinerary itinerary = new Itinerary();
                    itinerary.setId(rs.getInt("id"));
                    itinerary.setTourId(rs.getInt("tour_id"));
                    itinerary.setNgayThu(rs.getInt("ngay_thu"));
                    itinerary.setTieuDe(rs.getString("tieu_de"));
                    itinerary.setNoiDung(rs.getString("noi_dung"));
                    itinerary.setDiaDiem(rs.getString("dia_diem"));
                    itinerary.setThoiGian(rs.getString("thoi_gian"));
                    itinerary.setBuaAn(rs.getString("bua_an"));
                    itinerary.setHinhAnh(rs.getString("hinh_anh"));
                    return itinerary;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addItinerary(Itinerary itinerary) {
        String sql = "INSERT INTO Itinerary (tour_id, ngay_thu, tieu_de, noi_dung, dia_diem, thoi_gian, bua_an, hinh_anh) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, itinerary.getTourId());
            ps.setInt(2, itinerary.getNgayThu());
            ps.setString(3, itinerary.getTieuDe());
            ps.setString(4, itinerary.getNoiDung());
            ps.setString(5, itinerary.getDiaDiem());
            ps.setString(6, itinerary.getThoiGian());
            ps.setString(7, itinerary.getBuaAn());
            ps.setString(8, itinerary.getHinhAnh());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL ERROR (addItinerary): " + e.getMessage());
        }
        return false;
    }

    public boolean updateItinerary(Itinerary itinerary) {
        String sql = "UPDATE Itinerary SET ngay_thu = ?, tieu_de = ?, noi_dung = ?, dia_diem = ?, thoi_gian = ?, bua_an = ?, hinh_anh = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, itinerary.getNgayThu());
            ps.setString(2, itinerary.getTieuDe());
            ps.setString(3, itinerary.getNoiDung());
            ps.setString(4, itinerary.getDiaDiem());
            ps.setString(5, itinerary.getThoiGian());
            ps.setString(6, itinerary.getBuaAn());
            ps.setString(7, itinerary.getHinhAnh());
            ps.setInt(8, itinerary.getId());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL ERROR (updateItinerary): " + e.getMessage());
        }
        return false;
    }

    public boolean deleteItinerary(int id) {
        String sql = "DELETE FROM Itinerary WHERE id = ?";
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
