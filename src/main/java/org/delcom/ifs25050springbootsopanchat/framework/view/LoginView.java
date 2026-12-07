package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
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
@PageTitle("Login | SopanChat IT Del")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthUseCase authUseCase;
    private final AuthSession authSession;

    public LoginView(AuthUseCase authUseCase, AuthSession authSession) {
        this.authUseCase = authUseCase;
        this.authSession = authSession;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getElement().setAttribute("role", "main");

        VerticalLayout card = new VerticalLayout();
        card.setMaxWidth("420px");
        card.setWidthFull();
        card.getStyle()
                .set("padding", "28px")
                .set("border-radius", "12px")
                .set("border", "1px solid #cbd5e1")
                .set("background", "#ffffff");

        H2 title = new H2("Masuk SopanChat IT Del");
        Paragraph subtitle = new Paragraph("Generator draf pesan & surat izin formal mahasiswa IT Del.");

        TextField usernameField = new TextField("Username / NIM");
        usernameField.setWidthFull();
        usernameField.setId("login-username");
        usernameField.getElement().executeJs(
                "const inp = this.querySelector('input'); if (inp) inp.id = 'login-username';");

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setWidthFull();
        passwordField.setId("login-password");
        passwordField.getElement().executeJs(
                "const inp = this.querySelector('input'); if (inp) inp.id = 'login-password';");

        ProgressBar progressBar = new ProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);

        Button submitBtn = new Button("Masuk");
        submitBtn.setId("login-submit");
        submitBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submitBtn.setWidthFull();
        submitBtn.addClickListener(e -> {
            progressBar.setVisible(true);
            try {
                User user = authUseCase.login(usernameField.getValue(), passwordField.getValue());
                authSession.login(user);
                UI.getCurrent().navigate(DashboardView.class);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            } finally {
                progressBar.setVisible(false);
            }
        });

        RouterLink registerLink = new RouterLink("Belum punya akun? Daftar mahasiswa baru", RegisterView.class);
        card.add(title, subtitle, usernameField, passwordField, progressBar, submitBtn, registerLink);
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.isLoggedIn()) {
            event.forwardTo(DashboardView.class);
        }
    }
}
