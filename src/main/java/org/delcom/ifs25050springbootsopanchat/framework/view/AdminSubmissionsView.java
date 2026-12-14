package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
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
import org.delcom.ifs25050springbootsopanchat.adapter.presenter.PengajuanPresenter;
import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.StatusIzin;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.PengajuanIzinUseCase;

import java.util.List;
import java.util.Locale;

@Route(value = "admin/submissions", layout = MainLayout.class)
@PageTitle("Admin: Semua Pengajuan - SopanChat IT Del")
public class AdminSubmissionsView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession authSession;
    private final PengajuanIzinUseCase pengajuanUseCase;
    private final Grid<PengajuanIzin> grid = new Grid<>(PengajuanIzin.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<JenisIzin> filterJenis = new ComboBox<>();

    public AdminSubmissionsView(AuthSession authSession, PengajuanIzinUseCase pengajuanUseCase) {
        this.authSession = authSession;
        this.pengajuanUseCase = pengajuanUseCase;

        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("sc-page-enter");
        getElement().setAttribute("role", "main");
        getStyle().set("max-width", "1240px").set(UiHelper.CSS_MARGIN, "0 auto");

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
        List<PengajuanIzin> all = pengajuanUseCase.listAllNewestFirst();

        H2 title = new H2("Riwayat Seluruh Pengajuan Izin");
        title.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Paragraph sub = new Paragraph("Pantau semua pengajuan perizinan mahasiswa beserta lampiran bukti dari seluruh akun.");
        sub.getStyle().set(UiHelper.CSS_MARGIN, "4px 0 0 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED).set(UiHelper.CSS_FONT_SIZE, "0.88rem");
        VerticalLayout titleBox = new VerticalLayout(title, sub);
        titleBox.setPadding(false);
        titleBox.setSpacing(false);

        Span badge = UiHelper.createPill(all.size() + " Pengajuan", "#fce7f3", "#be185d");
        HorizontalLayout header = new HorizontalLayout(titleBox, badge);
        header.setWidthFull();
        header.expand(titleBox);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        searchField.setPlaceholder("Cari keperluan atau detail lokasi...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.EAGER);
        searchField.addValueChangeListener(e -> applyFilter(all));

        filterJenis.setPlaceholder("Semua Jenis Izin");
        filterJenis.setItems(JenisIzin.values());
        filterJenis.setItemLabelGenerator(JenisIzin::getLabel);
        filterJenis.setClearButtonVisible(true);
        filterJenis.addValueChangeListener(e -> applyFilter(all));

        HorizontalLayout filterBar = new HorizontalLayout(searchField, filterJenis);
        filterBar.setWidthFull();
        filterBar.expand(searchField);
        filterBar.getStyle().set("flex-wrap", "wrap");

        VerticalLayout card = UiHelper.createCard();
        card.add(filterBar, grid);
        applyFilter(all);

        add(header, card);
    }

    private void applyFilter(List<PengajuanIzin> all) {
        String q = searchField.getValue() == null ? "" : searchField.getValue().trim().toLowerCase(Locale.ROOT);
        JenisIzin selected = filterJenis.getValue();
        grid.setItems(all.stream()
                .filter(i -> selected == null || i.getJenisIzin() == selected)
                .filter(i -> q.isEmpty()
                        || (i.getKeperluan() != null && i.getKeperluan().toLowerCase(Locale.ROOT).contains(q))
                        || (i.getDetailSpesifik() != null && i.getDetailSpesifik().toLowerCase(Locale.ROOT).contains(q)))
                .toList());
    }
}