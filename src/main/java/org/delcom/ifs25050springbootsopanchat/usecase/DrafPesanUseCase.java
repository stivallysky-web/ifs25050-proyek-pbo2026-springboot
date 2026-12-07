package org.delcom.ifs25050springbootsopanchat.usecase;

import org.delcom.ifs25050springbootsopanchat.domain.entity.DrafPesanWA;
import org.delcom.ifs25050springbootsopanchat.domain.entity.GeneratedDraft;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.exception.EntityNotFoundException;
import org.delcom.ifs25050springbootsopanchat.domain.exception.ValidationException;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IDrafPesanRepository;
import org.delcom.ifs25050springbootsopanchat.domain.repository.ISopanChatAiService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DrafPesanUseCase {
    private final IDrafPesanRepository drafRepository;
    private final ISopanChatAiService aiService;

    public DrafPesanUseCase(IDrafPesanRepository drafRepository, ISopanChatAiService aiService) {
        this.drafRepository = drafRepository;
        this.aiService = aiService;
    }

    public List<GeneratedDraft> previewWithAi(User mahasiswa, PengajuanIzin pengajuan, String instruksiTambahan) {
        String prompt = (instruksiTambahan == null || instruksiTambahan.isBlank())
                ? "Susun draf pesan WhatsApp perizinan yang sopan dan sesuai etika CIS IT Del."
                : instruksiTambahan.trim();
        String konteks = pengajuan.bangunKonteksSpesifik(mahasiswa);
        List<String> penerima = pengajuan.tentukanDaftarPenerima(mahasiswa);
        return aiService.generateDrafts(prompt, konteks, penerima);
    }

    public List<DrafPesanWA> saveGeneratedDrafts(Integer pengajuanId, Integer userId,
                                                 List<GeneratedDraft> drafts, String sumberGenerator) {
        if (drafts == null || drafts.isEmpty()) {
            throw new ValidationException("Tidak ada draf pesan untuk disimpan.");
        }
        List<DrafPesanWA> saved = new ArrayList<>();
        for (GeneratedDraft draft : drafts) {
            DrafPesanWA entity = new DrafPesanWA();
            entity.setPengajuanIzinId(pengajuanId);
            entity.setUserId(userId);
            entity.setTujuanPenerima(draft.tujuanPenerima());
            entity.setIsiPesan(draft.isiPesan());
            entity.setSumberGenerator(sumberGenerator);
            entity.setCreatedAt(LocalDateTime.now());
            saved.add(drafRepository.save(entity));
        }
        return saved;
    }

    public DrafPesanWA updateIsiPesan(Integer drafId, Integer userId, String isiBaru) {
        if (isiBaru == null || isiBaru.isBlank()) {
            throw new ValidationException("Isi pesan tidak boleh kosong.");
        }
        DrafPesanWA existing = drafRepository.findById(drafId)
                .orElseThrow(() -> new EntityNotFoundException("Draf pesan tidak ditemukan."));
        if (!existing.getUserId().equals(userId)) {
            throw new ValidationException("Anda tidak berhak mengubah draf milik pengguna lain.");
        }
        existing.setIsiPesan(isiBaru.trim());
        return drafRepository.save(existing);
    }

    public void deleteDraf(Integer drafId, Integer userId) {
        DrafPesanWA existing = drafRepository.findById(drafId)
                .orElseThrow(() -> new EntityNotFoundException("Draf pesan tidak ditemukan."));
        if (!existing.getUserId().equals(userId)) {
            throw new ValidationException("Anda tidak berhak menghapus draf milik pengguna lain.");
        }
        drafRepository.deleteById(drafId);
    }

    public List<DrafPesanWA> listByPengajuan(Integer pengajuanId) {
        return drafRepository.findByPengajuanIzinId(pengajuanId).stream()
                .sorted(Comparator.comparing(DrafPesanWA::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();
    }

    public List<DrafPesanWA> listByUser(Integer userId) {
        return drafRepository.findByUserId(userId).stream()
                .sorted(Comparator.comparing(DrafPesanWA::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();
    }
}
