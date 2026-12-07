package org.delcom.ifs25050springbootsopanchat.domain.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PengajuanIzin {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private Integer id;
    private Integer userId;
    private JenisIzin jenisIzin;
    private String keperluan;
    private String detailSpesifik;
    private String mataKuliahTerdampak;
    private LocalDateTime tanggalMulai;
    private LocalDateTime tanggalSelesai;
    private boolean adaSuratKlinik;
    private StatusIzin status;
    private String proofPath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PengajuanIzin() {
        this.status = StatusIzin.DRAFT;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public List<String> tentukanDaftarPenerima(User mahasiswa) {
        List<String> penerima = new ArrayList<>();
        if (jenisIzin == JenisIzin.KOLABORATIF || jenisIzin == JenisIzin.RUANGAN) {
            penerima.add("BAAK Institut Teknologi Del");
            return penerima;
        }
        if (jenisIzin == JenisIzin.SAKIT && adaSuratKlinik) {
            penerima.add("Pembina Asrama");
        } else {
            penerima.add(mahasiswa.getKontakAsramaUtama());
        }
        if ((jenisIzin == JenisIzin.KELUAR || jenisIzin == JenisIzin.BERMALAM)
                && mahasiswa.getNamaDosenWali() != null
                && !mahasiswa.getNamaDosenWali().isBlank()) {
            penerima.add("Dosen Wali (" + mahasiswa.getNamaDosenWali().trim() + ")");
        }
        if ((jenisIzin == JenisIzin.KELUAR || jenisIzin == JenisIzin.SAKIT)
                && mataKuliahTerdampak != null
                && !mataKuliahTerdampak.isBlank()) {
            penerima.add("Dosen/TA Mata Kuliah Terdampak (" + mataKuliahTerdampak.trim() + ")");
        }
        return penerima;
    }

    public String bangunKonteksSpesifik(User mahasiswa) {
        String mulai = tanggalMulai != null ? tanggalMulai.format(FMT) : "-";
        String selesai = tanggalSelesai != null ? tanggalSelesai.format(FMT) : "-";
        String detail = (detailSpesifik == null || detailSpesifik.isBlank()) ? "-" : detailSpesifik.trim();
        String matkul = (mataKuliahTerdampak == null || mataKuliahTerdampak.isBlank())
                ? "Tidak ada mata kuliah terdampak" : mataKuliahTerdampak.trim();
        return String.format(
                "Identitas: %s%nJenis Izin: %s%nKeperluan: %s%nDetail/Lokasi/Tujuan: %s%nJadwal: %s s/d %s%nMata Kuliah Terdampak: %s%nSurat Klinik Del: %s",
                mahasiswa.getIdentitasLengkap(),
                jenisIzin.getLabel(),
                keperluan,
                detail,
                mulai,
                selesai,
                matkul,
                adaSuratKlinik ? "Ada lampiran" : "Tidak ada"
        );
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public JenisIzin getJenisIzin() { return jenisIzin; }
    public void setJenisIzin(JenisIzin jenisIzin) { this.jenisIzin = jenisIzin; }
    public String getKeperluan() { return keperluan; }
    public void setKeperluan(String keperluan) { this.keperluan = keperluan; }
    public String getDetailSpesifik() { return detailSpesifik; }
    public void setDetailSpesifik(String detailSpesifik) { this.detailSpesifik = detailSpesifik; }
    public String getMataKuliahTerdampak() { return mataKuliahTerdampak; }
    public void setMataKuliahTerdampak(String mataKuliahTerdampak) { this.mataKuliahTerdampak = mataKuliahTerdampak; }
    public LocalDateTime getTanggalMulai() { return tanggalMulai; }
    public void setTanggalMulai(LocalDateTime tanggalMulai) { this.tanggalMulai = tanggalMulai; }
    public LocalDateTime getTanggalSelesai() { return tanggalSelesai; }
    public void setTanggalSelesai(LocalDateTime tanggalSelesai) { this.tanggalSelesai = tanggalSelesai; }
    public boolean isAdaSuratKlinik() { return adaSuratKlinik; }
    public void setAdaSuratKlinik(boolean adaSuratKlinik) { this.adaSuratKlinik = adaSuratKlinik; }
    public StatusIzin getStatus() { return status; }
    public void setStatus(StatusIzin status) { this.status = status; }
    public String getProofPath() { return proofPath; }
    public void setProofPath(String proofPath) { this.proofPath = proofPath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
