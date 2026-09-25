package com.tourbooking.controller.admin;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.ContactDAO;
import com.tourbooking.model.Contact;
import com.tourbooking.model.User;

@WebServlet("/admin/contacts")
public class AdminContactServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ContactDAO contactDAO;

    @Override
    public void init() throws ServletException {
        contactDAO = new ContactDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");
        
        List<Contact> contacts;
        if ((keyword != null && !keyword.isEmpty()) || (status != null && !status.isEmpty())) {
            contacts = contactDAO.searchAdminContacts(keyword, status);
        } else {
            contacts = contactDAO.getAllContacts();
        }
        
        if ("export".equals(request.getParameter("action"))) {
            exportToExcel(response, contacts);
            return;
        }
        
        request.setAttribute("contacts", contacts);
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        request.getRequestDispatcher("/admin/contact-list.jsp").forward(request, response);
    }
    
        private void exportToExcel(HttpServletResponse response, java.util.List<com.tourbooking.model.Contact> contacts) throws java.io.IOException {
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"Contacts.xls\"");
        java.io.OutputStream os = response.getOutputStream();
        os.write(239); os.write(187); os.write(191);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.OutputStreamWriter(os, "UTF-8"))) {
            writer.println("<html><head><meta charset=\"UTF-8\"></head><body><table border=\"1\">");
            writer.println("<tr><th>Tên</th><th>Email</th><th>Tiêu đề</th><th>Nội dung</th><th>Trạng thái</th><th>Ngày gửi</th><th>Nội dung trả lời</th></tr>");
            for (com.tourbooking.model.Contact c : contacts) {
                writer.printf("<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>\n", 
                    c.getHoTen() != null ? c.getHoTen().replace("<", "&lt;") : "", 
                    c.getEmail(), 
                    c.getTieuDe() != null ? c.getTieuDe().replace("<", "&lt;") : "", 
                    c.getNoiDung() != null ? c.getNoiDung().replace("<", "&lt;") : "", 
                    "DA_PHAN_HOI".equals(c.getTrangThai()) ? "Đã phản hồi" : "Đang chờ", 
                    c.getNgayGui(), 
                    c.getPhanHoiCuaAdmin() != null ? c.getPhanHoiCuaAdmin().replace("<", "&lt;") : "");
            }
            writer.println("</table></body></html>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String idParam = request.getParameter("id");
        
        com.tourbooking.model.User currentUser = (com.tourbooking.model.User) request.getSession().getAttribute("user");
        if (currentUser == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        
        if ("reply".equals(action) && idParam != null) {
            try {
                int id = Integer.parseInt(idParam);
                String replyMessage = request.getParameter("replyMessage");
                
                if (replyMessage != null && !replyMessage.trim().isEmpty()) {
                    contactDAO.replyContact(id, replyMessage, currentUser.getId());
                    com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Phản Hồi Liên Hệ", "Phản hồi liên hệ ID: " + id, request.getRemoteAddr());
                    response.sendRedirect(request.getContextPath() + "/admin/contacts?msg=replied");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/contacts?msg=error");
                }
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect(request.getContextPath() + "/admin/contacts?msg=error");
            }
        }
    }
}