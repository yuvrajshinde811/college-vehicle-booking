package com.college.booking.servlet;

import com.college.booking.dao.DriverDao;
import com.college.booking.dao.TripDao;
import com.college.booking.model.Driver;
import com.college.booking.model.Trip;
import com.college.booking.model.User;
import com.college.booking.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@WebServlet("/trips")
public class TripServlet extends HttpServlet {

    private static final Set<String> VALID_STATUSES = Set.of("SCHEDULED", "IN_PROGRESS", "COMPLETED", "CANCELLED");
    private final TripDao tripDao = new TripDao();
    private final DriverDao driverDao = new DriverDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        WebUtil.moveFlashToRequest(request);
        User user = WebUtil.getLoggedInUser(request);

        try {
            List<Trip> trips;
            switch (user.getRole()) {
                case "ADMIN" -> trips = tripDao.findAll();
                case "STAFF" -> trips = tripDao.findByStaffId(user.getUserId());
                case "DRIVER" -> {
                    Driver driver = driverDao.findByUserId(user.getUserId());
                    request.setAttribute("driverProfile", driver);
                    trips = driver != null ? tripDao.findByDriverId(driver.getDriverId()) : Collections.emptyList();
                }
                default -> trips = Collections.emptyList();
            }
            request.setAttribute("trips", trips);
            request.getRequestDispatcher("/WEB-INF/views/trips.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Error loading trip records.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User user = WebUtil.getLoggedInUser(request);
        if (!"ADMIN".equals(user.getRole()) && !"DRIVER".equals(user.getRole())) {
            WebUtil.setFlashError(request, "Staff members cannot modify trip status.");
            response.sendRedirect(request.getContextPath() + "/trips");
            return;
        }

        try {
            int tripId = WebUtil.parsePositiveInt(request.getParameter("tripId"), "Trip ID");
            String newStatus = WebUtil.requireNonBlank(request.getParameter("tripStatus"), "Trip Status");
            if (!VALID_STATUSES.contains(newStatus)) {
                throw new IllegalArgumentException("Invalid trip status.");
            }

            BigDecimal distanceKm = null;
            String distRaw = request.getParameter("distanceKm");
            if (distRaw != null && !distRaw.isBlank()) {
                distanceKm = new BigDecimal(distRaw.trim());
                if (distanceKm.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("Distance cannot be negative.");
                }
            }

            Integer driverIdFilter = null;
            if ("DRIVER".equals(user.getRole())) {
                Driver driver = driverDao.findByUserId(user.getUserId());
                if (driver == null) {
                    throw new IllegalArgumentException("Driver profile is not linked to your login account.");
                }
                driverIdFilter = driver.getDriverId();
            }

            tripDao.updateTripStatus(tripId, newStatus, distanceKm, driverIdFilter);
            WebUtil.setFlashSuccess(request, "Trip #" + tripId + " updated to " + newStatus + ".");
        } catch (NumberFormatException e) {
            WebUtil.setFlashError(request, "Distance must be a valid decimal number.");
        } catch (IllegalArgumentException e) {
            WebUtil.setFlashError(request, e.getMessage());
        } catch (SQLException e) {
            WebUtil.setFlashError(request, "Database error updating trip: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/trips");
    }
}
