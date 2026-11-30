<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Booking Requests" scope="request" />
<c:set var="activeNav" value="bookings" scope="request" />
<%@ include file="includes/layout-top.jspf" %>

<div class="card">
    <div class="card-header">
        <h2>
            <c:out value="${sessionScope.loggedInUser.role == 'ADMIN' ? 'All Staff Booking Requests' : 'My Booking Requests'}" />
        </h2>
        <c:if test="${sessionScope.loggedInUser.role == 'STAFF'}">
            <a href="${pageContext.request.contextPath}/bookings/new" class="btn btn-primary btn-sm">+ New Booking Request</a>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${empty requests}">
            <p class="empty-state">No booking requests found.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>ID</th>
                        <c:if test="${sessionScope.loggedInUser.role == 'ADMIN'}">
                            <th>Staff</th>
                        </c:if>
                        <th>Destination &amp; Purpose</th>
                        <th>Schedule</th>
                        <th>Passengers</th>
                        <th>Status</th>
                        <th>Allocation Details</th>
                        <c:if test="${sessionScope.loggedInUser.role == 'ADMIN'}">
                            <th>Admin Action</th>
                        </c:if>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="r" items="${requests}">
                        <tr>
                            <td>#<c:out value="${r.requestId}" /></td>
                            <c:if test="${sessionScope.loggedInUser.role == 'ADMIN'}">
                                <td>
                                    <c:out value="${r.staffName}" /><br>
                                    <span class="muted"><c:out value="${r.staffDepartment}" /></span>
                                </td>
                            </c:if>
                            <td>
                                <strong><c:out value="${r.destination}" /></strong><br>
                                <span class="muted"><c:out value="${r.purpose}" /></span>
                            </td>
                            <td><c:out value="${r.travelDate}" /> <c:out value="${r.travelTime}" /></td>
                            <td><c:out value="${r.passengerCount}" /></td>
                            <td>
                                <span class="badge ${r.requestStatus == 'APPROVED' ? 'badge-success' : (r.requestStatus == 'REJECTED' ? 'badge-danger' : 'badge-warning')}">
                                    <c:out value="${r.requestStatus}" />
                                </span>
                                <c:if test="${not empty r.adminRemarks}">
                                    <div class="muted"><c:out value="${r.adminRemarks}" /></div>
                                </c:if>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty r.allocatedVehicleNumber}">
                                        <c:out value="${r.allocatedVehicleNumber}" /> (<c:out value="${r.allocatedVehicleModel}" />)<br>
                                        <span class="muted">Driver: <c:out value="${r.allocatedDriverName}" /> (<c:out value="${r.allocatedDriverPhone}" />)</span><br>
                                        <span class="badge badge-info"><c:out value="${r.tripStatus}" /></span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="muted">Pending allocation</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <c:if test="${sessionScope.loggedInUser.role == 'ADMIN'}">
                                <td>
                                    <c:choose>
                                        <c:when test="${r.requestStatus == 'PENDING'}">
                                            <form action="${pageContext.request.contextPath}/bookings" method="post" class="inline-form">
                                                <input type="hidden" name="requestId" value="${r.requestId}">
                                                <input type="text" name="adminRemarks" placeholder="Optional remarks">
                                                <button type="submit" name="action" value="approve" class="btn btn-success btn-sm">Approve</button>
                                                <button type="submit" name="action" value="reject" class="btn btn-danger btn-sm">Reject</button>
                                            </form>
                                        </c:when>
                                        <c:when test="${r.requestStatus == 'APPROVED' && empty r.allocatedVehicleNumber}">
                                            <a href="${pageContext.request.contextPath}/allocations" class="btn btn-primary btn-sm">Allocate</a>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="muted">Reviewed</span>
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
