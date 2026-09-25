<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/admin/includes/header.jsp" />

        <main class="col-md-9 ms-sm-auto col-lg-10 px-md-4 mt-4">
            <div class="d-flex justify-content-between flex-wrap flex-md-nowrap align-items-center pt-3 pb-2 mb-3 border-bottom">
                <h1 class="h2 fw-bold text-primary">
                    <c:choose>
                        <c:when test="${not empty policy}">Cập nhật Chính sách</c:when>
                        <c:otherwise>Thêm Chính sách Mới</c:otherwise>
                    </c:choose>
                </h1>
                <div class="btn-toolbar mb-2 mb-md-0">
                    <a href="${pageContext.request.contextPath}/admin/refund-policies" class="btn btn-sm btn-secondary">
                        <i class="fa-solid fa-arrow-left me-1"></i> Quay lại
                    </a>
                </div>
            </div>

            <c:if test="${not empty param.error}">
                <div class="alert alert-danger">Có lỗi xảy ra, vui lòng kiểm tra lại thông tin!</div>
            </c:if>

            <div class="bg-white p-4 rounded shadow-sm mb-5" style="max-width: 600px;">
                <form action="${pageContext.request.contextPath}/admin/refund-policies" method="post">
                    <input type="hidden" name="id" value="${policy.id}">
                    
                    <div class="mb-3">
                        <label class="form-label fw-bold">Số ngày tối thiểu trước khởi hành</label>
                        <input type="number" class="form-control" name="soNgayTruocKhoiHanh" value="${policy.soNgayTruocKhoiHanh}" min="0" required>
                        <small class="text-muted">Ví dụ: Điền 15 tức là yêu cầu hủy trước 15 ngày trở lên.</small>
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-bold">Phần trăm hoàn tiền (%)</label>
                        <input type="number" class="form-control" name="phanTramHoanTien" value="${policy.phanTramHoanTien}" min="0" max="100" required>
                        <small class="text-muted">Ví dụ: 100 (hoàn 100%), 70 (hoàn 70%).</small>
                    </div>

                    <div class="mb-4">
                        <label class="form-label fw-bold">Mô tả</label>
                        <textarea class="form-control" name="moTa" rows="3" required>${policy.moTa}</textarea>
                    </div>

                    <button type="submit" class="btn btn-primary px-4">Lưu Thông Tin</button>
                </form>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
