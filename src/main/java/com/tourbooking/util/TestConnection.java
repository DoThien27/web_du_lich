package com.tourbooking.util;

import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("Đang kết nối đến cơ sở dữ liệu MySQL...");
        try (Connection conn = DBConnection.getConnection()) {
            if (conn != null) {
                System.out.println("=========================================");
                System.out.println("KẾT NỐI CƠ SỞ DỮ LIỆU THÀNH CÔNG!");
                System.out.println("Cơ sở dữ liệu đã sẵn sàng để sử dụng.");
                System.out.println("=========================================");
            } else {
                System.out.println("Kết nối thất bại. Vui lòng kiểm tra lại cấu hình trong db.properties");
            }
        } catch (Exception e) {
            System.out.println("Lỗi kết nối MySQL!");
            System.out.println("Vui lòng kiểm tra:");
            System.out.println("1. MySQL server đã chạy chưa?");
            System.out.println("2. Username và password trong db.properties có đúng không?");
            System.out.println("3. Thư viện mysql-connector-java.jar đã được thêm vào Build Path chưa?");
            System.out.println("Chi tiết lỗi:");
            e.printStackTrace();
        }
    }
}
