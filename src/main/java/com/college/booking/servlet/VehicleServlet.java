package com.college.booking.servlet;

import com.college.booking.dao.VehicleDao;
import com.college.booking.model.Vehicle;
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

@WebServlet("/vehicles")
public class VehicleServlet extends HttpServlet {

    private static final Set<String> VALID_STATUSES = Set.of("AVAILABLE", "IN_USE", "MAINTENANCE");
    private final VehicleDao vehicleDao = new VehicleDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        WebUtil.moveFlashToRequest(request);
        try {
            String filter = request.getParameter("filter");
            List<Vehicle> vehicles = "AVAILABLE".equalsIgnoreCase(filter)
                    ? vehicleDao.findAvailable()
                    : vehicleDao.findAll();
            request.setAttribute("vehicles", vehicles);
            request.setAttribute("activeFilter", filter != null ? filter : "ALL");

            String editIdParam = request.getParameter("editId");
            if (editIdParam != null && !editIdParam.isBlank()) {
                int editId = WebUtil.parsePositiveInt(editIdParam, "Vehicle ID");
                request.setAttribute("editVehicle", vehicleDao.findById(editId));
            }
            request.getRequestDispatcher("/WEB-INF/views/vehicles.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            request.setAttribute("flashError", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/vehicles.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Error loading vehicles.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String action = request.getParameter("action");
        try {
            if ("status".equals(action)) {
                int vehicleId = WebUtil.parsePositiveInt(request.getParameter("vehicleId"), "Vehicle ID");
                String status = WebUtil.requireNonBlank(request.getParameter("availabilityStatus"), "Status");
                if (!VALID_STATUSES.contains(status)) {
                    throw new IllegalArgumentException("Invalid availability status.");
                }
                vehicleDao.updateStatus(vehicleId, status);
                WebUtil.setFlashSuccess(request, "Vehicle availability updated.");
            } else {
                Vehicle v = new Vehicle();
                v.setVehicleNumber(WebUtil.requireNonBlank(request.getParameter("vehicleNumber"), "Vehicle Number"));
                v.setVehicleModel(WebUtil.requireNonBlank(request.getParameter("vehicleModel"), "Vehicle Model"));
                v.setVehicleType(WebUtil.requireNonBlank(request.getParameter("vehicleType"), "Vehicle Type"));
                v.setSeatingCapacity(WebUtil.parsePositiveInt(request.getParameter("seatingCapacity"), "Seating Capacity"));
                String status = WebUtil.requireNonBlank(request.getParameter("availabilityStatus"), "Availability Status");
                if (!VALID_STATUSES.contains(status)) {
                    throw new IllegalArgumentException("Invalid availability status.");
                }
                v.setAvailabilityStatus(status);

                if ("update".equals(action)) {
                    v.setVehicleId(WebUtil.parsePositiveInt(request.getParameter("vehicleId"), "Vehicle ID"));
                    vehicleDao.update(v);
                    WebUtil.setFlashSuccess(request, "Vehicle updated successfully.");
                } else {
                    vehicleDao.create(v);
                    WebUtil.setFlashSuccess(request, "Vehicle added successfully.");
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            WebUtil.setFlashError(request, "A vehicle with that vehicle number already exists.");
        } catch (IllegalArgumentException e) {
            WebUtil.setFlashError(request, e.getMessage());
        } catch (SQLException e) {
            WebUtil.setFlashError(request, "Database error: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/vehicles");
    }
}
