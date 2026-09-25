<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/admin/includes/header.jsp" />

<!-- Page Header -->
<div class="page-header">
    <h1 class="page-title">
        <div class="page-title-icon"><i class="fa-solid fa-gauge"></i></div>
        Dashboard
    </h1>
    <div class="page-actions">
        <span style="font-size:0.8rem; color:var(--text-muted);">
            <i class="fa-regular fa-clock me-1"></i>
            Cập nhật: <%= new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date()) %>
        </span>
    </div>
</div>

<!-- Stat Cards -->
<div class="dashboard-grid-stats">
    <!-- Doanh thu -->
    <div class="stat-card-v2 stat-card-revenue">
        <div class="stat-card-icon">
            <i class="fa-solid fa-dollar-sign"></i>
        </div>
        <div class="stat-card-info">
            <span class="stat-card-label">Tổng Doanh Thu</span>
            <span class="stat-card-value">
                <fmt:formatNumber value="${stats.totalRevenue}" type="currency" currencySymbol="₫" maxFractionDigits="0" />
            </span>
            <span class="stat-card-subtext" style="font-size: 0.8rem; color: #22c55e;">
                <i class="fa-solid fa-arrow-trend-up"></i> +<fmt:formatNumber value="${revenueThisMonth}" type="currency" currencySymbol="₫" maxFractionDigits="0" /> tháng này
            </span>
        </div>
    </div>

    <!-- Đơn đặt -->
    <div class="stat-card-v2 stat-card-bookings">
        <div class="stat-card-icon">
            <i class="fa-solid fa-clipboard-list"></i>
        </div>
        <div class="stat-card-info">
            <span class="stat-card-label">Tổng Đơn Đặt Tour</span>
            <span class="stat-card-value">${stats.totalBookings}</span>
        </div>
    </div>

    <!-- Tour -->
    <div class="stat-card-v2 stat-card-tours">
        <div class="stat-card-icon">
            <i class="fa-solid fa-map-location-dot"></i>
        </div>
        <div class="stat-card-info">
            <span class="stat-card-label">Tour Đang Bán</span>
            <span class="stat-card-value">${stats.totalTours}</span>
        </div>
    </div>

    <!-- Khách hàng -->
    <div class="stat-card-v2 stat-card-customers">
        <div class="stat-card-icon">
            <i class="fa-solid fa-users"></i>
        </div>
        <div class="stat-card-info">
            <span class="stat-card-label">Tổng Khách Hàng</span>
            <span class="stat-card-value">${stats.totalCustomers}</span>
            <span class="stat-card-subtext" style="font-size: 0.8rem; color: #3b82f6;">
                <i class="fa-solid fa-user-plus"></i> +${newCustomersThisMonth} khách mới
            </span>
        </div>
    </div>
</div>

