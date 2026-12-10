package com.optix.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.optix.dao.FrameOptionDao;
import com.optix.dao.ProductDao;
import com.optix.model.Product;
import com.optix.util.JsonUtil;

/**
 * Public, read-only product feed for the storefront: GET /catalog
 * Optional params: category=eyeglasses|sunglasses|..., featured=1
 * GET /catalog?options=1 returns the admin-managed frame shapes and colours instead:
 *   {"shapes":[{"code","label"}],"colors":[{"hex","label"}]}
 * Deliberately NOT under /api/* because that path requires a login.
 */
public class CatalogServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ProductDao dao = new ProductDao();
    private final FrameOptionDao frameOptions = new FrameOptionDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-cache");

        try (PrintWriter out = resp.getWriter()) {
            try {
                if ("1".equals(req.getParameter("options"))) {
                    out.write(JsonUtil.toJson(frameOptions.options(false)));
                    return;
                }
                List<Product> products = dao.findActive(
                        req.getParameter("category"), "1".equals(req.getParameter("featured")));
                List<Map<String, Object>> list = new ArrayList<>();
                for (Product p : products) {
                    Map<String, Object> m = JsonUtil.productMap(p);
                    m.remove("imageUrl");
                    list.add(m);
                }
                out.write(JsonUtil.toJson(list));
            } catch (SQLException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.write("{\"error\":\"Could not load products.\"}");
            }
        }
    }
}