package org.delcom.ifs25050springbootsopanchat.framework.auth;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.regex.Pattern;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SeoAndCacheFilter implements Filter {

    private static final Pattern BUNDLE = Pattern.compile(
            "/VAADIN/build/[a-zA-Z0-9_.-]+-[a-zA-Z0-9_-]{8}[.](?:js|css)");

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI()
                .substring(req.getContextPath().length());

        if ("/robots.txt".equals(path)) {

            res.setContentType("text/plain; charset=UTF-8");

            res.setHeader(
                    HttpHeaders.CACHE_CONTROL,
                    "public, max-age=86400"
            );

            res.getWriter().write("User-agent: *\nAllow: /\n");
            return;
        }

        if (path.startsWith("/uploads/")) {

            res.setHeader(
                    HttpHeaders.CACHE_CONTROL,
                    "private, no-store"
            );
        }

        if (BUNDLE.matcher(path).matches()) {
            res = new BundleResponse(res);
        }

        chain.doFilter(request, res);
    }

    private static final class BundleResponse
            extends HttpServletResponseWrapper {

        private BundleResponse(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void setHeader(String name, String value) {

            if (HttpHeaders.CACHE_CONTROL.equalsIgnoreCase(name)
                    && "max-age=3600".equals(value)
                    && (getStatus() == SC_OK
                    || getStatus() == SC_NOT_MODIFIED)) {

                super.setHeader(
                        name,
                        "public, max-age=31536000, immutable"
                );

            } else {
                super.setHeader(name, value);
            }
        }
    }
}