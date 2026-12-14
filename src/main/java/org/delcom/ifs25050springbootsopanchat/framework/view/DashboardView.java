package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25050springbootsopanchat.adapter.presenter.PengajuanPresenter;
import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.PengajuanIzinUseCase;

import java.util.List;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Dashboard - SopanChat IT Del")
public class DashboardView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession authSession;
    private final PengajuanIzinUseCase pengajuanUseCase;

    public DashboardView(AuthSession authSession, PengajuanIzinUseCase pengajuanUseCase) {
        this.authSession = authSession;
        this.pengajuanUseCase = pengajuanUseCase;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        getElement().setAttribute("role", "main");
        getStyle().set("max-width", "1240px").set(UiHelper.CSS_MARGIN, "0 auto");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!authSession.isLoggedIn()) {
            event.forwardTo(LoginView.class);
            return;
        }
        renderDashboard(authSession.getCurrentUser().orElseThrow());
    }

    private void renderDashboard(User user) {
        removeAll();
        List<PengajuanIzin> all = pengajuanUseCase.listByUser(user.getId(), "", null, true);

        long cSakit = countBy(all, JenisIzin.SAKIT);
        long cKeluar = countBy(all, JenisIzin.KELUAR);
        long cBermalam = countBy(all, JenisIzin.BERMALAM);
        long cKolab = countBy(all, JenisIzin.KOLABORATIF);
        long cRuangan = countBy(all, JenisIzin.RUANGAN);

        add(buildHeroBanner(user),
                buildStatRow(all.size(), cSakit, cKeluar, cBermalam, cKolab, cRuangan),
                buildCategorySection(cSakit, cKeluar, cBermalam, cKolab, cRuangan),
                buildRecentSection(all));
    }

    private HorizontalLayout buildHeroBanner(User user) {
        Span greet = new Span("SELAMAT DATANG");
        greet.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.75rem").set("letter-spacing", "0.08em").set(UiHelper.CSS_OPACITY, "0.85");

        H1 name = new H1(user.getFullName());
        name.getStyle().set(UiHelper.CSS_MARGIN, "4px 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE).set(UiHelper.CSS_FONT_SIZE, "1.75rem");

        Paragraph sub = new Paragraph("Jalur " + user.getTipeMahasiswa().getLabel()
                + " aktif - pesan keasramaan langsung diarahkan ke " + UiHelper.describeAsramaRoute(user) + ".");
        sub.getStyle().set(UiHelper.CSS_MARGIN, "0 0 14px 0").set(UiHelper.CSS_OPACITY, "0.92").set(UiHelper.CSS_FONT_SIZE, "0.9rem");

        Button createBtn = new Button("+ Buat izin baru", e -> UI.getCurrent().navigate("izin/keluar"));
        createBtn.addClassName("sc-btn-action");
        createBtn.getStyle()
                .set(UiHelper.CSS_BG, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_COLOR, "#0b4f78")
                .set(UiHelper.CSS_FONT_WEIGHT, "600")
                .set(UiHelper.CSS_RADIUS, "8px");

        Button historyBtn = new Button("Lihat riwayat", VaadinIcon.CLOCK.create(), e -> UI.getCurrent().navigate(UiHelper.ROUTE_RIWAYAT));
        historyBtn.addClassName("sc-btn-action");
        historyBtn.getStyle()
                .set(UiHelper.CSS_BG, "#0b3c5d")
                .set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_RADIUS, "8px");

        VerticalLayout left = new VerticalLayout(greet, name, sub, new HorizontalLayout(createBtn, historyBtn));
        left.setPadding(false);
        left.setSpacing(false);

        Span statusTitle = new Span("STATUS AI");
        statusTitle.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.7rem").set(UiHelper.CSS_OPACITY, "0.8");
        Span statusMain = new Span("AI Generator aktif");
        statusMain.getStyle().set(UiHelper.CSS_FONT_WEIGHT, "700").set(UiHelper.CSS_COLOR, "#6ee7b7");
        Span statusDesc = new Span("Pesan disusun otomatis, baku, dan siap kirim ke WhatsApp.");
        statusDesc.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.78rem").set(UiHelper.CSS_OPACITY, "0.85");

        VerticalLayout aiCard = new VerticalLayout(statusTitle, statusMain, statusDesc);
        aiCard.setWidth("245px");
        aiCard.setSpacing(false);
        aiCard.getStyle()
                .set(UiHelper.CSS_BG, "#0b3c5d")
                .set("backdrop-filter", "blur(8px)")
                .set(UiHelper.CSS_BORDER, "1px solid rgba(255,255,255,0.18)")
                .set(UiHelper.CSS_RADIUS, "12px")
                .set(UiHelper.CSS_PADDING, "14px 16px");

        HorizontalLayout banner = new HorizontalLayout(left, aiCard);
        banner.setWidthFull();
        left.getStyle().set("flex", "1 1 430px");
        banner.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        banner.getStyle()
                .set(UiHelper.CSS_BG, "linear-gradient(135deg, #0b3c5d 0%, #0b5971 100%)")
                .set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_RADIUS, "16px")
                .set(UiHelper.CSS_PADDING, "26px 28px")
                .set("box-shadow", "0 10px 25px rgba(11, 60, 93, 0.18)")
                .set("flex-wrap", "wrap");
        return banner;
    }

    private FlexLayout buildStatRow(long total, long sakit, long keluar, long bermalam, long kolab, long ruangan) {
        FlexLayout row = new FlexLayout(
                statCard("TOTAL ARSIP", total, VaadinIcon.ARCHIVE, "#e2e8f0", "#0f172a"),
                statCard("SAKIT", sakit, VaadinIcon.DOCTOR, UiHelper.COLOR_ROSE_BG, "#be123c"),
                statCard("IZIN KELUAR", keluar, VaadinIcon.EXIT, "#fef3c7", "#92400e"),
                statCard("BERMALAM", bermalam, VaadinIcon.MOON, "#ede9fe", "#5b21b6"),
                statCard("KOLABORATIF", kolab, VaadinIcon.GROUP, "#ccfbf1", UiHelper.COLOR_TEAL),
                statCard("RUANGAN", ruangan, VaadinIcon.BUILDING, "#dbeafe", "#1d4ed8")
        );
        row.setWidthFull();
        row.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        row.getStyle().set("gap", "12px");
        return row;
    }

    private Div statCard(String label, long count, VaadinIcon icon, String iconBg, String iconFg) {
        Span lbl = new Span(label);
        lbl.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.72rem").set(UiHelper.CSS_FONT_WEIGHT, "700").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);
        Span num = new Span(String.valueOf(count));
        num.getStyle().set(UiHelper.CSS_FONT_SIZE, "1.5rem").set(UiHelper.CSS_FONT_WEIGHT, "800").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        VerticalLayout text = new VerticalLayout(lbl, num);
        text.setPadding(false);
        text.setSpacing(false);

        HorizontalLayout inner = new HorizontalLayout(text, UiHelper.createIconBox(icon, iconBg, iconFg));
        inner.setWidthFull();
        inner.expand(text);
        inner.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        Div card = new Div(inner);
        card.addClassName("sc-card");
        card.getStyle()
                .set("flex", "1 1 160px")
                .set(UiHelper.CSS_BG, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_BORDER, UiHelper.COLOR_BORDER)
                .set(UiHelper.CSS_RADIUS, "12px")
                .set(UiHelper.CSS_PADDING, "14px 16px");
        return card;
    }

    private VerticalLayout buildCategorySection(long sakit, long keluar, long bermalam, long kolab, long ruangan) {
        H2 title = new H2("PILIH JENIS PERIZINAN CIS IT DEL");
        title.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.82rem").set(UiHelper.CSS_FONT_WEIGHT, "700").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Span sub = new Span("Klik salah satu kartu kategori di bawah untuk membuka formulir interaktif dan menyusun draf WhatsApp.");
        sub.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.84rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);

        FlexLayout grid = new FlexLayout(
                categoryCard("Izin Sakit & Klinik Del", "Laporan sakit awal atau unggah Surat Keterangan Sakit Klinik Del.",
                        sakit, VaadinIcon.DOCTOR, UiHelper.COLOR_ROSE_BG, "#be123c", "izin/sakit"),
                categoryCard("Izin Keluar (IK)", "Konfirmasi pengajuan IK CIS ke Asrama, Dosen Wali, dan Dosen Mata Kuliah terdampak.",
                        keluar, VaadinIcon.EXIT, "#fef3c7", "#92400e", "izin/keluar"),
                categoryCard("Izin Bermalam (IB)", "Konfirmasi IB lengkap dengan tempat tujuan dan jadwal berangkat-kembali.",
                        bermalam, VaadinIcon.MOON, "#ede9fe", "#5b21b6", "izin/bermalam"),
                categoryCard("Izin Kolaboratif", "Permohonan resmi kegiatan kolaboratif kelas/panitia kepada BAAK IT Del.",
                        kolab, VaadinIcon.GROUP, "#ccfbf1", UiHelper.COLOR_TEAL, "izin/kolaboratif"),
                categoryCard("Izin Ruangan", "Permohonan peminjaman ruangan kampus ditujukan kepada BAAK IT Del.",
                        ruangan, VaadinIcon.BUILDING, "#dbeafe", "#1d4ed8", "izin/ruangan"),
                buildTipsCard()
        );
        grid.setWidthFull();
        grid.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        grid.getStyle().set("gap", "14px").set("margin-top", "8px");

        VerticalLayout wrapper = new VerticalLayout(title, sub, grid);
        wrapper.setPadding(false);
        wrapper.setSpacing(false);
        wrapper.setWidthFull();
        return wrapper;
    }

    private VerticalLayout categoryCard(String title, String desc, long count,
                                        VaadinIcon icon, String iconBg, String iconFg, String route) {
        Span pill = UiHelper.createPill(count + " arsip", iconBg, iconFg);
        HorizontalLayout top = new HorizontalLayout(UiHelper.createIconBox(icon, iconBg, iconFg), pill);
        top.setWidthFull();
        top.setJustifyContentMode(JustifyContentMode.BETWEEN);
        top.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        H3 heading = new H3(title);
        heading.getStyle().set(UiHelper.CSS_MARGIN, "8px 0 4px 0").set(UiHelper.CSS_FONT_SIZE, "1rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Paragraph p = new Paragraph(desc);
        p.getStyle().set(UiHelper.CSS_MARGIN, "0 0 10px 0").set(UiHelper.CSS_FONT_SIZE, "0.84rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);

        Button linkBtn = new Button("Buat pesan ->", e -> UI.getCurrent().navigate(route));
        linkBtn.setAriaLabel("Buat pesan " + title);
        linkBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        linkBtn.getStyle().set(UiHelper.CSS_COLOR, iconFg).set(UiHelper.CSS_FONT_WEIGHT, "600");

        VerticalLayout card = UiHelper.createCard();
        card.setWidth(null);
        card.addClassName("sc-interactive-card");
        card.getStyle().set("flex", "1 1 320px").set(UiHelper.CSS_CURSOR, "pointer");
        card.add(top, heading, p, linkBtn);
        card.addClickListener(e -> UI.getCurrent().navigate(route));
        return card;
    }

    private VerticalLayout buildTipsCard() {
        VerticalLayout card = new VerticalLayout();
        card.setSpacing(false);
        card.addClassName("sc-card");
        card.getStyle()
                .set("flex", "1 1 320px")
                .set(UiHelper.CSS_BG, "linear-gradient(145deg, #0f172a, #1e293b)")
                .set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_RADIUS, "14px")
                .set(UiHelper.CSS_PADDING, "22px");

        H3 heading = new H3("Tips pesan sopan");
        heading.getStyle().set(UiHelper.CSS_MARGIN, "0 0 10px 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE).set(UiHelper.CSS_FONT_SIZE, "1rem");
        card.add(heading,
                tipLine("Sebutkan identitas dan tujuan dengan jelas."),
                tipLine("Gunakan waktu dan tempat yang spesifik."),
                tipLine("Periksa ulang draf sebelum dikirim ke WhatsApp."));
        return card;
    }

    private Paragraph tipLine(String text) {
        Paragraph p = new Paragraph("v  " + text);
        p.getStyle().set(UiHelper.CSS_MARGIN, "6px 0 0 0").set(UiHelper.CSS_FONT_SIZE, "0.85rem").set(UiHelper.CSS_COLOR, "#cbd5e1");
        return p;
    }

    private VerticalLayout buildRecentSection(List<PengajuanIzin> all) {
        H2 heading = new H2("Aktivitas Terbaru");
        heading.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Button seeAll = new Button("Lihat semua ->", e -> UI.getCurrent().navigate(UiHelper.ROUTE_RIWAYAT));
        seeAll.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);

        HorizontalLayout header = new HorizontalLayout(heading, seeAll);
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        VerticalLayout list = UiHelper.createCard();
        if (all.isEmpty()) {
            list.add(new Paragraph("Belum ada aktivitas perizinan. Pilih salah satu kategori di atas untuk mulai."));
        } else {
            all.stream().limit(4).forEach(item -> {
                Span badge = UiHelper.createPill(item.getJenisIzin().getLabel(), "#e0f2fe", "#0369a1");
                Span keperluan = new Span(item.getKeperluan());
                keperluan.getStyle().set(UiHelper.CSS_FONT_WEIGHT, "600").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
                Span jadwal = new Span(PengajuanPresenter.formatJadwal(item));
                jadwal.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.8rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);

                HorizontalLayout row = new HorizontalLayout(badge, keperluan, jadwal);
                row.setWidthFull();
                row.expand(keperluan);
                row.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
                row.getStyle()
                        .set(UiHelper.CSS_PADDING, "8px 6px")
                        .set("border-bottom", "1px solid #f1f5f9")
                        .set(UiHelper.CSS_CURSOR, "pointer");
                row.addClickListener(e -> UI.getCurrent().navigate(UiHelper.ROUTE_RIWAYAT));
                list.add(row);
            });
        }

        VerticalLayout wrapper = new VerticalLayout(header, list);
        wrapper.setPadding(false);
        wrapper.setWidthFull();
        return wrapper;
    }

    private static long countBy(List<PengajuanIzin> items, JenisIzin jenis) {
        return items.stream().filter(i -> i.getJenisIzin() == jenis).count();
    }
}