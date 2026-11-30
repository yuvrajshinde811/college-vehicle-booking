package com.college.booking.dao;

import com.college.booking.model.Trip;
import com.college.booking.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TripDao {

    private static final String BASE_SELECT =
            "SELECT t.trip_id, t.request_id, t.driver_id, t.vehicle_id, t.start_time, t.end_time, "
          + "t.distance_km, t.trip_status, t.created_at, "
          + "vr.destination, vr.travel_date, vr.travel_time, vr.purpose, vr.passenger_count, "
          + "u.full_name AS staff_name, v.vehicle_number, v.vehicle_model, "
          + "d.driver_name, d.phone_number AS driver_phone "
          + "FROM trips t "
          + "JOIN vehicle_requests vr ON t.request_id = vr.request_id "
          + "JOIN users u ON vr.staff_id = u.user_id "
          + "JOIN vehicles v ON t.vehicle_id = v.vehicle_id "
          + "JOIN drivers d ON t.driver_id = d.driver_id ";

    public List<Trip> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY vr.travel_date DESC, vr.travel_time DESC, t.trip_id DESC";
        return queryList(sql, null);
    }

    public List<Trip> findByDriverId(int driverId) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.driver_id = ? ORDER BY vr.travel_date DESC, vr.travel_time DESC";
        return queryList(sql, driverId);
    }

    public List<Trip> findByStaffId(int staffId) throws SQLException {
        String sql = BASE_SELECT + "WHERE vr.staff_id = ? ORDER BY vr.travel_date DESC, vr.travel_time DESC";
        return queryList(sql, staffId);
    }

    /**
     * Allocates an available vehicle and driver to an approved booking request inside a JDBC transaction.
     * Prevents double-allocation for overlapping trips (within 2 hours on the same schedule).
     */
    public void allocateTrip(int requestId, int vehicleId, int driverId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Timestamp scheduledAt;
                int passengerCount;

                String reqSql = "SELECT request_status, passenger_count, TIMESTAMP(travel_date, travel_time) AS scheduled_at "
                              + "FROM vehicle_requests WHERE request_id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(reqSql)) {
                    ps.setInt(1, requestId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Booking request not found.");
                        }
                        if (!"APPROVED".equals(rs.getString("request_status"))) {
                            throw new IllegalArgumentException("Only APPROVED booking requests can be allocated.");
                        }
                        passengerCount = rs.getInt("passenger_count");
                        scheduledAt = rs.getTimestamp("scheduled_at");
                    }
                }

                String existingTripSql = "SELECT trip_id FROM trips WHERE request_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(existingTripSql)) {
                    ps.setInt(1, requestId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new IllegalArgumentException("This booking request already has an allocated trip.");
                        }
                    }
                }

                String vehicleSql = "SELECT seating_capacity, availability_status FROM vehicles WHERE vehicle_id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(vehicleSql)) {
                    ps.setInt(1, vehicleId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Selected vehicle does not exist.");
                        }
                        if (!"AVAILABLE".equals(rs.getString("availability_status"))) {
                            throw new IllegalArgumentException("Selected vehicle is not currently AVAILABLE.");
                        }
                        if (rs.getInt("seating_capacity") < passengerCount) {
                            throw new IllegalArgumentException(
                                "Selected vehicle capacity is smaller than passenger count (" + passengerCount + ").");
                        }
                    }
                }

                String driverSql = "SELECT availability_status FROM drivers WHERE driver_id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(driverSql)) {
                    ps.setInt(1, driverId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Selected driver does not exist.");
                        }
                        if (!"AVAILABLE".equals(rs.getString("availability_status"))) {
                            throw new IllegalArgumentException("Selected driver is not currently AVAILABLE.");
                        }
                    }
                }

                if (hasOverlappingTrip(conn, "t.vehicle_id", vehicleId, scheduledAt)) {
                    throw new IllegalArgumentException(
                        "Vehicle already has an overlapping scheduled or active trip within 2 hours of this schedule.");
                }
                if (hasOverlappingTrip(conn, "t.driver_id", driverId, scheduledAt)) {
                    throw new IllegalArgumentException(
                        "Driver already has an overlapping scheduled or active trip within 2 hours of this schedule.");
                }

                String insertSql = "INSERT INTO trips (request_id, driver_id, vehicle_id, trip_status) VALUES (?, ?, ?, 'SCHEDULED')";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setInt(1, requestId);
                    ps.setInt(2, driverId);
                    ps.setInt(3, vehicleId);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Updates trip status and synchronizes vehicle/driver availability inside a JDBC transaction.
     * If driverIdFilter is non-null, verifies the trip belongs to that driver and blocks CANCELLED status.
     */
    public void updateTripStatus(int tripId, String newStatus, BigDecimal distanceKm, Integer driverIdFilter) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentStatus;
                int driverId;
                int vehicleId;

                String lockSql = "SELECT driver_id, vehicle_id, trip_status FROM trips WHERE trip_id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                    ps.setInt(1, tripId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Trip not found.");
                        }
                        driverId = rs.getInt("driver_id");
                        vehicleId = rs.getInt("vehicle_id");
                        currentStatus = rs.getString("trip_status");
                    }
                }

                if (driverIdFilter != null) {
                    if (driverId != driverIdFilter) {
                        throw new IllegalArgumentException("You can only update trips assigned to you.");
                    }
                    if ("CANCELLED".equals(newStatus)) {
                        throw new IllegalArgumentException("Only an Admin can cancel a scheduled trip.");
                    }
                }

                validateTransition(currentStatus, newStatus);

                String updateSql = "UPDATE trips SET trip_status = ?, "
                        + "start_time = CASE WHEN ? = 'IN_PROGRESS' AND start_time IS NULL THEN NOW() ELSE start_time END, "
                        + "end_time = CASE WHEN ? = 'COMPLETED' THEN NOW() ELSE end_time END, "
                        + "distance_km = CASE WHEN ? IS NOT NULL THEN ? ELSE distance_km END "
                        + "WHERE trip_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, newStatus);
                    ps.setString(2, newStatus);
                    ps.setString(3, newStatus);
                    if (distanceKm != null) {
                        ps.setBigDecimal(4, distanceKm);
                        ps.setBigDecimal(5, distanceKm);
                    } else {
                        ps.setNull(4, Types.DECIMAL);
                        ps.setNull(5, Types.DECIMAL);
                    }
                    ps.setInt(6, tripId);
                    ps.executeUpdate();
                }

                if ("IN_PROGRESS".equals(newStatus)) {
                    updateAvailability(conn, "vehicles", "vehicle_id", vehicleId, "IN_USE");
                    updateAvailability(conn, "drivers", "driver_id", driverId, "ON_TRIP");
                } else if ("COMPLETED".equals(newStatus) || "CANCELLED".equals(newStatus)) {
                    updateAvailabilityIfBusy(conn, "vehicles", "vehicle_id", vehicleId, "IN_USE", "AVAILABLE");
                    updateAvailabilityIfBusy(conn, "drivers", "driver_id", driverId, "ON_TRIP", "AVAILABLE");
                }

                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private boolean hasOverlappingTrip(Connection conn, String columnName, int entityId, Timestamp scheduledAt) throws SQLException {
        String sql = "SELECT COUNT(*) FROM trips t "
                   + "JOIN vehicle_requests vr ON t.request_id = vr.request_id "
                   + "WHERE " + columnName + " = ? "
                   + "AND t.trip_status IN ('SCHEDULED', 'IN_PROGRESS') "
                   + "AND ABS(TIMESTAMPDIFF(MINUTE, TIMESTAMP(vr.travel_date, vr.travel_time), ?)) < 120";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, entityId);
            ps.setTimestamp(2, scheduledAt);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void validateTransition(String currentStatus, String newStatus) {
        if (currentStatus.equals(newStatus)) {
            return;
        }
        boolean valid = switch (currentStatus) {
            case "SCHEDULED" -> "IN_PROGRESS".equals(newStatus) || "CANCELLED".equals(newStatus);
            case "IN_PROGRESS" -> "COMPLETED".equals(newStatus) || "CANCELLED".equals(newStatus);
            default -> false;
        };
        if (!valid) {
            throw new IllegalArgumentException(
                "Invalid trip status transition from " + currentStatus + " to " + newStatus + ".");
        }
    }

    private void updateAvailability(Connection conn, String table, String idCol, int id, String status) throws SQLException {
        String sql = "UPDATE " + table + " SET availability_status = ? WHERE " + idCol + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private void updateAvailabilityIfBusy(Connection conn, String table, String idCol, int id,
                                          String expectedCurrent, String nextStatus) throws SQLException {
        String sql = "UPDATE " + table + " SET availability_status = ? WHERE " + idCol + " = ? AND availability_status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nextStatus);
            ps.setInt(2, id);
            ps.setString(3, expectedCurrent);
            ps.executeUpdate();
        }
    }

    private List<Trip> queryList(String sql, Integer idParam) throws SQLException {
        List<Trip> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (idParam != null) {
                ps.setInt(1, idParam);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Trip mapRow(ResultSet rs) throws SQLException {
        Trip t = new Trip();
        t.setTripId(rs.getInt("trip_id"));
        t.setRequestId(rs.getInt("request_id"));
        t.setDriverId(rs.getInt("driver_id"));
        t.setVehicleId(rs.getInt("vehicle_id"));
        t.setStartTime(rs.getTimestamp("start_time"));
        t.setEndTime(rs.getTimestamp("end_time"));
        t.setDistanceKm(rs.getBigDecimal("distance_km"));
        t.setTripStatus(rs.getString("trip_status"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        t.setDestination(rs.getString("destination"));
        t.setTravelDate(rs.getDate("travel_date"));
        t.setTravelTime(rs.getTime("travel_time"));
        t.setPurpose(rs.getString("purpose"));
        t.setPassengerCount(rs.getInt("passenger_count"));
        t.setStaffName(rs.getString("staff_name"));
        t.setVehicleNumber(rs.getString("vehicle_number"));
        t.setVehicleModel(rs.getString("vehicle_model"));
        t.setDriverName(rs.getString("driver_name"));
        t.setDriverPhone(rs.getString("driver_phone"));
        return t;
    }
}
