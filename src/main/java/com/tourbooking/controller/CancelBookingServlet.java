package com.tourbooking.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.BookingDAO;
import com.tourbooking.dao.RefundDAO;
import com.tourbooking.model.Booking;
import com.tourbooking.model.Refund;
import com.tourbooking.model.User;

@WebServlet("/customer/cancel-booking")
public class CancelBookingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private BookingDAO bookingDAO;
    private RefundDAO refundDAO;

    @Override
    public void init() throws ServletException {
        bookingDAO = new BookingDAO();
        refundDAO = new RefundDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        int bookingId = Integer.parseInt(request.getParameter("bookingId"));
        String lyDo = request.getParameter("lyDo");
        
        User user = (User) request.getSession().getAttribute("user");
        Booking booking = bookingDAO.getBookingById(bookingId, user.getId());
        
        if (booking != null) {
            // FIX: Phân biệt hủy đơn chưa thanh toán và đã thanh toán
            if ("CHO_XAC_NHAN".equals(booking.getTrangThai())) {
                // Đơn chưa thanh toán: hủy trực tiếp + hoàn lại slot tour
                String sqlCancelBooking = "UPDATE DatTour SET trang_thai = 'DA_HUY' WHERE id = ? AND tai_khoan_id = ?";
                String sqlRestoreSlot = "UPDATE Tour SET so_cho_con_lai = so_cho_con_lai + ? WHERE id = ?";
                java.sql.Connection conn = null;
                try {
                    conn = com.tourbooking.util.DBConnection.getConnection();
                    conn.setAutoCommit(false);
                    try (java.sql.PreparedStatement ps1 = conn.prepareStatement(sqlCancelBooking)) {
                        ps1.setInt(1, bookingId);
                        ps1.setInt(2, user.getId());
                        ps1.executeUpdate();
                    }
                    try (java.sql.PreparedStatement ps2 = conn.prepareStatement(sqlRestoreSlot)) {
                        ps2.setInt(1, booking.getSoLuongNguoi());
                        ps2.setInt(2, booking.getTourId());
                        ps2.executeUpdate();
                    }
                    conn.commit();
                    com.tourbooking.dao.AuditLogDAO.logActivity(user.getId(), user.getVaiTro(), "Hủy Tour", "Khách hàng tự hủy tour (chưa thanh toán) ID: " + bookingId, request.getRemoteAddr());
                    response.sendRedirect(request.getContextPath() + "/customer/my-bookings?msg=cancelled");
                    return;
                } catch (java.sql.SQLException e) {
                    if (conn != null) try { conn.rollback(); } catch (java.sql.SQLException ex) {}
                    e.printStackTrace();
                } finally {
                    if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (java.sql.SQLException e) {}
                }
            } else if ("DA_XAC_NHAN".equals(booking.getTrangThai())) {
                // Đơn đã thanh toán: tạo yêu cầu hoàn tiền theo chính sách
                com.tourbooking.dao.TourDAO tourDAO = new com.tourbooking.dao.TourDAO();
                com.tourbooking.model.Tour tour = tourDAO.getTourById(booking.getTourId());
                
                int daysBefore = 0;
                if (tour != null && tour.getNgayKhoiHanh() != null) {
                    long diff = tour.getNgayKhoiHanh().getTime() - System.currentTimeMillis();
                    daysBefore = (int) (diff / (1000 * 60 * 60 * 24));
                    if (daysBefore < 0) daysBefore = 0;
                }
                
                com.tourbooking.dao.RefundPolicyDAO policyDAO = new com.tourbooking.dao.RefundPolicyDAO();
                com.tourbooking.model.RefundPolicy policy = policyDAO.getApplicablePolicy(daysBefore);
                
                int percent = 0;
                if (policy != null) {
                    percent = policy.getPhanTramHoanTien();
                }
                
                java.math.BigDecimal refundAmount = booking.getTongTien().multiply(new java.math.BigDecimal(percent)).divide(new java.math.BigDecimal(100));
                
                Refund refund = new Refund();
                refund.setDatTourId(bookingId);
                refund.setLyDo(lyDo != null && !lyDo.trim().isEmpty() ? lyDo.trim() : "Khách hàng yêu cầu hủy");
                refund.setSoTienHoan(refundAmount);
                
                if (refundDAO.requestRefund(refund)) {
                    // FIX: Cập nhật trạng thái đơn thành YEU_CAU_HUY để giữ chỗ và không nhầm lẫn
                    bookingDAO.updateBookingStatus(bookingId, "YEU_CAU_HUY");
                    
                    com.tourbooking.dao.AuditLogDAO.logActivity(user.getId(), user.getVaiTro(), "Yêu Cầu Hoàn Tiền", "Khách hàng yêu cầu hủy và hoàn tiền tour ID: " + bookingId, request.getRemoteAddr());
                    response.sendRedirect(request.getContextPath() + "/customer/my-bookings?msg=cancel_requested");
                    return;
                }
            }
        }
        response.sendRedirect(request.getContextPath() + "/customer/my-bookings?msg=error");
    }
}
