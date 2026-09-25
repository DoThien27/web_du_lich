package com.tourbooking.controller.admin;

import java.io.IOException;
import java.util.List;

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

@WebServlet("/admin/bookings")
public class AdminBookingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private BookingDAO bookingDAO;
    private RefundDAO refundDAO;

    @Override
    public void init() throws ServletException {
        bookingDAO = new BookingDAO();
        refundDAO = new RefundDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String tourIdStr = request.getParameter("tourId");
        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");
        String fromDate = request.getParameter("fromDate");
        String toDate = request.getParameter("toDate");
        String promoCode = request.getParameter("promoCode");
        
        User currentUser = (User) request.getSession().getAttribute("user");
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        
        List<Booking> bookings;
        
        if (tourIdStr != null && !tourIdStr.isEmpty()) {
            int tourId = Integer.parseInt(tourIdStr);
            bookings = bookingDAO.getBookingsByTourId(tourId);
            // Quick filter in-memory for tour specific bookings based on user scope
            String role = currentUser.getVaiTro();
            if ("NHAN_VIEN".equals(role)) {
                bookings = bookings.stream().filter(b -> b.getNguoiXuLyId() != null && b.getNguoiXuLyId() == currentUser.getId()).collect(java.util.stream.Collectors.toList());
            } else if ("TRUONG_PHONG".equals(role)) {
                // Approximate: they can only see bookings processed by someone in their department or the tour was created by their department
                // Actually they are just viewing bookings of a specific tour. We trust the Tour access control.
            }
            request.setAttribute("tourId", tourId);
        } else {
            bookings = bookingDAO.searchAdminBookings(keyword, status, fromDate, toDate, promoCode, currentUser);
        }
        
        if ("export".equals(request.getParameter("action"))) {
            exportToExcel(response, bookings);
            return;
        }
        
        // Load assignable staff (for assigning bookings)
        if ("ADMIN".equals(currentUser.getVaiTro())) {
            List<User> staff = new com.tourbooking.dao.UserDAO().searchAdminUsers(null, "NHAN_VIEN", null);
            request.setAttribute("assignableStaff", staff);
        } else if ("TRUONG_PHONG".equals(currentUser.getVaiTro())) {
            List<User> staff = new com.tourbooking.dao.UserDAO().searchAdminUsers(null, "NHAN_VIEN", null);
            staff = staff.stream().filter(u -> u.getPhongBan() != null && u.getPhongBan().equals(currentUser.getPhongBan())).collect(java.util.stream.Collectors.toList());
            request.setAttribute("assignableStaff", staff);
        }
        
        request.setAttribute("bookings", bookings);
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        request.setAttribute("fromDate", fromDate);
        request.setAttribute("toDate", toDate);
        request.getRequestDispatcher("/admin/booking-list.jsp").forward(request, response);
    }
    
        private void exportToExcel(HttpServletResponse response, java.util.List<com.tourbooking.model.Booking> bookings) throws java.io.IOException {
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"Bookings.xls\"");
        java.io.OutputStream os = response.getOutputStream();
        os.write(239); os.write(187); os.write(191);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.OutputStreamWriter(os, "UTF-8"))) {
            writer.println("<html><head><meta charset=\"UTF-8\"></head><body><table border=\"1\">");
            writer.println("<tr><th>Mã đơn hàng</th><th>Tour</th><th>Khách hàng</th><th>Số người</th><th>Tổng tiền (VNĐ)</th><th>Ngày đặt</th><th>Trạng thái</th></tr>");
            for (com.tourbooking.model.Booking b : bookings) {
                writer.printf("<tr><td>%s</td><td>%s</td><td>%s</td><td>%d</td><td>%.0f</td><td>%s</td><td>%s</td></tr>\n", 
                    b.getMaDonHang(), b.getTour() != null ? b.getTour().getTenTour().replace("<", "&lt;") : "", 
                    b.getUser() != null ? b.getUser().getHoTen().replace("<", "&lt;") : "", 
                    b.getSoLuongNguoi(), b.getTongTien(), b.getNgayDat(), b.getTrangThai());
            }
            writer.println("</table></body></html>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String bookingIdParam = request.getParameter("bookingId");
        String status = request.getParameter("status");
        
        com.tourbooking.model.User currentUser = (com.tourbooking.model.User) request.getSession().getAttribute("user");
        if (currentUser == null || "GIAM_DOC".equals(currentUser.getVaiTro())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        
        if ("update_status".equals(action) && bookingIdParam != null && status != null) {
            try {
                int bookingId = Integer.parseInt(bookingIdParam);
                bookingDAO.updateBookingStatus(bookingId, status);
                
                com.tourbooking.model.Booking booking = bookingDAO.getBookingById(bookingId);
                if (booking != null) {
                    com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Cập Nhật Trạng Thái Đơn", "Cập nhật đơn " + booking.getMaDonHang() + " thành " + status, request.getRemoteAddr());
                }
                
                response.sendRedirect(request.getContextPath() + "/admin/bookings?msg=status_updated");
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect(request.getContextPath() + "/admin/bookings?msg=error");
            }
        } else if ("assign_booking".equals(action) && bookingIdParam != null) {
            if (!"ADMIN".equals(currentUser.getVaiTro()) && !"TRUONG_PHONG".equals(currentUser.getVaiTro())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            try {
                int bookingId = Integer.parseInt(bookingIdParam);
                String assigneeIdStr = request.getParameter("assigneeId");
                Integer assigneeId = (assigneeIdStr != null && !assigneeIdStr.isEmpty() && !"-1".equals(assigneeIdStr)) ? Integer.parseInt(assigneeIdStr) : null;
                
                bookingDAO.assignBooking(bookingId, assigneeId);
                
                com.tourbooking.model.Booking booking = bookingDAO.getBookingById(bookingId);
                if (booking != null) {
                    com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Phân Công Đơn", "Phân công đơn " + booking.getMaDonHang() + " cho ID: " + assigneeId, request.getRemoteAddr());
                }
                response.sendRedirect(request.getContextPath() + "/admin/bookings?msg=assigned");
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect(request.getContextPath() + "/admin/bookings?msg=error");
            }
        }
    }
}