package com.tourbooking.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.tourbooking.dao.BookingDAO;
import com.tourbooking.dao.ReviewDAO;
import com.tourbooking.model.Booking;
import com.tourbooking.model.Review;
import com.tourbooking.model.Tour;
import com.tourbooking.model.User;
import com.tourbooking.dao.TourDAO;

@WebServlet("/review")
public class ReviewServlet extends HttpServlet {

    private ReviewDAO reviewDAO = new ReviewDAO();
    private BookingDAO bookingDAO = new BookingDAO();
    private TourDAO tourDAO = new TourDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");

        try {
            int tourId    = Integer.parseInt(request.getParameter("tourId"));
            int soSao     = Integer.parseInt(request.getParameter("soSao"));
            String nhanXet = request.getParameter("nhanXet");

            Tour tour = tourDAO.getTourById(tourId);
            if (tour == null) {
                response.sendRedirect(request.getContextPath() + "/home");
                return;
            }

            // Validate sao
            if (soSao < 1 || soSao > 5) {
                response.sendRedirect(request.getContextPath() + "/tour-detail?id=" + tourId + "&error=invalid_star");
                return;
            }

            Review review = new Review();
            review.setTourId(tourId);
            review.setTaiKhoanId(user.getId());
            review.setDatTourId(0); // Không cần booking ID nữa

            review.setSoSao(soSao);
            review.setNhanXet(nhanXet != null ? nhanXet.trim() : "");

            boolean ok = reviewDAO.addOrUpdateReview(review);
            
            if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                double newAvg = reviewDAO.getAverageRating(tourId);
                int newCount = reviewDAO.getReviewCount(tourId);
                
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                String json = String.format(
                    "{\"success\": %b, \"avgRating\": %s, \"reviewCount\": %d, \"soSao\": %d, \"nhanXet\": \"%s\", \"taiKhoanId\": %d, \"tenNguoiDung\": \"%s\"}", 
                    ok, String.valueOf(newAvg).replace(',', '.'), newCount, soSao, 
                    review.getNhanXet().replace("\"", "\\\"").replace("\n", "\\n"), 
                    user.getId(), user.getHoTen().replace("\"", "\\\"")
                );
                response.getWriter().write(json);
                return;
            }
            
            String redirectParam = ok ? "?review=success" : "?review=error";
            response.sendRedirect(request.getContextPath() + "/tour-detail?id=" + tourId + redirectParam);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/customer/bookings");
        }
    }
}
