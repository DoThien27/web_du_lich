package com.tourbooking.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.BookingDAO;
import com.tourbooking.model.Booking;
import com.tourbooking.model.User;

@WebServlet("/customer/my-bookings")
public class MyBookingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private BookingDAO bookingDAO;

    @Override
    public void init() throws ServletException {
        bookingDAO = new BookingDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = (User) request.getSession().getAttribute("user");
        List<Booking> bookings = bookingDAO.getBookingsByUserId(user.getId());
        
        request.setAttribute("bookings", bookings);
        request.getRequestDispatcher("/customer/my-bookings.jsp").forward(request, response);
    }
}
