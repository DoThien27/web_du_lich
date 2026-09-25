package com.tourbooking.controller.admin;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.ReviewDAO;
import com.tourbooking.model.Review;

@WebServlet("/admin/reviews")
public class AdminReviewServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ReviewDAO reviewDAO;

    @Override
    public void init() throws ServletException {
        reviewDAO = new ReviewDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String rating = request.getParameter("rating");
        
        List<Review> reviews;
        if (rating != null && !rating.isEmpty()) {
            reviews = reviewDAO.searchAdminReviews(rating);
        } else {
            reviews = reviewDAO.getAllReviews();
        }
        
        if ("export".equals(request.getParameter("action"))) {
            exportToExcel(response, reviews);
            return;
        }
        
        request.setAttribute("reviews", reviews);
        request.setAttribute("rating", rating);
        
        request.getRequestDispatcher("/admin/review-list.jsp").forward(request, response);
    }
    
        private void exportToExcel(HttpServletResponse response, java.util.List<com.tourbooking.model.Review> reviews) throws java.io.IOException {
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"Reviews.xls\"");
        java.io.OutputStream os = response.getOutputStream();
        os.write(239); os.write(187); os.write(191);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.OutputStreamWriter(os, "UTF-8"))) {
            writer.println("<html><head><meta charset=\"UTF-8\"></head><body><table border=\"1\">");
            writer.println("<tr><th>Tên khách hàng</th><th>Tour</th><th>Số sao</th><th>Nội dung</th><th>Ngày đánh giá</th><th>Trạng thái</th></tr>");
            for (com.tourbooking.model.Review r : reviews) {
                writer.printf("<tr><td>%s</td><td>%s</td><td>%d</td><td>%s</td><td>%s</td><td>%s</td></tr>\n", 
                    r.getTenNguoiDung() != null ? r.getTenNguoiDung().replace("<", "&lt;") : "", 
                    r.getTenTour() != null ? r.getTenTour().replace("<", "&lt;") : "", 
                    r.getSoSao(), 
                    r.getNhanXet() != null ? r.getNhanXet().replace("<", "&lt;") : "", 
                    r.getNgayDanhGia(), 
                    "HIEN".equals(r.getTrangThai()) ? "Hiện" : "Ẩn");
            }
            writer.println("</table></body></html>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String idParam = request.getParameter("id");
        
        if (action != null && idParam != null) {
            try {
                int id = Integer.parseInt(idParam);
                if ("toggle_status".equals(action)) {
                    reviewDAO.toggleReviewStatus(id);
                    com.tourbooking.model.User user = (com.tourbooking.model.User) request.getSession().getAttribute("user");
                    if (user != null) {
                        com.tourbooking.dao.AuditLogDAO.logActivity(user.getId(), user.getVaiTro(), "Ẩn/Hiện Đánh Giá", "Đổi trạng thái đánh giá ID: " + id, request.getRemoteAddr());
                    }
                    response.sendRedirect(request.getContextPath() + "/admin/reviews?msg=status_updated");
                } else if ("delete".equals(action)) {
                    reviewDAO.deleteReview(id);
                    com.tourbooking.model.User user = (com.tourbooking.model.User) request.getSession().getAttribute("user");
                    if (user != null) {
                        com.tourbooking.dao.AuditLogDAO.logActivity(user.getId(), user.getVaiTro(), "Xóa Đánh Giá", "Xóa vĩnh viễn đánh giá ID: " + id, request.getRemoteAddr());
                    }
                    response.sendRedirect(request.getContextPath() + "/admin/reviews?msg=deleted");
                }
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect(request.getContextPath() + "/admin/reviews?msg=error");
            }
        }
    }
}