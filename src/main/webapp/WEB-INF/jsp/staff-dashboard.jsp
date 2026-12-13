<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Trang tài xế - DriveEase</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="navbar.jspf" %>

    <main class="container">
        <div class="quote-card" style="max-width:100%;">
            <h1 class="quote-title">Thông tin tài xế &amp; tình trạng xe sở hữu</h1>

            <div class="quote-result-box" style="margin-bottom:20px;">
                <div><strong>Họ tên:</strong> <c:out value="${staffUser.fullName}"/></div>
                <div><strong>Email:</strong> <c:out value="${staffUser.email}"/></div>
                <div><strong>Số điện thoại:</strong> <c:out value="${staffUser.phoneNumber}"/></div>
                <div><strong>Vai trò:</strong> <c:out value="${staffUser.role}"/></div>
            </div>

            <c:forEach var="car" items="${ownedCars}">
                <c:set var="activeTrips" value="${activeBookingsByCar[car.id]}"/>
                <div style="border:1px solid #e5e7eb; border-radius:16px; padding:18px; margin-bottom:16px;">
                    <h2 class="section-subheading"><c:out value="${car.make} ${car.model}"/> — Biển số: <c:out value="${car.licensePlate}"/></h2>
                    <p style="margin-bottom:10px;">Trạng thái xe: <strong><c:out value="${car.status}"/></strong></p>

                    <c:choose>
                        <c:when test="${empty activeTrips}">
                            <div class="type-from-price">Xe hiện đang rảnh — không có chuyến được đặt</div>
                        </c:when>
                        <c:otherwise>
                            <div style="color:#c026d3; font-weight:700; margin-bottom:8px;">Xe đang có chuyến được đặt:</div>
                            <c:forEach var="trip" items="${activeTrips}">
                                <div style="background:#faf5ff; border:1px solid #e9d5ff; border-radius:10px; padding:10px 14px; margin-bottom:8px;">
                                    <div><strong>Mã chuyến:</strong> <c:out value="${trip.bookingCode}"/> | <strong>Trạng thái:</strong> <c:out value="${trip.status}"/></div>
                                    <div><strong>Khách hàng:</strong> <c:out value="${trip.customerName}"/> (<c:out value="${trip.customerPhone}"/>)</div>
                                    <div><strong>Thời gian:</strong> <c:out value="${trip.pickupDatetime}"/> đến <c:out value="${trip.returnDatetime}"/></div>
                                </div>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:forEach>
        </div>
    </main>
</body>
</html>