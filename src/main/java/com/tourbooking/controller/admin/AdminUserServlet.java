package com.tourbooking.controller.admin;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.UserDAO;
import com.tourbooking.model.User;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User currentUser = (User) request.getSession().getAttribute("user");
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        String currentRole = currentUser.getVaiTro();
        if (!"ADMIN".equals(currentRole) && !"GIAM_DOC".equals(currentRole) && !"TRUONG_PHONG".equals(currentRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        
        String keyword = request.getParameter("keyword");
        String role = request.getParameter("role");
        String tier = request.getParameter("tier");
        String type = request.getParameter("type");
        
        List<User> users;
        if ((keyword != null && !keyword.isEmpty()) || (role != null && !role.isEmpty()) || (tier != null && !tier.isEmpty())) {
            users = userDAO.searchAdminUsers(keyword, role, tier);
        } else {
            users = userDAO.getAllUsers();
        }
        
        // Filter by type
        String pageTitle = "Quản lý Người dùng";
        if ("employee".equals(type)) {
            users = users.stream().filter(u -> !"CUSTOMER".equals(u.getVaiTro())).collect(java.util.stream.Collectors.toList());
            pageTitle = "Quản lý Nhân viên";
        } else if ("customer".equals(type)) {
            users = users.stream().filter(u -> "CUSTOMER".equals(u.getVaiTro())).collect(java.util.stream.Collectors.toList());
            pageTitle = "Quản lý Khách hàng";
        }
        
        // Filter for TRUONG_PHONG
        if ("TRUONG_PHONG".equals(currentRole)) {
            String pb = currentUser.getPhongBan();
            users = users.stream().filter(u -> u.getPhongBan() != null && u.getPhongBan().equals(pb)).collect(java.util.stream.Collectors.toList());
        }
        
        if ("export".equals(request.getParameter("action"))) {
            exportToExcel(response, users);
            return;
        }
        
        request.setAttribute("users", users);
        request.setAttribute("keyword", keyword);
        request.setAttribute("role", role);
        request.setAttribute("tier", tier);
        request.setAttribute("type", type);
        request.setAttribute("pageTitle", pageTitle);
        request.getRequestDispatcher("/admin/user-list.jsp").forward(request, response);
    }
    
        private void exportToExcel(HttpServletResponse response, java.util.List<com.tourbooking.model.User> users) throws java.io.IOException {
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"Users.xls\"");
        java.io.OutputStream os = response.getOutputStream();
        os.write(239); os.write(187); os.write(191);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.OutputStreamWriter(os, "UTF-8"))) {
            writer.println("<html><head><meta charset=\"UTF-8\"></head><body><table border=\"1\">");
            writer.println("<tr><th>ID</th><th>Họ Tên</th><th>Email</th><th>SĐT</th><th>Vai trò</th><th>Trạng thái</th><th>Hạng TV</th><th>Tổng Chi Tiêu</th></tr>");
            for (com.tourbooking.model.User u : users) {
                writer.printf("<tr><td>%d</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>\n", 
                    u.getId(), 
                    u.getHoTen() != null ? u.getHoTen().replace("<", "&lt;") : "", 
                    u.getEmail(), 
                    u.getSoDienThoai() != null ? u.getSoDienThoai() : "", 
                    u.getVaiTro(), 
                    "HOAT_DONG".equals(u.getTrangThai()) ? "Hoạt động" : "Khóa",
                    u.getHangDisplayName(),
                    u.getTongChiTieu() != null ? u.getTongChiTieu().toString() : "0");
            }
            writer.println("</table></body></html>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User currentUser = (User) request.getSession().getAttribute("user");
        if (currentUser == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String currentRole = currentUser.getVaiTro();
        if (!"ADMIN".equals(currentRole) && !"TRUONG_PHONG".equals(currentRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        
        String action = request.getParameter("action");
        String idParam = request.getParameter("userId");
        String type = request.getParameter("type");
        String typeParam = (type != null && !type.isEmpty()) ? "&type=" + type : "";
        
        if ("save_user".equals(action)) {
            try {
                User user = new User();
                String userIdStr = request.getParameter("userId");
                boolean isUpdate = (userIdStr != null && !userIdStr.isEmpty());
                if (isUpdate) {
                    user.setId(Integer.parseInt(userIdStr));
                }
                
                user.setHoTen(request.getParameter("hoTen"));
                user.setEmail(request.getParameter("email"));
                user.setSoDienThoai(request.getParameter("soDienThoai"));
                user.setDiaChi(request.getParameter("diaChi"));
                user.setGioiTinh(request.getParameter("gioiTinh"));
                
                String ngaySinhStr = request.getParameter("ngaySinh");
                if (ngaySinhStr != null && !ngaySinhStr.isEmpty()) {
                    user.setNgaySinh(java.sql.Date.valueOf(ngaySinhStr));
                }
                
                String vaiTro = request.getParameter("vaiTro");
                // Default fallback if hidden/disabled
                if (vaiTro == null || vaiTro.isEmpty()) vaiTro = "CUSTOMER";
                
                if ("TRUONG_PHONG".equals(currentRole)) {
                    // Trưởng phòng chỉ được tạo/sửa nhân viên trong phòng ban của mình
                    if ("ADMIN".equals(vaiTro) || "GIAM_DOC".equals(vaiTro)) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN);
                        return;
                    }
                    if (isUpdate) {
                        User targetUser = userDAO.getUserById(user.getId());
                        if (targetUser != null && targetUser.getPhongBan() != null 
                            && !targetUser.getPhongBan().equals(currentUser.getPhongBan())) {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền sửa thông tin nhân viên phòng ban khác.");
                            return;
                        }
                    }
                    user.setVaiTro(vaiTro);
                    user.setPhongBan(currentUser.getPhongBan());
                } else {
                    user.setVaiTro(vaiTro);
                    user.setPhongBan(request.getParameter("phongBan"));
                }
                
                user.setHangThanhVien(request.getParameter("hangThanhVien"));
                user.setTrangThai(request.getParameter("trangThai"));
                

                
                String matKhau = request.getParameter("matKhau");
                
                if (isUpdate) {
                    boolean updatePassword = (matKhau != null && !matKhau.isEmpty());
                    if (updatePassword) {
                        user.setMatKhau(matKhau);
                    }
                    if (userDAO.adminUpdateUser(user, updatePassword)) {
                        com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Sửa Người Dùng", "Đã cập nhật tài khoản ID: " + user.getId(), request.getRemoteAddr());
                        response.sendRedirect(request.getContextPath() + "/admin/users?msg=updated" + typeParam);
                    } else {
                        response.sendRedirect(request.getContextPath() + "/admin/users?msg=error" + typeParam);
                    }
                } else {
                    user.setMatKhau(matKhau != null && !matKhau.isEmpty() ? matKhau : "123456"); // Default password if empty
                    if (userDAO.adminCreateUser(user)) {
                        com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Thêm Người Dùng", "Đã thêm tài khoản: " + user.getEmail(), request.getRemoteAddr());
                        response.sendRedirect(request.getContextPath() + "/admin/users?msg=created" + typeParam);
                    } else {
                        response.sendRedirect(request.getContextPath() + "/admin/users?msg=error" + typeParam);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect(request.getContextPath() + "/admin/users?msg=error" + typeParam);
            }
            return;
        }
        
        if (action != null && idParam != null) {
            try {
                int id = Integer.parseInt(idParam);
                
                // For TRUONG_PHONG, they can only modify users in their own department
                if ("TRUONG_PHONG".equals(currentRole)) {
                    User targetUser = userDAO.getUserById(id);
                    if (targetUser == null || targetUser.getPhongBan() == null || !targetUser.getPhongBan().equals(currentUser.getPhongBan())) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn chỉ được chỉnh sửa nhân viên thuộc phòng ban của mình.");
                        return;
                    }
                    if ("ADMIN".equals(targetUser.getVaiTro()) || "GIAM_DOC".equals(targetUser.getVaiTro())) {
                         response.sendError(HttpServletResponse.SC_FORBIDDEN, "Không được thay đổi quyền của cấp trên.");
                         return;
                    }
                }
                
                if ("toggle_status".equals(action)) {
                    userDAO.toggleStatus(id);
                    com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Đổi Trạng Thái User", "Đổi trạng thái tài khoản ID: " + id, request.getRemoteAddr());
                    response.sendRedirect(request.getContextPath() + "/admin/users?msg=status_updated" + typeParam);
                } else if ("change_role".equals(action)) {
                    String role = request.getParameter("vaiTro");
                    String phongBan = request.getParameter("phongBan");
                    
                    if ("TRUONG_PHONG".equals(currentRole)) {
                        // TRUONG_PHONG cannot grant ADMIN or GIAM_DOC
                        if ("ADMIN".equals(role) || "GIAM_DOC".equals(role)) {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN);
                            return;
                        }
                        // Keep the department the same as TRUONG_PHONG
                        phongBan = currentUser.getPhongBan();
                    }
                    
                    if (role != null && !role.isEmpty()) {
                        userDAO.updateRole(id, role, phongBan);
                        com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Cập Nhật Quyền", "Cấp quyền " + role + ", PB " + phongBan + " cho ID: " + id, request.getRemoteAddr());
                        response.sendRedirect(request.getContextPath() + "/admin/users?msg=role_updated" + typeParam);
                    }
                } else if ("update_tier".equals(action)) {
                    String tier = request.getParameter("tier");
                    if (tier != null && !tier.isEmpty()) {
                        userDAO.updateTier(id, tier);
                        com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Nâng Hạng Thành Viên", "Nâng hạng " + tier + " cho tài khoản ID: " + id, request.getRemoteAddr());
                        response.sendRedirect(request.getContextPath() + "/admin/users?msg=tier_updated" + typeParam);
                    }
                } else if ("delete_user".equals(action)) {
                    if ("ADMIN".equals(currentRole)) {
                        userDAO.deleteUser(id);
                        com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Xóa Người Dùng", "Đã xóa vĩnh viễn tài khoản ID: " + id, request.getRemoteAddr());
                        response.sendRedirect(request.getContextPath() + "/admin/users?msg=deleted" + typeParam);
                    } else {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ Admin mới có quyền xóa vĩnh viễn.");
                    }
                } else if ("lock_user".equals(action)) {
                    userDAO.lockUser(id);
                    com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), "Khóa Người Dùng", "Đã khóa tài khoản ID: " + id + " (do không có quyền xóa)", request.getRemoteAddr());
                    response.sendRedirect(request.getContextPath() + "/admin/users?msg=status_updated" + typeParam);
                }
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect(request.getContextPath() + "/admin/users?msg=error" + typeParam);
            }
        }
    }
}