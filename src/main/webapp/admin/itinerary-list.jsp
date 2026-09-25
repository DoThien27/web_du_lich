<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/admin/includes/header.jsp" />

<!-- Page Header -->
<div class="page-header">
    <h1 class="page-title" style="white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 70%;">
        <div class="page-title-icon"><i class="fa-solid fa-map-location-dot"></i></div>
        Lịch trình Tour: ${tour.tenTour}
    </h1>
    <div class="page-actions">
        <a href="${pageContext.request.contextPath}/admin/itineraries?action=new&tourId=${tour.id}" class="btn-admin-primary">
            <i class="fa-solid fa-plus"></i> Thêm Lịch Trình
        </a>
        <a href="${pageContext.request.contextPath}/admin/tours" class="btn-admin-outline">
            <i class="fa-solid fa-arrow-left"></i> Quay lại
        </a>
    </div>
</div>

<!-- Alerts -->
<c:if test="${param.msg == 'added'}">
    <div class="admin-alert admin-alert-success"><i class="fa-solid fa-circle-check"></i> Thêm lịch trình thành công!</div>
</c:if>
<c:if test="${param.msg == 'updated'}">
    <div class="admin-alert admin-alert-info"><i class="fa-solid fa-circle-info"></i> Cập nhật lịch trình thành công!</div>
</c:if>
<c:if test="${param.msg == 'deleted'}">
    <div class="admin-alert admin-alert-warning"><i class="fa-solid fa-triangle-exclamation"></i> Đã xóa lịch trình.</div>
</c:if>

<!-- Data Table -->
<div class="admin-table-wrapper">
    <table class="admin-table">
        <thead>
            <tr>
                <th style="width: 100px;">Ngày thứ</th>
                <th>Tiêu đề</th>
                <th>Địa điểm</th>
                <th>Thời gian</th>
                <th style="width: 120px;" class="text-end">Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${empty itineraries}">
                    <tr>
                        <td colspan="5" class="table-empty">
                            <i class="fa-solid fa-map-location-dot"></i>
                            Chưa có lịch trình nào cho tour này.
                        </td>
                    </tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="i" items="${itineraries}">
                        <tr>
                            <td class="fw-bold" style="color:var(--primary);">Ngày ${i.ngayThu}</td>
                            <td class="fw-bold text-dark">${i.tieuDe}</td>
                            <td>${i.diaDiem}</td>
                            <td><span class="status-badge status-info"><i class="fa-regular fa-clock me-1"></i>${i.thoiGian}</span></td>
                            <td class="text-end">
                                <a href="${pageContext.request.contextPath}/admin/itineraries?action=edit&id=${i.id}&tourId=${tour.id}" class="btn-action btn-action-edit">Sửa</a>
                                <a href="${pageContext.request.contextPath}/admin/itineraries?action=delete&id=${i.id}&tourId=${tour.id}" class="btn-action btn-action-delete" onclick="return confirm('Bạn có chắc muốn xóa lịch trình này?');">Xóa</a>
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
