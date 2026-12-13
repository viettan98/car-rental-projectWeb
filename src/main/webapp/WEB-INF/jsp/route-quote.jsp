<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Báo giá thuê xe - DriveEase</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
    <script src="<c:url value='/js/route-quote.js'/>" defer></script>
</head>
<body>
    <%@ include file="navbar.jspf" %>

    <main class="container">
        <div class="quote-card">
            <h1 class="quote-title">Báo giá thuê xe có tài xế</h1>

            <div class="route-grid">
                <div>
                    <label class="route-label" for="originInput">Điểm đi</label>
                    <div class="route-input-box">
                        <span>&#9673;</span>
                        <input type="text" id="originInput" placeholder="VD: Sân bay Tân Sơn Nhất">
                    </div>
                </div>
                <div>
                    <label class="route-label" for="destinationInput">Điểm đến</label>
                    <div class="route-input-box">
                        <span>&#128205;</span>
                        <input type="text" id="destinationInput" placeholder="VD: Đà Lạt">
                    </div>
                </div>
            </div>

            <div class="suggestions-row">
                <span class="suggestions-label">Gợi ý gần bạn</span>
                <button type="button" class="suggestion-chip" data-target="origin" data-value="Sân bay Tân Sơn Nhất">&#9992; Sân bay Tân Sơn Nhất</button>
                <button type="button" class="suggestion-chip" data-target="origin" data-value="Bến xe Sài Gòn">&#128652; Bến xe Sài Gòn</button>
                <button type="button" class="suggestion-chip" data-target="origin" data-value="Ga Sài Gòn">&#128646; Ga Sài Gòn</button>
            </div>

            <h2 class="section-subheading">Chọn loại xe</h2>
            <div class="passenger-hint">Bạn đi mấy người?</div>
            <div class="passenger-pills">
                <button type="button" class="passenger-pill active" data-seats="1-3">1–3</button>
                <button type="button" class="passenger-pill" data-seats="4-6">4–6</button>
                <button type="button" class="passenger-pill" data-seats="7-15">7–15</button>
                <button type="button" class="passenger-pill" data-seats="16-28">16–28</button>
                <button type="button" class="passenger-pill" data-seats="29-45">29–45</button>
            </div>

            <div class="vehicle-type-carousel">
                <div class="type-option-card selected" data-type="4-SEATER">
                    <span class="type-check">&#10003;</span>
                    <div class="type-icon-box">&#128663;</div>
                    <div class="type-name">4 chỗ</div>
                    <span class="type-from-price">Từ 270.000đ</span>
                </div>
                <div class="type-option-card" data-type="7-SEATER">
                    <span class="type-check">&#10003;</span>
                    <div class="type-icon-box">&#128665;</div>
                    <div class="type-name">7 chỗ</div>
                    <span class="type-from-price">Từ 360.000đ</span>
                </div>
                <div class="type-option-card" data-type="16-SEATER">
                    <span class="type-check">&#10003;</span>
                    <div class="type-icon-box">&#128656;</div>
                    <div class="type-name">16 chỗ</div>
                    <span class="type-from-price">Từ 720.000đ</span>
                </div>
                <div class="type-option-card" data-type="29-SEATER">
                    <span class="type-check">&#10003;</span>
                    <div class="type-icon-box">&#128652;</div>
                    <div class="type-name">29 chỗ</div>
                    <span class="type-from-price">Từ 2.250.000đ</span>
                </div>
                <div class="type-option-card" data-type="45-SEATER">
                    <span class="type-check">&#10003;</span>
                    <div class="type-icon-box">&#128653;</div>
                    <div class="type-name">45 chỗ</div>
                    <span class="type-from-price">Từ 2.700.000đ</span>
                </div>
                <div class="type-option-card" data-type="SLEEPER">
                    <span class="type-check">&#10003;</span>
                    <div class="type-icon-box">&#128716;</div>
                    <div class="type-name">Giường nằm</div>
                    <span class="type-from-price">Từ 2.840.000đ</span>
                </div>
                <div class="type-option-card" data-type="PICKUP">
                    <span class="type-check">&#10003;</span>
                    <div class="type-icon-box">&#128667;</div>
                    <div class="type-name">Bán tải</div>
                    <span class="type-from-price">Từ 360.000đ</span>
                </div>
                <div class="type-option-card" data-type="LIMOUSINE">
                    <span class="type-check">&#128654;</span>
                    <div class="type-icon-box">&#128664;</div>
                    <div class="type-name">Limousine</div>
                    <span class="type-from-price">Từ 1.350.000đ</span>
                </div>
            </div>

            <div class="trip-type-bar">
                <div class="trip-toggle-group">
                    <button type="button" class="trip-mode-btn active" data-trip="ONE_WAY">&#8594; Một chiều</button>
                    <button type="button" class="trip-mode-btn" data-trip="ROUND_TRIP">&#8644; Khứ hồi</button>
                </div>
            </div>

            <button type="button" id="checkQuoteBtn" class="btn-magenta" style="width:100%;">Xem giá ngay</button>
            <div id="quoteErrorMsg" class="quote-error-text" style="display:none;"></div>

            <div id="quoteResultBox" class="quote-result-box" style="display:none;">
                <div style="font-weight:800; font-size:1.05rem; margin-bottom:6px;">Báo giá dự kiến hành trình</div>
                <div id="quoteRouteText" style="font-size:0.92rem; color:#374151; margin-bottom:6px;"></div>
                <div id="quotePriceText" style="font-size:1.35rem; font-weight:800; color:#c026d3;"></div>
            </div>
        </div>
    </main>
</body>
</html>