<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="New Vehicle Booking Request" scope="request" />
<c:set var="activeNav" value="new-booking" scope="request" />
<%@ include file="includes/layout-top.jspf" %>

<div class="card" style="max-width: 640px;">
    <div class="card-header">
        <h2>Submit Vehicle Booking Request</h2>
    </div>
    <form action="${pageContext.request.contextPath}/bookings" method="post">
        <input type="hidden" name="action" value="create">

        <div class="form-group">
            <label for="destination">Destination</label>
            <input type="text" id="destination" name="destination"
                   placeholder="e.g. Pune University Campus / Industrial Visit Site" required>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label for="travelDate">Travel Date</label>
                <input type="date" id="travelDate" name="travelDate" min="${minDate}" required>
            </div>
            <div class="form-group">
                <label for="travelTime">Travel Time</label>
                <input type="time" id="travelTime" name="travelTime" required>
            </div>
        </div>

        <div class="form-group">
            <label for="passengerCount">Number of Passengers</label>
            <input type="number" id="passengerCount" name="passengerCount" min="1" max="80" value="1" required>
        </div>

        <div class="form-group">
            <label for="purpose">Purpose of Travel</label>
            <textarea id="purpose" name="purpose" rows="3"
                      placeholder="Brief official reason for vehicle requirement" required></textarea>
        </div>

        <div style="display:flex; gap:10px;">
            <button type="submit" class="btn btn-primary">Submit Request</button>
            <a href="${pageContext.request.contextPath}/bookings" class="btn btn-secondary">View My Requests</a>
        </div>
    </form>
</div>

<%@ include file="includes/layout-bottom.jspf" %>
