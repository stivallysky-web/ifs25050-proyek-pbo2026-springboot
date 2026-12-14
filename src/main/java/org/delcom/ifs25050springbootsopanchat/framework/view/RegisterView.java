package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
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
@PageTitle("Daftar Akun - SopanChat IT Del")
public class RegisterView extends HorizontalLayout implements BeforeEnterObserver {
    private final AuthUseCase authUseCase;
    private final AuthSession authSession;

    public RegisterView(AuthUseCase authUseCase, AuthSession authSession) {
        this.authUseCase = authUseCase;
        this.authSession = authSession;

        UiHelper.injectGlobalStyles();
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getElement().setAttribute("role", "main");
        getStyle().set(UiHelper.CSS_MIN_HEIGHT, UiHelper.VAL_100VH).set("flex-wrap", "wrap");

        add(buildBrandSide(), buildFormSide());
    }

    private VerticalLayout buildBrandSide() {
        VerticalLayout left = new VerticalLayout();
        left.setJustifyContentMode(JustifyContentMode.BETWEEN);
        left.getStyle()
                .set("flex", "1 1 360px")
                .set(UiHelper.CSS_MIN_HEIGHT, UiHelper.VAL_100VH)
                .set(UiHelper.CSS_PADDING, "40px 44px")
                .set(UiHelper.CSS_BG, "linear-gradient(155deg, #0b2d48 0%, #0d4f73 55%, #0e6f8c 100%)")
                .set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE);

        Span badge = UiHelper.createPill("Registrasi Mahasiswa IT Del", "rgba(255,255,255,0.16)", UiHelper.COLOR_WHITE);
        H1 title = new H1("Lengkapi profil keasramaan Anda sekali saja.");
        title.getStyle().set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE).set(UiHelper.CSS_FONT_SIZE, "1.85rem")
                .set("line-height", "1.25").set(UiHelper.CSS_MARGIN, "14px 0 10px 0");
        Paragraph desc = new Paragraph(
                "Data NIM, Program Studi, Asrama, Pembina Asrama, dan Dosen Wali otomatis disisipkan ke setiap draf pesan perizinan CIS IT Del.");
        desc.getStyle().set("opacity", "0.9").set(UiHelper.CSS_FONT_SIZE, "0.9rem");

        VerticalLayout middle = new VerticalLayout(badge, title, desc);
        middle.setPadding(false);
        middle.setSpacing(false);

        Span foot = new Span("Proyek PBO 2026 - Institut Teknologi Del");
        foot.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.8rem").set("opacity", "0.75");

        left.add(new Span("SopanChat IT Del"), middle, foot);
        return left;
    }

    private VerticalLayout buildFormSide() {
        VerticalLayout right = new VerticalLayout();
        right.setAlignItems(Alignment.CENTER);
        right.setJustifyContentMode(JustifyContentMode.CENTER);
        right.getStyle()
                .set("flex", "2 1 540px")
                .set(UiHelper.CSS_MIN_HEIGHT, UiHelper.VAL_100VH)
                .set(UiHelper.CSS_BG, "#f1f5f9")
                .set(UiHelper.CSS_PADDING, "28px");

        VerticalLayout card = UiHelper.createCard();
        card.setMaxWidth("640px");
        card.addClassName("sc-page-enter");

        H2 heading = new H2("Daftar Akun Mahasiswa");
        heading.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Paragraph sub = new Paragraph("Isi identitas akademik dan kontak keasramaan untuk mulai membuat draf izin.");
        sub.getStyle().set(UiHelper.CSS_MARGIN, "2px 0 8px 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED).set(UiHelper.CSS_FONT_SIZE, "0.86rem");

        TextField nim = new TextField("NIM / Username *");
        nim.setPlaceholder("Contoh: 11S25050");
        nim.setPrefixComponent(VaadinIcon.USER_CARD.create());

        TextField fullName = new TextField("Nama Lengkap *");
        fullName.setPlaceholder("Contoh: Stivent Allysky");
        fullName.setPrefixComponent(VaadinIcon.USER.create());

        PasswordField password = new PasswordField("Password (min. 8 karakter) *");
        password.setPlaceholder("Minimal 8 karakter");
        password.setPrefixComponent(VaadinIcon.LOCK.create());

        ComboBox<TipeMahasiswa> tipe = new ComboBox<>("Kategori Mahasiswa *");
        tipe.setItems(TipeMahasiswa.values());
        tipe.setItemLabelGenerator(TipeMahasiswa::getLabel);
        tipe.setValue(TipeMahasiswa.REGULER);

        TextField prodi = new TextField("Program Studi");
        prodi.setPlaceholder("Contoh: S-1 Informatika");

        TextField kelas = new TextField("Kelas");
        kelas.setPlaceholder("Contoh: 12IF2");

        TextField asrama = new TextField("Nama Asrama");
        asrama.setPlaceholder("Contoh: Pniel / Silo / Mamre");

        TextField kamar = new TextField("Nomor Kamar");
        kamar.setPlaceholder("Contoh: 3.19");

        TextField kontak = new TextField("Nama Pembina Asrama / Kakak Asuh");
        kontak.setPlaceholder("Contoh: Bapak Yacob Cahya Sinaga");

        TextField dosenWali = new TextField("Nama Dosen Wali");
        dosenWali.setPlaceholder("Contoh: Bapak/Ibu Dosen Wali");

        Button registerBtn = new Button("Buat Akun & Masuk", VaadinIcon.CHECK_CIRCLE.create(), e -> {
            try {
                User created = authUseCase.register(nim.getValue(), fullName.getValue(), password.getValue(),
                        tipe.getValue(), prodi.getValue(), kelas.getValue(), asrama.getValue(),
                        kamar.getValue(), kontak.getValue(), dosenWali.getValue());
                authSession.login(created);
                UiHelper.syncAuthCookie(created.getId());
                Notification.show("Pendaftaran berhasil! Selamat datang di SopanChat.", 3000, Notification.Position.TOP_CENTER);
                UI.getCurrent().navigate(DashboardView.class);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        });
        registerBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        registerBtn.setWidthFull();
        registerBtn.addClassName("sc-btn-action");
        registerBtn.getStyle().set(UiHelper.CSS_BG, UiHelper.COLOR_PRIMARY).set(UiHelper.CSS_RADIUS, "8px");

        RouterLink loginLink = new RouterLink("Masuk di sini", LoginView.class);
        loginLink.getStyle().set(UiHelper.CSS_COLOR, UiHelper.COLOR_PRIMARY).set(UiHelper.CSS_FONT_WEIGHT, "600");
        Span prompt = new Span("Sudah memiliki akun? ");
        prompt.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.85rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);
        Div footer = new Div(prompt, loginLink);
        footer.getStyle().set("text-align", "center").set("width", "100%");

        card.add(heading, sub,
                twoCol(nim, fullName),
                twoCol(password, tipe),
                twoCol(prodi, kelas),
                twoCol(asrama, kamar),
                twoCol(kontak, dosenWali),
                registerBtn, footer);
        right.add(card);
        return right;
    }

    private HorizontalLayout twoCol(Component left, Component right) {
        left.getElement().getStyle().set("flex", "1 1 240px");
        right.getElement().getStyle().set("flex", "1 1 240px");
        HorizontalLayout row = new HorizontalLayout(left, right);
        row.setWidthFull();
        row.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.BASELINE);
        row.getStyle().set("flex-wrap", "wrap");
        return row;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.isLoggedIn()) {
            event.forwardTo(DashboardView.class);
        }
    }
}