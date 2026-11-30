<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Vehicle &amp; Driver Allocation" scope="request" />
<c:set var="activeNav" value="allocations" scope="request" />
<%@ include file="includes/layout-top.jspf" %>

<div class="two-col">
    <div class="card">
        <div class="card-header">
            <h2>Allocate Vehicle &amp; Driver</h2>
        </div>

        <c:choose>
            <c:when test="${empty approvedRequests}">
                <p class="empty-state">No approved requests waiting for allocation.</p>
            </c:when>
            <c:otherwise>
                <form action="${pageContext.request.contextPath}/allocations" method="post">
                    <div class="form-group">
                        <label for="requestId">Approved Booking Request</label>
                        <select id="requestId" name="requestId" required>
                            <option value="">-- Select Approved Request --</option>
                            <c:forEach var="r" items="${approvedRequests}">
                                <option value="${r.requestId}">
                                    #<c:out value="${r.requestId}" /> - <c:out value="${r.staffName}" /> |
                                    <c:out value="${r.destination}" /> (<c:out value="${r.travelDate}" /> <c:out value="${r.travelTime}" />,
                                    <c:out value="${r.passengerCount}" /> pax)
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="vehicleId">Available Vehicle</label>
                        <select id="vehicleId" name="vehicleId" required>
                            <option value="">-- Select Vehicle --</option>
                            <c:forEach var="v" items="${availableVehicles}">
                                <option value="${v.vehicleId}">
                                    <c:out value="${v.vehicleNumber}" /> - <c:out value="${v.vehicleModel}" />
                                    (<c:out value="${v.vehicleType}" />, <c:out value="${v.seatingCapacity}" /> seats)
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="driverId">Available Driver</label>
                        <select id="driverId" name="driverId" required>
                            <option value="">-- Select Driver --</option>
                            <c:forEach var="d" items="${availableDrivers}">
                                <option value="${d.driverId}">
                                    <c:out value="${d.driverName}" /> (<c:out value="${d.phoneNumber}" />)
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <button type="submit" class="btn btn-primary btn-block">Allocate &amp; Schedule Trip</button>
                </form>
                <p class="muted" style="margin-top: 12px;">
                    Note: Allocation validates seating capacity, availability status, and prevents overlapping trips within 2 hours.
                </p>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <div class="card-header">
            <h2>Approved Requests Pending Allocation</h2>
        </div>
        <c:choose>
            <c:when test="${empty approvedRequests}">
                <p class="empty-state">All approved requests are currently allocated.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>Request</th>
                            <th>Staff</th>
                            <th>Destination</th>
                            <th>Schedule</th>
                            <th>Passengers</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="r" items="${approvedRequests}">
                            <tr>
                                <td>#<c:out value="${r.requestId}" /></td>
                                <td><c:out value="${r.staffName}" /></td>
                                <td><c:out value="${r.destination}" /></td>
                                <td><c:out value="${r.travelDate}" /> <c:out value="${r.travelTime}" /></td>
                                <td><c:out value="${r.passengerCount}" /></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="includes/layout-bottom.jspf" %>
