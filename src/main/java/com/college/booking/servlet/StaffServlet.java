package com.college.booking.servlet;

import com.college.booking.dao.UserDao;
import com.college.booking.model.User;
import com.college.booking.util.PasswordUtil;
import com.college.booking.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.regex.Pattern;

/**
 * Admin-only servlet for managing STAFF user accounts.
 */
@WebServlet("/staff")
public class StaffServlet extends HttpServlet {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{3,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserDao userDao;

    public StaffServlet() {
        this(new UserDao());
    }

    StaffServlet(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            denyAccess(request, response);
            return;
        }

        WebUtil.moveFlashToRequest(request);
        try {
            request.setAttribute("staffList", userDao.findAllStaff());

            String editIdParam = request.getParameter("editId");
            if (editIdParam != null && !editIdParam.isBlank()) {
                int editId = WebUtil.parsePositiveInt(editIdParam, "Staff ID");
                User editStaff = userDao.findStaffById(editId);
                if (editStaff == null) {
                    request.setAttribute("flashError", "Staff account not found.");
                } else {
                    editStaff.setPasswordHash(null);
                    request.setAttribute("editStaff", editStaff);
                    request.setAttribute("showForm", true);
                }
            } else if ("new".equalsIgnoreCase(request.getParameter("action"))) {
                request.setAttribute("showForm", true);
            }

            request.getRequestDispatcher("/WEB-INF/views/staff.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            request.setAttribute("flashError", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/staff.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Error loading staff accounts.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            denyAccess(request, response);
            return;
        }

        String action = request.getParameter("action");
        try {
            if ("toggleStatus".equals(action)) {
                int userId = WebUtil.parsePositiveInt(request.getParameter("userId"), "Staff ID");
                boolean targetActive = Boolean.parseBoolean(request.getParameter("active"));
                boolean updated = userDao.updateStaffActiveStatus(userId, targetActive);
                if (!updated) {
                    throw new IllegalArgumentException("Staff account not found.");
                }
                WebUtil.setFlashSuccess(request,
                        targetActive ? "Staff account activated successfully." : "Staff account deactivated successfully.");
            } else if ("create".equals(action) || "update".equals(action)) {
                boolean isUpdate = "update".equals(action);
                Integer editId = isUpdate
                        ? WebUtil.parsePositiveInt(request.getParameter("userId"), "Staff ID")
                        : null;

                String fullName = WebUtil.requireNonBlank(request.getParameter("fullName"), "Full Name");
                String department = WebUtil.requireNonBlank(request.getParameter("department"), "Department");
                String username = WebUtil.requireNonBlank(request.getParameter("username"), "Username");
                if (!USERNAME_PATTERN.matcher(username).matches()) {
                    throw new IllegalArgumentException(
                            "Username must be 3-50 characters using letters, numbers, dots, underscores, or hyphens.");
                }

                String emailRaw = request.getParameter("email");
                String email = (emailRaw != null && !emailRaw.isBlank()) ? emailRaw.trim() : null;
                if (email != null && !EMAIL_PATTERN.matcher(email).matches()) {
                    throw new IllegalArgumentException("Please enter a valid email address.");
                }

                String rawPassword = request.getParameter("password");
                String passwordHash = null;
                if (!isUpdate) {
                    if (rawPassword == null || rawPassword.length() < 6) {
                        throw new IllegalArgumentException("Password is required and must be at least 6 characters.");
                    }
                    passwordHash = PasswordUtil.hashPassword(rawPassword);
                } else if (rawPassword != null && !rawPassword.isEmpty()) {
                    if (rawPassword.length() < 6) {
                        throw new IllegalArgumentException("New password must be at least 6 characters.");
                    }
                    passwordHash = PasswordUtil.hashPassword(rawPassword);
                }

                if (userDao.existsByUsername(username, editId)) {
                    throw new IllegalArgumentException("Username '" + username + "' is already taken.");
                }
                if (email != null && userDao.existsByEmail(email, editId)) {
                    throw new IllegalArgumentException("Email '" + email + "' is already registered.");
                }

                User staff = new User();
                staff.setFullName(fullName);
                staff.setDepartment(department);
                staff.setUsername(username);
                staff.setEmail(email);
                // Force STAFF role so Admin cannot escalate or create Admin accounts via this endpoint
                staff.setRole("STAFF");

                if (isUpdate) {
                    staff.setUserId(editId);
                    String activeParam = request.getParameter("active");
                    staff.setActive(activeParam == null || Boolean.parseBoolean(activeParam));
                    boolean updated = userDao.updateStaff(staff, passwordHash);
                    if (!updated) {
                        throw new IllegalArgumentException("Staff account not found.");
                    }
                    WebUtil.setFlashSuccess(request, "Staff account updated successfully.");
                } else {
                    staff.setPasswordHash(passwordHash);
                    staff.setActive(true);
                    userDao.createStaff(staff);
                    WebUtil.setFlashSuccess(request, "Staff account '" + username + "' added successfully.");
                }
            } else {
                WebUtil.setFlashError(request, "Unknown staff management action.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            WebUtil.setFlashError(request, "Duplicate username or email detected.");
        } catch (IllegalArgumentException e) {
            WebUtil.setFlashError(request, e.getMessage());
        } catch (SQLException e) {
            WebUtil.setFlashError(request, "Database error: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/staff");
    }

    private boolean isAdmin(HttpServletRequest request) {
        User currentUser = WebUtil.getLoggedInUser(request);
        return currentUser != null && "ADMIN".equals(currentUser.getRole());
    }

    private void denyAccess(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = WebUtil.getLoggedInUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.setAttribute("errorTitle", "Access Denied");
        request.setAttribute("errorMessage", "Only Admin users can access Staff Management.");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
    }
}
