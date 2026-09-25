package com.tourbooking.filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.tourbooking.model.User;

@WebFilter(urlPatterns = {"/admin/*"})
public class RoleFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            String role = user.getVaiTro();
            
            if ("CUSTOMER".equals(role)) {
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/home");
                return;
            }
            
            String path = httpRequest.getRequestURI();
            
            // Các trang chỉ dành cho ADMIN
            if (path.contains("/admin/audit-logs") || path.contains("/admin/tiers") || path.contains("/admin/vouchers")) {
                if (!"ADMIN".equals(role)) {
                    httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang này.");
                    return;
                }
            }
            
            // Chặn Trưởng Phòng và Nhân Viên vào Dashboard
            if (path.contains("/admin/dashboard")) {
                if ("TRUONG_PHONG".equals(role) || "NHAN_VIEN".equals(role)) {
                    httpResponse.sendRedirect(httpRequest.getContextPath() + "/admin/tours");
                    return;
                }
            }
            
            // Các trang Quản lý Người dùng (Users): ADMIN, GIAM_DOC, hoặc TRUONG_PHONG
            if (path.contains("/admin/users")) {
                if (!"ADMIN".equals(role) && !"GIAM_DOC".equals(role) && !"TRUONG_PHONG".equals(role)) {
                    httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ Quản trị viên, Giám đốc hoặc Trưởng phòng mới được truy cập.");
                    return;
                }
            }
            
            chain.doFilter(request, response);
            return;
        }
        
        // Chưa đăng nhập
        httpResponse.sendRedirect(httpRequest.getContextPath() + "/home");
    }

    @Override
    public void destroy() {}
}
