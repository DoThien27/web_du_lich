import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class FixDB {
    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/QuanLyTourDuLich?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8",
                "root",
                ""
            );
            Statement stmt = conn.createStatement();
            
            try {
                stmt.executeUpdate("ALTER TABLE DatTour MODIFY COLUMN trang_thai ENUM('CHO_XAC_NHAN', 'DA_THANH_TOAN', 'DA_XAC_NHAN', 'HOAN_THANH', 'YEU_CAU_HUY', 'DA_HUY', 'CHO_HOAN_TIEN', 'DA_HOAN_TIEN', 'PENDING', 'CONFIRMED', 'CANCEL_REQUESTED', 'CANCELLED', 'REFUNDED') DEFAULT 'CHO_XAC_NHAN'");
                System.out.println("Altered trang_thai ENUM successfully!");
            } catch (Exception e) {
                System.out.println("Error altering table: " + e.getMessage());
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
