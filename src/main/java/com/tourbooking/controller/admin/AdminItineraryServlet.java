package com.tourbooking.controller.admin;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.ItineraryDAO;
import com.tourbooking.dao.TourDAO;
import com.tourbooking.model.Itinerary;
import com.tourbooking.model.Tour;

@WebServlet("/admin/itineraries")
public class AdminItineraryServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ItineraryDAO itineraryDAO;
    private TourDAO tourDAO;

    @Override
    public void init() throws ServletException {
        itineraryDAO = new ItineraryDAO();
        tourDAO = new TourDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String tourIdStr = request.getParameter("tourId");
        
        if (tourIdStr == null || tourIdStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/tours");
            return;
        }
        
        int tourId = Integer.parseInt(tourIdStr);
        Tour tour = tourDAO.getTourById(tourId);
        
        if (tour == null) {
            response.sendRedirect(request.getContextPath() + "/admin/tours");
            return;
        }
        
        request.setAttribute("tour", tour);

        if (action == null) {
            action = "list";
        }
        
        switch (action) {
            case "new":
                request.getRequestDispatcher("/admin/itinerary-form.jsp").forward(request, response);
                break;
            case "edit":
                int id = Integer.parseInt(request.getParameter("id"));
                Itinerary itinerary = itineraryDAO.getItineraryById(id);
                request.setAttribute("itinerary", itinerary);
                request.getRequestDispatcher("/admin/itinerary-form.jsp").forward(request, response);
                break;
            case "delete":
                int deleteId = Integer.parseInt(request.getParameter("id"));
                itineraryDAO.deleteItinerary(deleteId);
                com.tourbooking.model.User userDel = (com.tourbooking.model.User) request.getSession().getAttribute("user");
                if (userDel != null) {
                    com.tourbooking.dao.AuditLogDAO.logActivity(userDel.getId(), userDel.getVaiTro(), "Xóa Lịch Trình", "Xóa lịch trình ID: " + deleteId + " của Tour ID: " + tourId, request.getRemoteAddr());
                }
                response.sendRedirect(request.getContextPath() + "/admin/itineraries?tourId=" + tourId + "&msg=deleted");
                break;
            default:
                List<Itinerary> itineraries = itineraryDAO.getItinerariesByTourId(tourId);
                request.setAttribute("itineraries", itineraries);
                request.getRequestDispatcher("/admin/itinerary-list.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        
        String idParam = request.getParameter("id");
        String tourIdStr = request.getParameter("tourId");
        String ngayThuStr = request.getParameter("ngayThu");
        
        // Kiểm tra tham số bắt buộc
        if (tourIdStr == null || tourIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/tours");
            return;
        }
        
        int tourId;
        int ngayThu;
        try {
            tourId = Integer.parseInt(tourIdStr.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin/tours");
            return;
        }
        try {
            ngayThu = (ngayThuStr != null && !ngayThuStr.trim().isEmpty()) ? Integer.parseInt(ngayThuStr.trim()) : 1;
        } catch (NumberFormatException e) {
            ngayThu = 1;
        }
        
        String tieuDe = request.getParameter("tieuDe");
        String noiDung = request.getParameter("noiDung");
        String diaDiem = request.getParameter("diaDiem");
        String thoiGian = request.getParameter("thoiGian");
        String buaAn = request.getParameter("buaAn");
        String hinhAnh = request.getParameter("hinhAnh");
        
        Itinerary itinerary = new Itinerary();
        itinerary.setTourId(tourId);
        itinerary.setNgayThu(ngayThu);
        itinerary.setTieuDe(tieuDe != null ? tieuDe : "");
        itinerary.setNoiDung(noiDung);
        itinerary.setDiaDiem(diaDiem);
        itinerary.setThoiGian(thoiGian);
        itinerary.setBuaAn(buaAn);
        itinerary.setHinhAnh(hinhAnh);
        
        if (idParam == null || idParam.isEmpty()) {
            if (itineraryDAO.addItinerary(itinerary)) {
                com.tourbooking.model.User u = (com.tourbooking.model.User) request.getSession().getAttribute("user");
                if (u != null) {
                    com.tourbooking.dao.AuditLogDAO.logActivity(u.getId(), u.getVaiTro(), "Thêm Lịch Trình", "Thêm lịch trình cho Tour ID: " + tourId, request.getRemoteAddr());
                }
                response.sendRedirect(request.getContextPath() + "/admin/itineraries?tourId=" + tourId + "&msg=added");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/itineraries?tourId=" + tourId + "&action=new&error=1");
            }
        } else {
            itinerary.setId(Integer.parseInt(idParam));
            if (itineraryDAO.updateItinerary(itinerary)) {
                com.tourbooking.model.User u = (com.tourbooking.model.User) request.getSession().getAttribute("user");
                if (u != null) {
                    com.tourbooking.dao.AuditLogDAO.logActivity(u.getId(), u.getVaiTro(), "Cập nhật Lịch Trình", "Cập nhật lịch trình ID: " + idParam + " của Tour ID: " + tourId, request.getRemoteAddr());
                }
                response.sendRedirect(request.getContextPath() + "/admin/itineraries?tourId=" + tourId + "&msg=updated");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/itineraries?tourId=" + tourId + "&action=edit&id=" + idParam + "&error=1");
            }
        }
    }
}
