package org.delcom.ifs25050springbootsopanchat.framework.auth;

import com.vaadin.flow.server.VaadinSession;
import org.delcom.ifs25050springbootsopanchat.domain.entity.Role;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.usecase.AuthUseCase;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuthSession {
    public static final String USER_ID_KEY = "SOPANCHAT_USER_ID";
    public static final String LOGGED_OUT_KEY = "SOPANCHAT_LOGGED_OUT";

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
    }

    public void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(USER_ID_KEY, null);
            session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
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
        Integer userId = (attr instanceof Integer id) ? id : null;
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

}
