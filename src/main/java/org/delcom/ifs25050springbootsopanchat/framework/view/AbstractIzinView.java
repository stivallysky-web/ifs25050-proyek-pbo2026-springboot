package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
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
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import org.delcom.ifs25050springbootsopanchat.domain.entity.DrafPesanWA;
import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.StatusIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.exception.DomainException;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.DrafPesanUseCase;
import org.delcom.ifs25050springbootsopanchat.usecase.PengajuanIzinUseCase;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public abstract class AbstractIzinView extends VerticalLayout implements BeforeEnterObserver {
protected final AuthSession authSession;
protected final PengajuanIzinUseCase pengajuanUseCase;
protected final DrafPesanUseCase drafUseCase;

protected AbstractIzinView(AuthSession authSession,
                           PengajuanIzinUseCase pengajuanUseCase,
                           DrafPesanUseCase drafUseCase) {
    this.authSession = authSession;
    this.pengajuanUseCase = pengajuanUseCase;
    this.drafUseCase = drafUseCase;
    setWidthFull();
    setPadding(true);
    setSpacing(true);
    addClassName("sc-page-enter");
    getElement().setAttribute("role", "main");
    getStyle().set("max-width", "1140px").set(UiHelper.CSS_MARGIN, "0 auto");
}

@Override
public void beforeEnter(BeforeEnterEvent event) {
    if (!authSession.isLoggedIn()) {
        event.forwardTo(LoginView.class);
        return;
    }
    removeAll();
    buildView(authSession.getCurrentUser().orElseThrow());
}

protected abstract void buildView(User user);

protected void attachLiveCounter(TextArea area, int maxLen, String sampleText) {
    area.setMaxLength(maxLen);
    area.setValueChangeMode(ValueChangeMode.EAGER);
    area.setHelperText("0 / " + maxLen + " karakter");
    area.addValueChangeListener(e -> {
        int len = e.getValue() != null ? e.getValue().length() : 0;
        area.setHelperText(len + " / " + maxLen + " karakter");
    });
    if (sampleText != null && !sampleText.isBlank()) {
        Button fillBtn = new Button("Gunakan contoh kalimat", VaadinIcon.MAGIC.create(), e -> area.setValue(sampleText));
        fillBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
        fillBtn.getStyle().set(UiHelper.CSS_FONT_SIZE, "0.78rem");
        area.setSuffixComponent(fillBtn);
    }
}

protected HorizontalLayout buildPageHeader(String title, String subtitle, String pillText, String pillBg, String pillFg) {
    H2 h2 = new H2(title);
    h2.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK).set(UiHelper.CSS_FONT_SIZE, "1.45rem");
    Paragraph p = new Paragraph(subtitle);
    p.getStyle().set(UiHelper.CSS_MARGIN, "4px 0 0 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED).set(UiHelper.CSS_FONT_SIZE, "0.88rem");
    VerticalLayout left = new VerticalLayout(h2, p);
    left.setPadding(false);
    left.setSpacing(false);

    Span pill = UiHelper.createPill(pillText, pillBg, pillFg);
    HorizontalLayout header = new HorizontalLayout(left, pill);
    header.setWidthFull();
    header.expand(left);
    header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
    header.getStyle().set(UiHelper.CSS_FLEX_WRAP, "wrap");
    return header;
}

protected HorizontalLayout buildTwoColumnLayout(Component mainForm, Component sidePanel) {
    mainForm.getElement().getStyle().set("flex", "2 1 500px");
    sidePanel.getElement().getStyle().set("flex", "1 1 280px");
    HorizontalLayout row = new HorizontalLayout(mainForm, sidePanel);
    row.setWidthFull();
    row.getStyle().set("gap", "20px").set(UiHelper.CSS_FLEX_WRAP, "wrap").set("align-items", "flex-start");
    return row;
}

protected HorizontalLayout buildDateRow(Component start, Component end) {
    start.getElement().getStyle().set("flex", "1 1 220px");
    end.getElement().getStyle().set("flex", "1 1 220px");
    HorizontalLayout row = new HorizontalLayout(start, end);
    row.setWidthFull();
    row.getStyle().set(UiHelper.CSS_FLEX_WRAP, "wrap");
    return row;
}

protected static LocalDateTime defaultStart() {
    return LocalDateTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0);
}

protected static ProgressBar createLoadingBar() {
    ProgressBar loading = new ProgressBar();
    loading.setIndeterminate(true);
    loading.setVisible(false);
    return loading;
}

protected static VerticalLayout createResultBox() {
    VerticalLayout box = new VerticalLayout();
    box.setPadding(false);
    box.setWidthFull();
    return box;
}

protected static Button createGenerateButton(String label, String bgColor, Runnable action) {
    Button btn = new Button(label, VaadinIcon.MAGIC.create());
    btn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
    btn.setWidthFull();
    btn.getStyle().set(UiHelper.CSS_BG, bgColor);
    btn.addClickListener(e -> action.run());
    return btn;
}

protected static VerticalLayout buildSidebar(Component... cards) {
    VerticalLayout side = new VerticalLayout(cards);
    side.setPadding(false);
    side.setSpacing(true);
    return side;
}

protected static String resolveDosenWali(User user) {
    String wali = user.getNamaDosenWali();
    return (wali != null && !wali.isBlank()) ? wali : "Dosen Wali";
}

protected void submitAndGenerate(User user, JenisIzin jenis, String keperluan, String detail,
                                 String matkul, LocalDateTime mulai, LocalDateTime selesai,
                                 boolean adaSuratKlinik, String proofPath, String prompt,
                                 Button triggerBtn, ProgressBar loading, VerticalLayout resultBox) {
    UI ui = UI.getCurrent();
    try {
        PengajuanIzin saved = pengajuanUseCase.create(
                user.getId(), jenis, keperluan, detail, matkul,
                mulai, selesai, adaSuratKlinik, StatusIzin.DIAJUKAN, proofPath);

        triggerBtn.setEnabled(false);
        triggerBtn.addClassName("sc-btn-action");
        loading.setVisible(true);
        resultBox.removeAll();

        CompletableFuture.supplyAsync(() -> drafUseCase.previewWithAi(user, saved, prompt))
                .whenComplete((generated, err) -> ui.access(() -> {
                    loading.setVisible(false);
                    triggerBtn.setEnabled(true);
                    if (err != null) {
                        Throwable cause = err.getCause() != null ? err.getCause() : err;
                        Notification.show("Gagal membuat draf AI: " + cause.getMessage(),
                                4000, Notification.Position.TOP_CENTER);
                        return;
                    }
                    List<DrafPesanWA> savedDrafts = drafUseCase.saveGeneratedDrafts(
                            saved.getId(), user.getId(), generated, "AI Generator");
                    UiHelper.renderDraftResults(resultBox, savedDrafts);
                    Notification.show("Pengajuan & draf pesan WA berhasil dibuat!",
                            3000, Notification.Position.TOP_CENTER);
                }));
    } catch (DomainException ex) {
        Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
    }
}
}