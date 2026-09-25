package com.tourbooking.controller.admin;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.PaymentDAO;
import com.tourbooking.model.Payment;

@WebServlet("/admin/payments")
public class AdminPaymentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private PaymentDAO paymentDAO;

    @Override
    public void init() throws ServletException {
        paymentDAO = new PaymentDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");
        String fromDate = request.getParameter("fromDate");
        String toDate = request.getParameter("toDate");
        
        com.tourbooking.model.User currentUser = (com.tourbooking.model.User) request.getSession().getAttribute("user");
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        List<Payment> payments = paymentDAO.searchAdminPayments(keyword, status, fromDate, toDate, currentUser);
        if ("export".equals(request.getParameter("action"))) {
            exportToExcel(response, payments);
            return;
        }
        
        request.setAttribute("payments", payments);
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        request.setAttribute("fromDate", fromDate);
        request.setAttribute("toDate", toDate);
        request.getRequestDispatcher("/admin/payment-list.jsp").forward(request, response);
    }
    
        private void exportToExcel(HttpServletResponse response, java.util.List<com.tourbooking.model.Payment> payments) throws java.io.IOException {
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"Payments.xls\"");
        java.io.OutputStream os = response.getOutputStream();
        os.write(239); os.write(187); os.write(191);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.OutputStreamWriter(os, "UTF-8"))) {
            writer.println("<html><head><meta charset=\"UTF-8\"></head><body><table border=\"1\">");
            writer.println("<tr><th>Mã Giao dịch</th><th>Mã Đơn Đặt Tour</th><th>Phương thức</th><th>Số tiền (VNĐ)</th><th>Ngày thanh toán</th><th>Trạng thái</th></tr>");
            for (com.tourbooking.model.Payment p : payments) {
                writer.printf("<tr><td>TXN-%d</td><td>%d</td><td>%s</td><td>%.0f</td><td>%s</td><td>%s</td></tr>\n", 
                    p.getId(), p.getDatTourId(), p.getPhuongThuc(), p.getSoTien(), p.getNgayThanhToan(), p.getTrangThaiThanhToan());
            }
            writer.println("</table></body></html>");
        }
    }
}