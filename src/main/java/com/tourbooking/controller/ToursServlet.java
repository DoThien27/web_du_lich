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

@WebServlet("/tours")
public class ToursServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private TourDAO tourDAO;

    @Override
    public void init() throws ServletException {
        tourDAO = new TourDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String keyword = request.getParameter("keyword");
        String thoiGian = request.getParameter("thoiGian");
        String diemKhoiHanh = request.getParameter("diemKhoiHanh");
        
        List<Tour> tourList;
        if ((keyword != null && !keyword.trim().isEmpty()) 
            || (thoiGian != null && !thoiGian.trim().isEmpty())
            || (diemKhoiHanh != null && !diemKhoiHanh.trim().isEmpty())) {
            tourList = tourDAO.searchActiveTours(keyword, thoiGian, diemKhoiHanh);
        } else {
            tourList = tourDAO.getAllActiveTours();
        }
        
        request.setAttribute("tours", tourList);
        request.setAttribute("keyword", keyword);
        request.setAttribute("thoiGian", thoiGian);
        request.setAttribute("diemKhoiHanh", diemKhoiHanh);
        
        java.util.List<Integer> ids = new java.util.ArrayList<>();
        for (Tour t : tourList) ids.add(t.getId());
        java.util.Map<Integer, Double> avgRatings = new com.tourbooking.dao.ReviewDAO().getAverageRatingsForTours(ids);
        java.util.Map<Integer, Integer> reviewCounts = new com.tourbooking.dao.ReviewDAO().getReviewCountsForTours(ids);
        request.setAttribute("avgRatings", avgRatings);
        request.setAttribute("reviewCounts", reviewCounts);
        
        request.getRequestDispatcher("/tours.jsp").forward(request, response);
    }
}
