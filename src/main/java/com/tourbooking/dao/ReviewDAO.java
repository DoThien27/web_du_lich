package com.tourbooking.dao;

import java.sql.*;
import java.util.*;

import com.tourbooking.model.Review;
import com.tourbooking.util.DBConnection;

public class ReviewDAO {

    private Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setTourId(rs.getInt("tour_id"));
        r.setTaiKhoanId(rs.getInt("tai_khoan_id"));
        r.setTrangThai(rs.getString("trang_thai"));
        r.setSoSao(rs.getInt("so_sao"));
        r.setNhanXet(rs.getString("nhan_xet"));
        r.setNgayDanhGia(rs.getTimestamp("ngay_danh_gia"));
        // joined columns
        try { r.setTenNguoiDung(rs.getString("ho_ten")); } catch (SQLException ignored) {}
        return r;
    }

    /** Lấy danh sách đánh giá của 1 tour */
    public List<Review> getReviewsByTour(int tourId) {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT dg.*, tk.ho_ten FROM DanhGia dg " +
                     "JOIN TaiKhoan tk ON tk.id = dg.tai_khoan_id " +
                     "WHERE dg.tour_id = ? AND dg.trang_thai = 'HIEN' ORDER BY dg.ngay_danh_gia DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tourId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Điểm trung bình của 1 tour (0 nếu chưa có đánh giá) */
    public double getAverageRating(int tourId) {
        String sql = "SELECT AVG(so_sao) AS avg_sao FROM DanhGia WHERE tour_id = ? AND trang_thai = 'HIEN'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tourId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("avg_sao");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /** Số lượt đánh giá của 1 tour */
    public int getReviewCount(int tourId) {
        String sql = "SELECT COUNT(*) FROM DanhGia WHERE tour_id = ? AND trang_thai = 'HIEN'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tourId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /** Lấy review của user cho tour (phục vụ edit) */
    public Review getReviewByUser(int tourId, int taiKhoanId) {
        String sql = "SELECT dg.*, tk.ho_ten FROM DanhGia dg " +
                     "JOIN TaiKhoan tk ON tk.id = dg.tai_khoan_id " +
                     "WHERE dg.tour_id = ? AND dg.tai_khoan_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tourId);
            ps.setInt(2, taiKhoanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /** Thêm hoặc cập nhật đánh giá (UPSERT) */
    public boolean addOrUpdateReview(Review review) {
        // FIX: Thêm trang_thai = 'HIEN' vào INSERT để đánh giá hiển thị ngay
        String sql = "INSERT INTO DanhGia (tour_id, tai_khoan_id, dat_tour_id, so_sao, nhan_xet, trang_thai) VALUES (?, ?, ?, ?, ?, 'HIEN') " +
                     "ON DUPLICATE KEY UPDATE so_sao = VALUES(so_sao), nhan_xet = VALUES(nhan_xet), trang_thai = 'HIEN', ngay_danh_gia = CURRENT_TIMESTAMP";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, review.getTourId());
            ps.setInt(2, review.getTaiKhoanId());
            ps.setInt(3, review.getDatTourId() > 0 ? review.getDatTourId() : 0);
            ps.setInt(4, review.getSoSao());
            ps.setString(5, review.getNhanXet());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Map tourId -> avgRating cho một danh sách tour (dùng cho home/tours list) */
    public Map<Integer, Double> getAverageRatingsForTours(List<Integer> tourIds) {
        Map<Integer, Double> map = new HashMap<>();
        if (tourIds == null || tourIds.isEmpty()) return map;
        String placeholders = String.join(",", Collections.nCopies(tourIds.size(), "?"));
        String sql = "SELECT tour_id, AVG(so_sao) AS avg FROM DanhGia WHERE tour_id IN (" + placeholders + ") AND trang_thai = 'HIEN' GROUP BY tour_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < tourIds.size(); i++) ps.setInt(i + 1, tourIds.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getInt("tour_id"), rs.getDouble("avg"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    /** Map tourId -> reviewCount cho một danh sách tour */
    public Map<Integer, Integer> getReviewCountsForTours(List<Integer> tourIds) {
        Map<Integer, Integer> map = new HashMap<>();
        if (tourIds == null || tourIds.isEmpty()) return map;
        String placeholders = String.join(",", Collections.nCopies(tourIds.size(), "?"));
        String sql = "SELECT tour_id, COUNT(*) AS count FROM DanhGia WHERE tour_id IN (" + placeholders + ") AND trang_thai = 'HIEN' GROUP BY tour_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < tourIds.size(); i++) ps.setInt(i + 1, tourIds.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getInt("tour_id"), rs.getInt("count"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    /** Lấy toàn bộ danh sách đánh giá (cho Admin) */
    public List<Review> getAllReviews() {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT dg.*, tk.ho_ten, t.ten_tour FROM DanhGia dg " +
                     "JOIN TaiKhoan tk ON tk.id = dg.tai_khoan_id " +
                     "JOIN Tour t ON t.id = dg.tour_id " +
                     "ORDER BY dg.ngay_danh_gia DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Review r = mapRow(rs);
                try { r.setTenTour(rs.getString("ten_tour")); } catch (SQLException ignored) {}
                list.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    public List<Review> searchAdminReviews(String ratingStr) {
        List<Review> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT dg.*, tk.ho_ten, t.ten_tour FROM DanhGia dg " +
                     "JOIN TaiKhoan tk ON tk.id = dg.tai_khoan_id " +
                     "JOIN Tour t ON t.id = dg.tour_id WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (ratingStr != null && !ratingStr.trim().isEmpty()) {
            sql.append(" AND dg.so_sao = ?");
            params.add(Integer.parseInt(ratingStr));
        }
        
        sql.append(" ORDER BY dg.ngay_danh_gia DESC");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
             
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review r = mapRow(rs);
                    try { r.setTenTour(rs.getString("ten_tour")); } catch (SQLException ignored) {}
                    list.add(r);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Toggle trạng thái Ẩn/Hiện */
    public boolean toggleReviewStatus(int id) {
        String sql = "UPDATE DanhGia SET trang_thai = IF(trang_thai = 'HIEN', 'AN', 'HIEN') WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Xóa đánh giá */
    public boolean deleteReview(int id) {
        String sql = "DELETE FROM DanhGia WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}
