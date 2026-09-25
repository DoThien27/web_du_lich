package com.tourbooking.controller.admin;

import java.io.IOException;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.DashboardDAO;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private DashboardDAO dashboardDAO;

    @Override
    public void init() throws ServletException {
        dashboardDAO = new DashboardDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        Map<String, Object> stats = dashboardDAO.getDashboardStats();
        request.setAttribute("stats", stats);
        
        // Thêm dữ liệu biểu đồ và đơn hàng mới nhất
        Map<String, Integer> statusStats = dashboardDAO.getBookingStatusStats();
        request.setAttribute("statusStats", statusStats);
        
        java.util.List<com.tourbooking.model.Booking> recentBookings = dashboardDAO.getRecentBookings(5);
        request.setAttribute("recentBookings", recentBookings);
        
        request.setAttribute("revenueThisMonth", dashboardDAO.getRevenueThisMonth());
        request.setAttribute("newCustomersThisMonth", dashboardDAO.getNewCustomersThisMonth());
        request.setAttribute("topTours", dashboardDAO.getTopSellingTours(5));
        request.setAttribute("upcomingTours", dashboardDAO.getUpcomingTours(5));
        
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
}
