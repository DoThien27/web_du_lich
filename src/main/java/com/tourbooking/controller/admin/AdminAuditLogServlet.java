package com.tourbooking.controller.admin;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.AuditLogDAO;
import com.tourbooking.model.AuditLog;

@WebServlet("/admin/audit-logs")
public class AdminAuditLogServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private AuditLogDAO auditLogDAO;

    @Override
    public void init() throws ServletException {
        auditLogDAO = new AuditLogDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        int page = 1;
        int limit = 50;
        
        String pageParam = request.getParameter("page");
        if (pageParam != null && !pageParam.isEmpty()) {
            try {
                page = Integer.parseInt(pageParam);
            } catch (NumberFormatException e) {
                page = 1;
            }
        }
        
        if (page < 1) page = 1;
        
        String keyword = request.getParameter("keyword");
        String role = request.getParameter("role");
        String fromDate = request.getParameter("fromDate");
        String toDate = request.getParameter("toDate");
        
        int offset = (page - 1) * limit;
        int totalLogs;
        List<AuditLog> logs;
        
        if ((keyword != null && !keyword.isEmpty()) || (role != null && !role.isEmpty())
                || (fromDate != null && !fromDate.isEmpty()) || (toDate != null && !toDate.isEmpty())) {
            totalLogs = auditLogDAO.getSearchLogsCount(keyword, role, fromDate, toDate);
            logs = auditLogDAO.searchAdminLogs(keyword, role, fromDate, toDate, offset, limit);
        } else {
            totalLogs = auditLogDAO.getTotalLogsCount();
            logs = auditLogDAO.getLogsByPage(offset, limit);
        }
        
        int totalPages = (int) Math.ceil((double) totalLogs / limit);
        
        if ("export".equals(request.getParameter("action"))) {
            // For export, we might want to export all matching logs or just current page. Let's export all matching up to 1000 logs to avoid memory issues.
            List<AuditLog> exportLogs;
            if ((keyword != null && !keyword.isEmpty()) || (role != null && !role.isEmpty())
                    || (fromDate != null && !fromDate.isEmpty()) || (toDate != null && !toDate.isEmpty())) {
                exportLogs = auditLogDAO.searchAdminLogs(keyword, role, fromDate, toDate, 0, 10000);
            } else {
                exportLogs = auditLogDAO.getLogsByPage(0, 10000);
            }
            exportToExcel(response, exportLogs);
            return;
        }
        
        request.setAttribute("logs", logs);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalLogs", totalLogs);
        request.setAttribute("keyword", keyword);
        request.setAttribute("role", role);
        request.setAttribute("fromDate", fromDate);
        request.setAttribute("toDate", toDate);
        request.getRequestDispatcher("/admin/auditlog-list.jsp").forward(request, response);
    }
    
        private void exportToExcel(HttpServletResponse response, java.util.List<com.tourbooking.model.AuditLog> logs) throws java.io.IOException {
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"AuditLogs.xls\"");
        java.io.OutputStream os = response.getOutputStream();
        os.write(239); os.write(187); os.write(191);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.OutputStreamWriter(os, "UTF-8"))) {
            writer.println("<html><head><meta charset=\"UTF-8\"></head><body><table border=\"1\">");
            writer.println("<tr><th>ID</th><th>Mã tài khoản</th><th>Vai trò</th><th>Hành động</th><th>Chi tiết</th><th>IP</th><th>Thời gian</th></tr>");
            for (com.tourbooking.model.AuditLog l : logs) {
                writer.printf("<tr><td>%d</td><td>%d</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>\n", 
                    l.getId(), l.getTaiKhoanId(), l.getVaiTro(), 
                    l.getHanhDong() != null ? l.getHanhDong().replace("<", "&lt;") : "", 
                    l.getNoiDungChiTiet() != null ? l.getNoiDungChiTiet().replace("<", "&lt;") : "", 
                    l.getDiaChiIp(), l.getThoiGian());
            }
            writer.println("</table></body></html>");
        }
    }
}