package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.AuthUseCase;

@Route(value = "users", layout = MainLayout.class)
@PageTitle("Admin: Pengguna | SopanChat IT Del")
public class AdminUsersView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession authSession;
    private final AuthUseCase authUseCase;
    private final Grid<User> grid = new Grid<>(User.class, false);

    public AdminUsersView(AuthSession authSession, AuthUseCase authUseCase) {
        this.authSession = authSession;
        this.authUseCase = authUseCase;
        setSizeFull();
        getElement().setAttribute("role", "main");

        grid.addColumn(User::getUsername).setHeader("Username / NIM");
        grid.addColumn(User::getFullName).setHeader("Nama Lengkap");
        grid.addColumn(u -> u.getRole().name()).setHeader("Role");
        grid.addColumn(u -> u.getTipeMahasiswa().getLabel()).setHeader("Kategori");
        grid.addColumn(User::getKontakAsramaUtama).setHeader("Kontak Asrama Utama");
        grid.setSizeFull();
        add(new H2("Daftar Pengguna & Mahasiswa (Admin)"), grid);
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
        grid.setItems(authUseCase.listAllUsers());
    }
}
