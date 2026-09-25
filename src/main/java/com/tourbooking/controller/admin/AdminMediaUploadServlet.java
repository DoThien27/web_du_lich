package com.tourbooking.controller.admin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/admin/upload-media")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2, // 2MB
    maxFileSize = 1024 * 1024 * 50,      // 50MB
    maxRequestSize = 1024 * 1024 * 100   // 100MB
)
public class AdminMediaUploadServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        List<String> uploadedUrls = new ArrayList<>();
        
        try {
            for (Part part : request.getParts()) {
                if (part.getSize() > 0 && part.getSubmittedFileName() != null) {
                    String originalName = java.nio.file.Paths.get(part.getSubmittedFileName()).getFileName().toString();
                    // Thêm timestamp để tránh trùng tên file
                    String ext = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf(".")) : "";
                    String baseName = originalName.contains(".") ? originalName.substring(0, originalName.lastIndexOf(".")) : originalName;
                    String fileName = baseName + "_" + System.currentTimeMillis() + ext;
                    
                    // 1. Thư mục Tomcat để hiển thị tạm thời
                    String uploadPath = getServletContext().getRealPath("/assets/images");
                    if (uploadPath == null) {
                        uploadPath = getServletContext().getRealPath("/") + "assets" + File.separator + "images";
                    }
                    File uploadDir = new File(uploadPath);
                    if (!uploadDir.exists()) uploadDir.mkdirs();
                    
                    // 2. Thư mục mã nguồn Workspace để lưu vĩnh viễn (Chống Eclipse tự xóa)
                    String workspacePath = "D:\\eclipse-workspace\\BTL_QuanLyTourDuLich\\src\\main\\webapp\\assets\\images";
                    File workspaceDir = new File(workspacePath);
                    if (!workspaceDir.exists()) workspaceDir.mkdirs();
                    
                    String filePath = uploadPath + File.separator + fileName;
                    String workspaceFilePath = workspacePath + File.separator + fileName;
                    
                    // Lưu file vào cả 2 nơi
                    try (InputStream input = part.getInputStream()) {
                        
                        // 1. Copy từ stream của request vào thư mục Tomcat
                        Files.copy(input, new File(filePath).toPath(), StandardCopyOption.REPLACE_EXISTING);
                        
                        // 2. Copy từ file vừa lưu trong Tomcat sang thư mục Workspace
                        Files.copy(new File(filePath).toPath(), new File(workspaceFilePath).toPath(), StandardCopyOption.REPLACE_EXISTING);
                        
                        System.out.println("Upload success: " + filePath);
                        
                    } catch (Exception ex) {
                        System.err.println("Upload failed for " + fileName + ": " + ex.getMessage());
                        ex.printStackTrace();
                        // Bỏ qua lỗi copy, vẫn tiếp tục để tránh làm sập luồng
                    }
                    
                    // Trả về tên file đơn giản để các JSP xử lý path nhất quán
                    uploadedUrls.add(fileName);
                }
            }
            
            // Xây dựng JSON response thủ công (không dùng thư viện ngoài)
            StringBuilder json = new StringBuilder("{\"urls\":[");
            for (int i = 0; i < uploadedUrls.size(); i++) {
                json.append("\"").append(uploadedUrls.get(i)).append("\"");
                if (i < uploadedUrls.size() - 1) {
                    json.append(",");
                }
            }
            json.append("]}");
            
            response.getWriter().write(json.toString());
            
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Lỗi upload: " + e.getMessage() + "\"}");
        }
    }
}
