package com.tourbooking.controller;

import java.io.IOException;
import java.math.BigDecimal;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.tourbooking.dao.KhuyenMaiDAO;
import com.tourbooking.model.KhuyenMai;
import com.tourbooking.model.User;

@WebServlet("/validate-promo")
public class ValidatePromoServlet extends HttpServlet {

    private KhuyenMaiDAO dao = new KhuyenMaiDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");

        String maKm = request.getParameter("code");
        String giaStr = request.getParameter("price");
        System.out.println("ValidatePromoServlet: Received code=" + maKm + ", price=" + giaStr);

        if (maKm == null || giaStr == null) {
            System.out.println("ValidatePromoServlet: Missing info");
            response.getWriter().write("{\"valid\":false,\"message\":\"Thiếu thông tin\"}");
            return;
        }

        HttpSession session = request.getSession(false);
        String hang = "NONE";
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            hang = user.getHangThanhVien();
        }

        try {
            BigDecimal giaTour = new BigDecimal(giaStr);
            KhuyenMai km = dao.validateCode(maKm.trim().toUpperCase(), hang);
            if (km != null) {
                BigDecimal giamGia = km.tinhGiamGia(giaTour);
                BigDecimal giaFinal = giaTour.subtract(giamGia);
                System.out.println("ValidatePromoServlet: Valid code! Discount=" + giamGia);
                response.getWriter().write(String.format(
                    "{\"valid\":true,\"tenKm\":\"%s\",\"loaiGiam\":\"%s\",\"giaTri\":%s,\"giamGia\":%s,\"giaFinal\":%s}",
                    km.getTenKm().replace("\"", "\\\""),
                    km.getLoaiGiam(),
                    km.getGiaTri().toPlainString(),
                    giamGia.toPlainString(),
                    giaFinal.toPlainString()
                ));
            } else {
                System.out.println("ValidatePromoServlet: Invalid code or tier");
                response.getWriter().write("{\"valid\":false,\"message\":\"Mã không hợp lệ hoặc không áp dụng cho hạng thành viên của bạn\"}");
            }
        } catch (NumberFormatException e) {
            System.out.println("ValidatePromoServlet: Invalid price format");
            response.getWriter().write("{\"valid\":false,\"message\":\"Giá tour không hợp lệ\"}");
        }
    }
}
