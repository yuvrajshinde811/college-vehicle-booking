package com.college.booking.servlet;

import com.college.booking.dao.RequestDao;
import com.college.booking.model.User;
import com.college.booking.model.VehicleRequest;
import com.college.booking.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@WebServlet({"/bookings", "/bookings/new"})
public class BookingServlet extends HttpServlet {

    private final RequestDao requestDao = new RequestDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        WebUtil.moveFlashToRequest(request);
        User user = WebUtil.getLoggedInUser(request);
        String servletPath = request.getServletPath();

        if ("/bookings/new".equals(servletPath)) {
            request.setAttribute("minDate", LocalDate.now().toString());
            request.getRequestDispatcher("/WEB-INF/views/booking-form.jsp").forward(request, response);
            return;
        }

        try {
            List<VehicleRequest> requests = "ADMIN".equals(user.getRole())
                    ? requestDao.findAll()
                    : requestDao.findByStaffId(user.getUserId());
            request.setAttribute("requests", requests);
            request.getRequestDispatcher("/WEB-INF/views/bookings.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Error loading booking requests.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User user = WebUtil.getLoggedInUser(request);
        String action = request.getParameter("action");

        try {
            if ("create".equals(action)) {
                if (!"STAFF".equals(user.getRole())) {
                    throw new IllegalArgumentException("Only staff members can submit booking requests.");
                }
                String destination = WebUtil.requireNonBlank(request.getParameter("destination"), "Destination");
                String travelDateRaw = WebUtil.requireNonBlank(request.getParameter("travelDate"), "Travel Date");
                String travelTimeRaw = WebUtil.requireNonBlank(request.getParameter("travelTime"), "Travel Time");
                String purpose = WebUtil.requireNonBlank(request.getParameter("purpose"), "Purpose");
                int passengers = WebUtil.parsePositiveInt(request.getParameter("passengerCount"), "Passenger Count");

                LocalDate travelDate = LocalDate.parse(travelDateRaw);
                if (travelDate.isBefore(LocalDate.now())) {
                    throw new IllegalArgumentException("Travel date cannot be in the past.");
                }
                LocalTime travelTime = LocalTime.parse(travelTimeRaw);

                VehicleRequest vr = new VehicleRequest();
                vr.setStaffId(user.getUserId());
                vr.setDestination(destination);
                vr.setTravelDate(Date.valueOf(travelDate));
                vr.setTravelTime(Time.valueOf(travelTime));
                vr.setPurpose(purpose);
                vr.setPassengerCount(passengers);

                requestDao.create(vr);
                WebUtil.setFlashSuccess(request, "Booking request submitted successfully.");
                response.sendRedirect(request.getContextPath() + "/bookings");
                return;
            }

            if ("approve".equals(action) || "reject".equals(action)) {
                if (!"ADMIN".equals(user.getRole())) {
                    throw new IllegalArgumentException("Only admins can approve or reject booking requests.");
                }
                int requestId = WebUtil.parsePositiveInt(request.getParameter("requestId"), "Request ID");
                String remarks = request.getParameter("adminRemarks");
                String newStatus = "approve".equals(action) ? "APPROVED" : "REJECTED";
                requestDao.updateStatus(requestId, newStatus, remarks);
                WebUtil.setFlashSuccess(request, "Booking request #" + requestId + " marked as " + newStatus + ".");
            } else {
                WebUtil.setFlashError(request, "Unknown booking action.");
            }
        } catch (IllegalArgumentException e) {
            WebUtil.setFlashError(request, e.getMessage());
            if ("create".equals(action)) {
                response.sendRedirect(request.getContextPath() + "/bookings/new");
                return;
            }
        } catch (Exception e) {
            WebUtil.setFlashError(request, "Unable to process booking: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/bookings");
    }
}
