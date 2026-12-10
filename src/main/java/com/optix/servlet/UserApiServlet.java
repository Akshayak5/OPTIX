package com.optix.servlet;

import com.optix.model.User;
import com.optix.util.JsonUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Phase 3 - "Represent user data format using JSON (simple structure)".
 * Small read-only endpoint the dashboard page calls with fetch() to display
 * the signed-in user's profile without a full page reload. Protected by
 * AuthFilter, same as dashboard.jsp.
 */
public class UserApiServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;

        try (PrintWriter out = resp.getWriter()) {
            if (user == null) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                out.write("{\"error\":\"Not logged in\"}");
            } else {
                out.write(JsonUtil.userToJson(user));
            }
        }
    }
}
