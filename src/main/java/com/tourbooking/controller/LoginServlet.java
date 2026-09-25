package com.tourbooking.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.tourbooking.dao.UserDAO;
import com.tourbooking.model.User;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        
        User user = userDAO.login(email, password);
        
        if (user != null) {
            if ("KHOA".equals(user.getTrangThai())) {
                request.setAttribute("error", "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ với ban quản trị để được hỗ trợ!");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }
            
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            
            com.tourbooking.dao.AuditLogDAO.logActivity(user.getId(), user.getVaiTro(), "Đăng Nhập", "Đăng nhập hệ thống", request.getRemoteAddr());
            
            if ("CUSTOMER".equals(user.getVaiTro())) {
                response.sendRedirect(request.getContextPath() + "/home");
            } else if ("TRUONG_PHONG".equals(user.getVaiTro()) || "NHAN_VIEN".equals(user.getVaiTro())) {
                response.sendRedirect(request.getContextPath() + "/admin/tours");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            }
        } else {
            request.setAttribute("error", "Email hoặc mật khẩu không chính xác!");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}
