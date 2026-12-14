package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.DrafPesanUseCase;
import org.delcom.ifs25050springbootsopanchat.usecase.PengajuanIzinUseCase;

import java.time.LocalDateTime;
import java.util.List;

@Route(value = "izin/kolaboratif", layout = MainLayout.class)
@PageTitle("Izin Kolaboratif - SopanChat IT Del")
public class IzinKolaboratifView extends AbstractIzinView {

    public IzinKolaboratifView(AuthSession authSession,
                               PengajuanIzinUseCase pengajuanUseCase,
                               DrafPesanUseCase drafUseCase) {
        super(authSession, pengajuanUseCase, drafUseCase);
    }

    @Override
    protected void buildView(User user) {
        VerticalLayout formCard = UiHelper.createCard();
        LocalDateTime start = defaultStart();

        TextField namaKegiatan = new TextField("Nama Kegiatan / Acara *");
        namaKegiatan.setPlaceholder("Contoh: Rapat Koordinasi Panitia Pekan Kreativitas Mahasiswa");
        namaKegiatan.setWidthFull();

        TextField lokasi = new TextField("Lokasi / Area Kolaboratif *");
        lokasi.setPlaceholder("Contoh: Gedung 9 / Open Theater / Selasar Gedung 7");
        lokasi.setWidthFull();

        DateTimePicker mulai = new DateTimePicker("Waktu Mulai *");
        mulai.setValue(start);
        DateTimePicker selesai = new DateTimePicker("Waktu Selesai *");
        selesai.setValue(start.plusHours(2));

        TextArea rincian = new TextArea("Keperluan & Rincian Kegiatan *");
        rincian.setPlaceholder("Contoh: Diskusi kelompok proyek PBO kelas 12IF2 di luar jam perkuliahan.");
        rincian.setWidthFull();
        attachLiveCounter(rincian, 500, "Diskusi dan pengerjaan proyek PBO kelompok di luar jam perkuliahan.");

        ProgressBar loading = new ProgressBar();
        loading.setIndeterminate(true);
        loading.setVisible(false);

        VerticalLayout resultBox = new VerticalLayout();
        resultBox.setPadding(false);
        resultBox.setWidthFull();

        Button submit = new Button("Generate Pesan ke BAAK", VaadinIcon.MAGIC.create());
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.getStyle().set(UiHelper.CSS_BG, UiHelper.COLOR_TEAL);
        submit.addClickListener(e -> {
            String fullKeperluan = namaKegiatan.getValue().isBlank()
                    ? rincian.getValue()
                    : namaKegiatan.getValue() + " - " + rincian.getValue();
            submitAndGenerate(user, JenisIzin.KOLABORATIF, fullKeperluan, lokasi.getValue(), "",
                    mulai.getValue(), selesai.getValue(), false, null,
                    "Susun draf pesan permohonan Izin Kolaboratif resmi kepada BAAK Institut Teknologi Del.",
                    submit, loading, resultBox);
        });

        formCard.add(namaKegiatan, lokasi, buildDateRow(mulai, selesai), rincian, loading, submit);

        VerticalLayout side = new VerticalLayout(
                UiHelper.createInfoSidebarCard("Penerima pesan", VaadinIcon.INSTITUTION, List.of(
                        "BAAK Institut Teknologi Del",
                        "Gunakan formulir ini jika Anda perwakilan kelas atau panitia yang mengajukan izin kolaboratif melalui CIS."),
                        UiHelper.COLOR_WHITE, UiHelper.COLOR_TEAL),
                UiHelper.createInfoSidebarCard("Yang perlu disiapkan", VaadinIcon.LIST, List.of(
                        "- Nama kegiatan dan penanggung jawab.",
                        "- Lokasi serta waktu pelaksanaan.",
                        "- Rincian keperluan kolaboratif."),
                        "#f0fdfa", UiHelper.COLOR_TEAL));
        side.setPadding(false);
        side.setSpacing(true);

        add(buildPageHeader("Permohonan Izin Kolaboratif",
                "Draf pesan formal kegiatan kolaboratif kepada BAAK IT Del.",
                "Kategori: Izin Kolaboratif", "#ccfbf1", "#0f766e"),
                buildTwoColumnLayout(formCard, side), resultBox);
    }
}