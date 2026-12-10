package com.optix.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.optix.util.DatabaseConnection;

/** Dashboard statistics and user management for the admin panel. Passwords are never returned. */
public class AdminDao {

    public Map<String, Object> stats() throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        try (Connection c = DatabaseConnection.getConnection(); Statement st = c.createStatement()) {
            m.put("products", scalar(st, "SELECT COUNT(*) FROM products"));
            m.put("activeProducts", scalar(st, "SELECT COUNT(*) FROM products WHERE active = 1"));
            m.put("lowStock", scalar(st, "SELECT COUNT(*) FROM products WHERE stock <= 5"));
            m.put("users", scalar(st, "SELECT COUNT(*) FROM users"));
            m.put("orders", scalar(st, "SELECT COUNT(*) FROM orders"));
            m.put("pendingOrders", scalar(st, "SELECT COUNT(*) FROM orders WHERE status IN ('PLACED','PROCESSING')"));
            m.put("revenue", scalar(st, "SELECT COALESCE(SUM(total),0) FROM orders WHERE status <> 'CANCELLED'"));
        }
        return m;
    }

    private long scalar(Statement st, String sql) throws SQLException {
        try (ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getLong(1) : 0;
        }
    }

    public List<Map<String, Object>> users() throws SQLException {
        List<Map<String, Object>> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id, full_name, email, phone, username, role, created_at FROM users ORDER BY id DESC")) {
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", rs.getInt("id"));
                m.put("fullName", rs.getString("full_name"));
                m.put("email", rs.getString("email"));
                m.put("phone", rs.getString("phone"));
                m.put("username", rs.getString("username"));
                m.put("role", rs.getString("role"));
                java.sql.Timestamp ts = rs.getTimestamp("created_at");
                m.put("joined", ts == null ? "" : ts.toString());
                out.add(m);
            }
        }
        return out;
    }

    /** Returns the users.id for a username, or null. */
    public Integer userIdByUsername(String username) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id FROM users WHERE LOWER(username) = LOWER(?)")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Integer.valueOf(rs.getInt(1)) : null;
            }
        }
    }

    public boolean setRole(String username, String role) throws SQLException {
        if (!"ADMIN".equals(role) && !"USER".equals(role)) return false;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET role = ? WHERE LOWER(username) = LOWER(?)")) {
            ps.setString(1, role);
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteUser(String username) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE LOWER(username) = LOWER(?)")) {
            ps.setString(1, username);
            return ps.executeUpdate() > 0;
        }
    }
}
