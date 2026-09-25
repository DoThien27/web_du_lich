package com.tourbooking.controller.admin;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.RevenueDAO;
import com.tourbooking.model.RevenueDTO;

@WebServlet("/admin/revenue")
public class AdminRevenueServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private RevenueDAO revenueDAO;

    @Override
    public void init() throws ServletException {
        revenueDAO = new RevenueDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String year = request.getParameter("year");
        
        List<RevenueDTO> revenues = revenueDAO.getRevenueByMonth(year);
        
        if ("export".equals(action)) {
            exportToExcel(response, revenues, year);
            return;
        }
        
        List<String> availableYears = revenueDAO.getAvailableYears();
        
        request.setAttribute("revenues", revenues);
        request.setAttribute("availableYears", availableYears);
        request.setAttribute("selectedYear", year);
        
        request.getRequestDispatcher("/admin/revenue.jsp").forward(request, response);
    }
    
        private void exportToExcel(HttpServletResponse response, java.util.List<com.tourbooking.model.RevenueDTO> revenues, String year) throws java.io.IOException {
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        String fileName = "DoanhThu_" + (year != null && !year.isEmpty() ? year : "TatCa") + ".xls";
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        java.io.OutputStream os = response.getOutputStream();
        os.write(239); os.write(187); os.write(191);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.OutputStreamWriter(os, "UTF-8"))) {
            writer.println("<html><head><meta charset=\"UTF-8\"></head><body><table border=\"1\">");
            writer.println("<tr><th>Tháng</th><th>Số đơn hàng</th><th>Số vé</th><th>Tổng doanh thu (VNĐ)</th></tr>");
            for (com.tourbooking.model.RevenueDTO r : revenues) {
                writer.printf("<tr><td>%s</td><td>%d</td><td>%d</td><td>%.0f</td></tr>\n", 
                    r.getTimePeriod(), r.getTotalBookings(), r.getTotalTickets(), r.getTotalRevenue());
            }
            writer.println("</table></body></html>");
        }
    }
}