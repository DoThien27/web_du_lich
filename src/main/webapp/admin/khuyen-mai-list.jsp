<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/admin/includes/header.jsp" />

<!-- Page Header -->
<div class="page-header">
    <h1 class="page-title">
        <div class="page-title-icon"><i class="fa-solid fa-tag"></i></div>
        Quản lý Khuyến Mãi
    </h1>
    <div class="page-actions">
        <a href="${pageContext.request.contextPath}/admin/khuyen-mai?action=export${not empty keyword ? '&keyword=' += keyword : ''}${not empty status ? '&status=' += status : ''}" class="btn-admin-success">
            <i class="fa-solid fa-file-arrow-down"></i> Xuất Excel
        </a>
        <a href="${pageContext.request.contextPath}/admin/khuyen-mai?action=add" class="btn-admin-primary">
            <i class="fa-solid fa-plus"></i> Thêm mã mới
        </a>
    </div>
</div>

<!-- Alerts -->
<c:if test="${not empty param.msg}">
    <c:choose>
        <c:when test="${param.msg == 'saved' || param.msg == 'success'}"><div class="admin-alert admin-alert-success"><i class="fa-solid fa-circle-check"></i> Lưu khuyến mãi thành công!</div></c:when>
        <c:when test="${param.msg == 'deleted'}"><div class="admin-alert admin-alert-warning"><i class="fa-solid fa-triangle-exclamation"></i> Đã xóa mã khuyến mãi.</div></c:when>
        <c:when test="${param.msg == 'toggled'}"><div class="admin-alert admin-alert-info"><i class="fa-solid fa-circle-info"></i> Đã cập nhật trạng thái.</div></c:when>
        <c:otherwise><div class="admin-alert admin-alert-danger"><i class="fa-solid fa-circle-xmark"></i> Có lỗi xảy ra, vui lòng thử lại.</div></c:otherwise>
    </c:choose>
</c:if>

<!-- Filter Panel -->
<div class="filter-panel">
    <form action="${pageContext.request.contextPath}/admin/khuyen-mai" method="get" class="row g-2 align-items-center">
        <div class="col-md-5">
            <input type="text" name="keyword" class="form-control" placeholder="🔍  Tìm theo Mã KM hoặc Tên KM..." value="${keyword}">
        </div>
        <div class="col-md-3">
            <select name="status" class="form-select">
                <option value="">— Tất cả trạng thái —</option>
                <option value="HOAT_DONG" ${status == 'HOAT_DONG' ? 'selected' : ''}>Hoạt động</option>
                <option value="DUNG" ${status == 'DUNG' ? 'selected' : ''}>Tạm dừng</option>
            </select>
        </div>
        <div class="col-md-4" style="display:flex; gap:0.5rem;">
            <button type="submit" class="btn-admin-primary"><i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm</button>
            <a href="${pageContext.request.contextPath}/admin/khuyen-mai" class="btn-admin-outline"><i class="fa-solid fa-xmark"></i> Xóa lọc</a>
        </div>
    </form>
</div>

<!-- Data Table -->
<div class="admin-table-wrapper">
    <table class="admin-table">
        <thead>
            <tr>
                <th>Mã KM</th>
                <th>Tên chương trình</th>
                <th>Loại giảm</th>
                <th>Giá trị</th>
                <th>Hạng áp dụng</th>
                <th>Thời hạn</th>
                <th>Đã dùng</th>
                <th>Trạng thái</th>
                <th class="text-center">Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="km" items="${khuyenMaiList}">
                <tr>
                    <td><code class="table-id" style="font-size:0.82rem;">${km.maKm}</code></td>
                    <td class="table-name">${km.tenKm}</td>
                    <td>
                        <c:choose>
                            <c:when test="${km.loaiGiam == 'PHAN_TRAM'}"><span class="status-badge status-badge-info"><i class="fa-solid fa-percent"></i> Phần trăm</span></c:when>
                            <c:otherwise><span class="status-badge status-badge-warning"><i class="fa-solid fa-dong-sign"></i> Số tiền</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="fw-bold" style="color:var(--success);">
                        <c:choose>
                            <c:when test="${km.loaiGiam == 'PHAN_TRAM'}">${km.giaTri}%</c:when>
                            <c:otherwise><fmt:formatNumber value="${km.giaTri}" type="number" groupingUsed="true"/>₫</c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${km.hangApDung == 'TAT_CA'}"><span class="tier-badge tier-none">Tất cả</span></c:when>
                            <c:when test="${km.hangApDung == 'BAC'}"><span class="tier-badge tier-silver">🥈 Bạc</span></c:when>
                            <c:when test="${km.hangApDung == 'VANG'}"><span class="tier-badge tier-gold">🥇 Vàng</span></c:when>
                            <c:when test="${km.hangApDung == 'KIM_CUONG'}"><span class="tier-badge tier-diamond">💎 Kim Cương</span></c:when>
                        </c:choose>
                    </td>
                    <td style="font-size:0.82rem;">
                        <fmt:formatDate value="${km.ngayBatDau}" pattern="dd/MM/yyyy"/> – <fmt:formatDate value="${km.ngayKetThuc}" pattern="dd/MM/yyyy"/>
                    </td>
                    <td>
                        <span class="status-badge status-badge-primary">${km.soLanDaDung} / ${km.soLanSuDungToiDa == 0 ? '∞' : km.soLanSuDungToiDa}</span>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${km.trangThai == 'HOAT_DONG'}"><span class="status-badge status-badge-success"><i class="fa-solid fa-circle-dot"></i> Hoạt động</span></c:when>
                            <c:otherwise><span class="status-badge status-badge-danger"><i class="fa-solid fa-circle-xmark"></i> Đã tắt</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <div style="display:flex; gap:0.35rem; justify-content:center; flex-wrap:wrap;">
                            <a href="${pageContext.request.contextPath}/admin/users?tier=${km.hangApDung == 'TAT_CA' ? '' : km.hangApDung}" class="btn-action btn-action-info" title="Xem KH thuộc hạng được áp dụng">
                                <i class="fa-solid fa-users"></i>
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/bookings?promoCode=${km.maKm}" class="btn-action btn-action-success" title="Xem các đơn đặt tour đã dùng KM này">
                                <i class="fa-solid fa-list-check"></i>
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/khuyen-mai?action=edit&id=${km.id}" class="btn-action btn-action-edit" title="Sửa">
                                <i class="fa-solid fa-pen"></i>
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/khuyen-mai?action=toggle&id=${km.id}" class="btn-action btn-action-warning" title="${km.trangThai == 'HOAT_DONG' ? 'Tắt' : 'Bật'}">
                                <i class="fa-solid ${km.trangThai == 'HOAT_DONG' ? 'fa-toggle-on' : 'fa-toggle-off'}"></i>
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/khuyen-mai?action=delete&id=${km.id}" class="btn-action btn-action-danger" onclick="return confirm('Xóa mã này?')" title="Xóa">
                                <i class="fa-solid fa-trash"></i>
                            </a>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty khuyenMaiList}">
                <tr><td colspan="9" class="table-empty"><i class="fa-solid fa-tag"></i>Chưa có mã khuyến mãi nào.</td></tr>
            </c:if>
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
