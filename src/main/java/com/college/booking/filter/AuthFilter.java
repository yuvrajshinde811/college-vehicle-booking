package com.college.booking.filter;

import com.college.booking.model.User;
import com.college.booking.util.WebUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Enforces session authentication and role-based route access.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Map<String, Set<String>> ROLE_RULES = Map.of(
        "/staff", Set.of("ADMIN"),
        "/vehicles", Set.of("ADMIN"),
        "/drivers", Set.of("ADMIN"),
        "/allocations", Set.of("ADMIN"),
        "/bookings/new", Set.of("STAFF"),
        "/bookings", Set.of("STAFF", "ADMIN"),
        "/trips", Set.of("STAFF", "ADMIN", "DRIVER"),
        "/dashboard", Set.of("STAFF", "ADMIN", "DRIVER")
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contextPath = request.getContextPath();
        String path = request.getRequestURI().substring(contextPath.length());

        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        User user = WebUtil.getLoggedInUser(request);
        if (user == null) {
            response.sendRedirect(contextPath + "/login");
            return;
        }

        Set<String> allowedRoles = ROLE_RULES.get(path);
        if (allowedRoles != null && !allowedRoles.contains(user.getRole())) {
            request.setAttribute("errorTitle", "Access Denied");
            request.setAttribute("errorMessage", "Your role (" + user.getRole() + ") does not have permission to access this page.");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
            return;
        }

        // Prevent caching of authenticated pages after logout
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return path.equals("/")
            || path.equals("/login")
            || path.equals("/login.jsp")
            || path.equals("/logout")
            || path.startsWith("/assets/");
    }
}
