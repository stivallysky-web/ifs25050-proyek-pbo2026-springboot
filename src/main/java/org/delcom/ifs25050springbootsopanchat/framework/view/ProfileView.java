package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import org.delcom.ifs25050springbootsopanchat.domain.entity.TipeMahasiswa;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.exception.DomainException;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IFileStorage;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.AuthUseCase;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil & Kontak Asrama - SopanChat IT Del")
public class ProfileView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession authSession;
    private final AuthUseCase authUseCase;
    private final IFileStorage fileStorage;

    public ProfileView(AuthSession authSession, AuthUseCase authUseCase, IFileStorage fileStorage) {
        this.authSession = authSession;
        this.authUseCase = authUseCase;
        this.fileStorage = fileStorage;
        setWidthFull();
        setPadding(true);
        getElement().setAttribute("role", "main");
        getStyle().set("max-width", "1140px").set(UiHelper.CSS_MARGIN, "0 auto");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!authSession.isLoggedIn()) {
            event.forwardTo(LoginView.class);
            return;
        }
        renderProfile(authSession.getCurrentUser().orElseThrow());
    }

    private void renderProfile(User user) {
        removeAll();
        HorizontalLayout layout = new HorizontalLayout(buildLeftColumn(user), buildRightColumn(user));
        layout.setWidthFull();
        layout.getStyle().set("gap", "20px").set("flex-wrap", "wrap").set("align-items", "flex-start");
        add(layout);
    }

    private VerticalLayout buildLeftColumn(User user) {
        VerticalLayout col = new VerticalLayout();
        col.setPadding(false);
        col.setSpacing(true);
        col.getStyle().set("flex", "1 1 300px").set("max-width", "360px");

        VerticalLayout topBanner = new VerticalLayout();
        topBanner.setWidthFull();
        topBanner.setAlignItems(Alignment.CENTER);
        topBanner.setSpacing(false);
        topBanner.getStyle()
                .set(UiHelper.CSS_BG, "linear-gradient(135deg, #0b4f78, #0e7490)")
                .set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_PADDING, "28px 20px")
                .set(UiHelper.CSS_RADIUS, "14px 14px 0 0");

        if (user.getPhotoPath() != null && !user.getPhotoPath().isBlank()) {
            Image avatar = new Image(user.getPhotoPath(), "Foto Profil");
            avatar.setWidth("76px");
            avatar.setHeight("76px");
            avatar.getStyle().set(UiHelper.CSS_RADIUS, "50%").set("object-fit", "cover").set(UiHelper.CSS_CURSOR, "pointer");
            avatar.addClickListener(e -> new ImagePreviewDialog(user.getPhotoPath(), "Foto Profil").open());
            topBanner.add(avatar);
        } else {
            topBanner.add(UiHelper.createAvatarCircle(UiHelper.initialOf(user), "72px", "rgba(255,255,255,0.22)", UiHelper.COLOR_WHITE));
        }

        H1 name = new H1(user.getFullName());
        name.getStyle().set(UiHelper.CSS_MARGIN, "12px 0 2px 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_WHITE).set(UiHelper.CSS_FONT_SIZE, "1.2rem");
        Span nim = new Span(user.getUsername());
        nim.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.84rem").set("opacity", "0.85").set("margin-bottom", "10px");
        Span badge = UiHelper.createPill(user.getTipeMahasiswa().getLabel().toUpperCase(), "rgba(16,185,129,0.22)", "#6ee7b7");
        topBanner.add(name, nim, badge);

        VerticalLayout details = new VerticalLayout(
                infoRow("PROGRAM STUDI / KELAS", safe(user.getProdi()) + " - " + safe(user.getKelas())),
                infoRow("ASRAMA / KAMAR", safe(user.getNamaAsrama()) + " - Kamar " + safe(user.getNomorKamar())),
                infoRow("KONTAK ASRAMA UTAMA", UiHelper.describeAsramaRoute(user)),
                infoRow("DOSEN WALI", safe(user.getNamaDosenWali()))
        );
        details.setSpacing(true);
        details.getStyle().set(UiHelper.CSS_PADDING, "18px 20px");

        Div summaryCard = new Div(topBanner, details);
        summaryCard.setWidthFull();
        summaryCard.getStyle()
                .set(UiHelper.CSS_BG, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_BORDER, UiHelper.COLOR_BORDER)
                .set(UiHelper.CSS_RADIUS, "14px");

        VerticalLayout noteCard = UiHelper.createInfoSidebarCard(
                "Mengapa data ini penting?",
                VaadinIcon.INFO_CIRCLE,
                List.of("Hierarki penerima pesan ditentukan dari status dan kontak asrama. Perbarui data setiap semester atau saat berganti pembina."),
                "#eff6ff", UiHelper.COLOR_PRIMARY);

        col.add(summaryCard, noteCard);
        return col;
    }

    private VerticalLayout infoRow(String label, String value) {
        Span l = new Span(label);
        l.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.7rem").set(UiHelper.CSS_FONT_WEIGHT, "700").set(UiHelper.CSS_COLOR, "#64748b");
        Span v = new Span(value);
        v.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.88rem").set(UiHelper.CSS_FONT_WEIGHT, "600").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        VerticalLayout row = new VerticalLayout(l, v);
        row.setPadding(false);
        row.setSpacing(false);
        return row;
    }

    private VerticalLayout buildRightColumn(User user) {
        VerticalLayout col = new VerticalLayout();
        col.setPadding(false);
        col.setSpacing(true);
        col.getStyle().set("flex", "2 1 480px");
        col.add(buildProfileFormCard(user), buildPasswordCard(user));
        return col;
    }

    private VerticalLayout buildProfileFormCard(User user) {
        VerticalLayout card = UiHelper.createCard();
        H3 heading = new H3("Profil & Kontak Keasramaan");
        heading.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Paragraph sub = new Paragraph("Perbarui data kamar, Pembina Asrama, atau Abang/Kakak Asuh di sini.");
        sub.getStyle().set(UiHelper.CSS_MARGIN, "0 0 8px 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED).set(UiHelper.CSS_FONT_SIZE, "0.85rem");

        TextField fullName = new TextField("Nama Lengkap", safe(user.getFullName()), "");
        ComboBox<TipeMahasiswa> tipe = new ComboBox<>("Kategori Mahasiswa");
        tipe.setItems(TipeMahasiswa.values());
        tipe.setItemLabelGenerator(TipeMahasiswa::getLabel);
        tipe.setValue(user.getTipeMahasiswa());

        TextField prodi = new TextField("Program Studi", safe(user.getProdi()), "");
        TextField kelas = new TextField("Kelas", safe(user.getKelas()), "");
        TextField asrama = new TextField("Nama Asrama", safe(user.getNamaAsrama()), "");
        TextField kamar = new TextField("Nomor Kamar", safe(user.getNomorKamar()), "");
        TextField kontak = new TextField("Nama Pembina Asrama / Kakak Asuh", safe(user.getNamaKontakAsrama()), "");
        TextField dosenWali = new TextField("Nama Dosen Wali (opsional)", safe(user.getNamaDosenWali()), "");

        AtomicReference<String> photoPath = new AtomicReference<>(user.getPhotoPath());
        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            try {
                photoPath.set(fileStorage.store(metadata.fileName(), new ByteArrayInputStream(data), data.length));
                Notification.show("Foto profil siap disimpan.", 2500, Notification.Position.TOP_CENTER);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/webp");

        Button saveBtn = new Button("Simpan Perubahan Profil", VaadinIcon.STORAGE.create(), e -> {
            try {
                User updated = authUseCase.updateProfile(user.getId(), fullName.getValue(), "",
                        tipe.getValue(), prodi.getValue(), kelas.getValue(), asrama.getValue(),
                        kamar.getValue(), kontak.getValue(), dosenWali.getValue(), photoPath.get());
                Notification.show("Profil berhasil diperbarui.", 2500, Notification.Position.TOP_CENTER);
                renderProfile(updated);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveBtn.getStyle().set(UiHelper.CSS_BG, UiHelper.COLOR_PRIMARY);

        card.add(heading, sub,
                twoCol(fullName, tipe),
                twoCol(prodi, kelas),
                twoCol(asrama, kamar),
                twoCol(kontak, dosenWali),
                upload, saveBtn);
        return card;
    }

    private VerticalLayout buildPasswordCard(User user) {
        VerticalLayout card = UiHelper.createCard();
        H3 heading = new H3("Keamanan Akun");
        heading.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Paragraph sub = new Paragraph("Ganti password secara berkala agar akun tetap aman.");
        sub.getStyle().set(UiHelper.CSS_MARGIN, "0 0 8px 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED).set(UiHelper.CSS_FONT_SIZE, "0.85rem");

        PasswordField newPass = new PasswordField("Password Baru");
        PasswordField confirmPass = new PasswordField("Konfirmasi Password Baru");

        Button changeBtn = new Button("Ganti Password", VaadinIcon.KEY.create(), e -> {
            if (!newPass.getValue().equals(confirmPass.getValue())) {
                Notification.show("Konfirmasi password baru tidak cocok.", 3500, Notification.Position.TOP_CENTER);
                return;
            }
            try {
                authUseCase.updateProfile(user.getId(), user.getFullName(), newPass.getValue(),
                        user.getTipeMahasiswa(), user.getProdi(), user.getKelas(), user.getNamaAsrama(),
                        user.getNomorKamar(), user.getNamaKontakAsrama(), user.getNamaDosenWali(), user.getPhotoPath());
                newPass.clear();
                confirmPass.clear();
                Notification.show("Password berhasil diperbarui.", 2500, Notification.Position.TOP_CENTER);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        });

        card.add(heading, sub, twoCol(newPass, confirmPass), changeBtn);
        return card;
    }

    private HorizontalLayout twoCol(com.vaadin.flow.component.Component left, com.vaadin.flow.component.Component right) {
        left.getElement().getStyle().set("flex", "1 1 200px");
        right.getElement().getStyle().set("flex", "1 1 200px");
        HorizontalLayout row = new HorizontalLayout(left, right);
        row.setWidthFull();
        row.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.BASELINE);
        row.getStyle().set("flex-wrap", "wrap");
        return row;
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}