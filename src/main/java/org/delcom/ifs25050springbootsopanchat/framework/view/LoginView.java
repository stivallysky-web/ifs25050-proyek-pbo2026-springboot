package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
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

    public LoginView(AuthUseCase authUseCase, AuthSession authSession) {
        this.authUseCase = authUseCase;
        this.authSession = authSession;

        UiHelper.injectGlobalStyles();
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getElement().setAttribute("role", "main");
        getStyle().set("min-height", "100vh").set("flex-wrap", "wrap");

        add(buildLeftPanel(), buildRightPanel());
    }

    private VerticalLayout buildLeftPanel() {
        VerticalLayout left = new VerticalLayout();
        left.setHeightFull();
        left.setJustifyContentMode(JustifyContentMode.BETWEEN);
        left.getStyle()
                .set("flex", "1 1 420px")
                .set("min-height", "100vh")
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
                .set("align-items", "center").set("justify-content", "center");

        Span brandTitle = new Span("SopanChat IT Del");
        brandTitle.getStyle().set(UiHelper.CSS_FONT_WEIGHT, "700").set(UiHelper.CSS_FONT_SIZE, "1.1rem");
        Span brandSub = new Span("Asisten Izin CIS Institut Teknologi Del");
        brandSub.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.85rem").set("opacity", "0.92");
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
                .set("margin", "12px 0 8px 0");

        Paragraph desc = new Paragraph(
                "Kelola izin sakit, izin keluar, izin bermalam, izin kolaboratif, dan izin ruangan dalam satu tempat - lengkap dengan draf WhatsApp sesuai hierarki CIS IT Del.");
        desc.getStyle().set("opacity", "0.95").set(UiHelper.CSS_FONT_SIZE, "0.92rem").set("margin", "0 0 12px 0");

        hero.add(aiBadge, headline, desc,
                checkItem("Bahasa Indonesia baku dan formal"),
                checkItem("Hierarki MABA & mahasiswa reguler"),
                checkItem("Riwayat tersimpan dan siap disalin"));

        Span footer = new Span("Proyek PBO 2026 - Institut Teknologi Del");
        footer.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.82rem").set("opacity", "0.88");

        left.add(brandRow, hero, footer);
        return left;
    }

    private HorizontalLayout checkItem(String text) {
        Icon check = VaadinIcon.CHECK_CIRCLE.create();
        check.setSize("16px");
        check.setColor("#34d399");
        Span label = new Span(text);
        label.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.88rem").set("opacity", "0.98");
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
                .set("min-height", "100vh")
                .set(UiHelper.CSS_BG, "#f1f5f9")
                .set(UiHelper.CSS_PADDING, "32px");

        VerticalLayout card = UiHelper.createCard();
        card.setMaxWidth("410px");
        card.addClassName("sc-page-enter");
        card.getStyle().set(UiHelper.CSS_PADDING, "30px");

        H2 title = new H2("Masuk ke akun");
        title.getStyle().set("margin", "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Paragraph subtitle = new Paragraph("Gunakan NIM / username dan password yang terdaftar.");
        subtitle.getStyle().set("margin", "4px 0 14px 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED)
                .set(UiHelper.CSS_FONT_SIZE, "0.88rem");

        TextField usernameField = new TextField("NIM Mahasiswa / Username");
        usernameField.setPlaceholder("Contoh: 11S25050 atau admin");
        usernameField.setPrefixComponent(VaadinIcon.USER_CARD.create());
        usernameField.setWidthFull();
        usernameField.setId("login-username");
        usernameField.setValueChangeMode(ValueChangeMode.EAGER);
        usernameField.getElement().executeJs(
                "const inp = this.querySelector('input'); if (inp) { inp.name = 'username'; inp.autocomplete = 'username'; inp.setAttribute('aria-label', 'Username'); }");

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setPlaceholder("Masukkan password");
        passwordField.setPrefixComponent(VaadinIcon.LOCK.create());
        passwordField.setWidthFull();
        passwordField.setId("login-password");
        passwordField.setValueChangeMode(ValueChangeMode.EAGER);
        passwordField.getElement().executeJs(
                "const inp = this.querySelector('input'); if (inp) { inp.name = 'password'; inp.autocomplete = 'current-password'; inp.setAttribute('aria-label', 'Password'); }");

        ProgressBar progressBar = new ProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);

        NativeButton submitBtn = new NativeButton("Masuk ke SopanChat");
        submitBtn.setId("login-submit");
        submitBtn.setWidthFull();
        submitBtn.addClassName("sc-btn-action");
        submitBtn.getElement().setAttribute("type", "submit");
        submitBtn.getStyle()
                .set(UiHelper.CSS_BG, UiHelper.COLOR_PRIMARY)
                .set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_FONT_WEIGHT, "600")
                .set(UiHelper.CSS_FONT_SIZE, "0.95rem")
                .set(UiHelper.CSS_PADDING, "11px 16px")
                .set(UiHelper.CSS_BORDER, "none")
                .set(UiHelper.CSS_RADIUS, "8px")
                .set(UiHelper.CSS_CURSOR, "pointer")
                .set("margin-top", "8px");
        submitBtn.addClickShortcut(Key.ENTER);
        submitBtn.addClickListener(e -> handleLogin(usernameField, passwordField, progressBar));

        RouterLink registerLink = new RouterLink("Daftar sebagai mahasiswa", RegisterView.class);
        registerLink.getStyle().set(UiHelper.CSS_COLOR, UiHelper.COLOR_PRIMARY).set(UiHelper.CSS_FONT_WEIGHT, "600");
        Span regPrompt = new Span("Belum memiliki akun? ");
        regPrompt.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.85rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);
        Div regRow = new Div(regPrompt, registerLink);
        regRow.getStyle().set("text-align", "center").set("width", "100%").set("margin-top", "10px");

        card.add(title, subtitle, usernameField, passwordField, progressBar, submitBtn, regRow);

        Paragraph note = new Paragraph("Dengan masuk, Anda menyetujui penggunaan data profil untuk menyusun draf pesan perizinan.");
        note.setMaxWidth("380px");
        note.getStyle()
                .set("text-align", "center")
                .set(UiHelper.CSS_FONT_SIZE, "0.78rem")
                .set(UiHelper.CSS_COLOR, "#475569")
                .set("margin-top", "14px");

        right.add(card, note);
        return right;
    }

    private void handleLogin(TextField usernameField, PasswordField passwordField, ProgressBar progressBar) {
        String uVal = usernameField.getValue();
        String pVal = passwordField.getValue();
        if (uVal == null || uVal.isBlank() || pVal == null || pVal.isBlank()) {
            usernameField.getElement().executeJs(
                    "return (this.querySelector('input')?.value || '') + '\\n' + (document.querySelector('#login-password input')?.value || '');")
                    .then(String.class, combined -> {
                        String[] parts = combined != null ? combined.split("\\n", 2) : new String[0];
                        String domUser = parts.length > 0 ? parts[0] : "";
                        String domPass = parts.length > 1 ? parts[1] : "";
                        doAuthenticate(domUser, domPass, progressBar);
                    });
            return;
        }
        doAuthenticate(uVal, pVal, progressBar);
    }

    private void doAuthenticate(String username, String password, ProgressBar progressBar) {
        progressBar.setVisible(true);
        try {
            User user = authUseCase.login(username, password);
            authSession.login(user);
            UI.getCurrent().getPage().executeJs(
                    "document.cookie = 'SOPANCHAT_UID=' + $0 + '; path=/; max-age=604800; SameSite=Lax';"
                            + "window.location.assign('/');",
                    String.valueOf(user.getId()));
        } catch (DomainException ex) {
            Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
        } finally {
            progressBar.setVisible(false);
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.isLoggedIn()) {
            event.forwardTo(DashboardView.class);
        }
    }
}