<!-- Charts + Recent Bookings -->
<div class="dashboard-grid-charts">

    <!-- Pie Chart -->
    <div class="admin-card">
        <div class="admin-card-header">
            <h6 class="admin-card-title">
                <i class="fa-solid fa-chart-pie"></i>
                Trạng thái Đơn hàng
            </h6>
        </div>
        <div class="admin-card-body chart-container-sm" style="flex-direction: column; justify-content: flex-start; height: auto; padding: 1.5rem;">
            <div style="position: relative; width: 220px; height: 220px; margin: 0 auto;">
                <canvas id="bookingStatusChart"></canvas>
            </div>
            <div id="bookingChartLegend" style="margin-top:1.5rem; display:flex; flex-direction:column; gap:0.6rem; align-items:center;"></div>
        </div>
    </div>

    <!-- Recent Bookings Table -->
    <div class="admin-card">
        <div class="admin-card-header">
            <h6 class="admin-card-title">
                <i class="fa-solid fa-clock-rotate-left"></i>
                Đơn Đặt Tour Gần Đây
            </h6>
            <a href="${pageContext.request.contextPath}/admin/bookings" class="btn-action btn-action-info">
                Xem tất cả <i class="fa-solid fa-arrow-right"></i>
            </a>
        </div>
        <div class="admin-table-wrapper" style="border:none; border-radius:0; box-shadow:none;">
            <table class="admin-table">
                <thead>
                    <tr>
                        <th>Mã Đơn</th>
                        <th>Khách hàng</th>
                        <th>Ngày đặt</th>
                        <th>Tổng tiền</th>
                        <th>Trạng thái</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="booking" items="${recentBookings}">
                        <tr>
                            <td class="table-id">#${booking.id}</td>
                            <td>
                                <div style="display:flex; align-items:center; gap:0.5rem;">
                                    <div class="user-avatar-circle" style="width:28px;height:28px;font-size:0.72rem;">
                                        ${booking.user.hoTen.substring(0,1).toUpperCase()}
                                    </div>
                                    <div>
                                        <div class="table-name" style="font-size:0.84rem;">${booking.user.hoTen}</div>
                                        <span class="table-sub">${booking.user.soDienThoai}</span>
                                    </div>
                                </div>
                            </td>
                            <td style="font-size:0.8rem;"><fmt:formatDate value="${booking.ngayDat}" pattern="dd/MM/yyyy HH:mm"/></td>
                            <td class="table-price">
                                <fmt:formatNumber value="${booking.tongTien - (booking.giamGia != null ? booking.giamGia : 0)}" type="currency" currencySymbol="₫" maxFractionDigits="0" />
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${booking.trangThai == 'CHO_XAC_NHAN'}"><span class="status-badge status-badge-warning"><i class="fa-solid fa-clock"></i> Chờ xác nhận</span></c:when>
                                    <c:when test="${booking.trangThai == 'DA_XAC_NHAN'}"><span class="status-badge status-badge-primary"><i class="fa-solid fa-check"></i> Đặt tour thành công</span></c:when>
                                    <c:when test="${booking.trangThai == 'HOAN_THANH'}"><span class="status-badge status-badge-success"><i class="fa-solid fa-flag-checkered"></i> Hoàn thành</span></c:when>
                                    <c:when test="${booking.trangThai == 'DA_HUY'}"><span class="status-badge status-badge-danger"><i class="fa-solid fa-xmark"></i> Đã hủy</span></c:when>
                                    <c:when test="${booking.trangThai == 'CHO_HOAN_TIEN'}"><span class="status-badge status-badge-gray"><i class="fa-solid fa-rotate-left"></i> Chờ hoàn tiền</span></c:when>
                                    <c:when test="${booking.trangThai == 'DA_HOAN_TIEN'}"><span class="status-badge status-badge-info"><i class="fa-solid fa-money-bill-transfer"></i> Đã hoàn tiền</span></c:when>
                                    <c:otherwise><span class="status-badge status-badge-gray">${booking.trangThai}</span></c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty recentBookings}">
                        <tr><td colspan="5" class="table-empty"><i class="fa-solid fa-inbox"></i>Không có đơn hàng nào gần đây.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<div class="dashboard-grid-charts mt-4" style="display:grid; grid-template-columns: 1fr 1fr; gap:1.5rem;">
    <!-- Top Selling Tours -->
    <div class="admin-card">
        <div class="admin-card-header">
            <h6 class="admin-card-title">
                <i class="fa-solid fa-fire text-danger"></i>
                Top 5 Tour Bán Chạy Nhất
            </h6>
        </div>
        <div class="admin-table-wrapper" style="border:none; border-radius:0; box-shadow:none;">
            <table class="admin-table">
                <thead>
                    <tr>
                        <th>Tên Tour</th>
                        <th>Giá Tour</th>
                        <th>Số lượng Đơn</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="tour" items="${topTours}">
                        <tr>
                            <td>
                                <div class="table-name" style="font-size:0.84rem;">${tour.tenTour}</div>
                            </td>
                            <td class="table-price">
                                <fmt:formatNumber value="${tour.giaTour}" type="currency" currencySymbol="₫" maxFractionDigits="0" />
                            </td>
                            <td>
                                <span class="badge bg-success" style="font-size: 0.8rem; border-radius: 4px; padding: 4px 8px;">
                                    ${tour.soChoDaDat} đơn
                                </span>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty topTours}">
                        <tr><td colspan="3" class="table-empty">Chưa có dữ liệu Tour bán chạy.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Upcoming Tours -->
    <div class="admin-card">
        <div class="admin-card-header">
            <h6 class="admin-card-title">
                <i class="fa-solid fa-calendar-day text-primary"></i>
                Tour Sắp Khởi Hành
            </h6>
        </div>
        <div class="admin-table-wrapper" style="border:none; border-radius:0; box-shadow:none;">
            <table class="admin-table">
                <thead>
                    <tr>
                        <th>Tên Tour</th>
                        <th>Khởi hành</th>
                        <th>Số chỗ</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="tour" items="${upcomingTours}">
                        <tr>
                            <td>
                                <div class="table-name" style="font-size:0.84rem;">${tour.tenTour}</div>
                            </td>
                            <td style="font-size:0.8rem;"><fmt:formatDate value="${tour.ngayKhoiHanh}" pattern="dd/MM/yyyy"/></td>
                            <td>
                                <div class="progress" style="height: 14px; min-width: 80px; position: relative;">
                                    <c:set var="percent" value="${((tour.tongSoCho - tour.soChoConLai) / tour.tongSoCho) * 100}" />
                                    <div class="progress-bar ${percent >= 100 ? 'bg-danger' : (percent > 80 ? 'bg-warning' : 'bg-primary')}" 
                                         role="progressbar" 
                                         style="width: ${percent}%;"></div>
                                    <span style="position: absolute; width: 100%; text-align: center; color: #000; font-size: 0.7rem; font-weight: bold; line-height: 14px; text-shadow: 0 0 2px #fff;">
                                        ${tour.tongSoCho - tour.soChoConLai}/${tour.tongSoCho}
                                    </span>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty upcomingTours}">
                        <tr><td colspan="3" class="table-empty">Chưa có Tour sắp khởi hành.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<!-- Close admin-content, admin-main-wrapper -->
    </div><!-- /.admin-content -->
