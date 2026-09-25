<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/includes/header.jsp" />

<section class="py-5 mt-5">
    <div class="container">
        <div class="text-center mb-5">
            <h2 class="fw-bold text-primary">Thanh Toán An Toàn</h2>
            <p class="text-muted">Hoàn tất đặt tour bằng cách chọn phương thức thanh toán dưới đây</p>
        </div>
        
        <div class="row justify-content-center">
            <div class="col-lg-5 mb-4">
                <div class="card border-0 shadow-sm rounded-4 h-100 p-4 bg-light">
                    <h5 class="fw-bold mb-4 border-bottom pb-3">Chi tiết đơn hàng</h5>
                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">Mã đơn:</span>
                        <span class="fw-bold">${booking.maDonHang}</span>
                    </div>
                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">Số lượng người:</span>
                        <span class="fw-bold">${booking.soLuongNguoi}</span>
                    </div>
                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">Ngày đặt:</span>
                        <span class="fw-bold">${booking.ngayDat}</span>
                    </div>
                    <hr>
                    <div class="d-flex justify-content-between align-items-center mt-3">
                        <span class="fw-bold fs-5">Tổng tiền:</span>
                        <span class="fs-4 fw-bold text-danger">
                            <fmt:formatNumber value="${booking.tongTien}" type="currency" currencySymbol="₫" maxFractionDigits="0" />
                        </span>
                    </div>
                </div>
            </div>
            
            <div class="col-lg-6">
                <div class="card border-0 shadow-sm rounded-4 p-4">
                    <h5 class="fw-bold mb-4">Phương thức thanh toán (Mockup)</h5>
                    
                    <ul class="nav nav-pills mb-4 nav-justified" id="paymentTab" role="tablist">
                        <li class="nav-item" role="presentation">
                            <button class="nav-link active rounded-pill fw-bold" id="qr-tab" data-bs-toggle="tab" data-bs-target="#qr-tab-pane" type="button" role="tab">Chuyển khoản VietQR</button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link rounded-pill fw-bold" id="card-tab" data-bs-toggle="tab" data-bs-target="#card-tab-pane" type="button" role="tab">Thẻ tín dụng</button>
                        </li>
                    </ul>
                    
                    <div class="tab-content" id="paymentTabContent">
                        <!-- VietQR Tab -->
                        <div class="tab-pane fade show active text-center" id="qr-tab-pane" role="tabpanel">
                            <p class="text-muted mb-3">Mở ứng dụng ngân hàng và quét mã để thanh toán</p>
                            <!-- Mockup QR -->
                            <img src="https://upload.wikimedia.org/wikipedia/commons/d/d0/QR_code_for_mobile_English_Wikipedia.svg" alt="QR Code" style="width: 200px; height: 200px;" class="mb-3">
                            <p class="fw-bold">Nội dung: THANHTOAN ${booking.maDonHang}</p>
                            
                            <form action="${pageContext.request.contextPath}/customer/payment" method="post" class="mt-4">
                                <input type="hidden" name="bookingId" value="${booking.id}">
                                <input type="hidden" name="soTien" value="${booking.tongTien}">
                                <input type="hidden" name="phuongThuc" value="VIETQR">

                                <button type="submit" class="btn btn-success w-100 py-3 rounded-pill fw-bold"><i class="fa-solid fa-check-circle me-2"></i>Tôi đã chuyển khoản</button>
                            </form>
                        </div>
                        
                        <!-- Credit Card Tab -->
                        <div class="tab-pane fade" id="card-tab-pane" role="tabpanel">
                            <form action="${pageContext.request.contextPath}/customer/payment" method="post">
                                <input type="hidden" name="bookingId" value="${booking.id}">
                                <input type="hidden" name="soTien" value="${booking.tongTien}">
                                <input type="hidden" name="phuongThuc" value="CREDIT_CARD">
                                
                                <div class="mb-3">
                                    <label class="form-label">Tên trên thẻ</label>
                                    <input type="text" class="form-control" placeholder="NGUYEN VAN A" value="NGUYEN VAN A">
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Số thẻ</label>
                                    <input type="text" class="form-control" placeholder="0000 0000 0000 0000" value="4123 4567 8901 2345">
                                </div>
                                <div class="row">
                                    <div class="col-6 mb-3">
                                        <label class="form-label">Ngày hết hạn</label>
                                        <input type="text" class="form-control" placeholder="MM/YY" value="12/28">
                                    </div>
                                    <div class="col-6 mb-4">
                                        <label class="form-label">CVV</label>
                                        <input type="text" class="form-control" placeholder="123" value="123">
                                    </div>
                                </div>
                                <button type="submit" class="btn btn-primary-custom w-100 py-3 fw-bold">Thanh Toán <fmt:formatNumber value="${booking.tongTien}" type="currency" currencySymbol="₫" maxFractionDigits="0" /></button>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<jsp:include page="/includes/footer.jsp" />
