package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import org.delcom.ifs25050springbootsopanchat.adapter.presenter.PengajuanPresenter;
import org.delcom.ifs25050springbootsopanchat.domain.entity.DashboardSummary;
import org.delcom.ifs25050springbootsopanchat.domain.entity.DrafPesanWA;
import org.delcom.ifs25050springbootsopanchat.domain.entity.GeneratedDraft;
import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.StatusIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.exception.DomainException;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IFileStorage;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;
import org.delcom.ifs25050springbootsopanchat.usecase.DrafPesanUseCase;
import org.delcom.ifs25050springbootsopanchat.usecase.PengajuanIzinUseCase;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Dashboard Perizinan | SopanChat IT Del")
public class DashboardView extends VerticalLayout implements BeforeEnterObserver {
    private static final String STYLE_BORDER_RADIUS = "border-radius";
    private static final String LABEL_HAPUS = "Hapus";

    private final AuthSession authSession;
    private final PengajuanIzinUseCase pengajuanUseCase;
    private final DrafPesanUseCase drafUseCase;
    private final IFileStorage fileStorage;

    private final HorizontalLayout summaryRow = new HorizontalLayout();
    private final Grid<PengajuanIzin> grid = new Grid<>(PengajuanIzin.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<JenisIzin> filterJenis = new ComboBox<>();
    private final ComboBox<String> sortBox = new ComboBox<>();

    public DashboardView(AuthSession authSession,
                         PengajuanIzinUseCase pengajuanUseCase,
                         DrafPesanUseCase drafUseCase,
                         IFileStorage fileStorage) {
        this.authSession = authSession;
        this.pengajuanUseCase = pengajuanUseCase;
        this.drafUseCase = drafUseCase;
        this.fileStorage = fileStorage;

        setSizeFull();
        setPadding(true);
        getElement().setAttribute("role", "main");

        summaryRow.setWidthFull();
        configureToolbar();
        configureGrid();
        add(summaryRow, buildToolbar(), grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!authSession.isLoggedIn()) {
            event.forwardTo(LoginView.class);
            return;
        }
        refreshData();
    }

    private void configureToolbar() {
        searchField.setPlaceholder("Cari keperluan / lokasi...");
        searchField.setClearButtonVisible(true);
        searchField.addValueChangeListener(e -> refreshData());

        filterJenis.setPlaceholder("Semua Jenis Izin");
        filterJenis.setItems(JenisIzin.values());
        filterJenis.setItemLabelGenerator(JenisIzin::getLabel);
        filterJenis.setClearButtonVisible(true);
        filterJenis.addValueChangeListener(e -> refreshData());

        sortBox.setItems("Terbaru di atas", "Terlama di atas");
        sortBox.setValue("Terbaru di atas");
        sortBox.addValueChangeListener(e -> refreshData());
    }

    private HorizontalLayout buildToolbar() {
        Button addBtn = new Button("Tambah Pengajuan", e -> openFormDialog(null));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout bar = new HorizontalLayout(searchField, filterJenis, sortBox, addBtn);
        bar.setWidthFull();
        bar.expand(searchField);
        return bar;
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(i -> i.getJenisIzin().getLabel()).setHeader("Jenis Izin").setAutoWidth(true);
        grid.addColumn(PengajuanIzin::getKeperluan).setHeader("Keperluan").setFlexGrow(2);
        grid.addColumn(PengajuanPresenter::formatJadwal).setHeader("Jadwal").setAutoWidth(true);
        grid.addComponentColumn(i -> {
            Span badge = new Span(i.getStatus().name());
            badge.getElement().getThemeList().add(PengajuanPresenter.statusTheme(i.getStatus()));
            return badge;
        }).setHeader("Status").setAutoWidth(true);

        grid.addComponentColumn(i -> {
            if (i.getProofPath() == null || i.getProofPath().isBlank()) {
                return new Span("-");
            }
            Image thumb = new Image(i.getProofPath(), "Bukti");
            thumb.setWidth("42px");
            thumb.setHeight("42px");
            thumb.getStyle().set("object-fit", "cover").set(STYLE_BORDER_RADIUS, "6px").set("cursor", "pointer");
            thumb.addClickListener(e -> new ImagePreviewDialog(i.getProofPath(), "Bukti Pengajuan").open());
            return thumb;
        }).setHeader("Bukti").setAutoWidth(true);

        grid.addComponentColumn(i -> {
            Button aiBtn = new Button("Generate AI", e -> openAiDialog(i));
            aiBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);

            Button draftsBtn = new Button("Draf WA", e -> openDraftsDialog(i));
            draftsBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);

            Button editBtn = new Button("Edit", e -> openFormDialog(i));
            editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);

            Button delBtn = new Button(LABEL_HAPUS, e -> confirmDelete(i));
            delBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);

