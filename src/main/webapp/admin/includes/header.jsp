<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Panel - TourBooking</title>
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Font Awesome -->
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css" rel="stylesheet">
    <!-- Google Fonts -->
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600;700;800&display=swap" rel="stylesheet">
    <!-- Admin CSS -->
    <link href="${pageContext.request.contextPath}/assets/css/admin.css" rel="stylesheet">
    <!-- DataTables CSS -->
    <link rel="stylesheet" href="https://cdn.datatables.net/1.13.7/css/dataTables.bootstrap5.min.css">
    <style>
        .dataTables_wrapper .row:last-child {
            margin-top: 1.5rem;
            padding-top: 1rem;
            border-top: 1px solid #eaeaea;
            align-items: center;
        }
        .dataTables_info {
            color: #6c757d !important;
            font-size: 0.9rem;
            font-weight: 500;
        }
        .page-item.active .page-link {
            background-color: var(--primary);
            border-color: var(--primary);
            box-shadow: 0 4px 10px rgba(79, 70, 229, 0.2);
        }
        .page-link {
            color: #4b5563;
            border-radius: 8px !important;
            margin: 0 3px;
            border: 1px solid #e5e7eb;
        }
        .page-item:first-child .page-link, .page-item:last-child .page-link {
            border-radius: 8px !important;
        }
        .dataTables_paginate {
            margin-top: 0 !important;
        }
    </style>
    
    <!-- jQuery & DataTables JS -->
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="https://cdn.datatables.net/1.13.7/js/jquery.dataTables.min.js"></script>
    <script src="https://cdn.datatables.net/1.13.7/js/dataTables.bootstrap5.min.js"></script>
    
    <script>
    document.addEventListener("DOMContentLoaded", function() {
        if (window.location.pathname.includes('/admin/dashboard')) return; // Không phân trang trên Dashboard
        
        let pageLen = window.location.pathname.includes('/admin/tours') ? 20 : 50;
        $('.admin-table').each(function() {
            // Không áp dụng DataTables nếu bảng có chứa dòng trống "Chưa có..."
            if (!$(this).find('td').hasClass('table-empty')) {
                $(this).DataTable({
                    pageLength: pageLen, // Tour = 20, các trang khác = 50
                    lengthChange: false, // Ẩn nút đổi số dòng (luôn cố định 50)
                    searching: false, // Ẩn ô tìm kiếm do đã có bộ lọc riêng biệt ở trên
                    ordering: false,  // Không cho sort ở frontend để giữ nguyên sort từ backend (theo ngày mới nhất)
                    info: true,
                    language: {
                        info: "Hiển thị _START_ đến _END_ của _TOTAL_ dòng",
                        infoEmpty: "Không có dữ liệu",
                        paginate: {
                            first: "Đầu",
                            last: "Cuối",
                            next: "Sau",
                            previous: "Trước"
                        }
                    }
                });
            }
        });
    });
    </script>
</head>
<body class="admin-body">

<!-- Sidebar Overlay (mobile) -->
<div id="sidebarOverlay" class="d-none" style="position:fixed;top:0;left:0;width:100%;height:100%;background:rgba(0,0,0,0.5);z-index:999;" onclick="toggleSidebar()"></div>

<!-- ============ SIDEBAR ============ -->
<nav id="adminSidebar" class="admin-sidebar">
    <jsp:include page="/admin/includes/sidebar.jsp" />
</nav>

<!-- ============ MAIN WRAPPER ============ -->
<div class="admin-main-wrapper">

    <!-- TOP BAR -->
    <header class="admin-topbar">
        <div class="topbar-left">
            <!-- Sidebar toggle removed -->
        </div>

        <div class="topbar-right">
            <!-- View site -->
            <a href="${pageContext.request.contextPath}/home" class="btn-admin-outline" style="padding:0.35rem 0.85rem; font-size:0.8rem;" title="Xem trang khách">
                <i class="fa-solid fa-eye"></i>
                <span class="d-none d-md-inline">Trang khách</span>
            </a>

            <!-- User dropdown -->
            <div class="dropdown">
                <a href="#" class="topbar-user-btn dropdown-toggle" data-bs-toggle="dropdown" id="topbarUserDropdown" style="text-decoration:none;">
                    <div class="topbar-avatar">
                        <c:if test="${not empty sessionScope.user.hoTen}">
                            ${sessionScope.user.hoTen.substring(0,1).toUpperCase()}
                        </c:if>
                    </div>
                    <span class="topbar-username">${sessionScope.user.hoTen}</span>
                </a>
                <ul class="dropdown-menu dropdown-menu-end shadow-sm border-0" style="border-radius:10px; min-width:180px; font-size:0.855rem; margin-top:8px;">
                    <li>
                        <span class="dropdown-item-text text-muted" style="font-size:0.75rem; display:block; line-height:1.2;">
                            <span class="fw-bold">${sessionScope.user.vaiTro}</span>
                            <c:if test="${not empty sessionScope.user.phongBan && sessionScope.user.phongBan != 'NONE'}">
                                <br><small>PB: ${sessionScope.user.phongBan}</small>
                            </c:if>
                        </span>
                    </li>
                    <li><hr class="dropdown-divider my-1"></li>
                    <li><a class="dropdown-item" href="${pageContext.request.contextPath}/home"><i class="fa-solid fa-house me-2 text-primary"></i>Về trang khách</a></li>
                    <li><hr class="dropdown-divider my-1"></li>
                    <li><a class="dropdown-item text-danger" href="${pageContext.request.contextPath}/logout"><i class="fa-solid fa-right-from-bracket me-2"></i>Đăng xuất</a></li>
                </ul>
            </div>
        </div>
    </header>

    <!-- PAGE CONTENT starts here - each page will inject its own content -->
    <div class="admin-content">
