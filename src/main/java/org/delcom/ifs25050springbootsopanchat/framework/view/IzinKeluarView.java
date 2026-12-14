package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.button.Button;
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

@Route(value = "izin/keluar", layout = MainLayout.class)
@PageTitle("Izin Keluar (IK) - SopanChat IT Del")
public class IzinKeluarView extends AbstractIzinView {

public IzinKeluarView(AuthSession authSession,
                      PengajuanIzinUseCase pengajuanUseCase,
                      DrafPesanUseCase drafUseCase) {
    super(authSession, pengajuanUseCase, drafUseCase);
}

@Override
protected void buildView(User user) {
    VerticalLayout formCard = UiHelper.createCard();
    LocalDateTime start = defaultStart();

    DateTimePicker berangkat = new DateTimePicker("Rencana Berangkat *");
    berangkat.setValue(start);
    DateTimePicker kembali = new DateTimePicker("Rencana Kembali *");
    kembali.setValue(start.plusHours(2));

    TextArea keperluan = new TextArea("Keperluan IK *");
    keperluan.setPlaceholder("Contoh: Memperbaiki laptop/HP di Balige atau membeli kebutuhan perkuliahan.");
    keperluan.setWidthFull();
    attachLiveCounter(keperluan, 500, "Membeli perlengkapan praktikum dan kebutuhan kuliah di Balige.");

    TextField matkul = new TextField("Mata Kuliah & Dosen Terdampak (jika ada)");
    matkul.setPlaceholder("Contoh: Jaringan Komputer (10S2001) - Bapak/Ibu Dosen");
    matkul.setWidthFull();

    ProgressBar loading = createLoadingBar();
    VerticalLayout resultBox = createResultBox();

    Button[] submitRef = new Button[1];
    submitRef[0] = createGenerateButton("Generate Pesan Izin Keluar", UiHelper.COLOR_PRIMARY, () ->
            submitAndGenerate(user, JenisIzin.KELUAR, keperluan.getValue(), "Izin Keluar (IK) CIS IT Del",
                    matkul.getValue(), berangkat.getValue(), kembali.getValue(), false, null,
                    "Susun draf pesan WhatsApp konfirmasi Izin Keluar (IK) CIS IT Del.",
                    submitRef[0], loading, resultBox));

    formCard.add(buildDateRow(berangkat, kembali), keperluan, matkul, loading, submitRef[0]);

    VerticalLayout side = buildSidebar(
            UiHelper.createInfoSidebarCard("Penerima pesan", VaadinIcon.USERS, List.of(
                    "Asrama: " + UiHelper.describeAsramaRoute(user),
                    "Dosen Wali: " + resolveDosenWali(user),
                    "Dosen Mata Kuliah: sesuai isian (bila ada)"),
                    UiHelper.COLOR_WHITE, UiHelper.COLOR_PRIMARY),
            UiHelper.createInfoSidebarCard("Tips IK", VaadinIcon.LIGHTBULB, List.of(
                    "- Ajukan IK di CIS sebelum berangkat.",
                    "- Cantumkan waktu kembali yang realistis.",
                    "- Beri tahu dosen terdampak lebih awal."),
                    "#f0f9ff", UiHelper.COLOR_PRIMARY));

    add(buildPageHeader("Request Konfirmasi Izin Keluar (IK)",
            "Draf WhatsApp konfirmasi pengajuan IK CIS kepada pihak terkait.",
            "Kategori: Izin Keluar (IK)", "#fef3c7", "#b45309"),
            buildTwoColumnLayout(formCard, side), resultBox);
}
}