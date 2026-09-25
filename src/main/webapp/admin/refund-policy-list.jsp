<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/admin/includes/header.jsp" />

        <main class="col-md-9 ms-sm-auto col-lg-10 px-md-4 mt-4">
            <div class="d-flex justify-content-between flex-wrap flex-md-nowrap align-items-center pt-3 pb-2 mb-3 border-bottom">
                <h1 class="h2 fw-bold text-primary">Chính sách Hoàn tiền</h1>
                <div class="btn-toolbar mb-2 mb-md-0">
                    <a href="${pageContext.request.contextPath}/admin/refund-policies?action=new" class="btn btn-sm btn-primary">
                        <i class="fa-solid fa-plus me-1"></i> Thêm Chính Sách
                    </a>
                </div>
            </div>

            <c:if test="${param.msg == 'added'}">
                <div class="alert alert-success">Thêm chính sách thành công!</div>
            </c:if>
            <c:if test="${param.msg == 'updated'}">
                <div class="alert alert-info">Cập nhật chính sách thành công!</div>
            </c:if>
            <c:if test="${param.msg == 'deleted'}">
                <div class="alert alert-warning">Đã xóa chính sách.</div>
            </c:if>

            <div class="table-responsive bg-white p-3 rounded shadow-sm">
                <table class="table table-hover align-middle">
                    <thead class="table-light">
                        <tr>
                            <th>Số ngày trước khởi hành</th>
                            <th>Phần trăm hoàn tiền</th>
                            <th>Mô tả</th>
                            <th class="text-end">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty policies}">
                                <tr>
                                    <td colspan="4" class="text-center text-muted p-4">Chưa có chính sách nào.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="p" items="${policies}">
                                    <tr>
                                        <td class="fw-bold">
                                            <c:choose>
                                                <c:when test="${p.soNgayTruocKhoiHanh == 0}">
                                                    Dưới mức tiếp theo (Gần ngày đi)
                                                </c:when>
                                                <c:otherwise>
                                                    Từ ${p.soNgayTruocKhoiHanh} ngày trở lên
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="fw-bold text-danger">${p.phanTramHoanTien}%</td>
                                        <td>${p.moTa}</td>
                                        <td class="text-end">
                                            <a href="${pageContext.request.contextPath}/admin/refund-policies?action=edit&id=${p.id}" class="btn btn-sm btn-outline-primary">Sửa</a>
                                            <a href="${pageContext.request.contextPath}/admin/refund-policies?action=delete&id=${p.id}" class="btn btn-sm btn-outline-danger" onclick="return confirm('Bạn có chắc muốn xóa chính sách này?');">Xóa</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
