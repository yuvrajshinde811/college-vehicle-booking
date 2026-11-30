package com.college.booking.servlet;

import com.college.booking.dao.DriverDao;
import com.college.booking.dao.RequestDao;
import com.college.booking.dao.TripDao;
import com.college.booking.model.Driver;
import com.college.booking.model.Trip;
import com.college.booking.model.User;
import com.college.booking.model.VehicleRequest;
import com.college.booking.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final RequestDao requestDao = new RequestDao();
    private final TripDao tripDao = new TripDao();
    private final DriverDao driverDao = new DriverDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = WebUtil.getLoggedInUser(request);
        WebUtil.moveFlashToRequest(request);

        try {
            switch (user.getRole()) {
                case "ADMIN" -> {
                    request.setAttribute("stats", requestDao.getAdminStats());
                    request.setAttribute("recentRequests", requestDao.findAll().stream().limit(5).toList());
                    request.getRequestDispatcher("/WEB-INF/views/admin-dashboard.jsp").forward(request, response);
                }
                case "STAFF" -> {
                    List<VehicleRequest> myRequests = requestDao.findByStaffId(user.getUserId());
                    long pendingCount = myRequests.stream().filter(r -> "PENDING".equals(r.getRequestStatus())).count();
                    long approvedCount = myRequests.stream().filter(r -> "APPROVED".equals(r.getRequestStatus())).count();
                    long rejectedCount = myRequests.stream().filter(r -> "REJECTED".equals(r.getRequestStatus())).count();
                    request.setAttribute("totalCount", myRequests.size());
                    request.setAttribute("pendingCount", pendingCount);
                    request.setAttribute("approvedCount", approvedCount);
                    request.setAttribute("rejectedCount", rejectedCount);
                    request.setAttribute("recentRequests", myRequests.stream().limit(5).toList());
                    request.getRequestDispatcher("/WEB-INF/views/staff-dashboard.jsp").forward(request, response);
                }
                case "DRIVER" -> {
                    Driver driver = driverDao.findByUserId(user.getUserId());
                    request.setAttribute("driverProfile", driver);
                    if (driver != null) {
                        List<Trip> myTrips = tripDao.findByDriverId(driver.getDriverId());
                        long scheduledCount = myTrips.stream().filter(t -> "SCHEDULED".equals(t.getTripStatus())).count();
                        long inProgressCount = myTrips.stream().filter(t -> "IN_PROGRESS".equals(t.getTripStatus())).count();
                        long completedCount = myTrips.stream().filter(t -> "COMPLETED".equals(t.getTripStatus())).count();
                        request.setAttribute("scheduledCount", scheduledCount);
                        request.setAttribute("inProgressCount", inProgressCount);
                        request.setAttribute("completedCount", completedCount);
                        request.setAttribute("assignedTrips", myTrips.stream().limit(5).toList());
                    }
                    request.getRequestDispatcher("/WEB-INF/views/driver-dashboard.jsp").forward(request, response);
                }
                default -> response.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to load dashboard data.", e);
        }
    }
}
