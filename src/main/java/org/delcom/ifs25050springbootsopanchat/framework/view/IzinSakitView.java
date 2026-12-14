package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.exception.DomainException;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IFileStorage;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.DrafPesanUseCase;
import org.delcom.ifs25050springbootsopanchat.usecase.PengajuanIzinUseCase;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicReference;

@Route(value = "izin/sakit", layout = MainLayout.class)
@PageTitle("Izin Sakit & Klinik Del - SopanChat IT Del")
public class IzinSakitView extends AbstractIzinView {
    private final IFileStorage fileStorage;

    public IzinSakitView(AuthSession authSession,
                         PengajuanIzinUseCase pengajuanUseCase,
                         DrafPesanUseCase drafUseCase,
                         IFileStorage fileStorage) {
        super(authSession, pengajuanUseCase, drafUseCase);
        this.fileStorage = fileStorage;
    }

    @Override
    protected void buildView(User user) {
        VerticalLayout resultBox = new VerticalLayout();
        resultBox.setPadding(false);
        resultBox.setWidthFull();

        Span routeBanner = new Span("Jalur pesan asrama: " + user.getTipeMahasiswa().getLabel()
                + " -> " + UiHelper.describeAsramaRoute(user));
        routeBanner.setWidthFull();
        routeBanner.getStyle()
                .set(UiHelper.CSS_BG, UiHelper.COLOR_WHITE)
                .set(UiHelper.CSS_BORDER, UiHelper.COLOR_BORDER)
                .set(UiHelper.CSS_RADIUS, "10px")
                .set(UiHelper.CSS_PADDING, "12px 16px")
                .set(UiHelper.CSS_FONT_SIZE, "0.86rem")
                .set(UiHelper.CSS_FONT_WEIGHT, "600")
                .set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);

        HorizontalLayout cards = new HorizontalLayout(
                buildTahap1Card(user, resultBox),
                buildTahap2Card(user, resultBox));
        cards.setWidthFull();
        cards.getStyle().set("gap", "20px").set("flex-wrap", "wrap").set("align-items", "stretch");

