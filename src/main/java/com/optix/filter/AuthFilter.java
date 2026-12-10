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


public class AuthFilter implements Filter {


    @Override
    public void init(FilterConfig filterConfig)
            throws ServletException {

        // Filter initialization
    }


    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {


        HttpServletRequest req =
                (HttpServletRequest) request;

        HttpServletResponse resp =
                (HttpServletResponse) response;


        HttpSession session =
                req.getSession(false);


        boolean loggedIn =
                session != null &&
                session.getAttribute(
                        "loggedInUser"
                ) != null;


        if (loggedIn) {

            chain.doFilter(
                    request,
                    response
            );

        }

        else {

            resp.sendRedirect(
                    req.getContextPath() +
                    "/login.html?error=Please+log+in+to+continue."
            );
        }
    }


    @Override
    public void destroy() {

        // Filter cleanup
    }
}