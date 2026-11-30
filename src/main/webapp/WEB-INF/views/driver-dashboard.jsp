<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Driver Dashboard" scope="request" />
<c:set var="activeNav" value="dashboard" scope="request" />
<%@ include file="includes/layout-top.jspf" %>

<c:if test="${empty driverProfile}">
    <div class="alert alert-error">
        Your login account is not linked to a driver profile yet. Please contact the Transport Admin.
    </div>
</c:if>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Scheduled Trips</div>
        <div class="stat-value"><c:out value="${scheduledCount}" default="0" /></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">In Progress</div>
        <div class="stat-value"><c:out value="${inProgressCount}" default="0" /></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Completed Trips</div>
        <div class="stat-value"><c:out value="${completedCount}" default="0" /></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Current Availability</div>
        <div class="stat-value" style="font-size: 18px; margin-top: 10px;">
            <c:out value="${driverProfile.availabilityStatus}" default="N/A" />
        </div>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h2>My Assigned Trips</h2>
        <a href="${pageContext.request.contextPath}/trips" class="btn btn-primary btn-sm">Manage All Trips</a>
    </div>
    <c:choose>
        <c:when test="${empty assignedTrips}">
            <p class="empty-state">No trips assigned to you yet.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Trip ID</th>
                        <th>Destination</th>
                        <th>Schedule</th>
                        <th>Vehicle</th>
                        <th>Staff</th>
                        <th>Status</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="t" items="${assignedTrips}">
                        <tr>
                            <td>#<c:out value="${t.tripId}" /></td>
                            <td><c:out value="${t.destination}" /></td>
                            <td><c:out value="${t.travelDate}" /> <c:out value="${t.travelTime}" /></td>
                            <td><c:out value="${t.vehicleNumber}" /> (<c:out value="${t.vehicleModel}" />)</td>
                            <td><c:out value="${t.staffName}" /></td>
                            <td>
                                <span class="badge ${t.tripStatus == 'COMPLETED' ? 'badge-success' : (t.tripStatus == 'IN_PROGRESS' ? 'badge-info' : (t.tripStatus == 'CANCELLED' ? 'badge-danger' : 'badge-warning'))}">
                                    <c:out value="${t.tripStatus}" />
                                </span>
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
