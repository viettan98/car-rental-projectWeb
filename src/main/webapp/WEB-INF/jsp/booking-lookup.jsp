<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Tra cứu đơn thuê - DriveEase</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="navbar.jspf" %>

    <section class="hero">
        <div class="hero-inner">
            <h1>Tra cứu đơn đặt xe</h1>
            <p>Nhập mã đặt xe để xem trạng thái đơn, lịch nhận/trả xe và tổng chi phí thuê.</p>
        </div>
    </section>

    <main class="container hero-overlap">
        <div class="card">
            <div class="card-header">
                <h2 class="card-title">Tìm kiếm theo mã đơn</h2>
            </div>

            <c:if test="${not empty bookingSuccess}">
                <div class="alert alert-success"><c:out value="${bookingSuccess}"/></div>
            </c:if>
            <c:if test="${not empty lookupError}">
                <div class="alert alert-error"><c:out value="${lookupError}"/></div>
            </c:if>

            <form action="<c:url value='/bookings/lookup'/>" method="get" class="filter-grid">
                <div class="form-group" style="grid-column: span 2;">
                    <label for="code">Mã đặt xe</label>
                    <input class="form-control" type="text" id="code" name="code" value="${searchedCode}" placeholder="VD: BK-SAMPLE01" required>
                </div>
                <div class="form-group">
                    <button class="btn btn-primary" type="submit">Tra cứu đơn</button>
                </div>
            </form>
        </div>

        <c:if test="${not empty booking}">
            <div class="card">
                <div class="card-header">
                    <h2 class="card-title">Chi tiết đơn — <c:out value="${booking.bookingCode}"/></h2>
                    <span class="status-pill"><c:out value="${booking.status}"/></span>
                </div>

                <ul class="spec-list">
                    <li class="spec-item">
                        <span>Xe thuê</span>
                        <strong><c:out value="${booking.car.make} ${booking.car.model}"/> (<c:out value="${booking.car.licensePlate}"/>)</strong>
                    </li>
                    <li class="spec-item">
                        <span>Khách hàng</span>
                        <strong><c:out value="${booking.customerName}"/></strong>
                    </li>
                    <li class="spec-item">
                        <span>Liên hệ</span>
                        <strong><c:out value="${booking.customerEmail}"/> | <c:out value="${booking.customerPhone}"/></strong>
                    </li>
                    <li class="spec-item">
                        <span>Số ngày thuê</span>
                        <strong><c:out value="${booking.rentalDays}"/> ngày</strong>
                    </li>
                    <li class="spec-item">
                        <span>Thời gian nhận xe</span>
                        <strong><c:out value="${booking.pickupDatetime}"/></strong>
                    </li>
                    <li class="spec-item">
                        <span>Thời gian trả xe</span>
                        <strong><c:out value="${booking.returnDatetime}"/></strong>
                    </li>
                    <li class="spec-item">
                        <span>Tổng tiền thuê</span>
                        <strong>$<c:out value="${booking.totalRentalCost}"/></strong>
                    </li>
                    <li class="spec-item">
                        <span>Tiền cọc hoàn lại</span>
                        <strong>$<c:out value="${booking.depositAmount}"/></strong>
                    </li>
                </ul>
            </div>
        </c:if>
    </main>
</body>
</html>