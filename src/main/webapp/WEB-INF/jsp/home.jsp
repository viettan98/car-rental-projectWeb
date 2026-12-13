<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>DriveEase - Nền tảng cho thuê xe &amp; báo giá tuyến</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="navbar.jspf" %>

    <main class="container">
        <section class="home-hero">
            <div>
                <h1>Thuê xe nhanh chóng, minh bạch chi phí mọi hành trình</h1>
                <p>Khám phá đội xe đa dạng từ 4 chỗ đến xe gia đình, xe du lịch, hoặc tra cứu báo giá theo tuyến đường từ điểm đi đến điểm đến.</p>
                <div class="hero-actions">
                    <a class="btn-magenta" href="<c:url value='/vehicles'/>">Khám phá xe cho thuê</a>
                    <a class="btn-outline-light" href="<c:url value='/quote'/>">Báo giá theo điểm đi - đến</a>
                </div>
            </div>
            <div>
                <div class="quote-result-box" style="margin-top:0; background:#ffffff; color:#1e1b4b;">
                    <div class="section-subheading">Dịch vụ nổi bật</div>
                    <p style="font-size:0.9rem; color:#4b5563; margin-bottom:10px;">Kiểm tra lịch trống theo khung giờ thực tế, chống trùng lịch đặt xe và chặn lịch bảo trì tự động.</p>
                    <a class="btn-dark" href="<c:url value='/bookings/lookup'/>">Tra cứu mã đặt xe</a>
                </div>
            </div>
        </section>

        <h2 class="section-subheading" style="margin-bottom:12px;">Chọn nhanh dòng xe</h2>
        <div class="quick-category-strip">
            <a class="quick-cat-card" href="<c:url value='/vehicles'/>?category=SEDAN">Xe 4 chỗ / Sedan</a>
            <a class="quick-cat-card" href="<c:url value='/vehicles'/>?category=SUV">Xe 5 - 7 chỗ / SUV</a>
            <a class="quick-cat-card" href="<c:url value='/vehicles'/>?category=MPV">Xe lớn / MPV</a>
            <a class="quick-cat-card" href="<c:url value='/vehicles'/>?category=HATCHBACK">Hatchback nhỏ gọn</a>
            <a class="quick-cat-card" href="<c:url value='/quote'/>">Báo giá có tài xế</a>
        </div>

        <h2 class="catalog-heading">Xe nổi bật hiện có</h2>
        <div class="catalog-grid">
            <c:forEach var="car" items="${featuredVehicles}">
                <article class="car-listing-card">
                    <div>
                        <div class="car-thumb-area">
                            <span class="car-top-badge"><c:out value="${car.category}"/></span>
                            <div class="car-model-badge"><c:out value="${car.make} ${car.model}"/></div>
                            <span class="car-mode-badge">Sẵn sàng</span>
                        </div>
                        <div class="car-listing-body">
                            <h3 class="car-listing-title">Thuê Xe <c:out value="${car.make} ${car.model}"/></h3>
                            <div class="car-rating-line">
                                <span class="car-rating-star">&#9733; 4,6</span> &middot; Biển số <c:out value="${car.licensePlate}"/>
                            </div>
                            <p class="car-listing-desc"><c:out value="${car.description}"/></p>
                            <div class="car-meta-row">
                                <span class="car-seat-info"><c:out value="${car.seatCount}"/> ghế &middot; <c:out value="${car.transmission}"/></span>
                                <span class="car-cat-pill">$<c:out value="${car.dailyRate}"/>/ngày</span>
                            </div>
                            <div class="car-support-note">Phản hồi nhanh &middot; Hỗ trợ 24/7</div>
                        </div>
                    </div>
                    <div class="car-listing-actions">
                        <a class="btn-magenta" style="padding:8px 10px; font-size:0.84rem;" href="<c:url value='/quote'/>">Nhận báo giá</a>
                        <a class="btn-dark" style="padding:8px 10px; font-size:0.84rem;" href="<c:url value='/vehicles/${car.id}'/>">Xem chi tiết</a>
                    </div>
                </article>
            </c:forEach>
        </div>
    </main>
</body>
</html>