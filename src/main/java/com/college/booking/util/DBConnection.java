package com.college.booking.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages JDBC connections to the MySQL database using environment variables
 * or an optional local db.properties file on the classpath.
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/college_vehicle_booking?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";

    private DBConnection() {
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC Driver not found on classpath.", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        Properties props = loadProperties();

        String url = firstNonBlank(System.getenv("CVB_DB_URL"), props.getProperty("db.url"), DEFAULT_URL);
        String user = firstNonBlank(System.getenv("CVB_DB_USER"), props.getProperty("db.username"), "root");
        String password = firstNonNull(System.getenv("CVB_DB_PASSWORD"), props.getProperty("db.password"));

        if (password == null) {
            throw new SQLException(
                "Database password is not configured. Set CVB_DB_PASSWORD environment variable or configure db.properties.");
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
            // Fall back to environment variables if db.properties cannot be read.
        }
        return props;
    }

    private static String firstNonBlank(String a, String b, String fallback) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        if (b != null && !b.isBlank()) {
            return b.trim();
        }
        return fallback;
    }

    private static String firstNonNull(String a, String b) {
        if (a != null) {
            return a;
        }
        return b;
    }
}
