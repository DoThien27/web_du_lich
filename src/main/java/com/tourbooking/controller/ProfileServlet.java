package com.tourbooking.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.mindrot.jbcrypt.BCrypt;

import com.tourbooking.model.User;
import com.tourbooking.util.DBConnection;
import javax.servlet.annotation.MultipartConfig;

@WebServlet("/customer/profile")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2, // 2MB
    maxFileSize = 1024 * 1024 * 10,      // 10MB
    maxRequestSize = 1024 * 1024 * 50    // 50MB
)
public class ProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.getRequestDispatcher("/customer/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        User user = (User) request.getSession().getAttribute("user");
        
        String action = request.getParameter("action");
        
        if ("update_info".equals(action)) {
            String hoTen = request.getParameter("hoTen");
            String soDienThoai = request.getParameter("soDienThoai");
            String diaChi = request.getParameter("diaChi");
            String gioiTinh = request.getParameter("gioiTinh");
            String ngaySinhStr = request.getParameter("ngaySinh");
            String cccd = request.getParameter("cccd");
            
            user.setHoTen(hoTen);
            user.setSoDienThoai(soDienThoai);
            user.setDiaChi(diaChi);
            user.setGioiTinh(gioiTinh);
            user.setCccd(cccd);
            
            if (ngaySinhStr != null && !ngaySinhStr.trim().isEmpty()) {
                try {
                    user.setNgaySinh(java.sql.Date.valueOf(ngaySinhStr));
                } catch (IllegalArgumentException e) {}
            } else {
                user.setNgaySinh(null);
            }
            
            // Xử lý upload avatar
            javax.servlet.http.Part filePart = request.getPart("avatarFile");
            if (filePart != null && filePart.getSize() > 0) {
                String originalName = java.nio.file.Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
                String ext = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf(".")) : "";
                String fileName = "avatar_" + user.getId() + "_" + System.currentTimeMillis() + ext;
                
                String uploadPath = getServletContext().getRealPath("/assets/images");
                if (uploadPath == null) {
                    uploadPath = getServletContext().getRealPath("/") + "assets" + java.io.File.separator + "images";
                }
                java.io.File uploadDir = new java.io.File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();
                
                String workspacePath = "D:\\eclipse-workspace\\BTL_QuanLyTourDuLich\\src\\main\\webapp\\assets\\images";
                java.io.File workspaceDir = new java.io.File(workspacePath);
                if (!workspaceDir.exists()) workspaceDir.mkdirs();
                
                String filePath = uploadPath + java.io.File.separator + fileName;
                String workspaceFilePath = workspacePath + java.io.File.separator + fileName;
                
                try (java.io.InputStream input = filePart.getInputStream()) {
                    java.nio.file.Files.copy(input, new java.io.File(filePath).toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    java.nio.file.Files.copy(new java.io.File(filePath).toPath(), new java.io.File(workspaceFilePath).toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    String fullPath = request.getContextPath() + "/assets/images/" + fileName;
                    user.setAvatar(fullPath);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                String avatarUrl = request.getParameter("avatar");
                if (avatarUrl != null && !avatarUrl.isEmpty()) {
                    user.setAvatar(avatarUrl);
                }
            }
            
            com.tourbooking.dao.UserDAO userDAO = new com.tourbooking.dao.UserDAO();
            if (userDAO.updateProfile(user)) {
                request.getSession().setAttribute("user", user);
                com.tourbooking.dao.AuditLogDAO.logActivity(user.getId(), user.getVaiTro(), "Cập Nhật Hồ Sơ", "Cập nhật thông tin cá nhân (bao gồm CCCD, Avatar, Giới tính, Ngày sinh)", request.getRemoteAddr());
                response.sendRedirect(request.getContextPath() + "/customer/profile?msg=info_updated");
                return;
            }
            
        } else if ("change_password".equals(action)) {
            String currentPassword = request.getParameter("currentPassword");
            String newPassword = request.getParameter("newPassword");
            
            // Check current password
            String sqlCheck = "SELECT mat_khau FROM TaiKhoan WHERE id = ?";
            try (java.sql.Connection conn = DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
                ps.setInt(1, user.getId());
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String storedHash = rs.getString("mat_khau");
                        if (BCrypt.checkpw(currentPassword, storedHash)) {
                            // Update new password
                            String sqlUpdate = "UPDATE TaiKhoan SET mat_khau = ? WHERE id = ?";
                            try (java.sql.PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                                String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(10));
                                psUpdate.setString(1, newHash);
                                psUpdate.setInt(2, user.getId());
                                psUpdate.executeUpdate();
                                com.tourbooking.dao.AuditLogDAO.logActivity(user.getId(), user.getVaiTro(), "Đổi Mật Khẩu", "Thay đổi mật khẩu tài khoản", request.getRemoteAddr());
                                response.sendRedirect(request.getContextPath() + "/customer/profile?msg=password_updated");
                                return;
                            }
                        } else {
                            response.sendRedirect(request.getContextPath() + "/customer/profile?error=wrong_password");
                            return;
                        }
                    }
                }
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }
        }
        
        response.sendRedirect(request.getContextPath() + "/customer/profile?error=update_failed");
    }
}
