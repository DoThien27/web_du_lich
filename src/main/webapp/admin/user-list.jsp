<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%-- Force Tomcat to recompile this file --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<jsp:include page="/admin/includes/header.jsp" />

<!-- Page Header -->
<div class="page-header">
    <h1 class="page-title">
        <div class="page-title-icon"><i class="fa-solid fa-users"></i></div>
        ${pageTitle != null ? pageTitle : 'Quản lý Người dùng'}
    </h1>
    <div class="page-actions">
        <button type="button" class="btn-admin-primary" data-bs-toggle="modal" data-bs-target="#userModal" onclick="resetUserModal()">
            <i class="fa-solid fa-plus"></i> Thêm mới
        </button>
        <c:set var="exportUrl" value="${pageContext.request.contextPath}/admin/users?action=export" />
        <c:if test="${not empty type}"><c:set var="exportUrl" value="${exportUrl}&type=${type}" /></c:if>
        <c:if test="${not empty keyword}"><c:set var="exportUrl" value="${exportUrl}&keyword=${keyword}" /></c:if>
        <c:if test="${not empty role}"><c:set var="exportUrl" value="${exportUrl}&role=${role}" /></c:if>
        <c:if test="${not empty tier}"><c:set var="exportUrl" value="${exportUrl}&tier=${tier}" /></c:if>
        <a href="${exportUrl}" class="btn-admin-success ms-2">
            <i class="fa-solid fa-file-arrow-down"></i> Xuất Excel
        </a>
    </div>
</div>

<!-- Alerts -->
<c:if test="${param.msg == 'role_updated'}">
    <div class="admin-alert admin-alert-success"><i class="fa-solid fa-circle-check"></i> Cập nhật quyền thành công!</div>
</c:if>
<c:if test="${param.msg == 'status_updated'}">
    <div class="admin-alert admin-alert-success"><i class="fa-solid fa-circle-check"></i> Cập nhật trạng thái người dùng thành công!</div>
</c:if>
<c:if test="${param.msg == 'tier_updated'}">
    <div class="admin-alert admin-alert-success"><i class="fa-solid fa-circle-check"></i> Cập nhật hạng thành viên thành công!</div>
</c:if>
<c:if test="${param.msg == 'deleted'}">
    <div class="admin-alert admin-alert-success"><i class="fa-solid fa-trash-check"></i> Đã xóa tài khoản thành công!</div>
</c:if>
<c:if test="${param.msg == 'error'}">
    <div class="admin-alert admin-alert-danger"><i class="fa-solid fa-circle-xmark"></i> Có lỗi xảy ra, vui lòng thử lại!</div>
</c:if>

<!-- Filter Panel -->
<div class="filter-panel">
    <form action="${pageContext.request.contextPath}/admin/users" method="get" class="row g-2 align-items-center">
        <c:if test="${not empty type}">
            <input type="hidden" name="type" value="${type}">
        </c:if>
        <div class="col-md-3">
            <input type="text" name="keyword" class="form-control" placeholder="🔍  Tìm tên, email, SĐT..." value="${keyword}">
        </div>
        
        <c:if test="${type != 'customer'}">
        <div class="col-md-2">
            <select name="role" class="form-select">
                <option value="">— Tất cả quyền —</option>
                <c:if test="${empty type}"><option value="CUSTOMER" ${role == 'CUSTOMER' ? 'selected' : ''}>Khách hàng</option></c:if>
                <option value="NHAN_VIEN" ${role == 'NHAN_VIEN' ? 'selected' : ''}>Nhân viên</option>
                <option value="TRUONG_PHONG" ${role == 'TRUONG_PHONG' ? 'selected' : ''}>Trưởng phòng</option>
                <option value="GIAM_DOC" ${role == 'GIAM_DOC' ? 'selected' : ''}>Giám đốc</option>
                <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>Admin</option>
            </select>
        </div>
        </c:if>
        
        <c:if test="${type != 'employee'}">
        <div class="col-md-2">
            <select name="tier" class="form-select">
                <option value="">— Tất cả hạng —</option>
                <option value="NONE" ${tier == 'NONE' ? 'selected' : ''}>Thành viên</option>
                <option value="BAC" ${tier == 'BAC' ? 'selected' : ''}>🥈 Bạc</option>
                <option value="VANG" ${tier == 'VANG' ? 'selected' : ''}>🥇 Vàng</option>
                <option value="KIM_CUONG" ${tier == 'KIM_CUONG' ? 'selected' : ''}>💎 Kim Cương</option>
            </select>
        </div>
        </c:if>
        
        <div class="col-md-5" style="display:flex; gap:0.5rem; flex-wrap:wrap;">
            <button type="submit" class="btn-admin-primary"><i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm</button>
            <a href="${pageContext.request.contextPath}/admin/users<c:if test="${not empty type}">?type=${type}</c:if>" class="btn-admin-outline"><i class="fa-solid fa-xmark"></i> Xóa lọc</a>
        </div>
    </form>
