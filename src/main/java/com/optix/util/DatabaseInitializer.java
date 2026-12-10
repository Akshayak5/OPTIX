package com.optix.util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/**
 * Creates the tables on startup if they are missing (same DDL as resources/db/schema.sql)
 * and seeds the product catalogue the first time, so the storefront is never empty.
 * The `optix` database itself must already exist (CREATE DATABASE optix;).
 */
public class DatabaseInitializer implements ServletContextListener {

    private static final String[] DDL = {
        "CREATE TABLE IF NOT EXISTS users ("
        + " id INT AUTO_INCREMENT PRIMARY KEY, full_name VARCHAR(100) NOT NULL, email VARCHAR(150) NOT NULL UNIQUE,"
        + " phone VARCHAR(15) NOT NULL UNIQUE, username VARCHAR(50) NOT NULL UNIQUE, password VARCHAR(255) NOT NULL,"
        + " role VARCHAR(10) NOT NULL DEFAULT 'USER', created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)",

        "CREATE TABLE IF NOT EXISTS products ("
        + " id INT AUTO_INCREMENT PRIMARY KEY, brand VARCHAR(80) NOT NULL, name VARCHAR(120) NOT NULL,"
        + " category VARCHAR(30) NOT NULL DEFAULT 'eyeglasses', price INT NOT NULL, original_price INT NULL,"
        + " rating DECIMAL(2,1) NOT NULL DEFAULT 4.0, flag VARCHAR(20) NOT NULL DEFAULT 'NEW',"
        + " shape VARCHAR(20) NOT NULL DEFAULT 'round', gender VARCHAR(10) NOT NULL DEFAULT 'unisex',"
        + " color VARCHAR(7) NOT NULL DEFAULT '#1D1633', stock INT NOT NULL DEFAULT 0, description TEXT NULL,"
        + " image_url VARCHAR(500) NULL, image_data MEDIUMBLOB NULL, image_type VARCHAR(60) NULL,"
        + " featured TINYINT(1) NOT NULL DEFAULT 0, active TINYINT(1) NOT NULL DEFAULT 1,"
        + " created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
        + " updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
        + " INDEX idx_products_category (category), INDEX idx_products_active (active))",

        "CREATE TABLE IF NOT EXISTS orders ("
        + " id INT AUTO_INCREMENT PRIMARY KEY, order_code VARCHAR(20) NOT NULL UNIQUE, user_id INT NULL,"
        + " customer_name VARCHAR(100) NOT NULL, phone VARCHAR(15) NULL, address VARCHAR(300) NULL,"
        + " city VARCHAR(80) NULL, district VARCHAR(80) NULL, state VARCHAR(60) NULL, pincode VARCHAR(10) NULL, payment_method VARCHAR(20) NOT NULL DEFAULT 'COD',"
        + " subtotal INT NOT NULL, discount INT NOT NULL DEFAULT 0, shipping INT NOT NULL DEFAULT 0, total INT NOT NULL,"
        + " status VARCHAR(20) NOT NULL DEFAULT 'PLACED', created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
        + " CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL)",

        "CREATE TABLE IF NOT EXISTS order_items ("
        + " id INT AUTO_INCREMENT PRIMARY KEY, order_id INT NOT NULL, product_id INT NULL,"
        + " product_name VARCHAR(220) NOT NULL, price INT NOT NULL, qty INT NOT NULL,"
        + " has_power TINYINT(1) NOT NULL DEFAULT 0, power_type VARCHAR(40) NULL,"
        + " r_sph DECIMAL(4,2) NULL, r_cyl DECIMAL(4,2) NULL, r_axis SMALLINT NULL,"
        + " l_sph DECIMAL(4,2) NULL, l_cyl DECIMAL(4,2) NULL, l_axis SMALLINT NULL, pd DECIMAL(4,1) NULL,"
        + " CONSTRAINT fk_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,"
        + " CONSTRAINT fk_items_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL)",

        // Admin-managed dropdown/filter values for products.shape and products.color
        "CREATE TABLE IF NOT EXISTS frame_shapes ("
        + " id INT AUTO_INCREMENT PRIMARY KEY, code VARCHAR(20) NOT NULL UNIQUE, label VARCHAR(40) NOT NULL)",

        "CREATE TABLE IF NOT EXISTS frame_colors ("
        + " id INT AUTO_INCREMENT PRIMARY KEY, hex VARCHAR(7) NOT NULL UNIQUE, label VARCHAR(30) NOT NULL UNIQUE)"
    };

    // code, label - the shapes the storefront shipped with
    private static final String[][] DEFAULT_SHAPES = {
        {"round", "Round"}, {"square", "Square"}, {"rect", "Rectangle"}, {"aviator", "Aviator"}, {"cateye", "Cat Eye"}
    };

