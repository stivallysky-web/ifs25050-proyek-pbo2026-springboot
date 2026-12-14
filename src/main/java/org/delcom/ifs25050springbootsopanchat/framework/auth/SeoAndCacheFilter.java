package org.delcom.ifs25050springbootsopanchat.framework.auth;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SeoAndCacheFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String uri = req.getRequestURI();

        if ("/robots.txt".equals(uri)) {
            res.setContentType("text/plain; charset=UTF-8");
            res.setHeader("Cache-Control", "public, max-age=86400");
            res.getWriter().write("User-agent: *\nAllow: /\n");
            return;
        }
        if (uri.startsWith("/VAADIN/build/") || uri.startsWith("/aura/")) {
            res.setHeader("Cache-Control", "public, max-age=31536000, immutable");
        } else if (uri.startsWith("/VAADIN/") || uri.startsWith("/uploads/")) {
            res.setHeader("Cache-Control", "public, max-age=86400");
        }
        chain.doFilter(request, response);
    }
}