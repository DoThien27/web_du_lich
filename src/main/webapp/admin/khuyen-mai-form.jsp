<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/admin/includes/header.jsp" />

<div class="page-header">
    <h1 class="page-title">
        <div class="page-title-icon"><i class="fa-solid fa-tag"></i></div>
        <c:choose>
            <c:when test="${not empty khuyenMai}">Chỉnh sửa mã khuyến mãi</c:when>
            <c:otherwise>Tạo mã khuyến mãi mới</c:otherwise>
        </c:choose>
    </h1>
    <div class="page-actions">
        <a href="${pageContext.request.contextPath}/admin/khuyen-mai" class="btn-admin-outline">
            <i class="fa-solid fa-arrow-left"></i> Quay lại
        </a>
    </div>
</div>

<div class="admin-card border-0 shadow-sm rounded-4">
    <div class="admin-card-body p-4">
        <form action="${pageContext.request.contextPath}/admin/khuyen-mai" method="post">
            <input type="hidden" name="action" value="${not empty khuyenMai ? 'edit' : 'add'}">
            <input type="hidden" name="id" value="${khuyenMai.id}">

            <div class="row g-4">
                <div class="col-md-4">
                    <label class="admin-form-label fw-bold">Mã khuyến mãi *</label>
                    <input type="text" name="maKm" class="admin-form-control text-uppercase" 
                           value="${khuyenMai.maKm}" required 
                           ${not empty khuyenMai ? 'readonly' : ''}
                           placeholder="VD: SUMMER20" style="text-transform:uppercase;">
                    <small class="text-muted" style="font-size:0.75rem;">Chữ in hoa, không dấu, không khoảng trắng</small>
                </div>
                <div class="col-md-8">
                    <label class="admin-form-label fw-bold">Tên chương trình *</label>
                    <input type="text" name="tenKm" class="admin-form-control" value="${khuyenMai.tenKm}" required placeholder="VD: Khuyến mãi Hè 2026">
                </div>

                <div class="col-md-6">
                    <label class="admin-form-label fw-bold">Loại giảm giá *</label>
                    <select name="loaiGiam" class="form-select admin-form-control" id="loaiGiamSelect" onchange="toggleGiaTri()">
                        <option value="PHAN_TRAM" ${khuyenMai.loaiGiam == 'PHAN_TRAM' || empty khuyenMai ? 'selected' : ''}>% Phần trăm</option>
                        <option value="SO_TIEN" ${khuyenMai.loaiGiam == 'SO_TIEN' ? 'selected' : ''}>₫ Số tiền cố định</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="admin-form-label fw-bold">Giá trị giảm *</label>
                    <div class="input-group">
                        <input type="number" name="giaTri" class="form-control admin-form-control" value="${khuyenMai.giaTri}" required min="0" step="0.01">
                        <span class="input-group-text bg-light" id="loaiGiamUnit">%</span>
                    </div>
                </div>
                <div class="col-md-3" id="giamToiDaBlock">
                    <label class="admin-form-label fw-bold">Giảm tối đa (₫)</label>
                    <input type="number" name="giaTriGiamToiDa" class="admin-form-control" value="${khuyenMai.giaTriGiamToiDa}" min="0" placeholder="Để trống = không giới hạn">
                </div>

                <div class="col-md-3">
                    <label class="admin-form-label fw-bold">Hạng áp dụng *</label>
                    <select name="hangApDung" class="form-select admin-form-control">
                        <option value="TAT_CA" ${khuyenMai.hangApDung == 'TAT_CA' || empty khuyenMai ? 'selected' : ''}>Tất cả</option>
                        <option value="BAC" ${khuyenMai.hangApDung == 'BAC' ? 'selected' : ''}>Bạc</option>
                        <option value="VANG" ${khuyenMai.hangApDung == 'VANG' ? 'selected' : ''}>Vàng</option>
                        <option value="KIM_CUONG" ${khuyenMai.hangApDung == 'KIM_CUONG' ? 'selected' : ''}>Kim Cương</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="admin-form-label fw-bold">Số lần dùng tối đa</label>
                    <input type="number" name="soLanSuDungToiDa" class="admin-form-control" value="${khuyenMai.soLanSuDungToiDa}" min="0" placeholder="0 = không giới hạn">
                </div>
                <div class="col-md-3">
                    <label class="admin-form-label fw-bold">Ngày bắt đầu *</label>
                    <input type="date" name="ngayBatDau" class="admin-form-control" value="${khuyenMai.ngayBatDau}" required>
                </div>
                <div class="col-md-3">
                    <label class="admin-form-label fw-bold">Ngày kết thúc *</label>
                    <input type="date" name="ngayKetThuc" class="admin-form-control" value="${khuyenMai.ngayKetThuc}" required>
                </div>

                <div class="col-md-12">
                    <label class="admin-form-label fw-bold">Mô tả</label>
                    <textarea name="moTa" class="admin-form-control" rows="2" placeholder="Mô tả ngắn về chương trình...">${khuyenMai.moTa}</textarea>
                </div>
                <div class="col-md-4">
                    <label class="admin-form-label fw-bold">Trạng thái</label>
                    <select name="trangThai" class="form-select admin-form-control">
                        <option value="HOAT_DONG" ${khuyenMai.trangThai != 'TAT' ? 'selected' : ''}>Hoạt động</option>
                        <option value="TAT" ${khuyenMai.trangThai == 'TAT' ? 'selected' : ''}>Tắt</option>
                    </select>
                </div>
            </div>

            <div class="d-flex gap-2 mt-4 pt-3 border-top">
                <button type="submit" class="btn-admin-primary px-4 fw-bold">
                    <i class="fa-solid fa-floppy-disk"></i> Lưu khuyến mãi
                </button>
                <a href="${pageContext.request.contextPath}/admin/khuyen-mai" class="btn-admin-outline px-4">Hủy</a>
            </div>
        </form>
    </div>
</div>

<script>
function toggleGiaTri() {
    const loai = document.getElementById('loaiGiamSelect').value;
    document.getElementById('loaiGiamUnit').textContent = loai === 'PHAN_TRAM' ? '%' : '₫';
    document.getElementById('giamToiDaBlock').style.display = loai === 'PHAN_TRAM' ? '' : 'none';
}
document.addEventListener('DOMContentLoaded', toggleGiaTri);
</script>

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
