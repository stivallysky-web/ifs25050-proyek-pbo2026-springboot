package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25050springbootsopanchat.adapter.presenter.PengajuanPresenter;
import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.StatusIzin;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.PengajuanIzinUseCase;

import java.util.List;

@Route(value = "admin/submissions", layout = MainLayout.class)
@PageTitle("Admin: Semua Pengajuan - SopanChat IT Del")
public class AdminSubmissionsView extends AbstractAdminView {
private final PengajuanIzinUseCase pengajuanUseCase;
private final Grid<PengajuanIzin> grid = new Grid<>(PengajuanIzin.class, false);
private final ComboBox<JenisIzin> filterJenis = new ComboBox<>();

public AdminSubmissionsView(AuthSession authSession, PengajuanIzinUseCase pengajuanUseCase) {
    super(authSession, "1240px");
    this.pengajuanUseCase = pengajuanUseCase;
    configureGrid();
}

private void configureGrid() {
    grid.setWidthFull();
    grid.setAllRowsVisible(true);
    grid.addColumn(PengajuanIzin::getId).setHeader("ID").setAutoWidth(true);
    grid.addColumn(PengajuanIzin::getUserId).setHeader("User ID").setAutoWidth(true);
    grid.addComponentColumn(i -> UiHelper.createPill(i.getJenisIzin().getLabel(), "#e0f2fe", "#0369a1"))
            .setHeader("Jenis Izin").setAutoWidth(true);
    grid.addColumn(PengajuanIzin::getKeperluan).setHeader("Keperluan").setFlexGrow(1);
    grid.addColumn(PengajuanPresenter::formatJadwal).setHeader("Jadwal").setAutoWidth(true);
    grid.addComponentColumn(i -> {
        StatusIzin st = i.getStatus();
        String bg = "#f1f5f9";
        String fg = "#475569";
        if (st == StatusIzin.DISETUJUI) {
            bg = "#dcfce7";
            fg = "#166534";
        } else if (st == StatusIzin.DIAJUKAN) {
            bg = "#fef3c7";
            fg = "#b45309";
        }
        return UiHelper.createPill(st.name(), bg, fg);
    }).setHeader("Status").setAutoWidth(true);
    grid.addComponentColumn(i -> {
        if (i.getProofPath() == null || i.getProofPath().isBlank()) {
            return new Span("-");
        }
        Button btn = new Button("Lihat Bukti", VaadinIcon.EYE.create(),
                e -> new ImagePreviewDialog(i.getProofPath(), "Lampiran Pengajuan #" + i.getId()).open());
        btn.addThemeVariants(ButtonVariant.LUMO_SMALL);
        return btn;
    }).setHeader("Lampiran").setAutoWidth(true);
}

@Override
protected void renderPage() {
    removeAll();
    List<PengajuanIzin> all = pengajuanUseCase.listAllNewestFirst();

    configureSearchField("Cari keperluan atau detail lokasi...", () -> applyFilter(all));

    filterJenis.setPlaceholder("Semua Jenis Izin");
    filterJenis.setItems(JenisIzin.values());
    filterJenis.setItemLabelGenerator(JenisIzin::getLabel);
    filterJenis.setClearButtonVisible(true);
    filterJenis.addValueChangeListener(e -> applyFilter(all));

    HorizontalLayout filterBar = new HorizontalLayout(searchField, filterJenis);
    filterBar.setWidthFull();
    filterBar.expand(searchField);
    filterBar.getStyle().set(UiHelper.CSS_FLEX_WRAP, "wrap");

    VerticalLayout card = UiHelper.createCard();
    card.add(filterBar, grid);
    applyFilter(all);

    add(buildAdminHeader("Riwayat Seluruh Pengajuan Izin",
            "Pantau semua pengajuan perizinan mahasiswa beserta lampiran bukti dari seluruh akun.",
            all.size() + " Pengajuan"), card);
}

private void applyFilter(List<PengajuanIzin> all) {
    String q = currentQuery();
    JenisIzin selected = filterJenis.getValue();
    grid.setItems(all.stream()
            .filter(i -> selected == null || i.getJenisIzin() == selected)
            .filter(i -> q.isEmpty()
                    || matchesQuery(i.getKeperluan(), q)
                    || matchesQuery(i.getDetailSpesifik(), q))
            .toList());
}
}