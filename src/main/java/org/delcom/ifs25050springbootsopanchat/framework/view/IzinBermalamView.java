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

@Route(value = "izin/bermalam", layout = MainLayout.class)
@PageTitle("Izin Bermalam (IB) - SopanChat IT Del")
public class IzinBermalamView extends AbstractIzinView {

public IzinBermalamView(AuthSession authSession,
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
    kembali.setValue(start.plusDays(2));

    TextField tujuan = new TextField("Tempat Tujuan *");
    tujuan.setPlaceholder("Contoh: Rumah orang tua di Medan / Pematangsiantar");
    tujuan.setWidthFull();

    TextArea keperluan = new TextArea("Keperluan IB *");
    keperluan.setPlaceholder("Contoh: Acara keluarga di akhir pekan / mengurus administrasi pribadi.");
    keperluan.setWidthFull();
    attachLiveCounter(keperluan, 500, "Menghadiri acara keluarga di akhir pekan di rumah orang tua.");

    ProgressBar loading = createLoadingBar();
    VerticalLayout resultBox = createResultBox();

    Button[] submitRef = new Button[1];
    submitRef[0] = createGenerateButton("Generate Pesan Izin Bermalam", UiHelper.COLOR_INDIGO, () ->
            submitAndGenerate(user, JenisIzin.BERMALAM, keperluan.getValue(), tujuan.getValue(), "",
                    berangkat.getValue(), kembali.getValue(), false, null,
                    "Susun draf pesan WhatsApp konfirmasi Izin Bermalam (IB) CIS IT Del.",
                    submitRef[0], loading, resultBox));

    formCard.add(buildDateRow(berangkat, kembali), tujuan, keperluan, loading, submitRef[0]);

    VerticalLayout side = buildSidebar(
            UiHelper.createInfoSidebarCard("Penerima pesan", VaadinIcon.USERS, List.of(
                    "Asrama: " + UiHelper.describeAsramaRoute(user),
                    "Dosen Wali: " + resolveDosenWali(user)),
                    UiHelper.COLOR_WHITE, UiHelper.COLOR_INDIGO),
            UiHelper.createInfoSidebarCard("Perhatian", VaadinIcon.INFO_CIRCLE, List.of(
                    "Pastikan IB sudah diajukan di CIS IT Del. Sertakan tujuan yang jelas dan waktu kembali agar pihak asrama dapat memantau dengan baik."),
                    "#eef2ff", UiHelper.COLOR_INDIGO));

    add(buildPageHeader("Request Konfirmasi Izin Bermalam (IB)",
            "Draf WhatsApp konfirmasi IB sesuai form CIS IT Del.",
            "Kategori: Izin Bermalam (IB)", "#ede9fe", "#5b21b6"),
            buildTwoColumnLayout(formCard, side), resultBox);
}
}