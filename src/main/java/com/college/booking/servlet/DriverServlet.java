package com.college.booking.servlet;

import com.college.booking.dao.DriverDao;
import com.college.booking.dao.UserDao;
import com.college.booking.model.Driver;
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
import java.util.List;
import java.util.Set;

@WebServlet("/drivers")
public class DriverServlet extends HttpServlet {

    private static final Set<String> VALID_STATUSES = Set.of("AVAILABLE", "ON_TRIP", "UNAVAILABLE");
    private final DriverDao driverDao = new DriverDao();
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        WebUtil.moveFlashToRequest(request);
        try {
            String filter = request.getParameter("filter");
            List<Driver> drivers = "AVAILABLE".equalsIgnoreCase(filter)
                    ? driverDao.findAvailable()
                    : driverDao.findAll();
            request.setAttribute("drivers", drivers);
            request.setAttribute("activeFilter", filter != null ? filter : "ALL");
            request.setAttribute("unlinkedDriverUsers", userDao.findUnlinkedDriverUsers());

            String editIdParam = request.getParameter("editId");
            if (editIdParam != null && !editIdParam.isBlank()) {
                int editId = WebUtil.parsePositiveInt(editIdParam, "Driver ID");
                request.setAttribute("editDriver", driverDao.findById(editId));
            }
            request.getRequestDispatcher("/WEB-INF/views/drivers.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            request.setAttribute("flashError", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/drivers.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Error loading drivers.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String action = request.getParameter("action");
        try {
            if ("status".equals(action)) {
                int driverId = WebUtil.parsePositiveInt(request.getParameter("driverId"), "Driver ID");
                String status = WebUtil.requireNonBlank(request.getParameter("availabilityStatus"), "Status");
                if (!VALID_STATUSES.contains(status)) {
                    throw new IllegalArgumentException("Invalid driver availability status.");
                }
                driverDao.updateStatus(driverId, status);
                WebUtil.setFlashSuccess(request, "Driver availability updated.");
            } else {
                Driver d = new Driver();
                d.setDriverName(WebUtil.requireNonBlank(request.getParameter("driverName"), "Driver Name"));
                d.setPhoneNumber(WebUtil.requireNonBlank(request.getParameter("phoneNumber"), "Phone Number"));
                d.setLicenseNumber(WebUtil.requireNonBlank(request.getParameter("licenseNumber"), "License Number"));
                String status = WebUtil.requireNonBlank(request.getParameter("availabilityStatus"), "Availability Status");
                if (!VALID_STATUSES.contains(status)) {
                    throw new IllegalArgumentException("Invalid driver availability status.");
                }
                d.setAvailabilityStatus(status);

                if ("update".equals(action)) {
                    d.setDriverId(WebUtil.parsePositiveInt(request.getParameter("driverId"), "Driver ID"));
                    driverDao.update(d);
                    WebUtil.setFlashSuccess(request, "Driver updated successfully.");
                } else {
                    String createLogin = request.getParameter("createLogin");
                    if ("yes".equalsIgnoreCase(createLogin)) {
                        String username = WebUtil.requireNonBlank(request.getParameter("loginUsername"), "Driver Username");
                        String rawPassword = WebUtil.requireNonBlank(request.getParameter("loginPassword"), "Driver Password");
                        String email = WebUtil.requireNonBlank(request.getParameter("loginEmail"), "Driver Email");
                        driverDao.createWithLoginAccount(d, username, PasswordUtil.hashPassword(rawPassword), email);
                    } else {
                        String linkedUserId = request.getParameter("userId");
                        if (linkedUserId != null && !linkedUserId.isBlank()) {
                            d.setUserId(WebUtil.parsePositiveInt(linkedUserId, "Linked User ID"));
                        }
                        driverDao.create(d);
                    }
                    WebUtil.setFlashSuccess(request, "Driver added successfully.");
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            WebUtil.setFlashError(request, "Duplicate license number, username, or email detected.");
        } catch (IllegalArgumentException e) {
            WebUtil.setFlashError(request, e.getMessage());
        } catch (SQLException e) {
            WebUtil.setFlashError(request, "Database error: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/drivers");
    }
}
