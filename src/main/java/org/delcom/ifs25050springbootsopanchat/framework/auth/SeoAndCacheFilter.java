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

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SeoAndCacheFilter implements Filter {

    private static final String IMMUTABLE_CACHE_CONTROL =
            "public, max-age=31536000, immutable";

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

        if (isImmutableAsset(path)) {
            res = new ImmutableAssetResponse(res);
        }

        if (path.startsWith("/uploads/")) {

            res.setHeader(
                    HttpHeaders.CACHE_CONTROL,
                    "private, no-store"
            );
        }

        chain.doFilter(request, res);
    }

    private static boolean isImmutableAsset(String path) {
        return path.startsWith("/aura/fonts/")
                || path.startsWith("/VAADIN/build/");
    }

    private static final class ImmutableAssetResponse
            extends HttpServletResponseWrapper {

        private static final String NO_STORE = "no-store";

        private ImmutableAssetResponse(HttpServletResponse response) {
            super(response);
            setImmutableCacheControl();
        }

        @Override
        public void setHeader(String name, String value) {

            if (HttpHeaders.CACHE_CONTROL.equalsIgnoreCase(name)) {
                setImmutableCacheControl();
            } else {
                super.setHeader(name, value);
            }
        }

        @Override
        public void addHeader(String name, String value) {
            if (HttpHeaders.CACHE_CONTROL.equalsIgnoreCase(name)) {
                setImmutableCacheControl();
            } else {
                super.addHeader(name, value);
            }
        }

        @Override
        public void setStatus(int status) {
            super.setStatus(status);
            setImmutableCacheControl();
        }

        @Override
        public void sendError(int status) throws IOException {
            super.setHeader(HttpHeaders.CACHE_CONTROL, NO_STORE);
            super.sendError(status);
        }

        @Override
        public void sendError(int status, String message) throws IOException {
            super.setHeader(HttpHeaders.CACHE_CONTROL, NO_STORE);
            super.sendError(status, message);
        }

        @Override
        public void sendRedirect(String location) throws IOException {
            super.setHeader(HttpHeaders.CACHE_CONTROL, NO_STORE);
            super.sendRedirect(location);
        }

        @Override
        public void reset() {
            super.reset();
            setImmutableCacheControl();
        }

        private void setImmutableCacheControl() {
            super.setHeader(
                    HttpHeaders.CACHE_CONTROL,
                    isCacheableStatus(getStatus())
                            ? IMMUTABLE_CACHE_CONTROL
                            : NO_STORE
            );
        }

        private static boolean isCacheableStatus(int status) {
            return status >= HttpServletResponse.SC_OK
                    && status < HttpServletResponse.SC_MULTIPLE_CHOICES
                    || status == HttpServletResponse.SC_NOT_MODIFIED;
        }
    }
}