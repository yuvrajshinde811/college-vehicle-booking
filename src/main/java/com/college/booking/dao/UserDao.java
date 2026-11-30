package com.college.booking.dao;

import com.college.booking.model.User;
import com.college.booking.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, full_name, email, department, role, active, created_at "
                   + "FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public User findById(int userId) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, full_name, email, department, role, active, created_at "
                   + "FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<User> findAllStaff() throws SQLException {
        String sql = "SELECT user_id, username, password_hash, full_name, email, department, role, active, created_at "
                   + "FROM users WHERE role = 'STAFF' ORDER BY user_id DESC";
        List<User> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public User findStaffById(int userId) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, full_name, email, department, role, active, created_at "
                   + "FROM users WHERE user_id = ? AND role = 'STAFF'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean existsByUsername(String username, Integer excludeUserId) throws SQLException {
        String sql = excludeUserId == null
                ? "SELECT COUNT(*) FROM users WHERE username = ?"
                : "SELECT COUNT(*) FROM users WHERE username = ? AND user_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            if (excludeUserId != null) {
                ps.setInt(2, excludeUserId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existsByEmail(String email, Integer excludeUserId) throws SQLException {
        if (email == null || email.isBlank()) {
            return false;
        }
        String sql = excludeUserId == null
                ? "SELECT COUNT(*) FROM users WHERE email = ?"
                : "SELECT COUNT(*) FROM users WHERE email = ? AND user_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            if (excludeUserId != null) {
                ps.setInt(2, excludeUserId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void createStaff(User staff) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, email, department, role, active) "
                   + "VALUES (?, ?, ?, ?, ?, 'STAFF', ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.getUsername());
            ps.setString(2, staff.getPasswordHash());
            ps.setString(3, staff.getFullName());
            if (staff.getEmail() != null && !staff.getEmail().isBlank()) {
                ps.setString(4, staff.getEmail());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setString(5, staff.getDepartment());
            ps.setBoolean(6, staff.isActive());
            ps.executeUpdate();
        }
    }

    public boolean updateStaff(User staff, String newPasswordHashOrNull) throws SQLException {
        String sql = newPasswordHashOrNull != null
                ? "UPDATE users SET username = ?, full_name = ?, email = ?, department = ?, active = ?, password_hash = ? "
                  + "WHERE user_id = ? AND role = 'STAFF'"
                : "UPDATE users SET username = ?, full_name = ?, email = ?, department = ?, active = ? "
                  + "WHERE user_id = ? AND role = 'STAFF'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.getUsername());
            ps.setString(2, staff.getFullName());
            if (staff.getEmail() != null && !staff.getEmail().isBlank()) {
                ps.setString(3, staff.getEmail());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            ps.setString(4, staff.getDepartment());
            ps.setBoolean(5, staff.isActive());
            if (newPasswordHashOrNull != null) {
                ps.setString(6, newPasswordHashOrNull);
                ps.setInt(7, staff.getUserId());
            } else {
                ps.setInt(6, staff.getUserId());
            }
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStaffActiveStatus(int userId, boolean active) throws SQLException {
        String sql = "UPDATE users SET active = ? WHERE user_id = ? AND role = 'STAFF'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<User> findUnlinkedDriverUsers() throws SQLException {
        String sql = "SELECT u.user_id, u.username, u.password_hash, u.full_name, u.email, u.department, u.role, u.active, u.created_at "
                   + "FROM users u LEFT JOIN drivers d ON u.user_id = d.user_id "
                   + "WHERE u.role = 'DRIVER' AND d.driver_id IS NULL ORDER BY u.full_name";
        List<User> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int createUser(Connection conn, User user) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, email, department, role, active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            if (user.getEmail() != null && !user.getEmail().isBlank()) {
                ps.setString(4, user.getEmail());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setString(5, user.getDepartment());
            ps.setString(6, user.getRole());
            ps.setBoolean(7, user.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated user_id.");
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setDepartment(rs.getString("department"));
        u.setRole(rs.getString("role"));
        u.setActive(rs.getBoolean("active"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }
}
