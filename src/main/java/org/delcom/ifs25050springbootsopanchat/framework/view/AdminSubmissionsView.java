package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25050springbootsopanchat.adapter.presenter.PengajuanPresenter;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.PengajuanIzinUseCase;

@Route(value = "user-movements", layout = MainLayout.class)
@PageTitle("Admin: Monitoring Pengajuan | SopanChat IT Del")
public class AdminSubmissionsView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession authSession;
    private final PengajuanIzinUseCase pengajuanUseCase;
    private final Grid<PengajuanIzin> grid = new Grid<>(PengajuanIzin.class, false);

    public AdminSubmissionsView(AuthSession authSession, PengajuanIzinUseCase pengajuanUseCase) {
        this.authSession = authSession;
        this.pengajuanUseCase = pengajuanUseCase;
        setSizeFull();
        getElement().setAttribute("role", "main");

        grid.addColumn(PengajuanIzin::getUserId).setHeader("User ID");
        grid.addColumn(i -> i.getJenisIzin().getLabel()).setHeader("Jenis Izin");
        grid.addColumn(PengajuanIzin::getKeperluan).setHeader("Keperluan");
        grid.addColumn(PengajuanPresenter::formatJadwal).setHeader("Jadwal");
        grid.addColumn(i -> i.getStatus().name()).setHeader("Status");
        grid.setSizeFull();
        add(new H2("Monitoring Pengajuan Izin Seluruh Mahasiswa (Read-Only)"), grid);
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
        grid.setItems(pengajuanUseCase.listAllNewestFirst());
    }
}
