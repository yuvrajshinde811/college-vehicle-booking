package com.college.booking.dao;

import com.college.booking.model.Driver;
import com.college.booking.model.User;
import com.college.booking.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DriverDao {

    private static final String BASE_SELECT =
            "SELECT d.driver_id, d.user_id, d.driver_name, d.phone_number, d.license_number, "
          + "d.availability_status, d.created_at, u.username "
          + "FROM drivers d LEFT JOIN users u ON d.user_id = u.user_id ";

    public List<Driver> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY d.driver_id DESC";
        List<Driver> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Driver> findAvailable() throws SQLException {
        String sql = BASE_SELECT + "WHERE d.availability_status = 'AVAILABLE' ORDER BY d.driver_name ASC";
        List<Driver> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Driver findById(int driverId) throws SQLException {
        String sql = BASE_SELECT + "WHERE d.driver_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Driver findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE d.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void create(Driver d) throws SQLException {
        String sql = "INSERT INTO drivers (user_id, driver_name, phone_number, license_number, availability_status) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (d.getUserId() != null) {
                ps.setInt(1, d.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, d.getDriverName().trim());
            ps.setString(3, d.getPhoneNumber().trim());
            ps.setString(4, d.getLicenseNumber().trim().toUpperCase());
            ps.setString(5, d.getAvailabilityStatus());
            ps.executeUpdate();
        }
    }

    /**
     * Creates both a DRIVER user login account and a driver profile atomically inside one JDBC transaction.
     */
    public void createWithLoginAccount(Driver d, String username, String passwordHash, String email) throws SQLException {
        UserDao userDao = new UserDao();
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                User user = new User();
                user.setUsername(username.trim());
                user.setPasswordHash(passwordHash);
                user.setFullName(d.getDriverName().trim());
                user.setEmail(email.trim());
                user.setDepartment("Transport");
                user.setRole("DRIVER");
                user.setActive(true);

                int generatedUserId = userDao.createUser(conn, user);

                String sql = "INSERT INTO drivers (user_id, driver_name, phone_number, license_number, availability_status) "
                           + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, generatedUserId);
                    ps.setString(2, d.getDriverName().trim());
                    ps.setString(3, d.getPhoneNumber().trim());
                    ps.setString(4, d.getLicenseNumber().trim().toUpperCase());
                    ps.setString(5, d.getAvailabilityStatus());
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void update(Driver d) throws SQLException {
        String sql = "UPDATE drivers SET driver_name = ?, phone_number = ?, license_number = ?, availability_status = ? "
                   + "WHERE driver_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getDriverName().trim());
            ps.setString(2, d.getPhoneNumber().trim());
            ps.setString(3, d.getLicenseNumber().trim().toUpperCase());
            ps.setString(4, d.getAvailabilityStatus());
            ps.setInt(5, d.getDriverId());
            ps.executeUpdate();
        }
    }

    public void updateStatus(int driverId, String status) throws SQLException {
        String sql = "UPDATE drivers SET availability_status = ? WHERE driver_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, driverId);
            ps.executeUpdate();
        }
    }

    private Driver mapRow(ResultSet rs) throws SQLException {
        Driver d = new Driver();
        d.setDriverId(rs.getInt("driver_id"));
        int uid = rs.getInt("user_id");
        d.setUserId(rs.wasNull() ? null : uid);
        d.setDriverName(rs.getString("driver_name"));
        d.setPhoneNumber(rs.getString("phone_number"));
        d.setLicenseNumber(rs.getString("license_number"));
        d.setAvailabilityStatus(rs.getString("availability_status"));
        d.setCreatedAt(rs.getTimestamp("created_at"));
        d.setUsername(rs.getString("username"));
        return d;
    }
}
