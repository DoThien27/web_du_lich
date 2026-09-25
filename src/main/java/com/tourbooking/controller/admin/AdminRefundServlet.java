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

@WebServlet("/admin/refunds")
public class AdminRefundServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private RefundDAO refundDAO;
    private BookingDAO bookingDAO;

    @Override
    public void init() throws ServletException {
        refundDAO = new RefundDAO();
        bookingDAO = new BookingDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");
        String fromDate = request.getParameter("fromDate");
        String toDate = request.getParameter("toDate");
        
        User currentUser = (User) request.getSession().getAttribute("user");
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        List<Refund> refunds = refundDAO.searchAdminRefunds(keyword, status, fromDate, toDate, currentUser);
        
        if ("export".equals(request.getParameter("action"))) {
            exportToExcel(response, refunds);
            return;
        }
        
        request.setAttribute("refunds", refunds);
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        request.setAttribute("fromDate", fromDate);
        request.setAttribute("toDate", toDate);
        request.getRequestDispatcher("/admin/refund-list.jsp").forward(request, response);
    }
    
        private void exportToExcel(HttpServletResponse response, java.util.List<com.tourbooking.model.Refund> refunds) throws java.io.IOException {
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"Refunds.xls\"");
        java.io.OutputStream os = response.getOutputStream();
        os.write(239); os.write(187); os.write(191);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.OutputStreamWriter(os, "UTF-8"))) {
            writer.println("<html><head><meta charset=\"UTF-8\"></head><body><table border=\"1\">");
            writer.println("<tr><th>ID Đặt Tour</th><th>Số tiền hoàn (VNĐ)</th><th>Lý do</th><th>Ngày yêu cầu</th><th>Trạng thái</th></tr>");
            for (com.tourbooking.model.Refund r : refunds) {
                writer.printf("<tr><td>%d</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>\n", 
                    r.getDatTourId(), 
                    r.getSoTienHoan() != null ? r.getSoTienHoan().toString() : "0", 
                    r.getLyDo() != null ? r.getLyDo().replace("<", "&lt;") : "", 
                    r.getNgayYeuCau(), 
                    r.getTrangThaiHoan());
            }
            writer.println("</table></body></html>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String refundIdParam = request.getParameter("refundId");
        String bookingIdParam = request.getParameter("bookingId");
        
        com.tourbooking.model.User currentUser = (com.tourbooking.model.User) request.getSession().getAttribute("user");
        if (currentUser == null || "GIAM_DOC".equals(currentUser.getVaiTro())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        
        if (action != null && refundIdParam != null && bookingIdParam != null) {
            try {
                int refundId = Integer.parseInt(refundIdParam);
                int bookingId = Integer.parseInt(bookingIdParam);
                
                com.tourbooking.dao.BookingDAO bookingDAO = new com.tourbooking.dao.BookingDAO();
                com.tourbooking.model.Booking booking = bookingDAO.getBookingById(bookingId);
                
                if (booking != null) {
                    if ("process".equals(action)) {
                        refundDAO.approveRefund(refundId, bookingId, booking.getTourId(), booking.getSoLuongNguoi(), currentUser.getId());
                        com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Duyệt Hoàn Tiền", "Duyệt hoàn tiền cho đơn: " + booking.getMaDonHang(), request.getRemoteAddr());
                        response.sendRedirect(request.getContextPath() + "/admin/refunds?msg=processed");
                    } else if ("reject".equals(action)) {
                        String ghiChu = request.getParameter("ghiChu");
                        refundDAO.rejectRefund(refundId, bookingId, currentUser.getId(), ghiChu);
                        com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Từ Chối Hoàn Tiền", "Từ chối hoàn tiền đơn: " + booking.getMaDonHang(), request.getRemoteAddr());
                        response.sendRedirect(request.getContextPath() + "/admin/refunds?msg=rejected");
                    }
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/refunds?msg=error");
                }
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect(request.getContextPath() + "/admin/refunds?msg=error");
            }
        }
    }
}