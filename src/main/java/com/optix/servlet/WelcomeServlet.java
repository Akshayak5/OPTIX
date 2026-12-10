package com.optix.servlet;

import java.io.IOException;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.optix.model.User;

/**
 * Handles the bare site address (http://localhost:8080/).
 *  Always -> login.html (no longer mapped in web.xml; the welcome-file list does this)
 */
public class WelcomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession(false);
        Object user = session == null ? null : session.getAttribute("loggedInUser");

        String target = "/login.html"; // site root always opens the login page

        resp.sendRedirect(req.getContextPath() + target);
    }
}