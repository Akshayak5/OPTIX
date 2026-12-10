package com.optix.filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.optix.model.User;

/**
 * Guards admin-only pages (currently just dashboard.jsp).
 *  - Not logged in at all  -> bounce to login, same as the old behaviour.
 *  - Logged in but not an admin -> already signed in, so send them to the
 *    storefront instead of the login page, with a message explaining why.
 *  - Logged in as admin -> let the request through.
 */
public class AdminFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Filter initialization
    }

    @Override
    public void doFilter(ServletRequest request,
                          ServletResponse response,
                          FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        Object attr = session == null ? null : session.getAttribute("loggedInUser");

        boolean isApi = req.getRequestURI().startsWith(req.getContextPath() + "/admin/api/");

        if (attr == null) {
            if (isApi) {
                apiError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Your session has expired. Please log in again.");
                return;
            }
            resp.sendRedirect(
                    req.getContextPath()
                    + "/login.html?error=Please+log+in+to+continue."
            );
            return;
        }

        User loggedInUser = (User) attr;
        if (!loggedInUser.isAdmin()) {
            if (isApi) {
                apiError(resp, HttpServletResponse.SC_FORBIDDEN, "Admin access required.");
                return;
            }
            resp.sendRedirect(
                    req.getContextPath()
                    + "/index.html?error=You+do+not+have+access+to+that+page."
            );
            return;
        }

        chain.doFilter(request, response);
    }

    private static void apiError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write("{\"ok\":false,\"error\":\"" + message + "\"}");
    }

    @Override
    public void destroy() {
        // Filter cleanup
    }
}