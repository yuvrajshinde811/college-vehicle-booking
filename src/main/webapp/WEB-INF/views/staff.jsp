<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Staff Management" scope="request" />
<c:set var="activeNav" value="staff" scope="request" />
<%@ include file="includes/layout-top.jspf" %>

<div id="staffFormCard" class="card" style="display: ${showForm ? 'block' : 'none'}; max-width: 720px;">
    <div class="card-header">
        <h2><c:out value="${not empty editStaff ? 'Edit Staff Account' : 'Add New Staff'}" /></h2>
        <c:choose>
            <c:when test="${not empty editStaff}">
                <a href="${pageContext.request.contextPath}/staff" class="btn btn-secondary btn-sm">Cancel Edit</a>
            </c:when>
            <c:otherwise>
                <button type="button" class="btn btn-secondary btn-sm" onclick="toggleStaffForm(false)">Close</button>
            </c:otherwise>
        </c:choose>
    </div>

    <form action="${pageContext.request.contextPath}/staff" method="post">
        <input type="hidden" name="action" value="${not empty editStaff ? 'update' : 'create'}">
        <c:if test="${not empty editStaff}">
            <input type="hidden" name="userId" value="${editStaff.userId}">
        </c:if>

        <div class="form-row">
            <div class="form-group">
                <label for="fullName">Full Name</label>
                <input type="text" id="fullName" name="fullName"
                       placeholder="e.g. Prof. Priya Kulkarni"
                       value="<c:out value='${editStaff.fullName}' />" required>
            </div>

            <div class="form-group">
                <label for="department">Department</label>
                <input type="text" id="department" name="department"
                       placeholder="e.g. MCA Department"
                       value="<c:out value='${editStaff.department}' />" required>
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username"
                       placeholder="Unique login username (3-50 chars)"
                       value="<c:out value='${editStaff.username}' />" required>
            </div>

            <div class="form-group">
                <label for="email">Email <span class="muted">(Optional)</span></label>
                <input type="email" id="email" name="email"
                       placeholder="staff@college.edu"
                       value="<c:out value='${editStaff.email}' />">
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label for="password">
                    <c:out value="${not empty editStaff ? 'New Password (Optional)' : 'Password'}" />
                </label>
                <input type="password" id="password" name="password" minlength="6"
                       placeholder="${not empty editStaff ? 'Leave blank to keep current password' : 'Minimum 6 characters'}"
                       ${empty editStaff ? 'required' : ''}>
            </div>

            <c:if test="${not empty editStaff}">
                <div class="form-group">
                    <label for="active">Account Status</label>
                    <select id="active" name="active">
                        <option value="true" ${editStaff.active ? 'selected' : ''}>Active</option>
                        <option value="false" ${!editStaff.active ? 'selected' : ''}>Inactive</option>
                    </select>
                </div>
            </c:if>
        </div>

        <p class="muted" style="margin-bottom: 14px;">
            Role is automatically assigned as <strong>STAFF</strong>.
        </p>

        <div style="display: flex; gap: 10px;">
            <button type="submit" class="btn btn-primary">
                <c:out value="${not empty editStaff ? 'Update Staff Account' : 'Create Staff Account'}" />
            </button>
            <c:if test="${not empty editStaff}">
                <a href="${pageContext.request.contextPath}/staff" class="btn btn-secondary">Cancel</a>
            </c:if>
        </div>
    </form>
</div>

<div class="card">
    <div class="card-header">
        <h2>Staff Accounts</h2>
        <button type="button" class="btn btn-primary" onclick="toggleStaffForm(true)">+ Add New Staff</button>
    </div>

    <c:choose>
        <c:when test="${empty staffList}">
            <p class="empty-state">No staff accounts found.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Full Name</th>
                        <th>Department</th>
                        <th>Username</th>
                        <th>Email</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="s" items="${staffList}">
                        <tr>
                            <td>#<c:out value="${s.userId}" /></td>
                            <td><strong><c:out value="${s.fullName}" /></strong></td>
                            <td><c:out value="${s.department}" default="-" /></td>
                            <td><c:out value="${s.username}" /></td>
                            <td><c:out value="${not empty s.email ? s.email : '-'}" /></td>
                            <td>
                                <span class="badge ${s.active ? 'badge-success' : 'badge-danger'}">
                                    <c:out value="${s.active ? 'Active' : 'Inactive'}" />
                                </span>
                            </td>
                            <td>
                                <div class="inline-form">
                                    <a href="${pageContext.request.contextPath}/staff?editId=${s.userId}"
                                       class="btn btn-secondary btn-sm">Edit</a>

                                    <form action="${pageContext.request.contextPath}/staff" method="post" class="inline-form"
                                          data-username="<c:out value='${s.username}' />"
                                          <c:if test="${s.active}">
                                              onsubmit="return confirm('Deactivate staff account for ' + this.dataset.username + '? They will not be able to log in.');"
                                          </c:if>>
                                        <input type="hidden" name="action" value="toggleStatus">
                                        <input type="hidden" name="userId" value="${s.userId}">
                                        <input type="hidden" name="active" value="${!s.active}">
                                        <button type="submit"
                                                class="btn btn-sm ${s.active ? 'btn-danger' : 'btn-success'}">
                                            <c:out value="${s.active ? 'Deactivate' : 'Activate'}" />
                                        </button>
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

<script>
function toggleStaffForm(show) {
    var card = document.getElementById('staffFormCard');
    card.style.display = show ? 'block' : 'none';
    if (show) {
        var nameInput = document.getElementById('fullName');
        if (nameInput) {
            nameInput.focus();
        }
        card.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    }
}
</script>

<%@ include file="includes/layout-bottom.jspf" %>
