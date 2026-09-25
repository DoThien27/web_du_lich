<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/admin/includes/header.jsp" />

<div class="page-header">
    <h1 class="page-title">
        <div class="page-title-icon"><i class="fa-solid fa-money-bill-wave"></i></div>
        Lịch sử Thanh toán
    </h1>
    <div class="page-actions">
        <a href="${pageContext.request.contextPath}/admin/payments?action=export${not empty keyword ? '&keyword=' += keyword : ''}${not empty status ? '&status=' += status : ''}${not empty fromDate ? '&fromDate=' += fromDate : ''}${not empty toDate ? '&toDate=' += toDate : ''}" class="btn-admin-success">
            <i class="fa-solid fa-file-arrow-down"></i> Xuất Excel
        </a>
    </div>
</div>

<div class="filter-panel">
    <form action="${pageContext.request.contextPath}/admin/payments" method="get">
        <div class="row g-2 mb-2">
            <div class="col-md-8">
                <input type="text" name="keyword" class="form-control" placeholder="🔍  Tìm theo Mã đơn hàng..." value="${keyword}">
            </div>
            <div class="col-md-4">
                <select name="status" class="form-select">
                    <option value="">— Tất cả trạng thái —</option>
                    <option value="THANH_CONG" ${status == 'THANH_CONG' ? 'selected' : ''}>Thành công</option>
                    <option value="THAT_BAI" ${status == 'THAT_BAI' ? 'selected' : ''}>Thất bại</option>
                    <option value="CHO_THANH_TOAN" ${status == 'CHO_THANH_TOAN' ? 'selected' : ''}>Chờ thanh toán</option>
                </select>
            </div>
        </div>
        <div class="row g-2 align-items-center">
            <div class="col-md-4">
                <div class="input-group">
                    <span class="input-group-text bg-light text-muted border-end-0">Từ</span>
                    <input type="date" name="fromDate" class="form-control border-start-0" value="${fromDate}">
                </div>
            </div>
            <div class="col-md-4">
                <div class="input-group">
                    <span class="input-group-text bg-light text-muted border-end-0">Đến</span>
                    <input type="date" name="toDate" class="form-control border-start-0" value="${toDate}">
                </div>
            </div>
            <div class="col-md-4" style="display:flex; gap:0.5rem;">
                <button type="submit" class="btn-admin-primary flex-grow-1"><i class="fa-solid fa-magnifying-glass"></i> Tìm</button>
                <a href="${pageContext.request.contextPath}/admin/payments" class="btn-admin-outline"><i class="fa-solid fa-xmark"></i> Xóa lọc</a>
            </div>
        </div>
    </form>
</div>

<div class="admin-table-wrapper">
    <table class="admin-table">
        <thead>
            <tr>
                <th>Mã Giao dịch</th>
                <th>Mã Đơn Đặt Tour</th>
                <th>Phương thức</th>
                <th>Số tiền (₫)</th>
                <th>Ngày thanh toán</th>
                <th>Trạng thái</th>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${empty payments}">
                    <tr><td colspan="6" class="table-empty"><i class="fa-solid fa-money-bill-wave"></i>Chưa có giao dịch thanh toán nào.</td></tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="p" items="${payments}">
                        <tr>
                            <td class="table-id">TXN-${p.id}</td>
                            <td><a href="${pageContext.request.contextPath}/admin/bookings" style="color:var(--primary); font-weight:600;">#${p.datTourId}</a></td>
                            <td>
                                <c:choose>
                                    <c:when test="${p.phuongThuc == 'CREDIT_CARD'}"><span class="status-badge status-badge-primary"><i class="fa-solid fa-credit-card"></i> Thẻ tín dụng</span></c:when>
                                    <c:when test="${p.phuongThuc == 'VIETQR'}"><span class="status-badge status-badge-success"><i class="fa-solid fa-qrcode"></i> VietQR</span></c:when>
                                    <c:otherwise><span class="status-badge status-badge-gray">${p.phuongThuc}</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td class="fw-bold" style="color:var(--success);">
                                +<fmt:formatNumber value="${p.soTien}" type="currency" currencySymbol="" maxFractionDigits="0" />₫
                            </td>
                            <td style="font-size:0.84rem;">${p.ngayThanhToan}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${p.trangThaiThanhToan == 'THANH_CONG'}"><span class="status-badge status-badge-success"><i class="fa-solid fa-check"></i> Thành công</span></c:when>
                                    <c:when test="${p.trangThaiThanhToan == 'CHO_XU_LY'}"><span class="status-badge status-badge-warning"><i class="fa-solid fa-clock"></i> Chờ xử lý</span></c:when>
                                    <c:otherwise><span class="status-badge status-badge-danger"><i class="fa-solid fa-xmark"></i> Thất bại</span></c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </tbody>
    </table>
</div>

    </div><!-- /.admin-content -->
</div><!-- /.admin-main-wrapper -->

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
function toggleSidebar() {
    const sidebar = document.getElementById('adminSidebar');
    const overlay = document.getElementById('sidebarOverlay');
    sidebar.classList.toggle('show');
    overlay.classList.toggle('d-none');
}
</script>
</body>
</html>
