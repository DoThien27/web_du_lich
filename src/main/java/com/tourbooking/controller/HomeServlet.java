package com.tourbooking.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.TourDAO;
import com.tourbooking.model.Tour;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private TourDAO tourDAO;

    @Override
    public void init() throws ServletException {
        tourDAO = new TourDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Lấy danh sách tour nổi bật (6 tour)
        List<Tour> tourList = tourDAO.getFeaturedTours(6);
        
        // Lấy danh sách tour hiển thị trên Hero slideshow
        List<Tour> heroTours = tourDAO.getHeroTours();
        
        // Lấy danh sách điểm sao trung bình
        java.util.List<Integer> allIds = new java.util.ArrayList<>();
        for (Tour t : tourList) allIds.add(t.getId());
        for (Tour t : heroTours) allIds.add(t.getId());
        
        com.tourbooking.dao.ReviewDAO reviewDAO = new com.tourbooking.dao.ReviewDAO();
        java.util.Map<Integer, Double> avgRatings = reviewDAO.getAverageRatingsForTours(allIds);
        java.util.Map<Integer, Integer> reviewCounts = reviewDAO.getReviewCountsForTours(allIds);
        
        List<Tour> topDestinations = tourDAO.getTopDestinationsWithImages(5);
        request.setAttribute("topDestinations", topDestinations);
        
        request.setAttribute("tours", tourList);
        request.setAttribute("heroTours", heroTours);
        request.setAttribute("avgRatings", avgRatings);
        request.setAttribute("reviewCounts", reviewCounts);
        request.getRequestDispatcher("/home.jsp").forward(request, response);
    }
}
