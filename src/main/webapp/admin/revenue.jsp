<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/admin/includes/header.jsp" />

<div class="page-header">
    <h1 class="page-title">
        <div class="page-title-icon"><i class="fa-solid fa-chart-line"></i></div>
        Quản lý Doanh thu
    </h1>
    <div class="page-actions">
        <a href="${pageContext.request.contextPath}/admin/revenue?action=export${not empty selectedYear ? '&year=' += selectedYear : ''}" class="btn-admin-success">
            <i class="fa-solid fa-file-arrow-down"></i> Xuất Excel
        </a>
    </div>
</div>

<!-- Filter Panel -->
<div class="filter-panel">
    <form action="${pageContext.request.contextPath}/admin/revenue" method="get" class="row g-2 align-items-center">
        <div class="col-md-4">
            <select name="year" class="form-select">
                <option value="">— Tất cả các năm —</option>
                <c:forEach var="y" items="${availableYears}">
                    <option value="${y}" ${selectedYear == y ? 'selected' : ''}>Năm ${y}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-8" style="display:flex; gap:0.5rem;">
            <button type="submit" class="btn-admin-primary"><i class="fa-solid fa-filter"></i> Lọc</button>
            <a href="${pageContext.request.contextPath}/admin/revenue" class="btn-admin-outline"><i class="fa-solid fa-xmark"></i> Xóa lọc</a>
        </div>
    </form>
</div>

<!-- Chart Card -->
<div class="admin-card mb-4">
    <div class="admin-card-header">
        <h6 class="admin-card-title"><i class="fa-solid fa-chart-area"></i> Biểu đồ Doanh thu</h6>
    </div>
    <div class="admin-card-body">
        <canvas id="revenueChart" height="100"></canvas>
    </div>
</div>

<!-- Data Table -->
<div class="admin-table-wrapper mb-5">
    <table class="admin-table">
        <thead>
            <tr>
                <th>Tháng</th>
                <th class="text-end">Số đơn hàng</th>
                <th class="text-end">Số vé bán ra</th>
                <th class="text-end">Tổng doanh thu</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="r" items="${revenues}">
                <tr>
                    <td class="fw-bold" style="color:var(--primary);">${r.timePeriod}</td>
                    <td class="text-end">
                        <span class="status-badge status-badge-primary">${r.totalBookings} đơn</span>
                    </td>
                    <td class="text-end">
                        <span class="status-badge status-badge-info">${r.totalTickets} vé</span>
                    </td>
                    <td class="text-end table-price">
                        <fmt:formatNumber value="${r.totalRevenue}" type="currency" currencySymbol="₫" maxFractionDigits="0" />
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty revenues}">
                <tr><td colspan="4" class="table-empty"><i class="fa-solid fa-chart-line"></i>Không có dữ liệu thống kê.</td></tr>
            </c:if>
        </tbody>
    </table>
</div>

    </div><!-- /.admin-content -->
</div><!-- /.admin-main-wrapper -->

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
function toggleSidebar() {
    const sidebar = document.getElementById('adminSidebar');
    const overlay = document.getElementById('sidebarOverlay');
    sidebar.classList.toggle('show');
    overlay.classList.toggle('d-none');
}

document.addEventListener("DOMContentLoaded", function() {
    const ctx = document.getElementById('revenueChart').getContext('2d');

    const labels = [
        <c:forEach var="r" items="${revenues}" varStatus="status">
            '${r.timePeriod}'${!status.last ? ',' : ''}
        </c:forEach>
    ].reverse();

    const data = [
        <c:forEach var="r" items="${revenues}" varStatus="status">
            ${r.totalRevenue}${!status.last ? ',' : ''}
        </c:forEach>
    ].reverse();

    new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Doanh thu (VNĐ)',
                data: data,
                backgroundColor: 'rgba(30, 58, 95, 0.1)',
                borderColor: '#1e3a5f',
                borderWidth: 2.5,
                tension: 0.35,
                fill: true,
                pointBackgroundColor: '#f97316',
                pointBorderColor: '#fff',
                pointBorderWidth: 2,
                pointRadius: 5
            }]
        },
        options: {
            responsive: true,
            scales: {
                y: {
                    beginAtZero: true,
                    grid: { color: '#f1f5f9' },
                    ticks: {
                        callback: function(value) {
                            return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
                        }
                    }
                },
                x: { grid: { display: false } }
            },
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return 'Doanh thu: ' + new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(context.parsed.y);
                        }
                    }
                }
            }
        }
    });
});
</script>
</body>
</html>
