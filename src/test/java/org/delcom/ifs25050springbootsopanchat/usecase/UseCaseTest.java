package org.delcom.ifs25050springbootsopanchat.usecase;

import org.delcom.ifs25050springbootsopanchat.adapter.ai.InMemorySopanChatAiService;
import org.delcom.ifs25050springbootsopanchat.adapter.repository.InMemoryDrafPesanRepository;
import org.delcom.ifs25050springbootsopanchat.adapter.repository.InMemoryPengajuanIzinRepository;
import org.delcom.ifs25050springbootsopanchat.adapter.repository.InMemoryUserRepository;
import org.delcom.ifs25050springbootsopanchat.domain.entity.*;
import org.delcom.ifs25050springbootsopanchat.domain.exception.EntityNotFoundException;
import org.delcom.ifs25050springbootsopanchat.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UseCaseTest {
    private InMemoryUserRepository userRepo;
    private InMemoryPengajuanIzinRepository pengajuanRepo;
    private InMemoryDrafPesanRepository drafRepo;
    private AuthUseCase authUseCase;
    private PengajuanIzinUseCase pengajuanUseCase;
    private DrafPesanUseCase drafUseCase;

    @BeforeEach
    void setUp() {
        userRepo = new InMemoryUserRepository();
        pengajuanRepo = new InMemoryPengajuanIzinRepository();
        drafRepo = new InMemoryDrafPesanRepository();
        authUseCase = new AuthUseCase(userRepo);
        pengajuanUseCase = new PengajuanIzinUseCase(pengajuanRepo, drafRepo);
        drafUseCase = new DrafPesanUseCase(drafRepo, new InMemorySopanChatAiService());
    }

    @Test
    void testPasswordHasher() {
        String hash = PasswordHasher.hash("Rahasia123");
        assertTrue(PasswordHasher.matches("Rahasia123", hash));
        assertFalse(PasswordHasher.matches("Salah123", hash));
        assertFalse(PasswordHasher.matches(null, hash));
        assertFalse(PasswordHasher.matches("Rahasia123", null));
        assertFalse(PasswordHasher.matches("Rahasia123", "  "));
    }

    @Test
    void testAuthUseCaseFullLifecycleAndBranches() {
        assertThrows(ValidationException.class, () ->
                authUseCase.register(null, "Nama", "12345678", TipeMahasiswa.MABA, null, null, null, null, null, null));
        assertThrows(ValidationException.class, () ->
                authUseCase.register("", "Nama", "12345678", TipeMahasiswa.MABA, null, null, null, null, null, null));
        assertThrows(ValidationException.class, () ->
                authUseCase.register("11S25050", "", "12345678", TipeMahasiswa.MABA, null, null, null, null, null, null));
        assertThrows(ValidationException.class, () ->
                authUseCase.register("11S25050", "Nama", null, TipeMahasiswa.MABA, null, null, null, null, null, null));
        assertThrows(ValidationException.class, () ->
                authUseCase.register("11S25050", "Nama", "123", TipeMahasiswa.MABA, null, null, null, null, null, null));

        User u = authUseCase.register("11S25050", "Stivent", "Password123",
                null, null, "12S", "Pniel", "101", "Pak Roy", "Ibu Eka");
        assertEquals(Role.USER, u.getRole());
        assertEquals(TipeMahasiswa.REGULER, u.getTipeMahasiswa());

        assertThrows(ValidationException.class, () ->
                authUseCase.register("11S25050", "Dup", "Password123", TipeMahasiswa.MABA, "", "", "", "", "", ""));

        assertEquals(u.getId(), authUseCase.login("11S25050", "Password123").getId());
        assertThrows(ValidationException.class, () -> authUseCase.login("", "Password123"));
        assertThrows(ValidationException.class, () -> authUseCase.login("11S25050", ""));
        assertThrows(ValidationException.class, () -> authUseCase.login("unknown", "Password123"));
        assertThrows(ValidationException.class, () -> authUseCase.login("11S25050", "WrongPass123"));

        User partial = authUseCase.updateProfile(u.getId(), "Stivent A", "",
                null, "IF", "12S", "Pniel", "101", "Pak Roy", "Ibu Eka", "  ");
        assertEquals("Stivent A", partial.getFullName());

        User updated = authUseCase.updateProfile(u.getId(), "Stivent Updated", "NewPass1234",
                TipeMahasiswa.MABA, "IF", "12S", "Silo", "202", "Bang Andi", "Ibu Eka", "/uploads/pic.png");
        assertEquals("Stivent Updated", updated.getFullName());
        assertEquals("/uploads/pic.png", updated.getPhotoPath());
        assertNotNull(authUseCase.login("11S25050", "NewPass1234"));

        assertThrows(ValidationException.class, () ->
                authUseCase.updateProfile(u.getId(), "", null, null, "", "", "", "", "", "", null));
        assertThrows(ValidationException.class, () ->
                authUseCase.updateProfile(u.getId(), "Nama", "short", null, "", "", "", "", "", "", null));
        assertThrows(EntityNotFoundException.class, () -> authUseCase.findByIdOrThrow(999));

        User admin1 = authUseCase.seedRootAdmin("admin", "AdminPass123", "Admin");
        User admin2 = authUseCase.seedRootAdmin("admin", "AdminPass123", "Admin");
        assertEquals(admin1.getId(), admin2.getId());
        assertEquals(2, authUseCase.listAllUsers().size());

        userRepo.deleteById(admin1.getId());
        assertTrue(userRepo.findById(admin1.getId()).isEmpty());
    }

    @Test
    void testPengajuanAndDrafUseCaseFullLifecycleAndBranches() {
        User u = authUseCase.register("11S25050", "Stivent", "Password123",
                TipeMahasiswa.REGULER, "IF", "12S", "Pniel", "101", "Pak Roy", "Ibu Eka");
        LocalDateTime t1 = LocalDateTime.of(2026, 12, 8, 8, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 12, 8, 12, 0);

        assertThrows(ValidationException.class, () ->
                pengajuanUseCase.create(u.getId(), null, "Alasan", "", "", t1, t2, false, StatusIzin.DRAFT, null));
        assertThrows(ValidationException.class, () ->
                pengajuanUseCase.create(u.getId(), JenisIzin.KELUAR, null, "", "", t1, t2, false, StatusIzin.DRAFT, null));
        assertThrows(ValidationException.class, () ->
                pengajuanUseCase.create(u.getId(), JenisIzin.KELUAR, " ", "", "", t1, t2, false, StatusIzin.DRAFT, null));
        assertThrows(ValidationException.class, () ->
                pengajuanUseCase.create(u.getId(), JenisIzin.KELUAR, "Alasan", "", "", t2, t1, false, StatusIzin.DRAFT, null));

        // Create with null dates, null status, blank proofPath, null detail
        PengajuanIzin p = pengajuanUseCase.create(u.getId(), JenisIzin.KELUAR, "Beli alat PBO",
                null, null, null, null, false, null, "  ");
        p.setDetailSpesifik(null);
        p.setProofPath("  ");
        pengajuanRepo.save(p);
        assertTrue(pengajuanUseCase.listByUser(u.getId(), "xyz", null, true).isEmpty());

        // Create with dates + proof + DISETUJUI
        PengajuanIzin p2 = pengajuanUseCase.create(u.getId(), JenisIzin.SAKIT, "Demam tinggi",
                "Klinik Del", "PBO", t1, null, true, StatusIzin.DISETUJUI, "/uploads/surat.png");

        // Create DRAFT with null proofPath for getSummary branches (lines 108 & 111)
        PengajuanIzin p3 = pengajuanUseCase.create(u.getId(), JenisIzin.RUANGAN, "Rapat",
                "GD 512", "", t1, t2, false, StatusIzin.DRAFT, null);

        // Update with null status and null proofPath
        pengajuanUseCase.update(p.getId(), u.getId(), JenisIzin.BERMALAM,
                "Acara keluarga", "Medan", "", t1, t2, false, null, null);
        // Update with blank proofPath and non-null status
        pengajuanUseCase.update(p.getId(), u.getId(), JenisIzin.BERMALAM,
                "Acara keluarga", "Medan", "", t1, t2, false, StatusIzin.DIAJUKAN, "  ");
        // Update with non-blank proofPath (covers lines 67-68)
        PengajuanIzin pUpdated = pengajuanUseCase.update(p.getId(), u.getId(), JenisIzin.BERMALAM,
                "Acara keluarga", "Medan", "", t1, t2, false, StatusIzin.DIAJUKAN, "/uploads/updated.png");
        assertEquals("/uploads/updated.png", pUpdated.getProofPath());
        p.setProofPath("  ");
        pengajuanRepo.save(p);

        assertThrows(ValidationException.class, () -> pengajuanUseCase.findOwnedOrThrow(p.getId(), 999));
        assertThrows(EntityNotFoundException.class, () -> pengajuanUseCase.findOwnedOrThrow(999, u.getId()));

        assertEquals(3, pengajuanUseCase.listByUser(u.getId(), null, null, true).size());
        assertEquals(1, pengajuanUseCase.listByUser(u.getId(), "keluarga", JenisIzin.BERMALAM, true).size());
        assertEquals(1, pengajuanUseCase.listByUser(u.getId(), "medan", null, false).size());
        assertTrue(pengajuanUseCase.listByUser(u.getId(), "zzz", null, true).isEmpty());
        assertEquals(3, pengajuanUseCase.listAllNewestFirst().size());

        // previewWithAi with null, blank, and non-blank instruksiTambahan
        assertFalse(drafUseCase.previewWithAi(u, pUpdated, null).isEmpty());
        List<GeneratedDraft> preview = drafUseCase.previewWithAi(u, pUpdated, "");
        assertFalse(preview.isEmpty());
        assertFalse(drafUseCase.previewWithAi(u, pUpdated, "Tolong formal").isEmpty());

        assertThrows(ValidationException.class, () ->
                drafUseCase.saveGeneratedDrafts(pUpdated.getId(), u.getId(), null, "AI"));
        assertThrows(ValidationException.class, () ->
                drafUseCase.saveGeneratedDrafts(pUpdated.getId(), u.getId(), List.of(), "AI"));

        List<DrafPesanWA> saved = drafUseCase.saveGeneratedDrafts(pUpdated.getId(), u.getId(), preview, "AI");
        assertEquals(preview.size(), drafRepo.findAll().size());
        assertEquals(preview.size(), drafUseCase.listByPengajuan(pUpdated.getId()).size());
        assertEquals(preview.size(), drafUseCase.listByUser(u.getId()).size());

        DrafPesanWA edited = drafUseCase.updateIsiPesan(saved.get(0).getId(), u.getId(), "Pesan baru sopan");
        assertEquals("Pesan baru sopan", edited.getIsiPesan());
        assertThrows(ValidationException.class, () -> drafUseCase.updateIsiPesan(edited.getId(), u.getId(), null));
        assertThrows(ValidationException.class, () -> drafUseCase.updateIsiPesan(edited.getId(), u.getId(), " "));
        assertThrows(ValidationException.class, () -> drafUseCase.updateIsiPesan(edited.getId(), 999, "Hack"));
        assertThrows(EntityNotFoundException.class, () -> drafUseCase.updateIsiPesan(999, u.getId(), "Test"));

        assertThrows(ValidationException.class, () -> drafUseCase.deleteDraf(edited.getId(), 999));
        assertThrows(EntityNotFoundException.class, () -> drafUseCase.deleteDraf(999, u.getId()));
        drafUseCase.deleteDraf(edited.getId(), u.getId());

        DashboardSummary summary = pengajuanUseCase.getSummary(u.getId());
        assertEquals(3, summary.totalPengajuan());
        assertEquals(2, summary.totalIzinDiajukan());
        assertEquals(1, summary.totalDenganBukti());

        pengajuanUseCase.delete(pUpdated.getId(), u.getId());
        pengajuanUseCase.delete(p2.getId(), u.getId());
        pengajuanUseCase.delete(p3.getId(), u.getId());
        assertTrue(pengajuanUseCase.listByUser(u.getId(), "", null, true).isEmpty());
    }
}   