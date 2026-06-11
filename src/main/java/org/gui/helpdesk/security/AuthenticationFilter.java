package org.gui.helpdesk.security;

import jakarta.inject.Inject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter(urlPatterns = "*.xhtml")
public class AuthenticationFilter implements Filter {

    @Inject
    private UserSession userSession;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI().substring(request.getContextPath().length());

        // JSF-served static resources (css, js, images) are not pages
        if (path.startsWith("/jakarta.faces.resource")) {
            chain.doFilter(req, res);
            return;
        }

        // error pages must be reachable without a session (an expired-session
        // user is, by definition, anonymous)
        if (path.startsWith("/error/")) {
            chain.doFilter(req, res);
            return;
        }

        boolean loginPage = path.equals("/login.xhtml");

        if (userSession.isLoggedIn()) {
            if (loginPage) {
                response.sendRedirect(request.getContextPath() + "/dashboard.xhtml");
            } else if (path.startsWith("/admin/") && !userSession.isAdmin()) {
                // role guard for the admin area; services re-check anyway
                response.sendRedirect(request.getContextPath() + "/dashboard.xhtml");
            } else {
                chain.doFilter(req, res);
            }
        } else {
            if (loginPage) {
                chain.doFilter(req, res);
            } else {
                response.sendRedirect(request.getContextPath() + "/login.xhtml");
            }
        }
    }
}
