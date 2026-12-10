package com.optix.filter;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Customers must have an account (be logged in) to use the cart, the wishlist,
 * checkout and to place an order.
 *  - Pages (cart.html, wishlist.html, checkout.html): redirect to login.html,
 *    remembering where the customer was heading via ?next=.
 *  - /place-order (called with fetch): answer 401 JSON so a guest can never
 *    create an order by calling the endpoint directly.
 */
public class ShopAuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // nothing to initialise
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("loggedInUser") != null;

        if (loggedIn) {
            chain.doFilter(request, response);
            return;
        }

        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (path.startsWith("/place-order")) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write("{\"ok\":false,\"error\":\"Please create an account or log in to place an order.\"}");
            return;
        }

        String page = path.startsWith("/") ? path.substring(1) : path;
        resp.sendRedirect(req.getContextPath() + "/login.html?error="
                + URLEncoder.encode("Please log in or create an account to use your cart and wishlist.", StandardCharsets.UTF_8)
                + "&next=" + URLEncoder.encode(page, StandardCharsets.UTF_8));
    }

    @Override
    public void destroy() {
        // nothing to clean up
    }
}
