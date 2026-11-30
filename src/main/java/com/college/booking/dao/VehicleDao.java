package com.college.booking.dao;

import com.college.booking.model.Vehicle;
import com.college.booking.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VehicleDao {

    public List<Vehicle> findAll() throws SQLException {
        String sql = "SELECT vehicle_id, vehicle_number, vehicle_model, vehicle_type, seating_capacity, availability_status, created_at "
                   + "FROM vehicles ORDER BY vehicle_id DESC";
        List<Vehicle> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Vehicle> findAvailable() throws SQLException {
        String sql = "SELECT vehicle_id, vehicle_number, vehicle_model, vehicle_type, seating_capacity, availability_status, created_at "
                   + "FROM vehicles WHERE availability_status = 'AVAILABLE' ORDER BY seating_capacity ASC, vehicle_model ASC";
        List<Vehicle> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Vehicle findById(int vehicleId) throws SQLException {
        String sql = "SELECT vehicle_id, vehicle_number, vehicle_model, vehicle_type, seating_capacity, availability_status, created_at "
                   + "FROM vehicles WHERE vehicle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void create(Vehicle v) throws SQLException {
        String sql = "INSERT INTO vehicles (vehicle_number, vehicle_model, vehicle_type, seating_capacity, availability_status) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getVehicleNumber().trim().toUpperCase());
            ps.setString(2, v.getVehicleModel().trim());
            ps.setString(3, v.getVehicleType().trim());
            ps.setInt(4, v.getSeatingCapacity());
            ps.setString(5, v.getAvailabilityStatus());
            ps.executeUpdate();
        }
    }

    public void update(Vehicle v) throws SQLException {
        String sql = "UPDATE vehicles SET vehicle_number = ?, vehicle_model = ?, vehicle_type = ?, "
                   + "seating_capacity = ?, availability_status = ? WHERE vehicle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getVehicleNumber().trim().toUpperCase());
            ps.setString(2, v.getVehicleModel().trim());
            ps.setString(3, v.getVehicleType().trim());
            ps.setInt(4, v.getSeatingCapacity());
            ps.setString(5, v.getAvailabilityStatus());
            ps.setInt(6, v.getVehicleId());
            ps.executeUpdate();
        }
    }

    public void updateStatus(int vehicleId, String status) throws SQLException {
        String sql = "UPDATE vehicles SET availability_status = ? WHERE vehicle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, vehicleId);
            ps.executeUpdate();
        }
    }

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        Vehicle v = new Vehicle();
        v.setVehicleId(rs.getInt("vehicle_id"));
        v.setVehicleNumber(rs.getString("vehicle_number"));
        v.setVehicleModel(rs.getString("vehicle_model"));
        v.setVehicleType(rs.getString("vehicle_type"));
        v.setSeatingCapacity(rs.getInt("seating_capacity"));
        v.setAvailabilityStatus(rs.getString("availability_status"));
        v.setCreatedAt(rs.getTimestamp("created_at"));
        return v;
    }
}
