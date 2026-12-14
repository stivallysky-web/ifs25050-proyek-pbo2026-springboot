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
    public static final String VAL_CENTER = "center";
    public static final String VAL_100VH = "100vh";
    public static final String CSS_MARGIN = "margin";
    public static final String CSS_MARGIN_TOP = "margin-top";
    public static final String CSS_MIN_HEIGHT = "min-height";
    public static final String CSS_FLEX_WRAP = "flex-wrap";
    public static final String CSS_OPACITY = "opacity";
    public static final String ROUTE_RIWAYAT = "riwayat";
    public static final String COLOR_INDIGO = "#4f46e5";
    public static final String COLOR_TEAL = "#115e59";
    public static final String COLOR_ROSE_BG = "#ffe4e6";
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

    private static final String GLOBAL_CSS = """
            @keyframes scFadeUp {
              from { opacity: 0; transform: translateY(8px); }
              to { opacity: 1; transform: translateY(0); }
            }
            @keyframes scPulse {
              0%, 100% { transform: scale(1); opacity: 1; }
              50% { transform: scale(1.35); opacity: 0.55; }
            }
            .sc-page-enter {
              animation: scFadeUp 0.28s ease-out both;
            }
            .sc-card {
              transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
            }
            .sc-card:hover {
              box-shadow: 0 8px 22px rgba(15, 23, 42, 0.08) !important;
            }
            .sc-interactive-card {
              transition: transform 0.22s cubic-bezier(0.22, 1, 0.36, 1), box-shadow 0.22s ease, border-color 0.22s ease;
            }
            .sc-interactive-card:hover {
              transform: translateY(-3px);
              border-color: #7dd3fc !important;
              box-shadow: 0 12px 26px rgba(3, 105, 161, 0.13) !important;
            }
            .sc-interactive-card:active {
              transform: translateY(-1px);
            }
            .sc-nav-btn {
              transition: background-color 0.18s ease, transform 0.16s ease, color 0.18s ease;
            }
            .sc-nav-btn:hover {
              background: rgba(255, 255, 255, 0.09) !important;
              transform: translateX(3px);
            }
            .sc-nav-active {
              background: linear-gradient(90deg, rgba(14, 165, 233, 0.28), rgba(14, 165, 233, 0.10)) !important;
              border-left: 3px solid #38bdf8 !important;
              color: #ffffff !important;
              font-weight: 600 !important;
            }
            .sc-btn-action {
              transition: transform 0.16s ease, box-shadow 0.18s ease, filter 0.18s ease;
            }
            .sc-btn-action:hover {
              transform: translateY(-1px);
              box-shadow: 0 6px 14px rgba(3, 105, 161, 0.22);
              filter: brightness(1.04);
            }
            .sc-btn-action:active {
              transform: translateY(0);
            }
            .sc-pulse-dot {
              display: inline-block;
              width: 8px;
              height: 8px;
              border-radius: 50%;
              background: #16a34a;
              margin-right: 6px;
              animation: scPulse 2s infinite ease-in-out;
            }
            vaadin-text-field::part(input-field),
            vaadin-password-field::part(input-field),
            vaadin-text-area::part(input-field),
            vaadin-combo-box::part(input-field),
            vaadin-date-time-picker-date-picker::part(input-field),
            vaadin-date-time-picker-time-picker::part(input-field) {
              background: #f8fafc;
              border: 1px solid #cbd5e1;
              border-radius: 10px;
              transition: border-color 0.18s ease, box-shadow 0.18s ease, background-color 0.18s ease;
            }
            vaadin-text-field[focused]::part(input-field),
            vaadin-password-field[focused]::part(input-field),
            vaadin-text-area[focused]::part(input-field),
            vaadin-combo-box[focused]::part(input-field) {
              background: #ffffff;
              border-color: #0284c7;
              box-shadow: 0 0 0 3px rgba(2, 132, 199, 0.14);
            }
            vaadin-grid {
              border-radius: 12px;
              overflow: hidden;
              border: 1px solid #e2e8f0;
            }
            """;

    private UiHelper() {
    }

    public static void injectGlobalStyles() {
        UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        ui.getPage().executeJs(
                "const existing = document.getElementById('sc-global-styles');"
                        + "if (existing) { existing.textContent = $0; } else {"
                        + "const st = document.createElement('style');"
                        + "st.id = 'sc-global-styles';"
                        + "st.textContent = $0;"
                        + "document.head.appendChild(st);"
                        + "}"
                        + "if (!document.querySelector('meta[name=description]')) {"
                        + "  const m = document.createElement('meta');"
                        + "  m.name = 'description';"
                        + "  m.content = 'SopanChat IT Del - Asisten penyusunan pesan perizinan CIS Institut Teknologi Del berbasis AI.';"
                        + "  document.head.appendChild(m);"
                        + "}"
                        + "document.querySelectorAll('vaadin-connection-indicator').forEach(el => {"
                        + "  el.setAttribute('role', 'region');"
                        + "  el.setAttribute('aria-label', 'Status koneksi');"
                        + "});",
                GLOBAL_CSS);
    }

    public static VerticalLayout createCard() {
        VerticalLayout card = new VerticalLayout();
        card.setWidthFull();
        card.setSpacing(true);
        card.addClassName("sc-card");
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
                .set("align-items", VAL_CENTER)
                .set("justify-content", VAL_CENTER)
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
                .set("align-items", VAL_CENTER)
                .set("justify-content", VAL_CENTER)
                .set("flex-shrink", "0");
        return circle;
    }

    public static VerticalLayout createInfoSidebarCard(String title, VaadinIcon icon, List<String> lines,
                                                       String bg, String accent) {
        VerticalLayout card = new VerticalLayout();
        card.setWidthFull();
        card.setSpacing(false);
        card.addClassName("sc-card");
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
                    .set(UiHelper.CSS_MARGIN, "6px 0 0 0")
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
        target.addClassName("sc-page-enter");
        H3 heading = new H3("Draf Pesan WhatsApp Siap Kirim (" + drafts.size() + " penerima)");
        heading.getStyle().set(UiHelper.CSS_MARGIN, "8px 0 4px 0").set(CSS_COLOR, COLOR_DARK);
        target.add(heading);

        for (DrafPesanWA draf : drafts) {
            VerticalLayout box = createCard();
            box.getStyle().set(CSS_PADDING, "16px");

            Span recipient = createPill(draf.getTujuanPenerima(), "#dcfce7", "#166534");
            Button copyBtn = new Button("Salin", VaadinIcon.COPY.create(), e -> copyToClipboard(draf.formatSiapSalin()));
            copyBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            copyBtn.addClassName("sc-btn-action");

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
            area.getStyle().set(UiHelper.CSS_MIN_HEIGHT, "150px");

            box.add(top, area);
            target.add(box);
        }

        Button toHistory = new Button("Lihat Semua di Riwayat Draf WA", VaadinIcon.CLOCK.create(),
                e -> UI.getCurrent().navigate(UiHelper.ROUTE_RIWAYAT));
        toHistory.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        target.add(toHistory);
    }

    public static void copyToClipboard(String text) {
        UI.getCurrent().getPage().executeJs("navigator.clipboard.writeText($0);", text);
        Notification.show("Teks pesan berhasil disalin ke clipboard.", 2500, Notification.Position.TOP_CENTER);
    }

    public static void syncAuthCookie(Integer userId) {
        UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        if (userId != null) {
            ui.getPage().executeJs(
                    "document.cookie = 'SOPANCHAT_UID=' + SOPANCHAT_UID=' + } + '; + '; path=/; max-age=604800; SameSite=Lax';",
                    String.valueOf(userId));
        } else {
            ui.getPage().executeJs(
                    "document.cookie = 'SOPANCHAT_UID=; path=/; max-age=0; SameSite=Lax';");
        }
    }
}