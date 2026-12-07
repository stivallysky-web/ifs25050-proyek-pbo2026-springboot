package org.delcom.ifs25050springbootsopanchat.usecase;

import org.delcom.ifs25050springbootsopanchat.domain.entity.DashboardSummary;
import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.StatusIzin;
import org.delcom.ifs25050springbootsopanchat.domain.exception.EntityNotFoundException;
import org.delcom.ifs25050springbootsopanchat.domain.exception.ValidationException;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IDrafPesanRepository;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IPengajuanIzinRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class PengajuanIzinUseCase {
    private final IPengajuanIzinRepository pengajuanRepository;
    private final IDrafPesanRepository drafRepository;

    public PengajuanIzinUseCase(IPengajuanIzinRepository pengajuanRepository,
                                IDrafPesanRepository drafRepository) {
        this.pengajuanRepository = pengajuanRepository;
        this.drafRepository = drafRepository;
    }

    public PengajuanIzin create(Integer userId, JenisIzin jenisIzin, String keperluan,
                                String detailSpesifik, String mataKuliahTerdampak,
                                LocalDateTime tanggalMulai, LocalDateTime tanggalSelesai,
                                boolean adaSuratKlinik, StatusIzin status, String proofPath) {
        validate(jenisIzin, keperluan, tanggalMulai, tanggalSelesai);

        PengajuanIzin izin = new PengajuanIzin();
        izin.setUserId(userId);
        izin.setJenisIzin(jenisIzin);
        izin.setKeperluan(keperluan.trim());
        izin.setDetailSpesifik(trimOrEmpty(detailSpesifik));
        izin.setMataKuliahTerdampak(trimOrEmpty(mataKuliahTerdampak));
        izin.setTanggalMulai(tanggalMulai);
        izin.setTanggalSelesai(tanggalSelesai);
        izin.setAdaSuratKlinik(adaSuratKlinik);
        izin.setStatus(status != null ? status : StatusIzin.DRAFT);
        izin.setProofPath(trimOrNull(proofPath));
        LocalDateTime now = LocalDateTime.now();
        izin.setCreatedAt(now);
        izin.setUpdatedAt(now);
        return pengajuanRepository.save(izin);
    }

    public PengajuanIzin update(Integer id, Integer userId, JenisIzin jenisIzin, String keperluan,
                                String detailSpesifik, String mataKuliahTerdampak,
                                LocalDateTime tanggalMulai, LocalDateTime tanggalSelesai,
                                boolean adaSuratKlinik, StatusIzin status, String proofPath) {
        validate(jenisIzin, keperluan, tanggalMulai, tanggalSelesai);
        PengajuanIzin existing = findOwnedOrThrow(id, userId);

        existing.setJenisIzin(jenisIzin);
        existing.setKeperluan(keperluan.trim());
        existing.setDetailSpesifik(trimOrEmpty(detailSpesifik));
        existing.setMataKuliahTerdampak(trimOrEmpty(mataKuliahTerdampak));
        existing.setTanggalMulai(tanggalMulai);
        existing.setTanggalSelesai(tanggalSelesai);
        existing.setAdaSuratKlinik(adaSuratKlinik);
        if (status != null) {
            existing.setStatus(status);
        }
        if (proofPath != null && !proofPath.isBlank()) {
            existing.setProofPath(proofPath.trim());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        return pengajuanRepository.save(existing);
    }

    public void delete(Integer id, Integer userId) {
        findOwnedOrThrow(id, userId);
        drafRepository.deleteByPengajuanIzinId(id);
        pengajuanRepository.deleteById(id);
    }

    public List<PengajuanIzin> listByUser(Integer userId, String keyword, JenisIzin filterJenis, boolean newestFirst) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        Comparator<PengajuanIzin> comparator = Comparator.comparing(
                PengajuanIzin::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
        if (newestFirst) {
            comparator = comparator.reversed();
        }
        return pengajuanRepository.findByUserId(userId).stream()
                .filter(item -> filterJenis == null || item.getJenisIzin() == filterJenis)
                .filter(item -> q.isEmpty()
                        || item.getKeperluan().toLowerCase(Locale.ROOT).contains(q)
                        || (item.getDetailSpesifik() != null && item.getDetailSpesifik().toLowerCase(Locale.ROOT).contains(q)))
                .sorted(comparator)
                .toList();
    }

    public List<PengajuanIzin> listAllNewestFirst() {
        return pengajuanRepository.findAll().stream()
                .sorted(Comparator.comparing(PengajuanIzin::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();
    }

    public DashboardSummary getSummary(Integer userId) {
        List<PengajuanIzin> items = pengajuanRepository.findByUserId(userId);
        long totalPengajuan = items.size();
        long totalDraf = drafRepository.findByUserId(userId).size();
        long totalDiajukan = items.stream()
                .filter(i -> i.getStatus() == StatusIzin.DIAJUKAN || i.getStatus() == StatusIzin.DISETUJUI)
                .count();
        long totalDenganBukti = items.stream()
                .filter(i -> i.getProofPath() != null && !i.getProofPath().isBlank())
                .count();
        return new DashboardSummary(totalPengajuan, totalDraf, totalDiajukan, totalDenganBukti);
    }

    public PengajuanIzin findOwnedOrThrow(Integer id, Integer userId) {
        PengajuanIzin existing = pengajuanRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pengajuan izin tidak ditemukan."));
        if (!existing.getUserId().equals(userId)) {
            throw new ValidationException("Anda tidak berhak mengakses pengajuan milik pengguna lain.");
        }
        return existing;
    }

    private void validate(JenisIzin jenisIzin, String keperluan,
                          LocalDateTime tanggalMulai, LocalDateTime tanggalSelesai) {
        if (jenisIzin == null) {
            throw new ValidationException("Jenis izin wajib dipilih.");
        }
        if (keperluan == null || keperluan.isBlank()) {
            throw new ValidationException("Keperluan / alasan izin wajib diisi.");
        }
        if (tanggalMulai != null && tanggalSelesai != null && tanggalSelesai.isBefore(tanggalMulai)) {
            throw new ValidationException("Tanggal selesai tidak boleh lebih awal dari tanggal mulai.");
        }
    }

    private static String trimOrEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    private static String trimOrNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
