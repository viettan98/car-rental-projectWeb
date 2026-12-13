<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Đơn hàng của tôi - DriveEase</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="navbar.jspf" %>

    <main class="container">
        <div class="quote-card" style="max-width:100%;">
            <h1 class="quote-title">Đơn hàng của <c:out value="${sessionScope.loggedInUser.fullName}"/></h1>
            <p style="color:#4b5563; margin-bottom:18px;">Danh sách đơn thuê đã đặt và đang xử lý của tài khoản khách hàng.</p>

            <c:choose>
                <c:when test="${empty myBookings}">
                    <p>Bạn chưa có đơn đặt xe nào.</p>
                </c:when>
                <c:otherwise>
                    <div style="overflow-x:auto;">
                        <table style="width:100%; border-collapse:collapse; font-size:0.9rem;">
                            <thead>
                                <tr style="border-bottom:2px solid #e5e7eb; text-align:left;">
                                    <th style="padding:10px;">Mã đơn</th>
                                    <th style="padding:10px;">Xe</th>
                                    <th style="padding:10px;">Nhận xe</th>
                                    <th style="padding:10px;">Trả xe</th>
                                    <th style="padding:10px;">Tổng tiền</th>
                                    <th style="padding:10px;">Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="b" items="${myBookings}">
                                    <tr style="border-bottom:1px solid #f1f5f9;">
                                        <td style="padding:10px;"><strong><c:out value="${b.bookingCode}"/></strong></td>
                                        <td style="padding:10px;"><c:out value="${b.car.make} ${b.car.model}"/></td>
                                        <td style="padding:10px;"><c:out value="${b.pickupDatetime}"/></td>
                                        <td style="padding:10px;"><c:out value="${b.returnDatetime}"/></td>
                                        <td style="padding:10px;">$<c:out value="${b.totalRentalCost}"/></td>
                                        <td style="padding:10px;"><span class="type-from-price"><c:out value="${b.status}"/></span></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </main>
</body>
</html>