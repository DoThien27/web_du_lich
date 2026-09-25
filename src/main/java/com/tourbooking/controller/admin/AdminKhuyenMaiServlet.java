package com.tourbooking.controller.admin;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.KhuyenMaiDAO;
import com.tourbooking.model.KhuyenMai;

@WebServlet("/admin/khuyen-mai")
public class AdminKhuyenMaiServlet extends HttpServlet {

    private KhuyenMaiDAO dao = new KhuyenMaiDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "add":
                request.getRequestDispatcher("/admin/khuyen-mai-form.jsp").forward(request, response);
                break;
            case "edit":
                int id = Integer.parseInt(request.getParameter("id"));
                KhuyenMai km = dao.getById(id);
                request.setAttribute("khuyenMai", km);
                request.getRequestDispatcher("/admin/khuyen-mai-form.jsp").forward(request, response);
                break;
            case "delete":
                dao.delete(Integer.parseInt(request.getParameter("id")));
                com.tourbooking.model.User userDel = (com.tourbooking.model.User) request.getSession().getAttribute("user");
                if (userDel != null) {
                    com.tourbooking.dao.AuditLogDAO.logActivity(userDel.getId(), userDel.getVaiTro(), "Xóa Khuyến Mãi", "Xóa mã KM ID: " + request.getParameter("id"), request.getRemoteAddr());
                }
                response.sendRedirect(request.getContextPath() + "/admin/khuyen-mai?msg=deleted");
                break;
            case "toggle":
                dao.toggleStatus(Integer.parseInt(request.getParameter("id")));
                com.tourbooking.model.User userTog = (com.tourbooking.model.User) request.getSession().getAttribute("user");
                if (userTog != null) {
                    com.tourbooking.dao.AuditLogDAO.logActivity(userTog.getId(), userTog.getVaiTro(), "Đổi Trạng Thái Khuyến Mãi", "Đổi trạng thái mã KM ID: " + request.getParameter("id"), request.getRemoteAddr());
                }
                response.sendRedirect(request.getContextPath() + "/admin/khuyen-mai?msg=toggled");
                break;
            default:
                String keyword = request.getParameter("keyword");
                String status = request.getParameter("status");
                
                java.util.List<KhuyenMai> khuyenMaiList;
                if ((keyword != null && !keyword.isEmpty()) || (status != null && !status.isEmpty())) {
                    khuyenMaiList = dao.searchAdminKhuyenMai(keyword, status);
                } else {
                    khuyenMaiList = dao.getAll();
                }
                if ("export".equals(action)) {
                    exportToExcel(response, khuyenMaiList);
                    return;
                }
                
                request.setAttribute("khuyenMaiList", khuyenMaiList);
                request.setAttribute("keyword", keyword);
                request.setAttribute("status", status);
                request.getRequestDispatcher("/admin/khuyen-mai-list.jsp").forward(request, response);
        }
    }
    
        private void exportToExcel(HttpServletResponse response, java.util.List<com.tourbooking.model.KhuyenMai> khuyenMaiList) throws java.io.IOException {
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"KhuyenMai.xls\"");
        java.io.OutputStream os = response.getOutputStream();
        os.write(239); os.write(187); os.write(191);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.OutputStreamWriter(os, "UTF-8"))) {
            writer.println("<html><head><meta charset=\"UTF-8\"></head><body><table border=\"1\">");
            writer.println("<tr><th>Mã Khuyến Mãi</th><th>Tên KM</th><th>Mô tả</th><th>Loại giảm</th><th>Giá trị</th><th>Giảm tối đa</th><th>Số lần tối đa</th><th>Đã dùng</th><th>Hạng áp dụng</th><th>Ngày bắt đầu</th><th>Ngày kết thúc</th><th>Trạng thái</th></tr>");
            for (com.tourbooking.model.KhuyenMai km : khuyenMaiList) {
                writer.printf("<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%d</td><td>%d</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>\n", 
                    km.getMaKm(), 
                    km.getTenKm() != null ? km.getTenKm().replace("<", "&lt;") : "", 
                    km.getMoTa() != null ? km.getMoTa().replace("<", "&lt;") : "", 
                    km.getLoaiGiam(), 
                    km.getGiaTri() != null ? km.getGiaTri().toString() : "0", 
                    km.getGiaTriGiamToiDa() != null ? km.getGiaTriGiamToiDa().toString() : "", 
                    km.getSoLanSuDungToiDa(), 
                    km.getSoLanDaDung(), 
                    km.getHangApDung(),
                    km.getNgayBatDau(), 
                    km.getNgayKetThuc(), 
                    "HOAT_DONG".equals(km.getTrangThai()) ? "Kích hoạt" : "Vô hiệu hóa");
            }
            writer.println("</table></body></html>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        
        try {
            KhuyenMai km = new KhuyenMai();
            km.setMaKm(request.getParameter("maKm"));
            km.setTenKm(request.getParameter("tenKm"));
            km.setMoTa(request.getParameter("moTa"));
            km.setLoaiGiam(request.getParameter("loaiGiam"));
            km.setGiaTri(new BigDecimal(request.getParameter("giaTri")));
            
            String giaTriToiDaStr = request.getParameter("giaTriGiamToiDa");
            if (giaTriToiDaStr != null && !giaTriToiDaStr.trim().isEmpty()) {
                km.setGiaTriGiamToiDa(new BigDecimal(giaTriToiDaStr));
            }
            
            String soLanStr = request.getParameter("soLanSuDungToiDa");
            if (soLanStr != null && !soLanStr.trim().isEmpty()) {
                km.setSoLanSuDungToiDa(Integer.parseInt(soLanStr));
            } else {
                km.setSoLanSuDungToiDa(0);
            }
            
            km.setNgayBatDau(Date.valueOf(request.getParameter("ngayBatDau")));
            km.setNgayKetThuc(Date.valueOf(request.getParameter("ngayKetThuc")));
            km.setHangApDung(request.getParameter("hangApDung"));
            km.setTrangThai(request.getParameter("trangThai"));
            
            com.tourbooking.model.User currentUser = (com.tourbooking.model.User) request.getSession().getAttribute("user");
            String actionName = "";
            String detailName = "";
            
            if ("edit".equals(action)) {
                km.setId(Integer.parseInt(request.getParameter("id")));
                dao.update(km);
                actionName = "Cập Nhật Khuyến Mãi";
                detailName = "Cập nhật mã KM: " + km.getMaKm();
            } else {
                dao.insert(km);
                actionName = "Thêm Khuyến Mãi";
                detailName = "Tạo mới mã KM: " + km.getMaKm();
            }
            
            if (currentUser != null) {
                com.tourbooking.dao.AuditLogDAO.logActivity(currentUser.getId(), currentUser.getVaiTro(), actionName, detailName, request.getRemoteAddr());
            }
            response.sendRedirect(request.getContextPath() + "/admin/khuyen-mai?msg=success");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/khuyen-mai?msg=error");
        }
    }
}