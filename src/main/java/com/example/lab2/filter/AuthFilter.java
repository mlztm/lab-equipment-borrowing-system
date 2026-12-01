package com.example.lab2.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class AuthFilter implements Filter {
    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());

        System.out.println("[FILTER-2] AuthFilter path=" + path);
        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login?reason=required");
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean isPublic(String path) {
        return "/login".equals(path)
                || "/logout".equals(path)
                || path.startsWith("/assets/")
                || "/favicon.ico".equals(path);
    }

    @Override
    public void destroy() {
    }
}
