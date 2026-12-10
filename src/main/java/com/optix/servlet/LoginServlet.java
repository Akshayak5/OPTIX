package com.optix.servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.optix.exception.AuthenticationException;
import com.optix.exception.InvalidInputException;
import com.optix.model.User;
import com.optix.service.UserOperations;
import com.optix.service.impl.UserOperationsImpl;
import com.optix.util.RedirectUtil;

public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserOperations userOperations =
            new UserOperationsImpl();


    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        resp.sendRedirect(
                req.getContextPath() +
                "/login.html"
        );
    }


    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String username =
                req.getParameter("username");

        String password =
                req.getParameter("password");


        try {

            // Authenticate user
            User user =
                    userOperations.authenticate(
                            username,
                            password
                    );


            // Create session
            HttpSession session =
                    req.getSession(true);


            // Store logged-in user
            session.setAttribute(
                    "loggedInUser",
                    user
            );


            // Session timeout = 30 minutes
            session.setMaxInactiveInterval(
                    30 * 60
            );


            // Admin -> Dashboard
            if (user.isAdmin()) {

                resp.sendRedirect(
                        req.getContextPath() +
                        "/admin.jsp"
                );

            }

            // Normal user -> the page they were heading to, else Home page
            else {

                resp.sendRedirect(
                        req.getContextPath() +
                        "/" + RedirectUtil.safeNext(req.getParameter("next"))
                );
            }


        }

        catch (
                InvalidInputException |
                AuthenticationException e
        ) {

            String next = req.getParameter("next");
            resp.sendRedirect(
                    req.getContextPath() +
                    "/login.html?error=" +
                    urlEncode(e.getMessage()) +
                    (next != null && !next.isEmpty()
                            ? "&next=" + urlEncode(RedirectUtil.safeNext(next))
                            : "")
            );
        }
    }


    private static String urlEncode(String s) {

        return URLEncoder.encode(
                s == null ? "" : s,
                StandardCharsets.UTF_8
        );
    }
}