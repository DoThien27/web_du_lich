package com.tourbooking.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

import com.tourbooking.model.KhuyenMai;
import com.tourbooking.util.DBConnection;

public class KhuyenMaiDAO {

    private KhuyenMai mapRow(ResultSet rs) throws SQLException {
        KhuyenMai km = new KhuyenMai();
        km.setId(rs.getInt("id"));
        km.setMaKm(rs.getString("ma_km"));
        km.setTenKm(rs.getString("ten_km"));
        km.setMoTa(rs.getString("mo_ta"));
        km.setLoaiGiam(rs.getString("loai_giam"));
        km.setGiaTri(rs.getBigDecimal("gia_tri"));
        km.setGiaTriGiamToiDa(rs.getBigDecimal("gia_tri_giam_toi_da"));
        km.setSoLanSuDungToiDa(rs.getInt("so_lan_su_dung_toi_da"));
        km.setSoLanDaDung(rs.getInt("so_lan_da_dung"));
        km.setNgayBatDau(rs.getDate("ngay_bat_dau"));
        km.setNgayKetThuc(rs.getDate("ngay_ket_thuc"));
        km.setHangApDung(rs.getString("hang_ap_dung"));
        km.setTrangThai(rs.getString("trang_thai"));
        km.setNgayTao(rs.getTimestamp("ngay_tao"));
        return km;
    }

    /** Lấy tất cả mã khuyến mãi (cho admin) */
    public List<KhuyenMai> getAll() {
        List<KhuyenMai> list = new ArrayList<>();
        String sql = "SELECT * FROM KhuyenMai ORDER BY ngay_tao DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    public List<KhuyenMai> searchAdminKhuyenMai(String keyword, String status) {
        List<KhuyenMai> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM KhuyenMai WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (ma_km LIKE ? OR ten_km LIKE ?)");
            String searchPattern = "%" + keyword.trim() + "%";
            params.add(searchPattern);
            params.add(searchPattern);
        }
        
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND trang_thai = ?");
            params.add(status);
        }
        
        sql.append(" ORDER BY ngay_tao DESC");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Lấy mã KM theo ID */
    public KhuyenMai getById(int id) {
        String sql = "SELECT * FROM KhuyenMai WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /** Validate + trả về mã KM nếu hợp lệ, null nếu không */
    public KhuyenMai validateCode(String maKm, String hangKhachHang) {
        String sql = "SELECT * FROM KhuyenMai WHERE ma_km = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKm);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    KhuyenMai km = mapRow(rs);
                    if (km.isValid(hangKhachHang)) return km;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /** Tăng số lần đã dùng sau khi áp dụng thành công */
    public void incrementUsage(String maKm) {
        String sql = "UPDATE KhuyenMai SET so_lan_da_dung = so_lan_da_dung + 1 WHERE ma_km = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKm);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public KhuyenMai getBestPromoForMember(String hangThanhVien) {
        if (hangThanhVien == null || "NONE".equals(hangThanhVien)) return null;
        String sql = "SELECT * FROM KhuyenMai WHERE hang_ap_dung = ? AND trang_thai = 'HOAT_DONG' " +
                     "AND ngay_bat_dau <= CURDATE() AND ngay_ket_thuc >= CURDATE() " +
                     "AND (so_lan_su_dung_toi_da = 0 OR so_lan_da_dung < so_lan_su_dung_toi_da) " +
                     "ORDER BY gia_tri DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hangThanhVien);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /** Tính giảm giá tự động theo hạng thành viên */
    public BigDecimal getAutoDiscount(String hangThanhVien, BigDecimal giaTour) {
        KhuyenMai km = getBestPromoForMember(hangThanhVien);
        if (km != null) return km.tinhGiamGia(giaTour);
        return BigDecimal.ZERO;
    }

    /** Thêm mã KM mới */
    public boolean insert(KhuyenMai km) {
        String sql = "INSERT INTO KhuyenMai (ma_km, ten_km, mo_ta, loai_giam, gia_tri, gia_tri_giam_toi_da, so_lan_su_dung_toi_da, ngay_bat_dau, ngay_ket_thuc, hang_ap_dung, trang_thai) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, km.getMaKm());
            ps.setString(2, km.getTenKm());
            ps.setString(3, km.getMoTa());
            ps.setString(4, km.getLoaiGiam());
            ps.setBigDecimal(5, km.getGiaTri());
            if (km.getGiaTriGiamToiDa() != null) {
                ps.setBigDecimal(6, km.getGiaTriGiamToiDa());
            } else {
                ps.setNull(6, java.sql.Types.DECIMAL);
            }
            ps.setInt(7, km.getSoLanSuDungToiDa());
            ps.setDate(8, km.getNgayBatDau());
            ps.setDate(9, km.getNgayKetThuc());
            ps.setString(10, km.getHangApDung());
            ps.setString(11, km.getTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Cập nhật mã KM */
    public boolean update(KhuyenMai km) {
        String sql = "UPDATE KhuyenMai SET ten_km=?, mo_ta=?, loai_giam=?, gia_tri=?, gia_tri_giam_toi_da=?, so_lan_su_dung_toi_da=?, ngay_bat_dau=?, ngay_ket_thuc=?, hang_ap_dung=?, trang_thai=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, km.getTenKm());
            ps.setString(2, km.getMoTa());
            ps.setString(3, km.getLoaiGiam());
            ps.setBigDecimal(4, km.getGiaTri());
            if (km.getGiaTriGiamToiDa() != null) {
                ps.setBigDecimal(5, km.getGiaTriGiamToiDa());
            } else {
                ps.setNull(5, java.sql.Types.DECIMAL);
            }
            ps.setInt(6, km.getSoLanSuDungToiDa());
            ps.setDate(7, km.getNgayBatDau());
            ps.setDate(8, km.getNgayKetThuc());
            ps.setString(9, km.getHangApDung());
            ps.setString(10, km.getTrangThai());
            ps.setInt(11, km.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Xóa mã KM */
    public boolean delete(int id) {
        String sql = "DELETE FROM KhuyenMai WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Bật/Tắt mã KM */
    public boolean toggleStatus(int id) {
        String sql = "UPDATE KhuyenMai SET trang_thai = IF(trang_thai='HOAT_DONG','TAT','HOAT_DONG') WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}
