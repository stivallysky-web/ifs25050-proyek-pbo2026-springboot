package org.delcom.ifs25050springbootsopanchat.framework.auth;

import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;
import org.delcom.ifs25050springbootsopanchat.domain.entity.Role;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.usecase.AuthUseCase;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuthSession {
    public static final String USER_ID_KEY = "SOPANCHAT_USER_ID";
    public static final String LOGGED_OUT_KEY = "SOPANCHAT_LOGGED_OUT";
    private static final String COOKIE_NAME = "SOPANCHAT_UID";

    private final AuthUseCase authUseCase;

    public AuthSession(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    public void login(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(USER_ID_KEY, user.getId());
            session.setAttribute(LOGGED_OUT_KEY, Boolean.FALSE);
        }
        VaadinResponse response = VaadinService.getCurrentResponse();
        if (response != null) {
            Cookie cookie = new Cookie(COOKIE_NAME, String.valueOf(user.getId()));
            cookie.setPath("/");
            cookie.setHttpOnly(true);
            cookie.setMaxAge(60 * 60 * 24 * 7);
            response.addCookie(cookie);
        }
    }

    public void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(USER_ID_KEY, null);
            session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        }
        VaadinResponse response = VaadinService.getCurrentResponse();
        if (response != null) {
            Cookie cookie = new Cookie(COOKIE_NAME, "");
            cookie.setPath("/");
            cookie.setHttpOnly(true);
            cookie.setMaxAge(0);
            response.addCookie(cookie);
        }
    }

    public Optional<User> getCurrentUser() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) {
            return Optional.empty();
        }
        if (Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY))) {
            return Optional.empty();
        }
        Object attr = session.getAttribute(USER_ID_KEY);
        Integer userId = (attr instanceof Integer id) ? id : readUserIdFromCookie();
        if (userId == null) {
            return Optional.empty();
        }
        try {
            User user = authUseCase.findByIdOrThrow(userId);
            session.setAttribute(USER_ID_KEY, user.getId());
            return Optional.of(user);
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    public boolean isLoggedIn() {
        return getCurrentUser().isPresent();
    }

    public boolean isAdmin() {
        return getCurrentUser().map(u -> u.getRole() == Role.ADMIN).orElse(false);
    }

    private Integer readUserIdFromCookie() {
        VaadinRequest request = VaadinService.getCurrentRequest();
        if (request == null || request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (COOKIE_NAME.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                try {
                    return Integer.parseInt(cookie.getValue());
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
        }
        return null;
    }
}