    // hex, label - the colours the storefront shipped with
    private static final String[][] DEFAULT_COLORS = {
        {"#1D1633", "Black"}, {"#B23A3A", "Red"}, {"#3A5CB2", "Blue"}, {"#5F3AF0", "Violet"},
        {"#C79A3B", "Gold"}, {"#8A8A8A", "Grey"}, {"#FFFFFF", "White"}
    };

    // brand, name, category, price, original, rating, flag, shape, gender, color, stock, featured
    private static final Object[][] SEED = {
        {"Vince Arthur", "VA 1012 Round Frame", "eyeglasses", 2999, null, 4.7, "BESTSELLER", "round", "men", "#3A5CB2", 40, 1},
        {"John Jacobs", "JJ Tint 1234", "eyeglasses", 2499, 3499, 4.6, "NEW", "rect", "unisex", "#1D1633", 35, 1},
        {"Aqualens", "Daily Wear Sunglass", "sunglasses", 1799, 2249, 4.5, "SALE", "aviator", "unisex", "#8A8A8A", 60, 1},
        {"Ray-Ban", "RB 5228 Classic", "eyeglasses", 6499, null, 4.8, "BESTSELLER", "round", "unisex", "#1D1633", 20, 1},
        {"Lenskart Air", "LA E103", "eyeglasses", 1999, null, 4.5, "NEW", "square", "women", "#C79A3B", 50, 0},
        {"Fastrack", "FST 2003", "eyeglasses", 1899, null, 4.4, "NEW", "rect", "men", "#8A8A8A", 50, 0},
        {"Tom Ford", "TF 5601", "eyeglasses", 11099, null, 4.9, "NEW", "square", "men", "#B23A3A", 8, 0},
        {"Oakley", "OX 3217", "eyeglasses", 7499, null, 4.6, "NEW", "rect", "men", "#5F3AF0", 12, 0},
        {"Vogue", "VO 4081", "eyeglasses", 4299, null, 4.7, "NEW", "cateye", "women", "#B23A3A", 18, 0},
        {"Prada", "PR 17WV", "eyeglasses", 10999, null, 4.8, "NEW", "square", "women", "#1D1633", 6, 0},
        {"Titan", "TT 2245", "eyeglasses", 1599, null, 4.3, "NEW", "aviator", "men", "#C79A3B", 45, 0},
        {"Carrera", "CA 8837", "eyeglasses", 5299, null, 4.5, "BESTSELLER", "aviator", "men", "#8A8A8A", 15, 0},
        {"Gucci", "GG 0027O", "eyeglasses", 15999, null, 4.9, "NEW", "cateye", "women", "#5F3AF0", 5, 0},
        {"John Jacobs", "JJ Sleek 902", "eyeglasses", 2799, null, 4.4, "NEW", "rect", "unisex", "#3A5CB2", 30, 0},
        {"Vincent Chase", "VC 9012", "eyeglasses", 1699, null, 4.2, "NEW", "round", "unisex", "#8A8A8A", 55, 0},
        {"Ray-Ban", "RB 3025 Aviator", "eyeglasses", 7999, null, 4.9, "BESTSELLER", "aviator", "unisex", "#C79A3B", 14, 0},
        {"Lenskart Air", "LA E210", "eyeglasses", 2199, null, 4.3, "NEW", "cateye", "women", "#B23A3A", 33, 0},
        {"Fastrack", "FST 3311", "eyeglasses", 1499, null, 4.1, "NEW", "square", "men", "#1D1633", 42, 0},
        {"Oakley", "OX 8046", "eyeglasses", 8299, null, 4.7, "NEW", "rect", "men", "#3A5CB2", 10, 0},
        {"Tom Ford", "TF 5713", "eyeglasses", 12499, null, 4.8, "BESTSELLER", "round", "women", "#5F3AF0", 7, 0},
        {"Vogue", "VO 5361", "eyeglasses", 3799, null, 4.5, "NEW", "round", "women", "#C79A3B", 22, 0},
        {"Titan", "TT 1187", "eyeglasses", 1399, null, 4.0, "NEW", "square", "unisex", "#8A8A8A", 48, 0},
        {"Carrera", "CA 205", "eyeglasses", 4999, null, 4.4, "NEW", "aviator", "men", "#1D1633", 16, 0},
        {"Prada", "PR 09WS", "eyeglasses", 13499, null, 4.9, "BESTSELLER", "cateye", "women", "#B23A3A", 4, 0},
        {"Vincent Chase", "VC 1145", "eyeglasses", 1899, null, 4.2, "NEW", "rect", "unisex", "#5F3AF0", 38, 0}
    };

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (Connection c = DatabaseConnection.getConnection(); Statement st = c.createStatement()) {
            for (String ddl : DDL) {
                st.executeUpdate(ddl);
            }
            // Existing installs: add the new address columns if the orders table predates them.
            addColumnIfMissing(st, "orders", "district", "VARCHAR(80) NULL AFTER city");
            addColumnIfMissing(st, "orders", "state", "VARCHAR(60) NULL AFTER district");
            // Existing installs: the users table may predate the created_at / role columns (admin panel needs them).
            addColumnIfMissing(st, "users", "role", "VARCHAR(10) NOT NULL DEFAULT 'USER'");
            addColumnIfMissing(st, "users", "created_at", "TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP");
            // Existing installs: eye-power columns on order_items.
            addColumnIfMissing(st, "order_items", "has_power", "TINYINT(1) NOT NULL DEFAULT 0");
            addColumnIfMissing(st, "order_items", "power_type", "VARCHAR(40) NULL");
            addColumnIfMissing(st, "order_items", "r_sph", "DECIMAL(4,2) NULL");
            addColumnIfMissing(st, "order_items", "r_cyl", "DECIMAL(4,2) NULL");
            addColumnIfMissing(st, "order_items", "r_axis", "SMALLINT NULL");
            addColumnIfMissing(st, "order_items", "l_sph", "DECIMAL(4,2) NULL");
            addColumnIfMissing(st, "order_items", "l_cyl", "DECIMAL(4,2) NULL");
            addColumnIfMissing(st, "order_items", "l_axis", "SMALLINT NULL");
            addColumnIfMissing(st, "order_items", "pd", "DECIMAL(4,1) NULL");
            seedProductsIfEmpty(c);
            seedFrameOptions(c);
            sce.getServletContext().log("OPTIX: database tables verified.");
        } catch (SQLException e) {
            sce.getServletContext().log("OPTIX: could not initialise the database - " + e.getMessage(), e);
        }
    }

    private void addColumnIfMissing(Statement st, String table, String column, String definition) throws SQLException {
        try {
            st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        } catch (SQLException e) {
            if (e.getErrorCode() != 1060) throw e; // 1060 = duplicate column name (already migrated)
        }
    }

    private void seedProductsIfEmpty(Connection c) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM products")) {
            if (rs.next() && rs.getInt(1) > 0) return;
        }
        String sql = "INSERT INTO products (brand, name, category, price, original_price, rating, flag, shape, gender,"
                + " color, stock, featured) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
            for (Object[] r : SEED) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setInt(4, (Integer) r[3]);
                if (r[4] == null) ps.setNull(5, java.sql.Types.INTEGER); else ps.setInt(5, (Integer) r[4]);
                ps.setDouble(6, (Double) r[5]);
                ps.setString(7, (String) r[6]);
                ps.setString(8, (String) r[7]);
                ps.setString(9, (String) r[8]);
                ps.setString(10, (String) r[9]);
                ps.setInt(11, (Integer) r[10]);
                ps.setInt(12, (Integer) r[11]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /**
     * Fills frame_shapes / frame_colors with the defaults the first time only (so options an admin
     * deletes stay deleted), then makes sure every shape/colour already used by a product is listed.
     */
    private void seedFrameOptions(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            if (isEmpty(st, "frame_shapes")) {
                try (java.sql.PreparedStatement ps = c.prepareStatement("INSERT INTO frame_shapes (code, label) VALUES (?, ?)")) {
                    for (String[] r : DEFAULT_SHAPES) { ps.setString(1, r[0]); ps.setString(2, r[1]); ps.addBatch(); }
                    ps.executeBatch();
                }
            }
            if (isEmpty(st, "frame_colors")) {
                try (java.sql.PreparedStatement ps = c.prepareStatement("INSERT INTO frame_colors (hex, label) VALUES (?, ?)")) {
                    for (String[] r : DEFAULT_COLORS) { ps.setString(1, r[0]); ps.setString(2, r[1]); ps.addBatch(); }
                    ps.executeBatch();
                }
            }
            // Existing installs: never leave a product pointing at a shape/colour that isn't in the list.
            st.executeUpdate("INSERT IGNORE INTO frame_shapes (code, label) "
                    + "SELECT DISTINCT shape, shape FROM products WHERE shape NOT IN (SELECT code FROM frame_shapes)");
            st.executeUpdate("INSERT IGNORE INTO frame_colors (hex, label) "
                    + "SELECT DISTINCT color, color FROM products WHERE color NOT IN (SELECT hex FROM frame_colors)");
        }
    }

    private boolean isEmpty(Statement st, String table) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return !rs.next() || rs.getInt(1) == 0;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // nothing to clean up (connections are opened per request)
    }
}