<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><c:out value="${car.make} ${car.model}"/> - Vehicle Details &amp; Booking</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
    <script src="<c:url value='/js/pricing-calculator.js'/>" defer></script>
</head>
<body>
    <header class="topbar">
        <div class="topbar-inner">
            <a class="brand" href="<c:url value='/vehicles'/>">
                <span>DriveEase Rental</span>
                <span class="brand-badge">FLEET PORTAL</span>
            </a>
            <nav class="nav-links">
                <a href="<c:url value='/vehicles'/>">Vehicles</a>
                <a href="<c:url value='/bookings/lookup'/>">Booking Lookup</a>
                <a href="<c:url value='/admin'/>">Admin Panel</a>
            </nav>
        </div>
    </header>

    <section class="hero">
        <div class="hero-inner">
            <h1><c:out value="${car.make} ${car.model}"/></h1>
            <p>Review full vehicle specifications, choose optional add-ons, verify transparent pricing, and submit your reservation.</p>
        </div>
    </section>

    <main class="container hero-overlap">
        <div class="detail-layout">
            <div class="card">
                <div class="card-header">
                    <h2 class="card-title">Vehicle Specifications</h2>
                    <span class="vehicle-plate"><c:out value="${car.licensePlate}"/></span>
                </div>
                <p class="vehicle-desc"><c:out value="${car.description}"/></p>

                <ul class="spec-list">
                    <li class="spec-item">
                        <span>Category</span>
                        <strong><c:out value="${car.category}"/></strong>
                    </li>
                    <li class="spec-item">
                        <span>Seating Capacity</span>
                        <strong><c:out value="${car.seatCount}"/> Passengers</strong>
                    </li>
                    <li class="spec-item">
                        <span>Transmission</span>
                        <strong><c:out value="${car.transmission}"/></strong>
                    </li>
                    <li class="spec-item">
                        <span>Fleet Status</span>
                        <strong><c:out value="${car.status}"/></strong>
                    </li>
                    <li class="spec-item">
                        <span>Daily Rental Rate</span>
                        <strong>$<c:out value="${car.dailyRate}"/> / day</strong>
                    </li>
                    <li class="spec-item">
                        <span>Security Deposit</span>
                        <strong>$<c:out value="${car.depositAmount}"/></strong>
                    </li>
                </ul>
            </div>

            <div class="card">
                <div class="card-header">
                    <h2 class="card-title">Reservation &amp; Cost Calculator</h2>
                </div>

                <c:if test="${not empty bookingError}">
                    <div class="alert alert-error"><c:out value="${bookingError}"/></div>
                </c:if>
                <c:if test="${not empty pricingError}">
                    <div class="alert alert-error"><c:out value="${pricingError}"/></div>
                </c:if>
                <div id="pricing-live-error" class="alert alert-error" style="display:none;"></div>

                <form id="booking-form" action="<c:url value='/bookings'/>" method="post" data-car-id="${car.id}">
                    <input type="hidden" name="carId" value="${car.id}">

                    <div class="filter-grid" style="margin-bottom: 14px;">
                        <div class="form-group">
                            <label for="customerName">Full Name</label>
                            <input class="form-control" type="text" id="customerName" name="customerName" value="${bookingForm.customerName}" placeholder="Alex Nguyen" required>
                        </div>
                        <div class="form-group">
                            <label for="customerPhone">Phone Number</label>
                            <input class="form-control" type="text" id="customerPhone" name="customerPhone" value="${bookingForm.customerPhone}" placeholder="0901234567" required>
                        </div>
                    </div>

                    <div class="form-group" style="margin-bottom: 14px;">
                        <label for="customerEmail">Email Address</label>
                        <input class="form-control" type="email" id="customerEmail" name="customerEmail" value="${bookingForm.customerEmail}" placeholder="alex@example.com" required>
                    </div>

                    <div class="filter-grid" style="margin-bottom: 14px;">
                        <div class="form-group">
                            <label for="pickupDatetime">Pickup Date &amp; Time</label>
                            <input class="form-control" type="datetime-local" id="pickupDatetime" name="pickupDatetime" value="${bookingForm.pickupDatetime}" required>
                        </div>
                        <div class="form-group">
                            <label for="returnDatetime">Return Date &amp; Time</label>
                            <input class="form-control" type="datetime-local" id="returnDatetime" name="returnDatetime" value="${bookingForm.returnDatetime}" required>
                        </div>
                    </div>

                    <div class="form-group">
                        <label>Optional Add-ons (Billed Per Rental Day)</label>
                        <div class="addon-list">
                            <c:forEach var="addon" items="${addonOptions}">
                                <div class="addon-row">
                                    <label>
                                        <input type="checkbox" class="addon-checkbox" name="selectedAddons" value="${addon.code}">
                                        <span><c:out value="${addon.label}"/></span>
                                    </label>
                                    <strong>+$<c:out value="${addon.dailyFee}"/>/day</strong>
                                </div>
                            </c:forEach>
                        </div>
                    </div>

                    <div class="pricing-summary-box">
                        <div class="pricing-line">
                            <span>Rental Duration</span>
                            <span><strong id="summary-days"><c:out value="${pricingSummary != null ? pricingSummary.rentalDays : 0}"/></strong> day(s)</span>
                        </div>
                        <div class="pricing-line">
                            <span>Base Rental Cost</span>
                            <span>$<strong id="summary-base"><c:out value="${pricingSummary != null ? pricingSummary.baseRentalCost : '0.00'}"/></strong></span>
                        </div>
                        <div class="pricing-line">
                            <span>Add-ons Cost</span>
                            <span>$<strong id="summary-addons"><c:out value="${pricingSummary != null ? pricingSummary.addonsCost : '0.00'}"/></strong></span>
                        </div>
                        <div class="pricing-line">
                            <span>Refundable Deposit (Paid at Pickup)</span>
                            <span>$<strong id="summary-deposit"><c:out value="${car.depositAmount}"/></strong></span>
                        </div>
                        <div class="pricing-total">
                            <span>Total Rental Cost</span>
                            <span>$<strong id="summary-total"><c:out value="${pricingSummary != null ? pricingSummary.totalRentalCost : '0.00'}"/></strong></span>
                        </div>
                    </div>

                    <button class="btn btn-primary" style="width: 100%;" type="submit">Confirm Reservation</button>
                </form>
            </div>
        </div>
    </main>
</body>
</html>