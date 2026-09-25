<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<jsp:include page="/includes/header.jsp" />

<!-- Standard Header Banner -->
<section class="position-relative text-center text-white d-flex align-items-center justify-content-center" style="height: 300px; margin-top: 76px; background: url('https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?q=80&w=2021&auto=format&fit=crop') center/cover no-repeat;">
    <!-- Overlay -->
    <div class="position-absolute top-0 start-0 w-100 h-100" style="background-color: rgba(15, 23, 42, 0.6);"></div>
    <div class="container position-relative z-index-1" data-aos="fade-down">
        <h1 class="display-5 fw-bold mb-3 text-white text-shadow">Về TourBooking</h1>
        <p class="lead mb-0 text-white-75">Hành trình vạn dặm bắt đầu từ một bước chân</p>
    </div>
</section>

<!-- Our Story Section -->
<section class="py-5 bg-light overflow-hidden">
    <div class="container py-3">
        <div class="row align-items-center">
            <!-- Left: Single Image -->
            <div class="col-lg-6 mb-4 mb-lg-0" data-aos="fade-right" data-aos-duration="1000">
                <img src="https://images.unsplash.com/photo-1522199755839-a2bacb67c546?q=80&w=1472&auto=format&fit=crop" 
                     class="img-fluid rounded-4 shadow-lg hover-zoom-img" alt="Our Story" style="transition: transform 0.5s ease;">
            </div>
            
            <!-- Right: Text Content -->
            <div class="col-lg-6 ps-lg-5" data-aos="fade-left" data-aos-duration="1000">
                <h3 class="fw-bold mb-4 text-primary">Câu Chuyện Của Chúng Tôi</h3>
                <p class="text-muted mb-4" style="line-height: 1.8;">
                    Được thành lập từ năm 2010, TourBooking không ngừng nỗ lực để cung cấp các dịch vụ du lịch trọn gói, chuyên nghiệp và đáng tin cậy nhất.
                </p>
                <p class="text-muted mb-4" style="line-height: 1.8;">
                    Với sứ mệnh kết nối con người với những vùng đất mới, chúng tôi luôn đặt sự an toàn, tiện nghi và cảm xúc của khách hàng lên hàng đầu. Hàng ngàn khách hàng đã tin tưởng và đồng hành cùng chúng tôi để viết nên những chương đẹp nhất trong cuộc đời họ.
                </p>
                <a href="${pageContext.request.contextPath}/tours" class="btn btn-outline-primary px-4 py-2 rounded-pill mt-2 hover-lift">Khám phá các tour</a>
            </div>
        </div>
    </div>
</section>

<!-- Core Values Section -->
<section class="py-5 overflow-hidden">
    <div class="container py-3">
        <div class="text-center mb-5" data-aos="fade-up">
            <h3 class="fw-bold mb-3">Tại sao chọn chúng tôi?</h3>
            <p class="text-muted">Những lý do khách hàng luôn tin tưởng và lựa chọn TourBooking.</p>
        </div>

        <div class="row g-4">
            <div class="col-md-4" data-aos="fade-up" data-aos-delay="100">
                <div class="card h-100 border-0 shadow-sm rounded-4 p-4 text-center hover-card">
                    <div class="mx-auto mb-3 text-primary icon-bounce">
                        <i class="fa-solid fa-gem fa-3x"></i>
                    </div>
                    <h5 class="fw-bold mb-3">Chất lượng dịch vụ</h5>
                    <p class="text-muted mb-0 small">Chúng tôi khắt khe trong việc lựa chọn đối tác lưu trú, nhà hàng và phương tiện di chuyển để đảm bảo trải nghiệm tốt nhất.</p>
                </div>
            </div>
            <div class="col-md-4" data-aos="fade-up" data-aos-delay="200">
                <div class="card h-100 border-0 shadow-sm rounded-4 p-4 text-center hover-card">
                    <div class="mx-auto mb-3 text-primary icon-bounce">
                        <i class="fa-solid fa-headset fa-3x"></i>
                    </div>
                    <h5 class="fw-bold mb-3">Hỗ trợ 24/7</h5>
                    <p class="text-muted mb-0 small">Tổng đài chăm sóc khách hàng và đội ngũ điều hành tour luôn túc trực để giải quyết mọi vấn đề phát sinh của bạn ngay lập tức.</p>
                </div>
            </div>
            <div class="col-md-4" data-aos="fade-up" data-aos-delay="300">
                <div class="card h-100 border-0 shadow-sm rounded-4 p-4 text-center hover-card">
                    <div class="mx-auto mb-3 text-primary icon-bounce">
                        <i class="fa-solid fa-shield-halved fa-3x"></i>
                    </div>
                    <h5 class="fw-bold mb-3">Thanh toán an toàn</h5>
                    <p class="text-muted mb-0 small">Hệ thống bảo mật giao dịch quốc tế, hỗ trợ đa dạng phương thức thanh toán, đảm bảo an toàn thông tin tuyệt đối.</p>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- Team Section -->
