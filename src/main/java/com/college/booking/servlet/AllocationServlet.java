package com.college.booking.servlet;

import com.college.booking.dao.DriverDao;
import com.college.booking.dao.RequestDao;
import com.college.booking.dao.TripDao;
import com.college.booking.dao.VehicleDao;
import com.college.booking.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/allocations")
public class AllocationServlet extends HttpServlet {

    private final RequestDao requestDao = new RequestDao();
    private final VehicleDao vehicleDao = new VehicleDao();
    private final DriverDao driverDao = new DriverDao();
    private final TripDao tripDao = new TripDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        WebUtil.moveFlashToRequest(request);
        try {
            request.setAttribute("approvedRequests", requestDao.findApprovedUnallocated());
            request.setAttribute("availableVehicles", vehicleDao.findAvailable());
            request.setAttribute("availableDrivers", driverDao.findAvailable());
            request.setAttribute("scheduledTrips", tripDao.findAll());
            request.getRequestDispatcher("/WEB-INF/views/allocations.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Error loading allocation page.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int requestId = WebUtil.parsePositiveInt(request.getParameter("requestId"), "Booking Request");
            int vehicleId = WebUtil.parsePositiveInt(request.getParameter("vehicleId"), "Vehicle");
            int driverId = WebUtil.parsePositiveInt(request.getParameter("driverId"), "Driver");

            tripDao.allocateTrip(requestId, vehicleId, driverId);
            WebUtil.setFlashSuccess(request, "Vehicle and driver allocated successfully. Trip scheduled.");
        } catch (IllegalArgumentException e) {
            WebUtil.setFlashError(request, e.getMessage());
        } catch (SQLException e) {
            WebUtil.setFlashError(request, "Allocation failed: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/allocations");
    }
}
