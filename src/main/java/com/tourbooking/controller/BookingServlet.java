package com.tourbooking.controller;

import java.io.IOException;
import java.math.BigDecimal;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.BookingDAO;
import com.tourbooking.dao.TourDAO;
import com.tourbooking.model.Booking;
import com.tourbooking.model.Tour;
import com.tourbooking.model.User;

@WebServlet("/customer/booking")
public class BookingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private TourDAO tourDAO;
    private BookingDAO bookingDAO;

    @Override
    public void init() throws ServletException {
        tourDAO = new TourDAO();
        bookingDAO = new BookingDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = (User) request.getSession().getAttribute("user");
        int tourId = Integer.parseInt(request.getParameter("tourId"));
        
        int slNguoiLon = 1;
        try { slNguoiLon = Integer.parseInt(request.getParameter("slNguoiLon")); } catch (Exception e) {}
        int slTreEm = 0;
        try { slTreEm = Integer.parseInt(request.getParameter("slTreEm")); } catch (Exception e) {}
        int slEmBe = 0;
        try { slEmBe = Integer.parseInt(request.getParameter("slEmBe")); } catch (Exception e) {}
        
        int soLuong = slNguoiLon + slTreEm + slEmBe;
        if (soLuong <= 0) {
            response.sendRedirect(request.getContextPath() + "/tours/" + tourId + "?error=invalid_quantity");
            return;
        }
        
        Tour tour = tourDAO.getTourById(tourId);
        if (tour == null || !"MO_BAN".equals(tour.getTrangThai())) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        
        Booking booking = new Booking();
        booking.setTaiKhoanId(user.getId());
        booking.setTourId(tourId);
        booking.setSoLuongNguoi(soLuong);
        booking.setSlNguoiLon(slNguoiLon);
        booking.setSlTreEm(slTreEm);
        booking.setSlEmBe(slEmBe);
        booking.setGiaMoiNguoi(tour.getGiaTour());
        booking.setGiaTreEm(tour.getGiaTreEm());
        booking.setGiaEmBe(tour.getGiaEmBe());
        
        String ngayKhoiHanh = request.getParameter("ngayKhoiHanh");
        if (ngayKhoiHanh != null && !ngayKhoiHanh.trim().isEmpty()) {
            booking.setNgayKhoiHanh(ngayKhoiHanh);
        } else if (tour.getNgayKhoiHanh() != null) {
            booking.setNgayKhoiHanh(tour.getNgayKhoiHanh().toString());
        }
        
        String reqHoTen = request.getParameter("hoTen");
        String reqSdt = request.getParameter("soDienThoai");
        String reqEmail = request.getParameter("email");
        
        booking.setHoTenNguoiDat(reqHoTen != null && !reqHoTen.trim().isEmpty() ? reqHoTen : user.getHoTen());
        booking.setSdtNguoiDat(reqSdt != null && !reqSdt.trim().isEmpty() ? reqSdt : user.getSoDienThoai());
        booking.setEmailNguoiDat(reqEmail != null && !reqEmail.trim().isEmpty() ? reqEmail : user.getEmail());
        booking.setYeuCauDacBiet(request.getParameter("yeuCauDacBiet"));
        
        // Dùng giá đã giảm nếu có, không thì dùng giá gốc
        BigDecimal giaNguoiLon = (tour.getGiaGiam() != null && tour.getGiaGiam().compareTo(BigDecimal.ZERO) > 0)
                ? tour.getGiaGiam() : (tour.getGiaTour() != null ? tour.getGiaTour() : BigDecimal.ZERO);
        BigDecimal giaTreEm = tour.getGiaTreEm() != null ? tour.getGiaTreEm() : BigDecimal.ZERO;
        BigDecimal giaEmBe = tour.getGiaEmBe() != null ? tour.getGiaEmBe() : BigDecimal.ZERO;
        
        BigDecimal tongTien = giaNguoiLon.multiply(new BigDecimal(slNguoiLon))
                              .add(giaTreEm.multiply(new BigDecimal(slTreEm)))
                              .add(giaEmBe.multiply(new BigDecimal(slEmBe)));
        
        // --- Xử lý Giảm Giá Nhóm ---
        BigDecimal giamGiaNhom = BigDecimal.ZERO;
        if (soLuong >= 20) {
            giamGiaNhom = tongTien.multiply(new BigDecimal("0.20"));
        } else if (soLuong >= 10) {
            giamGiaNhom = tongTien.multiply(new BigDecimal("0.10"));
        }
        tongTien = tongTien.subtract(giamGiaNhom);
        
        // --- Xử lý Giảm Giá Hạng Thành Viên ---
        BigDecimal giamGiaHang = BigDecimal.ZERO;
        if (user != null && user.getHangThanhVien() != null && !"NONE".equals(user.getHangThanhVien())) {
            com.tourbooking.dao.KhuyenMaiDAO kmDAO = new com.tourbooking.dao.KhuyenMaiDAO();
            com.tourbooking.model.KhuyenMai tierPromo = kmDAO.getBestPromoForMember(user.getHangThanhVien());
            if (tierPromo != null) {
                giamGiaHang = tierPromo.tinhGiamGia(tongTien);
            }
        }
        tongTien = tongTien.subtract(giamGiaHang);
        
        // --- Xử lý Khuyến Mãi ---
        String maKhuyenMai = request.getParameter("maKhuyenMai");
        BigDecimal giamGiaKM = BigDecimal.ZERO;
        
        if (maKhuyenMai != null && !maKhuyenMai.trim().isEmpty()) {
            maKhuyenMai = maKhuyenMai.trim().toUpperCase();
            com.tourbooking.dao.KhuyenMaiDAO kmDAO = new com.tourbooking.dao.KhuyenMaiDAO();
            com.tourbooking.model.KhuyenMai km = kmDAO.validateCode(maKhuyenMai, user.getHangThanhVien());
            
            if (km != null) {
                giamGiaKM = km.tinhGiamGia(tongTien);
                booking.setMaKhuyenMai(maKhuyenMai);
            }
        }
        
        BigDecimal tongGiamGia = giamGiaNhom.add(giamGiaHang).add(giamGiaKM);
        booking.setGiamGia(tongGiamGia);
        booking.setTongTien(tongTien.subtract(giamGiaKM).max(BigDecimal.ZERO));
        
        // Gọi DAO để tạo đơn (đã bao gồm lock row bằng Transaction)
        String result = bookingDAO.createBooking(booking);
        
        if ("SUCCESS".equals(result)) {
            // Chuyển sang trang thanh toán
            response.sendRedirect(request.getContextPath() + "/customer/payment?bookingId=" + booking.getId());
        } else {
            // Quay lại trang chi tiết và báo lỗi bằng redirect để load lại dữ liệu
            response.sendRedirect(request.getContextPath() + "/tour-detail?id=" + tourId + "&error=" + java.net.URLEncoder.encode(result, "UTF-8"));
        }
    }
}