<section class="py-5 bg-light overflow-hidden">
    <div class="container py-3">
        <div class="text-center mb-5" data-aos="fade-up">
            <h3 class="fw-bold mb-3">Đội ngũ của chúng tôi</h3>
            <p class="text-muted">Gặp gỡ những thành viên tận tâm của TourBooking</p>
        </div>
        
        <div class="row g-4 justify-content-center text-center">
            <div class="col-md-6 col-lg-3" data-aos="zoom-in" data-aos-delay="100">
                <div class="card border-0 shadow-sm rounded-4 p-4 h-100 hover-card">
                    <div class="overflow-hidden rounded-circle mx-auto mb-3 shadow d-flex align-items-center justify-content-center bg-light" style="width: 120px; height: 120px;">
                        <i class="fa-solid fa-user" style="font-size: 56px; color: #adb5bd;"></i>
                    </div>
                    <h6 class="fw-bold mb-1">Đỗ Quang Thiện</h6>
                    <span class="text-primary small">Giám Đốc Điều Hành</span>
                </div>
            </div>
            <div class="col-md-6 col-lg-3" data-aos="zoom-in" data-aos-delay="200">
                <div class="card border-0 shadow-sm rounded-4 p-4 h-100 hover-card">
                    <div class="overflow-hidden rounded-circle mx-auto mb-3 shadow d-flex align-items-center justify-content-center bg-light" style="width: 120px; height: 120px;">
                        <i class="fa-solid fa-user" style="font-size: 56px; color: #adb5bd;"></i>
                    </div>
                    <h6 class="fw-bold mb-1">Ngô Kỳ Đại Lộc</h6>
                    <span class="text-primary small">Trưởng Phòng Vận Hành</span>
                </div>
            </div>
            <div class="col-md-6 col-lg-3" data-aos="zoom-in" data-aos-delay="300">
                <div class="card border-0 shadow-sm rounded-4 p-4 h-100 hover-card">
                    <div class="overflow-hidden rounded-circle mx-auto mb-3 shadow d-flex align-items-center justify-content-center bg-light" style="width: 120px; height: 120px;">
                        <i class="fa-solid fa-user" style="font-size: 56px; color: #adb5bd;"></i>
                    </div>
                    <h6 class="fw-bold mb-1">Nguyễn Việt Anh</h6>
                    <span class="text-primary small">Điều Hành Tour</span>
                </div>
            </div>
            <div class="col-md-6 col-lg-3" data-aos="zoom-in" data-aos-delay="400">
                <div class="card border-0 shadow-sm rounded-4 p-4 h-100 hover-card">
                    <div class="overflow-hidden rounded-circle mx-auto mb-3 shadow d-flex align-items-center justify-content-center bg-light" style="width: 120px; height: 120px;">
                        <i class="fa-solid fa-user" style="font-size: 56px; color: #adb5bd;"></i>
                    </div>
                    <h6 class="fw-bold mb-1">Nguyễn Ngọc Nghĩa</h6>
                    <span class="text-primary small">Chuyên Viên Tư Vấn</span>
                </div>
            </div>
        </div>
    </div>
</section>

<style>
/* Inline hover styles for about page */
.hover-zoom-img:hover {
    transform: scale(1.1) !important;
}
.hover-card {
    transition: transform 0.3s ease, box-shadow 0.3s ease;
}
.hover-card:hover {
    transform: translateY(-8px);
    box-shadow: 0 15px 30px rgba(0,0,0,0.1) !important;
}
.hover-lift {
    transition: transform 0.2s ease;
}
.hover-lift:hover {
    transform: translateY(-3px);
}
@keyframes subtle-bounce {
    0%, 100% { transform: translateY(0); }
    50% { transform: translateY(-5px); }
}
.hover-card:hover .icon-bounce {
    animation: subtle-bounce 1s infinite;
}
</style>

<jsp:include page="/includes/footer.jsp" />
