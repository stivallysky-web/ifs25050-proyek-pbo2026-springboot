package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.notification.Notification;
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
import java.util.concurrent.atomic.AtomicReference;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil & Kontak Asrama | SopanChat IT Del")
public class ProfileView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession authSession;
    private final AuthUseCase authUseCase;
    private final IFileStorage fileStorage;

    public ProfileView(AuthSession authSession, AuthUseCase authUseCase, IFileStorage fileStorage) {
        this.authSession = authSession;
        this.authUseCase = authUseCase;
        this.fileStorage = fileStorage;
        setMaxWidth("600px");
        getElement().setAttribute("role", "main");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!authSession.isLoggedIn()) {
            event.forwardTo(LoginView.class);
            return;
        }
        buildForm(authSession.getCurrentUser().orElseThrow());
    }

    private void buildForm(User user) {
        removeAll();
        add(new H2("Profil & Kontak Asrama"));

        AtomicReference<String> photoPath = new AtomicReference<>(user.getPhotoPath());
        if (user.getPhotoPath() != null && !user.getPhotoPath().isBlank()) {
            Image avatar = new Image(user.getPhotoPath(), "Foto Profil");
            avatar.setWidth("96px");
            avatar.setHeight("96px");
            avatar.getStyle().set("border-radius", "50%").set("object-fit", "cover").set("cursor", "pointer");
            avatar.addClickListener(e -> new ImagePreviewDialog(user.getPhotoPath(), "Foto Profil").open());
            add(avatar);
        }

        TextField fullName = new TextField("Nama Lengkap", user.getFullName(), "");
        PasswordField newPassword = new PasswordField("Password Baru (kosongkan jika tidak diubah)");
        ComboBox<TipeMahasiswa> tipe = new ComboBox<>("Kategori Mahasiswa");
        tipe.setItems(TipeMahasiswa.values());
        tipe.setItemLabelGenerator(TipeMahasiswa::getLabel);
        tipe.setValue(user.getTipeMahasiswa());

        TextField prodi = new TextField("Program Studi", user.getProdi() != null ? user.getProdi() : "", "");
        TextField kelas = new TextField("Kelas", user.getKelas() != null ? user.getKelas() : "", "");
        TextField asrama = new TextField("Nama Asrama", user.getNamaAsrama() != null ? user.getNamaAsrama() : "", "");
        TextField kamar = new TextField("Nomor Kamar", user.getNomorKamar() != null ? user.getNomorKamar() : "", "");
        TextField kontakAsrama = new TextField("Nama Pembina / Kakak Asuh",
                user.getNamaKontakAsrama() != null ? user.getNamaKontakAsrama() : "", "");
        TextField dosenWali = new TextField("Nama Dosen Wali",
                user.getNamaDosenWali() != null ? user.getNamaDosenWali() : "", "");

        for (var f : new com.vaadin.flow.component.HasSize[]{
                fullName, newPassword, tipe, prodi, kelas, asrama, kamar, kontakAsrama, dosenWali}) {
            f.setWidthFull();
        }

        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            try {
                String stored = fileStorage.store(metadata.fileName(), new ByteArrayInputStream(data), data.length);
                photoPath.set(stored);
                Notification.show("Foto profil siap disimpan.", 2500, Notification.Position.TOP_CENTER);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/webp");

        Button saveBtn = new Button("Simpan Perubahan", e -> {
            try {
                User updated = authUseCase.updateProfile(user.getId(), fullName.getValue(), newPassword.getValue(),
                        tipe.getValue(), prodi.getValue(), kelas.getValue(), asrama.getValue(),
                        kamar.getValue(), kontakAsrama.getValue(), dosenWali.getValue(), photoPath.get());
                Notification.show("Profil berhasil diperbarui.", 2500, Notification.Position.TOP_CENTER);
                buildForm(updated);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(fullName, newPassword, tipe, prodi, kelas, asrama, kamar, kontakAsrama, dosenWali, upload, saveBtn);
    }
}