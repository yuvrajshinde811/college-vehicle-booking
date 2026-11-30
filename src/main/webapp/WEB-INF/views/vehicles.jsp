<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Vehicle Management" scope="request" />
<c:set var="activeNav" value="vehicles" scope="request" />
<%@ include file="includes/layout-top.jspf" %>

<div class="two-col">
    <div class="card">
        <div class="card-header">
            <h2><c:out value="${not empty editVehicle ? 'Edit Vehicle' : 'Add Vehicle'}" /></h2>
        </div>
        <form action="${pageContext.request.contextPath}/vehicles" method="post">
            <input type="hidden" name="action" value="${not empty editVehicle ? 'update' : 'add'}">
            <c:if test="${not empty editVehicle}">
                <input type="hidden" name="vehicleId" value="${editVehicle.vehicleId}">
            </c:if>

            <div class="form-group">
                <label for="vehicleNumber">Vehicle Number</label>
                <input type="text" id="vehicleNumber" name="vehicleNumber"
                       placeholder="e.g. MH12AB1234"
                       value="<c:out value='${editVehicle.vehicleNumber}' />" required>
            </div>

            <div class="form-group">
                <label for="vehicleModel">Vehicle Model</label>
                <input type="text" id="vehicleModel" name="vehicleModel"
                       placeholder="e.g. Tata Winger / Innova"
                       value="<c:out value='${editVehicle.vehicleModel}' />" required>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="vehicleType">Vehicle Type</label>
                    <select id="vehicleType" name="vehicleType" required>
                        <option value="Bus" ${editVehicle.vehicleType == 'Bus' ? 'selected' : ''}>Bus</option>
                        <option value="Van" ${editVehicle.vehicleType == 'Van' ? 'selected' : ''}>Van</option>
                        <option value="SUV" ${editVehicle.vehicleType == 'SUV' ? 'selected' : ''}>SUV</option>
                        <option value="Sedan" ${editVehicle.vehicleType == 'Sedan' ? 'selected' : ''}>Sedan</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="seatingCapacity">Seating Capacity</label>
                    <input type="number" id="seatingCapacity" name="seatingCapacity" min="1" max="80"
                           value="${not empty editVehicle ? editVehicle.seatingCapacity : 4}" required>
                </div>
            </div>

            <div class="form-group">
                <label for="availabilityStatus">Availability Status</label>
                <select id="availabilityStatus" name="availabilityStatus" required>
                    <option value="AVAILABLE" ${editVehicle.availabilityStatus == 'AVAILABLE' ? 'selected' : ''}>AVAILABLE</option>
                    <option value="IN_USE" ${editVehicle.availabilityStatus == 'IN_USE' ? 'selected' : ''}>IN_USE</option>
                    <option value="MAINTENANCE" ${editVehicle.availabilityStatus == 'MAINTENANCE' ? 'selected' : ''}>MAINTENANCE</option>
                </select>
            </div>

            <button type="submit" class="btn btn-primary btn-block">
                <c:out value="${not empty editVehicle ? 'Update Vehicle' : 'Add Vehicle'}" />
            </button>
            <c:if test="${not empty editVehicle}">
                <a href="${pageContext.request.contextPath}/vehicles" class="btn btn-secondary btn-block" style="margin-top:8px;">Cancel Edit</a>
            </c:if>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <h2>College Fleet</h2>
            <div>
                <a href="${pageContext.request.contextPath}/vehicles"
                   class="btn btn-sm ${activeFilter == 'ALL' ? 'btn-primary' : 'btn-secondary'}">All</a>
                <a href="${pageContext.request.contextPath}/vehicles?filter=AVAILABLE"
                   class="btn btn-sm ${activeFilter == 'AVAILABLE' ? 'btn-primary' : 'btn-secondary'}">Available Only</a>
            </div>
        </div>
        <c:choose>
            <c:when test="${empty vehicles}">
                <p class="empty-state">No vehicles found.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Number</th>
                            <th>Model &amp; Type</th>
                            <th>Seats</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="v" items="${vehicles}">
                            <tr>
                                <td>#<c:out value="${v.vehicleId}" /></td>
                                <td><strong><c:out value="${v.vehicleNumber}" /></strong></td>
                                <td><c:out value="${v.vehicleModel}" /> (<c:out value="${v.vehicleType}" />)</td>
                                <td><c:out value="${v.seatingCapacity}" /></td>
                                <td>
                                    <span class="badge ${v.availabilityStatus == 'AVAILABLE' ? 'badge-success' : (v.availabilityStatus == 'IN_USE' ? 'badge-info' : 'badge-danger')}">
                                        <c:out value="${v.availabilityStatus}" />
                                    </span>
                                </td>
                                <td>
                                    <div class="inline-form">
                                        <a href="${pageContext.request.contextPath}/vehicles?editId=${v.vehicleId}" class="btn btn-secondary btn-sm">Edit</a>
                                        <form action="${pageContext.request.contextPath}/vehicles" method="post" class="inline-form">
                                            <input type="hidden" name="action" value="status">
                                            <input type="hidden" name="vehicleId" value="${v.vehicleId}">
                                            <select name="availabilityStatus">
                                                <option value="AVAILABLE" ${v.availabilityStatus == 'AVAILABLE' ? 'selected' : ''}>AVAILABLE</option>
                                                <option value="IN_USE" ${v.availabilityStatus == 'IN_USE' ? 'selected' : ''}>IN_USE</option>
                                                <option value="MAINTENANCE" ${v.availabilityStatus == 'MAINTENANCE' ? 'selected' : ''}>MAINTENANCE</option>
                                            </select>
                                            <button type="submit" class="btn btn-primary btn-sm">Set</button>
                                        </form>
                                    </div>
                                </td>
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
