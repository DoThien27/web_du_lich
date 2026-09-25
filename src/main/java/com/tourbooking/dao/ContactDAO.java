package com.tourbooking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.tourbooking.model.Contact;
import com.tourbooking.util.DBConnection;

public class ContactDAO {

    public ContactDAO() {
        // Auto-create table if it doesn't exist
        String sql = "CREATE TABLE IF NOT EXISTS LienHe (" +
            "id INT AUTO_INCREMENT PRIMARY KEY," +
            "tai_khoan_id INT," +
            "ho_ten VARCHAR(100) NOT NULL," +
            "email VARCHAR(100) NOT NULL," +
            "tieu_de VARCHAR(255) NOT NULL," +
            "noi_dung TEXT NOT NULL," +
            "phan_hoi_cua_admin TEXT," +
            "trang_thai ENUM('CHO_PHAN_HOI', 'DA_PHAN_HOI') DEFAULT 'CHO_PHAN_HOI'," +
            "ngay_gui TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            "ngay_phan_hoi TIMESTAMP NULL," +
            "nguoi_phan_hoi_id INT," +
            "FOREIGN KEY (tai_khoan_id) REFERENCES TaiKhoan(id)," +
            "FOREIGN KEY (nguoi_phan_hoi_id) REFERENCES TaiKhoan(id)" +
        ")";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean addContact(Contact contact) {
        String sql = "INSERT INTO LienHe (tai_khoan_id, ho_ten, email, tieu_de, noi_dung, trang_thai) VALUES (?, ?, ?, ?, ?, 'CHO_PHAN_HOI')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            if (contact.getTaiKhoanId() != null) {
                ps.setInt(1, contact.getTaiKhoanId());
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            ps.setString(2, contact.getHoTen());
            ps.setString(3, contact.getEmail());
            ps.setString(4, contact.getTieuDe());
            ps.setString(5, contact.getNoiDung());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Contact> getAllContacts() {
        List<Contact> list = new ArrayList<>();
        String sql = "SELECT * FROM LienHe ORDER BY ngay_gui DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                list.add(extractContactFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<Contact> searchAdminContacts(String keyword, String status) {
        List<Contact> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM LienHe WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (ho_ten LIKE ? OR email LIKE ?)");
            String searchPattern = "%" + keyword.trim() + "%";
            params.add(searchPattern);
            params.add(searchPattern);
        }
        
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND trang_thai = ?");
            params.add(status);
        }
        
        sql.append(" ORDER BY ngay_gui DESC");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractContactFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Contact> getContactsByUserId(int userId) {
        List<Contact> list = new ArrayList<>();
        String sql = "SELECT * FROM LienHe WHERE tai_khoan_id = ? ORDER BY ngay_gui DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractContactFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Contact getContactById(int id) {
        String sql = "SELECT * FROM LienHe WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractContactFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean replyContact(int contactId, String replyMessage, int adminId) {
        String sql = "UPDATE LienHe SET phan_hoi_cua_admin = ?, trang_thai = 'DA_PHAN_HOI', ngay_phan_hoi = CURRENT_TIMESTAMP, nguoi_phan_hoi_id = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, replyMessage);
            ps.setInt(2, adminId);
            ps.setInt(3, contactId);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Contact extractContactFromResultSet(ResultSet rs) throws SQLException {
        Contact c = new Contact();
        c.setId(rs.getInt("id"));
        c.setTaiKhoanId(rs.getObject("tai_khoan_id") != null ? rs.getInt("tai_khoan_id") : null);
        c.setHoTen(rs.getString("ho_ten"));
        c.setEmail(rs.getString("email"));
        c.setTieuDe(rs.getString("tieu_de"));
        c.setNoiDung(rs.getString("noi_dung"));
        c.setPhanHoiCuaAdmin(rs.getString("phan_hoi_cua_admin"));
        c.setTrangThai(rs.getString("trang_thai"));
        c.setNgayGui(rs.getTimestamp("ngay_gui"));
        c.setNgayPhanHoi(rs.getTimestamp("ngay_phan_hoi"));
        c.setNguoiPhanHoiId(rs.getObject("nguoi_phan_hoi_id") != null ? rs.getInt("nguoi_phan_hoi_id") : null);
        return c;
    }
}
