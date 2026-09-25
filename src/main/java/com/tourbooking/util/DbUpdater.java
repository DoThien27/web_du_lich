package com.tourbooking.util;

import java.sql.Connection;
import java.sql.Statement;

public class DbUpdater {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS TourSchedule (" +
                               "id INT AUTO_INCREMENT PRIMARY KEY, " +
                               "tour_id INT NOT NULL, " +
                               "ngay_khoi_hanh DATE NOT NULL, " +
                               "so_cho_con_lai INT DEFAULT 0, " +
                               "trang_thai VARCHAR(20) DEFAULT 'MO_BAN', " +
                               "FOREIGN KEY (tour_id) REFERENCES Tour(id))");
                               
            try {
                stmt.executeUpdate("ALTER TABLE DatTour ADD COLUMN ngay_khoi_hanh DATE");
            } catch (Exception e) {
                System.out.println("Column ngay_khoi_hanh may already exist: " + e.getMessage());
            }

            // Insert mock data for Tour ID 1
            stmt.executeUpdate("DELETE FROM TourSchedule WHERE tour_id = 1");
            stmt.executeUpdate("INSERT INTO TourSchedule (tour_id, ngay_khoi_hanh, so_cho_con_lai, trang_thai) VALUES (1, '2026-10-20', 15, 'MO_BAN')");
            stmt.executeUpdate("INSERT INTO TourSchedule (tour_id, ngay_khoi_hanh, so_cho_con_lai, trang_thai) VALUES (1, '2026-10-25', 20, 'MO_BAN')");
            stmt.executeUpdate("INSERT INTO TourSchedule (tour_id, ngay_khoi_hanh, so_cho_con_lai, trang_thai) VALUES (1, '2026-11-05', 30, 'MO_BAN')");
            stmt.executeUpdate("INSERT INTO TourSchedule (tour_id, ngay_khoi_hanh, so_cho_con_lai, trang_thai) VALUES (1, '2026-11-15', 5, 'MO_BAN')");

            // Tour 2
            stmt.executeUpdate("DELETE FROM TourSchedule WHERE tour_id = 2");
            stmt.executeUpdate("INSERT INTO TourSchedule (tour_id, ngay_khoi_hanh, so_cho_con_lai, trang_thai) VALUES (2, '2026-10-15', 10, 'MO_BAN')");
            stmt.executeUpdate("INSERT INTO TourSchedule (tour_id, ngay_khoi_hanh, so_cho_con_lai, trang_thai) VALUES (2, '2026-11-10', 25, 'MO_BAN')");
            
            // Tour 3
            stmt.executeUpdate("DELETE FROM TourSchedule WHERE tour_id = 3");
            stmt.executeUpdate("INSERT INTO TourSchedule (tour_id, ngay_khoi_hanh, so_cho_con_lai, trang_thai) VALUES (3, '2026-10-10', 0, 'DA_DONG')");
            stmt.executeUpdate("INSERT INTO TourSchedule (tour_id, ngay_khoi_hanh, so_cho_con_lai, trang_thai) VALUES (3, '2026-10-30', 25, 'MO_BAN')");

            System.out.println("Cập nhật CSDL thành công!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
