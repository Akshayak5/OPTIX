package com.optix.servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.optix.exception.InvalidInputException;
import com.optix.model.User;
import com.optix.service.UserOperations;
import com.optix.service.impl.UserOperationsImpl;
import com.optix.util.RedirectUtil;

/**
 * Phase 4 - Server-Side Integration and Execution.
 * Handles the registration form submitted from register.html.
 * GET  -> just forwards back to the static registration page (defensive, in case
 *         someone hits the servlet URL directly).
 * POST -> validates and creates the account through the UserOperations service.
 */
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserOperations userOperations = new UserOperationsImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/register.html");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String next = req.getParameter("next");

        try {
            if (password != null && !password.equals(confirmPassword)) {
                throw new InvalidInputException("Password and Confirm Password do not match.");
            }

            User created = userOperations.register(fullName, email, phone, username, password);

            // New accounts are never admins, so it's safe to sign them straight in
            // and send them to the storefront instead of bouncing them to login.
            HttpSession session = req.getSession(true);
            session.setAttribute("loggedInUser", created);
            session.setMaxInactiveInterval(30 * 60); // 30 minutes

            // Send them back to the page they came from (cart, wishlist, ...) if any.
            String target = RedirectUtil.hasNext(next)
                    ? RedirectUtil.safeNext(next)
                    : "index.html?registered=true";
            resp.sendRedirect(req.getContextPath() + "/" + target);

        } catch (InvalidInputException e) {
            resp.sendRedirect(req.getContextPath()
                    + "/register.html?error=" + urlEncode(e.getMessage())
                    + "&fullName=" + urlEncode(nullToEmpty(fullName))
                    + "&email=" + urlEncode(nullToEmpty(email))
                    + "&phone=" + urlEncode(nullToEmpty(phone))
                    + "&username=" + urlEncode(nullToEmpty(username))
                    + (RedirectUtil.hasNext(next) ? "&next=" + urlEncode(RedirectUtil.safeNext(next)) : ""));
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String urlEncode(String s) {
        return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8);
    }
}