package com.hostel.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String contextPath = request.getContextPath();
        String path = request.getRequestURI().substring(contextPath.length());

        // Allow login, logout, static CSS, and root entry
        if (path.equals("/login")
                || path.equals("/logout")
                || path.equals("/")
                || path.equals("/index.jsp")
                || path.startsWith("/css/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        String role = (session != null) ? (String) session.getAttribute("userRole") : null;

        if (role == null) {
            response.sendRedirect(contextPath + "/login");
            return;
        }

        // Move one-time flash messages from session to request scope
        transferFlash(session, request, "flashSuccess");
        transferFlash(session, request, "flashError");

        // Warden-only endpoints
        if ((path.equals("/students/add") || path.equals("/complaints/update"))
                && !"WARDEN".equals(role)) {
            session.setAttribute("flashError", "Only the hostel warden can perform this action.");
            response.sendRedirect(contextPath + "/complaints");
            return;
        }

        chain.doFilter(request, response);
    }

    private void transferFlash(HttpSession session, HttpServletRequest request, String key) {
        Object value = session.getAttribute(key);
        if (value != null) {
            request.setAttribute(key, value);
            session.removeAttribute(key);
        }
    }
}
