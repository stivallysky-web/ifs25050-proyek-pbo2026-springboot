package org.delcom.ifs25050springbootsopanchat.framework.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SeoAndCacheFilterTest {

    private final SeoAndCacheFilter filter = new SeoAndCacheFilter();

    @Test
    void cachesFontAndVaadinBuildAssetsForOneYear() throws Exception {
        assertImmutableCacheControl("/aura/fonts/InstrumentSans/InstrumentSans.woff2");
        assertImmutableCacheControl("/VAADIN/build/app-12345678.js");
    }

    @Test
    void doesNotApplyImmutableCachingToLoginOrErrorResponses() throws Exception {
        MockHttpServletResponse loginResponse = filter("/login", (request, response) -> { });
        assertNull(loginResponse.getHeader(HttpHeaders.CACHE_CONTROL));

        MockHttpServletResponse missingAssetResponse = filter(
                "/aura/fonts/missing.woff2",
                (request, response) -> ((HttpServletResponse) response)
                        .setStatus(HttpServletResponse.SC_NOT_FOUND)
        );
        assertEquals("no-store", missingAssetResponse.getHeader(HttpHeaders.CACHE_CONTROL));

        MockHttpServletResponse redirectedAssetResponse = filter(
                "/VAADIN/build/app-12345678.js",
                (request, response) -> ((HttpServletResponse) response)
                        .sendRedirect("/login")
        );
        assertEquals("no-store", redirectedAssetResponse.getHeader(HttpHeaders.CACHE_CONTROL));
    }

    private void assertImmutableCacheControl(String path) throws Exception {
        MockHttpServletResponse response = filter(path, (request, servletResponse) -> { });
        assertEquals(
                "public, max-age=31536000, immutable",
                response.getHeader(HttpHeaders.CACHE_CONTROL)
        );
    }

    private MockHttpServletResponse filter(String path, FilterChain chain)
            throws IOException, ServletException {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(path);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, chain);
        return response;
    }
}
