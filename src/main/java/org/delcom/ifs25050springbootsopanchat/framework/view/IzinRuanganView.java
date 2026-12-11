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

@Route(value = "izin/ruangan", layout = MainLayout.class)
@PageTitle("Izin Ruangan - SopanChat IT Del")
public class IzinRuanganView extends AbstractIzinView {

    public IzinRuanganView(AuthSession authSession,
                           PengajuanIzinUseCase pengajuanUseCase,
                           DrafPesanUseCase drafUseCase) {
        super(authSession, pengajuanUseCase, drafUseCase);
    }

    @Override
    protected void buildView(User user) {
        VerticalLayout formCard = UiHelper.createCard();
        LocalDateTime start = defaultStart();

        TextField kodeRuangan = new TextField("Nama / Kode Ruangan *");
        kodeRuangan.setPlaceholder("Contoh: GD 722 / Auditorium / Ruang Rapat Gedung 5");
        kodeRuangan.setWidthFull();

        DateTimePicker mulai = new DateTimePicker("Waktu Mulai Peminjaman *");
        mulai.setValue(start);
        DateTimePicker selesai = new DateTimePicker("Waktu Selesai Peminjaman *");
        selesai.setValue(start.plusHours(2));

        TextArea keperluan = new TextArea("Keperluan Peminjaman Ruangan *");
        keperluan.setPlaceholder("Contoh: Kuliah pengganti / presentasi proyek kelompok kelas 12IF1.");
        keperluan.setWidthFull();
        attachLiveCounter(keperluan, 500, "Presentasi proyek kelompok dan latihan bersama kelas.");

        ProgressBar loading = new ProgressBar();
        loading.setIndeterminate(true);
        loading.setVisible(false);

        VerticalLayout resultBox = new VerticalLayout();
        resultBox.setPadding(false);
        resultBox.setWidthFull();

        Button submit = new Button("Generate Pesan Peminjaman Ruangan", VaadinIcon.MAGIC.create());
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.getStyle().set(UiHelper.CSS_BG, UiHelper.COLOR_PRIMARY);
        submit.addClickListener(e -> submitAndGenerate(
                user, JenisIzin.RUANGAN, keperluan.getValue(), kodeRuangan.getValue(), "",
                mulai.getValue(), selesai.getValue(), false, null,
                "Susun draf pesan permohonan peminjaman ruangan kampus kepada BAAK Institut Teknologi Del.",
                submit, loading, resultBox));

        formCard.add(kodeRuangan, buildDateRow(mulai, selesai), keperluan, loading, submit);

        VerticalLayout side = new VerticalLayout(
                UiHelper.createInfoSidebarCard("Penerima pesan", VaadinIcon.INSTITUTION, List.of(
                        "BAAK Institut Teknologi Del",
                        "Sertakan kode ruangan yang benar agar BAAK mudah memverifikasi ketersediaan."),
                        UiHelper.COLOR_WHITE, UiHelper.COLOR_PRIMARY),
                UiHelper.createInfoSidebarCard("Sebelum mengajukan", VaadinIcon.CLOCK, List.of(
                        "- Cek jadwal ruangan di CIS.",
                        "- Pastikan waktu tidak bentrok.",
                        "- Ajukan beberapa hari sebelumnya."),
                        "#eff6ff", UiHelper.COLOR_PRIMARY));
        side.setPadding(false);
        side.setSpacing(true);

        add(buildPageHeader("Permohonan Izin Ruangan",
                "Draf pesan formal peminjaman ruangan kampus kepada BAAK IT Del.",
                "Kategori: Izin Ruangan", "#dbeafe", "#1d4ed8"),
                buildTwoColumnLayout(formCard, side), resultBox);
    }
}