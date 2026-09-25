<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/includes/header.jsp" />

<section class="py-5 mt-5 bg-light min-vh-100">
    <div class="container mt-4">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h2 class="fw-bold text-primary mb-0"><i class="fa-solid fa-clock-rotate-left me-2"></i>Lịch sử Hỗ trợ</h2>
            <a href="${pageContext.request.contextPath}/contact" class="btn btn-outline-primary">Gửi liên hệ mới</a>
        </div>

        <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th class="px-4 py-3">Ngày gửi</th>
                                <th class="py-3">Chủ đề</th>
                                <th class="py-3">Nội dung</th>
                                <th class="py-3">Trạng thái</th>
                                <th class="px-4 py-3">Phản hồi từ Admin</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty history}">
                                    <tr>
                                        <td colspan="5" class="text-center text-muted p-5">Bạn chưa gửi yêu cầu hỗ trợ nào.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="item" items="${history}">
                                        <tr>
                                            <td class="px-4">
                                                <div class="fw-bold text-dark"><fmt:formatDate value="${item.ngayGui}" pattern="dd/MM/yyyy"/></div>
                                                <small class="text-muted"><fmt:formatDate value="${item.ngayGui}" pattern="HH:mm"/></small>
                                            </td>
                                            <td class="fw-bold">${item.tieuDe}</td>
                                            <td>
                                                <button type="button" class="btn btn-sm btn-link text-decoration-none" data-bs-toggle="modal" data-bs-target="#msgModal${item.id}">
                                                    Xem nội dung
                                                </button>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${item.trangThai == 'DA_PHAN_HOI'}">
                                                        <span class="badge bg-success rounded-pill px-3 py-2">Đã phản hồi</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-warning text-dark rounded-pill px-3 py-2">Đang chờ</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="px-4">
                                                <c:choose>
                                                    <c:when test="${not empty item.phanHoiCuaAdmin}">
                                                        <button type="button" class="btn btn-sm btn-success" data-bs-toggle="modal" data-bs-target="#replyModal${item.id}">
                                                            Xem phản hồi
                                                        </button>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="text-muted fst-italic">Chưa có phản hồi</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>

                                        <!-- Modal Message -->
                                        <div class="modal fade" id="msgModal${item.id}" tabindex="-1">
                                            <div class="modal-dialog modal-dialog-centered">
                                                <div class="modal-content rounded-4 border-0 shadow">
                                                    <div class="modal-header border-bottom-0">
                                                        <h5 class="modal-title fw-bold">Nội dung đã gửi</h5>
                                                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                                                    </div>
                                                    <div class="modal-body bg-light rounded-bottom-4 p-4">
                                                        <p class="mb-0 text-dark" style="white-space: pre-wrap;">${item.noiDung}</p>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Modal Reply -->
                                        <div class="modal fade" id="replyModal${item.id}" tabindex="-1">
                                            <div class="modal-dialog modal-dialog-centered">
                                                <div class="modal-content rounded-4 border-0 shadow">
                                                    <div class="modal-header border-bottom-0 bg-success text-white rounded-top-4">
                                                        <h5 class="modal-title fw-bold"><i class="fa-solid fa-headset me-2"></i>Phản hồi từ Admin</h5>
                                                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                                                    </div>
                                                    <div class="modal-body p-4">
                                                        <p class="mb-0 text-dark" style="white-space: pre-wrap;">${item.phanHoiCuaAdmin}</p>
                                                        <div class="text-end mt-3">
                                                            <small class="text-muted">Đã trả lời lúc: <fmt:formatDate value="${item.ngayPhanHoi}" pattern="dd/MM/yyyy HH:mm"/></small>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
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

<jsp:include page="/includes/footer.jsp" />
