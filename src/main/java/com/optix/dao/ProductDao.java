package com.optix.dao;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.optix.model.Product;
import com.optix.util.DatabaseConnection;

/** JDBC access for the `products` table. */
public class ProductDao {

    private static final String COLS =
            "id, brand, name, category, price, original_price, rating, flag, shape, gender, color, "
            + "stock, description, image_url, (image_data IS NOT NULL) AS has_img, featured, active, updated_at";

    /** Storefront list: only active products, optionally filtered. */
    public List<Product> findActive(String category, boolean featuredOnly) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLS + " FROM products WHERE active = 1");
        if (category != null && !category.isEmpty()) sql.append(" AND category = ?");
        if (featuredOnly) sql.append(" AND featured = 1");
        sql.append(" ORDER BY id");
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            if (category != null && !category.isEmpty()) ps.setString(1, category);
            return readAll(ps);
        }
    }

    /** Admin list: everything, newest first. */
    public List<Product> findAll() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM products ORDER BY id DESC")) {
            return readAll(ps);
        }
    }

    public Product findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM products WHERE id = ?")) {
            ps.setInt(1, id);
            List<Product> list = readAll(ps);
            return list.isEmpty() ? null : list.get(0);
        }
    }

    public int count() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM products")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Inserts a product. When imageStream is non-null the uploaded photo is stored
     * in the row (and wins over image_url).
     */
    public int insert(Product p, InputStream imageStream, String imageType) throws SQLException {
        String sql = "INSERT INTO products (brand, name, category, price, original_price, rating, flag, shape, "
                + "gender, color, stock, description, image_url, image_data, image_type, featured, active) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int i = bindCommon(ps, p);
            if (imageStream != null) {
                ps.setBinaryStream(i++, imageStream);
                ps.setString(i++, imageType);
            } else {
                ps.setNull(i++, Types.BLOB);
                ps.setNull(i++, Types.VARCHAR);
            }
            ps.setBoolean(i++, p.isFeatured());
            ps.setBoolean(i, p.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    /**
     * Updates a product. imageStream null = keep the existing photo,
     * unless removeImage is true, which clears the stored photo.
     */
    public boolean update(Product p, InputStream imageStream, String imageType, boolean removeImage) throws SQLException {
        String imgSql = imageStream != null ? ", image_data = ?, image_type = ?"
                : (removeImage ? ", image_data = NULL, image_type = NULL" : "");
        String sql = "UPDATE products SET brand=?, name=?, category=?, price=?, original_price=?, rating=?, flag=?, "
                + "shape=?, gender=?, color=?, stock=?, description=?, image_url=?" + imgSql
                + ", featured=?, active=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int i = bindCommon(ps, p);
            if (imageStream != null) {
                ps.setBinaryStream(i++, imageStream);
                ps.setString(i++, imageType);
            }
            ps.setBoolean(i++, p.isFeatured());
            ps.setBoolean(i++, p.isActive());
            ps.setInt(i, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Flips one boolean column. field must be "active" or "featured". */
    public boolean setFlag(int id, String field, boolean value) throws SQLException {
        if (!"active".equals(field) && !"featured".equals(field)) {
            throw new IllegalArgumentException("Unsupported field");
        }
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE products SET " + field + " = ? WHERE id = ?")) {
            ps.setBoolean(1, value);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Returns {contentType, bytes} for the stored photo, or null. */
    public Object[] findImage(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT image_type, image_data FROM products WHERE id = ? AND image_data IS NOT NULL")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Object[]{rs.getString(1), rs.getBytes(2)};
            }
        }
    }

    // ---------------------------------------------------------------------

    private int bindCommon(PreparedStatement ps, Product p) throws SQLException {
        int i = 1;
        ps.setString(i++, p.getBrand().trim());
        ps.setString(i++, p.getName().trim());
        ps.setString(i++, p.getCategory());
        ps.setInt(i++, p.getPrice());
        if (p.getOriginalPrice() == null) ps.setNull(i++, Types.INTEGER); else ps.setInt(i++, p.getOriginalPrice());
        ps.setDouble(i++, p.getRating());
        ps.setString(i++, p.getFlag());
        ps.setString(i++, p.getShape());
        ps.setString(i++, p.getGender());
        ps.setString(i++, p.getColor().toUpperCase());
        ps.setInt(i++, p.getStock());
        ps.setString(i++, p.getDescription());
        ps.setString(i++, p.getImageUrl() == null || p.getImageUrl().isEmpty() ? null : p.getImageUrl());
        return i;
    }

    private List<Product> readAll(PreparedStatement ps) throws SQLException {
        List<Product> out = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getInt("id"));
                p.setBrand(rs.getString("brand"));
                p.setName(rs.getString("name"));
                p.setCategory(rs.getString("category"));
                p.setPrice(rs.getInt("price"));
                int orig = rs.getInt("original_price");
                p.setOriginalPrice(rs.wasNull() ? null : Integer.valueOf(orig));
                p.setRating(rs.getDouble("rating"));
                p.setFlag(rs.getString("flag"));
                p.setShape(rs.getString("shape"));
                p.setGender(rs.getString("gender"));
                p.setColor(rs.getString("color"));
                p.setStock(rs.getInt("stock"));
                p.setDescription(rs.getString("description"));
                p.setImageUrl(rs.getString("image_url"));
                p.setHasImageData(rs.getBoolean("has_img"));
                p.setFeatured(rs.getBoolean("featured"));
                p.setActive(rs.getBoolean("active"));
                p.setUpdatedAt(rs.getTimestamp("updated_at"));
                out.add(p);
            }
        }
        return out;
    }
}
