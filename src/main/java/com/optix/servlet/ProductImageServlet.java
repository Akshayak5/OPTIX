package com.optix.servlet;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.optix.dao.ProductDao;

/** Streams an uploaded product photo from the database: GET /product-image?id=5 */
public class ProductImageServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ProductDao dao = new ProductDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id;
        try {
            id = Integer.parseInt(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            Object[] img = dao.findImage(id);
            if (img == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            byte[] bytes = (byte[]) img[1];
            resp.setContentType(img[0] == null ? "image/jpeg" : (String) img[0]);
            resp.setContentLength(bytes.length);
            // the URL carries a version (?v=updated_at), so it can be cached hard
            resp.setHeader("Cache-Control", "public, max-age=86400");
            resp.setHeader("X-Content-Type-Options", "nosniff");
            try (OutputStream os = resp.getOutputStream()) {
                os.write(bytes);
            }
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
