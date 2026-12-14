package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25050springbootsopanchat.domain.entity.Role;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.AuthUseCase;

import java.util.List;
import java.util.Locale;

@Route(value = "admin/users", layout = MainLayout.class)
@PageTitle("Admin: Daftar Pengguna - SopanChat IT Del")
public class AdminUsersView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession authSession;
    private final AuthUseCase authUseCase;
    private final Grid<User> grid = new Grid<>(User.class, false);
    private final TextField searchField = new TextField();

    public AdminUsersView(AuthSession authSession, AuthUseCase authUseCase) {
        this.authSession = authSession;
        this.authUseCase = authUseCase;

        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("sc-page-enter");
        getElement().setAttribute("role", "main");
        getStyle().set("max-width", "1200px").set(UiHelper.CSS_MARGIN, "0 auto");

        configureGrid();
    }

    private void configureGrid() {
        grid.setWidthFull();
        grid.setAllRowsVisible(true);
        grid.addColumn(User::getUsername).setHeader("NIM / Username").setAutoWidth(true);
        grid.addColumn(User::getFullName).setHeader("Nama Lengkap").setFlexGrow(1);
        grid.addComponentColumn(u -> {
            boolean isAdmin = u.getRole() == Role.ADMIN;
            return UiHelper.createPill(u.getRole().name(),
                    isAdmin ? "#fce7f3" : "#e0f2fe",
                    isAdmin ? "#be185d" : "#0369a1");
        }).setHeader("Peran").setAutoWidth(true);
        grid.addComponentColumn(u -> UiHelper.createPill(
                u.getTipeMahasiswa().getLabel(), "#dcfce7", "#166534"))
                .setHeader("Kategori").setAutoWidth(true);
        grid.addColumn(u -> u.getProdi() + " / " + u.getKelas()).setHeader("Prodi & Kelas").setAutoWidth(true);
        grid.addColumn(u -> u.getNamaAsrama() + " (" + u.getNomorKamar() + ")").setHeader("Asrama").setAutoWidth(true);
        grid.addColumn(User::getNamaKontakAsrama).setHeader("Kontak Asrama").setAutoWidth(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!authSession.isLoggedIn()) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (!authSession.isAdmin()) {
            event.forwardTo(DashboardView.class);
            return;
        }
        renderPage();
    }

    private void renderPage() {
        removeAll();
        List<User> allUsers = authUseCase.listAllUsers();

        H2 title = new H2("Manajemen Pengguna Terdaftar");
        title.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Paragraph sub = new Paragraph("Daftar seluruh akun mahasiswa dan administrator SopanChat IT Del.");
        sub.getStyle().set(UiHelper.CSS_MARGIN, "4px 0 0 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED).set(UiHelper.CSS_FONT_SIZE, "0.88rem");
        VerticalLayout titleBox = new VerticalLayout(title, sub);
        titleBox.setPadding(false);
        titleBox.setSpacing(false);

        Span badge = UiHelper.createPill(allUsers.size() + " Pengguna", "#fce7f3", "#be185d");
        HorizontalLayout header = new HorizontalLayout(titleBox, badge);
        header.setWidthFull();
        header.expand(titleBox);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        searchField.setPlaceholder("Cari NIM, nama, prodi, atau asrama...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setWidthFull();
        searchField.setValueChangeMode(ValueChangeMode.EAGER);
        searchField.addValueChangeListener(e -> applyFilter(allUsers));

        VerticalLayout card = UiHelper.createCard();
        card.add(searchField, grid);
        applyFilter(allUsers);

        add(header, card);
    }

    private void applyFilter(List<User> allUsers) {
        String q = searchField.getValue() == null ? "" : searchField.getValue().trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            grid.setItems(allUsers);
            return;
        }
        grid.setItems(allUsers.stream()
                .filter(u -> contains(u.getUsername(), q)
                        || contains(u.getFullName(), q)
                        || contains(u.getProdi(), q)
                        || contains(u.getNamaAsrama(), q))
                .toList());
    }

    private static boolean contains(String field, String q) {
        return field != null && field.toLowerCase(Locale.ROOT).contains(q);
    }
}