<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Thuê xe - DriveEase</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
    <script src="<c:url value='/js/search-filter.js'/>" defer></script>
</head>
<body>
    <%@ include file="navbar.jspf" %>

    <main class="container">
        <h1 class="catalog-heading">Thuê xe</h1>

        <div class="quote-card" style="max-width:100%; margin-bottom:24px;">
            <c:if test="${not empty searchError}">
                <div class="quote-error-text" style="margin-bottom:12px;"><c:out value="${searchError}"/></div>
            </c:if>
            <div id="client-date-warning" class="quote-error-text" style="display:none; margin-bottom:12px;"></div>

            <form id="vehicle-search-form" action="<c:url value='/vehicles'/>" method="get" class="route-grid" style="grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); align-items:end;">
                <div>
                    <label class="route-label" for="pickupDatetime">Ngày giờ nhận xe</label>
                    <div class="route-input-box">
                        <input type="datetime-local" id="pickupDatetime" name="pickupDatetime" value="${criteria.pickupDatetime}">
                    </div>
                </div>
                <div>
                    <label class="route-label" for="returnDatetime">Ngày giờ trả xe</label>
                    <div class="route-input-box">
                        <input type="datetime-local" id="returnDatetime" name="returnDatetime" value="${criteria.returnDatetime}">
                    </div>
                </div>
                <div>
                    <label class="route-label" for="category">Loại xe</label>
                    <div class="route-input-box">
                        <select id="category" name="category" style="border:none; outline:none; width:100%; background:transparent;">
                            <option value="">Tất cả loại xe</option>
                            <option value="SEDAN" ${criteria.category == 'SEDAN' ? 'selected' : ''}>Sedan / 4 chỗ</option>
                            <option value="SUV" ${criteria.category == 'SUV' ? 'selected' : ''}>SUV / Gầm cao</option>
                            <option value="MPV" ${criteria.category == 'MPV' ? 'selected' : ''}>MPV / Xe lớn</option>
                            <option value="HATCHBACK" ${criteria.category == 'HATCHBACK' ? 'selected' : ''}>Hatchback</option>
                        </select>
                    </div>
                </div>
                <div>
                    <label class="route-label" for="minSeats">Số ghế tối thiểu</label>
                    <div class="route-input-box">
                        <input type="number" id="minSeats" name="minSeats" min="1" max="45" value="${criteria.minSeats}" placeholder="VD: 4">
                    </div>
                </div>
                <div>
                    <button class="btn-magenta" style="width:100%;" type="submit">Lọc xe trống</button>
                </div>
            </form>
        </div>

        <c:choose>
            <c:when test="${empty vehicles}">
                <div class="quote-card" style="max-width:100%;">
                    <p>Không có xe trống phù hợp với bộ lọc hoặc khung giờ đã chọn.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="catalog-grid">
                    <c:forEach var="car" items="${vehicles}">
                        <article class="car-listing-card">
                            <div>
                                <div class="car-thumb-area">
                                    <span class="car-top-badge"><c:out value="${car.category}"/></span>
                                    <div class="car-model-badge"><c:out value="${car.make} ${car.model}"/></div>
                                    <span class="car-mode-badge">Có sẵn</span>
                                </div>
                                <div class="car-listing-body">
                                    <h2 class="car-listing-title">Thuê Xe <c:out value="${car.make} ${car.model}"/></h2>
                                    <div class="car-rating-line">
                                        <span class="car-rating-star">&#9733; 4,6</span> &middot; Google
                                    </div>
                                    <p class="car-listing-desc"><c:out value="${car.description}"/></p>
                                    <div class="car-meta-row">
                                        <span class="car-seat-info"><c:out value="${car.seatCount}"/> ghế</span>
                                        <span class="car-cat-pill"><c:out value="${car.category}"/></span>
                                    </div>
                                    <div class="car-support-note">Phản hồi 5 phút &middot; Hỗ trợ 24/7</div>
                                </div>
                            </div>
                            <div class="car-listing-actions">
                                <a class="btn-magenta" style="padding:8px 10px; font-size:0.84rem;" href="<c:url value='/quote'/>">Nhận báo giá</a>
                                <a class="btn-dark" style="padding:8px 10px; font-size:0.84rem;" href="<c:url value='/vehicles/${car.id}'/>?pickupDatetime=${criteria.pickupDatetime}&returnDatetime=${criteria.returnDatetime}">Xem chi tiết</a>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </main>
</body>
</html>