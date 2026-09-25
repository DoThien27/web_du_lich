package com.tourbooking.controller.admin;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tourbooking.dao.RefundPolicyDAO;
import com.tourbooking.model.RefundPolicy;

@WebServlet("/admin/refund-policies")
public class AdminRefundPolicyServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private RefundPolicyDAO refundPolicyDAO;

    @Override
    public void init() throws ServletException {
        refundPolicyDAO = new RefundPolicyDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }
        
        switch (action) {
            case "new":
                request.getRequestDispatcher("/admin/refund-policy-form.jsp").forward(request, response);
                break;
            case "edit":
                int id = Integer.parseInt(request.getParameter("id"));
                RefundPolicy policy = refundPolicyDAO.getPolicyById(id);
                request.setAttribute("policy", policy);
                request.getRequestDispatcher("/admin/refund-policy-form.jsp").forward(request, response);
                break;
            case "delete":
                int deleteId = Integer.parseInt(request.getParameter("id"));
                refundPolicyDAO.deletePolicy(deleteId);
                com.tourbooking.model.User userDel = (com.tourbooking.model.User) request.getSession().getAttribute("user");
                if (userDel != null) {
                    com.tourbooking.dao.AuditLogDAO.logActivity(userDel.getId(), userDel.getVaiTro(), "Xóa CS Hoàn Tiền", "Xóa chính sách hoàn tiền ID: " + deleteId, request.getRemoteAddr());
                }
                response.sendRedirect(request.getContextPath() + "/admin/refund-policies?msg=deleted");
                break;
            default:
                List<RefundPolicy> policies = refundPolicyDAO.getAllPolicies();
                request.setAttribute("policies", policies);
                request.getRequestDispatcher("/admin/refund-policy-list.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        
        String idParam = request.getParameter("id");
        int soNgayTruocKhoiHanh = Integer.parseInt(request.getParameter("soNgayTruocKhoiHanh"));
        int phanTramHoanTien = Integer.parseInt(request.getParameter("phanTramHoanTien"));
        String moTa = request.getParameter("moTa");
        
        RefundPolicy policy = new RefundPolicy();
        policy.setSoNgayTruocKhoiHanh(soNgayTruocKhoiHanh);
        policy.setPhanTramHoanTien(phanTramHoanTien);
        policy.setMoTa(moTa);
        
        if (idParam == null || idParam.isEmpty()) {
            if (refundPolicyDAO.addPolicy(policy)) {
                com.tourbooking.model.User u = (com.tourbooking.model.User) request.getSession().getAttribute("user");
                if (u != null) {
                    com.tourbooking.dao.AuditLogDAO.logActivity(u.getId(), u.getVaiTro(), "Thêm CS Hoàn Tiền", "Thêm chính sách hoàn tiền mới", request.getRemoteAddr());
                }
                response.sendRedirect(request.getContextPath() + "/admin/refund-policies?msg=added");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/refund-policies?action=new&error=1");
            }
        } else {
            policy.setId(Integer.parseInt(idParam));
            if (refundPolicyDAO.updatePolicy(policy)) {
                com.tourbooking.model.User u = (com.tourbooking.model.User) request.getSession().getAttribute("user");
                if (u != null) {
                    com.tourbooking.dao.AuditLogDAO.logActivity(u.getId(), u.getVaiTro(), "Cập nhật CS Hoàn Tiền", "Cập nhật chính sách ID: " + idParam, request.getRemoteAddr());
                }
                response.sendRedirect(request.getContextPath() + "/admin/refund-policies?msg=updated");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/refund-policies?action=edit&id=" + idParam + "&error=1");
            }
        }
    }
}
