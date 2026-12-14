package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25050springbootsopanchat.domain.entity.Role;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.AuthUseCase;

import java.util.List;

@Route(value = "admin/users", layout = MainLayout.class)
@PageTitle("Admin: Daftar Pengguna - SopanChat IT Del")
public class AdminUsersView extends AbstractAdminView {
private final AuthUseCase authUseCase;
private final Grid<User> grid = new Grid<>(User.class, false);

public AdminUsersView(AuthSession authSession, AuthUseCase authUseCase) {
    super(authSession, "1200px");
    this.authUseCase = authUseCase;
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
protected void renderPage() {
    removeAll();
    List<User> allUsers = authUseCase.listAllUsers();

    configureSearchField("Cari NIM, nama, prodi, atau asrama...", () -> applyFilter(allUsers));
    searchField.setWidthFull();

    VerticalLayout card = UiHelper.createCard();
    card.add(searchField, grid);
    applyFilter(allUsers);

    add(buildAdminHeader("Manajemen Pengguna Terdaftar",
            "Daftar seluruh akun mahasiswa dan administrator SopanChat IT Del.",
            allUsers.size() + " Pengguna"), card);
}

private void applyFilter(List<User> allUsers) {
    String q = currentQuery();
    if (q.isEmpty()) {
        grid.setItems(allUsers);
        return;
    }
    grid.setItems(allUsers.stream()
            .filter(u -> matchesQuery(u.getUsername(), q)
                    || matchesQuery(u.getFullName(), q)
                    || matchesQuery(u.getProdi(), q)
                    || matchesQuery(u.getNamaAsrama(), q))
            .toList());
}
}