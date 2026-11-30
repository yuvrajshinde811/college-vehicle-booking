<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Staff Dashboard" scope="request" />
<c:set var="activeNav" value="dashboard" scope="request" />
<%@ include file="includes/layout-top.jspf" %>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">My Requests</div>
        <div class="stat-value"><c:out value="${totalCount}" default="0" /></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Pending</div>
        <div class="stat-value"><c:out value="${pendingCount}" default="0" /></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Approved</div>
        <div class="stat-value"><c:out value="${approvedCount}" default="0" /></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Rejected</div>
        <div class="stat-value"><c:out value="${rejectedCount}" default="0" /></div>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h2>Recent Booking Requests</h2>
        <a href="${pageContext.request.contextPath}/bookings/new" class="btn btn-primary btn-sm">+ Submit New Request</a>
    </div>
    <c:choose>
        <c:when test="${empty recentRequests}">
            <p class="empty-state">No booking requests submitted yet.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Destination</th>
                        <th>Date &amp; Time</th>
                        <th>Passengers</th>
                        <th>Status</th>
                        <th>Allocated Vehicle / Driver</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="r" items="${recentRequests}">
                        <tr>
                            <td>#<c:out value="${r.requestId}" /></td>
                            <td><c:out value="${r.destination}" /></td>
                            <td><c:out value="${r.travelDate}" /> <c:out value="${r.travelTime}" /></td>
                            <td><c:out value="${r.passengerCount}" /></td>
                            <td>
                                <span class="badge ${r.requestStatus == 'APPROVED' ? 'badge-success' : (r.requestStatus == 'REJECTED' ? 'badge-danger' : 'badge-warning')}">
                                    <c:out value="${r.requestStatus}" />
                                </span>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty r.allocatedVehicleNumber}">
                                        <c:out value="${r.allocatedVehicleNumber}" /> (<c:out value="${r.allocatedVehicleModel}" />)<br>
                                        <span class="muted">Driver: <c:out value="${r.allocatedDriverName}" /> (<c:out value="${r.allocatedDriverPhone}" />)</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="muted">Not allocated yet</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="includes/layout-bottom.jspf" %>
