<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Error - College Vehicle Booking System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body class="login-page">
<div class="login-card">
    <div class="login-header">
        <h1><c:out value="${errorTitle}" default="Request Error" /></h1>
        <p>College Vehicle Booking System</p>
    </div>
    <div class="alert alert-error">
        <c:out value="${errorMessage}" default="The requested page could not be processed." />
    </div>
    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary btn-block">Return to Dashboard</a>
</div>
</body>
</html>
