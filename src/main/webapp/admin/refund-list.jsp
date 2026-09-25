<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/admin/includes/header.jsp" />

<!-- Page Header -->
<div class="page-header">
    <h1 class="page-title">
        <div class="page-title-icon"><i class="fa-solid fa-rotate-left"></i></div>
        Quản lý Hoàn Hủy
    </h1>
    <div class="page-actions">
        <a href="${pageContext.request.contextPath}/admin/refunds?action=export${not empty keyword ? '&keyword=' += keyword : ''}${not empty status ? '&status=' += status : ''}${not empty fromDate ? '&fromDate=' += fromDate : ''}${not empty toDate ? '&toDate=' += toDate : ''}" class="btn-admin-success">
            <i class="fa-solid fa-file-arrow-down"></i> Xuất Excel
        </a>
    </div>
</div>

<!-- Alerts -->
<c:if test="${param.msg == 'approved' || param.msg == 'processed'}">
    <div class="admin-alert admin-alert-success"><i class="fa-solid fa-circle-check"></i> Đã duyệt hoàn tiền thành công!</div>
</c:if>
<c:if test="${param.msg == 'rejected'}">
    <div class="admin-alert admin-alert-warning"><i class="fa-solid fa-triangle-exclamation"></i> Đã từ chối hoàn tiền!</div>
</c:if>
<c:if test="${param.msg == 'error'}">
    <div class="admin-alert admin-alert-danger"><i class="fa-solid fa-circle-xmark"></i> Có lỗi xảy ra, vui lòng thử lại!</div>
</c:if>

<!-- Filter Panel -->
<div class="filter-panel">
    <form action="${pageContext.request.contextPath}/admin/refunds" method="get">
        <div class="row g-2 mb-2">
            <div class="col-md-8">
                <input type="text" name="keyword" class="form-control" placeholder="🔍  Tìm theo Mã đơn hàng..." value="${keyword}">
            </div>
            <div class="col-md-4">
                <select name="status" class="form-select">
                    <option value="">— Tất cả trạng thái —</option>
                    <option value="CHO_XU_LY" ${status == 'CHO_XU_LY' ? 'selected' : ''}>Chờ xử lý</option>
                    <option value="DA_DUYET" ${status == 'DA_DUYET' ? 'selected' : ''}>Đã duyệt</option>
                    <option value="TU_CHOI" ${status == 'TU_CHOI' ? 'selected' : ''}>Từ chối</option>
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
                <a href="${pageContext.request.contextPath}/admin/refunds" class="btn-admin-outline"><i class="fa-solid fa-xmark"></i> Xóa lọc</a>
            </div>
        </div>
    </form>
</div>

<!-- Data Table -->
<div class="admin-table-wrapper">
    <table class="admin-table">
        <thead>
            <tr>
                <th>ID Đơn</th>
                <th>Ngày yêu cầu</th>
                <th>Lý do hủy</th>
                <th>Số tiền hoàn (₫)</th>
                <th>Trạng thái</th>
                <th class="text-end" style="padding-right:1.25rem;">Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${empty refunds}">
                    <tr><td colspan="6" class="table-empty"><i class="fa-solid fa-rotate-left"></i>Không có yêu cầu hoàn tiền nào.</td></tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="r" items="${refunds}">
                        <tr>
                            <td class="table-id">#${r.datTourId}</td>
                            <td style="font-size:0.84rem;">${r.ngayYeuCau}</td>
                            <td style="font-size:0.84rem; max-width:200px;">${r.lyDo}</td>
                            <td class="table-price">
                                <fmt:formatNumber value="${r.soTienHoan}" type="currency" currencySymbol="" maxFractionDigits="0" />₫
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${r.trangThaiHoan == 'CHO_XU_LY'}"><span class="status-badge status-badge-warning"><i class="fa-solid fa-clock"></i> Chờ xử lý</span></c:when>
                                    <c:when test="${r.trangThaiHoan == 'DA_DUYET'}"><span class="status-badge status-badge-success"><i class="fa-solid fa-check"></i> Đã duyệt</span></c:when>
                                    <c:when test="${r.trangThaiHoan == 'TU_CHOI'}"><span class="status-badge status-badge-danger"><i class="fa-solid fa-xmark"></i> Từ chối</span></c:when>
                                    <c:otherwise><span class="status-badge status-badge-gray">${r.trangThaiHoan}</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td class="text-end" style="padding-right:1rem;">
                                <c:if test="${r.trangThaiHoan == 'CHO_XU_LY'}">
                                    <!-- Duyệt form — giữ nguyên action/name -->
                                    <form action="${pageContext.request.contextPath}/admin/refunds" method="post" class="d-inline">
                                        <input type="hidden" name="action" value="process">
                                        <input type="hidden" name="refundId" value="${r.id}">
                                        <input type="hidden" name="bookingId" value="${r.datTourId}">
                                        <button type="submit" class="btn-action btn-action-success" onclick="return confirm('Duyệt hoàn tiền cho đơn này?');"><i class="fa-solid fa-check"></i> Duyệt</button>
                                    </form>
                                    <button type="button" class="btn-action btn-action-danger ms-1" onclick="showRejectModal(${r.id}, ${r.datTourId})"><i class="fa-solid fa-xmark"></i> Từ chối</button>
                                </c:if>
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

<!-- Reject Modal — giữ nguyên toàn bộ form structure -->
<div class="modal fade" id="rejectModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content" style="border-radius:12px; border:none;">
            <div class="modal-header" style="border-radius:12px 12px 0 0;">
                <h5 class="modal-title fw-bold text-danger"><i class="fa-solid fa-xmark me-2"></i>Từ chối hoàn tiền</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/refunds" method="post">
                <input type="hidden" name="action" value="reject">
                <input type="hidden" name="refundId" id="rejectRefundId">
                <input type="hidden" name="bookingId" id="rejectBookingId">
                <div class="modal-body">
                    <label class="admin-form-label">Lý do từ chối</label>
                    <textarea class="admin-form-control" name="ghiChu" rows="3" required placeholder="Nhập lý do từ chối..."></textarea>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn-admin-outline" data-bs-dismiss="modal">Đóng</button>
                    <button type="submit" class="btn-admin-primary" style="background: linear-gradient(135deg,#dc2626,#b91c1c);">Xác nhận từ chối</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
function toggleSidebar() {
    const sidebar = document.getElementById('adminSidebar');
    const overlay = document.getElementById('sidebarOverlay');
    sidebar.classList.toggle('show');
    overlay.classList.toggle('d-none');
}
function showRejectModal(refundId, bookingId) {
    document.getElementById('rejectRefundId').value = refundId;
    document.getElementById('rejectBookingId').value = bookingId;
    new bootstrap.Modal(document.getElementById('rejectModal')).show();
}
</script>
</body>
</html>
