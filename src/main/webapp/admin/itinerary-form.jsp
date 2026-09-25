<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/admin/includes/header.jsp" />

<!-- Page Header -->
<div class="page-header">
    <h1 class="page-title">
        <div class="page-title-icon"><i class="fa-solid fa-map-location-dot"></i></div>
        <c:choose>
            <c:when test="${not empty itinerary}">Cập nhật Lịch Trình</c:when>
            <c:otherwise>Thêm Lịch Trình Mới</c:otherwise>
        </c:choose>
    </h1>
    <div class="page-actions">
        <a href="${pageContext.request.contextPath}/admin/itineraries?tourId=${tour.id}" class="btn-admin-outline">
            <i class="fa-solid fa-arrow-left"></i> Quay lại
        </a>
    </div>
</div>

<!-- Alerts -->
<c:if test="${not empty param.error}">
    <div class="admin-alert admin-alert-danger"><i class="fa-solid fa-circle-xmark"></i> Có lỗi xảy ra, vui lòng kiểm tra lại thông tin!</div>
</c:if>

<div class="admin-card">
    <div class="admin-card-header">
        <h5 class="admin-card-title mb-0" style="font-size: 1.1rem;">
            Lịch trình Tour: <span class="text-dark fw-bold">${tour.tenTour}</span>
        </h5>
    </div>
    <div class="admin-card-body">
        <form id="itineraryForm" action="${pageContext.request.contextPath}/admin/itineraries" method="post">
            <input type="hidden" name="id" value="${itinerary.id}">
            <input type="hidden" name="tourId" value="${tour.id}">
            
            <div class="row g-3 mb-4">
                <div class="col-md-2">
                    <label class="form-label fw-bold">Ngày thứ</label>
                    <input type="number" class="form-control" name="ngayThu" 
                           value="${itinerary.ngayThu > 0 ? itinerary.ngayThu : ''}" 
                           min="1" max="${tour.soNgay > 0 ? tour.soNgay : 999}" 
                           placeholder="1" required>
                    <small class="text-muted">Từ 1 đến ${tour.soNgay}</small>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-bold">Tiêu đề</label>
                    <input type="text" class="form-control" name="tieuDe" value="${itinerary.tieuDe}" placeholder="VD: Khám phá Vịnh Hạ Long" required>
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-bold">Địa điểm</label>
                    <input type="text" class="form-control" name="diaDiem" value="${itinerary.diaDiem}" placeholder="VD: Vịnh Hạ Long">
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-bold">Thời gian</label>
                    <input type="text" class="form-control" name="thoiGian" value="${itinerary.thoiGian}" placeholder="VD: Sáng - Chiều">
                </div>
                <div class="col-md-6">
                    <label class="form-label fw-bold">Các bữa ăn</label>
                    <input type="text" class="form-control" name="buaAn" value="${itinerary.buaAn}" placeholder="VD: Sáng, Trưa, Tối">
                </div>
            </div>

            <div class="mb-4">
                <label class="form-label fw-bold">Hình ảnh minh họa (1 ảnh)</label>
                <div class="input-group">
                    <input type="text" class="form-control" id="hinhAnh" name="hinhAnh" value="${itinerary.hinhAnh}" placeholder="Nhập URL ảnh hoặc tải ảnh lên">
                    <button class="btn btn-outline-secondary" type="button" id="btnUploadHinhAnh">
                        <i class="fa-solid fa-upload"></i> Tải ảnh lên
                    </button>
                </div>
                <input type="file" id="hinhAnhFile" style="display:none;" accept="image/*">
                <div class="mt-2">
                    <img id="hinhAnhPreview" src="${not empty itinerary.hinhAnh ? (itinerary.hinhAnh.startsWith('http') || itinerary.hinhAnh.startsWith('/') ? itinerary.hinhAnh : pageContext.request.contextPath.concat('/assets/images/').concat(itinerary.hinhAnh)) : ''}" style="max-height: 120px; border-radius: 8px; ${empty itinerary.hinhAnh ? 'display:none;' : ''}">
                </div>
            </div>

            <div class="mb-4">
                <label class="form-label fw-bold">Nội dung chi tiết (Hỗ trợ chèn ảnh và định dạng)</label>
                <%-- Summernote gắn vào div, nội dung sync vào hidden textarea trước submit --%>
                <div id="summernoteEditor"></div>
                <textarea id="noiDungHidden" name="noiDung" style="display:none;"><c:out value="${itinerary.noiDung}" escapeXml="false"/></textarea>
            </div>

            <div class="d-flex justify-content-end" style="gap: 1rem;">
                <a href="${pageContext.request.contextPath}/admin/itineraries?tourId=${tour.id}" class="btn-admin-outline">
                    Hủy bỏ
                </a>
                <button type="submit" id="btnSave" class="btn-admin-primary">
                    <i class="fa-solid fa-floppy-disk"></i> Lưu Lịch Trình
                </button>
            </div>
        </form>
    </div>
</div>

    </div><!-- /.admin-content -->
