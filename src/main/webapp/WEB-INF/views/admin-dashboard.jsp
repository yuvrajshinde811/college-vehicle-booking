<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Dashboard" scope="request" />
<c:set var="activeNav" value="dashboard" scope="request" />
<%@ include file="includes/layout-top.jspf" %>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Total Requests</div>
        <div class="stat-value"><c:out value="${stats.totalRequests}" default="0" /></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Pending Approval</div>
        <div class="stat-value"><c:out value="${stats.pendingRequests}" default="0" /></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Available Vehicles</div>
        <div class="stat-value"><c:out value="${stats.availableVehicles}" default="0" /> / <c:out value="${stats.totalVehicles}" default="0" /></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Available Drivers</div>
        <div class="stat-value"><c:out value="${stats.availableDrivers}" default="0" /> / <c:out value="${stats.totalDrivers}" default="0" /></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Completed Trips</div>
        <div class="stat-value"><c:out value="${stats.completedTrips}" default="0" /> / <c:out value="${stats.totalTrips}" default="0" /></div>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h2>Latest Booking Requests</h2>
        <div>
            <a href="${pageContext.request.contextPath}/bookings" class="btn btn-secondary btn-sm">All Requests</a>
            <a href="${pageContext.request.contextPath}/allocations" class="btn btn-primary btn-sm">Allocate Trips</a>
        </div>
    </div>
    <c:choose>
        <c:when test="${empty recentRequests}">
            <p class="empty-state">No booking requests recorded.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Staff</th>
                        <th>Destination</th>
                        <th>Schedule</th>
                        <th>Passengers</th>
                        <th>Status</th>
                        <th>Trip</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="r" items="${recentRequests}">
                        <tr>
                            <td>#<c:out value="${r.requestId}" /></td>
                            <td>
                                <c:out value="${r.staffName}" /><br>
                                <span class="muted"><c:out value="${r.staffDepartment}" /></span>
                            </td>
                            <td><c:out value="${r.destination}" /></td>
                            <td><c:out value="${r.travelDate}" /> <c:out value="${r.travelTime}" /></td>
                            <td><c:out value="${r.passengerCount}" /></td>
                            <td>
                                <span class="badge ${r.requestStatus == 'APPROVED' ? 'badge-success' : (r.requestStatus == 'REJECTED' ? 'badge-danger' : 'badge-warning')}">
                                    <c:out value="${r.requestStatus}" />
                                </span>
                            </td>
                            <td>
                                <c:out value="${not empty r.tripStatus ? r.tripStatus : 'Unallocated'}" />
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