        add(buildPageHeader("Izin Sakit & Tindak Lanjut Klinik IT Del",
                "Pilih tahap perizinan sesuai kondisi Anda saat ini.",
                "Kategori: Izin Sakit", UiHelper.COLOR_ROSE_BG, "#be123c"),
                routeBanner, cards, resultBox);
    }

    private VerticalLayout buildTahap1Card(User user, VerticalLayout resultBox) {
        VerticalLayout card = UiHelper.createCard();
        card.setWidth(null);
        card.getStyle().set("flex", "1 1 420px").set("border-top", "4px solid #f59e0b");

        Span step = UiHelper.createPill("TAHAP 1", "#fef3c7", "#b45309");
        H2 heading = new H2("Laporan Sakit Awal");
        heading.getStyle().set(UiHelper.CSS_MARGIN, "4px 0 0 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Paragraph desc = new Paragraph("Untuk kondisi sakit yang baru dirasakan dan belum memiliki surat klinik.");
        desc.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_FONT_SIZE, "0.84rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);

        HorizontalLayout top = new HorizontalLayout(
                UiHelper.createIconBox(VaadinIcon.DOCTOR, "#fef3c7", "#b45309"),
                new VerticalLayout(step, heading, desc));
        top.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        TextArea keluhan = new TextArea("Keluhan / Kondisi Sakit *");
        keluhan.setPlaceholder("Contoh: Demam tinggi dan pusing sejak pagi sehingga perlu berobat ke Klinik Del.");
        keluhan.setWidthFull();
        attachLiveCounter(keluhan, 500, "Demam tinggi dan pusing sejak pagi sehingga perlu berobat ke Klinik Del.");

        TextField sesiMatkul = new TextField("Sesi & Mata Kuliah Hari Ini (opsional)");
        sesiMatkul.setPlaceholder("Contoh: Sesi 1-2 (08.00-10.00) PBO");
        sesiMatkul.setWidthFull();

        TextField dosen = new TextField("Nama Dosen Pengampu Hari Ini (opsional)");
        dosen.setPlaceholder("Contoh: Bapak/Ibu Dosen PBO");
        dosen.setWidthFull();

        ProgressBar loading = new ProgressBar();
        loading.setIndeterminate(true);
        loading.setVisible(false);

        Button submit = new Button("Generate Pesan Sakit Awal", VaadinIcon.MAGIC.create());
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.getStyle().set(UiHelper.CSS_BG, UiHelper.COLOR_PRIMARY);
        submit.addClickListener(e -> {
            LocalDateTime now = LocalDateTime.now();
            String matkulInfo = (sesiMatkul.getValue() + " " + dosen.getValue()).trim();
            submitAndGenerate(user, JenisIzin.SAKIT, keluhan.getValue(),
                    "Laporan sakit awal menuju Klinik IT Del", matkulInfo,
                    now, now.plusHours(6), false, null,
                    "Susun draf laporan sakit awal mahasiswa IT Del untuk berobat ke Klinik Del.",
                    submit, loading, resultBox);
        });

        card.add(top, keluhan, sesiMatkul, dosen, loading, submit);
        return card;
    }

    private VerticalLayout buildTahap2Card(User user, VerticalLayout resultBox) {
        VerticalLayout card = UiHelper.createCard();
        card.setWidth(null);
        card.getStyle().set("flex", "1 1 420px").set("border-top", "4px solid #e11d48");

        Span step = UiHelper.createPill("TAHAP 2 - SURAT KLINIK", UiHelper.COLOR_ROSE_BG, "#be123c");
        H2 heading = new H2("Upload Surat Sakit Klinik Del");
        heading.getStyle().set(UiHelper.CSS_MARGIN, "4px 0 0 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
        Paragraph desc = new Paragraph("Unggah Surat Keterangan Sakit resmi dari Klinik Del untuk melengkapi izin.");
        desc.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_FONT_SIZE, "0.84rem").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED);

        HorizontalLayout top = new HorizontalLayout(
                UiHelper.createIconBox(VaadinIcon.FILE_TEXT, UiHelper.COLOR_ROSE_BG, "#e11d48"),
                new VerticalLayout(step, heading, desc));
        top.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        AtomicReference<String> uploadedPath = new AtomicReference<>();
        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            try {
                String path = fileStorage.store(metadata.fileName(), new ByteArrayInputStream(data), data.length);
                uploadedPath.set(path);
                Notification.show("Surat sakit berhasil diunggah.", 2500, Notification.Position.TOP_CENTER);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/webp", "application/pdf");
        upload.setWidthFull();

        TextField pembina = new TextField("Nama Pembina Asrama Tujuan *");
        pembina.setValue(user.getNamaKontakAsrama() != null ? user.getNamaKontakAsrama() : "");
        pembina.setWidthFull();

        TextField catatanSurat = new TextField("Nomor Surat / Diagnosa & Periode Istirahat *");
        catatanSurat.setPlaceholder("Contoh: Surat Klinik No. 12/KD/2026 - Istirahat 2 hari");
        catatanSurat.setWidthFull();

        TextField dosenMatkul = new TextField("Sesi Mata Kuliah & Dosen Pengampu (opsional)");
        dosenMatkul.setPlaceholder("Contoh: Sesi 1-4 PBO - Bapak/Ibu Dosen");
        dosenMatkul.setWidthFull();

        ProgressBar loading = new ProgressBar();
        loading.setIndeterminate(true);
        loading.setVisible(false);

        Button submit = new Button("Proses Surat & Generate Pesan", VaadinIcon.FILE_PROCESS.create());
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        submit.setWidthFull();
        submit.getStyle().set(UiHelper.CSS_BG, "#e11d48");
        submit.addClickListener(e -> {
            LocalDateTime now = LocalDateTime.now();
            String keperluanText = catatanSurat.getValue().isBlank()
                    ? "Tindak lanjut Surat Keterangan Sakit Klinik IT Del"
                    : catatanSurat.getValue();
            submitAndGenerate(user, JenisIzin.SAKIT, keperluanText,
                    "Tujuan Pembina: " + pembina.getValue(), dosenMatkul.getValue(),
                    now, now.plusDays(1), true, uploadedPath.get(),
                    "Susun draf pesan tindak lanjut dengan lampiran Surat Keterangan Sakit Klinik Del.",
                    submit, loading, resultBox);
        });

        card.add(top, upload, pembina, catatanSurat, dosenMatkul, loading, submit);
        return card;
    }
}