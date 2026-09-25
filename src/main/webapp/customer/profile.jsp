<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/includes/header.jsp" />

<section class="py-5 mt-5">
    <div class="container mt-4">
        <div class="row">
            <div class="col-lg-3 mb-4">
                <div class="card border-0 shadow-sm rounded-4">
                    <div class="card-body p-4 text-center">
                        <div class="bg-primary text-white rounded-circle d-flex align-items-center justify-content-center mx-auto mb-3" style="width: 80px; height: 80px; font-size: 2rem;">
                            <i class="fa-solid fa-user"></i>
                        </div>
                        <h5 class="fw-bold mb-1">${sessionScope.user.hoTen}</h5>
                        <p class="text-muted small mb-3">${sessionScope.user.email}</p>
                        
                        <div class="mb-3">
                            <c:choose>
                                <c:when test="${sessionScope.user.hangThanhVien == 'KIM_CUONG'}">
                                    <span class="badge rounded-pill bg-info text-dark px-3 py-2 fw-bold shadow-sm"><i class="fa-solid fa-gem text-primary"></i> Thành viên Kim Cương</span>
                                </c:when>
                                <c:when test="${sessionScope.user.hangThanhVien == 'VANG'}">
                                    <span class="badge rounded-pill bg-warning text-dark px-3 py-2 fw-bold shadow-sm"><i class="fa-solid fa-medal text-danger"></i> Thành viên Vàng</span>
                                </c:when>
                                <c:when test="${sessionScope.user.hangThanhVien == 'BAC'}">
                                    <span class="badge rounded-pill bg-secondary text-white px-3 py-2 fw-bold shadow-sm"><i class="fa-solid fa-award"></i> Thành viên Bạc</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge rounded-pill bg-light text-dark border px-3 py-2 fw-bold shadow-sm"><i class="fa-regular fa-user"></i> Khách hàng mới</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="small text-start px-2">
                            <div class="d-flex justify-content-between mb-1">
                                <span class="text-muted">Tổng chi tiêu:</span>
                                <span class="fw-bold text-success"><fmt:formatNumber value="${sessionScope.user.tongChiTieu != null ? sessionScope.user.tongChiTieu : 0}" type="currency" currencySymbol="₫" maxFractionDigits="0" /></span>
                            </div>
                        </div>
                        
                        <hr class="my-4">
                        
                        <div class="nav flex-column nav-pills text-start" id="v-pills-tab" role="tablist" aria-orientation="vertical">
                            <a class="nav-link active" id="v-pills-profile-tab" data-bs-toggle="pill" href="#v-pills-profile" role="tab" aria-controls="v-pills-profile" aria-selected="true">
                                <i class="fa-solid fa-id-card me-2"></i> Hồ sơ
                            </a>
                            <a class="nav-link" id="v-pills-password-tab" data-bs-toggle="pill" href="#v-pills-password" role="tab" aria-controls="v-pills-password" aria-selected="false">
                                <i class="fa-solid fa-lock me-2"></i> Đổi mật khẩu
                            </a>
                        </div>
                    </div>
                </div>
            </div>
            
            <div class="col-lg-9">
                <div class="card border-0 shadow-sm rounded-4">
                    <div class="card-body p-5">
                        
                        <c:if test="${param.msg == 'info_updated'}">
                            <div class="alert alert-success">Cập nhật thông tin thành công!</div>
                        </c:if>
                        <c:if test="${param.msg == 'password_updated'}">
                            <div class="alert alert-success">Đổi mật khẩu thành công!</div>
                        </c:if>
                        <c:if test="${param.error == 'wrong_password'}">
                            <div class="alert alert-danger">Mật khẩu hiện tại không chính xác!</div>
                        </c:if>
                        <c:if test="${param.error == 'update_failed'}">
                            <div class="alert alert-danger">Cập nhật thất bại. Vui lòng thử lại!</div>
                        </c:if>

                        <div class="tab-content" id="v-pills-tabContent">
                            <!-- Profile Tab -->
                            <div class="tab-pane fade show active" id="v-pills-profile" role="tabpanel" aria-labelledby="v-pills-profile-tab">
                                <h4 class="fw-bold mb-4">Thông tin hồ sơ</h4>
                                <form action="${pageContext.request.contextPath}/customer/profile" method="post" enctype="multipart/form-data">
                                    <input type="hidden" name="action" value="update_info">
                                    
                                    <div class="row">
                                        <div class="col-md-8">
                                            <div class="mb-3">
                                                <label class="form-label text-muted">Email (Không thể thay đổi)</label>
                                                <input type="email" class="form-control bg-light" value="${sessionScope.user.email}" readonly>
                                            </div>
                                            
                                            <div class="mb-3">
                                                <label class="form-label fw-bold">Họ và tên</label>
                                                <input type="text" class="form-control" name="hoTen" value="${sessionScope.user.hoTen}" required>
                                            </div>
                                            
                                            <div class="row">
                                                <div class="col-md-6 mb-3">
                                                    <label class="form-label fw-bold">Số điện thoại</label>
                                                    <input type="text" class="form-control" name="soDienThoai" value="${sessionScope.user.soDienThoai}" required>
                                                </div>
                                                <div class="col-md-6 mb-3">
                                                    <label class="form-label fw-bold">CCCD / CMND</label>
                                                    <input type="text" class="form-control" name="cccd" value="${sessionScope.user.cccd}">
                                                </div>
                                            </div>

                                            <div class="row">
                                                <div class="col-md-6 mb-3">
                                                    <label class="form-label fw-bold">Giới tính</label>
                                                    <select class="form-select" name="gioiTinh">
                                                        <option value="">Chọn giới tính</option>
                                                        <option value="NAM" ${sessionScope.user.gioiTinh == 'NAM' ? 'selected' : ''}>Nam</option>
                                                        <option value="NU" ${sessionScope.user.gioiTinh == 'NU' ? 'selected' : ''}>Nữ</option>
                                                        <option value="KHAC" ${sessionScope.user.gioiTinh == 'KHAC' ? 'selected' : ''}>Khác</option>
                                                    </select>
                                                </div>
                                                <div class="col-md-6 mb-3">
                                                    <label class="form-label fw-bold">Ngày sinh</label>
                                                    <input type="date" class="form-control" name="ngaySinh" value="${sessionScope.user.ngaySinh}">
                                                </div>
                                            </div>
                                            
                                            <div class="mb-4">
                                                <label class="form-label fw-bold">Địa chỉ</label>
                                                <input type="text" class="form-control" name="diaChi" value="${sessionScope.user.diaChi}">
                                            </div>
                                        </div>
                                        <div class="col-md-4 text-center">
                                            <div class="mb-3">
                                                <label class="form-label fw-bold">Ảnh đại diện</label>
                                                <div class="mb-2">
                                                    <img src="${not empty sessionScope.user.avatar ? sessionScope.user.avatar : 'https://placehold.co/150x150?text=No+Avatar'}" alt="Avatar" class="img-thumbnail rounded-circle" style="width: 150px; height: 150px; object-fit: cover;">
                                                </div>
                                                <input type="file" class="form-control form-control-sm" name="avatarFile" accept="image/*">
                                                <input type="hidden" name="avatar" value="${sessionScope.user.avatar}">
                                            </div>
                                        </div>
                                    </div>
                                    
                                    <button type="submit" class="btn btn-primary-custom px-5 py-2">Lưu Thay Đổi</button>
                                </form>
                            </div>
                            
                            <!-- Password Tab -->
                            <div class="tab-pane fade" id="v-pills-password" role="tabpanel" aria-labelledby="v-pills-password-tab">
                                <h4 class="fw-bold mb-4">Đổi mật khẩu</h4>
                                <form action="${pageContext.request.contextPath}/customer/profile" method="post">
                                    <input type="hidden" name="action" value="change_password">
                                    
                                    <div class="mb-3">
                                        <label class="form-label fw-bold">Mật khẩu hiện tại</label>
                                        <input type="password" class="form-control" name="currentPassword" required>
                                    </div>
                                    
                                    <div class="mb-3">
                                        <label class="form-label fw-bold">Mật khẩu mới</label>
                                        <input type="password" class="form-control" name="newPassword" required minlength="6">
                                    </div>
                                    
                                    <button type="submit" class="btn btn-primary-custom px-5 py-2 mt-2">Đổi Mật Khẩu</button>
                                </form>
                            </div>
                        </div>
                        
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<jsp:include page="/includes/footer.jsp" />
