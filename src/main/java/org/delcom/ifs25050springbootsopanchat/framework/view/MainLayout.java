package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;

public class MainLayout extends AppLayout {
    private final AuthSession authSession;

    public MainLayout(AuthSession authSession) {
        this.authSession = authSession;
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("SopanChat IT Del");
        logo.getStyle().set("font-size", "1.15rem").set("margin", "0");

        String userLabel = authSession.getCurrentUser()
                .map(u -> u.getFullName() + " (" + u.getRole().name() + ")")
                .orElse("");
        Span badge = new Span(userLabel);
        badge.getStyle().set("font-size", "0.9rem").set("color", "#334155");

        Button logoutBtn = new Button("Keluar", e -> {
            authSession.logout();
            UI.getCurrent().navigate(LoginView.class);
        });
        logoutBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), logo, badge, logoutBtn);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(logo);
        header.setWidthFull();
        header.getStyle().set("padding", "0 16px");
        addToNavbar(header);
    }

    private void createDrawer() {
        VerticalLayout nav = new VerticalLayout();
        nav.setPadding(true);
        nav.setSpacing(true);
        nav.add(new RouterLink("Dashboard Perizinan", DashboardView.class));
        nav.add(new RouterLink("Profil & Kontak Asrama", ProfileView.class));
        if (authSession.isAdmin()) {
            nav.add(new RouterLink("Admin: Daftar Pengguna", AdminUsersView.class));
            nav.add(new RouterLink("Admin: Riwayat Pengajuan", AdminSubmissionsView.class));
        }
        addToDrawer(nav);
    }
}
