<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Xác thực - TourBooking</title>
    <!-- FontAwesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <!-- Google Fonts -->
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    
    <style>
        * { box-sizing: border-box; }
        body {
            font-family: 'Inter', sans-serif;
            background: url('https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?q=80&w=2070&auto=format&fit=crop') no-repeat center center fixed;
            background-size: cover;
            display: flex;
            justify-content: center;
            align-items: center;
            flex-direction: column;
            min-height: 100vh;
            margin: 0;
        }
        /* Dark overlay for body background */
        body::before {
            content: "";
            position: absolute;
            top:0; left:0; right:0; bottom:0;
            background: rgba(15, 23, 42, 0.4);
            backdrop-filter: blur(5px);
            z-index: -1;
        }

        h1 {
            font-weight: bold;
            margin: 0;
            font-size: 2.2rem;
            color: #1e293b;
            margin-bottom: 10px;
        }
        h1.text-white { color: #fff; }
        p {
            font-size: 14px;
            font-weight: 400;
            line-height: 20px;
            letter-spacing: 0.5px;
            margin: 20px 0 30px;
            color: #64748b;
        }
        p.text-white { color: #e2e8f0; }

        span { font-size: 12px; }
        a {
            color: #333;
            font-size: 14px;
            text-decoration: none;
            margin: 15px 0;
        }

        button {
            border-radius: 50px;
            border: 1px solid #4f46e5;
            background-color: #4f46e5;
            color: #FFFFFF;
            font-size: 14px;
            font-weight: bold;
            padding: 12px 45px;
            letter-spacing: 1px;
            text-transform: uppercase;
            transition: transform 80ms ease-in;
            cursor: pointer;
            box-shadow: 0 4px 15px rgba(79, 70, 229, 0.4);
        }
        button:active { transform: scale(0.95); }
        button:focus { outline: none; }
        button.ghost {
            background-color: transparent;
            border-color: #FFFFFF;
            box-shadow: none;
        }
        button.ghost:hover {
            background-color: #ffffff;
            color: #0f172a;
        }

        form {
            background-color: #FFFFFF;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-direction: column;
            padding: 0 50px;
            height: 100%;
            text-align: center;
        }

        .input-group {
            width: 100%;
            background-color: #f1f5f9;
            border-radius: 8px;
            display: flex;
            align-items: center;
            margin: 8px 0;
            padding: 10px 15px;
            border: 1px solid transparent;
            transition: 0.3s;
        }
        .input-group:focus-within {
            border-color: #4f46e5;
            background-color: #fff;
        }
        .input-group i { color: #94a3b8; width: 20px; }
        .input-group input {
            background: transparent;
            border: none;
            outline: none;
            width: 100%;
            padding-left: 10px;
            font-family: 'Inter', sans-serif;
            color: #334155;
        }

        /* Container styling */
        .container {
            background-color: #fff;
            border-radius: 20px;
            box-shadow: 0 14px 28px rgba(0,0,0,0.25), 0 10px 10px rgba(0,0,0,0.22);
            position: relative;
            overflow: hidden;
            width: 900px;
            max-width: 100%;
            min-height: 550px;
            margin: 20px;
        }

        .form-container {
            position: absolute;
            top: 0;
            height: 100%;
            transition: all 0.6s ease-in-out;
        }

        .sign-in-container {
            left: 0;
            width: 50%;
            z-index: 2;
        }

        .container.right-panel-active .sign-in-container {
            transform: translateX(100%);
        }

        .sign-up-container {
            left: 0;
            width: 50%;
            opacity: 0;
            z-index: 1;
        }

        .container.right-panel-active .sign-up-container {
            transform: translateX(100%);
            opacity: 1;
            z-index: 5;
            animation: show 0.6s;
        }

        @keyframes show {
            0%, 49.99% { opacity: 0; z-index: 1; }
            50%, 100% { opacity: 1; z-index: 5; }
        }

        .overlay-container {
            position: absolute;
            top: 0;
            left: 50%;
            width: 50%;
            height: 100%;
            overflow: hidden;
            transition: transform 0.6s ease-in-out;
            z-index: 100;
        }

        .container.right-panel-active .overlay-container {
            transform: translateX(-100%);
        }

        .overlay {
            background: url('https://images.unsplash.com/photo-1506929562872-bb421503ef21?q=80&w=2000&auto=format&fit=crop') no-repeat center center;
            background-size: cover;
            color: #FFFFFF;
            position: relative;
            left: -100%;
            height: 100%;
            width: 200%;
            transform: translateX(0);
            transition: transform 0.6s ease-in-out;
        }
        .overlay::before {
            content: "";
            position: absolute;
            top:0; left:0; right:0; bottom:0;
            background: linear-gradient(135deg, rgba(79,70,229,0.8), rgba(15,23,42,0.7));
            z-index: 0;
        }

        .container.right-panel-active .overlay {
            transform: translateX(50%);
        }

        .overlay-panel {
            position: absolute;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-direction: column;
            padding: 0 40px;
            text-align: center;
            top: 0;
            height: 100%;
            width: 50%;
            transform: translateX(0);
            transition: transform 0.6s ease-in-out;
            z-index: 1;
        }

        .overlay-left {
            transform: translateX(-20%);
        }

        .container.right-panel-active .overlay-left {
            transform: translateX(0);
        }

        .overlay-right {
            right: 0;
            transform: translateX(0);
        }

        .container.right-panel-active .overlay-right {
            transform: translateX(20%);
        }

        .social-container {
            margin: 20px 0;
        }
        .social-container a {
            border: 1px solid #DDDDDD;
            border-radius: 50%;
            display: inline-flex;
            justify-content: center;
            align-items: center;
            margin: 0 5px;
            height: 40px;
            width: 40px;
            transition: 0.3s;
        }
        .social-container a:hover { background: #f1f5f9; color: #4f46e5; border-color: #4f46e5; }
        
        .alert {
            padding: 10px; margin-bottom: 15px; border-radius: 5px; width: 100%; font-size: 13px; text-align: left;
        }
        .alert-error { background: #fee2e2; color: #ef4444; }
        .alert-success { background: #dcfce3; color: #22c55e; }
        
        .back-home {
            position: absolute; top: 20px; left: 20px; color: #fff; text-decoration: none; font-weight: 500; font-size: 15px; z-index: 1000;
        }
        .back-home i { margin-right: 5px; }
        .back-home:hover { text-decoration: underline; }
    </style>
</head>
<body>

    <a href="${pageContext.request.contextPath}/home" class="back-home">
        <i class="fa-solid fa-arrow-left"></i> Về Trang chủ
    </a>

    <div class="container ${param.action eq 'register' or not empty registerError ? 'right-panel-active' : ''}" id="container">
        
        <!-- Sign Up Container -->
        <div class="form-container sign-up-container">
            <form action="${pageContext.request.contextPath}/register" method="post">
                <h1>Tạo Tài Khoản</h1>
                
                <c:if test="${not empty registerError}">
                    <div class="alert alert-error"><i class="fa-solid fa-circle-exclamation me-1"></i> ${registerError}</div>
                </c:if>
                
                <div class="input-group">
                    <i class="fa-regular fa-user"></i>
                    <input type="text" name="hoTen" placeholder="Họ và tên" required />
                </div>
                <div class="input-group">
                    <i class="fa-regular fa-envelope"></i>
                    <input type="email" name="email" placeholder="Email" required />
                </div>
                
                <div class="input-group">
                    <i class="fa-solid fa-lock"></i>
                    <input type="password" name="password" id="regPassword" placeholder="Mật khẩu" required />
                    <i class="fa-solid fa-eye" style="cursor: pointer; width: auto; margin-left: auto;" onclick="togglePassword('regPassword', this)"></i>
                </div>
                <div class="input-group">
                    <i class="fa-solid fa-check-double"></i>
                    <input type="password" name="confirmPassword" id="regConfirmPassword" placeholder="Xác nhận MK" required />
                    <i class="fa-solid fa-eye" style="cursor: pointer; width: auto; margin-left: auto;" onclick="togglePassword('regConfirmPassword', this)"></i>
                </div>

                <div class="input-group">
                    <i class="fa-solid fa-phone"></i>
                    <input type="text" name="soDienThoai" placeholder="Số ĐT" required />
                </div>
                <div class="input-group">
                    <i class="fa-solid fa-map-location-dot"></i>
                    <input type="text" name="diaChi" placeholder="Địa chỉ" required />
                </div>

                <button type="submit" style="margin-top: 15px; width: 100%;">Đăng Ký</button>
            </form>
        </div>
        
        <!-- Sign In Container -->
        <div class="form-container sign-in-container">
            <form action="${pageContext.request.contextPath}/login" method="post">
                <h1>Đăng Nhập</h1>
                
                <c:if test="${not empty loginError}">
                    <div class="alert alert-error"><i class="fa-solid fa-circle-exclamation me-1"></i> ${loginError}</div>
                </c:if>
                <c:if test="${not empty success}">
                    <div class="alert alert-success"><i class="fa-solid fa-circle-check me-1"></i> ${success}</div>
                </c:if>

                <div class="input-group" style="margin-top: 15px;">
                    <i class="fa-regular fa-envelope"></i>
                    <input type="email" name="email" placeholder="Email" required />
                </div>
                <div class="input-group">
                    <i class="fa-solid fa-lock"></i>
                    <input type="password" name="password" id="loginPassword" placeholder="Mật khẩu" required />
                    <i class="fa-solid fa-eye" style="cursor: pointer; width: auto; margin-left: auto;" onclick="togglePassword('loginPassword', this)"></i>
                </div>
                
                <button type="submit" style="margin-top: 15px; width: 100%;">Đăng Nhập</button>
            </form>
        </div>
        
        <!-- Overlay Container for sliding effect -->
        <div class="overlay-container">
            <div class="overlay">
                <div class="overlay-panel overlay-left">
                    <h1 class="text-white">Chào mừng trở lại!</h1>
                    <p class="text-white">Để duy trì kết nối với chúng tôi, vui lòng đăng nhập bằng thông tin cá nhân của bạn</p>
                    <button class="ghost" id="signIn">Đăng Nhập</button>
                </div>
                <div class="overlay-panel overlay-right">
                    <h1 class="text-white">Bạn mới đến đây?</h1>
                    <p class="text-white">Hãy đăng ký và bắt đầu hành trình khám phá thế giới tuyệt đẹp cùng TourBooking</p>
                    <button class="ghost" id="signUp">Đăng Ký</button>
                </div>
            </div>
        </div>
    </div>

    <script>
        const signUpButton = document.getElementById('signUp');
        const signInButton = document.getElementById('signIn');
        const container = document.getElementById('container');

        signUpButton.addEventListener('click', () => {
            container.classList.add("right-panel-active");
            // Optionally update URL without reloading so refresh keeps state
            window.history.pushState({}, '', '${pageContext.request.contextPath}/register');
        });

        signInButton.addEventListener('click', () => {
            container.classList.remove("right-panel-active");
            window.history.pushState({}, '', '${pageContext.request.contextPath}/login');
        });

        function togglePassword(inputId, icon) {
            var input = document.getElementById(inputId);
            if (input.type === "password") {
                input.type = "text";
                icon.classList.remove("fa-eye");
                icon.classList.add("fa-eye-slash");
            } else {
                input.type = "password";
                icon.classList.remove("fa-eye-slash");
                icon.classList.add("fa-eye");
            }
        }
    </script>
</body>
</html>
