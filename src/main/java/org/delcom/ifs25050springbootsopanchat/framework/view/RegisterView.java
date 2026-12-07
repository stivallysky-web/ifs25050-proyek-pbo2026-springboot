package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25050springbootsopanchat.domain.entity.TipeMahasiswa;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.exception.DomainException;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.AuthUseCase;

@Route("register")
@PageTitle("Registrasi | SopanChat IT Del")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthUseCase authUseCase;
    private final AuthSession authSession;

    public RegisterView(AuthUseCase authUseCase, AuthSession authSession) {
        this.authUseCase = authUseCase;
        this.authSession = authSession;

        setAlignItems(Alignment.CENTER);
        getElement().setAttribute("role", "main");

        VerticalLayout card = new VerticalLayout();
        card.setMaxWidth("480px");
        card.setWidthFull();
        card.getStyle().set("padding", "24px").set("border", "1px solid #cbd5e1").set("border-radius", "12px");

        H2 title = new H2("Registrasi Mahasiswa IT Del");
        TextField username = new TextField("Username / NIM");
        TextField fullName = new TextField("Nama Lengkap");
        PasswordField password = new PasswordField("Password (min. 8 karakter)");
        ComboBox<TipeMahasiswa> tipe = new ComboBox<>("Kategori Mahasiswa");
        tipe.setItems(TipeMahasiswa.values());
        tipe.setItemLabelGenerator(TipeMahasiswa::getLabel);
        tipe.setValue(TipeMahasiswa.REGULER);

        TextField prodi = new TextField("Program Studi (mis. S-1 Informatika)");
        TextField kelas = new TextField("Kelas (mis. 12S)");
        TextField asrama = new TextField("Nama Asrama (mis. Pniel / Silo)");
        TextField kamar = new TextField("Nomor Kamar");
        TextField kontakAsrama = new TextField("Nama Pembina Asrama / Abang-Kakak Asuh");
        TextField dosenWali = new TextField("Nama Dosen Wali");

        for (var c : new com.vaadin.flow.component.HasSize[]{
                username, fullName, password, tipe, prodi, kelas, asrama, kamar, kontakAsrama, dosenWali}) {
            c.setWidthFull();
        }

        Button registerBtn = new Button("Daftar", e -> {
            try {
                User user = authUseCase.register(
                        username.getValue(), fullName.getValue(), password.getValue(),
                        tipe.getValue(), prodi.getValue(), kelas.getValue(),
                        asrama.getValue(), kamar.getValue(), kontakAsrama.getValue(), dosenWali.getValue());
                authSession.login(user);
                Notification.show("Registrasi berhasil!", 3000, Notification.Position.TOP_CENTER);
                UI.getCurrent().navigate(DashboardView.class);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        });
        registerBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        registerBtn.setWidthFull();

        card.add(title, username, fullName, password, tipe, prodi, kelas, asrama, kamar, kontakAsrama, dosenWali,
                registerBtn, new RouterLink("Sudah punya akun? Masuk di sini", LoginView.class));
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.isLoggedIn()) {
            event.forwardTo(DashboardView.class);
        }
    }
}