</div><!-- /.admin-main-wrapper -->

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<link href="https://cdn.jsdelivr.net/npm/summernote@0.8.18/dist/summernote-lite.min.css" rel="stylesheet">
<script src="https://cdn.jsdelivr.net/npm/summernote@0.8.18/dist/summernote-lite.min.js"></script>
<script>
    function toggleSidebar() {
        const sidebar = document.getElementById('adminSidebar');
        const overlay = document.getElementById('sidebarOverlay');
        sidebar.classList.toggle('show');
        overlay.classList.toggle('d-none');
    }

    $(document).ready(function() {
        // Lấy nội dung ban đầu từ hidden textarea (dùng khi edit)
        var initialContent = $('#noiDungHidden').val();
        var contextPath = '${pageContext.request.contextPath}';
        
        // Khởi tạo Summernote trên <div>, KHÔNG phải trên <textarea>
        // để tránh Summernote disable textarea và mất data khi submit
        $('#summernoteEditor').summernote({
            placeholder: 'Nhập nội dung chi tiết lịch trình ngày...',
            tabsize: 2,
            height: 320,
            toolbar: [
              ['style', ['style']],
              ['font', ['bold', 'italic', 'underline', 'clear']],
              ['color', ['color']],
              ['para', ['ul', 'ol', 'paragraph']],
              ['table', ['table']],
              ['insert', ['link', 'picture', 'video']],
              ['view', ['fullscreen', 'codeview', 'help']]
            ],
            callbacks: {
                // Upload ảnh lên server thay vì dùng base64 → tránh lỗi dữ liệu quá lớn
                onImageUpload: function(files) {
                    for (var i = 0; i < files.length; i++) {
                        uploadImageToServer(files[i]);
                    }
                }
            }
        });
        
        // Hàm upload ảnh lên server
        function uploadImageToServer(file) {
            var formData = new FormData();
            formData.append('imageFile', file, file.name);
            
            // Hiện loading
            $('#summernoteEditor').summernote('disable');
            
            fetch(contextPath + '/admin/upload-media', {
                method: 'POST',
                body: formData
            })
            .then(function(response) { return response.json(); })
            .then(function(data) {
                if (data.urls && data.urls.length > 0) {
                    // Chèn ảnh vào editor bằng URL (không dùng base64)
                    var imgUrl = data.urls[0];
                    // Đảm bảo URL đầy đủ
                    if (!imgUrl.startsWith('http') && !imgUrl.startsWith('/')) {
                        imgUrl = contextPath + '/assets/images/' + imgUrl;
                    }
                    $('#summernoteEditor').summernote('insertImage', imgUrl, file.name);
                } else if (data.error) {
                    alert('Lỗi upload ảnh: ' + data.error);
                }
            })
            .catch(function(err) {
                console.error('Upload error:', err);
                alert('Có lỗi khi tải ảnh lên. Vui lòng thử lại!');
            })
            .finally(function() {
                $('#summernoteEditor').summernote('enable');
            });
        }
        
        // Nạp nội dung cũ vào editor (trường hợp edit)
        if (initialContent && initialContent.trim() !== '') {
            $('#summernoteEditor').summernote('code', initialContent);
        }
        
        // === QUAN TRỌNG ===
        // Trước khi form submit, copy nội dung từ Summernote vào hidden textarea
        $('#itineraryForm').on('submit', function(e) {
            var content = $('#summernoteEditor').summernote('code');
            $('#noiDungHidden').val(content);
            
            // Kiểm tra tourId có hợp lệ không
            var tourId = $('input[name="tourId"]').val();
            if (!tourId || tourId === '0' || tourId.trim() === '') {
                e.preventDefault();
                alert('Lỗi: Không xác định được Tour. Vui lòng thoát và thử lại!');
                return false;
            }
            
            // Đảm bảo hidden textarea được enable để submit
            $('#noiDungHidden').prop('disabled', false);
            return true;
        });

        // Xử lý nút Tải ảnh lên
        $('#btnUploadHinhAnh').click(function() {
            $('#hinhAnhFile').click();
        });

        // Xử lý chọn file ảnh
        $('#hinhAnhFile').change(function() {
            var file = this.files[0];
            if (file) {
                var formData = new FormData();
                formData.append('imageFile', file, file.name);
                
                var oldText = $('#btnUploadHinhAnh').html();
                $('#btnUploadHinhAnh').html('<i class="fa-solid fa-spinner fa-spin"></i> Đang tải...').prop('disabled', true);
                
                fetch(contextPath + '/admin/upload-media', {
                    method: 'POST',
                    body: formData
                })
                .then(function(response) { return response.json(); })
                .then(function(data) {
                    if (data.urls && data.urls.length > 0) {
                        var imgUrl = data.urls[0];
                        $('#hinhAnh').val(imgUrl);
                        
                        var previewUrl = imgUrl;
                        if (!previewUrl.startsWith('http') && !previewUrl.startsWith('/')) {
                            previewUrl = contextPath + '/assets/images/' + previewUrl;
                        }
                        $('#hinhAnhPreview').attr('src', previewUrl).show();
                    } else if (data.error) {
                        alert('Lỗi upload ảnh: ' + data.error);
                    }
                })
                .catch(function(err) {
                    console.error('Upload error:', err);
                    alert('Có lỗi khi tải ảnh lên. Vui lòng thử lại!');
                })
                .finally(function() {
                    $('#btnUploadHinhAnh').html(oldText).prop('disabled', false);
                });
            }
        });
    });
</script>
</body>
</html>
