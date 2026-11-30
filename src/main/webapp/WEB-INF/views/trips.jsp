<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Trip Records" scope="request" />
<c:set var="activeNav" value="trips" scope="request" />
<%@ include file="includes/layout-top.jspf" %>

<div class="card">
    <div class="card-header">
        <h2>
            <c:choose>
                <c:when test="${sessionScope.loggedInUser.role == 'DRIVER'}">My Assigned &amp; Completed Trips</c:when>
                <c:when test="${sessionScope.loggedInUser.role == 'STAFF'}">My Trip History</c:when>
                <c:otherwise>All College Trip Records</c:otherwise>
            </c:choose>
        </h2>
    </div>

    <c:choose>
        <c:when test="${empty trips}">
            <p class="empty-state">No trip records available yet.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Trip ID</th>
                        <th>Destination &amp; Schedule</th>
                        <th>Staff</th>
                        <th>Vehicle</th>
                        <th>Driver</th>
                        <th>Timing / Distance</th>
                        <th>Status</th>
                        <c:if test="${sessionScope.loggedInUser.role == 'ADMIN' || sessionScope.loggedInUser.role == 'DRIVER'}">
                            <th>Update Status</th>
                        </c:if>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="t" items="${trips}">
                        <tr>
                            <td>#<c:out value="${t.tripId}" /></td>
                            <td>
                                <strong><c:out value="${t.destination}" /></strong><br>
                                <span class="muted"><c:out value="${t.travelDate}" /> <c:out value="${t.travelTime}" /> (<c:out value="${t.passengerCount}" /> pax)</span>
                            </td>
                            <td><c:out value="${t.staffName}" /></td>
                            <td>
                                <c:out value="${t.vehicleNumber}" /><br>
                                <span class="muted"><c:out value="${t.vehicleModel}" /></span>
                            </td>
                            <td>
                                <c:out value="${t.driverName}" /><br>
                                <span class="muted"><c:out value="${t.driverPhone}" /></span>
                            </td>
                            <td>
                                <span class="muted">
                                    Start: <c:out value="${not empty t.startTime ? t.startTime : '-'}" /><br>
                                    End: <c:out value="${not empty t.endTime ? t.endTime : '-'}" /><br>
                                    Distance: <c:out value="${not empty t.distanceKm ? t.distanceKm : '-'}" /> km
                                </span>
                            </td>
                            <td>
                                <span class="badge ${t.tripStatus == 'COMPLETED' ? 'badge-success' : (t.tripStatus == 'IN_PROGRESS' ? 'badge-info' : (t.tripStatus == 'CANCELLED' ? 'badge-danger' : 'badge-warning'))}">
                                    <c:out value="${t.tripStatus}" />
                                </span>
                            </td>
                            <c:if test="${sessionScope.loggedInUser.role == 'ADMIN' || sessionScope.loggedInUser.role == 'DRIVER'}">
                                <td>
                                    <c:choose>
                                        <c:when test="${t.tripStatus == 'SCHEDULED' || t.tripStatus == 'IN_PROGRESS'}">
                                            <form action="${pageContext.request.contextPath}/trips" method="post" class="inline-form">
                                                <input type="hidden" name="tripId" value="${t.tripId}">
                                                <select name="tripStatus">
                                                    <c:if test="${t.tripStatus == 'SCHEDULED'}">
                                                        <option value="IN_PROGRESS">IN_PROGRESS</option>
                                                    </c:if>
                                                    <c:if test="${t.tripStatus == 'IN_PROGRESS'}">
                                                        <option value="COMPLETED">COMPLETED</option>
                                                    </c:if>
                                                    <c:if test="${sessionScope.loggedInUser.role == 'ADMIN'}">
                                                        <option value="CANCELLED">CANCELLED</option>
                                                    </c:if>
                                                </select>
                                                <c:if test="${t.tripStatus == 'IN_PROGRESS'}">
                                                    <input type="number" step="0.1" min="0" name="distanceKm" placeholder="km">
                                                </c:if>
                                                <button type="submit" class="btn btn-primary btn-sm">Update</button>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="muted">Finalized</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </c:if>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="includes/layout-bottom.jspf" %>
