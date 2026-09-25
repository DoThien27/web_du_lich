<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page import="com.tourbooking.dao.TourDAO" %>
<%
    if (request.getAttribute("tourDAO") == null) {
        request.setAttribute("tourDAO", new TourDAO());
    }
%>

<jsp:include page="/includes/header.jsp" />

<section class="py-5 mt-5">
    <div class="container">
        <h2 class="fw-bold mb-4">Lịch sử đặt tour của tôi</h2>
        
        <c:if test="${param.msg == 'payment_success'}">
            <div class="alert alert-success alert-dismissible fade show">
                <i class="fa-solid fa-check-circle me-2"></i> Đã thanh toán chờ xác nhận. Chúng tôi sẽ kiểm tra và cập nhật sớm nhất!
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${param.msg == 'cancelled'}">
            <div class="alert alert-info alert-dismissible fade show">
                <i class="fa-solid fa-check-circle me-2"></i> Đã hủy đơn tour thành công.
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${param.msg == 'cancel_requested'}">
            <div class="alert alert-warning alert-dismissible fade show">
                <i class="fa-solid fa-clock me-2"></i> Yêu cầu hủy đã được gửi. Chúng tôi sẽ xử lý trong vòng 24 giờ.
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${param.msg == 'error'}">
            <div class="alert alert-danger alert-dismissible fade show">
                <i class="fa-solid fa-exclamation-circle me-2"></i> Có lỗi xảy ra, vui lòng thử lại.
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        
        <div class="card border-0 shadow-sm rounded-4">
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="bg-light">
                            <tr>
                                <th class="p-4">Mã đơn</th>
                                <th>Tên Tour</th>
                                <th>Khởi hành</th>
                                <th>Số lượng</th>
                                <th>Tổng tiền</th>
                                <th>Trạng thái</th>
                                <th class="p-4 text-end">Hành động</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty bookings}">
                                    <tr>
                                        <td colspan="7" class="text-center p-5 text-muted">Bạn chưa đặt tour nào.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="b" items="${bookings}">
                                        <tr>
                                            <td class="p-4 fw-bold text-primary">${b.maDonHang}</td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/tour-detail?id=${b.tourId}" class="text-decoration-none text-dark fw-bold">${b.tour.tenTour}</a>
                                            </td>
                                            <td>${b.tour.ngayKhoiHanh}</td>
                                            <td>${b.soLuongNguoi} người</td>
                                            <td class="fw-bold text-danger">
                                                <fmt:formatNumber value="${b.tongTien}" type="currency" currencySymbol="₫" maxFractionDigits="0" />
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${b.trangThai == 'CHO_XAC_NHAN'}">
                                                        <span class="badge bg-warning text-dark">Chờ thanh toán</span>
                                                    </c:when>
                                                    <c:when test="${b.trangThai == 'DA_THANH_TOAN'}">
                                                        <span class="badge text-dark" style="background-color: #e0f2fe; color: #0284c7 !important;">Đã thanh toán (Chờ xác nhận)</span>
                                                    </c:when>
                                                    <c:when test="${b.trangThai == 'DA_XAC_NHAN'}">
                                                        <span class="badge bg-success">Đặt tour thành công</span>
                                                    </c:when>
                                                    <c:when test="${b.trangThai == 'YEU_CAU_HUY'}">
                                                        <span class="badge bg-danger">Đang chờ hủy</span>
                                                    </c:when>
                                                    <c:when test="${b.trangThai == 'DA_HUY'}">
                                                        <span class="badge bg-secondary">Đã hủy</span>
                                                    </c:when>
                                                    <c:when test="${b.trangThai == 'DA_HOAN_TIEN'}">
                                                        <span class="badge bg-info text-dark">Đã hoàn tiền</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-info text-dark">${b.trangThai}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="p-4 text-end">
                                                <c:if test="${b.trangThai == 'CHO_XAC_NHAN'}">
                                                    <a href="${pageContext.request.contextPath}/customer/payment?bookingId=${b.id}" class="btn btn-sm btn-primary mt-2">Thanh toán ngay</a>
                                                </c:if>
                                                <c:if test="${b.trangThai == 'DA_XAC_NHAN' || b.trangThai == 'HOAN_THANH' || b.trangThai == 'DA_THANH_TOAN'}">
                                                    <button type="button" class="btn btn-sm btn-info mt-2 text-white" onclick="new bootstrap.Modal(document.getElementById('infoModal_${b.id}')).show()">Thông tin chuyến đi</button>
                                                </c:if>
                                                <c:if test="${b.trangThai == 'DA_XAC_NHAN' || b.trangThai == 'CHO_XAC_NHAN' || b.trangThai == 'DA_THANH_TOAN'}">
                                                    <%-- FIX: Gọi modal để nhập lý do hủy thay vì submit trực tiếp --%>
                                                    <button type="button" class="btn btn-sm btn-outline-danger mt-2" onclick="showCancelModal('${b.id}')">Hủy tour</button>
                                                </c:if>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</section>

