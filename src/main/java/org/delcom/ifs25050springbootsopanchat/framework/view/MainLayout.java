package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;

import java.util.LinkedHashMap;
import java.util.Map;

public class MainLayout extends AppLayout implements AfterNavigationObserver {
    private static final String SIDEBAR_BG = "#0f1e36";
    private static final String ARIA_LABEL = "aria-label";
    private final AuthSession authSession;
    private final Map<String, Button> navButtons = new LinkedHashMap<>();

    public MainLayout(AuthSession authSession) {
        this.authSession = authSession;
        setPrimarySection(Section.DRAWER);
        getElement().getStyle().set(UiHelper.CSS_BG, "#f1f5f9");
        createHeader();
        createDrawer();
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        String currentPath = event.getLocation().getPath();
        navButtons.forEach((route, btn) -> {
            btn.removeClassName("sc-nav-active");
            if (route.equals(currentPath)) {
                btn.addClassName("sc-nav-active");
            }
        });
    }

    private void createHeader() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.getElement().setAttribute(ARIA_LABEL, "Buka atau tutup navigasi");

        Span topLabel = new Span("SOPANCHAT IT DEL");
        topLabel.getStyle()
                .set(UiHelper.CSS_FONT_SIZE, "0.72rem")
                .set(UiHelper.CSS_FONT_WEIGHT, "700")
                .set(UiHelper.CSS_COLOR, UiHelper.COLOR_PRIMARY)
                .set("letter-spacing", "0.05em");
        Span subLabel = new Span("Asisten Perizinan CIS Institut Teknologi Del");
        subLabel.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.82rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);
        VerticalLayout titleBox = new VerticalLayout(topLabel, subLabel);
        titleBox.setPadding(false);
        titleBox.setSpacing(false);

        Span dot = new Span();
        dot.addClassName("sc-pulse-dot");
        Span aiText = new Span("AI Aktif");
        HorizontalLayout aiPill = new HorizontalLayout(dot, aiText);
        aiPill.setSpacing(false);
        aiPill.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        aiPill.getStyle()
                .set(UiHelper.CSS_BG, "#dcfce7")
                .set(UiHelper.CSS_COLOR, "#166534")
                .set(UiHelper.CSS_PADDING, "4px 12px")
                .set(UiHelper.CSS_RADIUS, "999px")
                .set(UiHelper.CSS_FONT_SIZE, "0.78rem")
                .set(UiHelper.CSS_FONT_WEIGHT, "600");

        User current = authSession.getCurrentUser().orElse(null);
        String name = current != null ? current.getFullName() : "Tamu";
        Div avatar = UiHelper.createAvatarCircle(UiHelper.initialOf(current), "28px", UiHelper.COLOR_PRIMARY, UiHelper.COLOR_WHITE);
        Span userName = new Span(name);
        userName.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.85rem").set(UiHelper.CSS_FONT_WEIGHT, "600").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        RouterLink userChip = new RouterLink();
        userChip.setRoute(ProfileView.class);
        userChip.add(avatar, userName);
        userChip.getElement().setAttribute(ARIA_LABEL, "Profil " + name);
        userChip.getStyle().set("display", "flex").set("align-items", UiHelper.VAL_CENTER).set("gap", "8px");
        userName.addClassName("sc-user-name");
        subLabel.addClassName("sc-tagline");
        userChip.getStyle()
                .set(UiHelper.CSS_BG, "#f8fafc")
                .set(UiHelper.CSS_BORDER, UiHelper.COLOR_BORDER)
                .set(UiHelper.CSS_RADIUS, "999px")
                .set(UiHelper.CSS_PADDING, "4px 12px 4px 5px")
                .set(UiHelper.CSS_CURSOR, "pointer");

        HorizontalLayout header = new HorizontalLayout(toggle, titleBox, aiPill, userChip);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(titleBox);
        header.addClassName("sc-header");
        header.setWidthFull();
        header.getStyle()
                .set(UiHelper.CSS_BG, UiHelper.COLOR_WHITE)
                .set("border-bottom", UiHelper.COLOR_BORDER)
                .set(UiHelper.CSS_PADDING, "8px 20px");
        header.getElement().setAttribute("role", "banner");
        addToNavbar(header);
    }

    private void createDrawer() {
        VerticalLayout drawer = new VerticalLayout();
        drawer.setSizeFull();
        drawer.getElement().setAttribute("role", "navigation");
        drawer.getElement().setAttribute(ARIA_LABEL, "Menu utama");
        drawer.setPadding(false);
        drawer.setSpacing(false);
        drawer.getStyle().set(UiHelper.CSS_BG, SIDEBAR_BG).set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE);

        drawer.add(buildBrandHeader(), buildUserCard());

        VerticalLayout menu = new VerticalLayout();
        menu.setWidthFull();
        menu.setSpacing(false);
        menu.getStyle().set(UiHelper.CSS_PADDING, "10px 12px").set("flex", "1").set("overflow-y", "auto");

        menu.add(sectionTitle("MENU UTAMA"));
        menu.add(navButton("Dashboard", VaadinIcon.HOME, "", "#38bdf8"));

        menu.add(sectionTitle("ASRAMA & KEMAHASISWAAN"));
        menu.add(navButton("Izin Sakit & Klinik", VaadinIcon.DOCTOR, "izin/sakit", "#fb7185"));
        menu.add(navButton("Izin Bermalam (IB)", VaadinIcon.MOON, "izin/bermalam", "#a78bfa"));
        menu.add(navButton("Izin Keluar (IK)", VaadinIcon.EXIT, "izin/keluar", "#fbbf24"));
        menu.add(navButton("Izin Kolaboratif", VaadinIcon.GROUP, "izin/kolaboratif", "#2dd4bf"));
        menu.add(navButton("Izin Ruangan", VaadinIcon.BUILDING, "izin/ruangan", "#60a5fa"));

        menu.add(sectionTitle("ARSIP & AKUN"));
        menu.add(navButton("Riwayat Draf WA", VaadinIcon.CLOCK, "riwayat", "#94a3b8"));
        menu.add(navButton("Profil & Kontak Asrama", VaadinIcon.USER, "profile", "#94a3b8"));

        if (authSession.isAdmin()) {
            menu.add(sectionTitle("ADMINISTRATOR"));
            menu.add(navButton("Daftar Pengguna", VaadinIcon.USERS, "admin/users", "#f472b6"));
            menu.add(navButton("Semua Pengajuan", VaadinIcon.LIST_OL, "admin/submissions", "#f472b6"));
        }

        Div footer = new Div();
        footer.setWidthFull();
        footer.getStyle().set(UiHelper.CSS_PADDING, "14px").set("border-top", "1px solid rgba(255,255,255,0.08)");
        Button logoutBtn = new Button("Keluar", VaadinIcon.SIGN_OUT.create(), e -> {
            authSession.logout();
            UI.getCurrent().navigate(LoginView.class);
        });
        logoutBtn.setWidthFull();
        logoutBtn.addClassName("sc-btn-action");
        logoutBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        logoutBtn.getStyle().set(UiHelper.CSS_BG, "#e11d48").set(UiHelper.CSS_RADIUS, "8px");
        footer.add(logoutBtn);

        drawer.add(menu, footer);
        addToDrawer(drawer);
    }

    private HorizontalLayout buildBrandHeader() {
        Div badge = new Div(new Span("SC"));
        badge.getStyle()
                .set("width", "38px").set("height", "38px")
                .set(UiHelper.CSS_RADIUS, "10px")
                .set(UiHelper.CSS_BG, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_COLOR, "#0b4f78")
                .set(UiHelper.CSS_FONT_WEIGHT, "800")
                .set(UiHelper.CSS_DISPLAY, "flex")
                .set("align-items", "center").set("justify-content", "center");

        Span title = new Span("SopanChat");
        title.getStyle().set(UiHelper.CSS_FONT_WEIGHT, "700").set(UiHelper.CSS_FONT_SIZE, "1.05rem");
        Span sub = new Span("Asisten Izin CIS IT Del");
        sub.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.75rem").set(UiHelper.CSS_COLOR, "#e0f2fe");
        VerticalLayout texts = new VerticalLayout(title, sub);
        texts.setPadding(false);
        texts.setSpacing(false);

        HorizontalLayout header = new HorizontalLayout(badge, texts);
        header.setWidthFull();
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.getStyle()
                .set(UiHelper.CSS_BG, "#0b4f78")
                .set(UiHelper.CSS_PADDING, "16px");
        return header;
    }

    private VerticalLayout buildUserCard() {
        User user = authSession.getCurrentUser().orElse(null);
        String name = user != null ? user.getFullName() : "Mahasiswa";
        String nim = user != null ? user.getUsername() : "-";
        String badgeText = user != null ? user.getTipeMahasiswa().getLabel().toUpperCase() : "MAHASISWA";

        Div avatar = UiHelper.createAvatarCircle(UiHelper.initialOf(user), "34px", "#1e3a5f", "#7dd3fc");
        Span nameSpan = new Span(name);
        nameSpan.getStyle().set(UiHelper.CSS_FONT_WEIGHT, "600").set(UiHelper.CSS_FONT_SIZE, "0.86rem");
        Span nimSpan = new Span(nim);
        nimSpan.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.75rem").set(UiHelper.CSS_COLOR, "#38bdf8");
        VerticalLayout info = new VerticalLayout(nameSpan, nimSpan);
        info.setPadding(false);
        info.setSpacing(false);

        HorizontalLayout top = new HorizontalLayout(avatar, info);
        top.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        Span badge = UiHelper.createPill(badgeText, "rgba(16,185,129,0.18)", "#34d399");
        badge.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.66rem");

        VerticalLayout card = new VerticalLayout(top, badge);
        card.setWidthFull();
        card.setSpacing(true);
        card.getStyle()
                .set(UiHelper.CSS_PADDING, "14px 16px")
                .set("border-bottom", "1px solid rgba(255,255,255,0.08)");
        return card;
    }

    private Span sectionTitle(String text) {
        Span s = new Span(text);
        s.getStyle()
                .set(UiHelper.CSS_FONT_SIZE, "0.68rem")
                .set(UiHelper.CSS_FONT_WEIGHT, "700")
                .set(UiHelper.CSS_COLOR, "#a5b4c8")
                .set("letter-spacing", "0.06em")
                .set("margin", "14px 8px 6px 8px");
        return s;
    }

    private Button navButton(String label, VaadinIcon vaadinIcon, String route, String iconColor) {
        Icon icon = vaadinIcon.create();
        icon.setSize("16px");
        icon.setColor(iconColor);
        Button btn = new Button(label, icon, e -> UI.getCurrent().navigate(route));
        btn.setWidthFull();
        btn.addClassName("sc-nav-btn");
        btn.getStyle()
                .set("justify-content", "flex-start")
                .set(UiHelper.CSS_BG, "transparent")
                .set(UiHelper.CSS_COLOR, "#e2e8f0")
                .set(UiHelper.CSS_RADIUS, "8px")
                .set(UiHelper.CSS_FONT_SIZE, "0.86rem")
                .set(UiHelper.CSS_CURSOR, "pointer")
                .set("margin-bottom", "3px");
        navButtons.put(route, btn);
        return btn;
    }
}