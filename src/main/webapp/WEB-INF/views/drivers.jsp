<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Driver Management" scope="request" />
<c:set var="activeNav" value="drivers" scope="request" />
<%@ include file="includes/layout-top.jspf" %>

<div class="two-col">
    <div class="card">
        <div class="card-header">
            <h2><c:out value="${not empty editDriver ? 'Edit Driver' : 'Add Driver'}" /></h2>
        </div>
        <form action="${pageContext.request.contextPath}/drivers" method="post">
            <input type="hidden" name="action" value="${not empty editDriver ? 'update' : 'add'}">
            <c:if test="${not empty editDriver}">
                <input type="hidden" name="driverId" value="${editDriver.driverId}">
            </c:if>

            <div class="form-group">
                <label for="driverName">Driver Name</label>
                <input type="text" id="driverName" name="driverName"
                       value="<c:out value='${editDriver.driverName}' />" required>
            </div>

            <div class="form-group">
                <label for="phoneNumber">Phone Number</label>
                <input type="text" id="phoneNumber" name="phoneNumber"
                       placeholder="10-digit mobile number"
                       value="<c:out value='${editDriver.phoneNumber}' />" required>
            </div>

            <div class="form-group">
                <label for="licenseNumber">License Number</label>
                <input type="text" id="licenseNumber" name="licenseNumber"
                       placeholder="e.g. MH1220200012345"
                       value="<c:out value='${editDriver.licenseNumber}' />" required>
            </div>

            <div class="form-group">
                <label for="availabilityStatus">Availability Status</label>
                <select id="availabilityStatus" name="availabilityStatus" required>
                    <option value="AVAILABLE" ${editDriver.availabilityStatus == 'AVAILABLE' ? 'selected' : ''}>AVAILABLE</option>
                    <option value="ON_TRIP" ${editDriver.availabilityStatus == 'ON_TRIP' ? 'selected' : ''}>ON_TRIP</option>
                    <option value="UNAVAILABLE" ${editDriver.availabilityStatus == 'UNAVAILABLE' ? 'selected' : ''}>UNAVAILABLE</option>
                </select>
            </div>

            <c:if test="${empty editDriver}">
                <div class="form-group">
                    <label for="createLogin">Portal Login Account</label>
                    <select id="createLogin" name="createLogin" onchange="toggleLoginFields(this.value)">
                        <option value="no">Link Existing User / None</option>
                        <option value="yes">Create New Driver Login Account</option>
                    </select>
                </div>

                <div id="existingUserBox" class="form-group">
                    <label for="userId">Existing Driver User (Optional)</label>
                    <select id="userId" name="userId">
                        <option value="">-- No Login Linked --</option>
                        <c:forEach var="u" items="${unlinkedDriverUsers}">
                            <option value="${u.userId}"><c:out value="${u.fullName}" /> (<c:out value="${u.username}" />)</option>
                        </c:forEach>
                    </select>
                </div>

                <div id="newLoginBox" style="display:none;">
                    <div class="form-group">
                        <label for="loginUsername">Driver Username</label>
                        <input type="text" id="loginUsername" name="loginUsername">
                    </div>
                    <div class="form-group">
                        <label for="loginEmail">Driver Email</label>
                        <input type="email" id="loginEmail" name="loginEmail">
                    </div>
                    <div class="form-group">
                        <label for="loginPassword">Initial Password</label>
                        <input type="password" id="loginPassword" name="loginPassword">
                    </div>
                </div>
            </c:if>

            <button type="submit" class="btn btn-primary btn-block">
                <c:out value="${not empty editDriver ? 'Update Driver' : 'Add Driver'}" />
            </button>
            <c:if test="${not empty editDriver}">
                <a href="${pageContext.request.contextPath}/drivers" class="btn btn-secondary btn-block" style="margin-top:8px;">Cancel Edit</a>
            </c:if>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <h2>Registered Drivers</h2>
            <div>
                <a href="${pageContext.request.contextPath}/drivers"
                   class="btn btn-sm ${activeFilter == 'ALL' ? 'btn-primary' : 'btn-secondary'}">All</a>
                <a href="${pageContext.request.contextPath}/drivers?filter=AVAILABLE"
                   class="btn btn-sm ${activeFilter == 'AVAILABLE' ? 'btn-primary' : 'btn-secondary'}">Available Only</a>
            </div>
        </div>
        <c:choose>
            <c:when test="${empty drivers}">
                <p class="empty-state">No drivers found.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Name</th>
                            <th>Phone</th>
                            <th>License</th>
                            <th>Login Account</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="d" items="${drivers}">
                            <tr>
                                <td>#<c:out value="${d.driverId}" /></td>
                                <td><strong><c:out value="${d.driverName}" /></strong></td>
                                <td><c:out value="${d.phoneNumber}" /></td>
                                <td><c:out value="${d.licenseNumber}" /></td>
                                <td>
                                    <c:out value="${not empty d.username ? d.username : 'Not linked'}" />
                                </td>
                                <td>
                                    <span class="badge ${d.availabilityStatus == 'AVAILABLE' ? 'badge-success' : (d.availabilityStatus == 'ON_TRIP' ? 'badge-info' : 'badge-danger')}">
                                        <c:out value="${d.availabilityStatus}" />
                                    </span>
                                </td>
                                <td>
                                    <div class="inline-form">
                                        <a href="${pageContext.request.contextPath}/drivers?editId=${d.driverId}" class="btn btn-secondary btn-sm">Edit</a>
                                        <form action="${pageContext.request.contextPath}/drivers" method="post" class="inline-form">
                                            <input type="hidden" name="action" value="status">
                                            <input type="hidden" name="driverId" value="${d.driverId}">
                                            <select name="availabilityStatus">
                                                <option value="AVAILABLE" ${d.availabilityStatus == 'AVAILABLE' ? 'selected' : ''}>AVAILABLE</option>
                                                <option value="ON_TRIP" ${d.availabilityStatus == 'ON_TRIP' ? 'selected' : ''}>ON_TRIP</option>
                                                <option value="UNAVAILABLE" ${d.availabilityStatus == 'UNAVAILABLE' ? 'selected' : ''}>UNAVAILABLE</option>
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

<script>
function toggleLoginFields(val) {
    var isNew = val === 'yes';
    document.getElementById('newLoginBox').style.display = isNew ? 'block' : 'none';
    document.getElementById('existingUserBox').style.display = isNew ? 'none' : 'block';
}
</script>

<%@ include file="includes/layout-bottom.jspf" %>