</div>

<!-- Data Table -->
<div class="admin-table-wrapper">
    <table class="admin-table">
        <thead>
            <tr>
                <th>ID</th>
                <th>Họ và Tên</th>
                <th>Email</th>
                <th>SĐT</th>
                <c:if test="${type != 'employee'}">
                <th>Hạng TV</th>
                <th>Chi tiêu</th>
                </c:if>
                <c:if test="${type != 'customer'}">
                <th>Vai trò</th>
                </c:if>
                <th>Trạng thái</th>
                <th class="text-end" style="padding-right:1.25rem;">Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="u" items="${users}">
                <tr>
                    <td class="table-id">#${u.id}</td>
                    <td>
                        <div style="display:flex; align-items:center; gap:0.6rem;">
                            <div class="user-avatar-circle">
                                <c:if test="${not empty u.hoTen}">${u.hoTen.substring(0,1).toUpperCase()}</c:if>
                            </div>
                            <span class="table-name" style="cursor:pointer; color:var(--primary-color);" onclick="document.getElementById('btnEdit_${u.id}').click()">${u.hoTen}</span>
                        </div>
                    </td>
                    <td style="font-size:0.84rem;">${u.email}</td>
                    <td style="font-size:0.84rem;">${u.soDienThoai}</td>

                    <!-- Hạng thành viên -->
                    <c:if test="${type != 'employee'}">
                    <td>
                        <c:choose>
                            <c:when test="${u.hangThanhVien == 'KIM_CUONG'}"><span class="tier-badge tier-diamond">💎 Kim Cương</span></c:when>
                            <c:when test="${u.hangThanhVien == 'VANG'}"><span class="tier-badge tier-gold">🥇 Vàng</span></c:when>
                            <c:when test="${u.hangThanhVien == 'BAC'}"><span class="tier-badge tier-silver">🥈 Bạc</span></c:when>
                            <c:otherwise><span class="tier-badge tier-none">👤 Thành viên</span></c:otherwise>
                        </c:choose>
                        <c:if test="${type == 'customer'}">
                        <form action="${pageContext.request.contextPath}/admin/users" method="post" class="d-flex mt-1" style="gap:0.3rem;">
                            <input type="hidden" name="action" value="update_tier">
                            <input type="hidden" name="userId" value="${u.id}">
                            <c:if test="${not empty type}"><input type="hidden" name="type" value="${type}"></c:if>
                            <select name="tier" class="form-select form-select-sm" style="width:100px; font-size:0.77rem;">
                                <option value="NONE" ${u.hangThanhVien == 'NONE' ? 'selected' : ''}>Thành viên</option>
                                <option value="BAC" ${u.hangThanhVien == 'BAC' ? 'selected' : ''}>Bạc</option>
                                <option value="VANG" ${u.hangThanhVien == 'VANG' ? 'selected' : ''}>Vàng</option>
                                <option value="KIM_CUONG" ${u.hangThanhVien == 'KIM_CUONG' ? 'selected' : ''}>Kim Cương</option>
                            </select>
                            <button type="submit" class="btn-action btn-action-edit" title="Lưu hạng"><i class="fa-solid fa-save"></i></button>
                        </form>
                        </c:if>
                    </td>

                    <!-- Tổng chi tiêu -->
                    <td style="font-size:0.84rem; color:var(--text-secondary);">
                        <fmt:formatNumber value="${u.tongChiTieu}" type="number" groupingUsed="true" />₫
                    </td>
                    </c:if>

                    <!-- Vai trò -->
                    <c:if test="${type != 'customer'}">
                    <td>
                        <div style="font-size:0.85rem; font-weight:500;">
                            <c:choose>
                                <c:when test="${u.vaiTro == 'ADMIN'}"><span class="badge bg-danger">Admin</span></c:when>
                                <c:when test="${u.vaiTro == 'GIAM_DOC'}"><span class="badge bg-warning text-dark">Giám đốc</span></c:when>
                                <c:when test="${u.vaiTro == 'TRUONG_PHONG'}"><span class="badge bg-primary">Trưởng phòng</span></c:when>
                                <c:when test="${u.vaiTro == 'NHAN_VIEN'}"><span class="badge bg-info text-dark">Nhân viên</span></c:when>
                                <c:otherwise><span class="badge bg-secondary">Khách hàng</span></c:otherwise>
                            </c:choose>
                            <c:if test="${not empty u.phongBan && u.phongBan != 'NONE'}">
                                <br><small class="text-muted">
                                    <c:choose>
                                        <c:when test="${u.phongBan == 'TOUR'}">Phòng Tour</c:when>
                                        <c:when test="${u.phongBan == 'SALE'}">Phòng Sale</c:when>
                                        <c:when test="${u.phongBan == 'CSKH'}">Phòng CSKH</c:when>
                                        <c:when test="${u.phongBan == 'KE_TOAN'}">Phòng Kế toán</c:when>
                                        <c:when test="${u.phongBan == 'NHAN_SU'}">Phòng Nhân sự</c:when>
                                        <c:otherwise>P. ${u.phongBan}</c:otherwise>
                                    </c:choose>
                                </small>
                            </c:if>
                        </div>
                    </td>
                    </c:if>

                    <!-- Trạng thái -->
                    <td>
                        <span class="status-badge ${u.trangThai == 'HOAT_DONG' ? 'status-badge-success' : 'status-badge-danger'}">
                            <i class="fa-solid ${u.trangThai == 'HOAT_DONG' ? 'fa-circle-dot' : 'fa-circle-xmark'}"></i>
                            ${u.trangThai == 'HOAT_DONG' ? 'Hoạt động' : 'Bị khóa'}
                        </span>
                    </td>

                    <!-- Thao tác -->
                    <td class="text-end" style="padding-right:1rem; white-space:nowrap;">
                        <button type="button" class="btn-action btn-action-edit me-1" id="btnEdit_${u.id}"
                            data-id="${u.id}" data-hoten="${fn:escapeXml(u.hoTen)}" data-email="${u.email}" 
                            data-sdt="${u.soDienThoai}" data-diachi="${fn:escapeXml(u.diaChi)}" data-vaitro="${u.vaiTro}" 
                            data-phongban="${u.phongBan}" data-hangtv="${u.hangThanhVien}" data-trangthai="${u.trangThai}" 
                            data-gioitinh="${u.gioiTinh}" data-ngaysinh="${u.ngaySinh}" 
                            onclick="editUser(this)" 
                            title="Sửa">
                            <i class="fa-solid fa-pen"></i>
                        </button>
                        
                        <c:if test="${u.id != sessionScope.user.id}">
                            <form action="${pageContext.request.contextPath}/admin/users" method="post" class="d-inline">
                                <input type="hidden" name="action" value="toggle_status">
                                <input type="hidden" name="userId" value="${u.id}">
                                <c:if test="${not empty type}"><input type="hidden" name="type" value="${type}"></c:if>
                                <button type="submit" class="btn-action ${u.trangThai == 'HOAT_DONG' ? 'btn-action-danger' : 'btn-action-success'}"
                                    onclick="return confirm('Bạn có chắc muốn ${u.trangThai == 'HOAT_DONG' ? 'khóa' : 'mở khóa'} tài khoản này?');" title="${u.trangThai == 'HOAT_DONG' ? 'Khóa' : 'Mở khóa'}">
                                    <i class="fa-solid ${u.trangThai == 'HOAT_DONG' ? 'fa-lock' : 'fa-lock-open'}"></i>
                                </button>
                            </form>
                            
                            <form action="${pageContext.request.contextPath}/admin/users" method="post" class="d-inline ms-1">
                                <input type="hidden" name="action" value="${sessionScope.user.vaiTro == 'ADMIN' ? 'delete_user' : 'lock_user'}">
                                <input type="hidden" name="userId" value="${u.id}">
                                <c:if test="${not empty type}"><input type="hidden" name="type" value="${type}"></c:if>
                                <button type="submit" class="btn-action btn-action-danger" 
                                        onclick="return confirm('${sessionScope.user.vaiTro == 'ADMIN' ? 'Bạn có chắc chắn muốn xóa vĩnh viễn tài khoản này? Thao tác này không thể hoàn tác!' : 'Bạn không có quyền Admin. Tài khoản này sẽ chuyển sang trạng thái KHÓA thay vì xóa. Bạn có đồng ý không?'}');" 
                                        title="${sessionScope.user.vaiTro == 'ADMIN' ? 'Xóa vĩnh viễn' : 'Xóa (Khóa tài khoản)'}">
                                    <i class="fa-solid fa-trash"></i>
                                </button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty users}">
                <tr><td colspan="9" class="table-empty"><i class="fa-solid fa-users"></i>Không tìm thấy người dùng nào.</td></tr>
            </c:if>
        </tbody>
    </table>
