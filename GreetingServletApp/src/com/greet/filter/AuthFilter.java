package com.greet.filter;

import com.greet.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Container-level role-based access control.
 *
 * <p>Mapped to {@code /*} in {@code web.xml}, this filter runs before every
 * request and enforces three rules:</p>
 * <ol>
 *   <li>Public paths (login, register, logout, unauthorized, uploads, index)
 *       pass through untouched.</li>
 *   <li>Any other path requires an authenticated session, else redirect to
 *       {@code /login}.</li>
 *   <li>Create / edit / delete greeting paths require the {@code ADMIN} role,
 *       else redirect to {@code /unauthorized}.</li>
 * </ol>
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialisation needed.
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        String path = httpRequest.getRequestURI()
                .substring(httpRequest.getContextPath().length());

        // 1. Exclude public assets and controllers.
        if (path.equals("/") || path.equals("/login") || path.equals("/register")
                || path.equals("/logout") || path.equals("/unauthorized")
                || path.startsWith("/uploads/") || path.equals("/index.jsp")) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Active session authentication check.
        if (session == null || session.getAttribute("currentUser") == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("currentUser");

        // 3. Authorization role check: only ADMIN may create, edit or delete.
        if (path.equals("/greetings/new") || path.equals("/greetings/edit")
                || path.equals("/greetings/delete")) {
            if (!"ADMIN".equals(user.getRole())) {
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/unauthorized");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // No resources to release.
    }
}
