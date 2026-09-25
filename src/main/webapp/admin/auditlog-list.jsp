<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/admin/includes/header.jsp" />

<div class="page-header">
    <h1 class="page-title">
        <div class="page-title-icon"><i class="fa-solid fa-clock-rotate-left"></i></div>
        Nhật ký Hệ thống
    </h1>
    <div class="page-actions">
        <a href="${pageContext.request.contextPath}/admin/audit-logs?action=export${not empty keyword ? '&keyword=' += keyword : ''}${not empty role ? '&role=' += role : ''}${not empty fromDate ? '&fromDate=' += fromDate : ''}${not empty toDate ? '&toDate=' += toDate : ''}" class="btn-admin-success">
            <i class="fa-solid fa-file-arrow-down"></i> Xuất Excel
        </a>
    </div>
</div>

<div class="filter-panel">
    <form action="${pageContext.request.contextPath}/admin/audit-logs" method="get">
        <div class="row g-2 mb-2">
            <div class="col-md-8">
                <input type="text" name="keyword" class="form-control" placeholder="🔍  Tìm theo Hành động hoặc Chi tiết..." value="${keyword}">
            </div>
            <div class="col-md-4">
                <select name="role" class="form-select">
                    <option value="">— Tất cả vai trò —</option>
                    <option value="SUPER_ADMIN" ${role == 'SUPER_ADMIN' ? 'selected' : ''}>SUPER_ADMIN</option>
                    <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                    <option value="STAFF" ${role == 'STAFF' ? 'selected' : ''}>STAFF</option>
                    <option value="CUSTOMER" ${role == 'CUSTOMER' ? 'selected' : ''}>CUSTOMER</option>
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
                <a href="${pageContext.request.contextPath}/admin/audit-logs" class="btn-admin-outline"><i class="fa-solid fa-xmark"></i> Xóa lọc</a>
            </div>
        </div>
    </form>
</div>

<div class="admin-table-wrapper">
    <table class="admin-table">
        <thead>
            <tr>
                <th>Thời gian</th>
                <th>Tài khoản</th>
                <th>Vai trò</th>
                <th>Hành động</th>
                <th>Chi tiết</th>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${empty logs}">
                    <tr><td colspan="5" class="table-empty"><i class="fa-solid fa-clock-rotate-left"></i>Chưa có bản ghi nhật ký nào.</td></tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="log" items="${logs}">
                        <tr>
                            <td style="font-size:0.8rem; white-space:nowrap;">${log.thoiGian}</td>
                            <td class="table-id">User #${log.taiKhoanId}</td>
                            <td>
                                <span class="status-badge ${log.vaiTro == 'SUPER_ADMIN' ? 'status-badge-purple' : (log.vaiTro == 'ADMIN' ? 'status-badge-danger' : (log.vaiTro == 'STAFF' ? 'status-badge-info' : 'status-badge-gray'))}">${log.vaiTro}</span>
                            </td>
                            <td><span class="fw-bold" style="color:var(--primary); font-size:0.84rem;">${log.hanhDong}</span></td>
                            <td style="font-size:0.82rem; color:var(--text-secondary);">${log.noiDungChiTiet}</td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </tbody>
    </table>
</div>

<!-- Phân trang — giữ nguyên toàn bộ logic -->
<c:if test="${totalPages > 1}">
    <nav aria-label="Page navigation" class="mt-4">
        <ul class="pagination justify-content-center" style="gap:0.25rem;">
            <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                <a class="page-link" href="${pageContext.request.contextPath}/admin/audit-logs?page=${currentPage - 1}" style="border-radius:6px;">Trước</a>
            </li>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <li class="page-item ${currentPage == i ? 'active' : ''}">
                    <a class="page-link" href="${pageContext.request.contextPath}/admin/audit-logs?page=${i}" style="border-radius:6px;">${i}</a>
                </li>
            </c:forEach>
            <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                <a class="page-link" href="${pageContext.request.contextPath}/admin/audit-logs?page=${currentPage + 1}" style="border-radius:6px;">Sau</a>
            </li>
        </ul>
    </nav>
</c:if>
<div class="text-center mt-2 mb-4" style="font-size:0.8rem; color:var(--text-muted);">
    Tổng cộng: <strong>${totalLogs}</strong> thao tác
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