</div>

    </div><!-- /.admin-content -->
</div><!-- /.admin-main-wrapper -->

<!-- User Modal (Thêm/Sửa) -->
<div class="modal fade" id="userModal" tabindex="-1" aria-labelledby="userModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content">
            <form action="${pageContext.request.contextPath}/admin/users" method="post">
                <input type="hidden" name="action" value="save_user">
                <input type="hidden" name="userId" id="modalUserId">
                <c:if test="${not empty type}"><input type="hidden" name="type" value="${type}"></c:if>
                
                <div class="modal-header">
                    <h5 class="modal-title" id="userModalLabel">Thêm mới ${type == 'customer' ? 'Khách hàng' : 'Nhân viên'}</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="form-label">Họ và tên *</label>
                            <input type="text" class="form-control" name="hoTen" id="modalHoTen" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Email (Tên đăng nhập) *</label>
                            <input type="email" class="form-control" name="email" id="modalEmail" required>
                        </div>
                        
                        <div class="col-md-6">
                            <label class="form-label">Số điện thoại *</label>
                            <input type="text" class="form-control" name="soDienThoai" id="modalSdt" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Mật khẩu <small class="text-muted">(Bỏ trống nếu không đổi)</small></label>
                            <input type="password" class="form-control" name="matKhau" id="modalMatKhau">
                        </div>
                        
                        <div class="col-md-6">
                            <label class="form-label">Ngày sinh</label>
                            <input type="date" class="form-control" name="ngaySinh" id="modalNgaySinh">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Giới tính</label>
                            <select class="form-select" name="gioiTinh" id="modalGioiTinh">
                                <option value="NAM">Nam</option>
                                <option value="NU">Nữ</option>
                                <option value="KHAC">Khác</option>
                            </select>
                        </div>
                        
                        <div class="col-12">
                            <label class="form-label">Địa chỉ</label>
                            <input type="text" class="form-control" name="diaChi" id="modalDiaChi">
                        </div>

                        <hr class="mt-4 mb-2">
                        
                        <c:if test="${type != 'customer'}">
                            <div class="col-md-6">
                                <label class="form-label">Vai trò *</label>
                                <select class="form-select" name="vaiTro" id="modalVaiTro" required ${sessionScope.user.vaiTro == 'TRUONG_PHONG' ? 'disabled' : ''}>
                                    <option value="NHAN_VIEN">Nhân viên</option>
                                    <option value="TRUONG_PHONG">Trưởng phòng</option>
                                    <c:if test="${sessionScope.user.vaiTro == 'ADMIN' || sessionScope.user.vaiTro == 'GIAM_DOC'}">
                                        <option value="GIAM_DOC">Giám đốc</option>
                                        <option value="ADMIN">Admin</option>
                                    </c:if>
                                </select>
                                <c:if test="${sessionScope.user.vaiTro == 'TRUONG_PHONG'}">
                                    <input type="hidden" name="vaiTro" value="NHAN_VIEN">
                                </c:if>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">Phòng ban</label>
                                <select class="form-select" name="phongBan" id="modalPhongBan" ${sessionScope.user.vaiTro == 'TRUONG_PHONG' ? 'disabled' : ''}>
                                    <option value="NONE">Không PB</option>
                                    <option value="TOUR">Phòng Tour</option>
                                    <option value="SALE">Phòng Sale</option>
                                    <option value="CSKH">Phòng CSKH</option>
                                    <option value="KE_TOAN">Phòng Kế toán</option>
                                    <option value="NHAN_SU">Phòng Nhân sự</option>
                                </select>
                            </div>
                            

                        </c:if>
                        
                        <c:if test="${type == 'customer'}">
                            <input type="hidden" name="vaiTro" value="CUSTOMER">
                            <div class="col-md-6">
                                <label class="form-label">Hạng thành viên</label>
                                <select class="form-select" name="hangThanhVien" id="modalHangTV">
                                    <option value="NONE">Thành viên (Mặc định)</option>
                                    <option value="BAC">Bạc</option>
                                    <option value="VANG">Vàng</option>
                                    <option value="KIM_CUONG">Kim Cương</option>
                                </select>
                            </div>
                        </c:if>
                        
                        <div class="col-md-6">
                            <label class="form-label">Trạng thái</label>
                            <select class="form-select" name="trangThai" id="modalTrangThai">
                                <option value="HOAT_DONG">Hoạt động</option>
                                <option value="KHOA">Khóa</option>
                            </select>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy</button>
                    <button type="submit" class="btn btn-primary"><i class="fa-solid fa-save"></i> Lưu thông tin</button>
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

