<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/admin/includes/header.jsp" />

<!-- Page Header -->
<div class="page-header">
    <h1 class="page-title">
        <div class="page-title-icon"><i class="fa-solid fa-headset"></i></div>
        Quản lý Liên Hệ & Hỗ Trợ
    </h1>
    <div class="page-actions">
        <a href="${pageContext.request.contextPath}/admin/contacts?action=export${not empty keyword ? '&keyword=' += keyword : ''}${not empty status ? '&status=' += status : ''}" class="btn-admin-success">
            <i class="fa-solid fa-file-arrow-down"></i> Xuất Excel
        </a>
    </div>
</div>

<!-- Alerts -->
<c:if test="${param.msg == 'replied'}">
    <div class="admin-alert admin-alert-success"><i class="fa-solid fa-circle-check"></i> Đã gửi phản hồi thành công!</div>
</c:if>
<c:if test="${param.error == '1'}">
    <div class="admin-alert admin-alert-danger"><i class="fa-solid fa-circle-xmark"></i> Có lỗi xảy ra trong quá trình gửi phản hồi.</div>
</c:if>

<!-- Filter Panel -->
<div class="filter-panel">
    <form action="${pageContext.request.contextPath}/admin/contacts" method="get" class="row g-2 align-items-center">
        <div class="col-md-5">
            <input type="text" name="keyword" class="form-control" placeholder="🔍  Tìm theo Tên hoặc Email..." value="${keyword}">
        </div>
        <div class="col-md-3">
            <select name="status" class="form-select">
                <option value="">— Tất cả trạng thái —</option>
                <option value="CHO_PHAN_HOI" ${status == 'CHO_PHAN_HOI' ? 'selected' : ''}>Chờ phản hồi</option>
                <option value="DA_PHAN_HOI" ${status == 'DA_PHAN_HOI' ? 'selected' : ''}>Đã phản hồi</option>
            </select>
        </div>
        <div class="col-md-4" style="display:flex; gap:0.5rem;">
            <button type="submit" class="btn-admin-primary"><i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm</button>
            <a href="${pageContext.request.contextPath}/admin/contacts" class="btn-admin-outline"><i class="fa-solid fa-xmark"></i> Xóa lọc</a>
        </div>
    </form>
</div>

<!-- Data Table -->
<div class="admin-table-wrapper">
    <table class="admin-table">
        <thead>
            <tr>
                <th>Ngày gửi</th>
                <th>Khách hàng</th>
                <th>Chủ đề</th>
                <th>Trạng thái</th>
                <th class="text-end" style="padding-right:1.25rem;">Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${empty contacts}">
                    <tr><td colspan="5" class="table-empty"><i class="fa-solid fa-headset"></i>Không có yêu cầu liên hệ nào.</td></tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="c" items="${contacts}">
                        <tr>
                            <td>
                                <div class="fw-bold" style="font-size:0.84rem;"><fmt:formatDate value="${c.ngayGui}" pattern="dd/MM/yyyy"/></div>
                                <span class="table-sub"><fmt:formatDate value="${c.ngayGui}" pattern="HH:mm"/></span>
                            </td>
                            <td>
                                <div class="table-name">${c.hoTen}</div>
                                <span class="table-sub">${c.email}</span>
                            </td>
                            <td class="fw-bold" style="font-size:0.84rem; color:var(--text-primary);">${c.tieuDe}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${c.trangThai == 'DA_PHAN_HOI'}"><span class="status-badge status-badge-success"><i class="fa-solid fa-check"></i> Đã phản hồi</span></c:when>
                                    <c:otherwise><span class="status-badge status-badge-warning"><i class="fa-solid fa-clock"></i> Đang chờ</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td class="text-end" style="padding-right:1rem;">
                                <button type="button" class="btn-action btn-action-info" data-bs-toggle="modal" data-bs-target="#replyModal${c.id}">
                                    <i class="fa-solid fa-eye"></i> Chi tiết / Phản hồi
                                </button>
                            </td>
                        </tr>

                        <!-- Modal — giữ nguyên form action/name/method -->
                        <div class="modal fade" id="replyModal${c.id}" tabindex="-1">
                            <div class="modal-dialog modal-dialog-centered modal-lg">
                                <div class="modal-content" style="border-radius:14px; border:none;">
                                    <div class="modal-header" style="border-bottom:1px solid var(--card-border);">
                                        <h5 class="modal-title fw-bold" style="color:var(--primary);"><i class="fa-solid fa-message me-2"></i>Chi tiết Liên hệ #${c.id}</h5>
                                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                                    </div>
                                    <form action="${pageContext.request.contextPath}/admin/contacts" method="post">
                                        <input type="hidden" name="action" value="reply">
                                        <input type="hidden" name="id" value="${c.id}">
                                        <div class="modal-body text-start p-4">
                                            <div class="row mb-3">
                                                <div class="col-md-6">
                                                    <label class="admin-form-label">Người gửi</label>
                                                    <p class="mb-0 fw-bold">${c.hoTen} <c:if test="${not empty c.taiKhoanId}"><span class="status-badge status-badge-info" style="font-size:0.7rem;">Đã đăng nhập</span></c:if></p>
                                                    <small class="text-muted">${c.email}</small>
                                                </div>
                                                <div class="col-md-6">
                                                    <label class="admin-form-label">Thời gian gửi</label>
                                                    <p class="mb-0"><fmt:formatDate value="${c.ngayGui}" pattern="dd/MM/yyyy HH:mm:ss"/></p>
                                                </div>
                                            </div>
                                            <div class="mb-3 p-3 rounded" style="background:#f8fafc; border:1px solid var(--card-border);">
                                                <h6 class="fw-bold mb-2">Chủ đề: ${c.tieuDe}</h6>
                                                <p class="mb-0" style="white-space: pre-wrap; font-size:0.875rem;">${c.noiDung}</p>
                                            </div>
                                            <hr>
                                            <h6 class="fw-bold mb-3"><i class="fa-solid fa-reply me-2" style="color:var(--primary);"></i>Phản hồi của Admin</h6>
                                            <c:choose>
                                                <c:when test="${c.trangThai == 'DA_PHAN_HOI'}">
                                                    <div class="p-3 rounded" style="background:#f0fdf4; border:1px solid #bbf7d0; margin-bottom:0.75rem;">
                                                        <p class="mb-0" style="white-space: pre-wrap; font-size:0.875rem;">${c.phanHoiCuaAdmin}</p>
                                                    </div>
                                                    <small class="text-muted"><i class="fa-solid fa-clock me-1"></i>Đã phản hồi lúc: <fmt:formatDate value="${c.ngayPhanHoi}" pattern="dd/MM/yyyy HH:mm:ss"/></small>
                                                </c:when>
                                                <c:otherwise>
                                                    <textarea class="admin-form-control" name="replyMessage" rows="5" placeholder="Nhập câu trả lời để phản hồi lại khách hàng..." required></textarea>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                        <div class="modal-footer" style="border-top:1px solid var(--card-border);">
                                            <button type="button" class="btn-admin-outline" data-bs-dismiss="modal">Đóng</button>
                                            <c:if test="${c.trangThai == 'CHO_PHAN_HOI'}">
                                                <button type="submit" class="btn-admin-primary"><i class="fa-solid fa-paper-plane me-1"></i> Gửi phản hồi</button>
                                            </c:if>
                                        </div>
                                    </form>
                                </div>
                            </div>
                        </div>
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