<div class="modal fade" id="cancelModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold text-danger">Xác nhận hủy Tour</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/customer/cancel-booking" method="post">
                <div class="modal-body">
                    <p>Bạn có chắc chắn muốn gửi yêu cầu hủy cho đơn hàng này?</p>
                    <input type="hidden" name="bookingId" id="cancelBookingId">
                    <div class="mb-3">
                        <label class="form-label">Lý do hủy (tùy chọn)</label>
                        <textarea class="form-control" name="lyDo" rows="3"></textarea>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                    <button type="submit" class="btn btn-danger">Gửi yêu cầu hủy</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal Thông Tin Chuyến Đi -->
<c:forEach var="b" items="${bookings}">
    <c:if test="${b.trangThai == 'DA_XAC_NHAN' || b.trangThai == 'HOAN_THANH' || b.trangThai == 'DA_THANH_TOAN'}">
        <c:set var="fullTour" value="${tourDAO.getTourById(b.tourId)}" />
        <div class="modal fade" id="infoModal_${b.id}" tabindex="-1">
            <div class="modal-dialog modal-lg modal-dialog-centered">
                <div class="modal-content border-0 shadow-lg rounded-4 overflow-hidden">
                    <div class="modal-header bg-primary text-white border-0 py-3">
                        <h5 class="modal-title fw-bold mb-0"><i class="fa-solid fa-plane-departure me-2"></i> ${fullTour.tenTour}</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body p-4 bg-light">
                        <!-- Thẻ Tổng quan Đơn hàng -->
                        <div class="card border-0 shadow-sm rounded-4 mb-3">
                            <div class="card-body p-3">
                                <h6 class="fw-bold text-primary mb-3"><i class="fa-solid fa-receipt me-2"></i>Chi tiết Đơn hàng</h6>
                                <div class="row g-3">
                                    <div class="col-sm-6">
                                        <p class="mb-1 text-muted small">Mã đơn hàng</p>
                                        <p class="fw-bold mb-0 text-dark">${b.maDonHang}</p>
                                    </div>
                                    <div class="col-sm-6">
                                        <p class="mb-1 text-muted small">Khởi hành</p>
                                        <p class="fw-bold mb-0 text-success">${b.tour.ngayKhoiHanh}</p>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Thẻ Thông tin Hành khách -->
                        <div class="card border-0 shadow-sm rounded-4 mb-3">
                            <div class="card-body p-3">
                                <h6 class="fw-bold text-primary mb-3"><i class="fa-solid fa-users me-2"></i>Thông tin Hành khách</h6>
                                <div class="row g-3">
                                    <div class="col-sm-4">
                                        <p class="mb-1 text-muted small">Người đặt</p>
                                        <p class="fw-bold mb-0">${not empty b.hoTenNguoiDat ? b.hoTenNguoiDat : 'Chưa cập nhật'}</p>
                                    </div>
                                    <div class="col-sm-4">
                                        <p class="mb-1 text-muted small">Số điện thoại</p>
                                        <p class="fw-bold mb-0">${not empty b.sdtNguoiDat ? b.sdtNguoiDat : 'Chưa cập nhật'}</p>
                                    </div>
                                    <div class="col-sm-4">
                                        <p class="mb-1 text-muted small">Số lượng khách</p>
                                        <p class="fw-bold mb-0 text-info">${b.soLuongNguoi} người</p>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Thẻ Lịch trình & Phương tiện -->
                        <div class="card border-0 shadow-sm rounded-4 mb-3">
                            <div class="card-body p-3">
                                <h6 class="fw-bold text-primary mb-3"><i class="fa-solid fa-map-location-dot me-2"></i>Lịch trình & Dịch vụ</h6>
                                <div class="row g-3">
                                    <div class="col-sm-6">
                                        <p class="mb-1 text-muted small">Điểm khởi hành</p>
                                        <p class="fw-bold mb-0">${empty fullTour.diemKhoiHanh ? 'Đang cập nhật' : fullTour.diemKhoiHanh}</p>
                                    </div>
                                    <div class="col-sm-6">
                                        <p class="mb-1 text-muted small">Địa điểm tập trung</p>
                                        <p class="fw-bold mb-0">${empty fullTour.diaDiemTapTrung ? 'Đang cập nhật' : fullTour.diaDiemTapTrung}</p>
                                    </div>
                                    <div class="col-sm-6">
                                        <p class="mb-1 text-muted small">Phương tiện</p>
                                        <p class="fw-bold mb-0"><i class="fa-solid fa-bus me-1 text-secondary"></i> ${empty fullTour.phuongTien ? 'Đang cập nhật' : fullTour.phuongTien}</p>
                                    </div>
                                    <div class="col-sm-6">
                                        <p class="mb-1 text-muted small">Thông tin khách sạn</p>
                                        <p class="fw-bold mb-0"><i class="fa-solid fa-hotel me-1 text-secondary"></i> ${empty fullTour.thongTinKhachSan ? 'Đang cập nhật' : fullTour.thongTinKhachSan}</p>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Thẻ Chuyến bay -->
                        <c:if test="${not empty fullTour.cbDiMa || not empty fullTour.cbVeMa}">
                            <div class="card border-0 shadow-sm rounded-4">
                                <div class="card-body p-3">
                                    <h6 class="fw-bold text-primary mb-3"><i class="fa-solid fa-ticket me-2"></i>Thông tin Chuyến bay</h6>
                                    <div class="row g-3">
                                        <c:if test="${not empty fullTour.cbDiMa}">
                                            <div class="col-sm-6 border-end">
                                                <p class="mb-1 text-muted small">Chuyến bay đi</p>
                                                <p class="fw-bold mb-1 text-dark">${fullTour.cbDiMa}</p>
                                                <p class="small text-muted mb-0"><i class="fa-regular fa-clock me-1"></i> ${fullTour.cbDiGioDi} <i class="fa-solid fa-arrow-right mx-1"></i> ${fullTour.cbDiGioDen}</p>
                                            </div>
                                        </c:if>
                                        <c:if test="${not empty fullTour.cbVeMa}">
                                            <div class="col-sm-6">
                                                <p class="mb-1 text-muted small">Chuyến bay về</p>
                                                <p class="fw-bold mb-1 text-dark">${fullTour.cbVeMa}</p>
                                                <p class="small text-muted mb-0"><i class="fa-regular fa-clock me-1"></i> ${fullTour.cbVeGioDi} <i class="fa-solid fa-arrow-right mx-1"></i> ${fullTour.cbVeGioDen}</p>
                                            </div>
                                        </c:if>
                                    </div>
                                </div>
                            </div>
                        </c:if>
                    </div>
                    <div class="modal-footer border-0 bg-white">
                        <button type="button" class="btn btn-secondary px-4 rounded-pill" data-bs-dismiss="modal">Đóng</button>
                    </div>
                </div>
            </div>
        </div>
    </c:if>
</c:forEach>

<script>
    function showCancelModal(id) {
        document.getElementById('cancelBookingId').value = id;
        new bootstrap.Modal(document.getElementById('cancelModal')).show();
    }
</script>

<jsp:include page="/includes/footer.jsp" />
