<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản trị hệ thống - DriveEase</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="navbar.jspf" %>

    <main class="container">
        <c:if test="${not empty adminSuccess}">
            <div class="quote-result-box" style="margin-bottom:16px; color:#15803d; font-weight:700;"><c:out value="${adminSuccess}"/></div>
        </c:if>
        <c:if test="${not empty adminError}">
            <div class="quote-error-text" style="margin-bottom:16px;"><c:out value="${adminError}"/></div>
        </c:if>

        <div class="quote-card" style="max-width:100%;">
            <h1 class="quote-title">Tạo xe mới trong kho</h1>
            <form action="<c:url value='/admin/vehicles/create'/>" method="post" class="route-grid" style="grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));">
                <div>
                    <label class="route-label" for="licensePlate">Biển số</label>
                    <div class="route-input-box"><input type="text" id="licensePlate" name="licensePlate" required></div>
                </div>
                <div>
                    <label class="route-label" for="make">Hãng xe</label>
                    <div class="route-input-box"><input type="text" id="make" name="make" required></div>
                </div>
                <div>
                    <label class="route-label" for="modelName">Dòng xe</label>
                    <div class="route-input-box"><input type="text" id="modelName" name="modelName" required></div>
                </div>
                <div>
                    <label class="route-label" for="category">Loại xe</label>
                    <div class="route-input-box"><input type="text" id="category" name="category" placeholder="SEDAN / SUV / MPV" required></div>
                </div>
                <div>
                    <label class="route-label" for="seatCount">Số ghế</label>
                    <div class="route-input-box"><input type="number" id="seatCount" name="seatCount" min="2" max="45" required></div>
                </div>
                <div>
                    <label class="route-label" for="transmission">Hộp số</label>
                    <div class="route-input-box"><input type="text" id="transmission" name="transmission" placeholder="AUTOMATIC / MANUAL" required></div>
                </div>
                <div>
                    <label class="route-label" for="dailyRate">Giá / ngày ($)</label>
                    <div class="route-input-box"><input type="number" step="0.01" id="dailyRate" name="dailyRate" required></div>
                </div>
                <div>
                    <label class="route-label" for="depositAmount">Tiền cọc ($)</label>
                    <div class="route-input-box"><input type="number" step="0.01" id="depositAmount" name="depositAmount" required></div>
                </div>
                <div>
                    <label class="route-label" for="status">Trạng thái</label>
                    <div class="route-input-box">
                        <select id="status" name="status" style="border:none; outline:none; width:100%; background:transparent;">
                            <c:forEach var="st" items="${carStatuses}">
                                <option value="${st}"><c:out value="${st}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div>
                    <label class="route-label" for="description">Mô tả</label>
                    <div class="route-input-box"><input type="text" id="description" name="description"></div>
                </div>
                <div style="display:flex; align-items:flex-end;">
                    <button type="submit" class="btn-magenta" style="width:100%;">Thêm xe</button>
                </div>
            </form>
        </div>

        <div class="quote-card" style="max-width:100%;">
            <h2 class="quote-title">Trạng thái xe trong kho &amp; Chỉnh sửa / Xóa xe</h2>
            <div style="overflow-x:auto;">
                <table style="width:100%; border-collapse:collapse; font-size:0.85rem;">
                    <thead>
                        <tr style="border-bottom:2px solid #e5e7eb; text-align:left;">
                            <th style="padding:8px;">Biển số</th>
                            <th style="padding:8px;">Hãng &amp; Dòng</th>
                            <th style="padding:8px;">Loại</th>
                            <th style="padding:8px;">Ghế</th>
                            <th style="padding:8px;">Hộp số</th>
                            <th style="padding:8px;">Giá/ngày</th>
                            <th style="padding:8px;">Cọc</th>
                            <th style="padding:8px;">Trạng thái</th>
                            <th style="padding:8px;">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="car" items="${cars}">
                            <tr style="border-bottom:1px solid #f1f5f9;">
                                <form action="<c:url value='/admin/vehicles/${car.id}/update'/>" method="post">
                                    <td style="padding:6px;"><input type="text" name="licensePlate" value="${car.licensePlate}" style="width:90px;"></td>
                                    <td style="padding:6px;">
                                        <input type="text" name="make" value="${car.make}" style="width:85px;">
                                        <input type="text" name="modelName" value="${car.model}" style="width:95px;">
                                    </td>
                                    <td style="padding:6px;"><input type="text" name="category" value="${car.category}" style="width:80px;"></td>
                                    <td style="padding:6px;"><input type="number" name="seatCount" value="${car.seatCount}" style="width:55px;"></td>
                                    <td style="padding:6px;"><input type="text" name="transmission" value="${car.transmission}" style="width:95px;"></td>
                                    <td style="padding:6px;"><input type="number" step="0.01" name="dailyRate" value="${car.dailyRate}" style="width:75px;"></td>
                                    <td style="padding:6px;"><input type="number" step="0.01" name="depositAmount" value="${car.depositAmount}" style="width:75px;"></td>
                                    <td style="padding:6px;">
                                        <select name="status">
                                            <c:forEach var="st" items="${carStatuses}">
                                                <option value="${st}" ${car.status == st ? 'selected' : ''}><c:out value="${st}"/></option>
                                            </c:forEach>
                                        </select>
                                        <input type="hidden" name="description" value="${car.description}">
                                    </td>
                                    <td style="padding:6px; white-space:nowrap;">
                                        <button type="submit" class="btn-dark" style="padding:5px 9px; font-size:0.78rem;">Lưu</button>
                                </form>
                                        <form action="<c:url value='/admin/vehicles/${car.id}/delete'/>" method="post" style="display:inline;">
                                            <button type="submit" class="btn-magenta" style="padding:5px 9px; font-size:0.78rem;">Xóa</button>
                                        </form>
                                    </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="quote-card" style="max-width:100%;">
            <h2 class="quote-title">Xe đang được đặt (Chuyến đang hiệu lực)</h2>
            <div style="overflow-x:auto;">
                <table style="width:100%; border-collapse:collapse; font-size:0.88rem;">
                    <thead>
                        <tr style="border-bottom:2px solid #e5e7eb; text-align:left;">
                            <th style="padding:8px;">Mã đơn</th>
                            <th style="padding:8px;">Xe</th>
                            <th style="padding:8px;">Khách hàng</th>
                            <th style="padding:8px;">Nhận xe</th>
                            <th style="padding:8px;">Trả xe</th>
                            <th style="padding:8px;">Trạng thái</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="trip" items="${bookedTrips}">
                            <tr style="border-bottom:1px solid #f1f5f9;">
                                <td style="padding:8px;"><strong><c:out value="${trip.bookingCode}"/></strong></td>
                                <td style="padding:8px;"><c:out value="${trip.car.make} ${trip.car.model}"/> (<c:out value="${trip.car.licensePlate}"/>)</td>
                                <td style="padding:8px;"><c:out value="${trip.customerName}"/></td>
                                <td style="padding:8px;"><c:out value="${trip.pickupDatetime}"/></td>
                                <td style="padding:8px;"><c:out value="${trip.returnDatetime}"/></td>
                                <td style="padding:8px;"><span class="type-from-price"><c:out value="${trip.status}"/></span></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="quote-card" style="max-width:100%;">
            <h2 class="quote-title">Tất cả đơn hàng</h2>
            <div style="overflow-x:auto;">
                <table style="width:100%; border-collapse:collapse; font-size:0.88rem;">
                    <thead>
                        <tr style="border-bottom:2px solid #e5e7eb; text-align:left;">
                            <th style="padding:8px;">Mã đơn</th>
                            <th style="padding:8px;">Xe</th>
                            <th style="padding:8px;">Khách hàng</th>
                            <th style="padding:8px;">Tổng tiền</th>
                            <th style="padding:8px;">Trạng thái</th>
                            <th style="padding:8px;">Xử lý</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="b" items="${bookings}">
                            <tr style="border-bottom:1px solid #f1f5f9;">
                                <td style="padding:8px;"><strong><c:out value="${b.bookingCode}"/></strong></td>
                                <td style="padding:8px;"><c:out value="${b.car.make} ${b.car.model}"/></td>
                                <td style="padding:8px;"><c:out value="${b.customerName}"/></td>
                                <td style="padding:8px;">$<c:out value="${b.totalRentalCost}"/></td>
                                <td style="padding:8px;"><c:out value="${b.status}"/></td>
                                <td style="padding:8px;">
                                    <form action="<c:url value='/admin/bookings/${b.id}/approve'/>" method="post" style="display:inline;">
                                        <button type="submit" class="btn-dark" style="padding:5px 10px; font-size:0.78rem;">Duyệt</button>
                                    </form>
                                    <form action="<c:url value='/admin/bookings/${b.id}/cancel'/>" method="post" style="display:inline;">
                                        <button type="submit" class="btn-magenta" style="padding:5px 10px; font-size:0.78rem;">Hủy</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</body>
</html>