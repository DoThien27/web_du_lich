package com.tourbooking.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.tourbooking.dao.BookingDAO;
import com.tourbooking.dao.ItineraryDAO;
import com.tourbooking.dao.KhuyenMaiDAO;
import com.tourbooking.dao.ReviewDAO;
import com.tourbooking.dao.TourDAO;
import com.tourbooking.model.Booking;
import com.tourbooking.model.Review;
import com.tourbooking.model.Tour;
import com.tourbooking.model.User;

@WebServlet("/tour-detail")
public class TourDetailServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private TourDAO tourDAO;
    private ReviewDAO reviewDAO;
    private BookingDAO bookingDAO;
    private KhuyenMaiDAO khuyenMaiDAO;

    @Override
    public void init() throws ServletException {
        tourDAO = new TourDAO();
        reviewDAO = new ReviewDAO();
        bookingDAO = new BookingDAO();
        khuyenMaiDAO = new KhuyenMaiDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        try {
            int id = Integer.parseInt(idParam);
            Tour tour = tourDAO.getTourById(id);
            
            if (tour != null) {
                ItineraryDAO itineraryDAO = new ItineraryDAO();
                request.setAttribute("tour", tour);
                request.setAttribute("itineraries", itineraryDAO.getItinerariesByTourId(id));

                // Load reviews
                List<Review> reviews = reviewDAO.getReviewsByTour(id);
                double avgRating = reviewDAO.getAverageRating(id);
                int reviewCount = reviewDAO.getReviewCount(id);
                request.setAttribute("reviews", reviews);
                request.setAttribute("avgRating", avgRating);
                request.setAttribute("reviewCount", reviewCount);

                // Check if current user has a confirmed booking they can review
                HttpSession session = request.getSession(false);
                if (session != null && session.getAttribute("user") != null) {
                    User user = (User) session.getAttribute("user");
                    // Load existing review of the user for this tour
                    Review userReview = reviewDAO.getReviewByUser(id, user.getId());
                    request.setAttribute("userReview", userReview);

                    // Auto discount info
                    String hang = user.getHangThanhVien();
                    com.tourbooking.model.KhuyenMai tierPromo = khuyenMaiDAO.getBestPromoForMember(hang);
                    if (tierPromo != null) {
                        request.setAttribute("tierPromoName", tierPromo.getTenKm());
                        request.setAttribute("tierPromoType", tierPromo.getLoaiGiam());
                        request.setAttribute("tierPromoValue", tierPromo.getGiaTri());
                        request.setAttribute("tierPromoMax", tierPromo.getGiaTriGiamToiDa() != null ? tierPromo.getGiaTriGiamToiDa() : 0);
                    }
                    request.setAttribute("hangThanhVien", hang);
                }

                request.getRequestDispatcher("/tour-detail.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/home");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/home");
        }
    }
}