function resetUserModal() {
    var modalType = '${type}';
    document.getElementById('userModalLabel').innerText = 'Thêm mới ' + (modalType === 'customer' ? 'Khách hàng' : 'Nhân viên');
    document.getElementById('modalUserId').value = '';
    document.getElementById('modalHoTen').value = '';
    document.getElementById('modalEmail').value = '';
    document.getElementById('modalSdt').value = '';
    document.getElementById('modalMatKhau').value = '';
    document.getElementById('modalDiaChi').value = '';
    document.getElementById('modalNgaySinh').value = '';
    document.getElementById('modalGioiTinh').value = 'NAM';
    
    if(document.getElementById('modalVaiTro')) document.getElementById('modalVaiTro').value = 'NHAN_VIEN';
    if(document.getElementById('modalPhongBan')) document.getElementById('modalPhongBan').value = 'NONE';
    if(document.getElementById('modalHangTV')) document.getElementById('modalHangTV').value = 'NONE';
    document.getElementById('modalTrangThai').value = 'HOAT_DONG';
}

function editUser(btn) {
    var id = btn.getAttribute('data-id');
    var hoTen = btn.getAttribute('data-hoten');
    var email = btn.getAttribute('data-email');
    var sdt = btn.getAttribute('data-sdt');
    var diaChi = btn.getAttribute('data-diachi');
    var vaiTro = btn.getAttribute('data-vaitro');
    var phongBan = btn.getAttribute('data-phongban');
    var hangTV = btn.getAttribute('data-hangtv');
    var trangThai = btn.getAttribute('data-trangthai');
    var gioiTinh = btn.getAttribute('data-gioitinh');
    var ngaySinh = btn.getAttribute('data-ngaysinh');

    resetUserModal();
    document.getElementById('userModalLabel').innerText = 'Sửa thông tin ' + hoTen;
    
    document.getElementById('modalUserId').value = id;
    document.getElementById('modalHoTen').value = hoTen;
    document.getElementById('modalEmail').value = email;
    document.getElementById('modalSdt').value = sdt;
    document.getElementById('modalDiaChi').value = diaChi;
    
    if (ngaySinh) document.getElementById('modalNgaySinh').value = ngaySinh;
    if (gioiTinh) document.getElementById('modalGioiTinh').value = gioiTinh;
    
    if(document.getElementById('modalVaiTro') && vaiTro) document.getElementById('modalVaiTro').value = vaiTro;
    if(document.getElementById('modalPhongBan') && phongBan) document.getElementById('modalPhongBan').value = phongBan;
    if(document.getElementById('modalHangTV') && hangTV) document.getElementById('modalHangTV').value = hangTV;
    if(trangThai) document.getElementById('modalTrangThai').value = trangThai;
    
    var myModal = new bootstrap.Modal(document.getElementById('userModal'));
    myModal.show();
}
</script>
</body>
</html>
