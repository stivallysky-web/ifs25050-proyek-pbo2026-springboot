package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.exception.DomainException;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.AuthUseCase;

@Route("login")
@PageTitle("Masuk - SopanChat IT Del")
public class LoginView extends HorizontalLayout implements BeforeEnterObserver {
    private final AuthUseCase authUseCase;
    private final AuthSession authSession;
    private final ProgressBar progressBar = new ProgressBar();

    public LoginView(AuthUseCase authUseCase, AuthSession authSession) {
        this.authUseCase = authUseCase;
        this.authSession = authSession;

        UiHelper.injectGlobalStyles();
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getElement().setAttribute("role", "main");
        getStyle().set(UiHelper.CSS_MIN_HEIGHT, UiHelper.VAL_100VH).set(UiHelper.CSS_FLEX_WRAP, "wrap");

        add(buildLeftPanel(), buildRightPanel());
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        getElement().executeJs(
                "const form = document.getElementById('sc-login-form');"
                        + "if (form && !form.dataset.bound) {"
                        + "  form.dataset.bound = '1';"
                        + "  form.addEventListener('submit', (e) => {"
                        + "    e.preventDefault();"
                        + "    const u = document.getElementById('login-username')?.value || '';"
                        + "    const p = document.getElementById('login-password')?.value || '';"
                        + "    this.$server.submitLogin(u, p);"
                        + "  });"
                        + "}");
    }

    @ClientCallable
    public void submitLogin(String username, String password) {
        progressBar.setVisible(true);
        try {
            User user = authUseCase.login(username, password);
            authSession.login(user);
            UI.getCurrent().getPage().executeJs(
                    "document.cookie = 'SOPANCHAT_UID=' + $0 + '; path=/; max-age=604800; SameSite=Lax';"
                            + "window.location.assign('/');",
                    String.valueOf(user.getId()));
        } catch (DomainException ex) {
            progressBar.setVisible(false);
            Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
        }
    }

    private VerticalLayout buildLeftPanel() {
        VerticalLayout left = new VerticalLayout();
        left.setHeightFull();
        left.setJustifyContentMode(JustifyContentMode.BETWEEN);
        left.getStyle()
                .set("flex", "1 1 420px")
                .set(UiHelper.CSS_MIN_HEIGHT, UiHelper.VAL_100VH)
                .set(UiHelper.CSS_PADDING, "40px 48px")
                .set(UiHelper.CSS_BG, "linear-gradient(155deg, #0b2d48 0%, #0d4f73 55%, #0e6f8c 100%)")
                .set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE);

        Div logoBox = new Div(new Span("SC"));
        logoBox.getStyle()
                .set("width", "42px").set("height", "42px")
                .set(UiHelper.CSS_RADIUS, "10px")
                .set(UiHelper.CSS_BG, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_COLOR, "#0b2d48")
                .set(UiHelper.CSS_FONT_WEIGHT, "800")
                .set(UiHelper.CSS_DISPLAY, "flex")
                .set("align-items", UiHelper.VAL_CENTER).set("justify-content", UiHelper.VAL_CENTER);

        Span brandTitle = new Span("SopanChat IT Del");
        brandTitle.getStyle().set(UiHelper.CSS_FONT_WEIGHT, "700").set(UiHelper.CSS_FONT_SIZE, "1.1rem");
        Span brandSub = new Span("Asisten Izin CIS Institut Teknologi Del");
        brandSub.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.85rem").set(UiHelper.CSS_OPACITY, "0.92");
        VerticalLayout brandText = new VerticalLayout(brandTitle, brandSub);
        brandText.setPadding(false);
        brandText.setSpacing(false);

        HorizontalLayout brandRow = new HorizontalLayout(logoBox, brandText);
        brandRow.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        VerticalLayout hero = new VerticalLayout();
        hero.setPadding(false);
        hero.setSpacing(true);
        hero.setMaxWidth("440px");

