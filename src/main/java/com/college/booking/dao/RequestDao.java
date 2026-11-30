package com.college.booking.dao;

import com.college.booking.model.VehicleRequest;
import com.college.booking.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RequestDao {

    private static final String BASE_SELECT =
            "SELECT vr.request_id, vr.staff_id, vr.destination, vr.travel_date, vr.travel_time, "
          + "vr.purpose, vr.passenger_count, vr.request_status, vr.admin_remarks, vr.created_at, "
          + "u.full_name AS staff_name, u.department AS staff_department, "
          + "v.vehicle_number, v.vehicle_model, d.driver_name, d.phone_number AS driver_phone, t.trip_status "
          + "FROM vehicle_requests vr "
          + "JOIN users u ON vr.staff_id = u.user_id "
          + "LEFT JOIN trips t ON vr.request_id = t.request_id "
          + "LEFT JOIN vehicles v ON t.vehicle_id = v.vehicle_id "
          + "LEFT JOIN drivers d ON t.driver_id = d.driver_id ";

    public void create(VehicleRequest req) throws SQLException {
        String sql = "INSERT INTO vehicle_requests (staff_id, destination, travel_date, travel_time, purpose, passenger_count, request_status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, req.getStaffId());
            ps.setString(2, req.getDestination().trim());
            ps.setDate(3, req.getTravelDate());
            ps.setTime(4, req.getTravelTime());
            ps.setString(5, req.getPurpose().trim());
            ps.setInt(6, req.getPassengerCount());
            ps.executeUpdate();
        }
    }

    public List<VehicleRequest> findByStaffId(int staffId) throws SQLException {
        String sql = BASE_SELECT + "WHERE vr.staff_id = ? ORDER BY vr.created_at DESC, vr.request_id DESC";
        List<VehicleRequest> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<VehicleRequest> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY vr.created_at DESC, vr.request_id DESC";
        List<VehicleRequest> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<VehicleRequest> findApprovedUnallocated() throws SQLException {
        String sql = BASE_SELECT
                   + "WHERE vr.request_status = 'APPROVED' AND t.trip_id IS NULL "
                   + "ORDER BY vr.travel_date ASC, vr.travel_time ASC";
        List<VehicleRequest> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public VehicleRequest findById(int requestId) throws SQLException {
        String sql = BASE_SELECT + "WHERE vr.request_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void updateStatus(int requestId, String status, String remarks) throws SQLException {
        String sql = "UPDATE vehicle_requests SET request_status = ?, admin_remarks = ? "
                   + "WHERE request_id = ? AND request_status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, remarks != null ? remarks.trim() : null);
            ps.setInt(3, requestId);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new IllegalArgumentException("Only PENDING requests can be approved or rejected.");
            }
        }
    }

    public Map<String, Integer> getAdminStats() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT "
                   + "(SELECT COUNT(*) FROM vehicle_requests) AS total_requests, "
                   + "(SELECT COUNT(*) FROM vehicle_requests WHERE request_status = 'PENDING') AS pending_requests, "
                   + "(SELECT COUNT(*) FROM vehicle_requests WHERE request_status = 'APPROVED') AS approved_requests, "
                   + "(SELECT COUNT(*) FROM vehicle_requests WHERE request_status = 'REJECTED') AS rejected_requests, "
                   + "(SELECT COUNT(*) FROM vehicles) AS total_vehicles, "
                   + "(SELECT COUNT(*) FROM vehicles WHERE availability_status = 'AVAILABLE') AS available_vehicles, "
                   + "(SELECT COUNT(*) FROM drivers) AS total_drivers, "
                   + "(SELECT COUNT(*) FROM drivers WHERE availability_status = 'AVAILABLE') AS available_drivers, "
                   + "(SELECT COUNT(*) FROM trips) AS total_trips, "
                   + "(SELECT COUNT(*) FROM trips WHERE trip_status = 'COMPLETED') AS completed_trips";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.put("totalRequests", rs.getInt("total_requests"));
                stats.put("pendingRequests", rs.getInt("pending_requests"));
                stats.put("approvedRequests", rs.getInt("approved_requests"));
                stats.put("rejectedRequests", rs.getInt("rejected_requests"));
                stats.put("totalVehicles", rs.getInt("total_vehicles"));
                stats.put("availableVehicles", rs.getInt("available_vehicles"));
                stats.put("totalDrivers", rs.getInt("total_drivers"));
                stats.put("availableDrivers", rs.getInt("available_drivers"));
                stats.put("totalTrips", rs.getInt("total_trips"));
                stats.put("completedTrips", rs.getInt("completed_trips"));
            }
        }
        return stats;
    }

    private VehicleRequest mapRow(ResultSet rs) throws SQLException {
        VehicleRequest vr = new VehicleRequest();
        vr.setRequestId(rs.getInt("request_id"));
        vr.setStaffId(rs.getInt("staff_id"));
        vr.setDestination(rs.getString("destination"));
        vr.setTravelDate(rs.getDate("travel_date"));
        vr.setTravelTime(rs.getTime("travel_time"));
        vr.setPurpose(rs.getString("purpose"));
        vr.setPassengerCount(rs.getInt("passenger_count"));
        vr.setRequestStatus(rs.getString("request_status"));
        vr.setAdminRemarks(rs.getString("admin_remarks"));
        vr.setCreatedAt(rs.getTimestamp("created_at"));
        vr.setStaffName(rs.getString("staff_name"));
        vr.setStaffDepartment(rs.getString("staff_department"));
        vr.setAllocatedVehicleNumber(rs.getString("vehicle_number"));
        vr.setAllocatedVehicleModel(rs.getString("vehicle_model"));
        vr.setAllocatedDriverName(rs.getString("driver_name"));
        vr.setAllocatedDriverPhone(rs.getString("driver_phone"));
        vr.setTripStatus(rs.getString("trip_status"));
        return vr;
    }
}
