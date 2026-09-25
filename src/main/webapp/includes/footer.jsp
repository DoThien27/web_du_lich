<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!-- Footer -->
<footer style="background: linear-gradient(180deg, #0f172a 0%, #020617 100%); color: #94a3b8; position: relative; overflow: hidden;">

    <!-- Decorative top wave -->
    <div style="line-height:0; margin-bottom:-2px;">
        <svg viewBox="0 0 1440 60" xmlns="http://www.w3.org/2000/svg" style="display:block; width:100%;">
            <path fill="#f1f5f9" fill-opacity="1" d="M0,40 C360,80 1080,0 1440,40 L1440,0 L0,0 Z"></path>
        </svg>
    </div>

    <!-- Glow orbs decoration -->
    <div style="position:absolute; top:20%; left:-5%; width:250px; height:250px; border-radius:50%; background:radial-gradient(circle, rgba(99,102,241,0.12) 0%, transparent 70%); pointer-events:none;"></div>
    <div style="position:absolute; bottom:10%; right:-5%; width:200px; height:200px; border-radius:50%; background:radial-gradient(circle, rgba(16,185,129,0.1) 0%, transparent 70%); pointer-events:none;"></div>

    <div class="container" style="padding-top: 3.5rem; padding-bottom: 2rem; position: relative; z-index: 1;">
        <div class="row g-5">

            <!-- Brand Column -->
            <div class="col-lg-4 col-md-12">
                <div class="mb-3">
                    <a href="${pageContext.request.contextPath}/home" class="text-decoration-none d-inline-flex align-items-center gap-2">
                        <span style="font-size: 1.8rem; font-weight: 800; color: #fff; letter-spacing: -0.5px;">
                            <i class="fa-solid fa-plane-departure me-2" style="color: #6366f1;"></i>TourBooking
                        </span>
                    </a>
                </div>
                <p style="color:#94a3b8; line-height: 1.8; font-size: 0.92rem; max-width: 300px;">
                    Nền tảng đặt tour du lịch hàng đầu Việt Nam — Kết nối bạn với hàng trăm hành trình tuyệt vời, dịch vụ tận tâm, giá cả minh bạch.
                </p>
                <!-- Social links -->
                <div class="d-flex gap-2 mt-3">
                    <a href="#" class="footer-social-btn" style="width:38px; height:38px; border-radius:50%; background:rgba(255,255,255,0.07); border:1px solid rgba(255,255,255,0.1); display:inline-flex; align-items:center; justify-content:center; color:#94a3b8; text-decoration:none; transition: all 0.3s;"
                       onmouseover="this.style.background='#1877f2'; this.style.color='#fff'; this.style.borderColor='#1877f2';"
                       onmouseout="this.style.background='rgba(255,255,255,0.07)'; this.style.color='#94a3b8'; this.style.borderColor='rgba(255,255,255,0.1)';">
                        <i class="fa-brands fa-facebook-f fa-sm"></i>
                    </a>
                    <a href="#" class="footer-social-btn" style="width:38px; height:38px; border-radius:50%; background:rgba(255,255,255,0.07); border:1px solid rgba(255,255,255,0.1); display:inline-flex; align-items:center; justify-content:center; color:#94a3b8; text-decoration:none; transition: all 0.3s;"
                       onmouseover="this.style.background='linear-gradient(45deg,#f09433,#e6683c,#dc2743,#cc2366,#bc1888)'; this.style.color='#fff'; this.style.borderColor='#e6683c';"
                       onmouseout="this.style.background='rgba(255,255,255,0.07)'; this.style.color='#94a3b8'; this.style.borderColor='rgba(255,255,255,0.1)';">
                        <i class="fa-brands fa-instagram fa-sm"></i>
                    </a>
                    <a href="#" class="footer-social-btn" style="width:38px; height:38px; border-radius:50%; background:rgba(255,255,255,0.07); border:1px solid rgba(255,255,255,0.1); display:inline-flex; align-items:center; justify-content:center; color:#94a3b8; text-decoration:none; transition: all 0.3s;"
                       onmouseover="this.style.background='#ff0000'; this.style.color='#fff'; this.style.borderColor='#ff0000';"
                       onmouseout="this.style.background='rgba(255,255,255,0.07)'; this.style.color='#94a3b8'; this.style.borderColor='rgba(255,255,255,0.1)';">
                        <i class="fa-brands fa-youtube fa-sm"></i>
                    </a>
                    <a href="#" class="footer-social-btn" style="width:38px; height:38px; border-radius:50%; background:rgba(255,255,255,0.07); border:1px solid rgba(255,255,255,0.1); display:inline-flex; align-items:center; justify-content:center; color:#94a3b8; text-decoration:none; transition: all 0.3s;"
                       onmouseover="this.style.background='#1da1f2'; this.style.color='#fff'; this.style.borderColor='#1da1f2';"
                       onmouseout="this.style.background='rgba(255,255,255,0.07)'; this.style.color='#94a3b8'; this.style.borderColor='rgba(255,255,255,0.1)';">
                        <i class="fa-brands fa-tiktok fa-sm"></i>
                    </a>
                </div>
            </div>

            <!-- Quick Links Column -->
            <div class="col-lg-2 col-md-4 col-6">
                <h6 style="color:#fff; font-weight:700; letter-spacing:0.5px; margin-bottom:1.2rem; font-size:0.95rem; text-transform:uppercase;">
                    Khám phá
                </h6>
                <ul class="list-unstyled" style="line-height: 2.2;">
                    <li>
                        <a href="${pageContext.request.contextPath}/home" class="footer-link" style="color:#94a3b8; text-decoration:none; font-size:0.9rem; transition:color 0.2s;"
                           onmouseover="this.style.color='#818cf8';" onmouseout="this.style.color='#94a3b8';">
                            <i class="fa-solid fa-house fa-xs me-2" style="color:#6366f1;"></i>Trang chủ
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/tours" class="footer-link" style="color:#94a3b8; text-decoration:none; font-size:0.9rem; transition:color 0.2s;"
                           onmouseover="this.style.color='#818cf8';" onmouseout="this.style.color='#94a3b8';">
                            <i class="fa-solid fa-map fa-xs me-2" style="color:#6366f1;"></i>Danh sách Tour
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/about.jsp" class="footer-link" style="color:#94a3b8; text-decoration:none; font-size:0.9rem; transition:color 0.2s;"
                           onmouseover="this.style.color='#818cf8';" onmouseout="this.style.color='#94a3b8';">
                            <i class="fa-solid fa-circle-info fa-xs me-2" style="color:#6366f1;"></i>Giới thiệu
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/contact.jsp" class="footer-link" style="color:#94a3b8; text-decoration:none; font-size:0.9rem; transition:color 0.2s;"
                           onmouseover="this.style.color='#818cf8';" onmouseout="this.style.color='#94a3b8';">
                            <i class="fa-solid fa-headset fa-xs me-2" style="color:#6366f1;"></i>Liên hệ
                        </a>
                    </li>
                </ul>
            </div>

            <!-- Account Column -->
            <div class="col-lg-2 col-md-4 col-6">
                <h6 style="color:#fff; font-weight:700; letter-spacing:0.5px; margin-bottom:1.2rem; font-size:0.95rem; text-transform:uppercase;">
                    Tài khoản
                </h6>
                <ul class="list-unstyled" style="line-height: 2.2;">
                    <li>
                        <a href="${pageContext.request.contextPath}/login" class="footer-link" style="color:#94a3b8; text-decoration:none; font-size:0.9rem; transition:color 0.2s;"
                           onmouseover="this.style.color='#818cf8';" onmouseout="this.style.color='#94a3b8';">
                            <i class="fa-solid fa-right-to-bracket fa-xs me-2" style="color:#6366f1;"></i>Đăng nhập
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/register" class="footer-link" style="color:#94a3b8; text-decoration:none; font-size:0.9rem; transition:color 0.2s;"
                           onmouseover="this.style.color='#818cf8';" onmouseout="this.style.color='#94a3b8';">
                            <i class="fa-solid fa-user-plus fa-xs me-2" style="color:#6366f1;"></i>Đăng ký
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/customer/my-bookings" class="footer-link" style="color:#94a3b8; text-decoration:none; font-size:0.9rem; transition:color 0.2s;"
                           onmouseover="this.style.color='#818cf8';" onmouseout="this.style.color='#94a3b8';">
                            <i class="fa-solid fa-clipboard-list fa-xs me-2" style="color:#6366f1;"></i>Đơn đặt tour
                        </a>
                    </li>
                </ul>
            </div>

            <!-- Contact Column -->
            <div class="col-lg-4 col-md-4">
                <h6 style="color:#fff; font-weight:700; letter-spacing:0.5px; margin-bottom:1.2rem; font-size:0.95rem; text-transform:uppercase;">
                    Thông tin liên hệ
                </h6>
                <ul class="list-unstyled" style="line-height: 2.2;">
                    <li class="d-flex align-items-start gap-2" style="font-size:0.9rem;">
                        <i class="fa-solid fa-location-dot mt-1" style="color:#10b981; min-width:16px;"></i>
                        <span>Số 1, Đường Lê Duẩn, Hoàn Kiếm, Hà Nội</span>
                    </li>
                    <li class="d-flex align-items-center gap-2" style="font-size:0.9rem;">
                        <i class="fa-solid fa-phone" style="color:#10b981; min-width:16px;"></i>
                        <span>Hotline: <a href="tel:19001234" style="color:#10b981; text-decoration:none;">1900 1234</a></span>
                    </li>
                    <li class="d-flex align-items-center gap-2" style="font-size:0.9rem;">
                        <i class="fa-solid fa-envelope" style="color:#10b981; min-width:16px;"></i>
                        <span><a href="mailto:support@tourbooking.com" style="color:#10b981; text-decoration:none;">support@tourbooking.com</a></span>
                    </li>
                    <li class="d-flex align-items-center gap-2" style="font-size:0.9rem;">
                        <i class="fa-solid fa-clock" style="color:#10b981; min-width:16px;"></i>
                        <span>Thứ 2 – Chủ nhật: 7:00 – 22:00</span>
                    </li>
                </ul>
            </div>
        </div>

        <!-- Divider -->
        <div style="border-top: 1px solid rgba(255,255,255,0.08); margin-top: 3rem; padding-top: 1.5rem; text-align: center;">
            <p class="mb-0" style="font-size:0.85rem; color:#475569;">
                &copy; 2026 <strong style="color:#818cf8;">TourBooking</strong>. All rights reserved.
            </p>
        </div>
    </div>
</footer>

<!-- Bootstrap 5 JS Bundle -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<!-- AOS Animation JS -->
<script src="https://unpkg.com/aos@2.3.1/dist/aos.js"></script>
<script>
    AOS.init({
        duration: 800,
        once: true,
        offset: 80
    });
</script>
</body>
</html>
