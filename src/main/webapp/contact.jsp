<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/includes/header.jsp" />

<!-- Standard Header Banner -->
<section class="position-relative text-center text-white d-flex align-items-center justify-content-center" style="height: 300px; margin-top: 76px; background: url('https://images.unsplash.com/photo-1524661135-423995f22d0b?q=80&w=1474&auto=format&fit=crop') center/cover no-repeat;">
    <!-- Overlay -->
    <div class="position-absolute top-0 start-0 w-100 h-100" style="background-color: rgba(15, 23, 42, 0.6);"></div>
    <div class="container position-relative z-index-1" data-aos="fade-down">
        <h1 class="display-5 fw-bold mb-3 text-white text-shadow">Liên Hệ Với Chúng Tôi</h1>
        <p class="lead mb-0 text-white-75">Chúng tôi luôn sẵn lòng lắng nghe và giải đáp mọi thắc mắc của bạn.</p>
    </div>
</section>

<section class="py-5 bg-light overflow-hidden">
    <div class="container py-3">
        <div class="row g-5">
            <!-- Left: Contact Info -->
            <div class="col-lg-5" data-aos="fade-right" data-aos-duration="1000">
                <div class="card border-0 shadow-sm rounded-4 p-4 h-100 contact-card-hover">
                    <h4 class="fw-bold mb-4">Thông tin liên hệ</h4>
                    
                    <ul class="list-unstyled mb-4 text-secondary">
                        <li class="mb-4 d-flex info-item">
                            <div class="bg-light rounded-circle d-flex align-items-center justify-content-center me-3 icon-wrap" style="width: 50px; height: 50px; flex-shrink: 0;">
                                <i class="fa-solid fa-location-dot text-primary fs-5"></i>
                            </div>
                            <div>
                                <strong class="d-block text-dark">Địa chỉ</strong>
                                Tòa nhà TourBooking, Số 1, Đường Lê Duẩn, Quận Hoàn Kiếm, Hà Nội
                            </div>
                        </li>
                        <li class="mb-4 d-flex info-item">
                            <div class="bg-light rounded-circle d-flex align-items-center justify-content-center me-3 icon-wrap" style="width: 50px; height: 50px; flex-shrink: 0;">
                                <i class="fa-solid fa-phone text-primary fs-5"></i>
                            </div>
                            <div>
                                <strong class="d-block text-dark">Điện thoại</strong>
                                1900 1234 - (024) 38 123 456
                            </div>
                        </li>
                        <li class="mb-4 d-flex info-item">
                            <div class="bg-light rounded-circle d-flex align-items-center justify-content-center me-3 icon-wrap" style="width: 50px; height: 50px; flex-shrink: 0;">
                                <i class="fa-solid fa-envelope text-primary fs-5"></i>
                            </div>
                            <div>
                                <strong class="d-block text-dark">Email</strong>
                                support@tourbooking.com
                            </div>
                        </li>
                    </ul>
                    
                    <h5 class="fw-bold mb-3 mt-auto pt-4 border-top">Mạng xã hội</h5>
                    <div class="d-flex gap-3">
                        <a href="#" class="btn btn-outline-primary rounded-circle d-flex align-items-center justify-content-center btn-social" style="width: 45px; height: 45px;"><i class="fa-brands fa-facebook-f"></i></a>
                        <a href="#" class="btn btn-outline-primary rounded-circle d-flex align-items-center justify-content-center btn-social" style="width: 45px; height: 45px;"><i class="fa-brands fa-instagram"></i></a>
                        <a href="#" class="btn btn-outline-primary rounded-circle d-flex align-items-center justify-content-center btn-social" style="width: 45px; height: 45px;"><i class="fa-brands fa-youtube"></i></a>
                        <a href="#" class="btn btn-outline-primary rounded-circle d-flex align-items-center justify-content-center btn-social" style="width: 45px; height: 45px;"><i class="fa-brands fa-tiktok"></i></a>
                    </div>
                </div>
            </div>
            
            <!-- Right: Contact Form -->
            <div class="col-lg-7" data-aos="fade-left" data-aos-duration="1000" data-aos-delay="200">
                <div class="card border-0 shadow-sm rounded-4 p-4 p-lg-5 h-100 contact-card-hover">
                    <h4 class="fw-bold mb-4">Gửi tin nhắn cho chúng tôi</h4>
                    
                    <c:if test="${not empty param.success}">
                        <div class="alert alert-success">Cảm ơn bạn đã liên hệ! Chúng tôi sẽ phản hồi trong thời gian sớm nhất. Bạn có thể theo dõi tại <a href="${pageContext.request.contextPath}/contact-history" class="alert-link">Lịch sử hỗ trợ</a>.</div>
                    </c:if>
                    <c:if test="${not empty param.error}">
                        <div class="alert alert-danger">Có lỗi xảy ra, vui lòng thử lại!</div>
                    </c:if>

                    <form action="${pageContext.request.contextPath}/contact" method="post">
                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label fw-bold">Họ và tên <span class="text-danger">*</span></label>
                                <input type="text" class="form-control bg-light border-0 input-focus" name="hoTen" value="${sessionScope.user != null ? sessionScope.user.hoTen : ''}" required>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label fw-bold">Email <span class="text-danger">*</span></label>
                                <input type="email" class="form-control bg-light border-0 input-focus" name="email" value="${sessionScope.user != null ? sessionScope.user.email : ''}" required>
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Chủ đề <span class="text-danger">*</span></label>
                            <input type="text" class="form-control bg-light border-0 input-focus" name="tieuDe" required>
                        </div>
                        <div class="mb-4">
                            <label class="form-label fw-bold">Nội dung <span class="text-danger">*</span></label>
                            <textarea class="form-control bg-light border-0 input-focus" name="noiDung" rows="5" required></textarea>
                        </div>
                        <button type="submit" class="btn btn-primary px-5 py-2 fw-bold rounded-pill btn-submit-hover">Gửi Tin Nhắn <i class="fa-solid fa-paper-plane ms-1"></i></button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</section>

<style>
/* Inline hover styles for contact page */
.contact-card-hover {
    transition: box-shadow 0.3s ease, transform 0.3s ease;
}
.contact-card-hover:hover {
    box-shadow: 0 15px 30px rgba(0,0,0,0.08) !important;
    transform: translateY(-5px);
}
.info-item .icon-wrap {
    transition: background-color 0.3s ease, transform 0.3s ease;
}
.info-item:hover .icon-wrap {
    background-color: var(--primary-color) !important;
    transform: scale(1.1);
}
.info-item:hover .icon-wrap i {
    color: white !important;
}
.btn-social {
    transition: transform 0.3s ease, background-color 0.3s ease;
}
.btn-social:hover {
    transform: translateY(-3px);
}
.input-focus {
    transition: box-shadow 0.3s ease, background-color 0.3s ease;
}
.input-focus:focus {
    background-color: white !important;
    box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.15) !important;
}
.btn-submit-hover {
    transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.btn-submit-hover:hover {
    transform: translateY(-2px);
    box-shadow: 0 5px 15px rgba(13, 110, 253, 0.3);
}
</style>

<jsp:include page="/includes/footer.jsp" />
