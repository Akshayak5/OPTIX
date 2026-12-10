package com.optix.servlet;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import com.optix.dao.AdminDao;
import com.optix.dao.FrameOptionDao;
import com.optix.dao.OrderDao;
import com.optix.dao.ProductDao;
import com.optix.model.Product;
import com.optix.model.User;
import com.optix.util.JsonUtil;

/**
 * JSON API behind the admin panel, mounted at /admin/api/*  (AdminFilter guards the whole prefix).
 *
 *  GET  /admin/api/stats
 *  GET  /admin/api/products                 POST /admin/api/products          (create or update, multipart)
 *  POST /admin/api/products/delete          POST /admin/api/products/toggle
 *  GET  /admin/api/orders                   POST /admin/api/orders/status     POST /admin/api/orders/delete
 *  GET  /admin/api/users                    POST /admin/api/users/role        POST /admin/api/users/delete
 *  GET  /admin/api/options                  (frame shapes + colours, with how many products use each)
 *  POST /admin/api/options/shape            POST /admin/api/options/shape/delete
 *  POST /admin/api/options/color            POST /admin/api/options/color/delete
 *
 * Every POST must carry the header "X-Requested-With: optix-admin" (a simple CSRF guard:
 * cross-site forms and images cannot set custom headers).
 */
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class AdminApiServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final long MAX_IMAGE = 2 * 1024 * 1024;

    private final ProductDao products = new ProductDao();
    private final OrderDao orders = new OrderDao();
    private final AdminDao admin = new AdminDao();
    private final FrameOptionDao options = new FrameOptionDao();

    // -------------------------------------------------------------- GET

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = path(req);
        try {
            switch (path) {
                case "stats":
                    json(resp, 200, admin.stats());
                    break;
                case "products": {
                    List<Map<String, Object>> list = new ArrayList<>();
                    for (Product p : products.findAll()) list.add(JsonUtil.productMap(p));
                    json(resp, 200, list);
                    break;
                }
                case "orders":
                    json(resp, 200, orders.findAll());
                    break;
                case "users":
                    json(resp, 200, admin.users());
                    break;
                case "options":
                    json(resp, 200, options.options(true));
                    break;
                default:
                    error(resp, 404, "Unknown endpoint.");
            }
        } catch (SQLException e) {
            log("Admin API GET failed", e);
            error(resp, 500, "Database error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------- POST

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");

        if (!"optix-admin".equals(req.getHeader("X-Requested-With"))) {
            error(resp, 403, "Missing request header.");
            return;
        }

        String path = path(req);
        try {
            switch (path) {
                case "products":
                    saveProduct(req, resp);
                    break;
                case "products/delete": {
                    int id = intParam(req, "id");
                    ok(resp, products.delete(id));
                    break;
                }
                case "products/toggle": {
                    int id = intParam(req, "id");
                    String field = req.getParameter("field");
                    if (!"active".equals(field) && !"featured".equals(field)) {
                        error(resp, 400, "Invalid field.");
                        return;
                    }
                    ok(resp, products.setFlag(id, field, "true".equals(req.getParameter("value"))));
                    break;
                }
                case "orders/status": {
                    boolean done = orders.updateStatus(intParam(req, "id"), req.getParameter("status"));
                    if (done) ok(resp, true); else error(resp, 400, "Invalid order or status.");
                    break;
                }
                case "orders/delete":
                    ok(resp, orders.delete(intParam(req, "id")));
                    break;
                case "users/role": {
                    String username = req.getParameter("username");
                    if (isSelf(req, username)) {
                        error(resp, 400, "You can't change your own role.");
                        return;
                    }
                    boolean done = admin.setRole(username, req.getParameter("role"));
                    if (done) ok(resp, true); else error(resp, 400, "Invalid user or role.");
                    break;
                }
                case "users/delete": {
                    String username = req.getParameter("username");
                    if (isSelf(req, username)) {
                        error(resp, 400, "You can't delete your own account.");
                        return;
                    }
                    ok(resp, admin.deleteUser(username));
                    break;
                }
                case "options/shape":
                    addShape(req, resp);
                    break;
                case "options/shape/delete":
                    deleteShape(req, resp);
                    break;
                case "options/color":
                    addColor(req, resp);
                    break;
                case "options/color/delete":
                    deleteColor(req, resp);
                    break;
                default:
                    error(resp, 404, "Unknown endpoint.");
            }
        } catch (NumberFormatException e) {
            error(resp, 400, "Invalid number in request.");
        } catch (SQLException e) {
            log("Admin API POST failed", e);
            error(resp, 500, "Database error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------ product save

    private void saveProduct(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {

        Product p = new Product();
        String idRaw = trim(req.getParameter("id"));
        boolean isUpdate = !idRaw.isEmpty();

        try {
            if (isUpdate) p.setId(Integer.parseInt(idRaw));
            p.setBrand(trim(req.getParameter("brand")));
            p.setName(trim(req.getParameter("name")));
            p.setCategory(trim(req.getParameter("category")));
            // trim() turns a missing value into "", so this fails with NumberFormatException (handled below)
            p.setPrice(Integer.parseInt(trim(req.getParameter("price"))));
            String orig = trim(req.getParameter("originalPrice"));
            p.setOriginalPrice(orig.isEmpty() ? null : Integer.valueOf(orig));
            String rating = trim(req.getParameter("rating"));
            p.setRating(rating.isEmpty() ? 4.0 : Double.parseDouble(rating));
            p.setFlag(trim(req.getParameter("flag")));
            p.setShape(trim(req.getParameter("shape")));
            p.setGender(trim(req.getParameter("gender")));
            p.setColor(trim(req.getParameter("color")));
            String stock = trim(req.getParameter("stock"));
            p.setStock(stock.isEmpty() ? 0 : Integer.parseInt(stock));
            p.setDescription(trim(req.getParameter("description")));
            p.setImageUrl(trim(req.getParameter("imageUrl")));
            p.setFeatured("on".equals(req.getParameter("featured")) || "true".equals(req.getParameter("featured")));
            p.setActive("on".equals(req.getParameter("active")) || "true".equals(req.getParameter("active")));
        } catch (NumberFormatException e) {
            error(resp, 400, "Price, stock and rating must be valid numbers.");
            return;
        }

        String problem = p.validate();
        if (problem != null) {
            error(resp, 400, problem);
            return;
        }
        if (!options.shapeExists(p.getShape())) {
            error(resp, 400, "Unknown frame shape. Add it under Frame options first.");
            return;
        }
        if (!options.colorExists(p.getColor())) {
            error(resp, 400, "Unknown frame colour. Add it under Frame options first.");
            return;
        }

        // optional photo upload
        Part photo;
        try {
            String ct = req.getContentType();
            photo = (ct != null && ct.toLowerCase().startsWith("multipart/")) ? req.getPart("image") : null;
        } catch (javax.servlet.ServletException | IllegalStateException e) {
            error(resp, 400, "Image is too large (max 2 MB).");
            return;
        }

        InputStream imageStream = null;
        String imageType = null;
        if (photo != null && photo.getSize() > 0) {
            imageType = photo.getContentType();
            if (imageType == null || !imageType.matches("image/(jpeg|png|webp|gif)")) {
                error(resp, 400, "Image must be a JPG, PNG, WebP or GIF.");
                return;
            }
            if (photo.getSize() > MAX_IMAGE) {
                error(resp, 400, "Image is too large (max 2 MB).");
                return;
            }
            imageStream = photo.getInputStream();
        }
        boolean removeImage = "true".equals(req.getParameter("removeImage"));

        try {
            if (isUpdate) {
                if (!products.update(p, imageStream, imageType, removeImage)) {
                    error(resp, 404, "Product not found.");
                    return;
                }
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("ok", true);
                out.put("id", p.getId());
                json(resp, 200, out);
            } else {
                int newId = products.insert(p, imageStream, imageType);
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("ok", true);
                out.put("id", newId);
                json(resp, 201, out);
            }
        } finally {
            if (imageStream != null) imageStream.close();
        }
    }

    // ------------------------------------------- frame shapes / colours

    /** Turns "Cat Eye" into the stored code "cateye" (lowercase letters/digits, max 20). */
    private static String slug(String label) {
        String s = label.toLowerCase().replaceAll("[^a-z0-9]", "");
        return s.length() > 20 ? s.substring(0, 20) : s;
    }

    private void addShape(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        String label = trim(req.getParameter("label")).replaceAll("\\s+", " ");
        if (label.isEmpty() || label.length() > 40) {
            error(resp, 400, "Enter a shape name (up to 40 characters).");
            return;
        }
        String code = slug(label);
        if (code.isEmpty()) {
            error(resp, 400, "The shape name must contain letters or numbers.");
            return;
        }
        if (!options.addShape(code, label)) {
            error(resp, 409, "A shape with that name already exists.");
            return;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("ok", true);
        out.put("code", code);
        json(resp, 201, out);
    }

    private void deleteShape(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        String code = trim(req.getParameter("code"));
        int inUse = options.countProductsWithShape(code);
        if (inUse > 0) {
            error(resp, 409, "Can't delete: " + inUse + " product" + (inUse == 1 ? " uses" : "s use")
                    + " this shape. Change those products first.");
            return;
        }
        if (options.countShapes() <= 1) {
            error(resp, 409, "You need to keep at least one frame shape.");
            return;
        }
        ok(resp, options.deleteShape(code));
    }

    private void addColor(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        String label = trim(req.getParameter("label")).replaceAll("\\s+", " ");
        String hex = trim(req.getParameter("hex"));
        if (label.isEmpty() || label.length() > 30) {
            error(resp, 400, "Enter a colour name (up to 30 characters).");
            return;
        }
        if (!hex.matches("^#[0-9A-Fa-f]{6}$")) {
            error(resp, 400, "Pick a colour (a hex value like #1D1633).");
            return;
        }
        if (!options.addColor(hex, label)) {
            error(resp, 409, "That colour or colour name already exists.");
            return;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("ok", true);
        out.put("hex", hex.toUpperCase());
        json(resp, 201, out);
    }

    private void deleteColor(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        String hex = trim(req.getParameter("hex"));
        if (!hex.matches("^#[0-9A-Fa-f]{6}$")) {
            error(resp, 400, "Invalid colour.");
            return;
        }
        int inUse = options.countProductsWithColor(hex);
        if (inUse > 0) {
            error(resp, 409, "Can't delete: " + inUse + " product" + (inUse == 1 ? " uses" : "s use")
                    + " this colour. Change those products first.");
            return;
        }
        if (options.countColors() <= 1) {
            error(resp, 409, "You need to keep at least one frame colour.");
            return;
        }
        ok(resp, options.deleteColor(hex));
    }

    // ----------------------------------------------------------- helpers

    private static String path(HttpServletRequest req) {
        String p = req.getPathInfo();
        if (p == null) return "";
        p = p.startsWith("/") ? p.substring(1) : p;
        return p.endsWith("/") ? p.substring(0, p.length() - 1) : p;
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static int intParam(HttpServletRequest req, String name) {
        return Integer.parseInt(req.getParameter(name).trim());
    }

    private static boolean isSelf(HttpServletRequest req, String username) {
        Object u = req.getSession().getAttribute("loggedInUser");
        return u instanceof User && username != null && ((User) u).getUsername().equalsIgnoreCase(username);
    }

    private static void ok(HttpServletResponse resp, boolean changed) throws IOException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ok", changed);
        if (!changed) m.put("error", "Nothing was changed - the record may no longer exist.");
        json(resp, changed ? 200 : 404, m);
    }

    private static void error(HttpServletResponse resp, int status, String message) throws IOException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ok", false);
        m.put("error", message);
        json(resp, status, m);
    }

    private static void json(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        try (PrintWriter out = resp.getWriter()) {
            out.write(JsonUtil.toJson(body));
        }
    }
}