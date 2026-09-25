<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="uri" value="${pageContext.request.requestURI}" />

<!-- Brand -->
<a class="sidebar-brand" href="${ctx}/admin/dashboard">
    <div class="sidebar-brand-icon">
        <i class="fa-solid fa-plane-departure"></i>
    </div>
    <div class="sidebar-brand-text">
        <span class="sidebar-brand-name">TourBooking</span>
        <span class="sidebar-brand-sub">Admin Panel</span>
    </div>
</a>

<!-- Navigation -->
<ul class="sidebar-nav">

    <!-- Main -->
    <c:if test="${sessionScope.user.vaiTro == 'ADMIN' || sessionScope.user.vaiTro == 'GIAM_DOC'}">
    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('/admin/dashboard') ? 'active' : ''}" href="${ctx}/admin/dashboard">
            <i class="fa-solid fa-gauge nav-icon"></i>
            Dashboard
        </a>
    </li>
    </c:if>

    <span class="sidebar-section-label">Quản lý nghiệp vụ</span>

    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('tour-list') || uri.contains('tour-form') ? 'active' : ''}" href="${ctx}/admin/tours">
            <i class="fa-solid fa-map-location-dot nav-icon"></i>
            Quản lý Tour
        </a>
    </li>

    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('booking-list') ? 'active' : ''}" href="${ctx}/admin/bookings">
            <i class="fa-solid fa-clipboard-list nav-icon"></i>
            Đơn Đặt Tour
        </a>
    </li>

    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('refund-list') ? 'active' : ''}" href="${ctx}/admin/refunds">
            <i class="fa-solid fa-rotate-left nav-icon"></i>
            Hoàn Hủy Tour
        </a>
    </li>

    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('payment-list') ? 'active' : ''}" href="${ctx}/admin/payments">
            <i class="fa-solid fa-money-bill-wave nav-icon"></i>
            Lịch sử Thanh toán
        </a>
    </li>

    <span class="sidebar-section-label">Khách hàng & Marketing</span>

    <c:if test="${sessionScope.user.vaiTro == 'ADMIN' || sessionScope.user.vaiTro == 'GIAM_DOC' || sessionScope.user.vaiTro == 'TRUONG_PHONG'}">
    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('users') && param.type == 'customer' ? 'active' : ''}" href="${ctx}/admin/users?type=customer">
            <i class="fa-solid fa-users nav-icon"></i>
            Quản lý Khách hàng
        </a>
    </li>
    </c:if>

    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('khuyen-mai-list') || uri.contains('khuyen-mai-form') ? 'active' : ''}" href="${ctx}/admin/khuyen-mai">
            <i class="fa-solid fa-tag nav-icon"></i>
            Khuyến Mãi
        </a>
    </li>

    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('review-list') ? 'active' : ''}" href="${ctx}/admin/reviews">
            <i class="fa-solid fa-star nav-icon"></i>
            Đánh giá & Review
        </a>
    </li>

    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('contact-list') ? 'active' : ''}" href="${ctx}/admin/contacts">
            <i class="fa-solid fa-headset nav-icon"></i>
            Hỗ trợ Liên hệ
        </a>
    </li>

    <!-- Phân hệ Nhân Sự & Lương -->
    <c:if test="${sessionScope.user.vaiTro != 'CUSTOMER'}">
    <span class="sidebar-section-label">Phân hệ Nhân sự (HR)</span>
    
    <c:if test="${sessionScope.user.vaiTro == 'ADMIN' || sessionScope.user.vaiTro == 'GIAM_DOC' || sessionScope.user.vaiTro == 'TRUONG_PHONG'}">
    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('users') && param.type == 'employee' ? 'active' : ''}" href="${ctx}/admin/users?type=employee">
            <i class="fa-solid fa-user-tie nav-icon"></i>
            Quản lý Nhân viên
        </a>
    </li>
    </c:if>
    

    </c:if>

    <span class="sidebar-section-label">Hệ thống & Báo cáo</span>

    <c:if test="${sessionScope.user.vaiTro == 'ADMIN' || sessionScope.user.vaiTro == 'GIAM_DOC'}">
    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('revenue') ? 'active' : ''}" href="${ctx}/admin/revenue">
            <i class="fa-solid fa-chart-line nav-icon"></i>
            Doanh thu
        </a>
    </li>
    </c:if>

    <c:if test="${sessionScope.user.vaiTro == 'ADMIN'}">
    <li class="sidebar-nav-item">
        <a class="sidebar-nav-link ${uri.contains('auditlog-list') ? 'active' : ''}" href="${ctx}/admin/audit-logs">
            <i class="fa-solid fa-clock-rotate-left nav-icon"></i>
            Nhật ký Hệ thống
        </a>
    </li>
    </c:if>

</ul>

<!-- Sidebar Footer (User) -->
<div class="sidebar-footer">
    <div class="dropdown">
        <a href="#" class="sidebar-user dropdown-toggle" data-bs-toggle="dropdown">
            <div class="sidebar-avatar">
                <c:if test="${not empty sessionScope.user.hoTen}">
                    ${sessionScope.user.hoTen.substring(0,1).toUpperCase()}
                </c:if>
            </div>
            <div class="sidebar-user-info">
                <span class="sidebar-user-name">${sessionScope.user.hoTen}</span>
                <span class="sidebar-user-role">${sessionScope.user.vaiTro}
                    <c:if test="${not empty sessionScope.user.phongBan && sessionScope.user.phongBan != 'NONE'}">
                        (${sessionScope.user.phongBan})
                    </c:if>
                </span>
            </div>
        </a>
        <ul class="dropdown-menu dropdown-menu-dark shadow border-0" style="border-radius:10px; font-size:0.855rem; margin-bottom:6px;">
            <li><a class="dropdown-item" href="${ctx}/home"><i class="fa-solid fa-house me-2"></i>Trang khách</a></li>
            <li><hr class="dropdown-divider my-1"></li>
            <li><a class="dropdown-item text-danger" href="${ctx}/logout"><i class="fa-solid fa-right-from-bracket me-2"></i>Đăng xuất</a></li>
        </ul>
    </div>
</div>