</div><!-- /.admin-main-wrapper -->

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
    // Sidebar Toggle
    function toggleSidebar() {
        const sidebar = document.getElementById('adminSidebar');
        const overlay = document.getElementById('sidebarOverlay');
        sidebar.classList.toggle('show');
        overlay.classList.toggle('d-none');
    }

    document.addEventListener("DOMContentLoaded", function() {
        let pending  = parseInt("${statusStats['CHO_XAC_NHAN']  != null ? statusStats['CHO_XAC_NHAN']  : 0}", 10);
        let confirmed= parseInt("${statusStats['DA_XAC_NHAN']   != null ? statusStats['DA_XAC_NHAN']   : 0}", 10);
        let paid     = parseInt("${statusStats['DA_THANH_TOAN'] != null ? statusStats['DA_THANH_TOAN'] : 0}", 10);
        let completed= parseInt("${statusStats['HOAN_THANH']    != null ? statusStats['HOAN_THANH']    : 0}", 10);
        let cancelled= parseInt("${statusStats['DA_HUY']        != null ? statusStats['DA_HUY']        : 0}", 10);
        let refunding= parseInt("${statusStats['CHO_HOAN_TIEN'] != null ? statusStats['CHO_HOAN_TIEN'] : 0}", 10);
        let refunded = parseInt("${statusStats['DA_HOAN_TIEN']  != null ? statusStats['DA_HOAN_TIEN']  : 0}", 10);
        
        let confirmedTotal = confirmed + paid;
        let cancelledTotal = cancelled + refunding + refunded;

        const ctx = document.getElementById('bookingStatusChart');
        if(ctx) {
            new Chart(ctx, {
                type: 'doughnut',
                data: {
                    labels: ['Chờ xác nhận', 'Đã xác nhận', 'Hoàn thành', 'Đã hủy/Hoàn tiền'],
                    datasets: [{
                        data: [pending, confirmedTotal, completed, cancelledTotal],
                        backgroundColor: ['#f59e0b', '#3b82f6', '#22c55e', '#ef4444'],
                        borderWidth: 2,
                        borderColor: '#fff',
                        hoverOffset: 8
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: true,
                    plugins: {
                        legend: {
                            display: false
                        }
                    },
                    cutout: '68%'
                }
            });

            // Custom HTML Legend
            const legendContainer = document.getElementById('bookingChartLegend');
            const labels = ['Chờ xác nhận', 'Đã xác nhận', 'Hoàn thành', 'Đã hủy/Hoàn tiền'];
            const colors = ['#f59e0b', '#3b82f6', '#22c55e', '#ef4444'];
            let legendHtml = '<div style="display:inline-flex; flex-direction:column; align-items:flex-start; gap:10px;">';
            for(let i=0; i<labels.length; i++) {
                legendHtml += '<div style="display:flex; align-items:center; gap:10px;">' +
                              '<span style="display:inline-block; width:12px; height:12px; border-radius:50%; background-color:' + colors[i] + ';"></span>' +
                              '<span style="font-size:0.85rem; color:#555; font-weight:500;">' + labels[i] + '</span>' +
                              '</div>';
            }
            legendHtml += '</div>';
            if(legendContainer) legendContainer.innerHTML = legendHtml;
        }
    });
</script>
</body>
</html>
