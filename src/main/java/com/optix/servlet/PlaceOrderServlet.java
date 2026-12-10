package com.optix.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.optix.dao.OrderDao;
import com.optix.exception.InvalidInputException;
import com.optix.model.Prescription;
import com.optix.model.User;
import com.optix.util.JsonUtil;

/**
 * POST /place-order  (form-encoded)
 *   items=1:2,5:1   power_<productId>=rSph,rCyl,rAxis,lSph,lCyl,lAxis,pd (optional, per item)
 *   name, phone, address, city, district, state, pincode, payment (cod|upi|card), promo
 * Prices, discounts, shipping and stock are all re-computed on the server.
 * Card details are never sent here - checkout is still a demo and charges nothing.
 */
public class PlaceOrderServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final OrderDao dao = new OrderDao();
    private final com.optix.dao.AdminDao adminDao = new com.optix.dao.AdminDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        Map<String, Object> result = new LinkedHashMap<>();
        try (PrintWriter out = resp.getWriter()) {
            try {
                Map<Integer, Integer> cart = new TreeMap<>();
                String items = req.getParameter("items");
                if (items != null) {
                    for (String part : items.split(",")) {
                        String[] kv = part.trim().split(":");
                        if (kv.length != 2) continue;
                        cart.merge(Integer.parseInt(kv[0]), Integer.parseInt(kv[1]), Integer::sum);
                    }
                }

                // optional eye power per product: power_<id> = rSph,rCyl,rAxis,lSph,lCyl,lAxis,pd
                Map<Integer, Prescription> power = new TreeMap<>();
                for (Integer id : cart.keySet()) {
                    String raw = req.getParameter("power_" + id);
                    if (raw != null && !raw.trim().isEmpty()) power.put(id, Prescription.parse(raw));
                }

                OrderDao.Shipping s = new OrderDao.Shipping();
                s.name = req.getParameter("name");
                s.phone = req.getParameter("phone");
                s.address = req.getParameter("address");
                s.city = req.getParameter("city");
                s.district = req.getParameter("district");
                s.state = req.getParameter("state");
                s.pincode = req.getParameter("pincode");
                s.payment = req.getParameter("payment");

                Integer userId = null;
                HttpSession session = req.getSession(false);
                User user = session == null ? null : (User) session.getAttribute("loggedInUser");
                if (user != null) {
                    userId = adminDao.userIdByUsername(user.getUsername());
                }

                result.putAll(dao.create(userId, s, cart, req.getParameter("promo"), power));
                result.put("ok", true);
            } catch (InvalidInputException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                result.put("ok", false);
                result.put("error", e.getMessage());
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                result.put("ok", false);
                result.put("error", "Invalid cart.");
            } catch (SQLException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                result.put("ok", false);
                result.put("error", "We couldn't place your order. Please try again.");
            }
            out.write(JsonUtil.toJson(result));
        }
    }
}