            return new HorizontalLayout(aiBtn, draftsBtn, editBtn, delBtn);
        }).setHeader("Aksi").setAutoWidth(true);
    }

    private void refreshData() {
        User user = authSession.getCurrentUser().orElse(null);
        if (user == null) {
            return;
        }
        DashboardSummary summary = pengajuanUseCase.getSummary(user.getId());
        summaryRow.removeAll();
        summaryRow.add(
                summaryCard("Total Pengajuan", String.valueOf(summary.totalPengajuan()), "#1e3a8a"),
                summaryCard("Total Draf WA", String.valueOf(summary.totalDrafWA()), "#065f46"),
                summaryCard("Izin Aktif/Disetujui", String.valueOf(summary.totalIzinDiajukan()), "#7c2d12"),
                summaryCard("Dengan Bukti/Surat", String.valueOf(summary.totalDenganBukti()), "#4c1d95")
        );

        boolean newest = !"Terlama di atas".equals(sortBox.getValue());
        List<PengajuanIzin> rows = pengajuanUseCase.listByUser(
                user.getId(), searchField.getValue(), filterJenis.getValue(), newest);
        grid.setItems(rows);
    }

    private Div summaryCard(String label, String value, String accentColor) {
        Div card = new Div();
        card.getStyle()
                .set("flex", "1")
                .set("padding", "16px")
                .set(STYLE_BORDER_RADIUS, "10px")
                .set("background", "#f8fafc")
                .set("border", "1px solid #cbd5e1")
                .set("border-top", "4px solid " + accentColor);
        Span title = new Span(label);
        title.getStyle().set("display", "block").set("font-size", "0.85rem").set("color", "#334155");
        Span num = new Span(value);
        num.getStyle().set("font-size", "1.6rem").set("font-weight", "700").set("color", "#0f172a");
        card.add(title, num);
        return card;
    }

    private void openFormDialog(PengajuanIzin existing) {
        User user = authSession.getCurrentUser().orElseThrow();
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(existing == null ? "Tambah Pengajuan Izin" : "Edit Pengajuan Izin");
        dialog.setWidth("540px");

        ComboBox<JenisIzin> jenisField = new ComboBox<>("Jenis Izin");
        jenisField.setItems(JenisIzin.values());
        jenisField.setItemLabelGenerator(JenisIzin::getLabel);
        jenisField.setWidthFull();

        TextArea keperluanField = new TextArea("Keperluan / Keluhan");
        keperluanField.setWidthFull();

        TextField detailField = new TextField("Detail Lokasi / Tujuan / Ruangan / Nomor Surat");
        detailField.setWidthFull();

        TextField matkulField = new TextField("Mata Kuliah Terdampak (opsional)");
        matkulField.setWidthFull();

        DateTimePicker mulaiField = new DateTimePicker("Tanggal & Jam Mulai");
        mulaiField.setWidthFull();

        DateTimePicker selesaiField = new DateTimePicker("Tanggal & Jam Selesai");
        selesaiField.setWidthFull();

        Checkbox suratKlinik = new Checkbox("Melampirkan Surat Keterangan Sakit Klinik Del");

        ComboBox<StatusIzin> statusField = new ComboBox<>("Status");
        statusField.setItems(StatusIzin.values());
        statusField.setWidthFull();

        populateFormFields(existing, jenisField, keperluanField, detailField, matkulField,
                mulaiField, selesaiField, suratKlinik, statusField);

        AtomicReference<String> uploadedPath = new AtomicReference<>(existing != null ? existing.getProofPath() : null);
        Upload upload = createProofUpload(uploadedPath);

        Button saveBtn = new Button("Simpan", e -> handleSavePengajuan(
                dialog, existing, user, jenisField, keperluanField, detailField, matkulField,
                mulaiField, selesaiField, suratKlinik, statusField, uploadedPath.get()));
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        VerticalLayout form = new VerticalLayout(jenisField, keperluanField, detailField, matkulField,
                mulaiField, selesaiField, suratKlinik, statusField, upload);
        dialog.add(form);
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), saveBtn);
        dialog.open();
    }

    private void populateFormFields(PengajuanIzin existing,
                                    ComboBox<JenisIzin> jenisField,
                                    TextArea keperluanField,
                                    TextField detailField,
                                    TextField matkulField,
                                    DateTimePicker mulaiField,
                                    DateTimePicker selesaiField,
                                    Checkbox suratKlinik,
                                    ComboBox<StatusIzin> statusField) {
        if (existing == null) {
            jenisField.setValue(JenisIzin.KELUAR);
            statusField.setValue(StatusIzin.DRAFT);
            return;
        }
        jenisField.setValue(existing.getJenisIzin());
        keperluanField.setValue(existing.getKeperluan());
        if (existing.getDetailSpesifik() != null) {
            detailField.setValue(existing.getDetailSpesifik());
        }
        if (existing.getMataKuliahTerdampak() != null) {
            matkulField.setValue(existing.getMataKuliahTerdampak());
        }
        mulaiField.setValue(existing.getTanggalMulai());
        selesaiField.setValue(existing.getTanggalSelesai());
        suratKlinik.setValue(existing.isAdaSuratKlinik());
        statusField.setValue(existing.getStatus());
    }

    private Upload createProofUpload(AtomicReference<String> uploadedPath) {
        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            try {
                String path = fileStorage.store(metadata.fileName(), new ByteArrayInputStream(data), data.length);
                uploadedPath.set(path);
                Notification.show("Bukti berhasil diunggah.", 2500, Notification.Position.TOP_CENTER);
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/webp", "application/pdf");
        return upload;
    }

    private void handleSavePengajuan(Dialog dialog,
                                     PengajuanIzin existing,
                                     User user,
                                     ComboBox<JenisIzin> jenisField,
                                     TextArea keperluanField,
                                     TextField detailField,
                                     TextField matkulField,
                                     DateTimePicker mulaiField,
                                     DateTimePicker selesaiField,
                                     Checkbox suratKlinik,
                                     ComboBox<StatusIzin> statusField,
                                     String proofPath) {
        try {
            if (existing == null) {
                pengajuanUseCase.create(user.getId(), jenisField.getValue(), keperluanField.getValue(),
                        detailField.getValue(), matkulField.getValue(), mulaiField.getValue(),
                        selesaiField.getValue(), suratKlinik.getValue(), statusField.getValue(), proofPath);
            } else {
                pengajuanUseCase.update(existing.getId(), user.getId(), jenisField.getValue(), keperluanField.getValue(),
                        detailField.getValue(), matkulField.getValue(), mulaiField.getValue(),
                        selesaiField.getValue(), suratKlinik.getValue(), statusField.getValue(), proofPath);
            }
            dialog.close();
            refreshData();
        } catch (DomainException ex) {
            Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
        }
    }

    private void openAiDialog(PengajuanIzin pengajuan) {
        User user = authSession.getCurrentUser().orElseThrow();
        UI ui = UI.getCurrent();

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Generate Draf Pesan WA dengan AI");
        dialog.setWidth("680px");

        TextArea promptField = new TextArea("Instruksi Tambahan untuk AI");
        promptField.setWidthFull();
        promptField.setValue("Buat pesan WhatsApp yang sangat sopan, jelas, dan sesuai hierarki CIS IT Del.");

        ProgressBar loading = new ProgressBar();
        loading.setIndeterminate(true);
        loading.setVisible(false);

        VerticalLayout previewBox = new VerticalLayout();
        previewBox.setPadding(false);

        AtomicReference<List<GeneratedDraft>> latestPreview = new AtomicReference<>(List.of());
        Button applyBtn = new Button("Terapkan & Simpan Draf", e -> {
            try {
                drafUseCase.saveGeneratedDrafts(pengajuan.getId(), user.getId(), latestPreview.get(), "AI Generator");
                Notification.show("Draf AI berhasil disimpan!", 3000, Notification.Position.TOP_CENTER);
                dialog.close();
                refreshData();
            } catch (DomainException ex) {
                Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_CENTER);
            }
        });
        applyBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        applyBtn.setEnabled(false);

        Button generateBtn = new Button("Generate Preview AI", e -> {
            loading.setVisible(true);
            applyBtn.setEnabled(false);
            previewBox.removeAll();
            String prompt = promptField.getValue();

            CompletableFuture.supplyAsync(() -> drafUseCase.previewWithAi(user, pengajuan, prompt))
                    .whenComplete((drafts, err) -> ui.access(() -> {
                        loading.setVisible(false);
                        if (err != null) {
                            Throwable root = err.getCause() != null ? err.getCause() : err;
                            Notification.show("Gagal Generate AI: " + root.getMessage(), 4000, Notification.Position.TOP_CENTER);
                            return;
                        }
                        latestPreview.set(drafts);
                        applyBtn.setEnabled(!drafts.isEmpty());
                        for (GeneratedDraft d : drafts) {
                            VerticalLayout item = new VerticalLayout();
                            item.getStyle().set("border", "1px solid #cbd5e1").set(STYLE_BORDER_RADIUS, "8px").set("padding", "12px");
                            item.add(new H3(d.tujuanPenerima() + " - " + d.subjek()));
                            TextArea area = new TextArea("Pratinjau Isi Pesan");
                            area.setWidthFull();
                            area.setValue(d.isiPesan());
                            area.setReadOnly(true);
                            item.add(area, new Paragraph("Catatan etika: " + d.catatanEtika()));
                            previewBox.add(item);
                        }
                    }));
        });
        generateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.add(new VerticalLayout(promptField, generateBtn, loading, previewBox));
        dialog.getFooter().add(new Button("Tutup", e -> dialog.close()), applyBtn);
        dialog.open();
    }

    private void openDraftsDialog(PengajuanIzin pengajuan) {
        User user = authSession.getCurrentUser().orElseThrow();
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Draf Pesan WA Tersimpan");
        dialog.setWidth("680px");

        VerticalLayout listLayout = new VerticalLayout();
        List<DrafPesanWA> drafts = drafUseCase.listByPengajuan(pengajuan.getId());
        if (drafts.isEmpty()) {
            listLayout.add(new Paragraph("Belum ada draf tersimpan. Klik Generate AI untuk membuat draf."));
        } else {
            for (DrafPesanWA draf : drafts) {
                TextArea editor = new TextArea(draf.getRingkasanTujuan() + " (" + draf.getSumberGenerator() + ")");
                editor.setWidthFull();
                editor.setValue(draf.formatSiapSalin());

                Button updateBtn = new Button("Simpan Edit", e -> {
                    drafUseCase.updateIsiPesan(draf.getId(), user.getId(), editor.getValue());
                    Notification.show("Draf diperbarui.", 2500, Notification.Position.TOP_CENTER);
                });
                Anchor waLink = new Anchor(PengajuanPresenter.buildWhatsAppUrl(draf.formatSiapSalin()), "Buka WhatsApp");
                waLink.setTarget("_blank");

                Button delBtn = new Button(LABEL_HAPUS, e -> {
                    drafUseCase.deleteDraf(draf.getId(), user.getId());
                    dialog.close();
                    refreshData();
                });
                delBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
                listLayout.add(editor, new HorizontalLayout(updateBtn, waLink, delBtn));
            }
        }
        dialog.add(listLayout);
        dialog.getFooter().add(new Button("Tutup", e -> dialog.close()));
        dialog.open();
    }

    private void confirmDelete(PengajuanIzin pengajuan) {
        User user = authSession.getCurrentUser().orElseThrow();
        Dialog confirm = new Dialog();
        confirm.setHeaderTitle("Konfirmasi Hapus Pengajuan");
        confirm.add(new Paragraph("Hapus pengajuan \"" + pengajuan.getKeperluan() + "\" beserta seluruh draf WA terkait?"));

        Button cancelBtn = new Button("Batal", e -> confirm.close());
        Button deleteBtn = new Button(LABEL_HAPUS, e -> {
            pengajuanUseCase.delete(pengajuan.getId(), user.getId());
            confirm.close();
            refreshData();
        });
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        confirm.getFooter().add(cancelBtn, deleteBtn);
        confirm.open();
    }
}