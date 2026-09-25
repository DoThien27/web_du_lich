package com.tourbooking.controller.web;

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

@WebServlet(urlPatterns = {"/contact", "/contact-history"})
public class ContactServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ContactDAO contactDAO;

    @Override
    public void init() throws ServletException {
        contactDAO = new ContactDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String path = request.getServletPath();
        
        if ("/contact".equals(path)) {
            request.getRequestDispatcher("/contact.jsp").forward(request, response);
        } else if ("/contact-history".equals(path)) {
            User user = (User) request.getSession().getAttribute("user");
            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/login.jsp?error=Vui lòng đăng nhập để xem lịch sử hỗ trợ");
                return;
            }
            
            List<Contact> history = contactDAO.getContactsByUserId(user.getId());
            request.setAttribute("history", history);
            request.getRequestDispatcher("/contact-history.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        
        String hoTen = request.getParameter("hoTen");
        String email = request.getParameter("email");
        String tieuDe = request.getParameter("tieuDe");
        String noiDung = request.getParameter("noiDung");
        
        Contact contact = new Contact();
        contact.setHoTen(hoTen);
        contact.setEmail(email);
        contact.setTieuDe(tieuDe);
        contact.setNoiDung(noiDung);
        
        User user = (User) request.getSession().getAttribute("user");
        if (user != null) {
            contact.setTaiKhoanId(user.getId());
        }
        
        boolean success = contactDAO.addContact(contact);
        
        if (success) {
            response.sendRedirect(request.getContextPath() + "/contact.jsp?success=1");
        } else {
            response.sendRedirect(request.getContextPath() + "/contact.jsp?error=1");
        }
    }
}
