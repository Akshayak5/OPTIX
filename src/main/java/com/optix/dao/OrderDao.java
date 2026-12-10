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

import com.optix.exception.InvalidInputException;
import com.optix.model.Prescription;
import com.optix.util.DatabaseConnection;

/** Orders + order items. Prices are always read from the database, never trusted from the browser. */
public class OrderDao {

    public static final String[] STATUSES = {"PLACED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"};
    private static final int FREE_SHIPPING_AT = 999;
    private static final int SHIPPING_FEE = 99;

    /** Customer details captured at checkout. */
    public static class Shipping {
        public String name, phone, address, city, district, state, pincode, payment;
    }

    /** Creates an order from {productId -> qty}. Returns {orderCode, total, ...}. */
    public Map<String, Object> create(Integer userId, Shipping s, Map<Integer, Integer> cart, String promo,
                                        Map<Integer, Prescription> power)
            throws SQLException, InvalidInputException {

        if (cart.isEmpty()) throw new InvalidInputException("Your cart is empty.");
        if (s.name == null || s.name.trim().length() < 2) throw new InvalidInputException("Name is required.");
        if (s.phone == null || !s.phone.matches("^[6-9]\\d{9}$")) throw new InvalidInputException("Enter a valid 10-digit mobile number.");
        if (s.address == null || s.address.trim().length() < 8) throw new InvalidInputException("Address is too short.");
        if (s.city == null || s.city.trim().isEmpty()) throw new InvalidInputException("City is required.");
        if (s.district == null || s.district.trim().isEmpty()) throw new InvalidInputException("District is required.");
        if (s.state == null || s.state.trim().isEmpty()) throw new InvalidInputException("State is required.");
        if (s.pincode == null || !s.pincode.matches("^[1-9]\\d{5}$")) throw new InvalidInputException("Enter a valid 6-digit pincode.");
        String payment = "upi".equalsIgnoreCase(s.payment) ? "UPI" : "card".equalsIgnoreCase(s.payment) ? "CARD" : "COD";

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                List<Object[]> lines = new ArrayList<>(); // {id, name, price, qty}
                int subtotal = 0;

                for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
                    int qty = e.getValue();
                    if (qty < 1 || qty > 10) throw new InvalidInputException("Invalid quantity.");
                    try (PreparedStatement ps = c.prepareStatement(
                            "SELECT brand, name, price, stock, active, category FROM products WHERE id = ? FOR UPDATE")) {
                        ps.setInt(1, e.getKey());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next() || !rs.getBoolean("active")) {
                                throw new InvalidInputException("An item in your cart is no longer available.");
                            }
                            String label = rs.getString("brand") + " " + rs.getString("name");
                            if (rs.getInt("stock") < qty) {
                                throw new InvalidInputException("Only " + rs.getInt("stock") + " left of " + label + ".");
                            }
                            int price = rs.getInt("price");
                            subtotal += price * qty;
                            Prescription rx = power == null ? null : power.get(e.getKey());
                            if (rx != null) {
                                String cat = rs.getString("category");
                                if (!"eyeglasses".equals(cat) && !"sunglasses".equals(cat) && !"contact-lenses".equals(cat)) {
                                    throw new InvalidInputException("Eye power can't be added to " + label + ".");
                                }
                            }
                            lines.add(new Object[]{e.getKey(), label, price, qty, rx});
                        }
                    }
                }

                int discount = 0;
                String code = promo == null ? "" : promo.trim().toUpperCase();
                if ("OPTIX10".equals(code)) {
                    discount = Math.round(subtotal * 10 / 100f);
                } else if ("WELCOME200".equals(code) && subtotal >= 1999) {
                    discount = 200;
                }
                discount = Math.min(discount, subtotal);
                int after = subtotal - discount;
                int shipping = after >= FREE_SHIPPING_AT ? 0 : SHIPPING_FEE;
                int total = after + shipping;

                String stamp = Long.toString(System.currentTimeMillis(), 36).toUpperCase();
                String orderCode = "OPX" + stamp.substring(Math.max(0, stamp.length() - 6))
                        + (10 + (int) (Math.random() * 90));

                int orderId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO orders (order_code, user_id, customer_name, phone, address, city, district, state, pincode,"
                        + " payment_method, subtotal, discount, shipping, total) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, orderCode);
                    if (userId == null) ps.setNull(2, java.sql.Types.INTEGER); else ps.setInt(2, userId);
                    ps.setString(3, s.name.trim());
                    ps.setString(4, s.phone);
                    ps.setString(5, s.address.trim());
                    ps.setString(6, s.city.trim());
                    ps.setString(7, s.district.trim());
                    ps.setString(8, s.state.trim());
                    ps.setString(9, s.pincode);
                    ps.setString(10, payment);
                    ps.setInt(11, subtotal);
                    ps.setInt(12, discount);
                    ps.setInt(13, shipping);
                    ps.setInt(14, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        orderId = keys.getInt(1);
                    }
                }

                try (PreparedStatement item = c.prepareStatement(
                        "INSERT INTO order_items (order_id, product_id, product_name, price, qty, has_power, power_type,"
                        + " r_sph, r_cyl, r_axis, l_sph, l_cyl, l_axis, pd) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
                     PreparedStatement stock = c.prepareStatement(
                        "UPDATE products SET stock = stock - ? WHERE id = ?")) {
                    for (Object[] l : lines) {
                        item.setInt(1, orderId);
                        item.setInt(2, (Integer) l[0]);
                        item.setString(3, (String) l[1]);
                        item.setInt(4, (Integer) l[2]);
                        item.setInt(5, (Integer) l[3]);
                        Prescription rx = (Prescription) l[4];
                        if (rx == null) {
                            item.setInt(6, 0);
                            item.setNull(7, java.sql.Types.VARCHAR);
                            item.setNull(8, java.sql.Types.DECIMAL);
                            item.setNull(9, java.sql.Types.DECIMAL);
                            item.setNull(10, java.sql.Types.SMALLINT);
                            item.setNull(11, java.sql.Types.DECIMAL);
                            item.setNull(12, java.sql.Types.DECIMAL);
                            item.setNull(13, java.sql.Types.SMALLINT);
                            item.setNull(14, java.sql.Types.DECIMAL);
                        } else {
                            item.setInt(6, 1);
                            item.setString(7, rx.type());
                            item.setDouble(8, rx.rSph);
                            item.setDouble(9, rx.rCyl);
                            item.setInt(10, rx.rAxis);
                            item.setDouble(11, rx.lSph);
                            item.setDouble(12, rx.lCyl);
                            item.setInt(13, rx.lAxis);
                            if (rx.pd == null) item.setNull(14, java.sql.Types.DECIMAL); else item.setDouble(14, rx.pd);
                        }
                        item.addBatch();
                        stock.setInt(1, (Integer) l[3]);
                        stock.setInt(2, (Integer) l[0]);
                        stock.addBatch();
                    }
                    item.executeBatch();
                    stock.executeBatch();
                }

                c.commit();

                Map<String, Object> out = new LinkedHashMap<>();
                out.put("orderCode", orderCode);
                out.put("subtotal", subtotal);
                out.put("discount", discount);
                out.put("shipping", shipping);
                out.put("total", total);
                out.put("promo", discount > 0 ? code : "");
                return out;

            } catch (SQLException | InvalidInputException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Admin list: newest first, each order with its items. */
    public List<Map<String, Object>> findAll() throws SQLException {
        List<Map<String, Object>> orders = new ArrayList<>();
        Map<Integer, Map<String, Object>> byId = new LinkedHashMap<>();
        try (Connection c = DatabaseConnection.getConnection()) {
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT o.*, u.username FROM orders o LEFT JOIN users u ON u.id = o.user_id "
                         + "ORDER BY o.id DESC LIMIT 500")) {
                while (rs.next()) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getInt("id"));
                    m.put("code", rs.getString("order_code"));
                    m.put("customer", rs.getString("customer_name"));
                    m.put("username", rs.getString("username"));
                    m.put("phone", rs.getString("phone"));
                    m.put("address", rs.getString("address"));
                    m.put("city", rs.getString("city"));
                    m.put("district", rs.getString("district"));
                    m.put("state", rs.getString("state"));
                    m.put("pincode", rs.getString("pincode"));
                    m.put("payment", rs.getString("payment_method"));
                    m.put("subtotal", rs.getInt("subtotal"));
                    m.put("discount", rs.getInt("discount"));
                    m.put("shipping", rs.getInt("shipping"));
                    m.put("total", rs.getInt("total"));
                    m.put("status", rs.getString("status"));
                    m.put("date", rs.getTimestamp("created_at").toString());
                    m.put("items", new ArrayList<Map<String, Object>>());
                    orders.add(m);
                    byId.put(rs.getInt("id"), m);
                }
            }
            if (!byId.isEmpty()) {
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery(
                             "SELECT order_id, product_name, price, qty, has_power, r_sph, r_cyl, r_axis, l_sph, l_cyl, l_axis, pd"
                             + " FROM order_items ORDER BY id")) {
                    while (rs.next()) {
                        Map<String, Object> o = byId.get(rs.getInt("order_id"));
                        if (o == null) continue;
                        Map<String, Object> it = new LinkedHashMap<>();
                        it.put("name", rs.getString("product_name"));
                        it.put("price", rs.getInt("price"));
                        it.put("qty", rs.getInt("qty"));
                        if (rs.getBoolean("has_power")) {
                            Prescription rx = new Prescription();
                            rx.rSph = rs.getDouble("r_sph");
                            rx.rCyl = rs.getDouble("r_cyl");
                            rx.rAxis = rs.getInt("r_axis");
                            rx.lSph = rs.getDouble("l_sph");
                            rx.lCyl = rs.getDouble("l_cyl");
                            rx.lAxis = rs.getInt("l_axis");
                            double pdv = rs.getDouble("pd");
                            rx.pd = rs.wasNull() ? null : pdv;
                            it.put("power", rx.summary());
                        }
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> items = (List<Map<String, Object>>) o.get("items");
                        items.add(it);
                    }
                }
            }
        }
        return orders;
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        boolean ok = false;
        for (String s : STATUSES) if (s.equals(status)) ok = true;
        if (!ok) return false;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE orders SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM orders WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}