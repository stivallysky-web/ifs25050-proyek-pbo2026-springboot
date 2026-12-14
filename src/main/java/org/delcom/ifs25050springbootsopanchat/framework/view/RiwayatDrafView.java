package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25050springbootsopanchat.adapter.presenter.PengajuanPresenter;
import org.delcom.ifs25050springbootsopanchat.domain.entity.DrafPesanWA;
import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.exception.DomainException;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.DrafPesanUseCase;
import org.delcom.ifs25050springbootsopanchat.usecase.PengajuanIzinUseCase;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "riwayat", layout = MainLayout.class)
@PageTitle("Riwayat Draf WhatsApp - SopanChat IT Del")
public class RiwayatDrafView extends VerticalLayout implements BeforeEnterObserver {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private final AuthSession authSession;
    private final PengajuanIzinUseCase pengajuanUseCase;
    private final DrafPesanUseCase drafUseCase;
    private JenisIzin activeFilter = null;

    public RiwayatDrafView(AuthSession authSession,
                           PengajuanIzinUseCase pengajuanUseCase,
                           DrafPesanUseCase drafUseCase) {
        this.authSession = authSession;
        this.pengajuanUseCase = pengajuanUseCase;
        this.drafUseCase = drafUseCase;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        getElement().setAttribute("role", "main");
        getStyle().set("max-width", "1180px").set(UiHelper.CSS_MARGIN, "0 auto");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!authSession.isLoggedIn()) {
            event.forwardTo(LoginView.class);
            return;
        }
        renderPage(authSession.getCurrentUser().orElseThrow());
    }

    private void renderPage(User user) {
        removeAll();
        List<PengajuanIzin> all = pengajuanUseCase.listByUser(user.getId(), "", null, true);

        H1 title = new H1("Riwayat Draf Pesan WhatsApp");
        title.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK).set(UiHelper.CSS_FONT_SIZE, "1.5rem");
        Paragraph sub = new Paragraph("Dikelompokkan berdasarkan kategori perizinan CIS IT Del.");
        sub.getStyle().set(UiHelper.CSS_MARGIN, "4px 0 0 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED).set(UiHelper.CSS_FONT_SIZE, "0.88rem");
        VerticalLayout titleBox = new VerticalLayout(title, sub);
        titleBox.setPadding(false);
        titleBox.setSpacing(false);

        Button newBtn = new Button("+ Buat izin baru", e -> UI.getCurrent().navigate("izin/keluar"));
        newBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newBtn.getStyle().set(UiHelper.CSS_BG, UiHelper.COLOR_PRIMARY);

        HorizontalLayout header = new HorizontalLayout(titleBox, newBtn);
        header.setWidthFull();
        header.expand(titleBox);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        add(header, buildFilterBar(user, all));

        List<PengajuanIzin> filtered = activeFilter == null
                ? all
                : all.stream().filter(i -> i.getJenisIzin() == activeFilter).toList();

        if (filtered.isEmpty()) {
            VerticalLayout empty = UiHelper.createCard();
            empty.add(new Paragraph("Belum ada riwayat pengajuan pada kategori ini."));
            add(empty);
            return;
        }
        for (PengajuanIzin izin : filtered) {
            add(buildPengajuanCard(user, izin));
        }
    }

    private FlexLayout buildFilterBar(User user, List<PengajuanIzin> all) {
        FlexLayout bar = new FlexLayout();
        bar.setWidthFull();
        bar.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        bar.getStyle().set("gap", "8px");

        bar.add(filterPill("Semua Kategori (" + all.size() + ")", null, user));
        for (JenisIzin jenis : JenisIzin.values()) {
            long count = all.stream().filter(i -> i.getJenisIzin() == jenis).count();
            bar.add(filterPill(jenis.getLabel() + " (" + count + ")", jenis, user));
        }
        return bar;
    }

    private Button filterPill(String label, JenisIzin filter, User user) {
        boolean selected = (activeFilter == filter);
        Button btn = new Button(label, e -> {
            activeFilter = filter;
            renderPage(user);
        });
        btn.getStyle()
                .set(UiHelper.CSS_RADIUS, "999px")
                .set(UiHelper.CSS_BG, selected ? UiHelper.COLOR_PRIMARY : UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_COLOR, selected ? UiHelper.COLOR_WHITE : UiHelper.COLOR_DARK)
                .set(UiHelper.CSS_BORDER, selected ? "1px solid #0369a1" : UiHelper.COLOR_BORDER)
                .set(UiHelper.CSS_FONT_SIZE, "0.82rem")
                .set(UiHelper.CSS_CURSOR, "pointer");
        return btn;
    }

    private VerticalLayout buildPengajuanCard(User user, PengajuanIzin izin) {
        VerticalLayout card = UiHelper.createCard();
        Span jenisPill = UiHelper.createPill(izin.getJenisIzin().getLabel(), "#e0f2fe", "#0369a1");
        String ts = izin.getCreatedAt() != null ? izin.getCreatedAt().format(FMT) : "-";
        Span timeSpan = new Span(ts);
        timeSpan.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.8rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);

        HorizontalLayout meta = new HorizontalLayout(jenisPill, timeSpan);
        meta.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        Button deleteBtn = new Button("Hapus", VaadinIcon.TRASH.create(), e -> {
            pengajuanUseCase.delete(izin.getId(), user.getId());
            Notification.show("Pengajuan dihapus.", 2500, Notification.Position.TOP_CENTER);
            renderPage(user);
        });
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);

        HorizontalLayout topRow = new HorizontalLayout(meta, deleteBtn);
        topRow.setWidthFull();
        topRow.expand(meta);
        topRow.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        Span keperluan = new Span(izin.getKeperluan());
        keperluan.getStyle().set(UiHelper.CSS_FONT_WEIGHT, "700").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);

        card.add(topRow, keperluan);

        if (izin.getProofPath() != null && !izin.getProofPath().isBlank()) {
            Button previewBtn = new Button("Lihat Lampiran Bukti", VaadinIcon.EYE.create(),
                    e -> new ImagePreviewDialog(izin.getProofPath(), "Lampiran Bukti").open());
            previewBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            card.add(previewBtn);
        }

        List<DrafPesanWA> drafts = drafUseCase.listByPengajuan(izin.getId());
        if (drafts.isEmpty()) {
            Paragraph noDraft = new Paragraph("Belum ada draf pesan tersimpan untuk pengajuan ini.");
            noDraft.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.84rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);
            card.add(noDraft);
            return card;
        }

        FlexLayout draftGrid = new FlexLayout();
        draftGrid.setWidthFull();
        draftGrid.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        draftGrid.getStyle().set("gap", "14px");
        for (DrafPesanWA draf : drafts) {
            draftGrid.add(buildDraftItem(user, draf));
        }
        card.add(draftGrid);
        return card;
    }

    private VerticalLayout buildDraftItem(User user, DrafPesanWA draf) {
        VerticalLayout box = new VerticalLayout();
        box.setSpacing(true);
        box.getStyle()
                .set("flex", "1 1 420px")
                .set(UiHelper.CSS_BG, "#f8fafc")
                .set(UiHelper.CSS_BORDER, UiHelper.COLOR_BORDER)
                .set(UiHelper.CSS_RADIUS, "10px")
                .set(UiHelper.CSS_PADDING, "14px");

        Span recipient = UiHelper.createPill(draf.getTujuanPenerima(), "#dcfce7", "#166534");
        Button copyBtn = new Button("Salin", VaadinIcon.COPY.create(), e -> UiHelper.copyToClipboard(draf.formatSiapSalin()));
        copyBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);

        Anchor waLink = new Anchor(PengajuanPresenter.buildWhatsAppUrl(draf.formatSiapSalin()), "WA");
        waLink.setTarget("_blank");
        waLink.getStyle()
                .set(UiHelper.CSS_BG, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_COLOR, "#166534")
                .set(UiHelper.CSS_BORDER, "1px solid #86efac")
                .set(UiHelper.CSS_PADDING, "4px 10px")
                .set(UiHelper.CSS_RADIUS, "6px")
                .set(UiHelper.CSS_FONT_SIZE, "0.8rem")
                .set(UiHelper.CSS_FONT_WEIGHT, "600")
                .set("text-decoration", "none");

        HorizontalLayout top = new HorizontalLayout(recipient, copyBtn, waLink);
        top.setWidthFull();
        top.expand(recipient);
        top.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        TextArea editor = new TextArea();
        editor.setAriaLabel("Pesan untuk " + draf.getTujuanPenerima());
        editor.setWidthFull();
        editor.setValue(draf.formatSiapSalin());
        editor.setReadOnly(true);
        editor.getStyle().set("min-height", "160px");

        Button saveEditBtn = new Button("Simpan Perubahan", VaadinIcon.CHECK.create());
        saveEditBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        saveEditBtn.setVisible(false);

        Button toggleEditBtn = new Button("Edit teks pesan", VaadinIcon.EDIT.create());
        toggleEditBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
        toggleEditBtn.addClickListener(e -> {
            editor.setReadOnly(false);
            saveEditBtn.setVisible(true);
            toggleEditBtn.setVisible(false);
        });

        saveEditBtn.addClickListener(e -> {
            try {
                drafUseCase.updateIsiPesan(draf.getId(), user.getId(), editor.getValue());
                editor.setReadOnly(true);
                saveEditBtn.setVisible(false);
                toggleEditBtn.setVisible(true);
                Notification.show("Teks pesan berhasil disimpan.", 2500, Notification.Position.TOP_CENTER);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        });

        box.add(top, editor, new HorizontalLayout(toggleEditBtn, saveEditBtn));
        return box;
    }
}