        Span aiBadge = UiHelper.createPill("Didukung AI Generator", "rgba(255,255,255,0.2)", UiHelper.COLOR_WHITE);
        H1 headline = new H1("Susun pesan izin yang sopan, rapi, dan siap kirim.");
        headline.getStyle()
                .set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_FONT_SIZE, "2rem")
                .set("line-height", "1.25")
                .set(UiHelper.CSS_MARGIN, "12px 0 8px 0");

        Paragraph desc = new Paragraph(
                "Kelola izin sakit, izin keluar, izin bermalam, izin kolaboratif, dan izin ruangan dalam satu tempat - lengkap dengan draf WhatsApp sesuai hierarki CIS IT Del.");
        desc.getStyle().set(UiHelper.CSS_OPACITY, "0.95").set(UiHelper.CSS_FONT_SIZE, "0.92rem").set(UiHelper.CSS_MARGIN, "0 0 12px 0");

        hero.add(aiBadge, headline, desc,
                checkItem("Bahasa Indonesia baku dan formal"),
                checkItem("Hierarki MABA & mahasiswa reguler"),
                checkItem("Riwayat tersimpan dan siap disalin"));

        Span footer = new Span("Proyek PBO 2026 - Institut Teknologi Del");
        footer.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.82rem").set(UiHelper.CSS_OPACITY, "0.88");

        left.add(brandRow, hero, footer);
        return left;
    }

    private HorizontalLayout checkItem(String text) {
        Icon check = VaadinIcon.CHECK_CIRCLE.create();
        check.setSize("16px");
        check.setColor("#34d399");
        Span label = new Span(text);
        label.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.88rem").set(UiHelper.CSS_OPACITY, "0.98");
        HorizontalLayout row = new HorizontalLayout(check, label);
        row.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        return row;
    }

    private VerticalLayout buildRightPanel() {
        VerticalLayout right = new VerticalLayout();
        right.setAlignItems(Alignment.CENTER);
        right.setJustifyContentMode(JustifyContentMode.CENTER);
        right.getStyle()
                .set("flex", "1 1 420px")
                .set(UiHelper.CSS_MIN_HEIGHT, UiHelper.VAL_100VH)
                .set(UiHelper.CSS_BG, "#f1f5f9")
                .set(UiHelper.CSS_PADDING, "32px");

        VerticalLayout card = UiHelper.createCard();
        card.setMaxWidth("410px");
        card.addClassName("sc-page-enter");
        card.getStyle().set(UiHelper.CSS_PADDING, "30px");

        H2 title = new H2("Masuk ke akun");
        title.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Paragraph subtitle = new Paragraph("Gunakan NIM / username dan password yang terdaftar.");
        subtitle.getStyle().set(UiHelper.CSS_MARGIN, "4px 0 14px 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED)
                .set(UiHelper.CSS_FONT_SIZE, "0.88rem");

        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        progressBar.getElement().setAttribute("aria-label", "Memproses login");

        Html nativeForm = new Html("""
                <form id="sc-login-form" novalidate style="display:flex;flex-direction:column;gap:14px;width:100%;">
                  <div style="display:flex;flex-direction:column;gap:6px;">
                    <label for="login-username" style="font-size:0.85rem;font-weight:600;color:#1e293b;">NIM Mahasiswa / Username</label>
                    <input id="login-username" name="username" type="text" autocomplete="username"
                           placeholder="Contoh: 11S25050 atau admin"
                           style="width:100%;box-sizing:border-box;padding:10px 12px;border:1px solid #cbd5e1;border-radius:10px;background:#f8fafc;font-size:0.92rem;color:#0f172a;" />
                  </div>
                  <div style="display:flex;flex-direction:column;gap:6px;">
                    <label for="login-password" style="font-size:0.85rem;font-weight:600;color:#1e293b;">Password</label>
                    <input id="login-password" name="password" type="password" autocomplete="current-password"
                           placeholder="Masukkan password"
                           style="width:100%;box-sizing:border-box;padding:10px 12px;border:1px solid #cbd5e1;border-radius:10px;background:#f8fafc;font-size:0.92rem;color:#0f172a;" />
                  </div>
                  <button id="login-submit" type="submit" class="sc-btn-action"
                          style="width:100%;padding:11px 16px;margin-top:4px;background:#0369a1;color:#ffffff;font-weight:600;font-size:0.95rem;border:none;border-radius:8px;cursor:pointer;">
                    Masuk ke SopanChat
                  </button>
                </form>
                """);

        RouterLink registerLink = new RouterLink("Daftar sebagai mahasiswa", RegisterView.class);
        registerLink.getStyle().set(UiHelper.CSS_COLOR, UiHelper.COLOR_PRIMARY).set(UiHelper.CSS_FONT_WEIGHT, "600");
        Span regPrompt = new Span("Belum memiliki akun? ");
        regPrompt.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.85rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);
        Div regRow = new Div(regPrompt, registerLink);
        regRow.getStyle().set("text-align", UiHelper.VAL_CENTER).set("width", "100%").set(UiHelper.CSS_MARGIN_TOP, "10px");

        card.add(title, subtitle, progressBar, nativeForm, regRow);

        Paragraph note = new Paragraph("Dengan masuk, Anda menyetujui penggunaan data profil untuk menyusun draf pesan perizinan.");
        note.setMaxWidth("380px");
        note.getStyle()
                .set("text-align", UiHelper.VAL_CENTER)
                .set(UiHelper.CSS_FONT_SIZE, "0.78rem")
                .set(UiHelper.CSS_COLOR, "#475569")
                .set(UiHelper.CSS_MARGIN_TOP, "14px");

        right.add(card, note);
        return right;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.isLoggedIn()) {
            event.forwardTo(DashboardView.class);
        }
    }
}