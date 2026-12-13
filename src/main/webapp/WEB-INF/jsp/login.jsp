<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Đăng nhập - DriveEase</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="navbar.jspf" %>

    <main class="container">
        <div class="quote-card" style="max-width:520px;">
            <h1 class="quote-title">Đăng nhập hệ thống</h1>

            <c:if test="${not empty loginError}">
                <div class="quote-error-text" style="margin-bottom:14px;"><c:out value="${loginError}"/></div>
            </c:if>

            <form action="<c:url value='/login'/>" method="post">
                <div style="margin-bottom:14px;">
                    <label class="route-label" for="email">Email tài khoản</label>
                    <div class="route-input-box">
                        <input type="email" id="email" name="email" placeholder="VD: customer@carrental.edu" required>
                    </div>
                </div>
                <div style="margin-bottom:20px;">
                    <label class="route-label" for="password">Mật khẩu</label>
                    <div class="route-input-box">
                        <input type="password" id="password" name="password" placeholder="Nhập mật khẩu" required>
                    </div>
                </div>
                <button type="submit" class="btn-magenta" style="width:100%;">Đăng nhập</button>
            </form>

            <div class="quote-result-box" style="margin-top:20px; font-size:0.85rem;">
                <div style="font-weight:700; margin-bottom:6px;">Tài khoản mẫu để kiểm thử:</div>
                <div>Admin: <strong>admin@carrental.edu</strong> / <strong>admin123</strong></div>
                <div>Khách hàng: <strong>customer@carrental.edu</strong> / <strong>customer123</strong></div>
                <div>Nhân viên (Tài xế): <strong>staff@carrental.edu</strong> / <strong>staff123</strong></div>
            </div>
        </div>
    </main>
</body>
</html>