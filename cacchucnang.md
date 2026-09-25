# DANH SÁCH CHI TIẾT CÁC CHỨC NĂNG HỆ THỐNG QUẢN LÝ TOUR DU LỊCH
(Phiên bản tinh gọn - Tập trung vào nghiệp vụ Tour & Booking)

## 1. DÀNH CHO KHÁCH HÀNG (CUSTOMER)
### 1.1. Quản lý Tài khoản & Phân quyền
- **Đăng ký tài khoản mới**: Đăng ký với email, mật khẩu, họ tên, số điện thoại.
- **Đăng nhập hệ thống**: Đăng nhập qua email/mật khẩu, hệ thống phân quyền tự động.
- **Quản lý Hồ sơ cá nhân**: Xem và chỉnh sửa thông tin cá nhân (họ tên, sđt, địa chỉ, ảnh đại diện).
- **Hạng thành viên (Loyalty)**: Tự động thăng hạng (Bạc, Vàng, Kim Cương) dựa trên tổng chi tiêu.

### 1.2. Xem & Tìm kiếm Tour
- **Xem danh sách Tour**: Hiển thị tour nổi bật, tour sắp khởi hành, tour đang giảm giá.
- **Tìm kiếm & Lọc Tour**: Lọc theo từ khóa, mức giá, điểm đến, thời gian khởi hành.
- **Xem Chi tiết Tour**: Xem hình ảnh, lịch trình tóm tắt, chính sách trẻ em, dịch vụ bao gồm/không bao gồm, số chỗ còn lại.

### 1.3. Đặt Tour & Thanh toán (Booking & Payment)
- **Đặt Tour (Booking)**: Chọn số lượng người lớn, trẻ em, em bé. Hệ thống tự động tính toán tổng tiền tạm tính.
- **Sử dụng Mã khuyến mãi (Voucher)**: Nhập mã giảm giá khi đặt tour để được giảm trừ trực tiếp vào tổng tiền.
- **Thanh toán trực tuyến**: Tích hợp cổng thanh toán VNPay.
- **Lịch sử Đặt Tour**: Xem danh sách các tour đã đặt, trạng thái đơn hàng (Chờ xác nhận, Đã xác nhận, Đã hủy, Hoàn thành).

### 1.4. Đánh giá & Hoàn/Hủy
- **Yêu cầu Hoàn/Hủy (Refund/Cancel)**: Gửi yêu cầu hủy tour trước ngày khởi hành (tuân theo chính sách hủy của hệ thống).
- **Đánh giá Tour (Review)**: Viết nhận xét và chấm điểm sao (1-5) cho các tour đã hoàn thành.

---

## 2. DÀNH CHO QUẢN TRỊ & NHÂN VIÊN (ADMIN, GIÁM ĐỐC, TRƯỞNG PHÒNG, NHÂN VIÊN)

### 2.1. Phân quyền Hệ thống Backend
- **Admin / Giám Đốc**: Có toàn quyền xem và thao tác trên mọi phân hệ, dữ liệu toàn công ty. Giám đốc có thêm quyền xem báo cáo chiến lược.
- **Trưởng Phòng**: Có quyền quản lý, duyệt các hoạt động và quản lý nhân viên trực thuộc phòng ban của mình.
- **Nhân Viên**: Chỉ được quản lý các dữ liệu do chính mình tạo ra (Tour, Booking) hoặc được phân công.

### 2.2. Quản lý Tour (Tour Management)
- **Thêm/Sửa/Xóa Tour**: Quản lý thông tin chung (tên, giá, điểm đi/đến, thời gian, hình ảnh đại diện).
- **Phân quyền thao tác Tour**: Nhân viên chỉ sửa/xóa tour do mình tạo. Giám đốc chỉ xem.
- **Quản lý Lịch trình Tour (Itineraries)**: Cập nhật lịch trình chi tiết theo từng ngày của một tour cụ thể.

### 2.3. Quản lý Đơn đặt Tour (Booking Management)
- **Xem danh sách Booking**: Lọc booking theo trạng thái (Mới, Đã thanh toán, Chờ duyệt hủy).
- **Xử lý Booking**: Xác nhận đơn, cập nhật trạng thái đơn hàng.
- **Cập nhật trạng thái Thanh toán**: Ghi nhận thanh toán thủ công nếu khách chuyển khoản trực tiếp.

### 2.4. Quản lý Yêu cầu Hoàn Hủy (Refund Management)
- **Duyệt/Từ chối Hủy Tour**: Xử lý các yêu cầu hủy tour từ khách hàng, tính toán số tiền hoàn lại theo chính sách.
- **Cập nhật trạng thái Hoàn tiền**: Chuyển trạng thái sang "Đã hoàn tiền" sau khi kế toán xử lý.

### 2.5. Quản lý Khách hàng & Nhân sự (User Management)
- **Danh sách Nhân viên**: Quản lý thông tin nhân viên. (Chức năng chấm công/lương/thưởng đã được lược bỏ để tinh gọn hệ thống).
- **Danh sách Khách hàng**: Xem lịch sử mua hàng, tổng chi tiêu, hạng thành viên của khách hàng.
- **Khóa/Mở khóa Tài khoản**: Quản trị viên có thể đình chỉ tài khoản vi phạm.
- **Xóa Vĩnh viễn (Chỉ Admin)**: (Tính năng đang được phát triển) Chỉ tài khoản có Role là ADMIN mới có quyền xóa vĩnh viễn dữ liệu tài khoản ra khỏi hệ thống.

### 2.6. Quản lý Khuyến mãi (Promotion Management)
- **Tạo Mã Giảm Giá**: Tạo mã coupon (theo % hoặc số tiền cố định), thiết lập số lượng giới hạn và ngày hết hạn.
- **Kích hoạt/Tạm ngưng Khuyến mãi**: Dừng hoặc mở lại các mã khuyến mãi.

### 2.7. Quản lý Đánh giá (Review Management)
- **Kiểm duyệt Đánh giá**: Xem toàn bộ các đánh giá của khách hàng, ẩn hoặc xóa các đánh giá có ngôn từ không phù hợp.

### 2.8. Báo cáo & Thống kê (Dashboard & Analytics)
- **Tổng quan Kinh doanh**: Xem doanh thu tháng, số khách hàng mới, tỷ lệ các trạng thái đơn đặt tour.
- **Top Tour Bán Chạy**: Thống kê danh sách các tour có số lượng booking cao nhất.
- **Báo cáo Hoạt động (Audit Log)**: Theo dõi lịch sử thao tác của các tài khoản nhân viên/admin trên hệ thống (Ai đã làm gì, vào lúc nào).
