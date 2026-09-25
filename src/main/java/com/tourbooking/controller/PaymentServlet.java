package com.tourbooking.controller;

import java.io.IOException;
import java.math.BigDecimal;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.BookingDAO;
import com.tourbooking.dao.PaymentDAO;
import com.tourbooking.model.Booking;
import com.tourbooking.model.Payment;
import com.tourbooking.model.User;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.Part;

@WebServlet("/customer/payment")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2, // 2MB
    maxFileSize = 1024 * 1024 * 50,      // 50MB
    maxRequestSize = 1024 * 1024 * 100   // 100MB
)
public class PaymentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private BookingDAO bookingDAO;
    private PaymentDAO paymentDAO;

    @Override
    public void init() throws ServletException {
        bookingDAO = new BookingDAO();
        paymentDAO = new PaymentDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String bookingIdParam = request.getParameter("bookingId");
        if (bookingIdParam == null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        
        int bookingId = Integer.parseInt(bookingIdParam);
        User user = (User) request.getSession().getAttribute("user");
        
        Booking booking = bookingDAO.getBookingById(bookingId, user.getId());
        
        if (booking == null || !"CHO_XAC_NHAN".equals(booking.getTrangThai())) {
            response.sendRedirect(request.getContextPath() + "/customer/my-bookings");
            return;
        }
        
        request.setAttribute("booking", booking);
        request.getRequestDispatcher("/customer/payment.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        
        int bookingId = Integer.parseInt(request.getParameter("bookingId"));
        String phuongThuc = request.getParameter("phuongThuc");
        BigDecimal soTien = new BigDecimal(request.getParameter("soTien"));
        
        User user = (User) request.getSession().getAttribute("user");
        Booking booking = bookingDAO.getBookingById(bookingId, user.getId());
        
        if (booking != null && "CHO_XAC_NHAN".equals(booking.getTrangThai())) {
            Payment payment = new Payment();
            payment.setDatTourId(bookingId);
            payment.setPhuongThuc(phuongThuc);
            payment.setSoTien(soTien);
            payment.setNganHangThanhToan("");
            payment.setAnhChuyenKhoan("");

            if (paymentDAO.processPayment(payment)) {
                response.sendRedirect(request.getContextPath() + "/customer/my-bookings?msg=payment_success");
                return;
            }
        }
        
        response.sendRedirect(request.getContextPath() + "/customer/my-bookings?msg=payment_failed");
    }
}
