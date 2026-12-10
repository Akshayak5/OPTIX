package com.optix.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.optix.util.DatabaseConnection;

/**
 * Admin-managed lists of frame shapes and frame colours (tables `frame_shapes` / `frame_colors`).
 * A shape is identified by a short lowercase code (stored in products.shape); a colour by its
 * #RRGGBB hex value (stored in products.color).
 */
public class FrameOptionDao {

    /** MySQL error code for a duplicate key (unique constraint). */
    private static final int DUPLICATE = 1062;

    // ------------------------------------------------------------------ read

    /** Shapes in the order they were added. When withUsage is true each map also has "used" (product count). */
    public List<Map<String, Object>> listShapes(boolean withUsage) throws SQLException {
        String sql = withUsage
                ? "SELECT s.code, s.label, (SELECT COUNT(*) FROM products p WHERE p.shape = s.code) AS used"
                  + " FROM frame_shapes s ORDER BY s.id"
                : "SELECT code, label, 0 AS used FROM frame_shapes ORDER BY id";
        List<Map<String, Object>> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("code", rs.getString("code"));
                m.put("label", rs.getString("label"));
                if (withUsage) m.put("used", rs.getInt("used"));
                out.add(m);
            }
        }
        return out;
    }

    /** Colours in the order they were added. When withUsage is true each map also has "used". */
    public List<Map<String, Object>> listColors(boolean withUsage) throws SQLException {
        String sql = withUsage
                ? "SELECT f.hex, f.label, (SELECT COUNT(*) FROM products p WHERE p.color = f.hex) AS used"
                  + " FROM frame_colors f ORDER BY f.id"
                : "SELECT hex, label, 0 AS used FROM frame_colors ORDER BY id";
        List<Map<String, Object>> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("hex", rs.getString("hex"));
                m.put("label", rs.getString("label"));
                if (withUsage) m.put("used", rs.getInt("used"));
                out.add(m);
            }
        }
        return out;
    }

    /** {shapes:[...], colors:[...]} - the shape the storefront and admin panel consume. */
    public Map<String, Object> options(boolean withUsage) throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("shapes", listShapes(withUsage));
        m.put("colors", listColors(withUsage));
        return m;
    }

    public boolean shapeExists(String code) throws SQLException {
        return exists("SELECT 1 FROM frame_shapes WHERE code = ?", code);
    }

    public boolean colorExists(String hex) throws SQLException {
        return exists("SELECT 1 FROM frame_colors WHERE hex = ?", hex == null ? null : hex.toUpperCase());
    }

    // ----------------------------------------------------------------- write

    /** @return true when added, false when that shape already exists. */
    public boolean addShape(String code, String label) throws SQLException {
        return insert("INSERT INTO frame_shapes (code, label) VALUES (?, ?)", code, label);
    }

    /** @return true when added, false when that hex or name already exists. */
    public boolean addColor(String hex, String label) throws SQLException {
        return insert("INSERT INTO frame_colors (hex, label) VALUES (?, ?)", hex.toUpperCase(), label);
    }

    public boolean deleteShape(String code) throws SQLException {
        return update("DELETE FROM frame_shapes WHERE code = ?", code);
    }

    public boolean deleteColor(String hex) throws SQLException {
        return update("DELETE FROM frame_colors WHERE hex = ?", hex.toUpperCase());
    }

    // ------------------------------------------------------------ usage info

    public int countProductsWithShape(String code) throws SQLException {
        return count("SELECT COUNT(*) FROM products WHERE shape = ?", code);
    }

    public int countProductsWithColor(String hex) throws SQLException {
        return count("SELECT COUNT(*) FROM products WHERE color = ?", hex.toUpperCase());
    }

    public int countShapes() throws SQLException {
        return count("SELECT COUNT(*) FROM frame_shapes", null);
    }

    public int countColors() throws SQLException {
        return count("SELECT COUNT(*) FROM frame_colors", null);
    }

    // --------------------------------------------------------------- helpers

    private boolean exists(String sql, String value) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int count(String sql, String value) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (value != null) ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private boolean update(String sql, String value) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, value);
            return ps.executeUpdate() > 0;
        }
    }

    private boolean insert(String sql, String a, String b) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a);
            ps.setString(2, b);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE) return false;
            throw e;
        }
    }
}