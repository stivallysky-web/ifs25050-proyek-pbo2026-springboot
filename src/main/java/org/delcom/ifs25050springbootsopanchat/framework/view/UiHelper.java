package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import org.delcom.ifs25050springbootsopanchat.adapter.presenter.PengajuanPresenter;
import org.delcom.ifs25050springbootsopanchat.domain.entity.DrafPesanWA;
import org.delcom.ifs25050springbootsopanchat.domain.entity.TipeMahasiswa;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;

import java.util.List;

public final class UiHelper {
    public static final String CSS_BG = "background";
    public static final String CSS_COLOR = "color";
    public static final String CSS_PADDING = "padding";
    public static final String CSS_RADIUS = "border-radius";
    public static final String CSS_BORDER = "border";
    public static final String CSS_FONT_SIZE = "font-size";
    public static final String CSS_FONT_WEIGHT = "font-weight";
    public static final String CSS_DISPLAY = "display";
    public static final String CSS_CURSOR = "cursor";
    public static final String COLOR_WHITE = "#ffffff";
    public static final String COLOR_BORDER = "1px solid #e2e8f0";
    public static final String COLOR_MUTED = "#475569";
    public static final String COLOR_DARK = "#0f172a";
    public static final String COLOR_PRIMARY = "#0369a1";

    private UiHelper() {
    }

    public static VerticalLayout createCard() {
        VerticalLayout card = new VerticalLayout();
        card.setWidthFull();
        card.setSpacing(true);
        card.getStyle()
                .set(CSS_BG, COLOR_WHITE)
                .set(CSS_BORDER, COLOR_BORDER)
                .set(CSS_RADIUS, "14px")
                .set(CSS_PADDING, "22px")
                .set("box-shadow", "0 1px 3px rgba(15,23,42,0.06)");
        return card;
    }

    public static Span createPill(String text, String bg, String fg) {
        Span pill = new Span(text);
        pill.getStyle()
                .set(CSS_BG, bg)
                .set(CSS_COLOR, fg)
                .set(CSS_PADDING, "4px 12px")
                .set(CSS_RADIUS, "999px")
                .set(CSS_FONT_SIZE, "0.78rem")
                .set(CSS_FONT_WEIGHT, "600")
                .set("white-space", "nowrap");
        return pill;
    }

    public static Div createIconBox(VaadinIcon vaadinIcon, String bg, String fg) {
        Icon icon = vaadinIcon.create();
        icon.setSize("18px");
        icon.setColor(fg);
        Div box = new Div(icon);
        box.getStyle()
                .set("width", "38px")
                .set("height", "38px")
                .set(CSS_RADIUS, "10px")
                .set(CSS_BG, bg)
                .set(CSS_DISPLAY, "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("flex-shrink", "0");
        return box;
    }

    public static String describeAsramaRoute(User user) {
        String kontak = (user.getNamaKontakAsrama() == null || user.getNamaKontakAsrama().isBlank())
                ? "Pembina Asrama"
                : user.getNamaKontakAsrama();
        if (user.getTipeMahasiswa() == TipeMahasiswa.REGULER) {
            return "Pembina Asrama (" + kontak + ")";
        }
        return "Abang/Kakak Asuh (" + kontak + ")";
    }

    public static String initialOf(User user) {
        if (user == null || user.getFullName() == null || user.getFullName().isBlank()) {
            return "S";
        }
        return user.getFullName().substring(0, 1).toUpperCase();
    }

    public static Div createAvatarCircle(String initial, String size, String bg, String fg) {
        Div circle = new Div(new Span(initial));
        circle.getStyle()
                .set("width", size)
                .set("height", size)
                .set(CSS_RADIUS, "50%")
                .set(CSS_BG, bg)
                .set(CSS_COLOR, fg)
                .set(CSS_FONT_WEIGHT, "700")
                .set(CSS_DISPLAY, "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("flex-shrink", "0");
        return circle;
    }

    public static VerticalLayout createInfoSidebarCard(String title, VaadinIcon icon, List<String> lines,
                                                       String bg, String accent) {
        VerticalLayout card = new VerticalLayout();
        card.setWidthFull();
        card.setSpacing(false);
        card.getStyle()
                .set(CSS_BG, bg)
                .set(CSS_BORDER, COLOR_BORDER)
                .set(CSS_RADIUS, "14px")
                .set(CSS_PADDING, "18px");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.setColor(accent);
        Span heading = new Span(title);
        heading.getStyle().set(CSS_FONT_WEIGHT, "700").set(CSS_COLOR, COLOR_DARK).set(CSS_FONT_SIZE, "0.95rem");
        HorizontalLayout headRow = new HorizontalLayout(ic, heading);
        headRow.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        headRow.setSpacing(true);
        card.add(headRow);

        for (String line : lines) {
            Paragraph p = new Paragraph(line);
            p.getStyle()
                    .set("margin", "6px 0 0 0")
                    .set(CSS_FONT_SIZE, "0.85rem")
                    .set(CSS_COLOR, COLOR_MUTED);
            card.add(p);
        }
        return card;
    }

    public static void renderDraftResults(VerticalLayout target, List<DrafPesanWA> drafts) {
        target.removeAll();
        if (drafts == null || drafts.isEmpty()) {
            return;
        }
        H3 heading = new H3("Draf Pesan WhatsApp Siap Kirim (" + drafts.size() + " penerima)");
        heading.getStyle().set("margin", "8px 0 4px 0").set(CSS_COLOR, COLOR_DARK);
        target.add(heading);

        for (DrafPesanWA draf : drafts) {
            VerticalLayout box = createCard();
            box.getStyle().set(CSS_PADDING, "16px");

            Span recipient = createPill(draf.getTujuanPenerima(), "#dcfce7", "#166534");
            Button copyBtn = new Button("Salin", VaadinIcon.COPY.create(), e -> copyToClipboard(draf.formatSiapSalin()));
            copyBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);

            Anchor waLink = new Anchor(PengajuanPresenter.buildWhatsAppUrl(draf.formatSiapSalin()), "Buka WhatsApp");
            waLink.setTarget("_blank");
            waLink.getStyle()
                    .set(CSS_BG, "#f0fdf4")
                    .set(CSS_COLOR, "#166534")
                    .set(CSS_BORDER, "1px solid #86efac")
                    .set(CSS_PADDING, "5px 12px")
                    .set(CSS_RADIUS, "6px")
                    .set(CSS_FONT_SIZE, "0.82rem")
                    .set(CSS_FONT_WEIGHT, "600")
                    .set("text-decoration", "none");

            HorizontalLayout top = new HorizontalLayout(recipient, copyBtn, waLink);
            top.setWidthFull();
            top.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
            top.expand(recipient);

            TextArea area = new TextArea();
            area.setWidthFull();
            area.setValue(draf.formatSiapSalin());
            area.setReadOnly(true);
            area.getStyle().set("min-height", "150px");

            box.add(top, area);
            target.add(box);
        }

        Button toHistory = new Button("Lihat Semua di Riwayat Draf WA", VaadinIcon.CLOCK.create(),
                e -> UI.getCurrent().navigate("riwayat"));
        toHistory.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        target.add(toHistory);
    }

    public static void copyToClipboard(String text) {
        UI.getCurrent().getPage().executeJs("navigator.clipboard.writeText($0);", text);
        Notification.show("Teks pesan berhasil disalin ke clipboard.", 2500, Notification.Position.TOP_CENTER);
    }
}